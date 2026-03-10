package com.example.movieappcompose2.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "search_queries",
    indices = [Index(value = ["query"], unique = true)]
)
data class SearchQueryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val query: String,
    val lastUsedTs: Long
)
