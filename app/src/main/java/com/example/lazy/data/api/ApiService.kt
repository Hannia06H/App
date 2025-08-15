package com.example.lazy.data.api

import com.example.lazy.data.AuthInterceptor
import com.example.lazy.data.TokenManager
import com.example.lazy.data.model.*
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.RequestBody
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.*

interface ArticleApiService {


        // Login
        @FormUrlEncoded
        @POST("api/login")
        suspend fun login(
            @Field("email") email: String,
            @Field("password") password: String
        ): Response<LoginResponse>

        // Register
        @FormUrlEncoded
        @POST("api/register")
        suspend fun register(
            @Field("name") name: String,
            @Field("email") email: String,
            @Field("password") password: String,
            @Field("password_confirmation") passwordConfirmation: String
        ): Response<RegisterResponse>

        // Obtener todos los artículos
        @GET("api/articles")
        suspend fun getArticles(): List<Article>


    // Crear artículo
        @Multipart
        @POST("api/articles")
        suspend fun createArticle(
            @Part("name") name: RequestBody,
            @Part("description") description: RequestBody,
            @Part("price") price: RequestBody,
            @Part images: List<MultipartBody.Part>
        ): Response<ArticleResponse>

        // Actualizar artículo
        @Multipart
        @PUT("api/articles/{articleId}")
        suspend fun updateArticle(
            @Path("articleId") articleId: Int,
            @Part("name") name: RequestBody,
            @Part("description") description: RequestBody,
            @Part("price") price: RequestBody,
            @Part images: List<MultipartBody.Part>,
            @Part("remove_image_ids[]") removeImageIds: List<RequestBody>
        ): Response<ArticleResponse>

        // Eliminar artículo
        @DELETE("api/articles/{id}")
        suspend fun deleteArticle(@Path("id") id: Int): Response<Unit>
    }


    object RetrofitClient {
    private const val BASE_URL = "http://192.168.68.122:8000/"

    val articleApiService: ArticleApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ArticleApiService::class.java)
    }

    fun getInstance(tokenManager: TokenManager): ArticleApiService {
        val client = OkHttpClient.Builder()
            .addInterceptor(AuthInterceptor(tokenManager))
            .addInterceptor(HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BODY
            })
            .build()

        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .client(client)
            .build()
            .create(ArticleApiService::class.java)
    }
}



