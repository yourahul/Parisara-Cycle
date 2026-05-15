package com.mindmatrix.parisara_cycle.data.db.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

// Stores each ride the user completes
@Entity(tableName = "ride")
data class Ride(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val distanceKm   : Double,             // distance of this ride
    val co2SavedGrams: Double,             // distanceKm x 120
    val date         : String,             // "DD/MM/YYYY"
    val month        : String,             // "MM/YYYY" for monthly totals
    val timestamp    : Long = System.currentTimeMillis()
)

// Stores community-reported hazards on the map
@Entity(tableName = "hazard")
data class Hazard(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val latitude    : Double,
    val longitude   : Double,
    val type        : String,   // "POTHOLE" / "DANGEROUS_JUNCTION" / "BLOCKED"
    val description : String,
    val reportedBy  : String,   // user name
    val upvotes     : Int = 0,
    val timestamp   : Long = System.currentTimeMillis()
)

// Stores nearby pit stops (cycle repair, water points)
@Entity(tableName = "pit_stop")
data class PitStop(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name        : String,
    val type        : String,   // "REPAIR" / "WATER" / "MEDICAL"
    val latitude    : Double,
    val longitude   : Double,
    val address     : String,
    val phone       : String = ""
)

// Stores buddy system active sessions
@Entity(tableName = "buddy_session")
data class BuddySession(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userName    : String,
    val latitude    : Double,
    val longitude   : Double,
    val destination : String,
    val isActive    : Boolean = true,
    val timestamp   : Long = System.currentTimeMillis()
)