package com.wolff.rickipedia.datastores.api

import com.wolff.rickipedia.service.character.api.Character
import kotlinx.coroutines.flow.StateFlow

interface SelectedCharacterStore {
    val selected: StateFlow<Character?>
    fun select(character: Character)
}