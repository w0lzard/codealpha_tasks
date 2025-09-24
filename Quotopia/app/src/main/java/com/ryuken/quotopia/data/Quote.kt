package com.ryuken.quotopia.data

import com.google.gson.annotations.SerializedName

data class AnimechanResponse(
    @SerializedName("status")
    val status: String?,
    @SerializedName("data")
    val data: QuoteData?
)

data class QuoteData(
    @SerializedName("content")
    val text: String?,
    @SerializedName("anime")
    val anime: AnimeInfo?,
    @SerializedName("character")
    val character: CharacterInfo?
)

data class AnimeInfo(
    @SerializedName("id")
    val id: Int?,
    @SerializedName("name")
    val name: String?,
    @SerializedName("altName")
    val altName: String?
)

data class CharacterInfo(
    @SerializedName("id")
    val id: Int?,
    @SerializedName("name")
    val name: String?
)

// Enhanced Quote data class with character image
data class Quote(
    val text: String,
    val author: String,
    val show: String,
    val characterImageUrl: String = ""
) {
    companion object {
        fun fromAnimechanResponse(response: AnimechanResponse, imageUrl: String = ""): Quote? {
            val data = response.data ?: return null
            val text = data.text?.takeIf { it.isNotBlank() } ?: return null
            val character = data.character?.name?.takeIf { it.isNotBlank() } ?: "Unknown Character"
            val anime = data.anime?.name?.takeIf { it.isNotBlank() } ?: "Unknown Anime"
            
            return Quote(
                text = text,
                author = character,
                show = anime,
                characterImageUrl = imageUrl
            )
        }
    }
}
