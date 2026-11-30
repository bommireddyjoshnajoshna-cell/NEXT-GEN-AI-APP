package com.example.data

import kotlinx.coroutines.flow.Flow

class GuardianRepository(
    private val dao: GuardianDao,
    private val aiRepository: AiRepository = PlaceholderAiRepository()
) {
    val parentProfile: Flow<ParentProfileEntity?> = dao.observeParentProfile()
    val childProfiles: Flow<List<ChildProfileEntity>> = dao.observeChildProfiles()
    val activeAlerts: Flow<List<AlertNotificationEntity>> = dao.observeActiveAlerts()
    val recommendations: Flow<List<AiRecommendationEntity>> = dao.observeRecommendations()

    suspend fun ensureSeedData() {
        if (dao.getParentProfile() == null) {
            dao.upsertParentProfile(ParentProfileEntity())
        }
        if (dao.getChildCount() == 0) {
            dao.insertChildProfile(
                ChildProfileEntity(
                    fullName = "Leo Jenkins",
                    nickname = "Leo",
                    dobLabel = "October 14, 2016 (Age 8)",
                    avatarKey = "explorer",
                    ageTier = "junior",
                    dailyGoalMinutes = 120,
                    requireInstallApproval = true,
                    safeSearchBlur = true,
                    allowBonusRequests = true,
                    pairedDeviceName = "Samsung Galaxy Tab A8",
                    isDevicePaired = true,
                    syncKey = "NG-849-210",
                    bonusMinutesToday = 0,
                    xpPoints = 450
                )
            )
        }
        if (dao.getAlertCount() == 0) {
            dao.insertAlerts(defaultAlerts())
        }
        if (dao.getRecommendationCount() == 0) {
            dao.insertRecommendations(defaultRecommendations())
        }
    }

    suspend fun signUpParent(
        fullName: String,
        email: String,
        phone: String
    ) {
        val current = dao.getParentProfile() ?: ParentProfileEntity()
        dao.upsertParentProfile(
            current.copy(
                fullName = fullName.trim().ifBlank { "Sarah Jenkins" },
                email = email.trim().ifBlank { "sarah.jenkins@family.net" },
                phone = phone.trim().ifBlank { "(555) 382-9012" },
                isSignedIn = true
            )
        )
    }

    suspend fun loginParent(email: String, rememberDevice: Boolean) {
        val current = dao.getParentProfile() ?: ParentProfileEntity()
        dao.upsertParentProfile(
            current.copy(
                email = email.trim().ifBlank { current.email },
                rememberDevice = rememberDevice,
                isSignedIn = true
            )
        )
    }

    suspend fun signOutParent() {
        val current = dao.getParentProfile() ?: ParentProfileEntity()
        dao.upsertParentProfile(current.copy(isSignedIn = false))
    }

    suspend fun updateActiveRole(role: String) {
        val current = dao.getParentProfile() ?: ParentProfileEntity()
        dao.upsertParentProfile(current.copy(activeRole = role))
    }

    suspend fun updateParentSettings(transform: (ParentProfileEntity) -> ParentProfileEntity) {
        val current = dao.getParentProfile() ?: ParentProfileEntity()
        dao.upsertParentProfile(transform(current))
    }

    suspend fun saveChildProfile(child: ChildProfileEntity): Int {
        return if (child.id == 0) {
            dao.insertChildProfile(child).toInt()
        } else {
            dao.updateChildProfile(child)
            child.id
        }
    }

    suspend fun markDevicePaired(child: ChildProfileEntity, deviceName: String) {
        dao.updateChildProfile(
            child.copy(
                isDevicePaired = true,
                pairedDeviceName = deviceName
            )
        )
    }

    suspend fun grantQuickExtension(alert: AlertNotificationEntity, child: ChildProfileEntity?) {
        dao.updateAlert(alert.copy(isExtended = true, isRead = true))
        if (child != null) {
            dao.updateChildProfile(
                child.copy(
                    bonusMinutesToday = child.bonusMinutesToday + 15,
                    dailyGoalMinutes = (child.dailyGoalMinutes + 15).coerceAtMost(360)
                )
            )
        }
    }

    suspend fun dismissAlert(alertId: Int) {
        dao.dismissAlert(alertId)
    }

    suspend fun markAllAlertsRead() {
        dao.markAllAlertsRead()
    }

    suspend fun toggleRecommendationSelection(item: AiRecommendationEntity) {
        dao.updateRecommendation(item.copy(isSelected = !item.isSelected))
    }

    suspend fun queueSingleRecommendation(item: AiRecommendationEntity) {
        dao.updateRecommendation(item.copy(isSelected = true, isQueued = true))
    }

    suspend fun queueAllSelectedRecommendations() {
        dao.queueSelectedRecommendations()
    }

    suspend fun loadAiInsight(childName: String, ageTier: String, eduPercent: Int): AiGrowthInsight {
        return aiRepository.getGrowthInsight(childName, ageTier, eduPercent)
    }

    suspend fun generateSampleDiscovery(childName: String, ageTier: String, focusArea: String) {
        val generated = aiRepository.generateExtraDiscovery(childName, ageTier, focusArea)
        dao.insertRecommendations(listOf(generated))
    }

    suspend fun eraseAllAndReset() {
        dao.deleteAllAlerts()
        dao.deleteAllChildren()
        dao.deleteAllRecommendations()
        dao.upsertParentProfile(ParentProfileEntity(isSignedIn = false))
        ensureSeedData()
    }

    private fun defaultAlerts(): List<AlertNotificationEntity> = listOf(
        AlertNotificationEntity(
            category = "limits",
            badgeText = "Critical Warning",
            timeAgo = "12m ago",
            title = "Leisure Limit Approaching for Leo",
            body = "Leo has 10 minutes remaining of his 45-minute daily gaming limit. Auto-lock triggers at 7:00 PM.",
            hasRadialMeter = true,
            meterPercent = 78,
            meterTitle = "Roblox & Minecraft",
            meterSubtitle = "35m used of 45m allowed",
            actionType = "extend"
        ),
        AlertNotificationEntity(
            category = "study",
            badgeText = "Upcoming Routine",
            timeAgo = "1h ago",
            title = "Study Mode Begins in 15 Minutes",
            body = "Scheduled Focus Sprint starts at 4:00 PM. Distracting games will be temporarily paused while Duolingo and Khan Academy stay unrestricted.",
            meterTitle = "Target: 45 min deep focus",
            actionType = "adjust_study"
        ),
        AlertNotificationEntity(
            category = "study",
            badgeText = "Sleep Hygiene",
            timeAgo = "Yesterday at 8:30 PM",
            title = "Wind-Down Mode Active in 30 Mins",
            body = "Bedtime schedule locks non-emergency apps at 9:00 PM. Display grayscale will activate automatically to prepare circadian rhythm.",
            meterTitle = "Audiobooks & White Noise permitted",
            actionType = ""
        ),
        AlertNotificationEntity(
            category = "weekly",
            badgeText = "AI Milestone",
            timeAgo = "Yesterday",
            title = "Weekly Digital Milestone Reached!",
            body = "Leo reduced entertainment screen-time by 18% this week and completed 5 math study sprints with zero bypass attempts.",
            meterTitle = "-2h 15m",
            meterSubtitle = "5 / 5 Done",
            actionType = "view_report"
        ),
        AlertNotificationEntity(
            category = "limits",
            badgeText = "Safe Browsing",
            timeAgo = "2 days ago",
            title = "SafeSearch Filter Active",
            body = "Restricted keyword query safely redirected with zero shaming. Clean search results served for Chrome & Safari.",
            meterTitle = "No disciplinary prompt required",
            actionType = "inspect_logs"
        )
    )

    private fun defaultRecommendations(): List<AiRecommendationEntity> = listOf(
        AiRecommendationEntity(
            id = "rec_jwst",
            category = "video",
            tabGroup = "curated",
            badgeText = "Verified Safe",
            durationText = "12 mins",
            sourceName = "NASA Kids",
            title = "The Wonders of the James Webb Space Telescope",
            description = "Explore baby galaxies and golden hexagonal mirrors with real NASA astrophysicists broken down into interactive animations.",
            metricText = "Cognitive Match: 98%",
            ctaText = "Whitelist & Recommend",
            isSelected = true,
            visualTheme = "space"
        ),
        AiRecommendationEntity(
            id = "rec_crane",
            category = "video",
            tabGroup = "curated",
            badgeText = "STEM Build",
            durationText = "8 mins",
            sourceName = "SciShow Kids",
            title = "How Hydraulic Cranes Work: Hands-on Physics",
            description = "Leo will love seeing fluid pressure in action! Uses household cardboard and plastic syringes to simulate real construction robotics.",
            metricText = "Focus Score: High",
            ctaText = "Whitelist & Recommend",
            isSelected = true,
            visualTheme = "crane"
        ),
        AiRecommendationEntity(
            id = "rec_piggy",
            category = "financial",
            tabGroup = "financial",
            badgeText = "5-Min Quiz",
            durationText = "5 mins",
            sourceName = "NextGen Money Lab",
            title = "Piggy Bank to Micro-Savings: The Magic of Compounding",
            description = "Teaches saving seeds that grow into coin trees through animated story choices.",
            metricText = "+25 XP on Completion",
            ctaText = "Preview Questions",
            isSelected = true,
            visualTheme = "finance"
        ),
        AiRecommendationEntity(
            id = "rec_mars",
            category = "career",
            tabGroup = "career",
            badgeText = "Future Mentor",
            durationText = "10 mins",
            sourceName = "Mars Robotics Lab",
            title = "Meet a Roboticist: Building Mars Rovers",
            description = "Follow Dr. Elena as she designs robotic arms that dig for water on Mars, connecting directly to Leo's Lego habits.",
            metricText = "10 Mins • Interactive Story",
            ctaText = "Assign as Saturday Spark",
            isSelected = true,
            visualTheme = "robotics"
        ),
        AiRecommendationEntity(
            id = "rec_yet",
            category = "mindset",
            tabGroup = "curated",
            badgeText = "Growth Mindset",
            durationText = "6 mins",
            sourceName = "Storybook Studio",
            title = "The Power of Yet: Overcoming Difficult Math",
            description = "Teaches children that not understanding something simply means \"I don't know it YET.\" Builds frustration tolerance.",
            metricText = "6 Mins Cartoon",
            ctaText = "Queue for Bedtime",
            isSelected = true,
            visualTheme = "mindset"
        ),
        AiRecommendationEntity(
            id = "rec_kindness",
            category = "social",
            tabGroup = "curated",
            badgeText = "Anti-Bullying",
            durationText = "Simulated Scenarios",
            sourceName = "Guardian Play Guild",
            title = "Digital Kindness: How to Speak in Gaming Chats",
            description = "Practical empathy guide helping young gamers express disagreement without insults or frustration during multiplayer games.",
            metricText = "Simulated Scenarios",
            ctaText = "Review Safe Script",
            isSelected = true,
            visualTheme = "social"
        )
    )
}
