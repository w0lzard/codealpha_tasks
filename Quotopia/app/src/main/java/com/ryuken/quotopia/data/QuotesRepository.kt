package com.ryuken.quotopia.data

import com.ryuken.quotopia.network.RetrofitClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.withContext
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.withTimeoutOrNull
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.io.IOException
import retrofit2.HttpException

class QuotesRepository {
    private val quotesApiService = RetrofitClient.quotesApiService
    private val waifuApiService = RetrofitClient.waifuApiService
    
    suspend fun getRandomQuote(): Result<Quote> {
        return withContext(Dispatchers.IO) {
            try {
                // Fetch quote with timeout
                val quoteResponse = withTimeoutOrNull(15000) { // 15 second timeout
                    quotesApiService.getRandomQuote()
                }
                
                if (quoteResponse == null) {
                    return@withContext Result.failure(Exception("Request timed out. Please check your internet connection."))
                }
                
                // Validate response status
                if (quoteResponse.status != "success") {
                    return@withContext Result.failure(Exception("API returned error status: ${quoteResponse.status ?: "unknown"}"))
                }
                
                // Convert response to Quote with null safety
                val quote = Quote.fromAnimechanResponse(quoteResponse)
                if (quote == null) {
                    return@withContext Result.failure(Exception("Invalid quote data received from API"))
                }
                
                // Try to fetch character image (non-blocking, optional)
                val imageUrl = try {
                    withTimeoutOrNull(10000) { // 10 second timeout for image
                        waifuApiService.getRandomWaifuImage().url
                    } ?: ""
                } catch (e: Exception) {
                    "" // Fallback to empty string if image fetch fails
                }
                
                // Create final quote with image
                val finalQuote = quote.copy(characterImageUrl = imageUrl)
                Result.success(finalQuote)
                
            } catch (e: TimeoutCancellationException) {
                Result.failure(Exception("Request timed out. Please check your internet connection."))
            } catch (e: UnknownHostException) {
                Result.failure(Exception("No internet connection. Please check your network settings."))
            } catch (e: SocketTimeoutException) {
                Result.failure(Exception("Connection timed out. Please try again."))
            } catch (e: HttpException) {
                val errorMsg = when (e.code()) {
                    429 -> "Too many requests. Please wait a moment before trying again."
                    500, 502, 503 -> "Server is temporarily unavailable. Please try again later."
                    404 -> "Quote service not found. Please try again."
                    else -> "Network error (${e.code()}). Please try again."
                }
                Result.failure(Exception(errorMsg))
            } catch (e: IOException) {
                Result.failure(Exception("Network error. Please check your internet connection."))
            } catch (e: Exception) {
                Result.failure(Exception("An unexpected error occurred: ${e.message ?: "Unknown error"}"))
            }
        }
    }
}
