package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface SakshamDao {
    // Users
    @Query("SELECT * FROM users ORDER BY createdAt DESC")
    fun observeAllUsers(): Flow<List<UserEntity>>

    @Query("SELECT * FROM users WHERE id = :id LIMIT 1")
    suspend fun getUserById(id: String): UserEntity?

    @Query("SELECT * FROM users WHERE id = :id LIMIT 1")
    fun observeUserById(id: String): Flow<UserEntity?>

    @Query("SELECT * FROM users WHERE phone = :phone LIMIT 1")
    suspend fun getUserByPhone(phone: String): UserEntity?

    @Query("SELECT * FROM users WHERE centerId = :centerId")
    fun observeUsersByCenter(centerId: String): Flow<List<UserEntity>>

    @Query("SELECT * FROM users WHERE role = :role")
    fun observeUsersByRole(role: String): Flow<List<UserEntity>>

    @Query("SELECT COUNT(*) FROM users")
    suspend fun countUsers(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUsers(users: List<UserEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: UserEntity)

    @Update
    suspend fun updateUser(user: UserEntity)

    // Learner Profiles
    @Query("SELECT * FROM learner_profiles")
    fun observeAllLearnerProfiles(): Flow<List<LearnerProfileEntity>>

    @Query("SELECT * FROM learner_profiles WHERE userId = :userId LIMIT 1")
    fun observeLearnerProfile(userId: String): Flow<LearnerProfileEntity?>

    @Query("SELECT * FROM learner_profiles WHERE userId = :userId LIMIT 1")
    suspend fun getLearnerProfile(userId: String): LearnerProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLearnerProfiles(profiles: List<LearnerProfileEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLearnerProfile(profile: LearnerProfileEntity)

    // Guardians & Links & Consents
    @Query("SELECT * FROM guardians")
    fun observeAllGuardians(): Flow<List<GuardianEntity>>

    @Query("SELECT * FROM guardians WHERE userId = :userId LIMIT 1")
    suspend fun getGuardianByUserId(userId: String): GuardianEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGuardians(guardians: List<GuardianEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGuardian(guardian: GuardianEntity)

    @Query("SELECT * FROM guardian_learner_links")
    fun observeAllGuardianLinks(): Flow<List<GuardianLearnerLinkEntity>>

    @Query("SELECT * FROM guardian_learner_links WHERE guardianId = :guardianId AND isAuthorized = 1")
    fun observeLinksForGuardian(guardianId: String): Flow<List<GuardianLearnerLinkEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGuardianLinks(links: List<GuardianLearnerLinkEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGuardianLink(link: GuardianLearnerLinkEntity)

    @Query("SELECT * FROM consent_records ORDER BY updatedAt DESC")
    fun observeAllConsents(): Flow<List<ConsentRecordEntity>>

    @Query("SELECT * FROM consent_records WHERE guardianId = :guardianId ORDER BY updatedAt DESC")
    fun observeConsentsForGuardian(guardianId: String): Flow<List<ConsentRecordEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertConsentRecords(records: List<ConsentRecordEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertConsentRecord(record: ConsentRecordEntity)

    // Centers & Memberships
    @Query("SELECT * FROM centers ORDER BY name ASC")
    fun observeCenters(): Flow<List<CenterEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCenters(centers: List<CenterEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCenter(center: CenterEntity)

    @Query("SELECT * FROM center_memberships")
    fun observeCenterMemberships(): Flow<List<CenterMembershipEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCenterMemberships(memberships: List<CenterMembershipEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCenterMembership(membership: CenterMembershipEntity)

    // Courses & Lessons
    @Query("SELECT * FROM courses ORDER BY audience ASC, category ASC, titleEn ASC")
    fun observeAllCourses(): Flow<List<CourseEntity>>

    @Query("SELECT * FROM courses WHERE audience = :audience ORDER BY category ASC, titleEn ASC")
    fun observeCoursesByAudience(audience: String): Flow<List<CourseEntity>>

    @Query("SELECT * FROM courses WHERE id = :courseId LIMIT 1")
    suspend fun getCourseById(courseId: String): CourseEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCourses(courses: List<CourseEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCourse(course: CourseEntity)

    @Query("UPDATE courses SET isDownloadedOffline = :downloaded, updatedAt = :ts WHERE id = :courseId")
    suspend fun setCourseOfflineDownloaded(courseId: String, downloaded: Boolean, ts: Long = System.currentTimeMillis())

    @Query("SELECT * FROM lessons ORDER BY courseId ASC, orderIndex ASC")
    fun observeAllLessons(): Flow<List<LessonEntity>>

    @Query("SELECT * FROM lessons WHERE courseId = :courseId ORDER BY orderIndex ASC")
    fun observeLessonsByCourse(courseId: String): Flow<List<LessonEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLessons(lessons: List<LessonEntity>)

    @Query("UPDATE lessons SET isDownloadedOffline = :downloaded WHERE courseId = :courseId")
    suspend fun setCourseLessonsOfflineDownloaded(courseId: String, downloaded: Boolean)

    // Enrollments & Lesson Progress
    @Query("SELECT * FROM learning_enrollments")
    fun observeAllEnrollments(): Flow<List<LearningEnrollmentEntity>>

    @Query("SELECT * FROM learning_enrollments WHERE learnerUserId = :learnerUserId")
    fun observeEnrollmentsForLearner(learnerUserId: String): Flow<List<LearningEnrollmentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEnrollments(enrollments: List<LearningEnrollmentEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEnrollment(enrollment: LearningEnrollmentEntity)

    @Query("SELECT * FROM lesson_progress")
    fun observeAllLessonProgress(): Flow<List<LessonProgressEntity>>

    @Query("SELECT * FROM lesson_progress WHERE learnerUserId = :learnerUserId")
    fun observeLessonProgressForLearner(learnerUserId: String): Flow<List<LessonProgressEntity>>

    @Query("SELECT * FROM lesson_progress WHERE pendingOfflineSync = 1")
    fun observePendingSyncProgress(): Flow<List<LessonProgressEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLessonProgressList(progress: List<LessonProgressEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLessonProgress(progress: LessonProgressEntity)

    @Query("UPDATE lesson_progress SET pendingOfflineSync = 0, updatedAt = :ts WHERE pendingOfflineSync = 1")
    suspend fun markOfflineProgressSynced(ts: Long = System.currentTimeMillis())

    // Assessments & Results
    @Query("SELECT * FROM assessments")
    fun observeAllAssessments(): Flow<List<AssessmentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAssessments(assessments: List<AssessmentEntity>)

    @Query("SELECT * FROM assessment_results ORDER BY createdAt DESC")
    fun observeAllAssessmentResults(): Flow<List<AssessmentResultEntity>>

    @Query("SELECT * FROM assessment_results WHERE learnerUserId = :learnerUserId ORDER BY createdAt DESC")
    fun observeAssessmentResultsForLearner(learnerUserId: String): Flow<List<AssessmentResultEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAssessmentResults(results: List<AssessmentResultEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAssessmentResult(result: AssessmentResultEntity)

    // AI Conversation Metadata
    @Query("SELECT * FROM ai_conversations WHERE userId = :userId ORDER BY createdAt DESC")
    fun observeAiConversations(userId: String): Flow<List<AiConversationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAiConversation(conversation: AiConversationEntity)

    // Attendance
    @Query("SELECT * FROM attendance ORDER BY createdAt DESC")
    fun observeAllAttendance(): Flow<List<AttendanceEntity>>

    @Query("SELECT * FROM attendance WHERE centerId = :centerId ORDER BY createdAt DESC")
    fun observeAttendanceByCenter(centerId: String): Flow<List<AttendanceEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAttendanceList(attendance: List<AttendanceEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAttendance(attendance: AttendanceEntity)

    // Trainers & Practical Assessments
    @Query("SELECT * FROM trainers")
    fun observeAllTrainers(): Flow<List<TrainerEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTrainers(trainers: List<TrainerEntity>)

    @Query("SELECT * FROM practical_assessments ORDER BY assessedAt DESC")
    fun observeAllPracticalAssessments(): Flow<List<PracticalAssessmentEntity>>

    @Query("SELECT * FROM practical_assessments WHERE learnerUserId = :learnerUserId ORDER BY assessedAt DESC")
    fun observePracticalAssessmentsForLearner(learnerUserId: String): Flow<List<PracticalAssessmentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPracticalAssessments(items: List<PracticalAssessmentEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPracticalAssessment(item: PracticalAssessmentEntity)

    // Employers, Jobs, Applications (ADULT-ONLY)
    @Query("SELECT * FROM employers ORDER BY isDemoEmployer ASC, organizationName ASC")
    fun observeAllEmployers(): Flow<List<EmployerEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEmployers(employers: List<EmployerEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEmployer(employer: EmployerEntity)

    @Query("SELECT * FROM job_opportunities WHERE isActive = 1 ORDER BY isDemoListing ASC, createdAt DESC")
    fun observeActiveJobs(): Flow<List<JobOpportunityEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertJobs(jobs: List<JobOpportunityEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertJob(job: JobOpportunityEntity)

    @Query("SELECT * FROM job_applications ORDER BY updatedAt DESC")
    fun observeAllJobApplications(): Flow<List<JobApplicationEntity>>

    @Query("SELECT * FROM job_applications WHERE adultLearnerUserId = :userId ORDER BY updatedAt DESC")
    fun observeApplicationsForAdult(userId: String): Flow<List<JobApplicationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertJobApplications(applications: List<JobApplicationEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertJobApplication(application: JobApplicationEntity)

    // NGOs, Volunteers, Referrals
    @Query("SELECT * FROM ngos")
    fun observeAllNgos(): Flow<List<NgoEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNgos(ngos: List<NgoEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNgo(ngo: NgoEntity)

    @Query("SELECT * FROM volunteers")
    fun observeAllVolunteers(): Flow<List<VolunteerEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVolunteers(volunteers: List<VolunteerEntity>)

    @Query("SELECT * FROM referrals ORDER BY updatedAt DESC")
    fun observeAllReferrals(): Flow<List<ReferralEntity>>

    @Query("SELECT * FROM referrals WHERE centerId = :centerId ORDER BY updatedAt DESC")
    fun observeReferralsByCenter(centerId: String): Flow<List<ReferralEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReferrals(referrals: List<ReferralEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReferral(referral: ReferralEntity)

    // Notifications
    @Query("SELECT * FROM notifications WHERE userId = :userId ORDER BY createdAt DESC")
    fun observeNotificationsForUser(userId: String): Flow<List<NotificationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotifications(notifications: List<NotificationEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotification(notification: NotificationEntity)

    @Query("UPDATE notifications SET isRead = 1 WHERE id = :notificationId")
    suspend fun markNotificationRead(notificationId: String)

    // Safeguarding Reports & Audit Logs
    @Query("SELECT * FROM safeguarding_reports ORDER BY createdAt DESC")
    fun observeAllSafeguardingReports(): Flow<List<SafeguardingReportEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSafeguardingReports(reports: List<SafeguardingReportEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSafeguardingReport(report: SafeguardingReportEntity)

    @Query("SELECT * FROM audit_logs ORDER BY createdAt DESC LIMIT 100")
    fun observeAuditLogs(): Flow<List<AuditLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAuditLogs(logs: List<AuditLogEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAuditLog(log: AuditLogEntity)
}
