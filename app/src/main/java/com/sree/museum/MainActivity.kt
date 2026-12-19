package com.sree.museum

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.paging.compose.collectAsLazyPagingItems
import com.sree.museum.collection.ui.nav.MuseumDestinations
import com.sree.museum.collection.ui.view.MuseumListScreen
import com.sree.museum.collection.ui.view.MuseumListViewModel
import com.sree.museum.collection.ui.view.SearchViewModel
import com.sree.museum.collection.ui.view.SearchScreen
import com.sree.museum.detail.ui.view.MuseumDetailScreen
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
            val isLoading = viewModel.isLoading.collectAsState()
            MuseumListScreen(
                navController = navController,
                museumItems = museumItems,
                isLoadInProgress = isLoading.value
            )
        }

        composable(
            MuseumDestinations.SEARCH_ROUTE
        ) {
            val viewModel: SearchViewModel = hiltViewModel()
            val searchQuery by viewModel.searchQuery.collectAsState()
            val searchPagingItems = viewModel.searchResultsFlow.collectAsLazyPagingItems()
            val onSearchChanged: (String) -> Unit = viewModel::onQueryChanged
            val onSearchClicked: (String) -> Unit = { _ -> /* query already pushed via ViewModel */ }
            val onCloseClicked: () -> Unit = navController::popBackStack
            SearchScreen(
                navController = navController,
                searchQuery = searchQuery,
                onSearchChanged = onSearchChanged,
                onSearchClicked = onSearchClicked,
                onCloseClicked = onCloseClicked,
                searchPagingItems = searchPagingItems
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
