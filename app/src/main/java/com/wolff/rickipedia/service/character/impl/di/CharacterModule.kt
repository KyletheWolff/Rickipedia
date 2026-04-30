package com.wolff.rickipedia.service.character.impl.di

import com.wolff.rickipedia.di.IoDispatcher
import com.wolff.rickipedia.network.Host
import com.wolff.rickipedia.network.factory.RetrofitFactory
import com.wolff.rickipedia.service.character.api.CharacterStore
import com.wolff.rickipedia.datastores.api.SelectedCharacterStore
import com.wolff.rickipedia.service.character.impl.CharacterService
import com.wolff.rickipedia.service.character.impl.CharacterStoreImpl
import com.wolff.rickipedia.datastores.impl.SelectedCharacterStoreImpl
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineDispatcher
import retrofit2.create
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
class CharacterModule {

    @Provides
    @Singleton
    internal fun provideCharacterService(retrofitFactory: RetrofitFactory): CharacterService =
        retrofitFactory.retrofit(Host.COM.baseUrl).create<CharacterService>()

    @Provides
    @Singleton
    internal fun provideCharacterStore(
        characterService: CharacterService,
        @IoDispatcher ioDispatcher: CoroutineDispatcher
    ): CharacterStore =
        CharacterStoreImpl(characterService = characterService, ioDispatcher = ioDispatcher)

    @Provides
    @Singleton
    internal fun provideSelectedCharacterStore(): SelectedCharacterStore =
        SelectedCharacterStoreImpl()
}