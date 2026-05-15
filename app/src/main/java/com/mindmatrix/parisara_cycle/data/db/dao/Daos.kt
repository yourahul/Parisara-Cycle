package com.mindmatrix.parisara_cycle.data.db.dao

import androidx.room.*
import com.mindmatrix.parisara_cycle.data.db.entities.*
import kotlinx.coroutines.flow.Flow

@Dao
interface RideDao {
    @Insert
    suspend fun insertRide(ride: Ride)

    @Query("SELECT * FROM ride ORDER BY timestamp DESC")
    fun getAllRides(): Flow<List<Ride>>

    @Query("SELECT SUM(co2SavedGrams) FROM ride WHERE month = :month")
    fun getMonthlyCo2(month: String): Flow<Double?>

    @Query("SELECT SUM(co2SavedGrams) FROM ride")
    fun getTotalCo2(): Flow<Double?>

    @Query("SELECT SUM(distanceKm) FROM ride")
    fun getTotalDistance(): Flow<Double?>

    @Query("SELECT SUM(co2SavedGrams) FROM ride WHERE date = :date")
    fun getDailyCo2(date: String): Flow<Double?>
}

@Dao
interface HazardDao {
    @Insert
    suspend fun insertHazard(hazard: Hazard)

    @Query("SELECT * FROM hazard ORDER BY timestamp DESC")
    fun getAllHazards(): Flow<List<Hazard>>

    @Query("UPDATE hazard SET upvotes = upvotes + 1 WHERE id = :id")
    suspend fun upvoteHazard(id: Int)

    @Delete
    suspend fun deleteHazard(hazard: Hazard)
}

@Dao
interface PitStopDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(pitStops: List<PitStop>)

    @Insert
    suspend fun insertPitStop(pitStop: PitStop)

    @Query("SELECT * FROM pit_stop")
    fun getAllPitStops(): Flow<List<PitStop>>

    @Query("SELECT * FROM pit_stop WHERE type = :type")
    fun getPitStopsByType(type: String): Flow<List<PitStop>>
}

@Dao
interface BuddySessionDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdate(session: BuddySession)

    @Query("SELECT * FROM buddy_session WHERE isActive = 1")
    fun getActiveSessions(): Flow<List<BuddySession>>

    @Query("UPDATE buddy_session SET isActive = 0 WHERE id = :id")
    suspend fun endSession(id: Int)

    @Query("UPDATE buddy_session SET latitude = :lat, longitude = :lng WHERE id = :id")
    suspend fun updateLocation(id: Int, lat: Double, lng: Double)
}