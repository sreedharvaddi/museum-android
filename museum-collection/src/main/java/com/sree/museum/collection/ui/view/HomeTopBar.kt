package com.sree.museum.collection.ui.view

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.painterResource

@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun HomeTopBar(
    onSearchClick: () -> Unit = {}
) {
    TopAppBar(
        title = { Text(text = "Museum Collection") },
        actions = {
            IconButton(onClick = onSearchClick) {
                Icon(
                    painter = painterResource(com.sree.museum.collection.R.drawable.ic_search),
                    contentDescription = "Search"
                )
            }
        }
    )
}
