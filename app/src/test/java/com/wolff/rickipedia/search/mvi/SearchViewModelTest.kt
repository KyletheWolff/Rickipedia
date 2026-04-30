package com.wolff.rickipedia.search.mvi

import androidx.paging.PagingData
import com.wolff.rickipedia.service.character.api.Character
import com.wolff.rickipedia.service.character.api.CharacterStore
import com.wolff.rickipedia.service.character.api.LocationEndpoint
import com.wolff.rickipedia.service.character.api.Origin
import com.wolff.rickipedia.datastores.api.SelectedCharacterStore
import io.mockk.coEvery
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.Runs
import io.mockk.coVerify
import io.mockk.verify
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SearchViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()
    private val characterStore = mockk<CharacterStore>()
    private val selectedCharacterStore = mockk<SelectedCharacterStore>()
    private lateinit var viewModel: SearchViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        coEvery { characterStore.searchCharacters(any(), any(), any(), any()) } returns flowOf(PagingData.empty())
        viewModel = SearchViewModel(characterStore, selectedCharacterStore)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `Given there is a character, when select character action is called, then the store saves the data`() = runTest {
        val character = mockCharacter()
        every { selectedCharacterStore.select(character) } just Runs

        viewModel.dispatchAction(Action.SelectCharacter(character))

        verify { selectedCharacterStore.select(character) }
    }

    @Test
    fun `Given we are on the search screen, when search action is dispatched, then the store searches for characters`() = runTest {
        val sharedDispatcher = UnconfinedTestDispatcher(testScheduler)
        Dispatchers.setMain(sharedDispatcher)
        val searchViewModel = SearchViewModel(characterStore, selectedCharacterStore)

        backgroundScope.launch(sharedDispatcher) {
            searchViewModel.characters.collect {}
        }

        searchViewModel.dispatchAction(Action.Search("rick"))
        advanceTimeBy(600L)

        coVerify { characterStore.searchCharacters(name = "rick", any(), any(), any()) }
    }
}

internal fun mockCharacter() = Character(
    id = 1,
    name = "Rick Sanchez",
    status = "Alive",
    species = "Human",
    type = "",
    gender = "Male",
    origin = Origin(name = "Earth", url = "earth_url"),
    locationEndpoint = LocationEndpoint(name = "Earth", url = "earth_url"),
    image = "image_url",
    episodes = listOf("ep1"),
    url = "char_url",
    created = "2017-11-04T18:48:46.250Z"
)
