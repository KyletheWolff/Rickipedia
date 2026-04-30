package com.wolff.rickipedia.detail.mvi

import com.wolff.rickipedia.mvi.BaseViewModel
import com.wolff.rickipedia.datastores.api.SelectedCharacterStore
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class DetailViewModel @Inject constructor(
    private val selectedCharacterStore: SelectedCharacterStore
) : BaseViewModel<State, Action>(State()) {

    init {
        updateState { copy(character = selectedCharacterStore.selected.value) }
    }

    override fun handleAction(action: Action) = Unit
}
