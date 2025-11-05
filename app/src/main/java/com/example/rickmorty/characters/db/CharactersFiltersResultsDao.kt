package com.example.rickmorty.characters.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.rickmorty.characters.models.CharactersFilterResult
import com.example.rickmorty.characters.models.FilterResult

@Dao
interface CharactersFiltersResultsDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(filterResult: CharactersFilterResult)

    @Query("""
        SELECT results, creationTime, count FROM CharactersFilterResult WHERE 
        page = :page AND name = :name AND status = :status AND species = :species AND 
        type = :type AND gender = :gender
        """)
    suspend fun select(page: Int, name: String?, status: String?, species: String?, type: String?, gender: String?,) : List<FilterResult>
}