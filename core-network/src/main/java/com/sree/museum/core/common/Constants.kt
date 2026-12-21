package com.sree.museum.core.common

object Constants {

    object Api {
        const val PAGE_SIZE = 30
        const val MAX_PAGES = 10
        const val DEFAULT_LANG = "en"
        const val ACCEPT_LANGUAGE = "Accept-Language"
    }

    object Cache {
        const val HTTP_CACHE_SIZE = 50L * 1024 * 1024 // 50 MB
        const val API_RESPONSE_TTL_MS = 5 * 60 * 1000L // 5 minutes
    }

    object Network {
        const val CONNECT_TIMEOUT = 30L
        const val READ_TIMEOUT = 30L
        const val WRITE_TIMEOUT = 30L
    }
}
