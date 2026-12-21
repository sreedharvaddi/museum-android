package com.sree.museum.core.data.repository

import androidx.paging.PagingConfig
import androidx.paging.PagingSource

/**
 * Helper to create a paging config with sensible defaults.
 */
fun pagingConfig(
    pageSize: Int = 30,
    prefetchDistance: Int = 10,
    initialLoadSize: Int = pageSize * 2,
): PagingConfig = PagingConfig(
    pageSize = pageSize,
    prefetchDistance = prefetchDistance,
    initialLoadSize = initialLoadSize,
    enablePlaceholders = false,
)
