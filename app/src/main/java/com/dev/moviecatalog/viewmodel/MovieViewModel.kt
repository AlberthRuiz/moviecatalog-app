package com.dev.moviecatalog.viewmodel

import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.State
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dev.moviecatalog.model.Genre
import com.dev.moviecatalog.model.Movie
import com.dev.moviecatalog.model.UiState
import com.dev.moviecatalog.network.MovieRepository
import kotlinx.coroutines.launch

class MovieViewModel : ViewModel() {

    private val repository = MovieRepository()

    private val _uiState = mutableStateOf<UiState>(UiState.Loading)
    val uiState: State<UiState> = _uiState

    private val _genres = mutableStateOf<List<Genre>>(emptyList())
    val genres: State<List<Genre>> = _genres

    private val _searchQuery = mutableStateOf("")
    val searchQuery: State<String> = _searchQuery

    private val _selectedGenre = mutableStateOf<Genre?>(null)
    val selectedGenre: State<Genre?> = _selectedGenre

    private val _selectedYear = mutableStateOf<String?>(null)
    val selectedYear: State<String?> = _selectedYear
    private var allMovies = listOf<Movie>()
    private val _selectedMovie = mutableStateOf<Movie?>(null)
    val selectedMovie: State<Movie?> = _selectedMovie
    init {
        loadInitialData()
    }

    private fun loadInitialData() {
        viewModelScope.launch {
            _uiState.value = UiState.Loading

            try {
                val movies = repository.getPopularMovies()

                if (movies.isNotEmpty()) {
                    allMovies = movies
                    updateGenresFromMovies(movies)
                    _uiState.value = UiState.Success(movies)
                } else {
                    _uiState.value = UiState.Error("No se encontraron películas")
                }

            } catch (e: Exception) {
                _uiState.value = UiState.Error("Error de conexión: ${e.message}")
            }
        }
    }

    private fun updateGenresFromMovies(movies: List<Movie>) {
        _genres.value = Genre.extractGenresFromMovies(movies)
    }

    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
        if (query.isBlank()) {
            applyFilters()
        } else {
            searchMovies(query)
        }
    }

    private fun searchMovies(query: String) {
        viewModelScope.launch {
            _uiState.value = UiState.Loading

            try {
                val searchResponse = repository.searchMovies(query)

                if (searchResponse.isSuccessful) {
                    val searchResult = searchResponse.body()

                    if (searchResult?.response == "True" && searchResult.search != null) {
                        val detailedMovies = repository.getMovieDetails(searchResult.search.take(10))

                        if (detailedMovies.isNotEmpty()) {
                            allMovies = detailedMovies
                            updateGenresFromMovies(detailedMovies)
                            applyFilters()
                        } else {
                            _uiState.value = UiState.Error("No se encontraron detalles de películas")
                        }
                    } else {
                        _uiState.value = UiState.Error(
                            searchResult?.error ?: "No se encontraron películas con ese título"
                        )
                    }
                } else {
                    _uiState.value = UiState.Error("Error en la búsqueda")
                }

            } catch (e: Exception) {
                _uiState.value = UiState.Error("Error de conexión: ${e.message}")
            }
        }
    }

    fun onGenreSelected(genre: Genre?) {
        _selectedGenre.value = genre
        applyFilters()
    }

    fun onYearSelected(year: String?) {
        _selectedYear.value = year
        applyFilters()
    }
    private fun applyFilters() {
        var filteredMovies = allMovies

        _selectedGenre.value?.let { genre ->
            filteredMovies = filteredMovies.filter { movie ->
                movie.getGenreList().contains(genre.name)
            }
        }

        _selectedYear.value?.let { year ->
            filteredMovies = filteredMovies.filter { movie ->
                movie.year == year
            }
        }

        _uiState.value = UiState.Success(filteredMovies)
    }

    fun onMovieSelected(movie: Movie) {
        _selectedMovie.value = movie
    }

    fun clearSelectedMovie() {
        _selectedMovie.value = null
    }

    fun retry() {
        if (_searchQuery.value.isBlank()) {
            loadInitialData()
        } else {
            searchMovies(_searchQuery.value)
        }
    }

    fun clearFilters() {
        _selectedGenre.value = null
        _selectedYear.value = null
        _searchQuery.value = ""
        loadInitialData()
    }

    fun getAvailableYears(): List<String> {
        return allMovies
            .map { it.year }
            .filter { it.isNotEmpty() && it != "N/A" }
            .distinct()
            .sorted()
    }

    fun searchMovieByTitle(title: String, year: String? = null) {
        viewModelScope.launch {
            _uiState.value = UiState.Loading

            try {
                val response = repository.getMovieByTitle(title, year)

                if (response.isSuccessful) {
                    val movie = response.body()

                    if (movie?.response == "True") {
                        _selectedMovie.value = movie
                        allMovies = listOf(movie)
                        updateGenresFromMovies(listOf(movie))
                        _uiState.value = UiState.Success(listOf(movie))
                    } else {
                        _uiState.value = UiState.Error("Película no encontrada")
                    }
                } else {
                    _uiState.value = UiState.Error("Error al buscar la película")
                }

            } catch (e: Exception) {
                _uiState.value = UiState.Error("Error de conexión: ${e.message}")
            }
        }
    }
}