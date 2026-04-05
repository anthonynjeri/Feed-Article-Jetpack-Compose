package com.devid_cda.feedarticlecomposeversion.network

import com.devid_cda.feedarticlecomposeversion.dtos.GetArticleDto
import com.devid_cda.feedarticlecomposeversion.dtos.GetArticlesDto
import com.devid_cda.feedarticlecomposeversion.dtos.NewArticleDto
import com.devid_cda.feedarticlecomposeversion.dtos.RegisterDto
import com.devid_cda.feedarticlecomposeversion.dtos.UpdateArticleDto
import com.devid_cda.feedarticlecomposeversion.dtos.UserResponseDto
import com.devid_cda.feedarticlecomposeversion.utils.NoAuth
import com.devid_cda.feedarticlecomposeversion.utils.RequiresAuth
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface ApiInterface {
    //    user
    @NoAuth
    @PUT(ApiRoute.REGISTER_USER)
    suspend fun createUser(
        @Body userRegisterDto: RegisterDto
    ): Response<UserResponseDto>?

    @NoAuth
    @FormUrlEncoded
    @POST(ApiRoute.LOGIN_USER)
    suspend fun loginUser(
        @Field("login") userName: String,
        @Field("mdp") password: String
    ): Response<UserResponseDto>?

    @RequiresAuth
    @GET(ApiRoute.GET_ARTICLES)
    suspend fun getArticles(
    ): Response<List<GetArticleDto>>?


    @RequiresAuth
    @GET("${ApiRoute.GET_ARTICLE}/{id}")
    suspend fun getArticle(
        @Path("id") articleId: Long,
    ): Response<GetArticleDto>?

    @RequiresAuth
    @POST("${ApiRoute.UPDATE_ARTICLE}/{id}")
    suspend fun updateArticle(
        @Path("id") articleId: Long,
        @Body articleUpdateDto: UpdateArticleDto
    ): Response<Unit>

    @RequiresAuth
    @PUT(ApiRoute.ADD_ARTICLE)
    suspend fun createArticle(
        @Body newArticleDto: NewArticleDto
    ): Response<Unit>

    @RequiresAuth
    @DELETE("${ApiRoute.DELETE_ARTICLE}/{id}")
    suspend fun deleteArticle(
        @Path("id") articleId: Long,
    ): Response<Unit>
}