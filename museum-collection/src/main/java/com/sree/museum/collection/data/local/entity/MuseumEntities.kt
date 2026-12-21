package com.sree.museum.collection.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.sree.museum.collection.data.api.model.MuseumItemResponse
import com.sree.museum.collection.domain.model.MuseumItem

@Entity(tableName = "museum_items")
data class MuseumItemEntity(
    @PrimaryKey val id: Int,
    val position: Long,
    val primaryImageUrl: String,
    val thumbnailUrl: String,
    val title: String,
    val period: String,
    val location: String,
    val dated: String,
)

@Entity(tableName = "museum_remote_keys")
data class MuseumRemoteKeyEntity(
    @PrimaryKey val id: Int,
    val page: Int,
    val prevPage: Int?,
    val nextPage: Int?,
    val endOfPaginationReached: Boolean,
)

fun MuseumItemResponse.toEntity(position: Long) = MuseumItemEntity(
    id = objectID,
    position = position,
    primaryImageUrl = primaryImage,
    thumbnailUrl = primaryImageSmall,
    title = title.ifBlank { objectName },
    period = period.ifBlank { dynasty }.ifBlank { objectDate },
    location = department,
    dated = objectDate,
)

fun MuseumItemEntity.toDomain() = MuseumItem(
    id = id,
    primaryImageUrl = primaryImageUrl,
    thumbnailUrl = thumbnailUrl,
    title = title,
    period = period,
    location = location,
    dated = dated,
)
