package com.example.drawingo.data

import android.content.Context
import android.graphics.Bitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

interface DrawingoObjectRepository {
    fun getObjectsForProject(projectId: Long): Flow<List<DrawingoObjectEntity>>
    fun getAllObjects(): Flow<List<DrawingoObjectEntity>>
    suspend fun getObjectById(id: String): DrawingoObjectEntity?
    suspend fun saveObject(objectEntity: DrawingoObjectEntity)
    suspend fun saveCutoutBitmap(context: Context, bitmap: Bitmap, fileName: String): String
    suspend fun updateMotion(objectId: String, motionType: String)
    suspend fun deleteObject(objectEntity: DrawingoObjectEntity)
}

class DefaultDrawingoObjectRepository(
    private val objectDao: DrawingoObjectDao
) : DrawingoObjectRepository {

    override fun getObjectsForProject(projectId: Long): Flow<List<DrawingoObjectEntity>> {
        return objectDao.getObjectsForProject(projectId)
    }

    override fun getAllObjects(): Flow<List<DrawingoObjectEntity>> {
        return objectDao.getAllObjects()
    }

    override suspend fun getObjectById(id: String): DrawingoObjectEntity? {
        return objectDao.getObjectById(id)
    }

    override suspend fun saveObject(objectEntity: DrawingoObjectEntity) {
        objectDao.insertObject(objectEntity)
    }

    override suspend fun saveCutoutBitmap(context: Context, bitmap: Bitmap, fileName: String): String =
        withContext(Dispatchers.IO) {
            val directory = File(context.filesDir, "drawingo_objects")
            if (!directory.exists()) {
                directory.mkdirs()
            }
            val file = File(directory, fileName)
            FileOutputStream(file).use { out ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
            }
            file.absolutePath
        }

    override suspend fun updateMotion(objectId: String, motionType: String) {
        val existing = objectDao.getObjectById(objectId) ?: return
        val updated = existing.copy(motionType = motionType)
        objectDao.updateObject(updated)
    }

    override suspend fun deleteObject(objectEntity: DrawingoObjectEntity) = withContext(Dispatchers.IO) {
        // Delete associated image files from disk
        listOfNotNull(
            objectEntity.cutoutImagePath,
            objectEntity.drawingLayerPath
        ).forEach { path ->
            val file = File(path)
            if (file.exists()) {
                file.delete()
            }
        }
        objectDao.deleteObject(objectEntity)
    }
}
