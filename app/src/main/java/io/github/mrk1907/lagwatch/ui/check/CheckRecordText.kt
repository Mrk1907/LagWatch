package io.github.mrk1907.lagwatch.ui.check

import io.github.mrk1907.lagwatch.data.CheckRecord

fun CheckRecord.toDisplayText(): String =
    errorMessage ?: "$statusCode / $latencyMs ms"