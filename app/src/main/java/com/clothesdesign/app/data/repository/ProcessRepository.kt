package com.clothesdesign.app.data.repository

import com.clothesdesign.app.data.db.AppDatabase
import com.clothesdesign.app.data.model.Process
import com.clothesdesign.app.util.DateUtils
import kotlinx.coroutines.flow.Flow

class ProcessRepository(private val db: AppDatabase = AppDatabase.get()) {
    private val processDao = db.processDao()
    private val linkDao = db.styleProcessDao()

    fun observeList(keyword: String = ""): Flow<List<Process>> {
        val kw = keyword.trim()
        return if (kw.isEmpty()) processDao.observeActive() else processDao.observeActiveSearch(kw)
    }

    fun observeDeleted(): Flow<List<Process>> = processDao.observeDeleted()

    suspend fun getById(id: Long): Process? = processDao.getById(id)

    /** 全部工序（含已删除），用于款式详情选择绑定 */
    suspend fun getAll(): List<Process> = processDao.getAll()

    /** 按名称查找未删除的工序，没有则新建；用于报工时直接手输工序名 */
    suspend fun findOrCreateByName(name: String, timePrice: Long = 0L): Long {
        val n = name.trim()
        processDao.getAll().firstOrNull { it.isDeleted == 0 && it.processName == n }?.let { return it.id }
        return processDao.insert(
            Process(processName = n, timePrice = timePrice, createTime = DateUtils.nowStr())
        )
    }

    suspend fun create(processName: String, timePrice: Long = 0L): Long {
        return processDao.insert(
            Process(
                processName = processName,
                timePrice = timePrice,
                createTime = DateUtils.nowStr()
            )
        )
    }

    suspend fun update(process: Process) = processDao.update(process)

    /** 软删除：工序 + 所有款式下该工序的绑定一并进回收站（历史记录保留） */
    suspend fun softDelete(id: Long) {
        val t = DateUtils.nowStr()
        processDao.softDelete(id, t)
        linkDao.softDeleteByProcess(id, t)
    }

    suspend fun restore(id: Long) {
        processDao.restore(id)
        linkDao.restoreByProcess(id)
    }

    suspend fun hardDelete(id: Long) {
        linkDao.hardDeleteByProcess(id)
        processDao.hardDelete(id)
    }

    /** 全部工序（含已删除）→ id→名称，用于历史记录展示 */
    suspend fun nameMap(): Map<Long, String> = processDao.getAll().associate { it.id to it.processName }
}
