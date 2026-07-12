package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        PlayerEntity::class,
        NPCEntity::class,
        AssetEntity::class,
        SkillEntity::class,
        HealthRecordEntity::class,
        EventLogEntity::class,
        CountryEntity::class,
        StockMarketEntity::class,
        BusinessEntity::class,
        PrisonRecordEntity::class,
        PoliticalOfficeEntity::class,
        InventoryItemEntity::class,
        RoutineTaskEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class GameDatabase : RoomDatabase() {
    abstract fun gameDao(): GameDao

    companion object {
        @Volatile
        private var INSTANCE: GameDatabase? = null

        fun getDatabase(context: Context): GameDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    GameDatabase::class.java,
                    "omni_life_db"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
