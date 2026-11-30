package com.clothesdesign.app.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.clothesdesign.app.data.model.StyleProcess

@Dao
interface StyleProcessDao {
    @Query("SELECT * FROM style_process WHERE style_id = :styleId AND isDeleted = 0 ORDER BY sort_no ASC")
    suspend fun getByStyle(styleId: Long): List<StyleProcess>

    @Query("SELECT * FROM style_process WHERE style_id = :styleId AND process_id = :processId LIMIT 1")
    suspend fun findLink(styleId: Long, processId: Long): StyleProcess?

    @Query("SELECT COUNT(*) FROM style_process WHERE style_id = :styleId")
    suspend fun countByStyle(styleId: Long): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(link: StyleProcess): Long

    @Query("UPDATE style_process SET piece_price = :price, isDeleted = 0, deleteTime = NULL WHERE id = :id")
    suspend fun revive(id: Long, price: Long)

    @Query("UPDATE style_process SET piece_price = :price WHERE id = :id")
    suspend fun updatePiecePrice(id: Long, price: Long)

    @Query("DELETE FROM style_process WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("UPDATE style_process SET isDeleted = 1, deleteTime = :t WHERE style_id = :styleId AND isDeleted = 0")
    suspend fun softDeleteByStyle(styleId: Long, t: String)

    @Query("UPDATE style_process SET isDeleted = 1, deleteTime = :t WHERE process_id = :processId AND isDeleted = 0")
    suspend fun softDeleteByProcess(processId: Long, t: String)

    @Query("UPDATE style_process SET isDeleted = 0, deleteTime = NULL WHERE style_id = :styleId")
    suspend fun restoreByStyle(styleId: Long)

    @Query("UPDATE style_process SET isDeleted = 0, deleteTime = NULL WHERE process_id = :processId")
    suspend fun restoreByProcess(processId: Long)

    @Query("DELETE FROM style_process WHERE style_id = :styleId")
    suspend fun hardDeleteByStyle(styleId: Long)

    @Query("DELETE FROM style_process WHERE process_id = :processId")
    suspend fun hardDeleteByProcess(processId: Long)

    @Query("DELETE FROM style_process")
    suspend fun clearAll()
}
