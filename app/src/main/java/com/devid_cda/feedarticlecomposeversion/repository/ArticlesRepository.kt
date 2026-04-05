package com.devid_cda.feedarticlecomposeversion.repository

import com.devid_cda.feedarticlecomposeversion.R
import com.devid_cda.feedarticlecomposeversion.dtos.GetArticleDto
import com.devid_cda.feedarticlecomposeversion.dtos.NewArticleDto
import com.devid_cda.feedarticlecomposeversion.dtos.RegisterDto
import com.devid_cda.feedarticlecomposeversion.dtos.UpdateArticleDto
import com.devid_cda.feedarticlecomposeversion.dtos.UserResponseDto
import com.devid_cda.feedarticlecomposeversion.network.ApiInterface
import com.devid_cda.feedarticlecomposeversion.utils.ActionResource
import com.devid_cda.feedarticlecomposeversion.utils.MyPrefs
import com.devid_cda.feedarticlecomposeversion.utils.DataResource
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.Exception

@Singleton
class ArticlesRepository @Inject constructor(
    private val api: ApiInterface,
    private val myPrefs: MyPrefs
) {

    //    Register a new user
    suspend fun createUser(login: String, mdp: String): DataResource<UserResponseDto?> {
        return try {
            val response = api.createUser(RegisterDto(login, mdp))
            when (response?.code()) {
                200 -> {
                    val body = response.body()

                    myPrefs.setToken(body!!.token)
                    myPrefs.setUserId(body.id)
                    DataResource.Success(body)

                }

                303 -> DataResource.OnError(R.string.error_login_already_used)
                304 -> DataResource.OnError(R.string.error_account_not_created)
                400 -> DataResource.OnError(R.string.error_parameter)
                500, 503 -> DataResource.OnError(R.string.error_mysql)
                else -> DataResource.OnError(R.string.error_unknown)
            }
        } catch (e: Exception) {
            return DataResource.OnError(R.string.error_network)
        }
    }


    //    Login User
    suspend fun loginUser(login: String, mdp: String): DataResource<UserResponseDto?> {
        return try {
            val response = api.loginUser(login, mdp)
            when (response?.code()) {
                200 -> {
                    val body = response.body()
                    myPrefs.setToken(body!!.token)
                    myPrefs.setUserId(body.id)
                    DataResource.Success(body)

                }

                303 -> DataResource.OnError(R.string.error_login_already_used)
                304 -> DataResource.OnError(R.string.error_account_not_created)
                400 -> DataResource.OnError(R.string.error_parameter)
                500, 503 -> DataResource.OnError(R.string.error_mysql)
                else -> DataResource.OnError(R.string.error_unknown)
            }
        } catch (e: Exception) {
            return DataResource.OnError(R.string.error_network)
        }
    }

    //    Get all articles
    suspend fun getAllArticles(): DataResource<List<GetArticleDto>?> {
        return try {
            val response = api.getArticles()
            when (response?.code()) {
                200 -> {
                    val body = response.body()
                    DataResource.Success(body ?: emptyList())
                }

                400 -> DataResource.OnError(R.string.error_parameter)
                401 -> DataResource.OnError(R.string.error_unauthorized)
                422 -> DataResource.OnError(R.string.error_token_mismatch)
                503 -> DataResource.OnError(R.string.error_mysql)
                else -> DataResource.OnError(R.string.error_unknown)
            }
        } catch (e: Exception) {
            return DataResource.OnError(R.string.error_network)
        }
    }

    //    Create an article
    suspend fun createArticle(
        title: String,
        description: String,
        imageUrl: String,
        category: Int
    ): ActionResource {
        return try {
            val response = api.createArticle(
                NewArticleDto(
                    myPrefs.getUserId(),
                    title,
                    description,
                    imageUrl,
                    category
                )
            )
            when (response.code()) {
                201 -> ActionResource.StatusCreateDeleteUpdate(R.string.success_article_created)
                304 -> ActionResource.OnError(R.string.error_article_not_created)
                400 -> ActionResource.OnError(R.string.error_parameter)
                401 -> ActionResource.OnError(R.string.error_unauthorized)
                422 -> ActionResource.OnError(R.string.error_article_not_created)
                503 -> ActionResource.OnError(R.string.error_mysql)
                else -> ActionResource.OnError(R.string.error_unknown)
            }
        } catch (e: Exception) {
            return ActionResource.OnError(R.string.error_network)
        }
    }

//    Get an Article

    suspend fun getArticle(articleId: Long): DataResource<GetArticleDto?> {
        return try {
            val response = api.getArticle(articleId)
            when (response?.code()) {
                200 -> {
                    val body = response.body()
                    DataResource.Success(body)
                }

                303 -> DataResource.OnError(R.string.error_article_not_found)
                400 -> DataResource.OnError(R.string.error_parameter)
                401 -> DataResource.OnError(R.string.error_unauthorized)
                422 -> DataResource.OnError(R.string.error_article_not_found)
                503 -> DataResource.OnError(R.string.error_mysql)
                else -> DataResource.OnError(R.string.error_unknown)
            }

        } catch (e: Exception) {
            return DataResource.OnError(R.string.error_network)
        }

    }

    //    Update an article
    suspend fun updateArticle(
        articleId: Long,
        title: String,
        description: String,
        imageUrl: String,
        category: Int
    ): ActionResource {
        return try {
            val response = api.updateArticle(
                articleId,
                UpdateArticleDto(articleId, title, description, imageUrl, category)
            )

            when (response.code()) {
                201 -> ActionResource.StatusCreateDeleteUpdate(R.string.success_article_updated)
                303 -> ActionResource.OnError(R.string.error_ids_mismatch)
                304 -> ActionResource.OnError(R.string.error_article_not_updated)
                400 -> ActionResource.OnError(R.string.error_parameter)
                401 -> ActionResource.OnError(R.string.error_unauthorized_modification)
                422 -> ActionResource.OnError(R.string.error_article_not_updated_token_mismatch)
                503 -> ActionResource.OnError(R.string.error_mysql)
                else -> ActionResource.OnError(R.string.error_unknown)

            }

        } catch (e: Exception) {
            return ActionResource.OnError(R.string.error_network)
        }

    }

    //    Delete an article
    suspend fun deleteArticle(articleId: Long): ActionResource {
        return try {
            val response = api.deleteArticle(articleId)
            when (response.code()) {
                201 -> ActionResource.StatusCreateDeleteUpdate(R.string.success_article_deleted)
                304 -> ActionResource.OnError(R.string.error_article_not_deleted)
                400 -> ActionResource.OnError(R.string.error_parameter)
                401 -> ActionResource.OnError(R.string.error_delete_unauthorized_401)
                422 -> ActionResource.OnError(R.string.error_delete_token_user_mismatch_422)
                503 -> ActionResource.OnError(R.string.error_mysql)
                else -> ActionResource.OnError(R.string.error_unknown)

            }

        } catch (e: Exception) {
            return ActionResource.OnError(R.string.error_network)
        }
    }

}