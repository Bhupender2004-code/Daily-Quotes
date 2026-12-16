package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface FavouriteQuoteDao {
  @Query("SELECT * FROM favourite_quotes ORDER BY savedAt DESC")
  fun observeAllFavourites(): Flow<List<FavouriteQuoteEntity>>

  @Query("SELECT id FROM favourite_quotes")
  fun observeFavouriteIds(): Flow<List<Int>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertFavourite(entity: FavouriteQuoteEntity)

  @Query("DELETE FROM favourite_quotes WHERE id = :quoteId")
  suspend fun deleteById(quoteId: Int)

  @Query("SELECT EXISTS(SELECT 1 FROM favourite_quotes WHERE id = :quoteId)")
  suspend fun isFavourite(quoteId: Int): Boolean
}
