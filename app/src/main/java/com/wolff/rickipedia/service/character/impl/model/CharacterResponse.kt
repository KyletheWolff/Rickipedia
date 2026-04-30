package com.wolff.rickipedia.service.character.impl.model

import com.wolff.rickipedia.service.character.api.Character
import com.wolff.rickipedia.service.character.api.LocationEndpoint
import com.wolff.rickipedia.service.character.api.Origin
import kotlinx.serialization.Serializable


@Serializable
internal data class CharacterResponse(
    val info: Info,
    val results: List<CharacterItemResponse>
)

@Serializable
internal data class Info(
    val count: Int,
    val pages: Int,
    val next: String?,
    val prev: String?
)

@Serializable
internal data class CharacterItemResponse(
    val id: Int,
    val name: String,
    val status: String,
    val species: String,
    val type: String,
    val gender: String,
    val origin: OriginResponse,
    val location: LocationEndpointResponse,
    val image: String,
    val episode: List<String>,
    val url: String,
    val created: String
)

@Serializable
internal data class OriginResponse(val name: String, val url: String)

@Serializable
internal data class LocationEndpointResponse(val name: String, val url: String)

internal fun CharacterItemResponse.toDomain(): Character = Character(
    id = id,
    name = name,
    status = status,
    species = species,
    type = type,
    gender = gender,
    origin = Origin(origin.name, origin.url),
    locationEndpoint = LocationEndpoint(location.name, location.url),
    image = image,
    episodes = episode,
    url = url,
    created = created
)