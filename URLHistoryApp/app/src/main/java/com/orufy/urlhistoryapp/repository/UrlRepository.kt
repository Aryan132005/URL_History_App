package com.orufy.urlhistoryapp.repository

import androidx.lifecycle.LiveData
import com.orufy.urlhistoryapp.data.UrlDao
import com.orufy.urlhistoryapp.data.UrlEntity

class UrlRepository(private val urlDao: UrlDao) {
    val allUrls: LiveData<List<UrlEntity>> = urlDao.getAllUrls()

    suspend fun insertUrl(url: String) {
        val urlEntity = UrlEntity(url = url, timestamp = System.currentTimeMillis())
        urlDao.insertUrl(urlEntity)
    }

    suspend fun getAllUrlsList(): List<UrlEntity> = urlDao.getAllUrlsList()
    suspend fun deleteAllUrls() = urlDao.deleteAllUrls()
    suspend fun deleteUrl(urlEntity: UrlEntity) = urlDao.deleteUrl(urlEntity)
}