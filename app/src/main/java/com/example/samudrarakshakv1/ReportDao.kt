package com.example.samudrarakshakv1.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface ReportDao {
    @Insert
    suspend fun insert(report: Report)

    @Query("SELECT * FROM reports")
    suspend fun getAllReports(): List<Report>
}
