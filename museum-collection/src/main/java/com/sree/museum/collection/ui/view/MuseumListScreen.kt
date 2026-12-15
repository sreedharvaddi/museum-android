package com.sree.museum.collection.ui.view


import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.itemKey
import coil.compose.AsyncImage
import com.sree.museum.collection.domain.model.MuseumItem
import com.sree.museum.collection.ui.nav.MuseumDestinations

@Composable
fun MuseumListScreen(
    navController: NavController,
    museumItems: LazyPagingItems<MuseumItem>,
    isLoadInProgress: Boolean = false,
    onSearchClicked: () -> Unit = {},
    isGridLayout : Boolean = false
) {
    val hasNoItems by remember { derivedStateOf { museumItems.itemCount == 0 } }

    Scaffold(
        topBar = {
            HomeTopBar(
                onSearchClick = { navController.navigate(MuseumDestinations.SEARCH_ROUTE) }
            )
        }
    ) { paddingValues ->
        Box(modifier = Modifier.fillMaxSize()) {
            when {
                hasNoItems && isLoadInProgress -> {
                    Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        CircularProgressIndicator()
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(text = "Loading items...")
                    }
                }

                hasNoItems -> {
                    Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(text = "No items found")
                    }
                }
                else -> {
                    if (isGridLayout) {
                        LazyVerticalGrid(
                            columns = GridCells.Adaptive(100.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(
                                count = museumItems.itemCount,
                                key = museumItems.itemKey { it.id }
                            ) { index ->
                                museumItems[index]?.let {
                                    MuseumItemCard(
                                        museumItem = it,
                                        onItemClicked = {
                                            val route =
                                                MuseumDestinations.Detail.createRoute(path = it.primaryImageUrl)
                                            navController.navigate(route = route)
                                        }
                                    )
                                }
                            }
                        }
                    } else {
                        val rememberedLazyListState = rememberLazyListState()
                        LazyColumn(
                            modifier = Modifier.fillMaxSize().padding(paddingValues),
                            state = rememberedLazyListState,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(
                                count = museumItems.itemCount,
                                key = museumItems.itemKey { it.id }
                            ) {
                                museumItems[it]?.let {
                                    MuseumItemCard(
                                        museumItem = it,
                                        onItemClicked = {
                                            val route =
                                                MuseumDestinations.Detail.createRoute(path = it.primaryImageUrl)
                                            navController.navigate(route = route)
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
fun MuseumItemCard(museumItem: MuseumItem, modifier: Modifier = Modifier, onItemClicked: () -> Unit = {}) {
    Box(
        modifier = modifier.fillMaxWidth().padding(16.dp)
            .background(androidx.compose.material3.MaterialTheme.colorScheme.surface, shape = androidx.compose.foundation.shape.RoundedCornerShape(8.dp))
            .clickable(
                onClick = onItemClicked
            )
    ) {
        AsyncImage(
            modifier = Modifier.fillMaxSize().align(Alignment.Center),
            model = museumItem.thumbnailUrl,
            contentDescription = null
        )
        Column(
            modifier = Modifier.align(Alignment.BottomStart).padding(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = museumItem.id.toString())
                Text(text = museumItem.dated)
            }
            Text(text = museumItem.description)
        }
    }
}

