package com.example.traveldiary.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.traveldiary.data.local.entities.Location
import com.example.traveldiary.data.local.entities.User
import com.example.traveldiary.data.local.entities.UserLocationMark

@Database(
    entities = [Location::class, User::class, UserLocationMark::class],
    version = 5,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun locationDao(): LocationDao
    abstract fun userDao(): UserDao
    abstract fun userLocationMarkDao(): UserLocationMarkDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """CREATE TABLE IF NOT EXISTS `users` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `username` TEXT NOT NULL,
                        `email` TEXT NOT NULL,
                        `passwordHash` TEXT NOT NULL,
                        `createdAt` INTEGER NOT NULL
                    )"""
                )
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_users_username` ON `users` (`username`)")
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_users_email` ON `users` (`email`)")
                db.execSQL("ALTER TABLE locations ADD COLUMN `userId` INTEGER")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_locations_userId` ON `locations` (`userId`)")
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """CREATE TABLE IF NOT EXISTS `user_location_marks` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `locationId` INTEGER NOT NULL,
                        `userKey` TEXT NOT NULL,
                        `markType` TEXT NOT NULL,
                        `markedAt` INTEGER NOT NULL,
                        FOREIGN KEY(`locationId`) REFERENCES `locations`(`id`) ON DELETE CASCADE
                    )"""
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_user_location_marks_locationId` ON `user_location_marks` (`locationId`)")
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_user_location_marks_userKey_locationId` ON `user_location_marks` (`userKey`, `locationId`)")
            }
        }

        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """CREATE TABLE IF NOT EXISTS `user_location_marks_new` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `locationId` INTEGER NOT NULL,
                        `userKey` TEXT NOT NULL,
                        `isVisited` INTEGER NOT NULL DEFAULT 0,
                        `isWishlist` INTEGER NOT NULL DEFAULT 0,
                        `markedAt` INTEGER NOT NULL,
                        FOREIGN KEY(`locationId`) REFERENCES `locations`(`id`) ON DELETE CASCADE
                    )"""
                )

                db.execSQL(
                    """INSERT INTO user_location_marks_new (id, locationId, userKey, isVisited, isWishlist, markedAt)
                       SELECT id, locationId, userKey,
                              CASE WHEN markType = 'VISITED' THEN 1 ELSE 0 END,
                              CASE WHEN markType = 'WISHLIST' THEN 1 ELSE 0 END,
                              markedAt
                       FROM user_location_marks"""
                )

                db.execSQL("DROP TABLE user_location_marks")
                db.execSQL("ALTER TABLE user_location_marks_new RENAME TO user_location_marks")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_user_location_marks_locationId` ON `user_location_marks` (`locationId`)")
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_user_location_marks_userKey_locationId` ON `user_location_marks` (`userKey`, `locationId`)")
            }
        }

        val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE user_location_marks ADD COLUMN visitedDate INTEGER")
            }
        }

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "travel_diary_database"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5)
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}