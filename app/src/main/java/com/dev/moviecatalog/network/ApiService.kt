package com.dev.moviecatalog.network
import com.dev.moviecatalog.model.Movie
import com.dev.moviecatalog.model.SearchResponse
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query

interface ApiService {
    @GET("/")
    suspend fun searchMovies(@Query("s") searchTitle: String, @Query("apikey") apiKey: String, @Query("type") type: String = "movie", @Query("page") page: Int = 1): Response<SearchResponse>

    @GET("/")
    suspend fun getMovieByTitle(
        @Query("t") title: String,
        @Query("apikey") apiKey: String,
        @Query("y") year: String? = null,
        @Query("plot") plot: String = "full"
    ): Response<Movie>

    @GET("/")
    suspend fun getMovieById(
        @Query("i") imdbId: String,
        @Query("apikey") apiKey: String,
        @Query("plot") plot: String = "full"
    ): Response<Movie>

    companion object {
        private const val BASE_URL = "https://www.omdbapi.com/"

        fun create(): ApiService {
            val retrofit = Retrofit.Builder()
                .baseUrl(BASE_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .build()

            return retrofit.create(ApiService::class.java)
        }
    }
}