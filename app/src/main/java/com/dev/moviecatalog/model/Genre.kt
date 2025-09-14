package com.dev.moviecatalog.model
data class Genre(
    val name: String
) {
    companion object {

        val DEFAULT_GENRES = listOf(
            Genre("Action"),
            Genre("Adventure"),
            Genre("Comedy"),
            Genre("Drama"),
            Genre("Horror"),
            Genre("Romance"),
            Genre("Thriller"),
            Genre("Sci-Fi"),
            Genre("Fantasy"),
            Genre("Animation"),
            Genre("Crime"),
            Genre("Documentary"),
            Genre("Family"),
            Genre("Mystery"),
            Genre("War"),
            Genre("Western"),
            Genre("Musical"),
            Genre("Biography"),
            Genre("History"),
            Genre("Sport")
        )

        fun extractGenresFromMovies(movies: List<Movie>): List<Genre> {
            return movies
                .flatMap { it.getGenreList() }
                .distinct()
                .sorted()
                .map { Genre(it) }
        }
    }
}