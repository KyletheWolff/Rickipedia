package com.wolff.rickipedia.service.character.impl.paging

import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.wolff.rickipedia.service.character.impl.CharacterService
import com.wolff.rickipedia.service.character.impl.model.toDomain
import com.wolff.rickipedia.service.character.api.Character
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.delay

// Internal to the data layer nothing outside this module needs to know
// this exists. The store exposes Flow<PagingData<Character>>, not this.
internal class CharacterPagingSource(
    private val service: CharacterService,
    private val dispatcher: CoroutineDispatcher,
    private val name: String,
    private val status: String?,
    private val species: String?,
    private val type: String?
) : PagingSource<Int, Character>() {

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, Character> {
        val page = params.key ?: 1

        // Adding a delay to throttle requests and prevent hitting API rate limits during rapid scrolling.
        if (page > 1) delay(500L)

        return try {
            val response = with(dispatcher) {
                service.searchCharacters(
                    page = page,
                    name = name,
                    status = status,
                    species = species,
                    type = type
                )
            }

            if (response.isSuccessful) {
                val body = response.body()!!
                LoadResult.Page(
                    data = body.results.map { it.toDomain() },
                    prevKey = if (page == 1) null else page - 1,
                    nextKey = if (page < body.info.pages) page + 1 else null
                )
            } else {
                LoadResult.Error(Exception("API error: ${response.code()}"))
            }
        } catch (e: Exception) {
            LoadResult.Error(e)
        }
    }

    override fun getRefreshKey(state: PagingState<Int, Character>): Int? {
        return state.anchorPosition?.let { anchor ->
            state.closestPageToPosition(anchor)?.prevKey?.plus(1)
                ?: state.closestPageToPosition(anchor)?.nextKey?.minus(1)
        }
    }
}
