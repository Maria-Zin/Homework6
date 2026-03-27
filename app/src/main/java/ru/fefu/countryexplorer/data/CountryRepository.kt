package ru.fefu.countryexplorer.data

import kotlinx.coroutines.flow.Flow
import ru.fefu.countryexplorer.data.local.FavouriteDao
import ru.fefu.countryexplorer.data.local.FavouriteEntity
import javax.inject.Inject

class CountryRepository @Inject constructor(
    private val apiService: ApiService,
    private val favouriteDao: FavouriteDao
) {
    fun getFavouritesFlow(): Flow<List<FavouriteEntity>> = favouriteDao.getAllFavouritesFlow()

    suspend fun getAllCountries(): List<Country> = apiService.getAllCountries()

    suspend fun searchCountries(query: String): List<Country> = apiService.searchCountries(query)

    suspend fun addFavourite(country: FavouriteEntity) = favouriteDao.insertFavourite(country)

    suspend fun removeFavourite(id: String) = favouriteDao.deleteFavourite(id)
}
