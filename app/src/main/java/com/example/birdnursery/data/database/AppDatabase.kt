package com.example.birdnursery.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.birdnursery.data.model.Bird
import com.example.birdnursery.data.model.Cage
import com.example.birdnursery.data.model.FeedingRecord
import com.example.birdnursery.data.model.NestingRecord

@Database(
    entities = [Bird::class, Cage::class, FeedingRecord::class, NestingRecord::class],
    version = 8,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun birdDao(): BirdDao
    abstract fun cageDao(): CageDao
    abstract fun feedingDao(): FeedingDao
    abstract fun nestingDao(): NestingDao

    companion object {
        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE birds ADD COLUMN motherId INTEGER")
                db.execSQL("ALTER TABLE birds ADD COLUMN fatherId INTEGER")
                db.execSQL("ALTER TABLE birds ADD COLUMN expectedHatchDate INTEGER")
                db.execSQL("ALTER TABLE birds ADD COLUMN cheekColor INTEGER NOT NULL DEFAULT -3104")
                db.execSQL("ALTER TABLE birds ADD COLUMN throatColor INTEGER NOT NULL DEFAULT -10665929")
            }
        }

        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                // Старые color-колонки удаляются, добавляются генотипы.
                // Room сравнивает схему строго, поэтому таблицу пересоздаём.
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS birds_new (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        name TEXT NOT NULL,
                        species TEXT NOT NULL,
                        birthDate TEXT NOT NULL,
                        arrivalDate TEXT NOT NULL,
                        weight TEXT NOT NULL,
                        sex TEXT NOT NULL,
                        diseases TEXT NOT NULL,
                        notes TEXT NOT NULL,
                        feedingIntervalHours INTEGER NOT NULL,
                        cageId INTEGER,
                        photoUri TEXT,
                        motherId INTEGER,
                        fatherId INTEGER,
                        expectedHatchDate INTEGER,
                        headGenotype TEXT NOT NULL,
                        breastGenotype TEXT NOT NULL,
                        bodyGenotype TEXT NOT NULL,
                        FOREIGN KEY(cageId) REFERENCES cages(id) ON UPDATE NO ACTION ON DELETE SET NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    INSERT INTO birds_new (
                        id, name, species, birthDate, arrivalDate, weight, sex, diseases, notes,
                        feedingIntervalHours, cageId, photoUri, motherId, fatherId, expectedHatchDate,
                        headGenotype, breastGenotype, bodyGenotype
                    )
                    SELECT id, name, species, birthDate, arrivalDate, weight, sex, diseases, notes,
                        feedingIntervalHours, cageId, photoUri, motherId, fatherId, expectedHatchDate,
                        'RRoo', 'PP', 'GGoo'
                    FROM birds
                    """.trimIndent()
                )
                db.execSQL("DROP TABLE birds")
                db.execSQL("ALTER TABLE birds_new RENAME TO birds")
            }
        }

        private val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE birds ADD COLUMN ringNumber TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE birds ADD COLUMN ringColor TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE birds ADD COLUMN motherManual TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE birds ADD COLUMN fatherManual TEXT NOT NULL DEFAULT ''")
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS nesting_records (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        motherId INTEGER,
                        fatherId INTEGER,
                        motherManual TEXT NOT NULL,
                        fatherManual TEXT NOT NULL,
                        date INTEGER NOT NULL,
                        eggInNest INTEGER NOT NULL,
                        expectedHatchDate INTEGER,
                        status TEXT NOT NULL,
                        notes TEXT NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        private val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE birds ADD COLUMN isDead INTEGER NOT NULL DEFAULT 0")
            }
        }

        private val MIGRATION_6_7 = object : Migration(6, 7) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE birds ADD COLUMN deathDate TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE birds ADD COLUMN extraRings TEXT NOT NULL DEFAULT ''")
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS nesting_records_new (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        motherId INTEGER,
                        fatherId INTEGER,
                        motherManual TEXT NOT NULL,
                        fatherManual TEXT NOT NULL,
                        date INTEGER NOT NULL,
                        eggsCount INTEGER NOT NULL,
                        hatchedCount INTEGER NOT NULL,
                        expectedHatchDate INTEGER,
                        status TEXT NOT NULL,
                        notes TEXT NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    INSERT INTO nesting_records_new (
                        id, motherId, fatherId, motherManual, fatherManual, date,
                        eggsCount, hatchedCount, expectedHatchDate, status, notes
                    )
                    SELECT id, motherId, fatherId, motherManual, fatherManual, date,
                        CASE WHEN eggInNest = 1 THEN 1 ELSE 0 END,
                        CASE WHEN status = 'HATCHED' THEN 1 ELSE 0 END,
                        expectedHatchDate, status, notes
                    FROM nesting_records
                    """.trimIndent()
                )
                db.execSQL("DROP TABLE nesting_records")
                db.execSQL("ALTER TABLE nesting_records_new RENAME TO nesting_records")
            }
        }

        private val MIGRATION_7_8 = object : Migration(7, 8) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE birds ADD COLUMN ringNote TEXT NOT NULL DEFAULT ''")
            }
        }

        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "bird_nursery_database"
                )
                    .addMigrations(MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5, MIGRATION_5_6, MIGRATION_6_7, MIGRATION_7_8)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}