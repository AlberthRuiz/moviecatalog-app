package com.dev.moviecatalog.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dev.moviecatalog.model.Genre
import com.dev.moviecatalog.model.Movie
import com.dev.moviecatalog.model.UiState
import com.dev.moviecatalog.ui.components.MovieCard
import com.dev.moviecatalog.viewmodel.MovieViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MovieCatalogScreen(
    modifier: Modifier = Modifier,
    viewModel: MovieViewModel
) {
    val uiState by viewModel.uiState
    val genres by viewModel.genres
    val searchQuery by viewModel.searchQuery
    val selectedGenre by viewModel.selectedGenre
    val selectedYear by viewModel.selectedYear

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF1A1A1A))
    ) {
        TopAppBar(
            title = {
                Text(
                    text = "Catálogo",
                    color = Color.White,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = Color(0xFF1A1A1A)
            )
        )

        SearchBar(
            query = searchQuery,
            onQueryChange = viewModel::onSearchQueryChanged,
            modifier = Modifier.padding(16.dp)
        )

        FilterSection(
            genres = genres,
            selectedGenre = selectedGenre,
            selectedYear = selectedYear,
            availableYears = viewModel.getAvailableYears(),
            onGenreSelected = viewModel::onGenreSelected,
            onYearSelected = viewModel::onYearSelected,
            onClearFilters = viewModel::clearFilters
        )

        when (val currentState = uiState) {
            is UiState.Loading -> {
                LoadingScreen()
            }
            is UiState.Success -> {
                MovieList(
                    movies = currentState.movies,
                    onMovieClick = viewModel::onMovieSelected
                )
            }
            is UiState.Error -> {
                ErrorScreen(
                    message = currentState.message,
                    onRetry = viewModel::retry
                )
            }
        }
    }
}

@Composable
fun SearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = modifier.fillMaxWidth(),
        placeholder = {
            Text(
                text = "Buscar películas y series",
                color = Color.Gray
            )
        },
        leadingIcon = {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = "Buscar",
                tint = Color.Gray
            )
        },
        trailingIcon = {
            if (query.isNotEmpty()) {
                Icon(
                    imageVector = Icons.Default.Clear,
                    contentDescription = "Limpiar",
                    tint = Color.Gray,
                    modifier = Modifier.clickable { onQueryChange("") }
                )
            }
        },
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = Color.White,
            unfocusedTextColor = Color.White,
            focusedBorderColor = Color.Gray,
            unfocusedBorderColor = Color.Gray
        ),
        shape = RoundedCornerShape(8.dp)
    )
}

@Composable
fun FilterSection(
    genres: List<Genre>,
    selectedGenre: Genre?,
    selectedYear: String?,
    availableYears: List<String>,
    onGenreSelected: (Genre?) -> Unit,
    onYearSelected: (String?) -> Unit,
    onClearFilters: () -> Unit
) {
    Column(
        modifier = Modifier.padding(horizontal = 16.dp)
    ) {
        if (genres.isNotEmpty()) {
            Text(
                text = "Géneros",
                color = Color.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(vertical = 4.dp)
            ) {
                item {
                    FilterChip(
                        onClick = { onGenreSelected(null) },
                        label = { Text("Todos") },
                        selected = selectedGenre == null,
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = Color.White
                        )
                    )
                }

                items(genres) { genre ->
                    FilterChip(
                        onClick = { onGenreSelected(genre) },
                        label = { Text(genre.name) },
                        selected = selectedGenre?.name == genre.name,
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }
        }

        if (availableYears.isNotEmpty()) {
            Text(
                text = "Año",
                color = Color.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.padding(top = 8.dp, bottom = 8.dp)
            )

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(vertical = 4.dp)
            ) {
                item {
                    FilterChip(
                        onClick = { onYearSelected(null) },
                        label = { Text("Cualquier año") },
                        selected = selectedYear == null,
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = Color.White
                        )
                    )
                }

                items(availableYears.take(10)) { year ->
                    FilterChip(
                        onClick = { onYearSelected(year) },
                        label = { Text(year) },
                        selected = selectedYear == year,
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }
        }

        if (selectedGenre != null || selectedYear != null) {
            TextButton(
                onClick = onClearFilters,
                modifier = Modifier.padding(vertical = 4.dp)
            ) {
                Text(
                    text = "Limpiar filtros",
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
fun MovieList(
    movies: List<Movie>,
    onMovieClick: (Movie) -> Unit
) {
    if (movies.isEmpty()) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "No se encontraron películas",
                    color = Color.White,
                    fontSize = 16.sp
                )
                Text(
                    text = "Intenta con otro término de búsqueda",
                    color = Color.Gray,
                    fontSize = 14.sp
                )
            }
        }
    } else {
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(movies) { movie ->
                MovieCard(
                    movie = movie,
                    onClick = { onMovieClick(movie) }
                )
            }
        }
    }
}

@Composable
fun LoadingScreen() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            CircularProgressIndicator(
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "Cargando películas...",
                color = Color.White,
                fontSize = 16.sp
            )
        }
    }
}

@Composable
fun ErrorScreen(
    message: String,
    onRetry: () -> Unit
) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.padding(32.dp)
        ) {
            Text(
                text = "😔",
                fontSize = 48.sp
            )

            Text(
                text = "Ups! Algo salió mal",
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = message,
                color = Color.Gray,
                fontSize = 14.sp,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )

            Button(
                onClick = onRetry,
                modifier = Modifier.padding(top = 8.dp)
            ) {
                Text("Reintentar")
            }
        }
    }
}