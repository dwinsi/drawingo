package com.example.drawingo.data

import android.content.Context
import android.graphics.Bitmap
import android.os.Build
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [Build.VERSION_CODES.UPSIDE_DOWN_CAKE])
class DrawingoObjectDaoTest {

    private lateinit var database: DrawingDatabase
    private lateinit var objectDao: DrawingoObjectDao
    private lateinit var repository: DefaultDrawingoObjectRepository
    private lateinit var context: Context

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        database = Room.inMemoryDatabaseBuilder(
            context,
            DrawingDatabase::class.java
        ).allowMainThreadQueries().build()

        objectDao = database.drawingoObjectDao()
        repository = DefaultDrawingoObjectRepository(objectDao)
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun insertAndGetObjectById_returnsInsertedObject() = runTest {
        val entity = DrawingoObjectEntity(
            id = "obj-1",
            projectId = 100L,
            originalImagePath = "/tmp/orig.jpg",
            cutoutImagePath = "/tmp/cutout.png",
            motionType = "NONE"
        )

        objectDao.insertObject(entity)

        val retrieved = objectDao.getObjectById("obj-1")
        assertNotNull(retrieved)
        assertEquals(100L, retrieved?.projectId)
        assertEquals("/tmp/cutout.png", retrieved?.cutoutImagePath)
    }

    @Test
    fun getObjectsForProject_filtersByProjectIdCorrectly() = runTest {
        val obj1 = DrawingoObjectEntity(id = "obj-1", projectId = 100L, originalImagePath = "", cutoutImagePath = "")
        val obj2 = DrawingoObjectEntity(id = "obj-2", projectId = 100L, originalImagePath = "", cutoutImagePath = "")
        val obj3 = DrawingoObjectEntity(id = "obj-3", projectId = 200L, originalImagePath = "", cutoutImagePath = "")

        objectDao.insertObject(obj1)
        objectDao.insertObject(obj2)
        objectDao.insertObject(obj3)

        val project100Objects = objectDao.getObjectsForProject(100L).first()
        assertEquals(2, project100Objects.size)

        val project200Objects = objectDao.getObjectsForProject(200L).first()
        assertEquals(1, project200Objects.size)
        assertEquals("obj-3", project200Objects.first().id)
    }

    @Test
    fun updateMotionEffect_updatesDatabaseRecord() = runTest {
        val entity = DrawingoObjectEntity(id = "obj-1", projectId = 100L, originalImagePath = "", cutoutImagePath = "", motionType = "NONE")
        objectDao.insertObject(entity)

        repository.updateMotion("obj-1", "BOUNCE")

        val updated = objectDao.getObjectById("obj-1")
        assertEquals("BOUNCE", updated?.motionType)
    }

    @Test
    fun deleteObject_removesObjectAndDeletesLocalDiskFile() = runTest {
        // Create temporary test cutout file on disk
        val testFile = File(context.filesDir, "test_cutout.png")
        testFile.writeText("fake PNG data")
        assertTrue(testFile.exists())

        val entity = DrawingoObjectEntity(
            id = "obj-1",
            projectId = 100L,
            originalImagePath = "",
            cutoutImagePath = testFile.absolutePath
        )
        objectDao.insertObject(entity)

        repository.deleteObject(entity)

        assertNull(objectDao.getObjectById("obj-1"))
        assertFalse(testFile.exists())
    }

    @Test
    fun saveCutoutBitmap_writesPngFileToDiskDirectory() = runTest {
        val bitmap = Bitmap.createBitmap(50, 50, Bitmap.Config.ARGB_8888)
        val savedPath = repository.saveCutoutBitmap(context, bitmap, "test_save.png")

        val file = File(savedPath)
        assertTrue(file.exists())
        assertTrue(file.length() > 0)
        file.delete()
    }
}
