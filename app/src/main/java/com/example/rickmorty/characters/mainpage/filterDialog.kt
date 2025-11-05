package com.example.rickmorty.characters.mainpage

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog

@Composable
fun ShowFilterDialog(viewModel: MainPageViewModel, filterPrsented: MutableState<Boolean>) {
    Dialog(onDismissRequest = { filterPrsented.value = false }) {
        Surface(
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.surface
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.padding(16.dp)
            ) {
                Row(horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("name")
                    val text = remember { mutableStateOf(viewModel.tmpFilter.name)}

                    TextField(
                        value = text.value ?: "",
                        onValueChange = { newText ->
                            text.value = newText
                            viewModel.changeFilterName(newText)
                        },
                        placeholder = { Text("Фильтр для имени") },
                        singleLine = true
                    )
                }
                Row(horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("type")
                    val text = remember { mutableStateOf(viewModel.tmpFilter.type)}

                    TextField(
                        value = text.value ?: "",
                        onValueChange = { newText ->
                            text.value = newText
                            viewModel.changeFilterType(newText)
                        },
                        placeholder = { Text("Фильтр для типа") },
                        singleLine = true
                    )
                }
                Row(horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("species")
                    val text = remember { mutableStateOf(viewModel.tmpFilter.species)}

                    TextField(
                        value = text.value ?: "",
                        onValueChange = { newText ->
                            text.value = newText
                            viewModel.changeFilterSpecies(newText)
                        },
                        placeholder = { Text("Фильтр для вида") },
                        singleLine = true
                    )
                }
                DropDownRow(
                    viewModel.tmpFilter.gender,
                    listOf("Female", "Male", "Genderless", "unknown", null),
                    "Gender"
                ) {
                    viewModel.changeFilterGender(it)
                }
                DropDownRow(
                    viewModel.tmpFilter.status,
                    listOf("Alive", "Dead", "unknown", null),
                    "Status"
                ) {
                    viewModel.changeFilterStatus(it)
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(horizontalArrangement = Arrangement.SpaceEvenly) {
                    Button(onClick = { filterPrsented.value = false }) {
                        Text("Cancel")
                    }
                    Button(onClick = {
                        filterPrsented.value = false
                        viewModel.applyFilter()
                    }) {
                        Text("Confirm")
                    }
                }
            }
        }
    }
}


@Composable
internal fun DropDownRow(
    startValue: String?,
    options: List<String?>,
    label: String,
    onSelect: (String?) -> Unit
) {
    Row(horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label)
        val curValue = remember { mutableStateOf(startValue) }
        val isOpen = remember { mutableStateOf(false) }

        Column {
            Button(
                onClick = { isOpen.value = true },
            ) {
                Row(horizontalArrangement = Arrangement.Start) {
                    Icon(
                        Icons.Outlined.KeyboardArrowDown,
                        contentDescription = "pick value",
                        tint = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text(curValue.value ?: "", fontSize = 16.sp)
                }
            }
            DropdownMenu(
                expanded = isOpen.value,
                onDismissRequest = { isOpen.value = false }
            ) {
                options.forEach { option ->
                    DropdownMenuItem(
                        text = { Text(option ?: "-") },
                        onClick = {
                            curValue.value = option
                            isOpen.value = false
                            onSelect(option)
                        }
                    )
                }
            }
        }
    }
}