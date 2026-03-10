// data/remote/TmdbApi.kt
package com.example.movieappcompose2.data.remote

import com.example.movieappcompose2.BuildConfig
import com.example.movieappcompose2.data.remote.dto.CreditsDto
import com.example.movieappcompose2.data.remote.dto.MovieDetailsDto
import com.example.movieappcompose2.data.remote.dto.MoviePageDto
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

// ...imports existentes...

interface TmdbApi {

    @GET("movie/popular")
    suspend fun getPopular(
        @Query("page") page: Int,
        @Query("api_key") apiKey: String = BuildConfig.TMDB_API_KEY,
        @Query("language") language: String = "es-ES"
    ): MoviePageDto

    @GET("search/movie")
    suspend fun searchMovies(
        @Query("query") query: String,
        @Query("page") page: Int,
        @Query("api_key") apiKey: String = BuildConfig.TMDB_API_KEY,
        @Query("language") language: String = "es-ES",
        @Query("include_adult") includeAdult: Boolean = false
    ): MoviePageDto

    @GET("movie/{id}")
    suspend fun getMovieDetails(
        @Path("id") id: Long,
        @Query("api_key") apiKey: String = BuildConfig.TMDB_API_KEY,
        @Query("language") language: String = "es-ES"
    ): MovieDetailsDto

    @GET("movie/{id}/credits")
    suspend fun getMovieCredits(
        @Path("id") id: Long,
        @Query("api_key") apiKey: String = BuildConfig.TMDB_API_KEY,
        @Query("language") language: String = "es-ES"
    ): CreditsDto

    // 🆕 Estrenos (cartelera)
    @GET("movie/now_playing")
    suspend fun getNowPlaying(
        @Query("page") page: Int,
        @Query("api_key") apiKey: String = BuildConfig.TMDB_API_KEY,
        @Query("language") language: String = "es-ES"
    ): MoviePageDto
}
