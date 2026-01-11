package com.schwarckstudio.lionfitness.ui.screens.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor() : ViewModel() {

    private val _uiState = MutableStateFlow<ProfileUiState>(ProfileUiState.Loading)
    val uiState = _uiState.asStateFlow()

    private var isDataLoaded = false

    init {
        loadData()
    }

    fun loadData() {
        if (isDataLoaded) return

        viewModelScope.launch {
            _uiState.value = ProfileUiState.Loading
            delay(500)
            _uiState.value = ProfileUiState.Success
            isDataLoaded = true
        }
    }
}

sealed class ProfileUiState {
    object Loading : ProfileUiState()
    object Success : ProfileUiState()
}
