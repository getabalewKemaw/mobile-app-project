package com.example.collagealert.data.local

import com.example.collagealert.R
import com.example.collagealert.data.model.*
import com.example.collagealert.data.local.*
import com.example.collagealert.data.repository.*
import com.example.collagealert.viewmodel.*
import com.example.collagealert.notifications.*
import com.example.collagealert.worker.*
import com.example.collagealert.ui.fragments.*
import com.example.collagealert.ui.activities.*
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import androidx.room.Delete
import androidx.lifecycle.LiveData

@Dao
interface AlertDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(alert: AlertEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(alerts: List<AlertEntity>)

    @Update
    suspend fun update(alert: AlertEntity)

    @Delete
    suspend fun delete(alert: AlertEntity)

    @Query("SELECT * FROM alerts WHERE isDeleted = 0 ORDER BY timestamp DESC")
    fun getAllAlerts(): LiveData<List<AlertEntity>>

    @Query(
        """
        SELECT * FROM alerts WHERE isDeleted = 0
        ORDER BY
            CASE
                WHEN type = 'URGENT' THEN 0
                WHEN priority = 'HIGH' THEN 1
                WHEN priority = 'MEDIUM' THEN 2
                WHEN priority = 'NORMAL' THEN 3
                ELSE 4
            END ASC,
            timestamp DESC
        """
    )
    fun getAllAlertsByPriority(): LiveData<List<AlertEntity>>

    @Query("SELECT COUNT(*) FROM alerts WHERE isRead = 0 AND isDeleted = 0")
    fun getUnreadCount(): LiveData<Int>

    @Query("SELECT COUNT(*) FROM alerts WHERE isDeleted = 0")
    fun getTotalCount(): LiveData<Int>

    @Query("SELECT * FROM alerts WHERE id = :id LIMIT 1")
    suspend fun getAlertById(id: String): AlertEntity?

    @Query("UPDATE alerts SET isRead = 1 WHERE id = :id")
    suspend fun markAsRead(id: String)

    @Query("UPDATE alerts SET isRead = 0 WHERE id = :id")
    suspend fun markAsUnread(id: String)

    @Query("UPDATE alerts SET isRead = :isRead WHERE id = :id")
    suspend fun updateReadStatus(id: String, isRead: Boolean)

    @Query("UPDATE alerts SET isDeleted = 1 WHERE id = :id")
    suspend fun softDelete(id: String)

    @Query("DELETE FROM alerts")
    suspend fun deleteAll()
}
