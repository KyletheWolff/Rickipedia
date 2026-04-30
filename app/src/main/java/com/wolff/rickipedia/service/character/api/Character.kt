package com.wolff.rickipedia.service.character.api

data class Character(
    val id: Int,
    val name: String,
    val status: String,
    val species: String,
    val type: String,
    val gender: String,
    val origin: Origin,
    val locationEndpoint: LocationEndpoint,
    val image: String,
    val episodes: List<String>,
    val url: String,
    val created: String
)

data class Origin(val name: String, val url: String)

data class LocationEndpoint(val name: String, val url: String)