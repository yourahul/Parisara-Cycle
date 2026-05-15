package com.mindmatrix.parisara_cycle.data.repository

import com.mindmatrix.parisara_cycle.data.db.dao.*
import com.mindmatrix.parisara_cycle.data.db.entities.*
import kotlinx.coroutines.flow.Flow

class RideRepository(private val dao: RideDao) {
    suspend fun saveRide(ride: Ride)              = dao.insertRide(ride)
    fun getAllRides(): Flow<List<Ride>>            = dao.getAllRides()
    fun getMonthlyCo2(month: String): Flow<Double?> = dao.getMonthlyCo2(month)
    fun getTotalCo2(): Flow<Double?>              = dao.getTotalCo2()
    fun getTotalDistance(): Flow<Double?>         = dao.getTotalDistance()
    fun getDailyCo2(date: String): Flow<Double?>  = dao.getDailyCo2(date)
}

class HazardRepository(private val dao: HazardDao) {
    suspend fun reportHazard(hazard: Hazard)  = dao.insertHazard(hazard)
    fun getAllHazards(): Flow<List<Hazard>>    = dao.getAllHazards()
    suspend fun upvote(id: Int)               = dao.upvoteHazard(id)
    suspend fun delete(hazard: Hazard)        = dao.deleteHazard(hazard)
}

class PitStopRepository(private val dao: PitStopDao) {
    fun getAllPitStops(): Flow<List<PitStop>>            = dao.getAllPitStops()
    fun getByType(type: String): Flow<List<PitStop>>    = dao.getPitStopsByType(type)
    suspend fun addPitStop(pitStop: PitStop)             = dao.insertPitStop(pitStop)
}

class BuddyRepository(private val dao: BuddySessionDao) {
    suspend fun startSession(session: BuddySession)        = dao.insertOrUpdate(session)
    fun getActiveSessions(): Flow<List<BuddySession>>      = dao.getActiveSessions()
    suspend fun endSession(id: Int)                        = dao.endSession(id)
    suspend fun updateLocation(id: Int, lat: Double, lng: Double) =
        dao.updateLocation(id, lat, lng)
}