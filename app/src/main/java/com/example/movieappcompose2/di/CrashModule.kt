package com.example.movieappcompose2.di

import com.example.movieappcompose2.core.crash.CrashReporter
import com.example.movieappcompose2.core.crash.FirebaseCrashReporter
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object CrashModule {

    @Provides @Singleton
    fun provideCrashReporter(): CrashReporter = FirebaseCrashReporter()
}
