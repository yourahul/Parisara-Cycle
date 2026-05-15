package com.mindmatrix.parisara_cycle

import android.app.Application
import com.mindmatrix.parisara_cycle.data.db.AppDatabase
import com.mindmatrix.parisara_cycle.data.repository.*

class ParisaraApp : Application() {
    val database        by lazy { AppDatabase.getInstance(this) }
    val rideRepository  by lazy { RideRepository(database.rideDao()) }
    val hazardRepository by lazy { HazardRepository(database.hazardDao()) }
    val pitStopRepository by lazy { PitStopRepository(database.pitStopDao()) }
    val buddyRepository  by lazy { BuddyRepository(database.buddySessionDao()) }
}