package io.github.mrk1907.lagwatch.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "check_records")
data class CheckRecord(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val url: String,
    val checkedAt: Long, // チェックした日時（ミリ秒）
    val statusCode: Int? = null, // 成功時だけ値が入る
    val latencyMs: Long? = null, // 成功時だけ値が入る
    val errorMessage: String? = null, // 失敗時だけ値が入る
)