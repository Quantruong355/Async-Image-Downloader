package com.example.asyncimagedowloader.screen

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.work.Constraints
import androidx.work.Data
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.example.asyncimagedowloader.model.ImageItem
import com.example.asyncimagedowloader.remote.RetrofitClient
import com.example.asyncimagedowloader.utils.FileDownloader
import com.example.asyncimagedowloader.utils.ImageDownloadWorker
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ImageDownloadState(
    val imageItem : ImageItem,
    val progress: Int = 0
)
@HiltViewModel
class ImageViewModel @Inject constructor(
    private val downloader: FileDownloader
) : ViewModel() {

    private val _imageList = MutableStateFlow<List<ImageItem>>(emptyList())
    val imageList: StateFlow<List<ImageItem>> = _imageList

    private val _imageState = MutableStateFlow<List<ImageDownloadState>>(emptyList())
    val imageState: StateFlow<List<ImageDownloadState>> = _imageState


    init {
        fetchImages()
    }

    private fun fetchImages(){
        viewModelScope.launch {
            try{
                val response = RetrofitClient.apiService.getImages()
                _imageState.value = response.map { ImageDownloadState(it) }
            } catch (e: Exception){
                e.printStackTrace()
            }
        }
    }

    fun downloadSingleImage(id: String, url: String){
        viewModelScope.launch {
            downloader.downloadFile(url,"Image_$id").collect { percent ->
                _imageState.update { currentList ->
                    currentList.map { state ->
                        if(state.imageItem.id == id){
                            state.copy(progress = percent)
                        } else {
                            state
                        }
                    }
                }
            }
        }
    }

    fun downloadAllImages(context: android.content.Context) {

        val urls = _imageState.value.map { it.imageItem.downloadUrl }.toTypedArray()

        if (urls.isEmpty()) return

        // Nhét mảng URL vào đối tượng Data của WorkManager
        val inputData = Data.Builder()
            .putStringArray("URL_LIST", urls)
            .build()

        // Chỉ tải khi có mạng
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        // Tạo Request
        val downloadRequest = OneTimeWorkRequestBuilder<ImageDownloadWorker>()
            .setInputData(inputData)
            .setConstraints(constraints)
            .build()

        // Ném cho hệ thống chạy
        WorkManager.getInstance(context).enqueue(downloadRequest)
    }

}