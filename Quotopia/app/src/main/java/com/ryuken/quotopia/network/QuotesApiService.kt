package com.ryuken.quotopia.network

import com.ryuken.quotopia.data.AnimechanResponse
import retrofit2.http.GET

interface QuotesApiService {
    @GET("v1/quotes/random")
    suspend fun getRandomQuote(): AnimechanResponse
}
