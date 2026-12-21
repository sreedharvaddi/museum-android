package com.sree.museum

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import androidx.paging.compose.collectAsLazyPagingItems
import com.sree.museum.collection.ui.nav.MuseumDestinations
import com.sree.museum.collection.ui.view.MuseumListScreen
import com.sree.museum.collection.ui.view.MuseumListViewModel
import com.sree.museum.collection.ui.view.SearchScreen
import com.sree.museum.collection.ui.view.SearchViewModel
import com.sree.museum.detail.ui.view.ImageViewerScreen
import com.sree.museum.detail.ui.view.MuseumDetailScreen
import com.sree.museum.detail.ui.view.WebViewScreen
import com.sree.museum.ui.theme.MuseumTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MuseumTheme {
                MuseumRouter()
            }
        }
    }
}

@Composable
fun MuseumRouter() {
    val backStack = rememberNavBackStack(MuseumDestinations.List)

    NavDisplay(
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
        entryProvider = entryProvider {
            entry<MuseumDestinations.List> {
                MuseumListContent(
                    onNavigateToDetail = { detail -> backStack.add(detail) },
                    onNavigateToSearch = { backStack.add(MuseumDestinations.Search) },
                )
            }
            entry<MuseumDestinations.Search> {
                SearchContent(
                    onClose = { backStack.removeLastOrNull() },
                    onNavigateToDetail = { detail -> backStack.add(detail) },
                )
            }
            entry<MuseumDestinations.Detail> { detail ->
                MuseumDetailScreen(
                    itemId = detail.id,
                    previewImageUrl = detail.path,
                    previewTitle = detail.title,
                    previewPeriod = detail.period,
                    previewLocation = detail.location,
                    previewDated = detail.dated,
                    onBack = { backStack.removeLastOrNull() },
                    onImageClick = { images, index ->
                        backStack.add(
                            MuseumDestinations.ImageViewer(
                                images = images,
                                initialIndex = index,
                            )
                        )
                    },
                    onLinkClick = { url, title ->
                        backStack.add(MuseumDestinations.WebView(url = url, title = title))
                    },
                )
            }
            entry<MuseumDestinations.ImageViewer> { destination ->
                ImageViewerScreen(
                    images = destination.images,
                    initialIndex = destination.initialIndex,
                    onBack = { backStack.removeLastOrNull() },
                )
            }
            entry<MuseumDestinations.WebView> { destination ->
                WebViewScreen(
                    url = destination.url,
                    title = destination.title,
                    onBack = { backStack.removeLastOrNull() },
                )
            }
        }
    )
}

// ─── Destination content composables (one per sealed-dest) ────────────────

@Composable
private fun MuseumListContent(
    onNavigateToDetail: (MuseumDestinations.Detail) -> Unit,
    onNavigateToSearch: () -> Unit,
    viewModel: MuseumListViewModel = hiltViewModel(),
    modifier: Modifier = Modifier,
) {
    val museumItems = viewModel.museumItemsFlow.collectAsLazyPagingItems()

    MuseumListScreen(
        modifier = modifier,
        museumItems = museumItems,
        onNavigateToDetail = onNavigateToDetail,
        onNavigateToSearch = onNavigateToSearch,
    )
}

@Composable
private fun SearchContent(
    onClose: () -> Unit,
    onNavigateToDetail: (MuseumDestinations.Detail) -> Unit,
    viewModel: SearchViewModel = hiltViewModel(),
) {
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val searchPagingItems = viewModel.searchResultsFlow.collectAsLazyPagingItems()

    SearchScreen(
        searchQuery = searchQuery,
        onSearchChanged = viewModel::onQueryChanged,
        onSearchClicked = { _ -> /* query already pushed via ViewModel */ },
        onCloseClicked = onClose,
        onNavigateToDetail = onNavigateToDetail,
        searchPagingItems = searchPagingItems,
    )
}
