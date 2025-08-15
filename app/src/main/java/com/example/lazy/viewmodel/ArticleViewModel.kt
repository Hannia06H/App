package com.example.lazy.viewmodel

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lazy.data.TokenManager
import com.example.lazy.data.model.Article
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File
import java.io.InputStream

class ArticleViewModel : ViewModel() {

    private val _articles = MutableStateFlow<List<Article>>(emptyList())
    val articles: StateFlow<List<Article>> = _articles.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    init { fetchArticles() }

    fun fetchArticles() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val response = RetrofitClient.articleApiService.getArticles()
                _articles.value = response // response ya es List<Article>

            } catch (e: Exception) {
                _articles.value = emptyList()
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun createArticle(
        name: String,
        description: String?,
        price: Double,
        images: List<Uri>,
        context: Context,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val namePart = name.toRequestBody("text/plain".toMediaTypeOrNull())
                val descriptionPart = (description ?: "").toRequestBody("text/plain".toMediaTypeOrNull())
                val pricePart = price.toString().toRequestBody("text/plain".toMediaTypeOrNull())

                val parts = images.mapIndexed { index, uri ->
                    val file = uri.toFile(context)
                    val mimeType = context.contentResolver.getType(uri) ?: "image/*"
                    MultipartBody.Part.createFormData("images[]", file.name, file.asRequestBody(mimeType.toMediaTypeOrNull()))
                }

                val api = RetrofitClient.getInstance(TokenManager.getInstance(context))
                val response = api.createArticle(namePart, descriptionPart, pricePart, parts)

                if (response.isSuccessful) {
                    fetchArticles()
                    onSuccess()
                } else onError("Error: ${response.code()}")
            } catch (e: Exception) { onError(e.message ?: "Error desconocido") }
            finally { _isLoading.value = false }
        }
    }

    fun updateArticle(
        id: Int,
        name: String,
        description: String,
        price: Double,
        newImages: List<Uri>,
        removeImageIds: List<Int>,
        context: Context,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val namePart = name.toRequestBody("text/plain".toMediaTypeOrNull())
                val descriptionPart = description.toRequestBody("text/plain".toMediaTypeOrNull())
                val pricePart = price.toString().toRequestBody("text/plain".toMediaTypeOrNull())

                val imagesParts = newImages.map { uri ->
                    val file = uri.toFile(context)
                    val mimeType = context.contentResolver.getType(uri) ?: "image/*"
                    MultipartBody.Part.createFormData("images[]", file.name, file.asRequestBody(mimeType.toMediaTypeOrNull()))
                }

                val removeParts = removeImageIds.map { it.toString().toRequestBody("text/plain".toMediaTypeOrNull()) }

                val api = RetrofitClient.getInstance(TokenManager.getInstance(context))
                val response = api.updateArticle(id, namePart, descriptionPart, pricePart, imagesParts, removeParts)

                if (response.isSuccessful) {
                    fetchArticles()
                    onSuccess()
                } else onError("Error ${response.code()}: ${response.errorBody()?.string() ?: "Desconocido"}")
            } catch (e: Exception) { onError(e.message ?: "Error desconocido") }
            finally { _isLoading.value = false }
        }
    }

    fun deleteArticle(articleId: Int, onSuccess: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val api = RetrofitClient.articleApiService
                val response = api.deleteArticle(articleId)
                if (response.isSuccessful) {
                    fetchArticles()
                    onSuccess()
                } else onError("Error al eliminar: ${response.code()}")
            } catch (e: Exception) { onError(e.message ?: "Error desconocido") }
            finally { _isLoading.value = false }
        }
    }

    fun Uri.toFile(context: Context): File {
        val inputStream = context.contentResolver.openInputStream(this)
        val tempFile = File.createTempFile("temp_image", null, context.cacheDir)
        tempFile.outputStream().use { inputStream?.copyTo(it) }
        return tempFile
    }
}




