package com.example.campingscv

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface CampsDao {
    @Query("SELECT * FROM camps")
    fun getAllItemsStream(): Flow<List<Camps>>

    @Insert
    suspend fun insertcamp(camp: Camps)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(camps: List<Camps>)

    @Delete
    suspend fun deletecamp(camp: Camps)

    @Query("SELECT * FROM camps WHERE favorite = 1")
    fun getFavorites(): Flow<List<Camps>>

    @Query("UPDATE camps SET favorite = :favorite WHERE campID = :campId")
    suspend fun updateFavorite(campId: Int, favorite: Int)
}