package com.clothesdesign.app.data.repository

import com.clothesdesign.app.data.db.AppDatabase
import com.clothesdesign.app.data.model.BoundProcess
import com.clothesdesign.app.data.model.Style
import com.clothesdesign.app.util.DateUtils
import com.clothesdesign.app.util.ImageFiles
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class StyleRepository(private val db: AppDatabase = AppDatabase.get()) {
    private val styleDao = db.styleDao()
    private val linkDao = db.styleProcessDao()
    private val processDao = db.processDao()

    fun observeList(keyword: String = ""): Flow<List<Style>> {
        val kw = keyword.trim()
        return if (kw.isEmpty()) styleDao.observeActive() else styleDao.observeActiveSearch(kw)
    }

    fun observeDeleted(): Flow<List<Style>> = styleDao.observeDeleted()

    suspend fun getById(id: Long): Style? = styleDao.getById(id)

    suspend fun create(styleNo: String, styleName: String, sampleImg: String? = null, remark: String? = null): Long {
        return styleDao.insert(
            Style(
                styleNo = styleNo,
                styleName = styleName,
                sampleImg = sampleImg,
                remark = remark,
                createTime = DateUtils.nowStr()
            )
        )
    }

    suspend fun update(style: Style) = styleDao.update(style)

    /** 软删除：款式 + 其下工序绑定一并进回收站（历史记录保留） */
    suspend fun softDelete(id: Long) {
        val t = DateUtils.nowStr()
        styleDao.softDelete(id, t)
        linkDao.softDeleteByStyle(id, t)
    }

    suspend fun restore(id: Long) {
        styleDao.restore(id)
        linkDao.restoreByStyle(id)
    }

    /** 永久删除：样板图 + 工序绑定 + 款式记录（历史记录保留） */
    suspend fun hardDelete(id: Long) {
        styleDao.getById(id)?.sampleImg?.let { if (it.isNotBlank()) ImageFiles.delete(listOf(it)) }
        linkDao.hardDeleteByStyle(id)
        styleDao.hardDelete(id)
    }

    /** 全部款式（含已删除） */
    suspend fun getAll(): List<Style> = styleDao.getAll()

    /** 按名称查找未删除的款式，没有则新建；用于报工时直接手输款式名 */
    suspend fun findOrCreateByName(name: String): Long {
        val n = name.trim()
        styleDao.getAll().firstOrNull { it.isDeleted == 0 && it.styleName == n }?.let { return it.id }
        return styleDao.insert(
            Style(styleNo = "", styleName = n, createTime = DateUtils.nowStr())
        )
    }

    /** 该款式绑定的工序列表（含计件单价与工序计时单价） */
    suspend fun getBoundProcesses(styleId: Long): List<BoundProcess> {
        val links = linkDao.getByStyle(styleId)
        val processes = processDao.getAll().associateBy { it.id }
        return links.map { l ->
            val p = processes[l.processId]
            BoundProcess(
                linkId = l.id,
                processId = l.processId,
                piecePrice = l.piecePrice,
                sortNo = l.sortNo,
                processName = p?.processName ?: "（工序已删除）",
                timePrice = p?.timePrice ?: 0L
            )
        }
    }

    /** 绑定工序；若已存在（含已软删除）则复活并覆盖单价 */
    suspend fun bindProcess(styleId: Long, processId: Long, piecePrice: Long = 0L): Long {
        val exist = linkDao.findLink(styleId, processId)
        if (exist != null) {
            linkDao.revive(exist.id, piecePrice)
            return exist.id
        }
        val count = linkDao.countByStyle(styleId)
        return linkDao.insert(
            com.clothesdesign.app.data.model.StyleProcess(
                styleId = styleId,
                processId = processId,
                piecePrice = piecePrice,
                sortNo = count,
                createTime = DateUtils.nowStr()
            )
        )
    }

    suspend fun updatePiecePrice(linkId: Long, price: Long) = linkDao.updatePiecePrice(linkId, price)

    suspend fun unbindProcess(linkId: Long) = linkDao.deleteById(linkId)

    /** 全部款式（含已删除）→ id→名称，用于历史记录展示 */
    suspend fun nameMap(): Map<Long, String> {
        return styleDao.getAll().associate { s ->
            s.id to (if (s.styleNo.isNotBlank()) "${s.styleNo} ${s.styleName}" else s.styleName)
        }
    }
}
