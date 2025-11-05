package com.example.rickmorty.characters.character

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.rickmorty.Navigator
import com.example.rickmorty.characters.models.Character
import com.example.rickmorty.characters.CharactersProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.koin.core.component.KoinComponent
import org.koin.core.component.get
import org.koin.core.component.inject
import kotlin.getValue

class CharacterViewModel: ViewModel(), KoinComponent {
    var characterId: String = ""
    val characterInfo = mutableStateOf<Character?>(null)
    val loading = mutableStateOf(false)
    val refrashing = mutableStateOf(false)

    private val provider by inject<CharactersProvider>()

    fun setCharacter(id: String) {characterId = id}

    fun fetchData() {
        viewModelScope.launch(Dispatchers.IO) {
            loading.value = true
            val result = provider.fetchCharacter(characterId)
            characterInfo.value =result.result
            loading.value = false
        }
    }

    fun pullToRefrash() {
        println("pull to refrash")
        refrashing.value = true
        viewModelScope.launch(Dispatchers.IO) {
            loading.value = true
            val result = provider.forceFetchCharacter(characterId)
            characterInfo.value = result.result
            loading.value = false
            refrashing.value = false
        }
    }

    fun goBack() {
       get<Navigator>().navigator.navigateUp()
    }
}