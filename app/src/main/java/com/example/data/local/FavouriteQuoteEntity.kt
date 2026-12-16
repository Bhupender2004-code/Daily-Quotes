package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "favourite_quotes")
data class FavouriteQuoteEntity(
  @PrimaryKey val id: Int,
  val text: String,
  val author: String,
  val savedAt: Long,
)
