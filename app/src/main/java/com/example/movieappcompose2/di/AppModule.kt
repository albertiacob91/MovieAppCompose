package com.example.movieappcompose2.di

import android.content.Context
import androidx.room.Room
import com.example.movieappcompose2.data.Util
import com.example.movieappcompose2.data.local.MIGRATION_1_2
import com.example.movieappcompose2.data.local.MIGRATION_2_3
import com.example.movieappcompose2.data.local.MIGRATION_3_4
import com.example.movieappcompose2.data.local.MIGRATION_4_5
import com.example.movieappcompose2.data.local.MIGRATION_5_6
import com.example.movieappcompose2.data.local.MIGRATION_6_7
import com.example.movieappcompose2.data.local.MIGRATION_7_8
import com.example.movieappcompose2.data.local.MovieDatabase
import com.example.movieappcompose2.data.remote.TmdbApi
import com.example.movieappcompose2.data.repository.MovieRepositoryImpl
import com.example.movieappcompose2.domain.repository.MovieRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import okhttp3.Cache
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides @Singleton
    fun provideOkHttp(@ApplicationContext ctx: Context): OkHttpClient {
        val cache = Cache(ctx.cacheDir, 10L * 1024 * 1024)
        val logging = HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BASIC }
        return OkHttpClient.Builder().cache(cache).addInterceptor(logging).build()
    }

    @Provides @Singleton
    fun provideRetrofit(client: OkHttpClient): Retrofit =
        Retrofit.Builder()
            .baseUrl(Util.TMDB_BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

    @Provides @Singleton
    fun provideApi(retrofit: Retrofit): TmdbApi =
        retrofit.create(TmdbApi::class.java)

    @Provides @Singleton
    fun provideDb(@ApplicationContext ctx: Context): MovieDatabase =
        Room.databaseBuilder(ctx, MovieDatabase::class.java, "movies.db")
            .addMigrations(
                MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4,
                MIGRATION_4_5, MIGRATION_5_6, MIGRATION_6_7,
                MIGRATION_7_8 // 🆕
            )
            .build()

    @Provides @Singleton
    fun provideRepository(
        api: TmdbApi,
        db: MovieDatabase,
        crash: com.example.movieappcompose2.core.crash.CrashReporter
    ): MovieRepository = MovieRepositoryImpl(api, db, crash)


}
