package com.sree.museum

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import coil.compose.AsyncImage
import com.sree.museum.collection.domain.model.MuseumItem
import com.sree.museum.collection.ui.nav.MuseumDestinations
import com.sree.museum.collection.ui.view.MuseumItemCard
import com.sree.museum.collection.ui.view.MuseumListViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme {
                MuseumNavHost()
            }
        }
    }
}

@Composable
fun MuseumNavHost(
    navController: NavHostController = rememberNavController()
) {
    NavHost(
        navController = navController,
        startDestination = MuseumDestinations.LIST_ROUTE
    ) {
        composable(MuseumDestinations.LIST_ROUTE) { backStackEntry ->
            val viewModel: MuseumListViewModel = hiltViewModel<MuseumListViewModel>()
            val museumItems = viewModel.museumItemsFlow.collectAsLazyPagingItems()
            val isLoading by viewModel.isLoading.collectAsState()
            MuseumListView(
                navController = navController,
                museumItems = museumItems,
                isLoadInProgress = isLoading
            )
        }
        composable(
            route = MuseumDestinations.Detail.ROUTE_WITH_ARGS,
            arguments = listOf(
                androidx.navigation.navArgument(MuseumDestinations.DETAIL_QUERY_KEY) {
                    nullable = true
                }
            )
        ) { backStackEntry ->
            val path = backStackEntry.arguments?.getString(MuseumDestinations.DETAIL_QUERY_KEY)
            val imageUrl = if (path != null && path.isNotEmpty()) {
                java.net.URLDecoder.decode(path, "UTF-8")
            } else {
                // Default Met Museum image
                "https://images.metmuseum.org/CRDImages/ad/original/DP208427.jpg"
            }
            MuseumDetailScreen(primaryImageUrl = imageUrl) {
                navController.popBackStack()
            }
        }
    }
}

@Composable
fun MuseumListView(
    navController: NavHostController,
    museumItems: LazyPagingItems<MuseumItem>,
    isLoadInProgress: Boolean = false
) {
    val hasNoItems by remember { derivedStateOf { museumItems.itemCount == 0 } }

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
                Image(
                    painter = painterResource(id = android.R.drawable.progress_indeterminate_horizontal),
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize().padding(16.dp)
                        .align(Alignment.Center)
                )
            }
            else -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(
                        count = museumItems.itemCount,
                        key = { index -> museumItems.peek(index)?.primaryImageUrl ?: "placeholder_$index" }
                    ) { index ->
                        museumItems[index]?.let { museumItem ->
                            MuseumItemCard(
                                museumItem = museumItem,
                                onItemClicked = {
                                    val route = MuseumDestinations.Detail.createRoute(museumItem.primaryImageUrl)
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

/** Full-screen detail screen showing a museum item with pinch-to-zoom. */
@Composable
fun MuseumDetailScreen(
    primaryImageUrl: String,
    modifier: Modifier = Modifier,
    onBack: () -> Unit = {}
) {
    var scale by remember(primaryImageUrl) { mutableFloatStateOf(1f) }
    var offset by remember(primaryImageUrl) { mutableStateOf(Offset.Zero) }

    Box(
        modifier = modifier.fillMaxSize(),
    ) {

        PinchZoomAsyncImage(
            modifier = Modifier.fillMaxSize(),
            minScale = 1f,
            maxScale = 5f,
            model = primaryImageUrl,
            contentDescription = null
        )
        SmallFloatingActionButton(
            onClick = onBack,
            modifier = Modifier.align(Alignment.BottomCenter)
                .statusBarsPadding()
                .padding(bottom = 64.dp),
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            contentColor = MaterialTheme.colorScheme.onSurface
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_back),
                contentDescription = "Back"
            )
        }
    }
}

@Composable
fun PinchZoomAsyncImage(
    model: Any?,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    minScale: Float = 1f,
    maxScale: Float = 5f
) {
    var scale by remember(model) { mutableFloatStateOf(1f) }
    var offset by remember(model) { mutableStateOf(Offset.Zero) }

    Box(
        modifier = modifier
            .clipToBounds()
            .pointerInput(model) {
                detectTransformGestures { centroid, pan, zoom, _ ->
                    val oldScale = scale
                    val newScale = (scale * zoom).coerceIn(minScale, maxScale)

                    if (newScale > 1f) {
                        // Zoom centered on the pinch focal point (centroid) + pan movement
                        val zoomFactor = newScale / oldScale
                        val center = Offset(size.width / 2f, size.height / 2f)
                        val focalPoint = centroid - center
                        offset = (offset - focalPoint) * zoomFactor + focalPoint + pan
                    } else {
                        offset = Offset.Zero
                    }
                    scale = newScale
                }
            }
            .pointerInput(model) {
                detectTapGestures(
                    onDoubleTap = { centroid ->
                        if (scale >= maxScale) {
                            // Reset to original scale and pan offset
                            scale = 1f
                            offset = Offset.Zero
                        } else {
                            // Zoom to max scale centered on the tap point
                            val newScale = maxScale
                            val centerX = size.width / 2f
                            val centerY = size.height / 2f
                            val focalPoint = centroid - Offset(centerX, centerY)
                            offset = (Offset.Zero - focalPoint) * (newScale / 1f) + focalPoint
                            scale = newScale
                        }
                    }
                )
            },
        contentAlignment = Alignment.Center
    ) {
        AsyncImage(
            model = model,
            contentDescription = contentDescription,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer(
                    scaleX = scale,
                    scaleY = scale,
                    translationX = offset.x,
                    translationY = offset.y
                )
        )
    }
}
