package com.wolff.rickipedia.search.mvi

import com.wolff.rickipedia.mvi.BaseState

// Because we are using the paging library we have not had to use our standard State class yet,
// but I have included it here for demonstration purposes and in case we want to add more state
// the currentQuery is not currently being used
data class State(
    val currentQuery: String = ""
) : BaseState

data class CharacterSearchState(
    val name: String = "",
    val status: String? = null,
    val species: String? = null,
    val type: String? = null
)