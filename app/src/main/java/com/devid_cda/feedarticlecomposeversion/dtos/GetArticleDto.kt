package com.devid_cda.feedarticlecomposeversion.dtos


import com.squareup.moshi.Json

data class GetArticleDto(
    @Json(name = "id")
    val id: Long,
    @Json(name = "titre")
    val title: String,
    @Json(name = "descriptif")
    val description: String,
    @Json(name = "url_image")
    val urlImage: String,
    @Json(name = "categorie")
    val category: Int,
    @Json(name = "created_at")
    val createdAt: String,
    @Json(name = "id_u")
    val userId: Long
)