package com.devid_cda.feedarticlecomposeversion.features.main

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.devid_cda.feedarticlecomposeversion.repository.ArticlesRepository
import com.devid_cda.feedarticlecomposeversion.screens.Screen
import com.devid_cda.feedarticlecomposeversion.utils.ActionResource
import com.devid_cda.feedarticlecomposeversion.utils.MyPrefs
import com.devid_cda.feedarticlecomposeversion.utils.DataResource
import com.devid_cda.feedarticlecomposeversion.utils.createdAtFormat
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ArticleUi(
    val id: Long,
    val title: String,
    val content: String,
    val imageUrl: String?,
    val category: Int,
    val createdAt: String,
    val isOwned: Boolean
)

data class MessagesUi(
    @StringRes val errorMessage: Int? = null,
    @StringRes val successMessage: Int? = null
)

data class MainUiState(
    val articles: List<ArticleUi> = emptyList(),
    val selectedCategory: Int = 0,
    val isLoading: Boolean = false,
    @StringRes val errorMessage: Int? = null,
    @StringRes val successMessage: Int? = null
)

sealed class MainUiEvent {
    data class CategorySelected(val categoryId: Int) : MainUiEvent()
    data class ArticleClick(val article: ArticleUi) : MainUiEvent()
    data object OnAddClick : MainUiEvent()
    data object OnLogoutClick : MainUiEvent()
    data object OnRefresh : MainUiEvent()
    data object ClearErrorMessages : MainUiEvent()
    data class DeleteArticle(val articleId: Long) : MainUiEvent()
}

@HiltViewModel
class MainViewModel @Inject constructor(
    private val repository: ArticlesRepository,
    private val myPrefs: MyPrefs
) : ViewModel() {
    private var _uiState = MutableStateFlow(MainUiState())
    val uiState = _uiState.asStateFlow()



    private var _goToOtherScreen = MutableSharedFlow<String>()
    val goToOtherScreen = _goToOtherScreen.asSharedFlow()

    private var _goToLogin = MutableSharedFlow<Unit>()
    val goToLogin = _goToLogin.asSharedFlow()

    private var allArticles: List<ArticleUi> = emptyList()


    init {
        getArticles()
    }

    fun eventHandler(event: MainUiEvent) {
        when (event) {
            is MainUiEvent.CategorySelected -> selectedCategory(event.categoryId)
            is MainUiEvent.OnAddClick -> viewModelScope.launch { _goToOtherScreen.emit(Screen.Create.route) }
            is MainUiEvent.OnLogoutClick -> {
                myPrefs.cleaAll()
                viewModelScope.launch { _goToLogin.emit(Unit) }
            }

            is MainUiEvent.OnRefresh -> getArticles()
            is MainUiEvent.ClearErrorMessages -> _uiState.update {
                it.copy(
                    errorMessage = null,
                    successMessage = null
                )
            }

            is MainUiEvent.ArticleClick -> {
                if (event.article.isOwned) {
                    viewModelScope.launch {
                        _goToOtherScreen.emit(Screen.Edit.articleRoute(event.article.id))
                    }
                }

            }

            is MainUiEvent.DeleteArticle -> {
                deleteArticle(event.articleId)
            }
        }
    }

    private fun getArticles() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            when (val response = repository.getAllArticles()) {
                is DataResource.OnError -> {
//                    _errorState.emit(MessagesUi(errorMessage = response.errorMessage))
                    _uiState.update {
                        it.copy(errorMessage = response.errorMessage, isLoading = false)
                    }
                }

                is DataResource.Success -> {
                    allArticles = response.data?.map { article ->
                        ArticleUi(
                            id = article.id,
                            title = article.title,
                            content = article.description,
                            imageUrl = article.urlImage,
                            category = article.category,
                            createdAt = article.createdAt.createdAtFormat(),
                            isOwned = (myPrefs.getUserId() == article.userId)
                        )
                    } ?: emptyList()



                    _uiState.update {
                        it.copy(articles = filterArticles(it.selectedCategory), isLoading = false)
                    }
                }

            }
        }
    }


    private fun selectedCategory(catId: Int) {
        _uiState.update {
            it.copy(selectedCategory = catId, articles = filterArticles(catId))
        }
    }

    private fun filterArticles(catId: Int): List<ArticleUi> =
        if (catId == 0) allArticles
        else allArticles.filter { it.category == catId }


    private fun deleteArticle(articleId: Long) {
        viewModelScope.launch {

            when (val response = repository.deleteArticle(articleId)) {
                is ActionResource.OnError -> {
                    _uiState.update {
                        it.copy(errorMessage = response.errorMessage)
                    }
                }

                is ActionResource.StatusCreateDeleteUpdate -> {
                    _uiState.update {
                        it.copy(successMessage = response.message)
                    }
                    getArticles()
                }
            }
        }
    }

}