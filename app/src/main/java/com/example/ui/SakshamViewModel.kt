package com.example.ui

import android.app.Application
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.AiRepository
import com.example.ai.JobMatchRecommendation
import com.example.ai.SampleAiRepository
import com.example.ai.SkillAssessmentAnswers
import com.example.ai.VoiceAssistant
import com.example.core.i18n.AppLanguage
import com.example.data.SakshamRepository
import com.example.data.local.*
import com.example.data.preferences.AppPreferencesState
import com.example.data.preferences.UserPreferencesRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class ChatTurn(
    val id: String,
    val fromUser: Boolean,
    val text: String,
    val isSafeguardingNotice: Boolean = false,
    val recommendedCourseId: String? = null
)

sealed interface ActionUiState {
    data object Idle : ActionUiState
    data object Loading : ActionUiState
    data class Success(val message: String) : ActionUiState
    data class Error(val message: String) : ActionUiState
}

data class SakshamDashboardSnapshot(
    val isInitialized: Boolean = false,
    val prefs: AppPreferencesState = AppPreferencesState(),
    val currentUser: UserEntity? = null,
    val currentLearnerProfile: LearnerProfileEntity? = null,
    val allUsers: List<UserEntity> = emptyList(),
    val allProfiles: List<LearnerProfileEntity> = emptyList(),
    val guardians: List<GuardianEntity> = emptyList(),
    val guardianLinks: List<GuardianLearnerLinkEntity> = emptyList(),
    val consents: List<ConsentRecordEntity> = emptyList(),
    val centers: List<CenterEntity> = emptyList(),
    val courses: List<CourseEntity> = emptyList(),
    val lessons: List<LessonEntity> = emptyList(),
    val enrollments: List<LearningEnrollmentEntity> = emptyList(),
    val lessonProgress: List<LessonProgressEntity> = emptyList(),
    val pendingSyncCount: Int = 0,
    val assessments: List<AssessmentEntity> = emptyList(),
    val assessmentResults: List<AssessmentResultEntity> = emptyList(),
    val attendance: List<AttendanceEntity> = emptyList(),
    val trainers: List<TrainerEntity> = emptyList(),
    val practicalAssessments: List<PracticalAssessmentEntity> = emptyList(),
    val employers: List<EmployerEntity> = emptyList(),
    val jobs: List<JobOpportunityEntity> = emptyList(),
    val jobApplications: List<JobApplicationEntity> = emptyList(),
    val ngos: List<NgoEntity> = emptyList(),
    val volunteers: List<VolunteerEntity> = emptyList(),
    val referrals: List<ReferralEntity> = emptyList(),
    val notifications: List<NotificationEntity> = emptyList(),
    val safeguardingReports: List<SafeguardingReportEntity> = emptyList(),
    val auditLogs: List<AuditLogEntity> = emptyList()
)

class SakshamViewModel(application: Application) : AndroidViewModel(application) {
    private val db = SakshamDatabase.getInstance(application)
    private val dao = db.sakshamDao()
    val repository = SakshamRepository(dao)
    private val prefsRepo = UserPreferencesRepository(application)
    val aiRepository: AiRepository = SampleAiRepository()
    val voiceAssistant = VoiceAssistant(application)

    private val _actionState = MutableStateFlow<ActionUiState>(ActionUiState.Idle)
    val actionState: StateFlow<ActionUiState> = _actionState.asStateFlow()

    private val _chatMessages = MutableStateFlow<List<ChatTurn>>(emptyList())
    val chatMessages: StateFlow<List<ChatTurn>> = _chatMessages.asStateFlow()

    private val _aiLoading = MutableStateFlow(false)
    val aiLoading: StateFlow<Boolean> = _aiLoading.asStateFlow()

    private val _assessedCourses = MutableStateFlow<List<CourseEntity>>(emptyList())
    val assessedCourses: StateFlow<List<CourseEntity>> = _assessedCourses.asStateFlow()

    private val _jobMatches = MutableStateFlow<List<JobMatchRecommendation>>(emptyList())
    val jobMatches: StateFlow<List<JobMatchRecommendation>> = _jobMatches.asStateFlow()

    private val _isDeviceOnline = MutableStateFlow(checkNetworkOnline())
    val isDeviceOnline: StateFlow<Boolean> = _isDeviceOnline.asStateFlow()

    private val _initialized = MutableStateFlow(false)

    init {
        viewModelScope.launch {
            SampleDataSeeder.seedIfEmpty(dao)
            _initialized.value = true
        }
    }

    private fun checkNetworkOnline(): Boolean {
        val cm = getApplication<Application>().getSystemService(ConnectivityManager::class.java) ?: return false
        val active = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(active) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    fun refreshConnectivity() {
        _isDeviceOnline.value = checkNetworkOnline()
    }

    private val baseFlowA = combine(
        _initialized,
        prefsRepo.preferencesFlow,
        repository.allUsers,
        repository.allLearnerProfiles,
        repository.allCenters
    ) { init, prefs, users, profiles, centers ->
        Tuple5(init, prefs, users, profiles, centers)
    }

    private val baseFlowB = combine(
        repository.allCourses,
        repository.allLessons,
        repository.allEnrollments,
        repository.allLessonProgress,
        repository.pendingSyncProgress
    ) { courses, lessons, enrollments, progress, pending ->
        Tuple5(courses, lessons, enrollments, progress, pending)
    }

    private val baseFlowC = combine(
        repository.allGuardians,
        repository.allGuardianLinks,
        repository.allConsents,
        repository.allAttendance,
        repository.allTrainers
    ) { guardians, links, consents, attendance, trainers ->
        Tuple5(guardians, links, consents, attendance, trainers)
    }

    private val baseFlowD = combine(
        repository.allPracticalAssessments,
        repository.allEmployers,
        repository.activeJobs,
        repository.allJobApplications,
        repository.allNgos
    ) { practicals, employers, jobs, apps, ngos ->
        Tuple5(practicals, employers, jobs, apps, ngos)
    }

    private val baseFlowE = combine(
        repository.allVolunteers,
        repository.allReferrals,
        repository.allSafeguardingReports,
        repository.allAuditLogs,
        repository.allAssessmentResults
    ) { volunteers, referrals, reports, audits, results ->
        Tuple5(volunteers, referrals, reports, audits, results)
    }

    val snapshot: StateFlow<SakshamDashboardSnapshot> = combine(
        baseFlowA,
        baseFlowB,
        baseFlowC,
        baseFlowD,
        baseFlowE
    ) { a, b, c, d, e ->
        val activeUser = a.v3.firstOrNull { it.id == a.v2.activeUserId }
        val activeProfile = if (activeUser != null) a.v4.firstOrNull { it.userId == activeUser.id } else null
        SakshamDashboardSnapshot(
            isInitialized = a.v1,
            prefs = a.v2,
            currentUser = activeUser,
            currentLearnerProfile = activeProfile,
            allUsers = a.v3,
            allProfiles = a.v4,
            centers = a.v5,
            courses = b.v1,
            lessons = b.v2,
            enrollments = b.v3,
            lessonProgress = b.v4,
            pendingSyncCount = b.v5.size,
            guardians = c.v1,
            guardianLinks = c.v2,
            consents = c.v3,
            attendance = c.v4,
            trainers = c.v5,
            practicalAssessments = d.v1,
            employers = d.v2,
            jobs = d.v3,
            jobApplications = d.v4,
            ngos = d.v5,
            volunteers = e.v1,
            referrals = e.v2,
            safeguardingReports = e.v3,
            auditLogs = e.v4,
            assessmentResults = e.v5
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = SakshamDashboardSnapshot()
    )

    fun observeNotificationsForCurrentUser(userId: String): Flow<List<NotificationEntity>> =
        repository.observeNotifications(userId)

    fun clearActionState() {
        _actionState.value = ActionUiState.Idle
    }

    // Language & Accessibility
    fun setLanguage(lang: AppLanguage) {
        viewModelScope.launch { prefsRepo.setLanguage(lang) }
    }

    fun setFontScale(scale: Float) {
        viewModelScope.launch { prefsRepo.setFontScale(scale) }
    }

    fun setHighContrast(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setHighContrast(enabled) }
    }

    fun setLowBandwidth(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setLowBandwidthMode(enabled) }
    }

    fun setOfflineMode(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setOfflineModeEnabled(enabled) }
    }

    fun updateNotificationPrefs(lessons: Boolean, schedules: Boolean, guardian: Boolean, volunteer: Boolean) {
        viewModelScope.launch {
            prefsRepo.updateNotificationPrefs(lessons, schedules, guardian, volunteer)
            _actionState.value = ActionUiState.Success("Notification preferences saved.")
        }
    }

    // Authentication & Registration
    fun loginWithPhone(phone: String, passcode: String, onSuccess: (UserEntity) -> Unit) {
        viewModelScope.launch {
            _actionState.value = ActionUiState.Loading
            repository.authenticateByPhone(phone, passcode)
                .onSuccess { user ->
                    prefsRepo.setActiveUser(user.id)
                    prefsRepo.setLanguage(AppLanguage.fromCode(user.preferredLanguage))
                    _chatMessages.value = emptyList()
                    _actionState.value = ActionUiState.Success("Signed in as ${user.fullName}")
                    onSuccess(user)
                }
                .onFailure {
                    _actionState.value = ActionUiState.Error(it.message ?: "Login failed.")
                }
        }
    }

    fun quickSignInAsSampleRole(user: UserEntity, onSuccess: (UserEntity) -> Unit) {
        viewModelScope.launch {
            prefsRepo.setActiveUser(user.id)
            prefsRepo.setLanguage(AppLanguage.fromCode(user.preferredLanguage))
            _chatMessages.value = emptyList()
            _actionState.value = ActionUiState.Success("Signed in as ${user.fullName}")
            onSuccess(user)
        }
    }

    fun registerAdultOrStaff(
        fullName: String,
        phone: String,
        passcode: String,
        role: UserRole,
        language: AppLanguage,
        centerId: String?,
        onSuccess: (UserEntity) -> Unit
    ) {
        viewModelScope.launch {
            _actionState.value = ActionUiState.Loading
            repository.registerAdultOrStaffUser(fullName, phone, passcode, role, language.code, centerId)
                .onSuccess { user ->
                    prefsRepo.setActiveUser(user.id)
                    prefsRepo.setLanguage(language)
                    _actionState.value = ActionUiState.Success("Account created for ${user.fullName}")
                    onSuccess(user)
                }
                .onFailure {
                    _actionState.value = ActionUiState.Error(it.message ?: "Registration failed.")
                }
        }
    }

    fun registerChildWithConsent(
        guardianName: String,
        guardianPhone: String,
        guardianPasscode: String,
        relationship: String,
        childName: String,
        childPasscode: String,
        language: AppLanguage,
        level: LearningLevel,
        centerId: String?,
        consentGranted: Boolean,
        onSuccess: (UserEntity) -> Unit
    ) {
        viewModelScope.launch {
            _actionState.value = ActionUiState.Loading
            repository.registerChildWithGuardianConsent(
                guardianName, guardianPhone, guardianPasscode, relationship,
                childName, childPasscode, language.code, level, centerId, consentGranted
            ).onSuccess { (_, child) ->
                prefsRepo.setActiveUser(child.id)
                prefsRepo.setLanguage(language)
                _actionState.value = ActionUiState.Success("Child learner registered with verified Guardian Consent.")
                onSuccess(child)
            }.onFailure {
                _actionState.value = ActionUiState.Error(it.message ?: "Child registration requires guardian consent.")
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            voiceAssistant.stopSpeaking()
            _chatMessages.value = emptyList()
            prefsRepo.setActiveUser(null)
        }
    }

    // AI Tutor
    fun askAiTutor(question: String, isChild: Boolean) {
        val clean = question.trim()
        if (clean.isEmpty()) return
        val state = snapshot.value
        val lang = state.prefs.language
        val userId = state.currentUser?.id ?: "public-guest"
        val childLevel = LearningLevel.entries.firstOrNull {
            it.name == state.currentLearnerProfile?.learningLevel
        } ?: LearningLevel.BEGINNER

        val userTurn = ChatTurn("u-${System.currentTimeMillis()}", true, clean)
        _chatMessages.value = _chatMessages.value + userTurn

        viewModelScope.launch {
            _aiLoading.value = true
            val reply = if (isChild) {
                aiRepository.askKidsTutor(clean, lang, childLevel)
            } else {
                aiRepository.askAdultTutor(clean, lang, state.courses.filter { it.audience == "ADULT" })
            }
            val botTurn = ChatTurn(
                id = "a-${System.currentTimeMillis()}",
                fromUser = false,
                text = reply.text,
                isSafeguardingNotice = reply.safeguardingEscalated,
                recommendedCourseId = reply.recommendedCourseId
            )
            _chatMessages.value = _chatMessages.value + botTurn
            _aiLoading.value = false
            voiceAssistant.speak(reply.text, lang)

            if (state.currentUser != null) {
                repository.logAiMetadata(
                    userId = userId,
                    tutorType = if (isChild) "KIDS_TUTOR" else "ADULT_TUTOR",
                    languageCode = lang.code,
                    topicSummary = if (isChild) "Kids safe study session" else clean.take(40),
                    messageCount = _chatMessages.value.size,
                    safeguardingFlagged = reply.safeguardingEscalated
                )
            }
        }
    }

    fun clearAiConversation() {
        voiceAssistant.stopSpeaking()
        _chatMessages.value = emptyList()
    }

    // Learning, Offline, Skill Assessment, Employment
    fun completeLesson(lesson: LessonEntity, quizScore: Int) {
        val user = snapshot.value.currentUser ?: return
        val offline = snapshot.value.prefs.offlineModeEnabled || !isDeviceOnline.value
        viewModelScope.launch {
            repository.completeLesson(user.id, lesson, quizScore, offline)
            _actionState.value = ActionUiState.Success(
                if (offline) "Lesson saved offline! Will sync automatically when online."
                else "Lesson completed! +25 learning points."
            )
        }
    }

    fun toggleOfflineDownload(course: CourseEntity) {
        viewModelScope.launch {
            val next = !course.isDownloadedOffline
            repository.setCourseOfflineDownloaded(course.id, next)
            _actionState.value = ActionUiState.Success(
                if (next) "Downloaded '${course.titleEn}' for offline learning."
                else "Removed offline download for '${course.titleEn}'."
            )
        }
    }

    fun syncOfflineQueue() {
        viewModelScope.launch {
            repository.syncPendingOfflineProgress()
            _actionState.value = ActionUiState.Success("Offline learning progress synchronized.")
        }
    }

    fun submitSkillAssessment(answers: SkillAssessmentAnswers) {
        val user = snapshot.value.currentUser ?: return
        if (user.role == UserRole.CHILD_LEARNER.name) return
        viewModelScope.launch {
            repository.updateAdultPreferences(
                userId = user.id,
                preferredWork = answers.desiredWork,
                indoorOutdoor = answers.environmentPreference,
                hours = answers.dailyHours,
                experience = if (answers.workedBefore) "Prior work experience (${answers.accessibilityNote})" else "First-time learner (${answers.accessibilityNote})"
            )
            val recs = aiRepository.recommendCoursesFromAssessment(
                answers,
                snapshot.value.courses.filter { it.audience == "ADULT" }
            )
            _assessedCourses.value = recs
            _actionState.value = ActionUiState.Success("Skill recommendations updated for your goals.")
        }
    }

    fun refreshJobRecommendations() {
        val user = snapshot.value.currentUser ?: return
        if (user.role == UserRole.CHILD_LEARNER.name) return
        val profile = snapshot.value.currentLearnerProfile
        val completedIds = snapshot.value.lessonProgress
            .filter { it.learnerUserId == user.id && it.isCompleted }
            .map { it.courseId }
            .toSet()
        val completedTitles = snapshot.value.courses.filter { it.id in completedIds }.map { it.titleEn }
        viewModelScope.launch {
            _jobMatches.value = aiRepository.recommendJobsForAdult(
                preferredWorkType = profile?.preferredWorkType.orEmpty(),
                completedCourseTitles = completedTitles,
                jobs = snapshot.value.jobs
            )
        }
    }

    fun applyForJob(job: JobOpportunityEntity) {
        val user = snapshot.value.currentUser ?: return
        viewModelScope.launch {
            repository.applyForJob(user, job)
                .onSuccess { _actionState.value = ActionUiState.Success("Applied to ${job.title}") }
                .onFailure { _actionState.value = ActionUiState.Error(it.message ?: "Restricted") }
        }
    }

    // Guardian & Staff & Admin actions
    fun updateGuardianConsent(record: ConsentRecordEntity, grant: Boolean, deletionRequest: Boolean = false) {
        viewModelScope.launch {
            repository.toggleConsent(record, grant, deletionRequest)
            _actionState.value = ActionUiState.Success(
                if (deletionRequest) "Consent withdrawn and data deletion request logged."
                else if (grant) "Guardian consent active."
                else "Guardian consent paused."
            )
        }
    }

    fun markAttendance(centerId: String, learnerUserId: String, status: String, notes: String) {
        val actor = snapshot.value.currentUser ?: return
        viewModelScope.launch {
            repository.recordAttendance(centerId, learnerUserId, actor.id, status, notes)
            _actionState.value = ActionUiState.Success("Attendance marked ($status).")
        }
    }

    fun assignCourse(learnerUserId: String, courseId: String) {
        val actor = snapshot.value.currentUser ?: return
        viewModelScope.launch {
            repository.assignCourseToLearner(actor, learnerUserId, courseId)
            _actionState.value = ActionUiState.Success("Course assigned to learner.")
        }
    }

    fun submitPracticalVerification(learnerUserId: String, courseId: String, skillArea: String, status: String, feedback: String) {
        val actor = snapshot.value.currentUser ?: return
        viewModelScope.launch {
            repository.recordPracticalAssessment(actor, learnerUserId, courseId, skillArea, status, feedback)
                .onSuccess { _actionState.value = ActionUiState.Success("Practical competency saved: $status") }
                .onFailure { _actionState.value = ActionUiState.Error(it.message ?: "Unauthorized") }
        }
    }

    fun addReferral(centerId: String, learnerUserId: String, type: String, notes: String) {
        val actor = snapshot.value.currentUser ?: return
        viewModelScope.launch {
            repository.createReferral(centerId, learnerUserId, actor.id, type, notes)
            _actionState.value = ActionUiState.Success("Support referral logged.")
        }
    }

    fun reviewSafeguardingReport(report: SafeguardingReportEntity, status: String, notes: String) {
        val actor = snapshot.value.currentUser ?: return
        viewModelScope.launch {
            repository.updateSafeguardingReport(report, status, notes, actor)
            _actionState.value = ActionUiState.Success("Safeguarding report updated: $status")
        }
    }

    fun updateUserRole(target: UserEntity, role: UserRole, active: Boolean) {
        val actor = snapshot.value.currentUser ?: return
        viewModelScope.launch {
            repository.updateUserRoleAndActive(actor, target, role, active)
            _actionState.value = ActionUiState.Success("Updated ${target.fullName} to ${role.displayTitle}")
        }
    }

    fun verifyEmployer(employer: EmployerEntity, status: String) {
        val actor = snapshot.value.currentUser ?: return
        viewModelScope.launch {
            repository.verifyEmployer(actor, employer, status)
            _actionState.value = ActionUiState.Success("${employer.organizationName} -> $status")
        }
    }

    fun registerCenter(name: String, city: String, district: String, state: String, address: String, capacity: Int) {
        val actor = snapshot.value.currentUser ?: return
        viewModelScope.launch {
            repository.registerCenter(name, city, district, state, address, capacity, actor.id)
            _actionState.value = ActionUiState.Success("Registered center: $name")
        }
    }

    fun createCourse(titleEn: String, titleHi: String, titleGu: String, audience: String, category: String, duration: Int) {
        val actor = snapshot.value.currentUser ?: return
        viewModelScope.launch {
            repository.addCourse(
                CourseEntity(
                    id = "crs-${System.currentTimeMillis()}",
                    titleEn = titleEn,
                    titleHi = titleHi.ifBlank { titleEn },
                    titleGu = titleGu.ifBlank { titleEn },
                    descriptionEn = "Added by ${actor.fullName}",
                    descriptionHi = "प्रशिक्षक द्वारा जोड़ा गया पाठ्यक्रम",
                    descriptionGu = "ટ્રેનર દ્વારા ઉમેરેલ અભ્યાસક્રમ",
                    learningObjectives = "Master foundational and practical exercises.",
                    audience = audience,
                    category = category,
                    durationHours = duration,
                    isVocational = category == CourseCategory.VOCATIONAL.name,
                    requiresPracticalVerification = category == CourseCategory.VOCATIONAL.name,
                    isSampleData = false
                ),
                actor
            )
            _actionState.value = ActionUiState.Success("Created course: $titleEn")
        }
    }

    fun markNotificationRead(id: String) {
        viewModelScope.launch { repository.markNotificationRead(id) }
    }

    override fun onCleared() {
        super.onCleared()
        voiceAssistant.release()
    }
}

private data class Tuple5<A, B, C, D, E>(val v1: A, val v2: B, val v3: C, val v4: D, val v5: E)
