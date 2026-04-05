package com.devid_cda.feedarticlecomposeversion.features.edit

import androidx.annotation.StringRes
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.devid_cda.feedarticlecomposeversion.R
import com.devid_cda.feedarticlecomposeversion.repository.ArticlesRepository
import com.devid_cda.feedarticlecomposeversion.screens.Screen
import com.devid_cda.feedarticlecomposeversion.utils.ActionResource
import com.devid_cda.feedarticlecomposeversion.utils.DataResource
import com.devid_cda.feedarticlecomposeversion.utils.isValidTitle
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject


data class EditUiState(
    val title: String = "",
    val description: String = "",
    val imageUrl: String = "",
    val selectedCategory: Int = 1,
    @StringRes val titleError: Int? = null,
    @StringRes val descriptionError: Int? = null,
    @StringRes val submissionError: Int? = null,
)

sealed class EditUiEvent() {
    data class TitleInput(val title: String) : EditUiEvent()
    data class DescInput(val desc: String) : EditUiEvent()
    data class ImageInput(val imageUrl: String) : EditUiEvent()
    data class CategorySelect(val category: Int) : EditUiEvent()
    data object OnSubmitArticle : EditUiEvent()
    data object ClearErrorMessages : EditUiEvent()
}

@HiltViewModel
class EditArticleViewModel @Inject constructor(
    private val repository: ArticlesRepository,
    savedStateHandle: SavedStateHandle
) :
    ViewModel() {

    private val articleId: Long = checkNotNull(savedStateHandle["articleId"])
    private var _uiState = MutableStateFlow(EditUiState())
    val uiState = _uiState.asStateFlow()

    private var _goToOtherScreen = MutableSharedFlow<Screen>()
    val goToOtherScreen = _goToOtherScreen.asSharedFlow()

    init {
        getArticle(articleId)
    }

    fun eventHandler(event: EditUiEvent) {
        when (event) {
            is EditUiEvent.TitleInput -> {
                _uiState.update {
                    it.copy(title = event.title)
                }
            }

            is EditUiEvent.DescInput -> {
                _uiState.update {
                    it.copy(description = event.desc)
                }

            }

            is EditUiEvent.CategorySelect -> {
                _uiState.update {
                    it.copy(selectedCategory = event.category)
                }
            }

            is EditUiEvent.ImageInput -> {
                _uiState.update {
                    it.copy(imageUrl = event.imageUrl)
                }
            }

            is EditUiEvent.OnSubmitArticle -> {
                editArticle()
            }

            is EditUiEvent.ClearErrorMessages -> _uiState.update {
                it.copy(
                    titleError = null,
                    descriptionError = null,
                    submissionError = null
                )
            }
        }
    }

    private fun getArticle(articleId: Long) {
        viewModelScope.launch {
            when (val response = repository.getArticle(articleId)) {
                is DataResource.Success -> {
                    response.data?.let { article ->
                        _uiState.update {
                            it.copy(
                                title = article.title,
                                description = article.description,
                                imageUrl = article.urlImage ?: "",
                                selectedCategory = article.category
                            )
                        }
                    }
                }

                is DataResource.OnError -> {
                    _uiState.update {
                        it.copy(
                            submissionError = response.errorMessage
                        )
                    }
                }
            }
        }

    }

    private fun editArticle() {
        if (_uiState.value.title.isBlank()) {
            _uiState.update { it.copy(titleError = R.string.error_title_empty) }
            return
        }
        if (!_uiState.value.title.isValidTitle()) {
            _uiState.update { it.copy(titleError = R.string.error_title_too_long) }
        }
        if (_uiState.value.description.isBlank()) {
            _uiState.update { it.copy(descriptionError = R.string.error_content_empty) }
            return
        }


        viewModelScope.launch {
            when (val response =
                repository.updateArticle(
                    articleId,
                    _uiState.value.title,
                    _uiState.value.description,
                    _uiState.value.imageUrl,
                    _uiState.value.selectedCategory
                )) {
                is ActionResource.StatusCreateDeleteUpdate -> {
                    _goToOtherScreen.emit(Screen.Main)
                }

                is ActionResource.OnError -> {
                    _uiState.update { it.copy(submissionError = response.errorMessage) }
                }
            }
        }

    }
}