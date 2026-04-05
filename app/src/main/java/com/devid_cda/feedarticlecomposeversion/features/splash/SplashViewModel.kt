package com.devid_cda.feedarticlecomposeversion.features.splash

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.devid_cda.feedarticlecomposeversion.screens.Screen
import com.devid_cda.feedarticlecomposeversion.utils.MyPrefs
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SplashViewModel @Inject constructor(private val myPrefs: MyPrefs) : ViewModel() {

    private var _isLoggedInSharedFlow = MutableSharedFlow<Screen>()
    val isLoggedInSharedFlow = _isLoggedInSharedFlow.asSharedFlow()

    init {
        checkLoggedInStatus()
    }

    private fun checkLoggedInStatus() {
        viewModelScope.launch {
            delay(3000)
            if (myPrefs.getToken().isEmpty()) {
                _isLoggedInSharedFlow.emit(Screen.Login)
            } else
                _isLoggedInSharedFlow.emit(Screen.Main)
        }
    }
}