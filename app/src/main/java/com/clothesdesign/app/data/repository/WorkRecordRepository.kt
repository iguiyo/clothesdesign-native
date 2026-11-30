package com.clothesdesign.app.data.repository

import com.clothesdesign.app.data.db.AppDatabase
import com.clothesdesign.app.data.model.RecordRow
import com.clothesdesign.app.data.model.WorkRecord
import com.clothesdesign.app.data.model.WorkSummary
import com.clothesdesign.app.util.DateUtils
import com.clothesdesign.app.util.ImageFiles
import com.clothesdesign.app.util.PhotoPaths
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class WorkRecordRepository(private val db: AppDatabase = AppDatabase.get()) {
    private val recordDao = db.workRecordDao()

    fun observeAll(): Flow<List<WorkRecord>> = recordDao.observeActive()

    fun observeRange(startDay: String, endDay: String): Flow<List<WorkRecord>> =
        recordDao.observeByRange(startDay, endDay)

    /** 区间内记录（一次性查询，用于导出统计二维码） */
    suspend fun getRange(startDay: String, endDay: String): List<WorkRecord> =
        recordDao.getByRange(startDay, endDay)

    /** 区间内记录 + 款式名/工序名（数据库 JOIN，始终准确） */
    fun observeRowsRange(startDay: String, endDay: String): Flow<List<RecordRow>> =
        recordDao.observeRowsByRange(startDay, endDay)

    fun observeDeleted(): Flow<List<WorkRecord>> = recordDao.observeDeleted()

    suspend fun getById(id: Long): WorkRecord? = recordDao.getById(id)

    suspend fun create(record: WorkRecord): Long = recordDao.insert(record)

    suspend fun update(record: WorkRecord) = recordDao.update(record)

    suspend fun softDelete(id: Long) = recordDao.softDelete(id, DateUtils.nowStr())

    suspend fun restore(id: Long) = recordDao.restore(id)

    /** 永久删除：同步清理图片文件 */
    suspend fun hardDelete(id: Long) {
        recordDao.getById(id)?.let { ImageFiles.delete(PhotoPaths.parse(it.photoPaths)) }
        recordDao.hardDelete(id)
    }

    /** 今日汇总（产量+工资，不含补贴扣款） */
    fun observeTodaySummary(): Flow<WorkSummary> =
        recordDao.observeByRange(DateUtils.today(), DateUtils.today())
            .map { WorkSummary.from(it) }

    /** 本月汇总（含补贴扣款，实发 = 工资+补贴-扣款） */
    fun observeMonthSummary(): Flow<WorkSummary> =
        recordDao.observeByRange(DateUtils.monthStart(), "9999-12-31")
            .map { WorkSummary.from(it) }
}
