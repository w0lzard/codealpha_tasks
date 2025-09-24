package com.ryuken.quotopia.network

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import okhttp3.Interceptor
import okhttp3.Response
import java.io.IOException

object RetrofitClient {
    private const val BASE_URL = "https://api.animechan.io/"
    
    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BASIC // Reduced logging to prevent crashes
    }
    
    // Retry interceptor for failed requests
    private val retryInterceptor = Interceptor { chain ->
        val request = chain.request()
        var response: Response? = null
        var exception: IOException? = null
        
        // Try up to 3 times
        repeat(3) { attempt ->
            try {
                response?.close() // Close previous response if exists
                response = chain.proceed(request)
                if (response?.isSuccessful == true) {
                    return@Interceptor response!!
                }
            } catch (e: IOException) {
                exception = e
                if (attempt == 2) { // Last attempt
                    throw e
                }
                // Wait before retry (exponential backoff)
                Thread.sleep((1000 * (attempt + 1)).toLong())
            }
        }
        
        response ?: throw (exception ?: IOException("Unknown error"))
    }
    
    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(retryInterceptor)
        .addInterceptor(loggingInterceptor)
        .connectTimeout(15, TimeUnit.SECONDS) // Reduced timeout
        .readTimeout(20, TimeUnit.SECONDS)
        .writeTimeout(15, TimeUnit.SECONDS)
        .callTimeout(30, TimeUnit.SECONDS) // Overall call timeout
        .retryOnConnectionFailure(true)
        .build()
    
    private val retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
    
    val quotesApiService: QuotesApiService = retrofit.create(QuotesApiService::class.java)
    
    // Separate client for Waifu.pics API
    private val waifuRetrofit = Retrofit.Builder()
        .baseUrl("https://api.waifu.pics/")
        .client(okHttpClient)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
    
    val waifuApiService: WaifuApiService = waifuRetrofit.create(WaifuApiService::class.java)
}
