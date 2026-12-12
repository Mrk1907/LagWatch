package io.github.mrk1907.lagwatch.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface CheckRecordDao {
    @Insert
    suspend fun insert(record: CheckRecord)

    // 新しい順に50件。データが変わるたびに新しいリストが流れてくる
    @Query("SELECT * FROM check_records ORDER BY checkedAt DESC LIMIT 50")
    fun observeRecent(): Flow<List<CheckRecord>>
}