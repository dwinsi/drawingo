package com.example.drawingo.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface DrawingoObjectDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertObject(objectEntity: DrawingoObjectEntity)

    @Update
    suspend fun updateObject(objectEntity: DrawingoObjectEntity)

    @Delete
    suspend fun deleteObject(objectEntity: DrawingoObjectEntity)

    @Query("SELECT * FROM drawingo_objects WHERE projectId = :projectId ORDER BY createdAt DESC")
    fun getObjectsForProject(projectId: Long): Flow<List<DrawingoObjectEntity>>

    @Query("SELECT * FROM drawingo_objects ORDER BY createdAt DESC")
    fun getAllObjects(): Flow<List<DrawingoObjectEntity>>

    @Query("SELECT * FROM drawingo_objects WHERE id = :id")
    suspend fun getObjectById(id: String): DrawingoObjectEntity?

    @Query("DELETE FROM drawingo_objects WHERE projectId = :projectId")
    suspend fun deleteObjectsForProject(projectId: Long)
}
