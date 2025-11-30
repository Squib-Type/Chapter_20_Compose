package com.example.chapter_20

import android.content.ContentValues.TAG
import android.util.Log
import android.view.View
import android.widget.ProgressBar
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.chapter_20.api.GalleryItem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch


private const val TAG = "PhotoGalleryViewModel"

open class PhotoGalleryViewModel :ViewModel() {

    private val photoRepository = PhotoRepository()
    private var page = 1

    private val _galleryItems: MutableStateFlow<List<GalleryItem>> =
        MutableStateFlow(emptyList())
    open val galleryItems: Flow<List<GalleryItem>>
        get() = _galleryItems.asStateFlow()

    init {
        viewModelScope.launch {
            try {
                var items = photoRepository.fetchPhotos(page)
                page ++
                Log.d(TAG, "Initial Items received: $items")

                while (items.isEmpty()) {
                    val reloadedItems = photoRepository.fetchPhotos(page)
                    items = reloadedItems
                    Log.d(TAG, " Reloaded Items received: $items")

                }

                _galleryItems.value = filterOutNullUrls(items)

            } catch (ex: Exception) {
                Log.e(TAG, "Failed to fetch Initial gallery items", ex)
                refreshData()
            }
        }
    }

    fun getStuff(progressBar: ProgressBar?){
        viewModelScope.launch {
            try {
                progressBar?.visibility = View.GONE
                var items = photoRepository.fetchPhotos(page)
                page++
                Log.d(TAG, " Refreshed Items received: $items")
                _galleryItems.value = filterOutNullUrls(items)

            } catch (ex: Exception) {
                Log.e(TAG, "Failed to fetch Refresh gallery items", ex)
            }
        }
    }

    fun refreshData(){
        viewModelScope.launch {
            try {
                var items = photoRepository.fetchPhotos(page)
                page ++

                Log.d(TAG, " Refreshed Items received: $items")

                while (items.isEmpty()) {
                    val reloadedItems = photoRepository.fetchPhotos(page)
                    page ++
                    items = reloadedItems
                    Log.d(TAG, " Reloaded Items received: $items")
                }

                _galleryItems.value = filterOutNullUrls(items)
            } catch (ex: Exception) {
                Log.e(TAG, "Failed to fetch Refresh gallery items", ex)
            }
        }
    }

    fun  filterOutNullUrls(items: List<GalleryItem>): List<GalleryItem> {
        return items.filter { it.url != null && it.src.medium != null }
            .map { galleryItem ->
                if (galleryItem.src.medium == null) {
                    val updatedSrc = galleryItem.src.copy(medium = "https://via.placeholder.com/150")
                    galleryItem.copy(src = updatedSrc)
                } else {
                    galleryItem
                }
            }
    }

    fun setGalleryItems(dummyData: List<GalleryItem>) {

    }
}

class PhotoGalleryViewModelFactory : ViewModelProvider.Factory{
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return PhotoGalleryViewModel() as T
    }
}