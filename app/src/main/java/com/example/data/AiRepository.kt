package com.example.data

import kotlinx.coroutines.delay

data class AiGrowthInsight(
    val headline: String,
    val summary: String,
    val tailoredInterests: String,
    val pediatricAssessment: String,
    val wellnessScore: String,
    val isSamplePreview: Boolean = true
)

interface AiRepository {
    suspend fun getGrowthInsight(
        childName: String,
        ageTier: String,
        eduRatioPercent: Int
    ): AiGrowthInsight

    suspend fun generateExtraDiscovery(
        childName: String,
        ageTier: String,
        focusArea: String
    ): AiRecommendationEntity
}

/**
 * Placeholder implementation used when Firebase AI Logic is not enabled.
 * Provides clearly labeled sample AI insights and recommendations locally.
 */
class PlaceholderAiRepository : AiRepository {
    override suspend fun getGrowthInsight(
        childName: String,
        ageTier: String,
        eduRatioPercent: Int
    ): AiGrowthInsight {
        delay(180)
        val firstName = childName.substringBefore(" ").ifBlank { "Leo" }
        val (headline, interests) = when (ageTier) {
            "teen" -> "Empowering Independent STEM Thinkers" to "Coding • Critical Media • Financial Habits"
            "adult" -> "Building Mindful Digital Autonomy" to "Deep Work • Sleep Hygiene • Career Strategy"
            else -> "Nurturing Tomorrow's Engineer" to "Science • Robotics • Creative Building"
        }
        return AiGrowthInsight(
            headline = headline,
            summary = "Sample smart curation adapted to $firstName's cognitive growth and spatial curiosity.",
            tailoredInterests = interests,
            pediatricAssessment = "$firstName maintained an exceptional $eduRatioPercent% educational ratio this cycle. Cognitive load remained balanced, with immediate evening disconnection correlating with steady wake-up rhythms.",
            wellnessScore = "9.4 Wellness Score",
            isSamplePreview = true
        )
    }

    override suspend fun generateExtraDiscovery(
        childName: String,
        ageTier: String,
        focusArea: String
    ): AiRecommendationEntity {
        delay(350)
        val firstName = childName.substringBefore(" ").ifBlank { "Leo" }
        val id = "sample_${focusArea}_${System.currentTimeMillis()}"
        return when (focusArea) {
            "financial" -> AiRecommendationEntity(
                id = id,
                category = "financial",
                tabGroup = "financial",
                badgeText = "Sample • Money Quest",
                durationText = "7 mins",
                sourceName = "NextGen Money Lab",
                title = "Needs vs. Wants: Designing $firstName's Mini Budget",
                description = "Sample interactive choice adventure helping $firstName split weekly pocket rewards between saving, sharing, and fun.",
                metricText = "+30 XP on Completion",
                ctaText = "Preview Questions",
                isSelected = true,
                isQueued = false,
                visualTheme = "finance"
            )
            "career" -> AiRecommendationEntity(
                id = id,
                category = "career",
                tabGroup = "career",
                badgeText = "Sample • Future Mentor",
                durationText = "9 mins",
                sourceName = "Ocean Explorer Guild",
                title = "Deep-Sea Robotics: Mapping Coral Reefs with AI Drones",
                description = "Sample STEM story showing how marine engineers code autonomous submersibles to protect ocean habitats.",
                metricText = "9 mins • Interactive Story",
                ctaText = "Assign as Saturday Spark",
                isSelected = true,
                isQueued = false,
                visualTheme = "robotics"
            )
            else -> AiRecommendationEntity(
                id = id,
                category = "video",
                tabGroup = "curated",
                badgeText = "Sample • Verified Safe",
                durationText = "10 mins",
                sourceName = "Maker Kids Studio",
                title = "How Solar Rovers Charge on Dusty Planets",
                description = "Sample visual explainer crafted for $firstName's curiosity around engineering, clean energy, and planetary exploration.",
                metricText = "Cognitive Match: 96%",
                ctaText = "Whitelist & Recommend",
                isSelected = true,
                isQueued = false,
                visualTheme = "space"
            )
        }
    }
}
