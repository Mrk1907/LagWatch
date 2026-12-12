package io.github.mrk1907.lagwatch.ui.check

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import io.github.mrk1907.lagwatch.LagWatchApplication
import io.github.mrk1907.lagwatch.data.CheckRecord
import io.github.mrk1907.lagwatch.data.CheckRecordDao
import io.github.mrk1907.lagwatch.data.HttpChecker
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import java.io.IOException
import java.io.InterruptedIOException
import java.net.ConnectException
import java.net.UnknownHostException
import java.net.UnknownServiceException
import javax.net.ssl.SSLException

class CheckViewModel (
    private val recordDao: CheckRecordDao,
    private val checker: HttpChecker = HttpChecker(),
) : ViewModel() {
    private val _uiState = MutableStateFlow(CheckUiState())
    val uiState: StateFlow<CheckUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            recordDao.observeRecent().collect { records ->
                _uiState.update { it.copy(history = records) }
            }
        }
    }

    fun onUrlChange(url: String) {
        _uiState.update { it.copy(url = url) }
    }

    fun onCheckClick() {
        if (_uiState.value.isChecking) return // ボタン連打の防止
        val url = _uiState.value.url.trim()

        // 通信前に、URLの形式をチェック
        if (url.toHttpUrlOrNull() == null) {
            _uiState.update { it.copy(result = "URLの形式が正しくありません（https:// から入力してください）") }
            return
        }
        _uiState.update { it.copy(isChecking = true, result = "チェック中...") }

        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val record = try {
                val r = checker.check(url)
                CheckRecord(
                    url = url,
                    checkedAt = now,
                    statusCode = r.statusCode,
                    latencyMs = r.latencyMs
                )
            } catch (e: IOException) {
                CheckRecord(url = url, checkedAt = now, errorMessage = e.toErrorMessage())
            }
            recordDao.insert(record)
            _uiState.update { it.copy(isChecking = false, result = record.toDisplayText()) }
        }
    }
    private fun IOException.toErrorMessage(): String = when (this) {
        is UnknownHostException -> "ホストが見つかりません（URLかネット接続を確認してください）"
        is InterruptedIOException -> "タイムアウトしました"
        is ConnectException -> "接続できませんでした（サーバーが応答していない可能性があります）"
        is SSLException -> "SSL/TLSのエラーです（証明書に問題がある可能性があります）"
        is UnknownServiceException -> "http通信は許可されていません（https を使ってください）"
        else -> "通信エラー：$message"
    }

    companion object {
     val Factory: ViewModelProvider.Factory = viewModelFactory {
         initializer {
             val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as LagWatchApplication
             CheckViewModel(recordDao = app.database.checkRecordDao())
         }
     }
    }
}