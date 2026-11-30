package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface GuardianDao {
    @Query("SELECT * FROM parent_profiles WHERE id = 1")
    fun observeParentProfile(): Flow<ParentProfileEntity?>

    @Query("SELECT * FROM parent_profiles WHERE id = 1")
    suspend fun getParentProfile(): ParentProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertParentProfile(profile: ParentProfileEntity)

    @Query("SELECT * FROM child_profiles ORDER BY id ASC")
    fun observeChildProfiles(): Flow<List<ChildProfileEntity>>

    @Query("SELECT COUNT(*) FROM child_profiles")
    suspend fun getChildCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChildProfile(child: ChildProfileEntity): Long

    @Update
    suspend fun updateChildProfile(child: ChildProfileEntity)

    @Query("DELETE FROM child_profiles")
    suspend fun deleteAllChildren()

    @Query("SELECT * FROM alert_notifications WHERE isDismissed = 0 ORDER BY id ASC")
    fun observeActiveAlerts(): Flow<List<AlertNotificationEntity>>

    @Query("SELECT COUNT(*) FROM alert_notifications")
    suspend fun getAlertCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAlerts(alerts: List<AlertNotificationEntity>)

    @Update
    suspend fun updateAlert(alert: AlertNotificationEntity)

    @Query("UPDATE alert_notifications SET isRead = 1")
    suspend fun markAllAlertsRead()

    @Query("UPDATE alert_notifications SET isDismissed = 1 WHERE id = :alertId")
    suspend fun dismissAlert(alertId: Int)

    @Query("DELETE FROM alert_notifications")
    suspend fun deleteAllAlerts()

    @Query("SELECT * FROM ai_recommendations")
    fun observeRecommendations(): Flow<List<AiRecommendationEntity>>

    @Query("SELECT COUNT(*) FROM ai_recommendations")
    suspend fun getRecommendationCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecommendations(items: List<AiRecommendationEntity>)

    @Update
    suspend fun updateRecommendation(item: AiRecommendationEntity)

    @Query("UPDATE ai_recommendations SET isQueued = 1 WHERE isSelected = 1")
    suspend fun queueSelectedRecommendations()

    @Query("DELETE FROM ai_recommendations")
    suspend fun deleteAllRecommendations()
}
