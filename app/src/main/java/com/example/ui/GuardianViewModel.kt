package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.AiGrowthInsight
import com.example.data.AiRecommendationEntity
import com.example.data.AlertNotificationEntity
import com.example.data.ChildProfileEntity
import com.example.data.GuardianDatabase
import com.example.data.GuardianRepository
import com.example.data.ParentProfileEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class ReportPeriod(val label: String) {
    THIS_WEEK("This Week"),
    LAST_WEEK("Last Week"),
    MONTHLY("Monthly Summary")
}

enum class AlertFilter(val key: String, val label: String) {
    ALL("all", "All"),
    LIMITS("limits", "Limits & Rules"),
    STUDY("study", "Study & Bedtime"),
    WEEKLY("weekly", "Weekly AI")
}

enum class RecommendationTab(val label: String) {
    OVERVIEW("Overview"),
    CURATED("Curated Feed"),
    CAREER("Career & Skills"),
    FINANCIAL("Financial Literacy")
}

data class GuardianUiState(
    val isReady: Boolean = false,
    val parentProfile: ParentProfileEntity = ParentProfileEntity(),
    val childProfiles: List<ChildProfileEntity> = emptyList(),
    val activeChildIndex: Int = 0,
    val alerts: List<AlertNotificationEntity> = emptyList(),
    val selectedAlertFilter: AlertFilter = AlertFilter.ALL,
    val recommendations: List<AiRecommendationEntity> = emptyList(),
    val selectedRecommendationTab: RecommendationTab = RecommendationTab.CURATED,
    val selectedReportPeriod: ReportPeriod = ReportPeriod.THIS_WEEK,
    val aiInsight: AiGrowthInsight? = null,
    val isGeneratingSample: Boolean = false,
    val studyFocusTargetMinutes: Int = 45,
    val statusBannerMessage: String? = null
) {
    val activeChild: ChildProfileEntity?
        get() = childProfiles.getOrNull(activeChildIndex) ?: childProfiles.firstOrNull()

    val unreadAlertCount: Int
        get() = alerts.count { !it.isRead }

    val selectedRecommendationCount: Int
        get() = recommendations.count { it.isSelected }
}

class GuardianViewModel(
    private val repository: GuardianRepository
) : ViewModel() {

    private val activeChildIndexFlow = MutableStateFlow(0)
    private val alertFilterFlow = MutableStateFlow(AlertFilter.ALL)
    private val recommendationTabFlow = MutableStateFlow(RecommendationTab.CURATED)
    private val reportPeriodFlow = MutableStateFlow(ReportPeriod.THIS_WEEK)
    private val aiInsightFlow = MutableStateFlow<AiGrowthInsight?>(null)
    private val isGeneratingSampleFlow = MutableStateFlow(false)
    private val studyTargetMinutesFlow = MutableStateFlow(45)
    private val statusMessageFlow = MutableStateFlow<String?>(null)
    private val isReadyFlow = MutableStateFlow(false)

    init {
        viewModelScope.launch {
            repository.ensureSeedData()
            aiInsightFlow.value = repository.loadAiInsight("Leo Jenkins", "junior", 49)
            isReadyFlow.value = true
        }
    }

    val uiState: StateFlow<GuardianUiState> = combine(
        isReadyFlow,
        repository.parentProfile,
        repository.childProfiles,
        activeChildIndexFlow,
        repository.activeAlerts,
        alertFilterFlow,
        repository.recommendations,
        recommendationTabFlow,
        reportPeriodFlow,
        aiInsightFlow,
        isGeneratingSampleFlow,
        studyTargetMinutesFlow,
        statusMessageFlow
    ) { values ->
        val ready = values[0] as Boolean
        val parent = (values[1] as ParentProfileEntity?) ?: ParentProfileEntity()
        @Suppress("UNCHECKED_CAST")
        val children = values[2] as List<ChildProfileEntity>
        val childIdx = (values[3] as Int).coerceIn(0, (children.size - 1).coerceAtLeast(0))
        @Suppress("UNCHECKED_CAST")
        val alerts = values[4] as List<AlertNotificationEntity>
        val alertFilter = values[5] as AlertFilter
        @Suppress("UNCHECKED_CAST")
        val recs = values[6] as List<AiRecommendationEntity>
        val recTab = values[7] as RecommendationTab
        val period = values[8] as ReportPeriod
        val insight = values[9] as AiGrowthInsight?
        val generating = values[10] as Boolean
        val studyMins = values[11] as Int
        val msg = values[12] as String?

        GuardianUiState(
            isReady = ready,
            parentProfile = parent,
            childProfiles = children,
            activeChildIndex = childIdx,
            alerts = alerts,
            selectedAlertFilter = alertFilter,
            recommendations = recs,
            selectedRecommendationTab = recTab,
            selectedReportPeriod = period,
            aiInsight = insight,
            isGeneratingSample = generating,
            studyFocusTargetMinutes = studyMins,
            statusBannerMessage = msg
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = GuardianUiState()
    )

    fun selectActiveChild(index: Int) {
        val children = uiState.value.childProfiles
        if (index in children.indices) {
            activeChildIndexFlow.value = index
            val child = children[index]
            viewModelScope.launch {
                aiInsightFlow.value = repository.loadAiInsight(child.fullName, child.ageTier, 49)
            }
        }
    }

    fun signUpParent(fullName: String, email: String, phone: String, onDone: () -> Unit) {
        viewModelScope.launch {
            repository.signUpParent(fullName, email, phone)
            onDone()
        }
    }

    fun loginParent(email: String, rememberDevice: Boolean, onDone: () -> Unit) {
        viewModelScope.launch {
            repository.loginParent(email, rememberDevice)
            onDone()
        }
    }

    fun signOut(onDone: () -> Unit) {
        viewModelScope.launch {
            repository.signOutParent()
            onDone()
        }
    }

    fun selectRole(role: String) {
        viewModelScope.launch {
            repository.updateActiveRole(role)
        }
    }

    fun saveChildProfile(
        existingId: Int = 0,
        fullName: String,
        dobLabel: String,
        avatarKey: String,
        ageTier: String,
        dailyGoalMinutes: Int,
        requireInstallApproval: Boolean,
        safeSearchBlur: Boolean,
        allowBonusRequests: Boolean,
        onSaved: () -> Unit
    ) {
        viewModelScope.launch {
            val cleanName = fullName.trim().ifBlank { "Leo Jenkins" }
            val nickname = cleanName.substringBefore(" ").ifBlank { cleanName }
            val entity = ChildProfileEntity(
                id = existingId,
                fullName = cleanName,
                nickname = nickname,
                dobLabel = dobLabel.trim().ifBlank { "October 14, 2016 (Age 8)" },
                avatarKey = avatarKey,
                ageTier = ageTier,
                dailyGoalMinutes = dailyGoalMinutes,
                requireInstallApproval = requireInstallApproval,
                safeSearchBlur = safeSearchBlur,
                allowBonusRequests = allowBonusRequests,
                pairedDeviceName = "Samsung Galaxy Tab A8",
                isDevicePaired = existingId != 0,
                syncKey = "NG-849-210"
            )
            repository.saveChildProfile(entity)
            if (existingId == 0) {
                activeChildIndexFlow.value = uiState.value.childProfiles.size
            }
            aiInsightFlow.value = repository.loadAiInsight(cleanName, ageTier, 49)
            onSaved()
        }
    }

    fun completeDevicePairing(deviceName: String = "Samsung Galaxy Tab A8", onDone: () -> Unit) {
        viewModelScope.launch {
            val active = uiState.value.activeChild
            if (active != null) {
                repository.markDevicePaired(active, deviceName)
            }
            onDone()
        }
    }

    fun setReportPeriod(period: ReportPeriod) {
        reportPeriodFlow.value = period
    }

    fun setAlertFilter(filter: AlertFilter) {
        alertFilterFlow.value = filter
    }

    fun setRecommendationTab(tab: RecommendationTab) {
        recommendationTabFlow.value = tab
    }

    fun grantQuickExtension(alert: AlertNotificationEntity) {
        viewModelScope.launch {
            val child = uiState.value.activeChild
            repository.grantQuickExtension(alert, child)
            val name = child?.nickname ?: "Leo"
            statusMessageFlow.value = "$name granted +15 mins! Daily goal updated."
        }
    }

    fun dismissAlert(alertId: Int) {
        viewModelScope.launch {
            repository.dismissAlert(alertId)
        }
    }

    fun markAllAlertsRead() {
        viewModelScope.launch {
            repository.markAllAlertsRead()
            statusMessageFlow.value = "All alerts marked read"
        }
    }

    fun updateStudyTarget(minutes: Int) {
        studyTargetMinutesFlow.value = minutes
        statusMessageFlow.value = "Focus sprint target updated to $minutes mins"
    }

    fun toggleRecommendationSelection(item: AiRecommendationEntity) {
        viewModelScope.launch {
            repository.toggleRecommendationSelection(item)
        }
    }

    fun queueRecommendation(item: AiRecommendationEntity) {
        viewModelScope.launch {
            repository.queueSingleRecommendation(item)
            val name = uiState.value.activeChild?.nickname ?: "Leo"
            statusMessageFlow.value = "\"${item.title}\" queued for $name"
        }
    }

    fun queueAllSelectedRecommendations() {
        viewModelScope.launch {
            val count = uiState.value.selectedRecommendationCount
            repository.queueAllSelectedRecommendations()
            val name = uiState.value.activeChild?.nickname ?: "Leo"
            statusMessageFlow.value = "$count items queued to $name's Daily Quest!"
        }
    }

    fun generateSampleDiscovery(focusArea: String) {
        viewModelScope.launch {
            isGeneratingSampleFlow.value = true
            try {
                val child = uiState.value.activeChild
                repository.generateSampleDiscovery(
                    childName = child?.fullName ?: "Leo Jenkins",
                    ageTier = child?.ageTier ?: "junior",
                    focusArea = focusArea
                )
                statusMessageFlow.value = "Added sample AI recommendation"
            } finally {
                isGeneratingSampleFlow.value = false
            }
        }
    }

    fun updateParentProfileDetails(fullName: String, email: String, phone: String) {
        viewModelScope.launch {
            repository.updateParentSettings {
                it.copy(
                    fullName = fullName.trim().ifBlank { it.fullName },
                    email = email.trim().ifBlank { it.email },
                    phone = phone.trim().ifBlank { it.phone }
                )
            }
            statusMessageFlow.value = "Guardian profile updated"
        }
    }

    fun toggleInstantPushSms(enabled: Boolean) {
        viewModelScope.launch {
            repository.updateParentSettings { it.copy(instantPushSms = enabled) }
        }
    }

    fun setWarningBuffer(minutes: Int) {
        viewModelScope.launch {
            repository.updateParentSettings { it.copy(warningBufferMinutes = minutes) }
        }
    }

    fun toggleNightSilentMode(enabled: Boolean) {
        viewModelScope.launch {
            repository.updateParentSettings { it.copy(nightSilentMode = enabled) }
        }
    }

    fun toggleBiometricGuard(enabled: Boolean) {
        viewModelScope.launch {
            repository.updateParentSettings { it.copy(biometricGuard = enabled) }
        }
    }

    fun updateMasterPin(newPin: String) {
        if (newPin.length == 4 && newPin.all { it.isDigit() }) {
            viewModelScope.launch {
                repository.updateParentSettings { it.copy(masterPin = newPin) }
                statusMessageFlow.value = "Guardian Master PIN updated"
            }
        }
    }

    fun eraseAllData(onDone: () -> Unit) {
        viewModelScope.launch {
            repository.eraseAllAndReset()
            activeChildIndexFlow.value = 0
            statusMessageFlow.value = "All family records erased"
            onDone()
        }
    }

    fun showMessage(message: String) {
        statusMessageFlow.value = message
    }

    fun clearMessage() {
        statusMessageFlow.value = null
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY])
                val db = GuardianDatabase.getInstance(app)
                GuardianViewModel(GuardianRepository(db.guardianDao()))
            }
        }
    }
}
