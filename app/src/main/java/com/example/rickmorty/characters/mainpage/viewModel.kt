package com.example.rickmorty.characters.mainpage

import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.rickmorty.Navigator
import com.example.rickmorty.characters.models.Character
import com.example.rickmorty.characters.CharactersProvider
import com.example.rickmorty.characters.Filter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.koin.core.component.KoinComponent
import org.koin.core.component.get
import org.koin.core.component.inject
import org.apache.commons.text.similarity.JaroWinklerSimilarity


typealias ListOfCharacters = List<Character>

class MainPageViewModel(): ViewModel() , KoinComponent{
    val characters: MutableState<ListOfCharacters> = mutableStateOf(listOf())
    val navigator get() = get<Navigator>()
    private val provider by inject<CharactersProvider>()

    var curPage = mutableIntStateOf(1)
    var maxPage = mutableIntStateOf(1)
    val loading = mutableStateOf(false)
    val refrashing = mutableStateOf(false)
    var filter: Filter = Filter.empty()
    var tmpFilter: Filter = Filter.empty()
    var findFilter: String = ""
    private var curPageContentWithoutFind: List<Character> = listOf()

    fun fetchInitData() {
        viewModelScope.launch(Dispatchers.IO) {
            loading.value = true
            val result = provider.fetchCharacters(page = curPage.intValue)
            curPageContentWithoutFind = result.result
            characters.value = filterPageContent(curPageContentWithoutFind)
            loading.value = false
            maxPage.intValue = result.count
        }
    }

    fun goNext() {
        val next = curPage.intValue + 1
        if (next > maxPage.intValue) return
        curPage.intValue = next
        findForPage(next)
    }

    fun goPrev() {
        val prev = curPage.intValue - 1
        if (prev == 0) return
        curPage.intValue = prev
        findForPage(prev)
    }

    private fun findForPage(page: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            loading.value = true
            val result = provider.fetchCharactersFiltered(page, filter)
            curPageContentWithoutFind = result.result
            characters.value = filterPageContent(curPageContentWithoutFind)
            maxPage.intValue = result.count
            loading.value = false
        }
    }

    private fun filterPageContent(characters: ListOfCharacters): ListOfCharacters {
        // нечёткий поиск подстроки в строке
        fun containsFuzzily(target: String, sub: String, threshold: Double = 0.8): Boolean {
            val jw = JaroWinklerSimilarity()
            return jw.apply(target, sub) >= threshold
        }

        return characters.filter {
            if (findFilter.isNotBlank()) {
                 return@filter containsFuzzily(
                     it.name.lowercase(),
                     findFilter.lowercase()
                 )
            }
            return@filter true
        }
    }

    fun changeFindFilter(newFind: String) {
        findFilter = newFind
        characters.value = filterPageContent(curPageContentWithoutFind)
    }

    fun applyFilter() {
        filter = tmpFilter
        curPage.intValue = 1
        findForPage(1)
    }

    fun startFilterChanging () {
        tmpFilter = filter.copy()
    }

    fun changeFilterName(newName: String) {
        tmpFilter = tmpFilter.copy(name = if (newName.isBlank() || newName == "") null else newName.trim())
    }

    fun changeFilterStatus(status: String?) {
        tmpFilter = tmpFilter.copy(status=status)
    }

    fun changeFilterSpecies(newSpecies: String) {
        tmpFilter = tmpFilter.copy(species = if (newSpecies.isBlank() || newSpecies == "") null else newSpecies.trim())
    }

    fun changeFilterType(newType: String) {
        tmpFilter = tmpFilter.copy(type = if (newType.isBlank() || newType == "") null else newType.trim())
    }

    fun changeFilterGender(newGender: String?) {
        tmpFilter = tmpFilter.copy(gender= newGender)
    }

    fun pullToRefrash() {
        println("pull to refrash")
        viewModelScope.launch(Dispatchers.IO) {
            loading.value = true
            refrashing.value = true
            val result = provider.forcedFetchCharactersFiltered(curPage.intValue, filter)
            curPageContentWithoutFind = result.result
            maxPage.intValue = result.count
            characters.value = filterPageContent(curPageContentWithoutFind)
            loading.value = false
            refrashing.value = false
        }
    }

    fun studyCharacter(character: Character) {
        val uri = navigator.configurePath(navigator.characterPagePattern, mapOf("character" to character.id))
        navigator.navigator.navigate(uri)
    }
}


