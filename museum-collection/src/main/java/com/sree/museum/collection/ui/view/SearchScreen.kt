package com.sree.museum.collection.ui.view

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.itemKey
import com.sree.museum.collection.domain.model.MuseumItem
import com.sree.museum.collection.ui.nav.MuseumDestinations
import androidx.navigation.NavController

@Composable
fun SearchScreen(
    searchQuery: String = "",
    onSearchChanged: (String) -> Unit = {},
    onSearchClicked: (String) -> Unit = { _ -> },
    onCloseClicked: () -> Unit = {},
    navController: NavController,
    searchPagingItems: LazyPagingItems<MuseumItem>
) {
    Scaffold(
        topBar = {
            SearchTopBar(
                text = searchQuery,
                onTextChange = onSearchChanged,
                onSearchClicked = onSearchClicked,
                onCloseClicked = {
                    // Clear the query before navigating back
                    if (searchQuery.isNotBlank()) {
                        onSearchChanged("")
                    }
                    onCloseClicked()
                }
            )
        },
        content = { paddingValues ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            ) {
                val hasNoResults by remember {
                    derivedStateOf { searchPagingItems.itemCount == 0 }
                }

                when {
                    searchQuery.isBlank() -> {
                        Text(
                            modifier = Modifier.align(Alignment.Center),
                            text = "Type to search...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    hasNoResults && searchPagingItems.loadState.refresh is androidx.paging.LoadState.Loading -> {
                        Box(
                            modifier = Modifier.align(Alignment.Center)
                        ) {
                            CircularProgressIndicator()
                        }
                    }
                    hasNoResults -> {
                        Text(
                            modifier = Modifier.align(Alignment.Center),
                            text = """No results for "$searchQuery"""".trimIndent(),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    else -> {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(
                                count = searchPagingItems.itemCount,
                                key = searchPagingItems.itemKey { it.id }
                            ) { index ->
                                searchPagingItems[index]?.let { museumItem ->
                                    MuseumItemCard(
                                        museumItem = museumItem,
                                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                                        onItemClicked = {
                                            val route = MuseumDestinations.Detail.createRoute(path = museumItem.primaryImageUrl)
                                            navController.navigate(route)
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    )
}
