package com.wolff.rickipedia.service.character.impl.paging

import androidx.paging.PagingSource.LoadParams
import androidx.paging.PagingSource.LoadResult
import com.wolff.rickipedia.service.character.impl.CharacterService
import com.wolff.rickipedia.service.character.impl.model.CharacterResponse
import com.wolff.rickipedia.service.character.impl.model.CharacterItemResponse
import com.wolff.rickipedia.service.character.impl.model.Info
import com.wolff.rickipedia.service.character.impl.model.LocationEndpointResponse
import com.wolff.rickipedia.service.character.impl.model.OriginResponse
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.Response

@OptIn(ExperimentalCoroutinesApi::class)
class CharacterPagingSourceTest {

    private val testDispatcher = UnconfinedTestDispatcher()
    private val service = mockk<CharacterService>()
    private val pagingSource = CharacterPagingSource(
        service = service,
        dispatcher = testDispatcher,
        name = "rick",
        status = null,
        species = null,
        type = null
    )

    @Test
    fun `Given we want page 1, when we load successfully, then we should have page 2 for next key`() = runTest {
        coEvery {
            service.searchCharacters(page = 1, any(), any(), any(), any())
        } returns Response.success(mockCharacterResponse())

        val result = pagingSource.load(LoadParams.Refresh(key = 1, loadSize = 20, placeholdersEnabled = false))

        assertTrue(result is LoadResult.Page)
        val page = result as LoadResult.Page
        assertEquals(1, page.data.size)
        assertEquals("Rick Sanchez", page.data.first().name)
        assertEquals(null, page.prevKey)
        assertEquals(2, page.nextKey)
    }

    @Test
    fun `Given we want page 1, when a network error occurs, then the result is Error`() = runTest {
        coEvery {
            service.searchCharacters(page = 1, any(), any(), any(), any())
        } throws Exception("Network failure")

        val result = pagingSource.load(LoadParams.Refresh(key = 1, loadSize = 20, placeholdersEnabled = false))

        assertTrue(result is LoadResult.Error)
    }

    @Test
    fun `Given we want page 2, when a response error occurs, then the result is Error`() = runTest {
        coEvery {
            service.searchCharacters(page = 2, any(), any(), any(), any())
        } returns Response.error(429, "Rate limited".toResponseBody(null))

        val result = pagingSource.load(LoadParams.Append(key = 2, loadSize = 20, placeholdersEnabled = false))

        assertTrue(result is LoadResult.Error)
    }

    @Test
    fun `Given we want page 5, when calling load on the last page, then the result expected is null for next key`() = runTest {
        coEvery {
            service.searchCharacters(page = 5, any(), any(), any(), any())
        } returns Response.success(mockCharacterResponse())

        val result = pagingSource.load(LoadParams.Append(key = 5, loadSize = 20, placeholdersEnabled = false))

        assertTrue(result is LoadResult.Page)
        val page = result as LoadResult.Page
        assertEquals(null, page.nextKey)
    }

    private fun mockCharacterResponse(pages: Int = 5): CharacterResponse = CharacterResponse(
        info = Info(count = 100, pages = pages, next = "next_url", prev = null),
        results = listOf(
            CharacterItemResponse(
                id = 1,
                name = "Rick Sanchez",
                status = "Alive",
                species = "Human",
                type = "",
                gender = "Male",
                origin = OriginResponse(name = "Earth", url = "earth_url"),
                location = LocationEndpointResponse(name = "Earth", url = "earth_url"),
                image = "image_url",
                episode = listOf("ep1"),
                url = "char_url",
                created = "2017-11-04T18:48:46.250Z"
            )
        )
    )
}
