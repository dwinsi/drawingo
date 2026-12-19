package com.example.drawingo.ar.ui

import android.graphics.Bitmap
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import com.example.drawingo.model.DrawnStroke
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.concurrent.atomic.AtomicLong

enum class ArStickerStyle(val label: String) {
    NATURAL("Natural"),
    VINYL("Vinyl"),
    GLOW("Glow"),
    GHOST("Ghost")
}

enum class ArStageMode(val label: String) {
    ARRANGE("Arrange"),
    DOODLE("Doodle")
}

data class ArPlacedSticker(
    val id: Long,
    val bitmap: Bitmap,
    val offsetX: Float = 0f,
    val offsetY: Float = 0f,
    val scale: Float = 1.0f,
    val rotationDegrees: Float = 0f,
    val flipHorizontal: Boolean = false,
    val alpha: Float = 1.0f,
    val style: ArStickerStyle = ArStickerStyle.NATURAL,
    val shadowEnabled: Boolean = true,
    val motion: String = "NONE"
)

sealed class DrawingoObjectUiState {
    data object Loading : DrawingoObjectUiState()
    data class DownloadingModel(val attempt: Int = 1) : DrawingoObjectUiState()
    data class Error(val message: String) : DrawingoObjectUiState()
    data class Ready(
        val stickers: List<ArPlacedSticker>,
        val selectedStickerId: Long? = stickers.lastOrNull()?.id,
        val strokes: List<DrawnStroke> = emptyList(),
        val stageMode: ArStageMode = ArStageMode.ARRANGE,
        val doodleColor: Color = Color(0xFFFFFFFF),
        val useFrontCamera: Boolean = false,
        val timerSeconds: Int = 0
    ) : DrawingoObjectUiState() {
        val activeSticker: ArPlacedSticker?
            get() = stickers.firstOrNull { it.id == selectedStickerId } ?: stickers.lastOrNull()

        // Compatibility convenience accessors
        val cutoutBitmap: Bitmap
            get() = activeSticker?.bitmap ?: stickers.first().bitmap

        val selectedMotion: String
            get() = activeSticker?.motion ?: "NONE"
    }
}

class DrawingoObjectViewModel : ViewModel() {

    private val idGenerator = AtomicLong(1L)

    private val _uiState = MutableStateFlow<DrawingoObjectUiState>(DrawingoObjectUiState.Loading)
    val uiState: StateFlow<DrawingoObjectUiState> = _uiState.asStateFlow()

    fun setLoading() {
        _uiState.value = DrawingoObjectUiState.Loading
    }

    fun setDownloadingModel(attempt: Int) {
        _uiState.value = DrawingoObjectUiState.DownloadingModel(attempt)
    }

    /**
     * Loads a cutout as the primary AR sticker on the live camera stage.
     */
    fun loadCutout(bitmap: Bitmap) {
        val placed = ArPlacedSticker(
            id = idGenerator.getAndIncrement(),
            bitmap = bitmap
        )
        _uiState.value = DrawingoObjectUiState.Ready(
            stickers = listOf(placed),
            selectedStickerId = placed.id
        )
    }

    /**
     * Adds an additional transparent cutout into the existing live AR camera scene
     * so users can compose multi-sticker scenes!
     */
    fun addStickerToScene(bitmap: Bitmap) {
        val current = _uiState.value
        if (current !is DrawingoObjectUiState.Ready) {
            loadCutout(bitmap)
            return
        }
        val cascade = (current.stickers.size % 4) * 34f
        val added = ArPlacedSticker(
            id = idGenerator.getAndIncrement(),
            bitmap = bitmap,
            offsetX = cascade,
            offsetY = cascade
        )
        _uiState.value = current.copy(
            stickers = current.stickers + added,
            selectedStickerId = added.id,
            stageMode = ArStageMode.ARRANGE
        )
    }

    fun selectSticker(stickerId: Long?) {
        updateReady { state ->
            if (stickerId == null) {
                state.copy(selectedStickerId = null)
            } else {
                val target = state.stickers.firstOrNull { it.id == stickerId } ?: return@updateReady state
                val reordered = state.stickers.filterNot { it.id == stickerId } + target
                state.copy(stickers = reordered, selectedStickerId = stickerId)
            }
        }
    }

    fun transformSelectedSticker(
        panDeltaX: Float,
        panDeltaY: Float,
        zoomFactor: Float,
        rotationDeltaDegrees: Float
    ) {
        updateSelectedSticker { sticker ->
            sticker.copy(
                offsetX = sticker.offsetX + panDeltaX,
                offsetY = sticker.offsetY + panDeltaY,
                scale = (sticker.scale * zoomFactor).coerceIn(0.25f, 4.0f),
                rotationDegrees = normalizeAngle(sticker.rotationDegrees + rotationDeltaDegrees)
            )
        }
    }

    fun setSelectedStickerScale(scale: Float) {
        updateSelectedSticker { it.copy(scale = scale.coerceIn(0.25f, 4.0f)) }
    }

    fun setSelectedStickerRotation(degrees: Float) {
        updateSelectedSticker { it.copy(rotationDegrees = normalizeAngle(degrees)) }
    }

    fun setSelectedStickerAlpha(alpha: Float) {
        updateSelectedSticker { it.copy(alpha = alpha.coerceIn(0.25f, 1.0f)) }
    }

    fun toggleSelectedStickerFlip() {
        updateSelectedSticker { it.copy(flipHorizontal = !it.flipHorizontal) }
    }

    fun setSelectedStickerStyle(style: ArStickerStyle) {
        updateSelectedSticker { it.copy(style = style) }
    }

    fun toggleSelectedStickerShadow() {
        updateSelectedSticker { it.copy(shadowEnabled = !it.shadowEnabled) }
    }

    fun resetSelectedStickerTransform() {
        updateSelectedSticker {
            it.copy(
                offsetX = 0f,
                offsetY = 0f,
                scale = 1.0f,
                rotationDegrees = 0f,
                flipHorizontal = false
            )
        }
    }

    fun duplicateSelectedSticker() {
        updateReady { state ->
            val current = state.activeSticker ?: return@updateReady state
            val copy = current.copy(
                id = idGenerator.getAndIncrement(),
                offsetX = current.offsetX + 42f,
                offsetY = current.offsetY + 42f
            )
            state.copy(
                stickers = state.stickers + copy,
                selectedStickerId = copy.id
            )
        }
    }

    fun deleteSelectedSticker() {
        updateReady { state ->
            val currentId = state.selectedStickerId ?: return@updateReady state
            if (state.stickers.size <= 1) return@updateReady state // Keep at least one sticker on the AR stage
            val remaining = state.stickers.filterNot { it.id == currentId }
            state.copy(
                stickers = remaining,
                selectedStickerId = remaining.lastOrNull()?.id
            )
        }
    }

    fun applyMagicMotion(motionType: String) {
        updateSelectedSticker { it.copy(motion = motionType) }
    }

    fun setStageMode(mode: ArStageMode) {
        updateReady { it.copy(stageMode = mode) }
    }

    fun setDoodleColor(color: Color) {
        updateReady { it.copy(doodleColor = color) }
    }

    fun toggleCameraFacing() {
        updateReady { it.copy(useFrontCamera = !it.useFrontCamera) }
    }

    fun cycleTimer() {
        updateReady { state ->
            val next = when (state.timerSeconds) {
                0 -> 3
                3 -> 5
                else -> 0
            }
            state.copy(timerSeconds = next)
        }
    }

    fun addStroke(stroke: DrawnStroke) {
        updateReady { it.copy(strokes = it.strokes + stroke) }
    }

    fun undoLastStroke() {
        updateReady { state ->
            if (state.strokes.isEmpty()) state else state.copy(strokes = state.strokes.dropLast(1))
        }
    }

    fun clearStrokes() {
        updateReady { it.copy(strokes = emptyList()) }
    }

    fun setError(message: String) {
        _uiState.value = DrawingoObjectUiState.Error(message)
    }

    private inline fun updateReady(transform: (DrawingoObjectUiState.Ready) -> DrawingoObjectUiState.Ready) {
        val current = _uiState.value
        if (current is DrawingoObjectUiState.Ready) {
            _uiState.value = transform(current)
        }
    }

    private inline fun updateSelectedSticker(transform: (ArPlacedSticker) -> ArPlacedSticker) {
        updateReady { state ->
            val targetId = state.selectedStickerId ?: state.stickers.lastOrNull()?.id ?: return@updateReady state
            state.copy(
                stickers = state.stickers.map { sticker ->
                    if (sticker.id == targetId) transform(sticker) else sticker
                }
            )
        }
    }

    private fun normalizeAngle(degrees: Float): Float {
        var angle = degrees % 360f
        if (angle > 180f) angle -= 360f
        if (angle < -180f) angle += 360f
        return angle
    }
}
