package com.mindmatrix.parisara_cycle.data.db

import android.content.Context
import androidx.room.*
import androidx.sqlite.db.SupportSQLiteDatabase
import com.mindmatrix.parisara_cycle.data.db.dao.*
import com.mindmatrix.parisara_cycle.data.db.entities.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [Ride::class, Hazard::class,
        PitStop::class, BuddySession::class],
    version  = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun rideDao()        : RideDao
    abstract fun hazardDao()      : HazardDao
    abstract fun pitStopDao()     : PitStopDao
    abstract fun buddySessionDao(): BuddySessionDao

    companion object {
        @Volatile private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context,
                    AppDatabase::class.java,
                    "parisara_cycle.db"
                )
                    .addCallback(SeedCallback(context))
                    .build().also { INSTANCE = it }
            }
    }

    private class SeedCallback(private val context: Context) : Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            CoroutineScope(Dispatchers.IO).launch {
                getInstance(context).pitStopDao().insertAll(seedPitStops())
            }
        }
    }
}

// Sample pit stops near a typical town
fun seedPitStops(): List<PitStop> = listOf(
    PitStop(
        name      = "Raju Cycle Works",
        type      = "REPAIR",
        latitude  = 12.5241,
        longitude = 76.8956,
        address   = "Main Road, Near Bus Stand",
        phone     = "9876543210"
    ),
    PitStop(
        name      = "Municipal Water Point",
        type      = "WATER",
        latitude  = 12.5265,
        longitude = 76.8934,
        address   = "Town Circle",
        phone     = ""
    ),
    PitStop(
        name      = "Krishna Cycle Repair",
        type      = "REPAIR",
        latitude  = 12.5198,
        longitude = 76.8978,
        address   = "Market Street",
        phone     = "9845123456"
    ),
    PitStop(
        name      = "Community Tap Water",
        type      = "WATER",
        latitude  = 12.5312,
        longitude = 76.8912,
        address   = "Near School Road",
        phone     = ""
    ),
    PitStop(
        name      = "Suresh Puncture Shop",
        type      = "REPAIR",
        latitude  = 12.5178,
        longitude = 76.9001,
        address   = "College Road",
        phone     = "8123456789"
    )
)