package com.example.pocketlibrary.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "books")
data class BookEntity(
    @PrimaryKey val id: String,
    val title: String,
    val authors: String,
    val year: Int?,
    val coverUrl: String?,
    val photoBase64: String?, // store base64 encoded small image (nullable)
    val synced: Boolean = false
)
