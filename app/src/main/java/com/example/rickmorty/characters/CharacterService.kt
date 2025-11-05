package com.example.rickmorty.characters

import com.example.rickmorty.characters.models.CharacterInfo
import com.google.gson.annotations.SerializedName
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query
import retrofit2.http.QueryMap

interface  CharecterApi {
    @GET("character/{id}")
    suspend fun requestCharacterInfo(@Path("id") id: String): Response<CharacterInfo>

    @GET("character/")
    suspend fun requestCharacters(@Query("page") page: Int): Response<CharactersInfo>

    @GET("character/")
    suspend fun requestCharactersFiltered(@QueryMap() filter: Map<String ,Any>): Response<CharactersInfo>
}


data class CharactersInfo(
    @SerializedName("info") val pagesInfo: PagesInfo,
    @SerializedName("results") val characters: List<CharacterInfo>
)

data class PagesInfo (
    @SerializedName("count") val itemsCount: Int,
    @SerializedName("pages") val pagesCount: Int,
    @SerializedName("next") val nextPageUrl : String?,
    @SerializedName("prev") val prevPageUrl: String?,
)





