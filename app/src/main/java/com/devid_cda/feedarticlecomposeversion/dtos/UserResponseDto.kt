package com.devid_cda.feedarticlecomposeversion.dtos


import com.squareup.moshi.Json

data class UserResponseDto(
    @Json(name = "id")
    val id: Long,
    @Json(name = "token")
    val token: String
)