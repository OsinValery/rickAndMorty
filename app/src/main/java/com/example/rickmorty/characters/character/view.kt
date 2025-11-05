package com.example.rickmorty.characters.character

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.Icon
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import java.util.UUID


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CharacterPage(CharacterId: String) {
    val key = remember {UUID.randomUUID().toString()}
    val viewModel = viewModel<CharacterViewModel>(key = key)

    LaunchedEffect(key) {
        viewModel.setCharacter(CharacterId)
        viewModel.fetchData()
    }

    Scaffold(
        topBar = @Composable {
            TopAppBar(
                title = { Text("Character info") },
                navigationIcon = {
                    IconButton( {viewModel.goBack()}) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "back button"
                        )
                    }
                },
            )
        }
    ) { paddingValues ->
        Box(modifier = Modifier.padding(paddingValues)) {
            PullToRefreshBox(
                viewModel.refrashing.value,
                onRefresh = {viewModel.pullToRefrash() }
            ) {
                CharacterPageContent(viewModel)
            }
        }
    }
}

@Composable
fun CharacterPageContent(viewModel: CharacterViewModel) {
    if (viewModel.loading.value) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
        return
    }
    val character = viewModel.characterInfo.value
    if (character == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("No data yet")
        }
    } else {
        Column {
            Text(character.name)
            Text(character.status)
            Text(character.species)
            Text(character.gender)
            Text(character.type)
            Text(character.origin.name ?: "unknown")
            Text(character.location.name ?: "unknown")
            FlowRow {
                for (episode in character.episodes) {
                    Text(episode)
                }
            }
        }
    }
}