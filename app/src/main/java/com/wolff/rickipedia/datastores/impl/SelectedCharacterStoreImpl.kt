package com.wolff.rickipedia.datastores.impl

import com.wolff.rickipedia.datastores.api.SelectedCharacterStore
import com.wolff.rickipedia.service.character.api.Character
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

internal class SelectedCharacterStoreImpl : SelectedCharacterStore {
    private val _selected = MutableStateFlow<Character?>(null)
    override val selected: StateFlow<Character?> = _selected.asStateFlow()

    override fun select(character: Character) {
        _selected.value = character
    }
}