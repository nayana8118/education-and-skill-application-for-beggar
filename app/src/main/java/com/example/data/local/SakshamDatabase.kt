package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        UserEntity::class,
        LearnerProfileEntity::class,
        GuardianEntity::class,
        GuardianLearnerLinkEntity::class,
        CenterEntity::class,
        CenterMembershipEntity::class,
        ConsentRecordEntity::class,
        CourseEntity::class,
        LessonEntity::class,
        LearningEnrollmentEntity::class,
        LessonProgressEntity::class,
        AssessmentEntity::class,
        AssessmentResultEntity::class,
        AiConversationEntity::class,
        AttendanceEntity::class,
        TrainerEntity::class,
        PracticalAssessmentEntity::class,
        EmployerEntity::class,
        JobOpportunityEntity::class,
        JobApplicationEntity::class,
        NgoEntity::class,
        VolunteerEntity::class,
        ReferralEntity::class,
        NotificationEntity::class,
        SafeguardingReportEntity::class,
        AuditLogEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class SakshamDatabase : RoomDatabase() {
    abstract fun sakshamDao(): SakshamDao

    companion object {
        @Volatile
        private var INSTANCE: SakshamDatabase? = null

        fun getInstance(context: Context): SakshamDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    SakshamDatabase::class.java,
                    "saksham_ai_db"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
