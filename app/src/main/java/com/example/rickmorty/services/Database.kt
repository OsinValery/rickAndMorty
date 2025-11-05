package com.example.rickmorty.services

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.rickmorty.characters.db.CharactersDao
import com.example.rickmorty.characters.db.CharactersFiltersResultsDao
import com.example.rickmorty.characters.models.CharacterDB
import com.example.rickmorty.characters.models.CharactersFilterResult

@Database(entities = [CharacterDB::class, CharactersFilterResult::class], version = 1)
abstract class CharactersDatabase : RoomDatabase() {
    abstract fun charactersDao(): CharactersDao
    abstract fun filterResultDao(): CharactersFiltersResultsDao
}