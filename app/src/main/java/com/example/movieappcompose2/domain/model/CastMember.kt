// domain/model/CastMember.kt
package com.example.movieappcompose2.domain.model

data class CastMember(
    val id: Long,
    val name: String,
    val character: String?,
    val profileUrl: String?
)
