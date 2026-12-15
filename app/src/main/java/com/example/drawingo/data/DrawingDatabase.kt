package com.example.drawingo.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        DrawingProject::class,
        StrokeEntity::class,
        LayerEntity::class,
        DrawingoObjectEntity::class,
        CanvasStickerEntity::class
    ],
    version = 8,
    exportSchema = true
)
abstract class DrawingDatabase : RoomDatabase() {
    abstract fun drawingDao(): DrawingDao
    abstract fun drawingoObjectDao(): DrawingoObjectDao

    companion object {
        @Volatile
        private var INSTANCE: DrawingDatabase? = null

        val MIGRATION_6_7 = object : Migration(6, 7) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `layers_new` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `projectId` INTEGER NOT NULL,
                        `name` TEXT NOT NULL,
                        `isVisible` INTEGER NOT NULL,
                        `opacity` REAL NOT NULL,
                        `orderIndex` INTEGER NOT NULL,
                        FOREIGN KEY(`projectId`) REFERENCES `drawing_projects`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    INSERT INTO `layers_new` (`id`, `projectId`, `name`, `isVisible`, `opacity`, `orderIndex`)
                    SELECT `id`, `projectId`, `name`, `isVisible`, `opacity`, `orderIndex`
                    FROM `layers`
                    WHERE `projectId` IN (SELECT `id` FROM `drawing_projects`)
                    """.trimIndent()
                )
                db.execSQL("DROP TABLE `layers`")
                db.execSQL("ALTER TABLE `layers_new` RENAME TO `layers`")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_layers_projectId` ON `layers` (`projectId`)")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `strokes_new` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `projectId` INTEGER NOT NULL,
                        `layerId` INTEGER NOT NULL,
                        `frameIndex` INTEGER NOT NULL,
                        `tool` TEXT NOT NULL,
                        `colorArgb` INTEGER NOT NULL,
                        `strokeWidth` REAL NOT NULL,
                        `alpha` REAL NOT NULL,
                        `pointsJson` TEXT NOT NULL,
                        `text` TEXT,
                        `orderIndex` INTEGER NOT NULL,
                        FOREIGN KEY(`projectId`) REFERENCES `drawing_projects`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE,
                        FOREIGN KEY(`layerId`) REFERENCES `layers`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    INSERT INTO `strokes_new` (`id`, `projectId`, `layerId`, `frameIndex`, `tool`, `colorArgb`, `strokeWidth`, `alpha`, `pointsJson`, `text`, `orderIndex`)
                    SELECT `id`, `projectId`, `layerId`, `frameIndex`, `tool`, `colorArgb`, `strokeWidth`, `alpha`, `pointsJson`, `text`, `orderIndex`
                    FROM `strokes`
                    WHERE `projectId` IN (SELECT `id` FROM `drawing_projects`)
                      AND `layerId` IN (SELECT `id` FROM `layers`)
                    """.trimIndent()
                )
                db.execSQL("DROP TABLE `strokes`")
                db.execSQL("ALTER TABLE `strokes_new` RENAME TO `strokes`")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_strokes_projectId` ON `strokes` (`projectId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_strokes_layerId` ON `strokes` (`layerId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_drawingo_objects_projectId` ON `drawingo_objects` (`projectId`)")
            }
        }

        val MIGRATION_7_8 = object : Migration(7, 8) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `canvas_stickers` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `projectId` INTEGER NOT NULL,
                        `imagePath` TEXT NOT NULL,
                        `centerX` REAL NOT NULL,
                        `centerY` REAL NOT NULL,
                        `width` REAL NOT NULL,
                        `height` REAL NOT NULL,
                        `rotationDegrees` REAL NOT NULL,
                        `scale` REAL NOT NULL,
                        `alpha` REAL NOT NULL,
                        `orderIndex` INTEGER NOT NULL,
                        FOREIGN KEY(`projectId`) REFERENCES `drawing_projects`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_canvas_stickers_projectId` ON `canvas_stickers` (`projectId`)")
            }
        }

        fun getDatabase(context: Context): DrawingDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    DrawingDatabase::class.java,
                    "drawingo_database"
                )
                    .addMigrations(MIGRATION_6_7, MIGRATION_7_8)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
