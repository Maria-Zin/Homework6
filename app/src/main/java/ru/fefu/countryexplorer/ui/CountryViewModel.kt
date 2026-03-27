package ru.fefu.countryexplorer.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import retrofit2.HttpException
import ru.fefu.countryexplorer.data.Country
import ru.fefu.countryexplorer.data.CountryRepository
import ru.fefu.countryexplorer.data.local.FavouriteEntity
import javax.inject.Inject

sealed class UiState {
    object Loading : UiState()
    data class Success(val countries: List<Country>, val favouriteIds: Set<String>) : UiState()
    data class Error(val message: String) : UiState()
    object Empty : UiState()
}

sealed class DetailUiState {
    object Loading : DetailUiState()
    data class Success(val country: Country, val isFavourite: Boolean) : DetailUiState()
    data class Error(val message: String) : DetailUiState()
}

@OptIn(ExperimentalCoroutinesApi::class, FlowPreview::class)
@HiltViewModel
class CountryViewModel @Inject constructor(
    private val repository: CountryRepository
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    private val _refreshTrigger = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    private val _currentDetailId = MutableStateFlow<String?>(null)

    val uiState: StateFlow<UiState> = combine(
        _searchQuery.debounce(500).distinctUntilChanged(),
        _refreshTrigger.onStart { emit(Unit) }
    ) { query, _ -> query }
        .flatMapLatest { query ->
            flow {
                emit(UiState.Loading)
                try {
                    val countries = if (query.isBlank()) {
                        repository.getAllCountries()
                    } else {
                        repository.searchCountries(query)
                    }

                    if (countries.isEmpty()) {
                        emit(UiState.Empty)
                    } else {
                        repository.getFavouritesFlow().map { favourites ->
                            val favIds = favourites.map { it.id }.toSet()
                            UiState.Success(countries, favIds)
                        }.collect { emit(it) }
                    }
                } catch (e: Exception) {
                    if (e is HttpException && e.code() == 404) {
                        emit(UiState.Empty)
                    } else {
                        emit(UiState.Error("Ошибка загрузки. Проверьте соединение."))
                    }
                }
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UiState.Loading)

    val detailUiState: StateFlow<DetailUiState> = _currentDetailId
        .filterNotNull()
        .flatMapLatest { id ->
            flow {
                emit(DetailUiState.Loading)
                try {
                    val name = id.replace("_", " ")
                    val country = repository.searchCountries(name).firstOrNull()

                    if (country != null) {
                        repository.getFavouritesFlow().map { favourites ->
                            DetailUiState.Success(country, favourites.any { it.id == id })
                        }.collect { emit(it) }
                    } else {
                        emit(DetailUiState.Error("Страна не найдена"))
                    }
                } catch (e: Exception) {
                    if (e is HttpException && e.code() == 404) {
                        emit(DetailUiState.Error("Данные о стране не найдены"))
                    } else {
                        emit(DetailUiState.Error("Ошибка сети"))
                    }
                }
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DetailUiState.Loading)

    fun onSearchQueryChanged(query: String) { _searchQuery.value = query }

    fun retry() { _refreshTrigger.tryEmit(Unit) }

    fun loadCountryDetail(id: String) { _currentDetailId.value = id }

    fun toggleFavourite(country: Country) {
        viewModelScope.launch {
            val id = getCountryId(country.name)
            val isFav = repository.getFavouritesFlow().first().any { it.id == id }
            if (isFav) {
                repository.removeFavourite(id)
            } else {
                repository.addFavourite(
                    FavouriteEntity(id, country.name, country.capital, country.region, country.population, country.area)
                )
            }
        }
    }

    fun getCountryId(name: String): String = name.replace(" ", "_")
}
