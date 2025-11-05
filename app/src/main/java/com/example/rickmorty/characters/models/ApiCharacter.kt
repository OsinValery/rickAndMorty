package com.example.rickmorty.characters.models

import com.google.gson.annotations.SerializedName

data class CharacterInfo(
    @SerializedName("id") val id: Int,
    @SerializedName("name") val name: String,
    @SerializedName("status") val status: String,
    @SerializedName("species") val species: String,
    @SerializedName("type") val type: String,
    @SerializedName("gender") val gender: String,
    @SerializedName("image") val imageUrl: String,
    @SerializedName("url") val characterLink: String,
    @SerializedName("created") val recordCreationDate: String,
    @SerializedName("origin") val origin: BreafOriginInfo,
    @SerializedName("location") val location: BreafLocationInfo,
    @SerializedName("episode") val episodes: List<String>,
)

data class BreafOriginInfo (
    @SerializedName("name") val name: String?,
    @SerializedName("url") val url: String?,
)

data class BreafLocationInfo(
    @SerializedName("name") val name: String?,
    @SerializedName("url") val url: String?,
)
