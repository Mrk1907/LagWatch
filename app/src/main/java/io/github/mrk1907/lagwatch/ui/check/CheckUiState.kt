package io.github.mrk1907.lagwatch.ui.check

import io.github.mrk1907.lagwatch.data.CheckRecord

data class CheckUiState(
    val url: String = "https://",
    val isChecking: Boolean = false,
    val result: String? = null,
    val history: List<CheckRecord> = emptyList(),
)