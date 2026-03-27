package ru.fefu.countryexplorer.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CountryDetailScreen(
    countryId: String,
    viewModel: CountryViewModel,
    navController: NavHostController
) {
    LaunchedEffect(countryId) {
        viewModel.loadCountryDetail(countryId)
    }

    val detailState by viewModel.detailUiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    val title = if (detailState is DetailUiState.Success)
                        (detailState as DetailUiState.Success).country.name else "Детали"
                    Text(title)
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Назад")
                    }
                }
            )
        }
    ) { padding ->
        Box(Modifier.padding(padding).fillMaxSize(), Alignment.Center) {
            when (val state = detailState) {
                is DetailUiState.Loading -> CircularProgressIndicator()
                is DetailUiState.Error -> {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(state.message, color = MaterialTheme.colorScheme.error)
                        Button(onClick = { viewModel.loadCountryDetail(countryId) }) { Text("Повторить") }
                    }
                }
                is DetailUiState.Success -> {
                    val country = state.country
                    Column(
                        modifier = Modifier.fillMaxSize().padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(country.name, style = MaterialTheme.typography.headlineLarge)
                        Spacer(Modifier.height(8.dp))
                        Text("Столица: ${country.capital ?: "-"}")
                        Text("Регион: ${country.region}")
                        Text("Население: ${country.population}")
                        Text("Площадь: ${country.area ?: "-"} км²")

                        Spacer(Modifier.height(24.dp))

                        Button(
                            onClick = { viewModel.toggleFavourite(country) },
                            modifier = Modifier.fillMaxWidth(0.8f)
                        ) {
                            Text(if (state.isFavourite) "Удалить из избранного" else "В избранное")
                        }
                    }
                }
            }
        }
    }
}
