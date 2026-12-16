package io.github.mrk1907.lagwatch.ui.check

import io.github.mrk1907.lagwatch.data.CheckRecord

fun CheckRecord.toDisplayText(): String {
    // つながらなかった（通信そのものが失敗した）
    if (errorMessage != null) return "❌ つながりませんでした：$errorMessage"

    val code = statusCode ?: return "❓ 結果が分かりません"

    // つながったが、ステータスコードで成功かどうかを分ける
    val status = when (code) {
        in 200..399 -> "✅ つながりました"
        401, 403 -> "⚠️ アクセスが拒否されました"
        404 -> "⚠️ ページが見つかりません"
        in 400..499 -> "⚠️ リクエストがエラーになりました"
        in 500..599 -> "⚠️ サーバーでエラーが起きています"
        else -> "❓ 想定外の応答です"
    }
    return "$status（$code）・応答 $latencyMs ms（${speedLabel(latencyMs)}）"
}

// 応答時間の目安
private fun speedLabel(latencyMs: Long?): String = when {
    latencyMs == null -> "不明"
    latencyMs < 300 -> "速い"
    latencyMs < 1000 -> "普通"
    else -> "遅い"
}