package com.sree.museum.collection.ui.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.itemKey
import com.sree.museum.collection.domain.model.MuseumItem
import com.sree.museum.collection.ui.nav.MuseumDestinations

@Composable
fun SearchScreen(
    searchQuery: String = "",
    onSearchChanged: (String) -> Unit = {},
    onSearchClicked: (String) -> Unit = { _ -> },
    onCloseClicked: () -> Unit = {},
    onNavigateToDetail: (MuseumDestinations.Detail) -> Unit = {},
    searchPagingItems: LazyPagingItems<MuseumItem>? = null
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
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            val hasNoResults by remember {
                derivedStateOf { searchPagingItems?.itemCount == 0 }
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
                hasNoResults && searchPagingItems?.loadState?.refresh is androidx.paging.LoadState.Loading -> {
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
                    val items = searchPagingItems
                    if (items != null) {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            items(
                                count = items.itemCount,
                                key = items.itemKey { it.id }
                            ) { index ->
                                items[index]?.let { museumItem ->
                                    MuseumItemCard(
                                        museumItem = museumItem,
                                        onItemClicked = {
                                            onNavigateToDetail(
                                                MuseumDestinations.Detail(
                                                    id = museumItem.id,
                                                    path = museumItem.primaryImageUrl,
                                                    title = museumItem.title,
                                                    period = museumItem.period,
                                                    location = museumItem.location,
                                                    dated = museumItem.dated,
                                                )
                                            )
                                        }
                                    )
                                }
                            }
                        }
                    } else {
                        // Preview fallback: show an empty area with a hint
                        Text(
                            modifier = Modifier.align(Alignment.Center),
                            text = "Search preview requires a data source",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
@Preview(name = "Empty search")
fun SearchScreenEmptyPreview() {
    SearchScreen(
        searchQuery = ""
    )
}
