package com.example.drawingo.ar.ui

import android.graphics.Bitmap
import androidx.lifecycle.ViewModel
import com.example.drawingo.model.DrawnStroke
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

sealed class DrawingoObjectUiState {
    data object Loading : DrawingoObjectUiState()
    data class DownloadingModel(val attempt: Int = 1) : DrawingoObjectUiState()
    data class Error(val message: String) : DrawingoObjectUiState()
    data class Ready(
        val cutoutBitmap: Bitmap,
        val selectedMotion: String = "NONE",
        val strokes: List<DrawnStroke> = emptyList()
    ) : DrawingoObjectUiState()
}

class DrawingoObjectViewModel : ViewModel() {

    private val _uiState = MutableStateFlow<DrawingoObjectUiState>(DrawingoObjectUiState.Loading)
    val uiState: StateFlow<DrawingoObjectUiState> = _uiState.asStateFlow()

    fun setLoading() {
        _uiState.value = DrawingoObjectUiState.Loading
    }

    fun setDownloadingModel(attempt: Int) {
        _uiState.value = DrawingoObjectUiState.DownloadingModel(attempt)
    }

    fun loadCutout(bitmap: Bitmap) {
        _uiState.value = DrawingoObjectUiState.Ready(cutoutBitmap = bitmap)
    }

    fun applyMagicMotion(motionType: String) {
        val currentState = _uiState.value
        if (currentState is DrawingoObjectUiState.Ready) {
            _uiState.value = currentState.copy(selectedMotion = motionType)
        }
    }

    fun addStroke(stroke: DrawnStroke) {
        val currentState = _uiState.value
        if (currentState is DrawingoObjectUiState.Ready) {
            _uiState.value = currentState.copy(strokes = currentState.strokes + stroke)
        }
    }

    fun clearStrokes() {
        val currentState = _uiState.value
        if (currentState is DrawingoObjectUiState.Ready) {
            _uiState.value = currentState.copy(strokes = emptyList())
        }
    }

    fun setError(message: String) {
        _uiState.value = DrawingoObjectUiState.Error(message)
    }
}
