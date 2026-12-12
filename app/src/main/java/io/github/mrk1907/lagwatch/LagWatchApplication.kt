package io.github.mrk1907.lagwatch

import android.app.Application
import io.github.mrk1907.lagwatch.data.AppDatabase

class LagWatchApplication : Application() {
    val database: AppDatabase by lazy { AppDatabase.create(this) }
}