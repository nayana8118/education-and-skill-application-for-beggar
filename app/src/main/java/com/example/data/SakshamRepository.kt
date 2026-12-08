package com.example.data

import com.example.data.local.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID

class SakshamRepository(private val dao: SakshamDao) {

    // Streams
    val allUsers: Flow<List<UserEntity>> = dao.observeAllUsers()
    val allLearnerProfiles: Flow<List<LearnerProfileEntity>> = dao.observeAllLearnerProfiles()
    val allGuardians: Flow<List<GuardianEntity>> = dao.observeAllGuardians()
    val allGuardianLinks: Flow<List<GuardianLearnerLinkEntity>> = dao.observeAllGuardianLinks()
    val allConsents: Flow<List<ConsentRecordEntity>> = dao.observeAllConsents()
    val allCenters: Flow<List<CenterEntity>> = dao.observeCenters()
    val allCourses: Flow<List<CourseEntity>> = dao.observeAllCourses()
    val allLessons: Flow<List<LessonEntity>> = dao.observeAllLessons()
    val allEnrollments: Flow<List<LearningEnrollmentEntity>> = dao.observeAllEnrollments()
    val allLessonProgress: Flow<List<LessonProgressEntity>> = dao.observeAllLessonProgress()
    val pendingSyncProgress: Flow<List<LessonProgressEntity>> = dao.observePendingSyncProgress()
    val allAssessments: Flow<List<AssessmentEntity>> = dao.observeAllAssessments()
    val allAssessmentResults: Flow<List<AssessmentResultEntity>> = dao.observeAllAssessmentResults()
    val allAttendance: Flow<List<AttendanceEntity>> = dao.observeAllAttendance()
    val allTrainers: Flow<List<TrainerEntity>> = dao.observeAllTrainers()
    val allPracticalAssessments: Flow<List<PracticalAssessmentEntity>> = dao.observeAllPracticalAssessments()
    val allEmployers: Flow<List<EmployerEntity>> = dao.observeAllEmployers()
    val activeJobs: Flow<List<JobOpportunityEntity>> = dao.observeActiveJobs()
    val allJobApplications: Flow<List<JobApplicationEntity>> = dao.observeAllJobApplications()
    val allNgos: Flow<List<NgoEntity>> = dao.observeAllNgos()
    val allVolunteers: Flow<List<VolunteerEntity>> = dao.observeAllVolunteers()
    val allReferrals: Flow<List<ReferralEntity>> = dao.observeAllReferrals()
    val allSafeguardingReports: Flow<List<SafeguardingReportEntity>> = dao.observeAllSafeguardingReports()
    val allAuditLogs: Flow<List<AuditLogEntity>> = dao.observeAuditLogs()

    fun observeUser(userId: String): Flow<UserEntity?> = dao.observeUserById(userId)
    fun observeLearnerProfile(userId: String): Flow<LearnerProfileEntity?> = dao.observeLearnerProfile(userId)
    fun observeLessonsByCourse(courseId: String): Flow<List<LessonEntity>> = dao.observeLessonsByCourse(courseId)
    fun observeNotifications(userId: String): Flow<List<NotificationEntity>> = dao.observeNotificationsForUser(userId)
    fun observeAiConversations(userId: String): Flow<List<AiConversationEntity>> = dao.observeAiConversations(userId)

    /**
     * Role-enforced course filtering: children NEVER receive adult vocational or financial courses.
     */
    fun observePermittedCoursesForRole(role: UserRole): Flow<List<CourseEntity>> =
        dao.observeAllCourses().map { courses ->
            when (role) {
                UserRole.CHILD_LEARNER -> courses.filter { it.audience == "CHILD" }
                UserRole.ADULT_LEARNER -> courses.filter { it.audience == "ADULT" }
                else -> courses
            }
        }

    suspend fun authenticateByPhone(phone: String, passcode: String): Result<UserEntity> {
        val cleanPhone = phone.trim()
        if (cleanPhone.length < 8) return Result.failure(IllegalArgumentException("Enter a valid phone number."))
        val user = dao.getUserByPhone(cleanPhone)
            ?: return Result.failure(IllegalArgumentException("No account found for $cleanPhone."))
        if (!user.isActive) return Result.failure(IllegalStateException("Account is currently inactive."))
        if (user.passcode != passcode.trim()) return Result.failure(IllegalArgumentException("Incorrect passcode."))
        return Result.success(user)
    }

    suspend fun registerAdultOrStaffUser(
        fullName: String,
        phone: String,
        passcode: String,
        role: UserRole,
        preferredLanguage: String,
        centerId: String?
    ): Result<UserEntity> {
        if (role == UserRole.CHILD_LEARNER) {
            return Result.failure(SecurityException("Children cannot register unrestricted independent accounts. A Parent or Guardian must register and grant consent."))
        }
        if (fullName.isBlank() || phone.trim().length < 8 || passcode.trim().length < 4) {
            return Result.failure(IllegalArgumentException("Provide full name, valid phone, and 4+ digit passcode."))
        }
        val existing = dao.getUserByPhone(phone.trim())
        if (existing != null) {
            return Result.failure(IllegalArgumentException("Phone number already registered."))
        }
        val userId = "usr-${UUID.randomUUID().toString().take(8)}"
        val user = UserEntity(
            id = userId,
            fullName = fullName.trim(),
            phone = phone.trim(),
            passcode = passcode.trim(),
            role = role.name,
            preferredLanguage = preferredLanguage,
            centerId = centerId,
            isSampleData = false
        )
        dao.insertUser(user)
        if (role == UserRole.ADULT_LEARNER) {
            dao.insertLearnerProfile(
                LearnerProfileEntity(
                    id = "lp-${UUID.randomUUID().toString().take(8)}",
                    userId = userId,
                    isChild = false,
                    centerId = centerId,
                    isSampleData = false
                )
            )
        }
        if (centerId != null) {
            dao.insertCenterMembership(
                CenterMembershipEntity(
                    id = "cm-${UUID.randomUUID().toString().take(8)}",
                    centerId = centerId,
                    userId = userId,
                    roleInCenter = role.name
                )
            )
        }
        logAudit(userId, role.name, "REGISTER_USER", "users", "Registered ${role.displayTitle}")
        return Result.success(user)
    }

    suspend fun registerChildWithGuardianConsent(
        guardianName: String,
        guardianPhone: String,
        guardianPasscode: String,
        relationship: String,
        childName: String,
        childPasscode: String,
        preferredLanguage: String,
        learningLevel: LearningLevel,
        centerId: String?,
        consentGranted: Boolean
    ): Result<Pair<UserEntity, UserEntity>> {
        if (!consentGranted) {
            return Result.failure(SecurityException("Explicit Parent/Guardian consent is mandatory for child accounts."))
        }
        if (guardianName.isBlank() || guardianPhone.trim().length < 8 || childName.isBlank()) {
            return Result.failure(IllegalArgumentException("Guardian name, phone, and child name are required."))
        }
        val existingGuardian = dao.getUserByPhone(guardianPhone.trim())
        val guardianUser = existingGuardian ?: UserEntity(
            id = "usr-g-${UUID.randomUUID().toString().take(6)}",
            fullName = guardianName.trim(),
            phone = guardianPhone.trim(),
            passcode = guardianPasscode.ifBlank { "1234" },
            role = UserRole.PARENT_GUARDIAN.name,
            preferredLanguage = preferredLanguage,
            centerId = centerId,
            isSampleData = false
        ).also { dao.insertUser(it) }

        val guardianEntity = dao.getGuardianByUserId(guardianUser.id) ?: GuardianEntity(
            id = "grd-${UUID.randomUUID().toString().take(6)}",
            userId = guardianUser.id,
            phone = guardianUser.phone,
            relationDefault = relationship,
            isVerified = true,
            isSampleData = false
        ).also { dao.insertGuardian(it) }

        val childUserId = "usr-c-${UUID.randomUUID().toString().take(6)}"
        val childPhoneAlias = "${guardianPhone.trim()}#${childUserId.takeLast(3)}"
        val childUser = UserEntity(
            id = childUserId,
            fullName = childName.trim(),
            phone = childPhoneAlias,
            passcode = childPasscode.ifBlank { "1234" },
            role = UserRole.CHILD_LEARNER.name,
            preferredLanguage = preferredLanguage,
            centerId = centerId,
            isSampleData = false
        )
        dao.insertUser(childUser)
        dao.insertLearnerProfile(
            LearnerProfileEntity(
                id = "lp-${UUID.randomUUID().toString().take(6)}",
                userId = childUserId,
                isChild = true,
                learningLevel = learningLevel.name,
                centerId = centerId,
                isSampleData = false
            )
        )
        dao.insertGuardianLink(
            GuardianLearnerLinkEntity(
                id = "gll-${UUID.randomUUID().toString().take(6)}",
                guardianId = guardianEntity.id,
                childLearnerId = childUserId,
                relationship = relationship,
                isAuthorized = true,
                isSampleData = false
            )
        )
        dao.insertConsentRecord(
            ConsentRecordEntity(
                id = "cns-${UUID.randomUUID().toString().take(6)}",
                guardianId = guardianEntity.id,
                childLearnerId = childUserId,
                consentScope = "Child Education, Safe AI Kids Tutor & Guardian Progress Reporting",
                isGranted = true,
                notes = "Guardian consent recorded during registration",
                isSampleData = false
            )
        )
        logAudit(guardianUser.id, UserRole.PARENT_GUARDIAN.name, "REGISTER_CHILD_WITH_CONSENT", "consent_records", "Authorized child learner profile created.")
        return Result.success(guardianUser to childUser)
    }

    suspend fun toggleConsent(record: ConsentRecordEntity, grant: Boolean, requestDeletion: Boolean = false) {
        val now = System.currentTimeMillis()
        dao.insertConsentRecord(
            record.copy(
                isGranted = grant,
                deletionRequested = requestDeletion,
                withdrawnAt = if (!grant) now else null,
                updatedAt = now
            )
        )
        logAudit(record.guardianId, UserRole.PARENT_GUARDIAN.name, if (grant) "GRANT_CONSENT" else "WITHDRAW_CONSENT", "consent_records", "Deletion requested: $requestDeletion")
    }

    suspend fun completeLesson(
        learnerUserId: String,
        lesson: LessonEntity,
        quizScore: Int,
        offlineMode: Boolean
    ) {
        val progress = LessonProgressEntity(
            id = "lp-${learnerUserId}-${lesson.id}",
            learnerUserId = learnerUserId,
            lessonId = lesson.id,
            courseId = lesson.courseId,
            isCompleted = true,
            quizScore = quizScore,
            pendingOfflineSync = offlineMode,
            updatedAt = System.currentTimeMillis()
        )
        dao.insertLessonProgress(progress)

        val profile = dao.getLearnerProfile(learnerUserId)
        if (profile != null) {
            dao.insertLearnerProfile(
                profile.copy(
                    pointsEarned = profile.pointsEarned + 25,
                    updatedAt = System.currentTimeMillis()
                )
            )
        }
        dao.insertEnrollment(
            LearningEnrollmentEntity(
                id = "enr-${learnerUserId}-${lesson.courseId}",
                learnerUserId = learnerUserId,
                courseId = lesson.courseId,
                status = "ACTIVE",
                progressPercent = 100.coerceAtMost(65)
            )
        )
    }

    suspend fun setCourseOfflineDownloaded(courseId: String, downloaded: Boolean) {
        dao.setCourseOfflineDownloaded(courseId, downloaded)
        dao.setCourseLessonsOfflineDownloaded(courseId, downloaded)
    }

    suspend fun syncPendingOfflineProgress() {
        dao.markOfflineProgressSynced()
    }

    suspend fun updateAdultPreferences(
        userId: String,
        preferredWork: String,
        indoorOutdoor: String,
        hours: Int,
        experience: String
    ) {
        val existing = dao.getLearnerProfile(userId) ?: return
        if (existing.isChild) return
        dao.insertLearnerProfile(
            existing.copy(
                preferredWorkType = preferredWork,
                preferredIndoorOutdoor = indoorOutdoor,
                dailyHoursAvailable = hours,
                workExperienceNotes = experience,
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun applyForJob(actor: UserEntity, job: JobOpportunityEntity): Result<Unit> {
        if (actor.role == UserRole.CHILD_LEARNER.name) {
            return Result.failure(SecurityException("Child accounts cannot access employment or job applications."))
        }
        dao.insertJobApplication(
            JobApplicationEntity(
                id = "ja-${UUID.randomUUID().toString().take(8)}",
                jobId = job.id,
                adultLearnerUserId = actor.id,
                status = "APPLIED",
                interviewNotes = "Submitted via SAKSHAM AI Adult Employment Support"
            )
        )
        dao.insertNotification(
            NotificationEntity(
                id = "not-${UUID.randomUUID().toString().take(8)}",
                userId = actor.id,
                title = "Application Submitted",
                body = "Your application for ${job.title} was recorded (Zero Recruitment Fee).",
                category = "LESSON"
            )
        )
        return Result.success(Unit)
    }

    suspend fun recordAttendance(centerId: String, learnerUserId: String, recordedByUserId: String, status: String, notes: String) {
        dao.insertAttendance(
            AttendanceEntity(
                id = "att-${UUID.randomUUID().toString().take(8)}",
                centerId = centerId,
                learnerUserId = learnerUserId,
                recordedByUserId = recordedByUserId,
                sessionDate = "2026-12-07",
                status = status,
                notes = notes,
                isSampleData = false
            )
        )
    }

    suspend fun recordPracticalAssessment(
        trainerUser: UserEntity,
        learnerUserId: String,
        courseId: String,
        skillArea: String,
        competencyStatus: String,
        feedback: String
    ): Result<Unit> {
        if (trainerUser.role != UserRole.SKILL_TRAINER.name && trainerUser.role != UserRole.SUPER_ADMIN.name) {
            return Result.failure(SecurityException("Only qualified Skill Trainers may verify practical competency."))
        }
        dao.insertPracticalAssessment(
            PracticalAssessmentEntity(
                id = "pa-${UUID.randomUUID().toString().take(8)}",
                learnerUserId = learnerUserId,
                courseId = courseId,
                trainerUserId = trainerUser.id,
                skillArea = skillArea,
                competencyStatus = competencyStatus,
                trainerFeedback = feedback,
                isSampleData = false
            )
        )
        logAudit(trainerUser.id, trainerUser.role, "PRACTICAL_ASSESSMENT", "practical_assessments", "$skillArea -> $competencyStatus")
        return Result.success(Unit)
    }

    suspend fun assignCourseToLearner(assignedBy: UserEntity, learnerUserId: String, courseId: String) {
        val course = dao.getCourseById(courseId) ?: return
        val learner = dao.getUserById(learnerUserId) ?: return
        if (learner.role == UserRole.CHILD_LEARNER.name && course.audience != "CHILD") return
        dao.insertEnrollment(
            LearningEnrollmentEntity(
                id = "enr-${learnerUserId}-${courseId}",
                learnerUserId = learnerUserId,
                courseId = courseId,
                assignedByUserId = assignedBy.id,
                status = "ACTIVE",
                progressPercent = 0
            )
        )
    }

    suspend fun logAiMetadata(
        userId: String,
        tutorType: String,
        languageCode: String,
        topicSummary: String,
        messageCount: Int,
        safeguardingFlagged: Boolean
    ) {
        dao.insertAiConversation(
            AiConversationEntity(
                id = "ai-${UUID.randomUUID().toString().take(8)}",
                userId = userId,
                tutorType = tutorType,
                languageCode = languageCode,
                topicSummary = topicSummary.take(60),
                messageCount = messageCount,
                safeguardingFlagged = safeguardingFlagged
            )
        )
        if (safeguardingFlagged) {
            dao.insertSafeguardingReport(
                SafeguardingReportEntity(
                    id = "sgr-${UUID.randomUUID().toString().take(8)}",
                    reportedByUserId = userId,
                    centerId = null,
                    severity = "HIGH",
                    summary = "Automated Child Tutor safeguarding trigger escalated for human review (transcript not retained).",
                    status = "ESCALATED"
                )
            )
        }
    }

    suspend fun createReferral(centerId: String, learnerUserId: String, referredBy: String, type: String, notes: String) {
        dao.insertReferral(
            ReferralEntity(
                id = "ref-${UUID.randomUUID().toString().take(8)}",
                learnerUserId = learnerUserId,
                centerId = centerId,
                referredByUserId = referredBy,
                referralType = type,
                status = "OPEN",
                notes = notes,
                isSampleData = false
            )
        )
    }

    suspend fun updateSafeguardingReport(report: SafeguardingReportEntity, status: String, notes: String, actor: UserEntity) {
        if (actor.role != UserRole.SUPER_ADMIN.name && actor.role != UserRole.CENTER_MANAGER.name) return
        dao.insertSafeguardingReport(
            report.copy(status = status, reviewerNotes = notes, updatedAt = System.currentTimeMillis())
        )
        logAudit(actor.id, actor.role, "SAFEGUARDING_REVIEW", "safeguarding_reports", "Updated status to $status")
    }

    suspend fun updateUserRoleAndActive(admin: UserEntity, target: UserEntity, newRole: UserRole, active: Boolean) {
        if (admin.role != UserRole.SUPER_ADMIN.name) return
        dao.updateUser(target.copy(role = newRole.name, isActive = active, updatedAt = System.currentTimeMillis()))
        logAudit(admin.id, admin.role, "UPDATE_USER_ROLE", "users", "${target.fullName} -> ${newRole.name}, active=$active")
    }

    suspend fun verifyEmployer(admin: UserEntity, employer: EmployerEntity, status: String) {
        if (admin.role != UserRole.SUPER_ADMIN.name) return
        dao.insertEmployer(employer.copy(verificationStatus = status, isDemoEmployer = status == "DEMO_SAMPLE"))
        logAudit(admin.id, admin.role, "VERIFY_EMPLOYER", "employers", "${employer.organizationName} -> $status")
    }

    suspend fun registerCenter(name: String, city: String, district: String, state: String, address: String, capacity: Int, managerId: String) {
        dao.insertCenter(
            CenterEntity(
                id = "ctr-${UUID.randomUUID().toString().take(6)}",
                name = name,
                city = city,
                district = district,
                state = state,
                address = address,
                capacity = capacity,
                managerUserId = managerId,
                contactPhone = "9800009999",
                isSampleData = false
            )
        )
    }

    suspend fun addCourse(course: CourseEntity, actor: UserEntity) {
        dao.insertCourse(course)
        logAudit(actor.id, actor.role, "ADD_COURSE", "courses", course.titleEn)
    }

    suspend fun markNotificationRead(id: String) = dao.markNotificationRead(id)

    private suspend fun logAudit(actorId: String, role: String, action: String, target: String, details: String) {
        dao.insertAuditLog(
            AuditLogEntity(
                id = "aud-${UUID.randomUUID().toString().take(8)}",
                actorUserId = actorId,
                actorRole = role,
                action = action,
                targetEntity = target,
                details = details
            )
        )
    }
}
