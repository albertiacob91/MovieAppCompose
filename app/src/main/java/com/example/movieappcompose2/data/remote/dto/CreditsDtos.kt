// data/remote/dto/CreditsDtos.kt
package com.example.movieappcompose2.data.remote.dto

import com.google.gson.annotations.SerializedName

data class CreditsDto(
    val id: Long,
    val cast: List<CastDto>
)

data class CastDto(
    val id: Long,
    val name: String,
    val character: String?,
    @SerializedName("profile_path")
    val profilePath: String?,
    val order: Int
)
