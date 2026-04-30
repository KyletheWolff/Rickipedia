package com.wolff.rickipedia.service.character.api

import androidx.paging.PagingData
import kotlinx.coroutines.flow.Flow

interface CharacterStore {
    suspend fun searchCharacters(
        name: String,
        status: String? = null,
        species: String? = null,
        type: String? = null
    ): Flow<PagingData<Character>>
}
