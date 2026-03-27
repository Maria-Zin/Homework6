package ru.fefu.countryexplorer

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import ru.fefu.countryexplorer.data.CountryRepository
import ru.fefu.countryexplorer.data.local.AppDatabase
import ru.fefu.countryexplorer.data.local.FavouriteEntity
import ru.fefu.countryexplorer.data.ApiService

@RunWith(AndroidJUnit4::class)
class RepositoryIntegrationTest {
    private lateinit var db: AppDatabase
    private lateinit var repository: CountryRepository
    private val fakeApi = io.mockk.mockk<ApiService>(relaxed = true)

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).build()
        repository = CountryRepository(fakeApi, db.favouriteDao())
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun insertFavouriteAndReadFromDb() = runBlocking {
        val entity = FavouriteEntity("Russia", "Russia", "Moscow", "Europe", 144, 17.0)

        repository.addFavourite(entity)
        val favourites = repository.getFavourites()

        assertEquals(1, favourites.size)
        assertEquals("Russia", favourites.first().name)
    }

    @Test
    fun deleteFavouriteFromDb() = runBlocking {
        val entity = FavouriteEntity("Japan", "Japan", "Tokyo", "Asia", 125, 3.0)
        repository.addFavourite(entity)
        repository.removeFavourite("Japan")

        val favourites = repository.getFavourites()
        assertTrue(favourites.isEmpty())
    }
}
