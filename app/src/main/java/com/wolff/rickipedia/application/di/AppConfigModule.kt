package com.wolff.rickipedia.application.di

import android.content.Context
import com.wolff.rickipedia.application.AppConfig
import com.wolff.rickipedia.application.AppConfigImpl
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
object AppConfigModule {

    @Provides
    internal fun provideAppConfig(@ApplicationContext context: Context): AppConfig =
        AppConfigImpl(context)
}
