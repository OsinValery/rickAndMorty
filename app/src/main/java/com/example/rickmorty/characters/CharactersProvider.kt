package com.example.rickmorty.characters

import com.example.rickmorty.characters.db.buildDynamicQuery
import com.example.rickmorty.characters.models.Character
import com.example.rickmorty.characters.models.CharacterDB
import com.example.rickmorty.characters.models.CharacterInfo
import com.example.rickmorty.characters.models.CharactersFilterResult
import com.example.rickmorty.characters.models.Place
import com.example.rickmorty.services.CharactersDatabase
import java.time.ZoneOffset
import java.time.ZonedDateTime
import java.time.Duration


class CharactersProvider(val api: CharecterApi, val database: CharactersDatabase) {
    private val freshTime = Duration.ofHours(3)
    private val pagination = 20

    /**
     * takes value from database if it is fresh, else takes data from api and saves result in db
     * @return character info. field "result" = emptyList if no data found
     */
    suspend fun fetchCharacters(page: Int = 1) : FetchResult<List<Character>> {
        val result = database.charactersDao().findCharacters()
        val paginatedResult = result.getPaginated(page, pagination)
        var hasUnfresh = false
        val currentUtcTime = ZonedDateTime.now(ZoneOffset.UTC)

        paginatedResult.forEach {
            val creation = ZonedDateTime.parse(it.creationTime)
            if (Duration.between(creation,currentUtcTime) > freshTime) hasUnfresh = true
        }
        if (!hasUnfresh) {
            val count = (result.size + pagination - 1) / pagination
            return FetchResult(count, paginatedResult.map{dbToUI(it)} )
        }

        lateinit var fromApi: FetchResult<List<Character>>
        try {
            fromApi = fetchCharactersFromApi(page)
        } catch (_: Exception) {
            val count = (result.size + pagination - 1) / pagination
            return FetchResult(count, paginatedResult.map{dbToUI(it)} )
        }
        val t = ZonedDateTime.now(ZoneOffset.UTC).toString()
        fromApi.result.apply {
            database.charactersDao().insertCharacters(map{UIToDb(it, t)})
        }
        return fromApi
    }

    /**
     * takes value from database if it is fresh, else takes data from api and saves result in db
     * @return character info. field "result" = emptyList if no data found
     */
    suspend fun fetchCharactersFiltered(page: Int = 1, filter: Filter) : FetchResult<List<Character>> {
        if (filter.isEmpty) return fetchCharacters(page)
        val filterMap = filter.filterMap
        filterMap["page"] = page

        val result = database.filterResultDao().select(page,filter.name,
            filter.status,filter.species, filter.type, filter.gender)
        val currentUtcTime = ZonedDateTime.now(ZoneOffset.UTC)
        val freshResult = result.firstOrNull {
            val creation = ZonedDateTime.parse(it.creationTime)
            return@firstOrNull (Duration.between(creation,currentUtcTime) < freshTime)
        }
        if (freshResult != null) {
            val indexes = freshResult.resultsList
            val items = database.charactersDao().findCharactersIndexed(indexes)
            return FetchResult(freshResult.count, items.map{dbToUI(it)})
        }

        lateinit var fromApi: FetchResult<List<Character>>
        try {
            fromApi = fetchCharactersFilteredFromApi(page, filter)
        } catch (_: Exception) {
            val mostActual = result.maxByOrNull { ZonedDateTime.parse(it.creationTime) }
            if (mostActual != null) {
                val items = database.charactersDao().findCharactersIndexed(mostActual.resultsList)
                return FetchResult(mostActual.count, items.map{dbToUI(it)})
            } else {
                val query = buildDynamicQuery(filterMap)
                val filtredItems = database.charactersDao().findCharactersFiltered(query)
                val paginatedItems = filtredItems.getPaginated(page, pagination)
                val count = (filtredItems.size + pagination - 1) / pagination
                return FetchResult(count, paginatedItems.map { dbToUI(it) })
            }
        }

        keepFilteredResultsFromApi(fromApi, page, filter)
        return fromApi
    }

    /**
     * takes data from api (ignore db) and saves result db if found
     * @return character info. field "result" = emptyList if no data found
     */
    suspend fun forcedFetchCharactersFiltered(page: Int = 1, filter: Filter) : FetchResult<List<Character>> {
        val filterMap = filter.filterMap
        filterMap["page"] = page

        lateinit var fromApi: FetchResult<List<Character>>
        try {
            fromApi = if (filter.isEmpty) fetchCharactersFromApi(page)
                else fetchCharactersFilteredFromApi(page, filter)
        } catch (_: Exception) {
            return FetchResult(0, listOf())
        }

        keepFilteredResultsFromApi(fromApi, page, filter)
        return fromApi
    }

    /**
     * takes value from database if it is fresh, else takes data from api and saves result in db
     * @param id id of character
     * @return character info. field "result" = null if no data found
     */
    suspend fun fetchCharacter(id: String) : FetchResult<Character?> {
        val id = id.toInt()
        val dao = database.charactersDao()
        val result = dao.findCharacter(id)
        var isActual = false
        result?.apply {
            val currentUtcTime = ZonedDateTime.now(ZoneOffset.UTC)
            val creation = ZonedDateTime.parse(creationTime)
            if (Duration.between(creation,currentUtcTime) <= freshTime) isActual = true
        }

        if (isActual) return FetchResult(1, dbToUI(result!!))
        lateinit var fromApi: FetchResult<Character?>
        try {
            fromApi = fetchCharacterFromApi("$id")
        } catch (_: Exception) {
            return if (result == null) FetchResult(0, null)
            else FetchResult(1, dbToUI(result))
        }
        fromApi.result?.apply {
            val t = ZonedDateTime.now(ZoneOffset.UTC).toString()
            dao.insertCharacters(listOf(UIToDb(this, t)))
        }
        return FetchResult(0, null)
    }

    /**
     * takes value from api (ignore db) and saves result db if found
     * @param id id of character
     * @return character info. field "result" = null if no data found
     */
    suspend fun forceFetchCharacter(id: String): FetchResult<Character?> {
        lateinit var fromApi: FetchResult<Character?>
        try {
            fromApi = fetchCharacterFromApi(id)
        } catch (_: Exception) {
            return FetchResult(0, null)
        }
        fromApi.result?.apply {
            val t = ZonedDateTime.now(ZoneOffset.UTC).toString()
            val dao = database.charactersDao()
            dao.insertCharacters(listOf(UIToDb(this, t)))
        }
        return fromApi
    }

    private suspend fun fetchCharactersFromApi(page: Int = 1) : FetchResult<List<Character>> {
        val response = api.requestCharacters(page)
        if (response.isSuccessful && response.body() != null) {
            val chs = response.body()!!
            return FetchResult(chs.pagesInfo.pagesCount,chs.characters.map{apiToUI(it)})
        }
        return FetchResult(0, listOf())
    }

    private suspend fun fetchCharactersFilteredFromApi(page: Int = 1, filter: Filter) : FetchResult<List<Character>> {
        if (filter.isEmpty) return fetchCharactersFromApi(page)
        val filterMap = filter.filterMap
        filterMap["page"] = page

        val response = api.requestCharactersFiltered(filterMap)
        if (response.isSuccessful && response.body() != null) {
            val chs= response.body()!!
            return FetchResult(chs.pagesInfo.pagesCount,chs.characters.map{apiToUI(it)})
        }
        return FetchResult(0, listOf())
    }

    /**
     * @param id id of character
     * @return character info from api. field "result" = null if no data found
     * @throws Exception if network problems
     */
    private suspend fun fetchCharacterFromApi(id: String) : FetchResult<Character?> {
        val response = api.requestCharacterInfo(id)
        if (response.isSuccessful && response.body() != null) {
            val character = response.body()!!
            return FetchResult(1, apiToUI(character))
        }
        return FetchResult(0, null)
    }

    private suspend fun keepFilteredResultsFromApi(result: FetchResult<List<Character>>, page: Int, filter: Filter) {
        val t = ZonedDateTime.now(ZoneOffset.UTC).toString()
        database.charactersDao().insertCharacters(
            result.result.map{UIToDb(it, t)}
        )
        val filterResult = CharactersFilterResult(
            page = page,
            name = filter.name,
            status = filter.status,
            species = filter.species,
            type = filter.type,
            gender = filter.gender,
            results = (result.result.map{it.id}).joinToString(",", "", ""),
            count = result.count,
            creationTime = t
        )
        database.filterResultDao().insert(filterResult)
    }
}


internal fun apiToUI(it: CharacterInfo) = Character(
        it.id,
        it.name,
        it.status,
        it.species,
        it.type,
        it.gender,
        it.imageUrl,
        it.characterLink,
        Place(it.origin.name, it.origin.url),
        Place(it.location.name, it.location.url),
        it.episodes.map {
            val pos = it.lastIndexOf("/") + 1
            return@map it.substring(pos)
        },
    )

internal fun dbToUI(db: CharacterDB)  = Character(
    db.id,
    db.name,
    db.status,
    db.species,
    db.type,
    db.gender,
    db.imageUrl,
    db.characterLink,
    db.origin,
    db.location,
    db.episodesList,
)

internal fun UIToDb(ui: Character, time: String) = CharacterDB(
    id = ui.id,
    name = ui.name,
    status = ui.status,
    species = ui.species,
    type = ui.type,
    gender = ui.gender,
    imageUrl = ui.imageUrl,
    characterLink = ui.characterLink,
    origin = ui.origin,
    location = ui.location,
    episodes = ui.episodes.joinToString(",","",""),
    creationTime = time
)



class FetchResult<T>(val count: Int, val result: T)

data class Filter(
    val name: String?,
    val status: String?,
    val species: String?,
    val type: String?,
    val gender: String?,
) {
    val isEmpty: Boolean get() = (name == null) && (status == null) && (species == null) && (type == null) && (gender == null)

    val filterMap: MutableMap<String, Any> get() {
        val result = mutableMapOf<String ,Any>()
        if (name != null) result["name"]= name
        if (gender != null) result["gender"]= gender
        if (status != null) result["status"]= status
        if (type != null) result["type"]= type
        if (species != null) result["species"]= species
        return  result
    }

    companion object {
        fun empty() : Filter = Filter(null,null,null,null,null)
    }
}

fun <T>List<T>.getPaginated(page: Int, pagination: Int): Iterable<T> {
    val start = (page - 1) * pagination
    val end = start + pagination
    return getSafeRange(start, end)
}

fun <T>List<T>.getSafeRange(start: Int, end: Int): Iterable<T> {
    if (start !in indices) return emptyList()
    val adjustedEnd = end.coerceAtMost(size - 1)
    return slice(start..adjustedEnd)
}