package com.clothesdesign.app.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.clothesdesign.app.data.model.RecordRow
import com.clothesdesign.app.data.model.WorkRecord
import kotlinx.coroutines.flow.Flow

@Dao
interface WorkRecordDao {
    @Query("SELECT * FROM work_record WHERE isDeleted = 0 ORDER BY recordTime DESC")
    fun observeActive(): Flow<List<WorkRecord>>

    @Query("SELECT * FROM work_record WHERE isDeleted = 1 ORDER BY deleteTime DESC")
    fun observeDeleted(): Flow<List<WorkRecord>>

    @Query("SELECT * FROM work_record WHERE isDeleted = 0 AND substr(recordTime,1,10) BETWEEN :startDay AND :endDay ORDER BY recordTime DESC")
    fun observeByRange(startDay: String, endDay: String): Flow<List<WorkRecord>>

    /** 区间内记录（一次性查询，用于导出统计二维码等） */
    @Query("SELECT * FROM work_record WHERE isDeleted = 0 AND substr(recordTime,1,10) BETWEEN :startDay AND :endDay ORDER BY recordTime DESC")
    suspend fun getByRange(startDay: String, endDay: String): List<WorkRecord>

    /** 区间内记录 + 款式名/工序名（LEFT JOIN，直接取名字，避免内存映射对不上） */
    @Query(
        "SELECT r.*, s.style_name AS styleName, p.process_name AS processName " +
            "FROM work_record r " +
            "LEFT JOIN style s ON r.style_id = s.id " +
            "LEFT JOIN process p ON r.process_id = p.id " +
            "WHERE r.isDeleted = 0 AND substr(r.recordTime,1,10) BETWEEN :startDay AND :endDay " +
            "ORDER BY r.recordTime DESC"
    )
    fun observeRowsByRange(startDay: String, endDay: String): Flow<List<RecordRow>>

    @Query("SELECT * FROM work_record WHERE id = :id")
    suspend fun getById(id: Long): WorkRecord?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(record: WorkRecord): Long

    @Update
    suspend fun update(record: WorkRecord)

    @Query("UPDATE work_record SET isDeleted = 1, deleteTime = :t WHERE id = :id")
    suspend fun softDelete(id: Long, t: String)

    @Query("UPDATE work_record SET isDeleted = 0, deleteTime = NULL WHERE id = :id")
    suspend fun restore(id: Long)

    @Query("DELETE FROM work_record WHERE id = :id")
    suspend fun hardDelete(id: Long)

    @Query("DELETE FROM work_record")
    suspend fun deleteAll()
}
