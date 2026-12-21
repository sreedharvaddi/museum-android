package com.sree.museum.collection.ui.view


import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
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
import coil.compose.AsyncImage
import com.sree.museum.collection.domain.model.MuseumItem
import com.sree.museum.collection.ui.nav.MuseumDestinations

@Composable
fun MuseumListScreen(
    modifier: Modifier = Modifier,
    museumItems: LazyPagingItems<MuseumItem>,
    isLoadInProgress: Boolean = false,
    onSearchClicked: () -> Unit = {},
    onNavigateToDetail: (MuseumDestinations.Detail) -> Unit = {},
    onNavigateToSearch: () -> Unit = onSearchClicked,
    isGridLayout: Boolean = false,
) {
    val hasNoItems by remember { derivedStateOf { museumItems.itemCount == 0 } }

    Scaffold(
        topBar = {
            HomeTopBar(
                onSearchClick = onNavigateToSearch
            )
        }
    ) { paddingValues ->
        Box(
            modifier = modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            when {
                hasNoItems && isLoadInProgress -> {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator()
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(text = "Loading items...")
                    }
                }

                hasNoItems -> {
                    Text(text = "No items found")
                }

                else -> {
                    val layoutModifier = if (isGridLayout) {
                        Modifier.fillMaxSize()
                    } else {
                        Modifier.fillMaxSize().padding(paddingValues)
                    }
                    if (isGridLayout) {
                        LazyVerticalGrid(
                            columns = GridCells.Adaptive(100.dp),
                            modifier = layoutModifier,
                        ) {
                            items(
                                count = museumItems.itemCount,
                                key = museumItems.itemKey { it.id },
                            ) { index ->
                                museumItems[index]?.let {
                                    MuseumItemCard(
                                        museumItem = it,
                                        onItemClicked = {
                                            onNavigateToDetail(
                                                MuseumDestinations.Detail(path = it.primaryImageUrl)
                                            )
                                        }
                                    )
                                }
                            }
                        }
                    } else {
                        val rememberedLazyListState = rememberLazyListState()
                        LazyColumn(
                            modifier = layoutModifier,
                            state = rememberedLazyListState,
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            items(
                                count = museumItems.itemCount,
                                key = museumItems.itemKey { it.id },
                            ) { index ->
                                museumItems[index]?.let {
                                    MuseumItemCard(
                                        museumItem = it,
                                        onItemClicked = {
                                            onNavigateToDetail(
                                                MuseumDestinations.Detail(path = it.primaryImageUrl)
                                            )
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MuseumItemCard(
    museumItem: MuseumItem,
    modifier: Modifier = Modifier,
    onItemClicked: () -> Unit = {},
) {
    Box(
        modifier = modifier.fillMaxWidth().padding(16.dp)
            .background(
                androidx.compose.material3.MaterialTheme.colorScheme.surface,
                shape = androidx.compose.foundation.shape.RoundedCornerShape(8.dp),
            )
            .clickable(onClick = onItemClicked),
    ) {
        AsyncImage(
            modifier = Modifier.fillMaxSize().align(Alignment.Center),
            model = museumItem.thumbnailUrl,
            contentDescription = null,
        )
        Column(
            modifier = Modifier.align(Alignment.BottomStart).padding(8.dp),
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(text = museumItem.id.toString())
                Text(text = museumItem.dated)
            }
            Text(text = museumItem.description)
        }
    }
}

@Composable
@OptIn(ExperimentalMaterial3Api::class)
private fun HomeTopBar(onSearchClick: () -> Unit) {
    androidx.compose.material3.TopAppBar(
        modifier = Modifier.fillMaxWidth(),
        title = {
            Text(
                text = "Museum",
                style = androidx.compose.material3.MaterialTheme.typography.headlineSmall,
            )
        },
        actions = {
            Box(modifier = Modifier.clickable(onClick = onSearchClick)) {
                Icon(
                    modifier = Modifier.padding(horizontal = 12.dp),
                    painter = androidx.compose.ui.res.painterResource(com.sree.museum.collection.R.drawable.ic_search),
                    contentDescription = "Search",
                )
            }
        },
    )
}
