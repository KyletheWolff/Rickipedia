package com.wolff.rickipedia.search.mvi

import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.wolff.rickipedia.mvi.BaseViewModel
import com.wolff.rickipedia.service.character.api.Character
import com.wolff.rickipedia.service.character.api.CharacterStore
import com.wolff.rickipedia.datastores.api.SelectedCharacterStore
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import javax.inject.Inject

@HiltViewModel
class SearchViewModel @Inject constructor(
    private val characterStore: CharacterStore,
    private val selectedCharacterStore: SelectedCharacterStore
) : BaseViewModel<State, Action>(State()) {

    private val _searchState = MutableStateFlow(CharacterSearchState())

    // Normally I would keep State the only exposed state but since we are using the paging 3
    // library from Google we have to expose the characters list as a separate flow
    @OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
    val characters: Flow<PagingData<Character>> = _searchState
        .debounce(500L)
        .distinctUntilChanged()
        .flatMapLatest { state ->
            characterStore.searchCharacters(
                name = state.name,
                status = state.status,
                species = state.species,
                type = state.type
            )
        }
        .cachedIn(viewModelScope)

    override fun handleAction(action: Action) {
        when (action) {
            is Action.Search -> _searchState.value = CharacterSearchState(name = action.query)
            is Action.SelectCharacter -> selectedCharacterStore.select(action.character)
        }
    }
}
