package com.example.rickmorty.characters.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.RawQuery
import androidx.sqlite.db.SimpleSQLiteQuery
import androidx.sqlite.db.SupportSQLiteQuery
import com.example.rickmorty.characters.models.CharacterDB

@Dao
interface CharactersDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCharacters(characters: List<CharacterDB>)

    @Query("SELECT * FROM CharacterDB")
    suspend fun findCharacters(): List<CharacterDB>

    @RawQuery(observedEntities = [CharacterDB::class])
    suspend fun findCharactersFiltered(query: SupportSQLiteQuery): List<CharacterDB>

    @Query("SELECT * FROM CharacterDB WHERE id IN (:indexes)")
    suspend fun findCharactersIndexed(indexes: List<Int>) : List<CharacterDB>

    @Query("SELECT * FROM CharacterDB WHERE id = :id")
    suspend fun findCharacter(id: Int) : CharacterDB?
}

// for filters
fun buildDynamicQuery(map: Map<String, Any?>): SupportSQLiteQuery {
    val args: MutableList<Any?> = mutableListOf()
    val conditions = map.mapNotNull { (field, value) ->
        when (value) {
            is String -> {
                args.add(value)
                return@mapNotNull "$field LIKE ?"
            }
            is Int -> {
                args.add(value)
                return@mapNotNull "$field = ?"
            }
            else -> null
        }
    }.joinToString(" AND ")

    return SimpleSQLiteQuery("SELECT * FROM CharacterDB WHERE $conditions", args.toTypedArray())
}