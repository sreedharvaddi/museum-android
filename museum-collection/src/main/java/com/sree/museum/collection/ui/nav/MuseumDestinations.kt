package com.sree.museum.collection.ui.nav

object MuseumDestinations {
    const val LIST_ROUTE = "museum_list"
    const val DETAIL_QUERY_KEY = "path"

    const val SEARCH_ROUTE = "museum_search"

    object List {
        val ROUTE = LIST_ROUTE
    }

    object Detail {
        const val ROUTE_WITH_ARGS = "detail?path={$DETAIL_QUERY_KEY}"

        fun createRoute(path: String): String {
            return "detail?path=${java.net.URLEncoder.encode(path, "UTF-8")}"
        }
    }
}
