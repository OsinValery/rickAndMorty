package com.example.rickmorty.characters.models

data class Character(
    val id: Int,
    val name: String,
    val status: String,
    val species: String,
    val type: String,
    val gender: String,
    val imageUrl: String,
    val characterLink: String,
    val origin: Place,
    val location: Place,
    val episodes: List<String>,
)

data class Place (
    val name: String?,
    val url: String?,
)

