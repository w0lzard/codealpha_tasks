package com.ryuken.quotopia.network

import com.google.gson.annotations.SerializedName
import retrofit2.http.GET

data class WaifuResponse(
    @SerializedName("url")
    val url: String
)

interface WaifuApiService {
    @GET("sfw/waifu")
    suspend fun getRandomWaifuImage(): WaifuResponse
}
