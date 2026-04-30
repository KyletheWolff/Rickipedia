package com.wolff.rickipedia.service.character.impl

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import com.wolff.rickipedia.di.IoDispatcher
import com.wolff.rickipedia.service.character.api.Character
import com.wolff.rickipedia.service.character.api.CharacterStore
import com.wolff.rickipedia.service.character.impl.paging.CharacterPagingSource
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow

internal class CharacterStoreImpl(
    private val characterService: CharacterService,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher
) : CharacterStore {

    override suspend fun searchCharacters(
        name: String,
        status: String?,
        species: String?,
        type: String?
    ): Flow<PagingData<Character>> {
        return Pager(
            config = PagingConfig(
                pageSize = 20,
                prefetchDistance = 10,
                enablePlaceholders = false
            ),
            pagingSourceFactory = {
                CharacterPagingSource(
                    service = characterService,
                    dispatcher = ioDispatcher,
                    name = name,
                    status = status,
                    species = species,
                    type = type
                )
            }
        ).flow
    }
}
