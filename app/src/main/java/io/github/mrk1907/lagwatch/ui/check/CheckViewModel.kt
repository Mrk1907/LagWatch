package io.github.mrk1907.lagwatch.ui.check

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.mrk1907.lagwatch.data.HttpChecker
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import okio.IOException

class CheckViewModel (
    private val checker: HttpChecker = HttpChecker(),
) : ViewModel() {
    private val _uiState = MutableStateFlow(CheckUiState())
    val uiState: StateFlow<CheckUiState> = _uiState.asStateFlow()

    fun onUrlChange(url: String) {
        _uiState.update { it.copy(url = url) }
    }

    fun onCheckClick() {
        if (_uiState.value.isChecking) return // ボタン連打の防止
        val url = _uiState.value.url
        _uiState.update { it.copy(isChecking = true, result = "チェック中...") }

        viewModelScope.launch {
            val message = try {
                val r = checker.check(url)
                "${r.statusCode} / ${r.latencyMs} ms"
            } catch (e: IOException) {
                "エラー: ${e.message}"
            } catch (e: IllegalArgumentException) {
                "URLが不正です"
            }
            _uiState.update { it.copy(isChecking = false, result = message) }
        }
    }
}