package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ui.GuardianViewModel
import com.example.ui.Routes
import com.example.ui.screens.AiRecommendationsScreen
import com.example.ui.screens.ChildProfileCreationScreen
import com.example.ui.screens.ConnectChildDeviceScreen
import com.example.ui.screens.NotificationsScreen
import com.example.ui.screens.ParentLoginScreen
import com.example.ui.screens.ParentSignUpScreen
import com.example.ui.screens.ReportsScreen
import com.example.ui.screens.RoleSelectionScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.WelcomeScreen
import com.example.ui.theme.NextGenAiTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            NextGenAiTheme {
                NextGenAiApp()
            }
        }
    }
}

@Composable
fun NextGenAiApp(
    viewModel: GuardianViewModel = viewModel(factory = GuardianViewModel.Factory)
) {
    val navController = rememberNavController()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val navigateToTab: (String) -> Unit = { targetRoute ->
        val current = navController.currentDestination?.route
        if (current != targetRoute) {
            navController.navigate(targetRoute) {
                popUpTo(Routes.REPORTS) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        }
    }

    NavHost(
        navController = navController,
        startDestination = Routes.WELCOME
    ) {
        composable(Routes.WELCOME) {
            WelcomeScreen(
                onGetStartedClick = { navController.navigate(Routes.PARENT_SIGN_UP) },
                onLoginClick = { navController.navigate(Routes.PARENT_LOGIN) }
            )
        }

        composable(Routes.PARENT_SIGN_UP) {
            ParentSignUpScreen(
                initialName = uiState.parentProfile.fullName,
                initialEmail = uiState.parentProfile.email,
                initialPhone = uiState.parentProfile.phone,
                onBackClick = { navController.popBackStack() },
                onCreateAccount = { name, email, phone ->
                    viewModel.signUpParent(name, email, phone) {
                        navController.navigate(Routes.CHILD_PROFILE_CREATION)
                    }
                },
                onLoginHereClick = {
                    navController.navigate(Routes.PARENT_LOGIN)
                }
            )
        }

        composable(Routes.PARENT_LOGIN) {
            ParentLoginScreen(
                initialEmail = uiState.parentProfile.email,
                activeWardsCount = uiState.childProfiles.size.coerceAtLeast(1),
                onBackClick = { navController.popBackStack() },
                onLoginSuccess = { email, rememberDevice ->
                    viewModel.loginParent(email, rememberDevice) {
                        navController.navigate(Routes.ROLE_SELECTION)
                    }
                },
                onCreateNewAccountClick = {
                    navController.navigate(Routes.PARENT_SIGN_UP)
                }
            )
        }

        composable(
            route = "${Routes.CHILD_PROFILE_CREATION}?childId={childId}",
            arguments = listOf(
                navArgument("childId") {
                    type = NavType.IntType
                    defaultValue = -1
                }
            )
        ) { backStackEntry ->
            val childId = backStackEntry.arguments?.getInt("childId") ?: -1
            val existingChild = if (childId > 0) {
                uiState.childProfiles.find { it.id == childId }
            } else {
                null
            }

            ChildProfileCreationScreen(
                existingChild = existingChild,
                onBackClick = { navController.popBackStack() },
                onSaveAndConnect = { existingId, fullName, dobLabel, avatarKey, ageTier, goalMinutes, requireApproval, safeSearchBlur, allowBonusRequests ->
                    viewModel.saveChildProfile(
                        existingId = existingId,
                        fullName = fullName,
                        dobLabel = dobLabel,
                        avatarKey = avatarKey,
                        ageTier = ageTier,
                        dailyGoalMinutes = goalMinutes,
                        requireInstallApproval = requireApproval,
                        safeSearchBlur = safeSearchBlur,
                        allowBonusRequests = allowBonusRequests
                    ) {
                        navController.navigate(Routes.CONNECT_CHILD_DEVICE)
                    }
                }
            )
        }

        composable(Routes.CONNECT_CHILD_DEVICE) {
            val activeChild = uiState.activeChild
            ConnectChildDeviceScreen(
                childName = activeChild?.fullName ?: "Leo Jenkins",
                syncKey = activeChild?.syncKey ?: "NG-849-210",
                deviceName = activeChild?.pairedDeviceName ?: "Samsung Galaxy Tab A8",
                onBackClick = { navController.popBackStack() },
                onCompleteSetup = {
                    viewModel.completeDevicePairing(
                        deviceName = activeChild?.pairedDeviceName ?: "Samsung Galaxy Tab A8"
                    ) {
                        navController.navigate(Routes.ROLE_SELECTION) {
                            popUpTo(Routes.WELCOME) { inclusive = false }
                        }
                    }
                }
            )
        }

        composable(Routes.ROLE_SELECTION) {
            RoleSelectionScreen(
                initialRole = uiState.parentProfile.activeRole,
                xpPoints = uiState.activeChild?.xpPoints ?: 450,
                onBackClick = { navController.popBackStack() },
                onContinueClick = { role ->
                    viewModel.selectRole(role)
                    navController.navigate(Routes.REPORTS) {
                        popUpTo(Routes.WELCOME) { inclusive = false }
                    }
                },
                onPairSecondaryClick = {
                    navController.navigate(Routes.CONNECT_CHILD_DEVICE)
                }
            )
        }

        composable(Routes.REPORTS) {
            ReportsScreen(
                uiState = uiState,
                onSelectChild = viewModel::selectActiveChild,
                onSelectPeriod = viewModel::setReportPeriod,
                onNavigateTab = navigateToTab,
                onClearMessage = viewModel::clearMessage,
                onShowMessage = viewModel::showMessage
            )
        }

        composable(Routes.AI_RECOMMENDATIONS) {
            AiRecommendationsScreen(
                uiState = uiState,
                onSelectChild = viewModel::selectActiveChild,
                onSelectTab = viewModel::setRecommendationTab,
                onToggleSelection = viewModel::toggleRecommendationSelection,
                onQueueSingle = viewModel::queueRecommendation,
                onQueueAllSelected = viewModel::queueAllSelectedRecommendations,
                onGenerateSample = viewModel::generateSampleDiscovery,
                onNavigateTab = navigateToTab,
                onClearMessage = viewModel::clearMessage
            )
        }

        composable(Routes.NOTIFICATIONS) {
            NotificationsScreen(
                uiState = uiState,
                onSelectChild = viewModel::selectActiveChild,
                onSelectFilter = viewModel::setAlertFilter,
                onMarkAllRead = viewModel::markAllAlertsRead,
                onGrantExtension = viewModel::grantQuickExtension,
                onDismissAlert = viewModel::dismissAlert,
                onUpdateStudyTarget = viewModel::updateStudyTarget,
                onNavigateTab = navigateToTab,
                onClearMessage = viewModel::clearMessage
            )
        }

        composable(Routes.SETTINGS) {
            SettingsScreen(
                uiState = uiState,
                onSelectChild = viewModel::selectActiveChild,
                onEditChild = { child ->
                    navController.navigate("${Routes.CHILD_PROFILE_CREATION}?childId=${child.id}")
                },
                onAddChildProfile = {
                    navController.navigate(Routes.CHILD_PROFILE_CREATION)
                },
                onUpdateParentDetails = viewModel::updateParentProfileDetails,
                onToggleInstantPushSms = viewModel::toggleInstantPushSms,
                onSetWarningBuffer = viewModel::setWarningBuffer,
                onToggleNightSilentMode = viewModel::toggleNightSilentMode,
                onToggleBiometricGuard = viewModel::toggleBiometricGuard,
                onUpdateMasterPin = viewModel::updateMasterPin,
                onEraseAllData = {
                    viewModel.eraseAllData {
                        navController.navigate(Routes.WELCOME) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                },
                onSignOut = {
                    viewModel.signOut {
                        navController.navigate(Routes.WELCOME) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                },
                onNavigateTab = navigateToTab,
                onClearMessage = viewModel::clearMessage,
                onShowMessage = viewModel::showMessage
            )
        }
    }
}
