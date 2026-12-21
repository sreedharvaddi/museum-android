package com.sree.museum.collection.domain.model

data class MuseumItem(
    val id: Int,
    val primaryImageUrl: String,
    val thumbnailUrl: String,
    val title: String,
    val period: String,
    val location: String,
    val dated: String,
)
