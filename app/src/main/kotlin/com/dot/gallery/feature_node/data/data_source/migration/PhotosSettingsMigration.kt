package com.dot.gallery.feature_node.data.data_source.migration

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

val MIGRATION_34_35 = object : Migration(34, 35) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("DROP TABLE IF EXISTS timeline_settings")
        db.execSQL("CREATE TABLE IF NOT EXISTS photos_settings (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, groupPhotosByMonth INTEGER NOT NULL DEFAULT 0, groupPhotosByYear INTEGER NOT NULL DEFAULT 0, groupPhotosInAlbums INTEGER NOT NULL DEFAULT 0, photosMediaOrder TEXT NOT NULL DEFAULT '{\"orderType\":{\"type\":\"com.dot.gallery.feature_node.domain.util.OrderType.Descending\"},\"orderType_date\":{\"type\":\"com.dot.gallery.feature_node.domain.util.OrderType.Descending\"}}', albumMediaOrder TEXT NOT NULL DEFAULT '{\"orderType\":{\"type\":\"com.dot.gallery.feature_node.domain.util.OrderType.Descending\"},\"orderType_date\":{\"type\":\"com.dot.gallery.feature_node.domain.util.OrderType.Descending\"}}')")
    }
}
