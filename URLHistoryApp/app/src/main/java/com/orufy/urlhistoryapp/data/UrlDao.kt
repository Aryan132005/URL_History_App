package com.orufy.urlhistoryapp.data

import androidx.lifecycle.LiveData
import androidx.room.*

@Dao
interface UrlDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUrl(urlEntity: UrlEntity)

    @Query("SELECT * FROM url_history ORDER BY timestamp DESC")
    fun getAllUrls(): LiveData<List<UrlEntity>>

    @Query("SELECT * FROM url_history ORDER BY timestamp DESC")
    suspend fun getAllUrlsList(): List<UrlEntity>

    @Query("DELETE FROM url_history")
    suspend fun deleteAllUrls()

    @Delete
    suspend fun deleteUrl(urlEntity: UrlEntity)
}