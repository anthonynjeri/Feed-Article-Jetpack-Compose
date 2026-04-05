package com.devid_cda.feedarticlecomposeversion.dtos


import com.squareup.moshi.Json

data class NewArticleDto(
    @Json(name = "id_u")
    val userId: Long,
    @Json(name = "title")
    val title: String,
    @Json(name = "desc")
    val desc: String,
    @Json(name = "image")
    val image: String,
    @Json(name = "cat")
    val cat: Int
)