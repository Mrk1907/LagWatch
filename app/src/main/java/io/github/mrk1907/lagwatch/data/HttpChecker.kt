package io.github.mrk1907.lagwatch.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.concurrent.TimeUnit
import kotlin.time.measureTimedValue

// チェック結果（ステータスコードと応答時間）
data class CheckResult(
    val statusCode: Int,
    val latencyMs: Long,
)

class HttpChecker(
    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(5, TimeUnit.SECONDS)  // 接続までの上限
        .readTimeout(5, TimeUnit.SECONDS)     // 応答を待つ上限
        .callTimeout(10, TimeUnit.SECONDS)    // 全体の上限
        .build(),
) {
    // 失敗したときは例外を投げる（呼び出し側でまとめて扱う）
    suspend fun check(url: String): CheckResult = withContext(Dispatchers.IO) {
        val request = Request.Builder().url(url).get().build()

        val (statusCode, duration) = measureTimedValue {
            client.newCall(request).execute().use { response -> response.code }
        }

        CheckResult(statusCode = statusCode, latencyMs = duration.inWholeMilliseconds)
    }
}