package com.daytoday.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

@Database(
    entities = [
        DailyRunEntity::class,
        CastleRoomEntity::class,
        RegionalMapTileEntity::class,
        BehaviorEntity::class,
        BehaviorLogEntity::class,
        BehaviorPredictiveMetricEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class DayTodayDatabase : RoomDatabase() {

    abstract fun dayTodayDao(): DayTodayDao

    companion object {
        @Volatile
        private var INSTANCE: DayTodayDatabase? = null

        private val seedMutex = Mutex()

        fun getInstance(context: Context): DayTodayDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: buildDatabase(context.applicationContext).also { INSTANCE = it }
            }
        }

        private fun buildDatabase(context: Context): DayTodayDatabase {
            return Room.databaseBuilder(
                context,
                DayTodayDatabase::class.java,
                "daytoday.db"
            ).build()
        }

        suspend fun seedIfEmpty(dao: DayTodayDao) {
            seedMutex.withLock {
                if (dao.getAllCastleRooms().isEmpty()) {
                    dao.insertCastleRooms(SeedData.initialCastleRooms())
                }
                if (dao.getAllBehaviors().isEmpty()) {
                    dao.upsertBehaviors(SeedData.initialBehaviors())
                }
                if (dao.getAllMapTiles().none { it.gridX == 0 && it.gridY == 0 }) {
                    dao.upsertMapTile(SeedData.initialCastleOriginTile())
                }
            }
        }
    }
}
