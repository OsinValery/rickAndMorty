package com.example.rickmorty.common

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import coil.compose.AsyncImage

@Composable
fun CashedImage(modifier: Modifier = Modifier,url: String, description: String = "" ) {
    AsyncImage(
        model = url,
        contentDescription = description,
        modifier = modifier
    )
}