package com.dev.moviecatalog.model

import com.google.gson.annotations.SerializedName

data class Movie(
    @SerializedName("Title")
    val title: String,

    @SerializedName("Year")
    val year: String,

    @SerializedName("Rated")
    val rated: String,

    @SerializedName("Released")
    val released: String,

    @SerializedName("Runtime")
    val runtime: String,

    @SerializedName("Genre")
    val genre: String,

    @SerializedName("Director")
    val director: String,

    @SerializedName("Writer")
    val writer: String,

    @SerializedName("Actors")
    val actors: String,

    @SerializedName("Plot")
    val plot: String,

    @SerializedName("Language")
    val language: String,

    @SerializedName("Country")
    val country: String,

    @SerializedName("Awards")
    val awards: String,

    @SerializedName("Poster")
    val poster: String,

    @SerializedName("Ratings")
    val ratings: List<Rating>? = null,

    @SerializedName("Metascore")
    val metascore: String,

    @SerializedName("imdbRating")
    val imdbRating: String,

    @SerializedName("imdbVotes")
    val imdbVotes: String,

    @SerializedName("imdbID")
    val imdbID: String,

    @SerializedName("Type")
    val type: String,

    @SerializedName("DVD")
    val dvd: String,

    @SerializedName("BoxOffice")
    val boxOffice: String,

    @SerializedName("Production")
    val production: String,

    @SerializedName("Website")
    val website: String,

    @SerializedName("Response")
    val response: String
) {
    fun getPosterUrl(): String {
        return if (poster != "N/A") poster else ""
    }

    fun getFormattedRating(): String {
        return if (imdbRating != "N/A") imdbRating else "0.0"
    }

    fun getGenreList(): List<String> {
        return genre.split(", ").map { it.trim() }
    }

    fun getPrimaryGenre(): String {
        return getGenreList().firstOrNull() ?: "PELÍCULA"
    }
}

data class Rating(
    @SerializedName("Source")
    val source: String,

    @SerializedName("Value")
    val value: String
)

data class SearchResponse(
    @SerializedName("Search")
    val search: List<SearchMovie>? = null,

    @SerializedName("totalResults")
    val totalResults: String,

    @SerializedName("Response")
    val response: String,

    @SerializedName("Error")
    val error: String? = null
)

data class SearchMovie(
    @SerializedName("Title")
    val title: String,

    @SerializedName("Year")
    val year: String,

    @SerializedName("imdbID")
    val imdbID: String,

    @SerializedName("Type")
    val type: String,

    @SerializedName("Poster")
    val poster: String
)