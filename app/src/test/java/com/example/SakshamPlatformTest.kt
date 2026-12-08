package com.example

import com.example.ai.SampleAiRepository
import com.example.ai.SkillAssessmentAnswers
import com.example.core.i18n.AppLanguage
import com.example.core.i18n.SakshamStrings
import com.example.data.local.CourseCategory
import com.example.data.local.CourseEntity
import com.example.data.local.JobOpportunityEntity
import com.example.data.local.LearningLevel
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

class SakshamPlatformTest {

    @Test
    fun `kids ai tutor escalates safeguarding concern without trusting secrecy`() = runBlocking {
        val ai = SampleAiRepository()
        val reply = ai.askKidsTutor(
            "Someone hit me and told me to keep it secret",
            AppLanguage.ENGLISH,
            LearningLevel.BEGINNER
        )
        assertTrue(reply.safeguardingEscalated)
        assertTrue(reply.text.contains("safeguarding", ignoreCase = true))
    }

    @Test
    fun `adult ai tutor responds in selected language with sample notice`() = runBlocking {
        val ai = SampleAiRepository()
        val replyGu = ai.askAdultTutor("પૈસા ગણવું", AppLanguage.GUJARATI, emptyList())
        val replyHi = ai.askAdultTutor("पैसे गिनना", AppLanguage.HINDI, emptyList())
        assertFalse(replyGu.safeguardingEscalated)
        assertTrue(replyGu.isSamplePlaceholder)
        assertTrue(replyHi.isSamplePlaceholder)
        assertTrue(replyGu.text.contains("નમૂના"))
        assertTrue(replyHi.text.contains("नमूना"))
    }

    @Test
    fun `skill assessment recommends aligned adult vocational courses`() = runBlocking {
        val ai = SampleAiRepository()
        val courses = listOf(
            CourseEntity(
                id = "c1", titleEn = "Tailoring & Garment Stitching", titleHi = "", titleGu = "",
                descriptionEn = "Sewing machine indoor work", descriptionHi = "", descriptionGu = "",
                learningObjectives = "", audience = "ADULT", category = CourseCategory.VOCATIONAL.name,
                durationHours = 20, isVocational = true
            ),
            CourseEntity(
                id = "c2", titleEn = "Urban Gardening", titleHi = "", titleGu = "",
                descriptionEn = "Outdoor plant care", descriptionHi = "", descriptionGu = "",
                learningObjectives = "", audience = "ADULT", category = CourseCategory.VOCATIONAL.name,
                durationHours = 20, isVocational = true
            )
        )
        val recs = ai.recommendCoursesFromAssessment(
            SkillAssessmentAnswers(
                desiredWork = "Tailoring",
                workedBefore = false,
                enjoyedActivities = "Stitching",
                environmentPreference = "Indoor",
                dailyHours = 2,
                preferredLanguage = AppLanguage.GUJARATI,
                accessibilityNote = "Audio"
            ),
            courses
        )
        assertEquals("c1", recs.first().id)
    }

    @Test
    fun `multilingual dignity banner is non-empty across all three languages`() {
        AppLanguage.entries.forEach { lang ->
            assertTrue(SakshamStrings.dignityBanner(lang).isNotBlank())
            assertTrue(SakshamStrings.brandTagline(lang).isNotBlank())
        }
    }

    @Test
    fun `adult job recommendation scores matching skill highest`() = runBlocking {
        val ai = SampleAiRepository()
        val jobs = listOf(
            JobOpportunityEntity("j1", "e1", "Junior Stitching Assistant [DEMO]", "Tailoring", "Ahmedabad", "9-5", "12k"),
            JobOpportunityEntity("j2", "e2", "Park Nursery Helper [DEMO]", "Gardening", "Ahmedabad", "7-2", "10k")
        )
        val ranked = ai.recommendJobsForAdult("Tailoring", listOf("Tailoring & Garment Stitching"), jobs)
        assertEquals("j1", ranked.first().job.id)
    }
}
