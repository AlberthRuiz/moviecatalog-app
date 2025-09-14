package com.dev.moviecatalog.model

sealed class UiState {
    data object Loading : UiState()
    data class Success(val movies: List<Movie>) : UiState()
    data class Error(val message: String) : UiState()
}