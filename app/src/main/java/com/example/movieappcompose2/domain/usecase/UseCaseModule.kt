// di/UseCaseModule.kt
package com.example.movieappcompose2.di

import com.example.movieappcompose2.domain.repository.MovieRepository
import com.example.movieappcompose2.domain.usecase.*
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object UseCaseModule {

    @Provides @Singleton
    fun provideUseCases(repo: MovieRepository): UseCases = UseCases(
        // nuevos
        feedFlow = FeedFlow(repo),
        refreshFeed = RefreshFeed(repo),
        loadPage = LoadPage(repo),
        trimFeed = TrimFeed(repo),


        // existentes
        getRecents = GetRecentsPaging(repo),
        getFavorites = GetFavoritesPaging(repo),
        toggleFav = ToggleFavorite(repo),
        markOpened = MarkOpened(repo),
        runtime = Runtime(repo),
        saveSearch = SaveSearchQuery(repo),
        recentSearches = RecentSearches(repo),
        clearSearchHistory = ClearSearchHistory(repo)
    )
}
