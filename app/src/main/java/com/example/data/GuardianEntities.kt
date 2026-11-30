package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "parent_profiles")
data class ParentProfileEntity(
    @PrimaryKey val id: Int = 1,
    val fullName: String = "Sarah Jenkins",
    val email: String = "sarah.jenkins@family.net",
    val phone: String = "(555) 382-9012",
    val masterPin: String = "2025",
    val rememberDevice: Boolean = true,
    val instantPushSms: Boolean = true,
    val warningBufferMinutes: Int = 15,
    val nightSilentMode: Boolean = true,
    val biometricGuard: Boolean = true,
    val isSignedIn: Boolean = false,
    val activeRole: String = "parent"
)

@Entity(tableName = "child_profiles")
data class ChildProfileEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val fullName: String = "Leo Jenkins",
    val nickname: String = "Leo",
    val dobLabel: String = "October 14, 2016 (Age 8)",
    val avatarKey: String = "explorer",
    val ageTier: String = "junior",
    val dailyGoalMinutes: Int = 120,
    val requireInstallApproval: Boolean = true,
    val safeSearchBlur: Boolean = true,
    val allowBonusRequests: Boolean = true,
    val pairedDeviceName: String = "Samsung Galaxy Tab A8",
    val isDevicePaired: Boolean = true,
    val syncKey: String = "NG-849-210",
    val bonusMinutesToday: Int = 0,
    val xpPoints: Int = 450
)

@Entity(tableName = "alert_notifications")
data class AlertNotificationEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val childId: Int = 1,
    val category: String,
    val badgeText: String,
    val timeAgo: String,
    val title: String,
    val body: String,
    val isRead: Boolean = false,
    val isDismissed: Boolean = false,
    val hasRadialMeter: Boolean = false,
    val meterPercent: Int = 0,
    val meterTitle: String = "",
    val meterSubtitle: String = "",
    val isExtended: Boolean = false,
    val actionType: String = ""
)

@Entity(tableName = "ai_recommendations")
data class AiRecommendationEntity(
    @PrimaryKey val id: String,
    val category: String,
    val tabGroup: String,
    val badgeText: String,
    val durationText: String,
    val sourceName: String,
    val title: String,
    val description: String,
    val metricText: String,
    val ctaText: String,
    val isSelected: Boolean = true,
    val isQueued: Boolean = false,
    val visualTheme: String = "space"
)
