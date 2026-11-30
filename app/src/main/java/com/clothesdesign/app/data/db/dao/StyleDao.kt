package com.clothesdesign.app.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.clothesdesign.app.data.model.Style
import kotlinx.coroutines.flow.Flow

@Dao
interface StyleDao {
    @Query("SELECT * FROM style WHERE isDeleted = 0 ORDER BY createTime DESC")
    fun observeActive(): Flow<List<Style>>

    @Query("SELECT * FROM style WHERE isDeleted = 0 AND (style_no LIKE '%' || :kw || '%' OR style_name LIKE '%' || :kw || '%') ORDER BY createTime DESC")
    fun observeActiveSearch(kw: String): Flow<List<Style>>

    @Query("SELECT * FROM style WHERE isDeleted = 1 ORDER BY deleteTime DESC")
    fun observeDeleted(): Flow<List<Style>>

    @Query("SELECT * FROM style WHERE id = :id")
    suspend fun getById(id: Long): Style?

    @Query("SELECT * FROM style")
    suspend fun getAll(): List<Style>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(style: Style): Long

    @Update
    suspend fun update(style: Style)

    @Query("UPDATE style SET isDeleted = 1, deleteTime = :t WHERE id = :id")
    suspend fun softDelete(id: Long, t: String)

    @Query("UPDATE style SET isDeleted = 0, deleteTime = NULL WHERE id = :id")
    suspend fun restore(id: Long)

    @Query("DELETE FROM style WHERE id = :id")
    suspend fun hardDelete(id: Long)

    @Query("DELETE FROM style")
    suspend fun clearAll()
}
