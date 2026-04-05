package com.devid_cda.feedarticlecomposeversion.features.create

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.devid_cda.feedarticlecomposeversion.R
import com.devid_cda.feedarticlecomposeversion.repository.ArticlesRepository
import com.devid_cda.feedarticlecomposeversion.screens.Screen
import com.devid_cda.feedarticlecomposeversion.utils.ActionResource
import com.devid_cda.feedarticlecomposeversion.utils.isValidTitle
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject


data class CreateUiState(
    val title: String = "",
    val description: String = "",
    val imageUrl: String = "",
    val selectedCategory: Int = 1,
    @StringRes val titleError: Int? = null,
    @StringRes val descriptionError: Int? = null,
    @StringRes val submissionError: Int? = null,
)

sealed class CreateUiEvent() {
    data class TitleInput(val title: String) : CreateUiEvent()
    data class DescInput(val desc: String) : CreateUiEvent()
    data class ImageInput(val imageUrl: String) : CreateUiEvent()
    data class CategorySelect(val category: Int) : CreateUiEvent()
    data object OnSubmitArticle : CreateUiEvent()
    data object ClearErrorMessages : CreateUiEvent()
}

@HiltViewModel
class CreateViewModel @Inject constructor(
    private val repository: ArticlesRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow(CreateUiState())
    val uiState = _uiState.asStateFlow()

    private var _goToMainScreen = MutableSharedFlow<Screen>()
    val goToScreen = _goToMainScreen.asSharedFlow()


    fun eventHandler(event: CreateUiEvent) {
        when (event) {
            is CreateUiEvent.TitleInput -> {
                _uiState.update {
                    it.copy(title = event.title)
                }
            }

            is CreateUiEvent.DescInput -> {
                _uiState.update {
                    it.copy(description = event.desc)
                }

            }

            is CreateUiEvent.CategorySelect -> {
                _uiState.update {
                    it.copy(selectedCategory = event.category)
                }
            }

            is CreateUiEvent.ImageInput -> {
                _uiState.update {
                    it.copy(imageUrl = event.imageUrl)
                }
            }

            is CreateUiEvent.OnSubmitArticle -> {
                createArticle()
            }

            is CreateUiEvent.ClearErrorMessages -> _uiState.update {
                it.copy(
                    titleError = null,
                    descriptionError = null,
                    submissionError = null
                )
            }
        }
    }

    private fun createArticle() {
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
                repository.createArticle(
                    _uiState.value.title,
                    _uiState.value.description,
                    _uiState.value.imageUrl,
                    _uiState.value.selectedCategory
                )) {
                is ActionResource.StatusCreateDeleteUpdate -> {
                    _goToMainScreen.emit(Screen.Main)
                }

                is ActionResource.OnError -> {
                    _uiState.update { it.copy(submissionError = response.errorMessage) }
                }
            }
        }

    }
}