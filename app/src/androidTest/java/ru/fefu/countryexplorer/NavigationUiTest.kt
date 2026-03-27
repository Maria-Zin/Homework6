package ru.fefu.countryexplorer

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.navigation.compose.ComposeNavigator
import androidx.navigation.testing.TestNavHostController
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import io.mockk.every
import io.mockk.mockk
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import ru.fefu.countryexplorer.data.Country
import ru.fefu.countryexplorer.ui.CountryListScreen
import ru.fefu.countryexplorer.ui.CountryViewModel
import ru.fefu.countryexplorer.ui.UiState

@RunWith(AndroidJUnit4::class)
class NavigationUiTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun listScreen_clickOnCountry_navigatesToDetail() {
        val mockViewModel = mockk<CountryViewModel>(relaxed = true)
        val country = Country("Germany", "Berlin", 83000000L, 357000.0, "Europe")

        every { mockViewModel.uiState } returns mutableStateOf(UiState.Success(listOf(country)))
        every { mockViewModel.isFavourite(any()) } returns false
        every { mockViewModel.getCountryId(any()) } returns "Germany"

        val navController = TestNavHostController(ApplicationProvider.getApplicationContext())
        navController.navigatorProvider.addNavigator(ComposeNavigator())

        composeTestRule.setContent {
            CountryListScreen(navController = navController, viewModel = mockViewModel)
        }

        composeTestRule.onNodeWithText("Germany").assertIsDisplayed().performClick()

        assert(navController.currentDestination?.route == "detail/{countryId}")
        assert(navController.currentBackStackEntry?.arguments?.getString("countryId") == "Germany")
    }
}