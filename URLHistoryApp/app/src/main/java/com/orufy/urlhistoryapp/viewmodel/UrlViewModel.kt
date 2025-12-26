package com.orufy.urlhistoryapp.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.orufy.urlhistoryapp.data.AppDatabase
import com.orufy.urlhistoryapp.data.UrlEntity
import com.orufy.urlhistoryapp.network.ApiService
import com.orufy.urlhistoryapp.network.UrlUploadRequest
import com.orufy.urlhistoryapp.repository.UrlRepository
import kotlinx.coroutines.launch

class UrlViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: UrlRepository
    val allUrls: LiveData<List<UrlEntity>>
    private val _uploadStatus = MutableLiveData<UploadStatus>()
    val uploadStatus: LiveData<UploadStatus> = _uploadStatus
    private val apiService = ApiService.create()

    init {
        val urlDao = AppDatabase.getDatabase(application).urlDao()
        repository = UrlRepository(urlDao)
        allUrls = repository.allUrls
    }

    fun insertUrl(url: String) = viewModelScope.launch {
        repository.insertUrl(url)
    }

    fun deleteAllUrls() = viewModelScope.launch {
        repository.deleteAllUrls()
    }

    fun uploadUrls() = viewModelScope.launch {
        try {
            _uploadStatus.value = UploadStatus.Loading
            val urls = repository.getAllUrlsList()
            if (urls.isEmpty()) {
                _uploadStatus.value = UploadStatus.Error("No URLs to upload")
                return@launch
            }
            val response = apiService.uploadUrls(UrlUploadRequest(urls))
            if (response.isSuccessful) {
                _uploadStatus.value = UploadStatus.Success("Successfully uploaded ${urls.size} URLs")
            } else {
                _uploadStatus.value = UploadStatus.Error("Upload failed: ${response.code()}")
            }
        } catch (e: Exception) {
            _uploadStatus.value = UploadStatus.Error("Upload failed: ${e.message}")
        }
    }

    fun resetUploadStatus() {
        _uploadStatus.value = UploadStatus.Idle
    }

    sealed class UploadStatus {
        object Idle : UploadStatus()
        object Loading : UploadStatus()
        data class Success(val message: String) : UploadStatus()
        data class Error(val message: String) : UploadStatus()
    }
}