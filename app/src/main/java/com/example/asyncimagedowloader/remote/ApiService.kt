package com.example.asyncimagedowloader.remote

import com.example.asyncimagedowloader.model.ImageItem
import retrofit2.http.GET
import retrofit2.http.Query



interface ApiService {

    @GET("v2/list")
    suspend fun getImages(
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 50
    ): List<ImageItem>

}