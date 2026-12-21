package com.sree.museum.collection.ui.view


import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.itemKey
import coil.compose.AsyncImage
import com.sree.museum.collection.domain.model.MuseumItem
import com.sree.museum.collection.ui.nav.MuseumDestinations

@Composable
fun MuseumListScreen(
    modifier: Modifier = Modifier,
    museumItems: LazyPagingItems<MuseumItem>,
    onSearchClicked: () -> Unit = {},
    onNavigateToDetail: (MuseumDestinations.Detail) -> Unit = {},
    onNavigateToSearch: () -> Unit = onSearchClicked,
    isGridLayout: Boolean = false,
) {
    val hasNoItems by remember { derivedStateOf { museumItems.itemCount == 0 } }
    val refreshState = museumItems.loadState.refresh
    val appendState = museumItems.loadState.append
    val isLandscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE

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
                hasNoItems && refreshState is LoadState.Loading -> {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator()
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(text = "Loading items...")
                    }
                }

                hasNoItems && refreshState is LoadState.Error -> {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(24.dp),
                    ) {
                        Text(
                            text = "Couldn't load museum items",
                            style = androidx.compose.material3.MaterialTheme.typography.titleMedium,
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = refreshState.error.message ?: "Check your connection and try again.",
                            style = androidx.compose.material3.MaterialTheme.typography.bodyMedium,
                            color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        TextButton(onClick = { museumItems.retry() }) {
                            Text(text = "Retry")
                        }
                    }
                }

                hasNoItems -> {
                    Text(text = "No items found")
                }

                else -> {
                    if (isGridLayout || isLandscape) {
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(2),
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(paddingValues),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            items(
                                count = museumItems.itemCount,
                                key = museumItems.itemKey { it.id },
                            ) { index ->
                                museumItems[index]?.let {
                                    MuseumItemCard(
                                        museumItem = it,
                                        imageAspectRatio = 16f / 10f,
                                        onItemClicked = {
                                            onNavigateToDetail(
                                                MuseumDestinations.Detail(
                                                    id = it.id,
                                                    path = it.primaryImageUrl,
                                                    title = it.title,
                                                    period = it.period,
                                                    location = it.location,
                                                    dated = it.dated,
                                                )
                                            )
                                        }
                                    )
                                }
                            }
                            if (appendState is LoadState.Loading) {
                                item(
                                    key = "append_loading",
                                    span = { GridItemSpan(maxLineSpan) },
                                ) {
                                    PagingFooter(isLoading = true, onRetry = {})
                                }
                            } else if (appendState is LoadState.Error) {
                                item(
                                    key = "append_error",
                                    span = { GridItemSpan(maxLineSpan) },
                                ) {
                                    PagingFooter(
                                        isLoading = false,
                                        onRetry = { museumItems.retry() },
                                    )
                                }
                            }
                        }
                    } else {
                        val rememberedLazyListState = rememberLazyListState()
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(paddingValues),
                            state = rememberedLazyListState,
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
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
                                                MuseumDestinations.Detail(
                                                    id = it.id,
                                                    path = it.primaryImageUrl,
                                                    title = it.title,
                                                    period = it.period,
                                                    location = it.location,
                                                    dated = it.dated,
                                                )
                                            )
                                        }
                                    )
                                }
                            }
                            if (appendState is LoadState.Loading) {
                                item(key = "append_loading") {
                                    PagingFooter(isLoading = true, onRetry = {})
                                }
                            } else if (appendState is LoadState.Error) {
                                item(key = "append_error") {
                                    PagingFooter(
                                        isLoading = false,
                                        onRetry = { museumItems.retry() },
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
private fun PagingFooter(
    isLoading: Boolean,
    onRetry: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        contentAlignment = Alignment.Center,
    ) {
        if (isLoading) {
            CircularProgressIndicator()
        } else {
            TextButton(onClick = onRetry) {
                Text(text = "Retry")
            }
        }
    }
}

@Composable
fun MuseumItemCard(
    museumItem: MuseumItem,
    modifier: Modifier = Modifier,
    imageAspectRatio: Float = 4f / 3f,
    onItemClicked: () -> Unit = {},
) {
    val colors = MaterialTheme.colorScheme
    val shape = MaterialTheme.shapes.small
    val metadata = listOf(museumItem.period, museumItem.location)
        .filter { it.isNotBlank() }
        .joinToString(" · ")

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(colors.surfaceVariant)
            .clickable(onClick = onItemClicked),
    ) {
        AsyncImage(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(imageAspectRatio),
            model = museumItem.thumbnailUrl,
            contentDescription = museumItem.title,
            contentScale = ContentScale.Crop,
        )
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.Black.copy(alpha = 0.78f),
                        )
                    )
                )
                .padding(horizontal = 16.dp, vertical = 14.dp),
        ) {
            Text(
                text = museumItem.title.ifBlank { "Untitled" },
                style = MaterialTheme.typography.titleLarge,
                color = Color.White,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            if (metadata.isNotBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = metadata,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.82f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
@OptIn(ExperimentalMaterial3Api::class)
private fun HomeTopBar(onSearchClick: () -> Unit) {
    val colors = androidx.compose.material3.MaterialTheme.colorScheme

    Column(modifier = Modifier.fillMaxWidth()) {
        androidx.compose.material3.TopAppBar(
            modifier = Modifier.fillMaxWidth(),
            colors = androidx.compose.material3.TopAppBarDefaults.topAppBarColors(
                containerColor = colors.background,
                scrolledContainerColor = colors.background,
                titleContentColor = colors.onBackground,
                actionIconContentColor = colors.onSurfaceVariant,
                navigationIconContentColor = colors.onBackground,
            ),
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
                        tint = colors.onSurfaceVariant,
                    )
                }
            },
        )
        HorizontalDivider(color = colors.outlineVariant)
    }
}
