package ru.fefu.countryexplorer.ui

import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.HttpException
import ru.fefu.countryexplorer.data.Country
import ru.fefu.countryexplorer.data.CountryRepository

@OptIn(ExperimentalCoroutinesApi::class)
class CountryViewModelTest {

    private val repository = mockk<CountryRepository>(relaxed = true)
    private lateinit var viewModel: CountryViewModel
    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `initial state is Loading`() = runTest {
        viewModel = CountryViewModel(repository)
        assertEquals(UiState.Loading, viewModel.uiState.value)
    }

    @Test
    fun `loadCountries success updates state to Success`() = runTest {
        val countries = listOf(Country("Russia", "Moscow", 144000000L, 17000000.0, "Europe"))
        coEvery { repository.getAllCountries() } returns Result.success(countries)

        viewModel = CountryViewModel(repository)
        advanceUntilIdle()

        assertTrue(viewModel.uiState.value is UiState.Success)
        assertEquals(countries, (viewModel.uiState.value as UiState.Success).countries)
    }

    @Test
    fun `loadCountries error updates state to Error`() = runTest {
        coEvery { repository.getAllCountries() } returns Result.failure(Exception("Network error"))

        viewModel = CountryViewModel(repository)
        advanceUntilIdle()

        assertTrue(viewModel.uiState.value is UiState.Error)
    }

    @Test
    fun `search with 404 error updates state to Empty`() = runTest {
        val mockException = mockk<HttpException>()
        coEvery { mockException.code() } returns 404
        coEvery { repository.searchCountries(any()) } returns Result.failure(mockException)

        viewModel = CountryViewModel(repository)
        advanceUntilIdle()

        viewModel.searchCountries("Unknown")
        advanceUntilIdle()

        assertEquals(UiState.Empty, viewModel.uiState.value)
    }

    @Test
    fun `retryListLoad after error loads data successfully`() = runTest {
        coEvery { repository.getAllCountries() } returns Result.failure(Exception())
        viewModel = CountryViewModel(repository)
        advanceUntilIdle()

        coEvery { repository.getAllCountries() } returns Result.success(emptyList())
        viewModel.retryListLoad()
        advanceUntilIdle()

        assertTrue(viewModel.uiState.value is UiState.Empty)
    }

    @Test
    fun `loadCountryDetail success updates detailUiState`() = runTest {
        val country = Country("France", "Paris", 67000000L, 551000.0, "Europe")
        coEvery { repository.searchCountries("France") } returns Result.success(listOf(country))

        viewModel = CountryViewModel(repository)
        viewModel.loadCountryDetail("France")
        advanceUntilIdle()

        val state = viewModel.detailUiState.value
        assertTrue(state is DetailUiState.Success)
        assertEquals("France", (state as DetailUiState.Success).country.name)
    }

    @Test
    fun `full state sequence from Loading to Success`() = runTest {
        val countries = listOf(Country("Italy", "Rome", 60000000L, 301000.0, "Europe"))
        coEvery { repository.getAllCountries() } coAnswers {
            delay(1000)
            Result.success(countries)
        }

        viewModel = CountryViewModel(repository)
        assertEquals(UiState.Loading, viewModel.uiState.value)

        advanceUntilIdle()

        assertTrue(viewModel.uiState.value is UiState.Success)
    }

    @Test
    fun `search debounce cancels previous request`() = runTest {
        viewModel = CountryViewModel(repository)
        advanceUntilIdle()

        viewModel.searchCountries("R")
        advanceTimeBy(200)
        viewModel.searchCountries("Ru")
        advanceUntilIdle()

        coVerify(exactly = 0) { repository.searchCountries("R") }
        coVerify(exactly = 1) { repository.searchCountries("Ru") }
    }
}