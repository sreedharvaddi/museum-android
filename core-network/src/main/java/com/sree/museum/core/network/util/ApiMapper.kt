package com.sree.museum.core.network.util

/**
 * Converts an API response model to a domain data class.
 */
interface ApiModel<Domain> {
    fun toDomain(): Domain
}

/**
 * Extension to convert a list of API models to domain models.
 * Usage: apiList.mapDomain(ApiModel::toDomain)
 */
fun <Domain : Any> List<ApiModel<Domain>>.mapDomain(): List<Domain> =
    map { it.toDomain() }
