package com.wolff.rickipedia.detail.mvi

import com.wolff.rickipedia.mvi.BaseState
import com.wolff.rickipedia.service.character.api.Character

data class State(
    val character: Character? = null
) : BaseState
