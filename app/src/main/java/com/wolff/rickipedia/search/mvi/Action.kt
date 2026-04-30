package com.wolff.rickipedia.search.mvi

import com.wolff.rickipedia.mvi.BaseAction
import com.wolff.rickipedia.service.character.api.Character

sealed class Action : BaseAction {
    data class Search(val query: String) : Action()
    data class SelectCharacter(val character: Character) : Action()
}
