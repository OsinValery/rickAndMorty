package com.example.rickmorty.characters.mainpage

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Filter
import androidx.compose.material.icons.filled.FindInPage
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.rickmorty.characters.models.Character
import com.example.rickmorty.common.CashedImage

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainPageView() {
    val filterPrsented = remember { mutableStateOf(false) }
    val showFind = remember { mutableStateOf(false) }
    val viewModel = viewModel<MainPageViewModel>()
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    if (showFind.value) {
                        val text = remember { mutableStateOf(viewModel.findFilter)}

                        TextField(
                            value = text.value,
                            onValueChange = { newText ->
                                text.value = newText
                                viewModel.changeFindFilter(newText)
                            },
                            placeholder = { Text("find ...") },
                            singleLine = true
                        )
                    } else { Text("Characters list") }
                },
                actions = {
                    IconButton(onClick = {showFind.value= !showFind.value}) {
                        Icon(Icons.Default.FindInPage, "find")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    viewModel.startFilterChanging()
                    filterPrsented.value = true
                }
            ) {
                Icon(
                    imageVector = Icons.Filled.Filter,
                    contentDescription = "filter",
                )
            }
        }
    ) { paddingValues ->
        Box(modifier = Modifier.padding(paddingValues)) {
            MainPageContent(viewModel)

            if (filterPrsented.value) {
                ShowFilterDialog(viewModel, filterPrsented)
            }
        }

    }

    LaunchedEffect(viewModel) {
        viewModel.fetchInitData()
    }
}

@Composable
private fun MainPageContent(viewModel: MainPageViewModel) {
    Column(Modifier.fillMaxSize()) {
        Box(modifier = Modifier.weight(1f)) {
            PullToRefreshBox(
                isRefreshing = viewModel.refrashing.value,
                onRefresh = {
                    viewModel.pullToRefrash()
                },
            ) {
                ContentPage(viewModel)
            }
        }
        Box(Modifier.height(50.dp).fillMaxWidth()) {
            PaginationPannel(viewModel)
        }
    }
}

@Composable
private fun ContentPage(viewModel: MainPageViewModel) {
    if (viewModel.loading.value) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
        return
    }
    if (viewModel.characters.value.isEmpty()) {
        Text("No data")
        return
    }
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(16.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        items(viewModel.characters.value) {character ->
            CharacterCard(character) {
                println("select card: $character")
                viewModel.studyCharacter(character)
            }
        }
    }
}

@Composable
fun PaginationPannel(viewModel: MainPageViewModel) {
    val pageNumberText = "${viewModel.curPage.intValue}/${viewModel.maxPage.intValue}"
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .background(Color.LightGray)
                .clickable(viewModel.curPage.intValue != 1) { viewModel.goPrev() },
            contentAlignment = Alignment.Center
        ) {
            Text("<<")
        }
        Text(
            text = pageNumberText,
            color = Color.Black,
            fontSize = 16.sp,
            modifier = Modifier.padding(horizontal = 8.dp)
        )

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .background(Color.LightGray)
                .clickable(viewModel.curPage.intValue != viewModel.maxPage.intValue) {
                    viewModel.goNext()
                },
            contentAlignment = Alignment.Center
        ) {
            Text(">>")
        }
    }
}

@Composable
private fun CharacterCard(character: Character, onSelect: () -> Unit) {
    val elementSize = remember { mutableIntStateOf(0) }

    if (elementSize.intValue == 0) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .onGloballyPositioned { coordinates ->
                    elementSize.intValue = coordinates.size.width
                }
        )
    } else {
        Card(
            modifier = Modifier
                .width(elementSize.intValue.dp)
                .clickable(true) { onSelect() }
        ) {
            val density = LocalDensity.current.density
            val size = elementSize.intValue / density.dp.value
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    Modifier.size(size.dp).background(Color.Green),
                    contentAlignment = Alignment.BottomEnd
                ) {
                    CashedImage(
                        Modifier.size(size.dp),
                        character.imageUrl
                    )
                    StatusPresenter(character.status)
                }
                Text(character.name)
                Text("${character.gender} | ${character.species}")
            }
        }
    }
}


@Composable
fun StatusPresenter(status: String) {
    val color = when (status) {
        "Alive" -> Color.Green
        "Dead" -> Color.Red
        else -> Color.Gray
    }
    Box(
        Modifier.background(Color.LightGray.copy(alpha = 0.5f))
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Canvas(modifier = Modifier.size(20.dp)) {
                drawCircle(color = color, radius = 20 / 2f)
            }
            Text(status)
        }
    }
}


