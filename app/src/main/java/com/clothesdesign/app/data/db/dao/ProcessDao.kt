package com.clothesdesign.app.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.clothesdesign.app.data.model.Process
import kotlinx.coroutines.flow.Flow

@Dao
interface ProcessDao {
    @Query("SELECT * FROM process WHERE isDeleted = 0 ORDER BY createTime DESC")
    fun observeActive(): Flow<List<Process>>

    @Query("SELECT * FROM process WHERE isDeleted = 0 AND process_name LIKE '%' || :kw || '%' ORDER BY createTime DESC")
    fun observeActiveSearch(kw: String): Flow<List<Process>>

    @Query("SELECT * FROM process WHERE isDeleted = 1 ORDER BY deleteTime DESC")
    fun observeDeleted(): Flow<List<Process>>

    @Query("SELECT * FROM process WHERE id = :id")
    suspend fun getById(id: Long): Process?

    @Query("SELECT * FROM process")
    suspend fun getAll(): List<Process>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(process: Process): Long

    @Update
    suspend fun update(process: Process)

    @Query("UPDATE process SET isDeleted = 1, deleteTime = :t WHERE id = :id")
    suspend fun softDelete(id: Long, t: String)

    @Query("UPDATE process SET isDeleted = 0, deleteTime = NULL WHERE id = :id")
    suspend fun restore(id: Long)

    @Query("DELETE FROM process WHERE id = :id")
    suspend fun hardDelete(id: Long)

    @Query("DELETE FROM process")
    suspend fun clearAll()
}
