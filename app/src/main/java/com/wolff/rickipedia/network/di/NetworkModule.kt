package com.wolff.rickipedia.network.di

import com.wolff.rickipedia.application.AppConfig
import com.wolff.rickipedia.network.factory.RetrofitFactory
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    fun provideRetrofitFactory(
        appConfig: AppConfig
    ): RetrofitFactory {
        return RetrofitFactory(appConfig = appConfig)
    }
}
