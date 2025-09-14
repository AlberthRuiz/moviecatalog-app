package com.dev.moviecatalog.network

import android.util.Log
import com.dev.moviecatalog.model.Movie
import com.dev.moviecatalog.model.SearchResponse
import retrofit2.Response

class MovieRepository {

    private val apiService = ApiService.create()

    private val apiKey = "8fc7f280"

    suspend fun searchMovies(searchTitle: String, page: Int = 1): Response<SearchResponse> {
        return apiService.searchMovies(
            searchTitle = searchTitle,
            apiKey = apiKey,
            page = page
        )
    }

    suspend fun getMovieByTitle(title: String, year: String? = null): Response<Movie> {
        return apiService.getMovieByTitle(
            title = title,
            apiKey = apiKey,
            year = year
        )
    }
    suspend fun getMovieById(imdbId: String): Response<Movie> {
        return apiService.getMovieById(
            imdbId = imdbId,
            apiKey = apiKey
        )
    }

    suspend fun getPopularMovies(): List<Movie> {
        val popularTitles = listOf(
            "Avengers",
            "Spider-Man",
            "Batman",
            "Star Wars",
            "Guardians of the Galaxy",
            "Iron Man",
            "Thor",
            "Captain America",
            "Wonder Woman",
            "Black Panther"
        )

        val movies = mutableListOf<Movie>()

        for (title in popularTitles.take(5)) {
            try {
                val response = getMovieByTitle(title)
                if (response.isSuccessful && response.body()?.response == "True") {
                    response.body()?.let { movies.add(it) }
                }
            } catch (e: Exception) {
                Log.e("MovieRepository", "Error fetching movie: $title", e)
                continue
            }
        }

        return movies
    }

    suspend fun getMovieDetails(searchMovies: List<com.dev.moviecatalog.model.SearchMovie>): List<Movie> {
        val detailedMovies = mutableListOf<Movie>()

        for (searchMovie in searchMovies) {
            try {
                val response = getMovieById(searchMovie.imdbID)
                if (response.isSuccessful && response.body()?.response == "True") {
                    response.body()?.let { detailedMovies.add(it) }
                }
            } catch (e: Exception) {
                Log.e("MovieRepository", "Error fetching movie details: ${searchMovie.imdbID}", e)
                continue
            }
        }

        return detailedMovies
    }
}