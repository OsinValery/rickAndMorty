package com.example.rickmorty.characters.models

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class CharacterDB(
    @PrimaryKey(autoGenerate = false) val id: Int,
    val name: String,
    val status: String,
    val species: String,
    val type: String,
    val gender: String,
    val imageUrl: String,
    val characterLink: String,
    @Embedded(prefix = "origin_") val origin: Place,
    @Embedded(prefix = "location_") val location: Place,
    val episodes: String,
    val creationTime: String
) {
    val episodesList: List<String> get() = episodes.split(",")
}
