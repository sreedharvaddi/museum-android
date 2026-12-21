package com.sree.museum.collection.data.local

import androidx.paging.PagingSource
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.sree.museum.collection.data.local.entity.MuseumItemEntity
import com.sree.museum.collection.data.local.entity.MuseumRemoteKeyEntity

@Dao
interface MuseumDao {

    @Query("SELECT * FROM museum_items ORDER BY position ASC")
    fun getMuseumItemsPagingSource(): PagingSource<Int, MuseumItemEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertItems(items: List<MuseumItemEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRemoteKeys(keys: List<MuseumRemoteKeyEntity>)

    @Query("SELECT * FROM museum_remote_keys WHERE id = :id")
    suspend fun getRemoteKey(id: Int): MuseumRemoteKeyEntity?

    @Query(
        "SELECT rk.* FROM museum_remote_keys AS rk " +
            "INNER JOIN museum_items AS mi ON rk.id = mi.id " +
            "ORDER BY mi.position ASC LIMIT 1"
    )
    suspend fun getFirstRemoteKey(): MuseumRemoteKeyEntity?

    @Query(
        "SELECT rk.* FROM museum_remote_keys AS rk " +
            "INNER JOIN museum_items AS mi ON rk.id = mi.id " +
            "ORDER BY mi.position DESC LIMIT 1"
    )
    suspend fun getLastRemoteKey(): MuseumRemoteKeyEntity?

    @Query("SELECT COUNT(*) FROM museum_items")
    suspend fun getItemCount(): Int

    @Query("DELETE FROM museum_items")
    suspend fun clearItems()

    @Query("DELETE FROM museum_remote_keys")
    suspend fun clearRemoteKeys()
}
