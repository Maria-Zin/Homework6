package ru.fefu.countryexplorer.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import ru.fefu.countryexplorer.data.local.FavouriteEntity

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FavouritesScreen(
    navController: NavHostController,
    viewModel: CountryViewModel
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Избранное") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, "Назад")
                    }
                }
            )
        }
    ) { padding ->
        if (uiState is UiState.Success) {
            val allCountries = (uiState as UiState.Success).countries
            val favIds = (uiState as UiState.Success).favouriteIds
            val favCountries = allCountries.filter { viewModel.getCountryId(it.name) in favIds }

            if (favCountries.isEmpty()) {
                Box(Modifier.fillMaxSize().padding(padding), Alignment.Center) {
                    Text("Список пуст")
                }
            } else {
                LazyColumn(Modifier.padding(padding)) {
                    items(favCountries) { country ->
                        CountryCard(
                            country = country,
                            isFavourite = true,
                            onFavouriteClick = { viewModel.toggleFavourite(country) },
                            onClick = { navController.navigate("detail/${viewModel.getCountryId(country.name)}") }
                        )
                    }
                }
            }
        }
    }
}
