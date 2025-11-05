package com.example.rickmorty.characters.models

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(indices = [
    Index(value = ["page", "name", "status", "species","type", "gender",], unique = true)
])
class CharactersFilterResult (
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val page: Int,
    val name: String?,
    val status: String?,
    val species: String?,
    val type: String?,
    val gender: String?,
    val results: String,
    val count: Int,
    val creationTime: String
) {
    val resultsList: List<Int> get() = results.split(",").map { it.toInt() }
}

data class FilterResult(
    val results: String,
    val creationTime: String,
    val count: Int
) {
    val resultsList: List<Int> get() = results.split(",").map { it.toInt() }
}