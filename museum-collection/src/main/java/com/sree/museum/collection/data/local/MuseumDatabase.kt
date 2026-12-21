package com.sree.museum.collection.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.sree.museum.collection.data.local.entity.MuseumItemEntity
import com.sree.museum.collection.data.local.entity.MuseumRemoteKeyEntity

@Database(
    entities = [MuseumItemEntity::class, MuseumRemoteKeyEntity::class],
    version = 2,
    exportSchema = false,
)
abstract class MuseumDatabase : RoomDatabase() {
    abstract fun museumDao(): MuseumDao

    companion object {
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `museum_items_new` (" +
                        "`id` INTEGER NOT NULL, " +
                        "`position` INTEGER NOT NULL, " +
                        "`primaryImageUrl` TEXT NOT NULL, " +
                        "`thumbnailUrl` TEXT NOT NULL, " +
                        "`title` TEXT NOT NULL, " +
                        "`period` TEXT NOT NULL, " +
                        "`location` TEXT NOT NULL, " +
                        "`dated` TEXT NOT NULL, " +
                        "PRIMARY KEY(`id`))"
                )
                db.execSQL(
                    "INSERT INTO `museum_items_new` " +
                        "(`id`, `position`, `primaryImageUrl`, `thumbnailUrl`, `title`, `period`, `location`, `dated`) " +
                        "SELECT `id`, `position`, `primaryImageUrl`, `thumbnailUrl`, `description`, `dated`, `location`, `dated` " +
                        "FROM `museum_items`"
                )
                db.execSQL("DROP TABLE `museum_items`")
                db.execSQL("ALTER TABLE `museum_items_new` RENAME TO `museum_items`")
            }
        }
    }
}
