package com.example.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

enum class UserRole(val displayTitle: String) {
    ADULT_LEARNER("Adult Learner"),
    CHILD_LEARNER("Child Learner"),
    PARENT_GUARDIAN("Parent / Guardian"),
    VOLUNTEER("Volunteer"),
    TEACHER("Teacher"),
    SKILL_TRAINER("Skill Trainer"),
    CENTER_MANAGER("Center Manager"),
    SUPER_ADMIN("Super Administrator")
}

enum class LearningLevel(val label: String) {
    BEGINNER("Beginner"),
    INTERMEDIATE("Intermediate"),
    ADVANCED("Advanced")
}

enum class CourseCategory(val label: String) {
    BASIC_EDUCATION("Basic Education"),
    DIGITAL_LITERACY("Digital Literacy"),
    FINANCIAL_LITERACY("Financial Literacy"),
    VOCATIONAL("Vocational Skills"),
    KIDS_FOUNDATION("Foundational Learning"),
    KIDS_STORIES("Educational Stories"),
    KIDS_CREATIVITY("Drawing & Creativity")
}

// 1. users
@Entity(
    tableName = "users",
    indices = [Index(value = ["phone"]), Index(value = ["role"]), Index(value = ["centerId"])]
)
data class UserEntity(
    @PrimaryKey val id: String,
    val fullName: String,
    val phone: String,
    val passcode: String,
    val role: String,
    val preferredLanguage: String = "gu",
    val centerId: String? = null,
    val isActive: Boolean = true,
    val isSampleData: Boolean = true,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

// 2. learner_profiles
@Entity(
    tableName = "learner_profiles",
    indices = [Index(value = ["userId"], unique = true), Index(value = ["centerId"])]
)
data class LearnerProfileEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val isChild: Boolean,
    val learningLevel: String = LearningLevel.BEGINNER.name,
    val literacyLevel: String = "Early",
    val accessibilityNeeds: String = "Audio Guidance",
    val preferredWorkType: String = "",
    val preferredIndoorOutdoor: String = "Flexible",
    val dailyHoursAvailable: Int = 2,
    val workExperienceNotes: String = "",
    val centerId: String? = null,
    val pointsEarned: Int = 0,
    val streakDays: Int = 1,
    val isSampleData: Boolean = true,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

// 3. guardians
@Entity(
    tableName = "guardians",
    indices = [Index(value = ["userId"], unique = true)]
)
data class GuardianEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val phone: String,
    val relationDefault: String = "Parent",
    val isVerified: Boolean = true,
    val isSampleData: Boolean = true,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

// 4. guardian_learner_links
@Entity(
    tableName = "guardian_learner_links",
    indices = [Index(value = ["guardianId"]), Index(value = ["childLearnerId"])]
)
data class GuardianLearnerLinkEntity(
    @PrimaryKey val id: String,
    val guardianId: String,
    val childLearnerId: String,
    val relationship: String,
    val isAuthorized: Boolean = true,
    val isSampleData: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

// 5. centers
@Entity(tableName = "centers")
data class CenterEntity(
    @PrimaryKey val id: String,
    val name: String,
    val city: String,
    val district: String,
    val state: String,
    val address: String,
    val capacity: Int,
    val managerUserId: String,
    val contactPhone: String,
    val isActive: Boolean = true,
    val isSampleData: Boolean = true,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

// 6. center_memberships
@Entity(
    tableName = "center_memberships",
    indices = [Index(value = ["centerId"]), Index(value = ["userId"])]
)
data class CenterMembershipEntity(
    @PrimaryKey val id: String,
    val centerId: String,
    val userId: String,
    val roleInCenter: String,
    val isActive: Boolean = true,
    val assignedAt: Long = System.currentTimeMillis()
)

// 7. consent_records
@Entity(
    tableName = "consent_records",
    indices = [Index(value = ["guardianId"]), Index(value = ["childLearnerId"])]
)
data class ConsentRecordEntity(
    @PrimaryKey val id: String,
    val guardianId: String,
    val childLearnerId: String,
    val consentScope: String,
    val isGranted: Boolean,
    val deletionRequested: Boolean = false,
    val withdrawnAt: Long? = null,
    val notes: String = "",
    val isSampleData: Boolean = true,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

// 8. courses
@Entity(
    tableName = "courses",
    indices = [Index(value = ["audience"]), Index(value = ["category"])]
)
data class CourseEntity(
    @PrimaryKey val id: String,
    val titleEn: String,
    val titleHi: String,
    val titleGu: String,
    val descriptionEn: String,
    val descriptionHi: String,
    val descriptionGu: String,
    val learningObjectives: String,
    val audience: String, // "ADULT" or "CHILD"
    val category: String,
    val level: String = LearningLevel.BEGINNER.name,
    val durationHours: Int,
    val isVocational: Boolean = false,
    val requiresPracticalVerification: Boolean = false,
    val isDownloadedOffline: Boolean = false,
    val isSampleData: Boolean = true,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

// 9. lessons
@Entity(
    tableName = "lessons",
    indices = [Index(value = ["courseId"])]
)
data class LessonEntity(
    @PrimaryKey val id: String,
    val courseId: String,
    val orderIndex: Int,
    val titleEn: String,
    val titleHi: String,
    val titleGu: String,
    val contentEn: String,
    val contentHi: String,
    val contentGu: String,
    val audioScriptEn: String,
    val audioScriptHi: String,
    val audioScriptGu: String,
    val demoVisualHint: String,
    val practiceActivity: String,
    val quizQuestion: String,
    val quizOptions: String, // Pipe-delimited
    val quizCorrectIndex: Int,
    val practicalRequirement: String = "",
    val isDownloadedOffline: Boolean = false,
    val isSampleData: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

// 10. learning_enrollments
@Entity(
    tableName = "learning_enrollments",
    indices = [Index(value = ["learnerUserId"]), Index(value = ["courseId"])]
)
data class LearningEnrollmentEntity(
    @PrimaryKey val id: String,
    val learnerUserId: String,
    val courseId: String,
    val assignedByUserId: String? = null,
    val status: String = "ACTIVE", // ACTIVE, COMPLETED
    val progressPercent: Int = 0,
    val enrolledAt: Long = System.currentTimeMillis(),
    val completedAt: Long? = null
)

// 11. lesson_progress
@Entity(
    tableName = "lesson_progress",
    indices = [Index(value = ["learnerUserId"]), Index(value = ["lessonId"])]
)
data class LessonProgressEntity(
    @PrimaryKey val id: String,
    val learnerUserId: String,
    val lessonId: String,
    val courseId: String,
    val isCompleted: Boolean = false,
    val quizScore: Int = 0,
    val pendingOfflineSync: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis()
)

// 12. assessments
@Entity(
    tableName = "assessments",
    indices = [Index(value = ["courseId"])]
)
data class AssessmentEntity(
    @PrimaryKey val id: String,
    val courseId: String,
    val title: String,
    val assessmentType: String, // QUIZ, PRACTICAL, READINESS
    val passingScore: Int = 60,
    val isSampleData: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

// 13. assessment_results
@Entity(
    tableName = "assessment_results",
    indices = [Index(value = ["learnerUserId"]), Index(value = ["assessmentId"])]
)
data class AssessmentResultEntity(
    @PrimaryKey val id: String,
    val assessmentId: String,
    val learnerUserId: String,
    val score: Int,
    val passed: Boolean,
    val feedback: String,
    val evaluatedByUserId: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)

// 14. ai_conversations (Privacy-preserving metadata only — no raw audio or unrestricted child transcripts)
@Entity(
    tableName = "ai_conversations",
    indices = [Index(value = ["userId"])]
)
data class AiConversationEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val tutorType: String, // ADULT_TUTOR or KIDS_TUTOR
    val languageCode: String,
    val topicSummary: String,
    val messageCount: Int,
    val safeguardingFlagged: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

// 15. attendance
@Entity(
    tableName = "attendance",
    indices = [Index(value = ["centerId"]), Index(value = ["learnerUserId"])]
)
data class AttendanceEntity(
    @PrimaryKey val id: String,
    val centerId: String,
    val learnerUserId: String,
    val recordedByUserId: String,
    val sessionDate: String,
    val status: String, // PRESENT, ABSENT, LATE
    val notes: String = "",
    val isSampleData: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

// 16. trainers
@Entity(
    tableName = "trainers",
    indices = [Index(value = ["userId"], unique = true), Index(value = ["centerId"])]
)
data class TrainerEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val specialty: String,
    val certificationId: String,
    val centerId: String,
    val isVerified: Boolean = true,
    val isSampleData: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

// 17. practical_assessments
@Entity(
    tableName = "practical_assessments",
    indices = [Index(value = ["learnerUserId"]), Index(value = ["trainerUserId"])]
)
data class PracticalAssessmentEntity(
    @PrimaryKey val id: String,
    val learnerUserId: String,
    val courseId: String,
    val trainerUserId: String,
    val skillArea: String,
    val competencyStatus: String, // COMPETENT, NEEDS_PRACTICE, PENDING
    val trainerFeedback: String,
    val isSampleData: Boolean = true,
    val assessedAt: Long = System.currentTimeMillis()
)

// 18. employers
@Entity(tableName = "employers")
data class EmployerEntity(
    @PrimaryKey val id: String,
    val organizationName: String,
    val industry: String,
    val city: String,
    val contactPerson: String,
    val verificationStatus: String, // VERIFIED, PENDING, DEMO_SAMPLE
    val isDemoEmployer: Boolean = true,
    val zeroFeePledgeAccepted: Boolean = true,
    val isSampleData: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

// 19. job_opportunities
@Entity(
    tableName = "job_opportunities",
    indices = [Index(value = ["employerId"])]
)
data class JobOpportunityEntity(
    @PrimaryKey val id: String,
    val employerId: String,
    val title: String,
    val requiredSkills: String,
    val workLocation: String,
    val workingHours: String,
    val compensationInfo: String,
    val isDemoListing: Boolean = true,
    val isActive: Boolean = true,
    val isSampleData: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

// 20. job_applications
@Entity(
    tableName = "job_applications",
    indices = [Index(value = ["jobId"]), Index(value = ["adultLearnerUserId"])]
)
data class JobApplicationEntity(
    @PrimaryKey val id: String,
    val jobId: String,
    val adultLearnerUserId: String,
    val status: String, // APPLIED, INTERVIEW_SCHEDULED, HIRED, CLOSED
    val interviewNotes: String = "",
    val appliedAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

// 21. ngos
@Entity(tableName = "ngos")
data class NgoEntity(
    @PrimaryKey val id: String,
    val name: String,
    val focusArea: String,
    val region: String,
    val coordinatorName: String,
    val contactPhone: String,
    val partnerSinceYear: Int,
    val isSampleData: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

// 22. volunteers
@Entity(
    tableName = "volunteers",
    indices = [Index(value = ["userId"], unique = true), Index(value = ["assignedCenterId"])]
)
data class VolunteerEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val ngoId: String,
    val assignedCenterId: String,
    val skills: String,
    val hoursContributed: Int = 0,
    val isSampleData: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

// 23. referrals
@Entity(
    tableName = "referrals",
    indices = [Index(value = ["learnerUserId"]), Index(value = ["centerId"])]
)
data class ReferralEntity(
    @PrimaryKey val id: String,
    val learnerUserId: String,
    val centerId: String,
    val referredByUserId: String,
    val referralType: String, // HOUSING, HEALTHCARE, DOCUMENTATION, NUTRITION
    val status: String, // OPEN, IN_PROGRESS, COMPLETED
    val notes: String,
    val isSampleData: Boolean = true,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

// 24. notifications
@Entity(
    tableName = "notifications",
    indices = [Index(value = ["userId"])]
)
data class NotificationEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val title: String,
    val body: String,
    val category: String,
    val isRead: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

// 25. safeguarding_reports
@Entity(tableName = "safeguarding_reports")
data class SafeguardingReportEntity(
    @PrimaryKey val id: String,
    val reportedByUserId: String,
    val centerId: String?,
    val severity: String, // HIGH, MEDIUM, LOW
    val summary: String,
    val status: String, // OPEN, UNDER_REVIEW, ESCALATED, RESOLVED
    val reviewerNotes: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

// 26. audit_logs
@Entity(tableName = "audit_logs")
data class AuditLogEntity(
    @PrimaryKey val id: String,
    val actorUserId: String,
    val actorRole: String,
    val action: String,
    val targetEntity: String,
    val details: String,
    val createdAt: Long = System.currentTimeMillis()
)
