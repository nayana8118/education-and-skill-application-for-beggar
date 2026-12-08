package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.local.UserEntity
import com.example.data.local.UserRole
import com.example.ui.components.AccessibilitySheetDialog
import com.example.ui.components.ConnectivityOfflineBanner
import com.example.ui.screens.*
import com.example.ui.theme.SakshamTheme

private data class NavTabItem(
    val key: String,
    val label: String,
    val icon: ImageVector
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SakshamApp(
    viewModel: SakshamViewModel = viewModel()
) {
    val snapshot by viewModel.snapshot.collectAsStateWithLifecycle()
    val actionState by viewModel.actionState.collectAsStateWithLifecycle()
    val chatMessages by viewModel.chatMessages.collectAsStateWithLifecycle()
    val aiLoading by viewModel.aiLoading.collectAsStateWithLifecycle()
    val assessedCourses by viewModel.assessedCourses.collectAsStateWithLifecycle()
    val jobMatches by viewModel.jobMatches.collectAsStateWithLifecycle()
    val isOnline by viewModel.isDeviceOnline.collectAsStateWithLifecycle()

    var showAuthScreen by remember { mutableStateOf(false) }
    var showPublicLearningPreview by remember { mutableStateOf(false) }
    var showAccessibilityDialog by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(actionState) {
        when (val s = actionState) {
            is ActionUiState.Success -> {
                snackbarHostState.showSnackbar(s.message)
                viewModel.clearActionState()
            }
            is ActionUiState.Error -> {
                snackbarHostState.showSnackbar(s.message)
                viewModel.clearActionState()
            }
            else -> Unit
        }
    }

    SakshamTheme(
        highContrast = snapshot.prefs.highContrast,
        fontScale = snapshot.prefs.fontScale
    ) {
        if (!snapshot.isInitialized) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    CircularProgressIndicator()
                    Text("Preparing SAKSHAM AI...", style = MaterialTheme.typography.titleMedium)
                }
            }
            return@SakshamTheme
        }

        if (showAccessibilityDialog) {
            AccessibilitySheetDialog(
                prefs = snapshot.prefs,
                onFontScaleChange = viewModel::setFontScale,
                onHighContrastChange = viewModel::setHighContrast,
                onLowBandwidthChange = viewModel::setLowBandwidth,
                onOfflineModeChange = viewModel::setOfflineMode,
                onLanguageChange = viewModel::setLanguage,
                onDismiss = { showAccessibilityDialog = false }
            )
        }

        val currentUser = snapshot.currentUser

        // Unauthenticated routes: Public Landing / Public Preview / Auth
        if (currentUser == null) {
            if (showAuthScreen) {
                BackHandler { showAuthScreen = false }
                Scaffold(snackbarHost = { SnackbarHost(snackbarHostState) }) { pad ->
                    Box(Modifier.padding(pad)) {
                        AuthScreen(
                            snapshot = snapshot,
                            actionState = actionState,
                            onBackToLanding = { showAuthScreen = false },
                            onLoginWithPhone = { phone, pin ->
                                viewModel.loginWithPhone(phone, pin) { showAuthScreen = false }
                            },
                            onQuickDemoLogin = { user ->
                                viewModel.quickSignInAsSampleRole(user) { showAuthScreen = false }
                            },
                            onRegisterAdultOrStaff = { name, phone, pin, role, lang, ctrId ->
                                viewModel.registerAdultOrStaff(name, phone, pin, role, lang, ctrId) {
                                    showAuthScreen = false
                                }
                            },
                            onRegisterChildWithConsent = { gName, gPhone, gPin, rel, cName, cPin, lang, lvl, ctrId, consent ->
                                viewModel.registerChildWithConsent(
                                    gName, gPhone, gPin, rel, cName, cPin, lang, lvl, ctrId, consent
                                ) { showAuthScreen = false }
                            },
                            onLanguageChange = viewModel::setLanguage
                        )
                    }
                }
            } else if (showPublicLearningPreview) {
                BackHandler { showPublicLearningPreview = false }
                Scaffold(
                    topBar = {
                        TopAppBar(
                            title = { Text("Free Public Courses (Guest Preview)") },
                            navigationIcon = {
                                IconButton(onClick = { showPublicLearningPreview = false }, modifier = Modifier.size(48.dp)) {
                                    Icon(Icons.Filled.Home, contentDescription = "Back to landing")
                                }
                            },
                            actions = {
                                TextButton(onClick = { showAuthScreen = true }) { Text("Sign In") }
                            }
                        )
                    },
                    snackbarHost = { SnackbarHost(snackbarHostState) }
                ) { pad ->
                    CourseCatalogAndPlayer(
                        courses = snapshot.courses.filter { it.audience == "ADULT" },
                        allLessons = snapshot.lessons,
                        completedLessonIds = emptySet(),
                        language = snapshot.prefs.language,
                        voiceAssistant = viewModel.voiceAssistant,
                        isChild = false,
                        onToggleOfflineDownload = viewModel::toggleOfflineDownload,
                        onCompleteLesson = { _, _ -> showAuthScreen = true },
                        modifier = Modifier.padding(pad)
                    )
                }
            } else {
                Scaffold(
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    contentWindowInsets = WindowInsets.safeDrawing
                ) { pad ->
                    PublicLandingScreen(
                        snapshot = snapshot,
                        onLanguageChange = viewModel::setLanguage,
                        onOpenAccessibility = { showAccessibilityDialog = true },
                        onNavigateToLogin = { showAuthScreen = true },
                        onStartLearningPublic = { showPublicLearningPreview = true },
                        modifier = Modifier.padding(pad)
                    )
                }
            }
            return@SakshamTheme
        }

        // Authenticated Role-Based Shell
        val role = UserRole.entries.firstOrNull { it.name == currentUser.role } ?: UserRole.ADULT_LEARNER
        val tabs = remember(role) { tabsForRole(role) }
        var activeTabKey by remember(currentUser.id) { mutableStateOf(tabs.first().key) }

        if (activeTabKey != tabs.first().key) {
            BackHandler { activeTabKey = tabs.first().key }
        }

        val notifications by viewModel.observeNotificationsForCurrentUser(currentUser.id)
            .collectAsStateWithLifecycle(initialValue = emptyList())

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useNavRail = maxWidth >= 720.dp

            Scaffold(
                snackbarHost = { SnackbarHost(snackbarHostState) },
                topBar = {
                    TopAppBar(
                        title = {
                            Column {
                                Text("SAKSHAM AI", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text("${currentUser.fullName} • ${role.displayTitle}", style = MaterialTheme.typography.labelMedium, maxLines = 1)
                            }
                        },
                        actions = {
                            IconButton(
                                onClick = { showAccessibilityDialog = true },
                                modifier = Modifier.size(48.dp).testTag("toolbar_accessibility_btn")
                            ) {
                                Icon(Icons.Filled.AccessibilityNew, contentDescription = "Language and accessibility")
                            }
                            IconButton(
                                onClick = {
                                    viewModel.logout()
                                    showAuthScreen = false
                                    showPublicLearningPreview = false
                                },
                                modifier = Modifier.size(48.dp).testTag("logout_button")
                            ) {
                                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = "Sign out")
                            }
                        }
                    )
                },
                bottomBar = {
                    if (!useNavRail) {
                        NavigationBar {
                            tabs.forEach { tab ->
                                NavigationBarItem(
                                    selected = activeTabKey == tab.key,
                                    onClick = { activeTabKey = tab.key },
                                    icon = { Icon(tab.icon, contentDescription = tab.label) },
                                    label = { Text(tab.label, maxLines = 1) },
                                    modifier = Modifier.testTag("nav_${tab.key}")
                                )
                            }
                        }
                    }
                }
            ) { padding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                ) {
                    if (useNavRail) {
                        NavigationRail {
                            tabs.forEach { tab ->
                                NavigationRailItem(
                                    selected = activeTabKey == tab.key,
                                    onClick = { activeTabKey = tab.key },
                                    icon = { Icon(tab.icon, contentDescription = tab.label) },
                                    label = { Text(tab.label) }
                                )
                            }
                        }
                    }

                    Column(modifier = Modifier.weight(1f).fillMaxHeight()) {
                        ConnectivityOfflineBanner(
                            isOnline = isOnline,
                            offlineModeEnabled = snapshot.prefs.offlineModeEnabled,
                            pendingSyncCount = snapshot.pendingSyncCount,
                            onSyncNow = viewModel::syncOfflineQueue,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                        )

                        RoleScreenContent(
                            role = role,
                            currentUser = currentUser,
                            activeTabKey = activeTabKey,
                            snapshot = snapshot,
                            notifications = notifications,
                            chatMessages = chatMessages,
                            aiLoading = aiLoading,
                            assessedCourses = assessedCourses,
                            jobMatches = jobMatches,
                            isOnline = isOnline,
                            viewModel = viewModel,
                            onSwitchTab = { activeTabKey = it }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RoleScreenContent(
    role: UserRole,
    currentUser: UserEntity,
    activeTabKey: String,
    snapshot: SakshamDashboardSnapshot,
    notifications: List<com.example.data.local.NotificationEntity>,
    chatMessages: List<ChatTurn>,
    aiLoading: Boolean,
    assessedCourses: List<com.example.data.local.CourseEntity>,
    jobMatches: List<com.example.ai.JobMatchRecommendation>,
    isOnline: Boolean,
    viewModel: SakshamViewModel,
    onSwitchTab: (String) -> Unit
) {
    val completedIds = remember(snapshot.lessonProgress, currentUser.id) {
        snapshot.lessonProgress.filter { it.learnerUserId == currentUser.id && it.isCompleted }
            .map { it.lessonId }
            .toSet()
    }

    when (role) {
        UserRole.ADULT_LEARNER -> when (activeTabKey) {
            "home" -> AdultLearnerHomeTab(
                snapshot = snapshot,
                voiceAssistant = viewModel.voiceAssistant,
                onOpenTab = onSwitchTab,
                onSyncOffline = viewModel::syncOfflineQueue
            )
            "learn" -> CourseCatalogAndPlayer(
                courses = snapshot.courses.filter { it.audience == "ADULT" },
                allLessons = snapshot.lessons,
                completedLessonIds = completedIds,
                language = snapshot.prefs.language,
                voiceAssistant = viewModel.voiceAssistant,
                isChild = false,
                onToggleOfflineDownload = viewModel::toggleOfflineDownload,
                onCompleteLesson = viewModel::completeLesson
            )
            "ai" -> AiTeacherScreen(
                isChild = false,
                childLevelLabel = "Adult",
                language = snapshot.prefs.language,
                isOnline = isOnline,
                offlineModeEnabled = snapshot.prefs.offlineModeEnabled,
                firebaseNotice = viewModel.aiRepository.requiresFirebaseNotice,
                messages = chatMessages,
                isLoading = aiLoading,
                voiceAssistant = viewModel.voiceAssistant,
                onLanguageChange = viewModel::setLanguage,
                onSendQuestion = { viewModel.askAiTutor(it, isChild = false) },
                onClearConversation = viewModel::clearAiConversation
            )
            "skills" -> AdultSkillAssessmentScreen(
                snapshot = snapshot,
                recommendedCourses = assessedCourses,
                onSubmitAssessment = viewModel::submitSkillAssessment
            )
            "jobs" -> AdultEmploymentScreen(
                snapshot = snapshot,
                jobMatches = jobMatches,
                onRefreshMatches = viewModel::refreshJobRecommendations,
                onApplyJob = viewModel::applyForJob
            )
            else -> AdultLearnerHomeTab(snapshot, viewModel.voiceAssistant, onSwitchTab, viewModel::syncOfflineQueue)
        }

        UserRole.CHILD_LEARNER -> when (activeTabKey) {
            "courses" -> CourseCatalogAndPlayer(
                courses = snapshot.courses.filter { it.audience == "CHILD" },
                allLessons = snapshot.lessons,
                completedLessonIds = completedIds,
                language = snapshot.prefs.language,
                voiceAssistant = viewModel.voiceAssistant,
                isChild = true,
                onToggleOfflineDownload = viewModel::toggleOfflineDownload,
                onCompleteLesson = viewModel::completeLesson
            )
            "ai" -> AiTeacherScreen(
                isChild = true,
                childLevelLabel = snapshot.currentLearnerProfile?.learningLevel ?: "BEGINNER",
                language = snapshot.prefs.language,
                isOnline = isOnline,
                offlineModeEnabled = snapshot.prefs.offlineModeEnabled,
                firebaseNotice = viewModel.aiRepository.requiresFirebaseNotice,
                messages = chatMessages,
                isLoading = aiLoading,
                voiceAssistant = viewModel.voiceAssistant,
                onLanguageChange = viewModel::setLanguage,
                onSendQuestion = { viewModel.askAiTutor(it, isChild = true) },
                onClearConversation = viewModel::clearAiConversation
            )
            else -> ChildLearnerHomeAndModules(
                tabKey = activeTabKey,
                snapshot = snapshot,
                voiceAssistant = viewModel.voiceAssistant,
                onSelectCourseTab = onSwitchTab
            )
        }

        UserRole.PARENT_GUARDIAN -> GuardianPortalScreen(
            tabKey = activeTabKey,
            snapshot = snapshot,
            notifications = notifications,
            onToggleConsent = viewModel::updateGuardianConsent,
            onUpdateNotificationPrefs = viewModel::updateNotificationPrefs,
            onMarkNotificationRead = viewModel::markNotificationRead
        )

        UserRole.VOLUNTEER -> VolunteerAndNgoDashboard(
            tabKey = activeTabKey,
            snapshot = snapshot,
            onMarkAttendance = viewModel::markAttendance,
            onAddReferral = viewModel::addReferral
        )

        UserRole.TEACHER, UserRole.SKILL_TRAINER, UserRole.CENTER_MANAGER -> TeacherTrainerAndCenterDashboard(
            tabKey = activeTabKey,
            snapshot = snapshot,
            onMarkAttendance = viewModel::markAttendance,
            onAssignCourse = viewModel::assignCourse,
            onVerifyPractical = viewModel::submitPracticalVerification
        )

        UserRole.SUPER_ADMIN -> SuperAdminDashboard(
            tabKey = activeTabKey,
            snapshot = snapshot,
            onUpdateUserRole = viewModel::updateUserRole,
            onVerifyEmployer = viewModel::verifyEmployer,
            onReviewSafeguarding = viewModel::reviewSafeguardingReport,
            onRegisterCenter = viewModel::registerCenter,
            onCreateCourse = viewModel::createCourse
        )
    }
}

private fun tabsForRole(role: UserRole): List<NavTabItem> = when (role) {
    UserRole.ADULT_LEARNER -> listOf(
        NavTabItem("home", "Home", Icons.Filled.Dashboard),
        NavTabItem("learn", "Learn", Icons.Filled.MenuBook),
        NavTabItem("ai", "AI Teacher", Icons.Filled.Psychology),
        NavTabItem("skills", "Skills", Icons.Filled.Build),
        NavTabItem("jobs", "Jobs", Icons.Filled.Work)
    )
    UserRole.CHILD_LEARNER -> listOf(
        NavTabItem("home", "My Learning", Icons.Filled.AutoStories),
        NavTabItem("courses", "Lessons", Icons.Filled.MenuBook),
        NavTabItem("ai", "AI Teacher", Icons.Filled.Face),
        NavTabItem("draw", "Draw", Icons.Filled.Brush),
        NavTabItem("progress", "Stars", Icons.Filled.Star)
    )
    UserRole.PARENT_GUARDIAN -> listOf(
        NavTabItem("children", "My Children", Icons.Filled.FamilyRestroom),
        NavTabItem("consent", "Consent", Icons.Filled.VerifiedUser),
        NavTabItem("notifications", "Alerts", Icons.Filled.Notifications)
    )
    UserRole.VOLUNTEER -> listOf(
        NavTabItem("dashboard", "Dashboard", Icons.Filled.Dashboard),
        NavTabItem("learners", "Learners", Icons.Filled.Groups),
        NavTabItem("attendance", "Attendance", Icons.Filled.FactCheck),
        NavTabItem("activities", "Referrals", Icons.Filled.VolunteerActivism)
    )
    UserRole.TEACHER, UserRole.SKILL_TRAINER, UserRole.CENTER_MANAGER -> listOf(
        NavTabItem("dashboard", "Center", Icons.Filled.Apartment),
        NavTabItem("learners", "Learners", Icons.Filled.Groups),
        NavTabItem("assessments", "Assessments", Icons.Filled.AssignmentTurnedIn)
    )
    UserRole.SUPER_ADMIN -> listOf(
        NavTabItem("overview", "Analytics", Icons.Filled.Analytics),
        NavTabItem("users", "Users", Icons.Filled.ManageAccounts),
        NavTabItem("centers", "Centers", Icons.Filled.Apartment),
        NavTabItem("employers", "Employers", Icons.Filled.Business),
        NavTabItem("safeguarding", "Safety", Icons.Filled.Security)
    )
}
