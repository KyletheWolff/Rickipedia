package com.wolff.rickipedia.service.character.impl

import com.wolff.rickipedia.service.character.impl.model.CharacterResponse
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

private const val BASE_PATH = "/api/character"

internal interface CharacterService {

    @GET("$BASE_PATH/")
    suspend fun searchCharacters(
        @Query("page") page: Int = 1,
        @Query("name") name: String,
        @Query("status") status: String?,
        @Query("species") species: String?,
        @Query("type") type: String?
    ): Response<CharacterResponse>
}
