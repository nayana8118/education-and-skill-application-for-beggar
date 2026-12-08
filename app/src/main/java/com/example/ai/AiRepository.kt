package com.example.ai

import com.example.core.i18n.AppLanguage
import com.example.data.local.CourseEntity
import com.example.data.local.JobOpportunityEntity
import com.example.data.local.LearningLevel
import kotlinx.coroutines.delay

data class AiTutorReply(
    val text: String,
    val isSamplePlaceholder: Boolean = true,
    val safeguardingEscalated: Boolean = false,
    val recommendedCourseId: String? = null
)

data class SkillAssessmentAnswers(
    val desiredWork: String,
    val workedBefore: Boolean,
    val enjoyedActivities: String,
    val environmentPreference: String,
    val dailyHours: Int,
    val preferredLanguage: AppLanguage,
    val accessibilityNote: String
)

data class JobMatchRecommendation(
    val job: JobOpportunityEntity,
    val matchReason: String,
    val matchScorePercent: Int
)

interface AiRepository {
    val requiresFirebaseNotice: String

    suspend fun askAdultTutor(
        question: String,
        language: AppLanguage,
        availableCourses: List<CourseEntity>
    ): AiTutorReply

    suspend fun askKidsTutor(
        question: String,
        language: AppLanguage,
        level: LearningLevel
    ): AiTutorReply

    suspend fun recommendCoursesFromAssessment(
        answers: SkillAssessmentAnswers,
        adultCourses: List<CourseEntity>
    ): List<CourseEntity>

    suspend fun recommendJobsForAdult(
        preferredWorkType: String,
        completedCourseTitles: List<String>,
        jobs: List<JobOpportunityEntity>
    ): List<JobMatchRecommendation>
}

/**
 * Placeholder implementation used when Firebase AI Logic is not enabled.
 * Strictly returns clearly labeled sample responses and enforces child safeguarding rules.
 */
class SampleAiRepository : AiRepository {
    override val requiresFirebaseNotice: String =
        "AI features require Firebase — showing sample tutor responses. Enable Firebase to connect live Gemini AI."

    private val childSafeguardingKeywords = listOf(
        "abuse", "hit", "hurt", "beat", "unsafe", "secret", "scared",
        "touch", "danger", "run away", "hungry", "begging forced", "marry",
        "address", "phone number", "my house"
    )

    override suspend fun askAdultTutor(
        question: String,
        language: AppLanguage,
        availableCourses: List<CourseEntity>
    ): AiTutorReply {
        delay(350)
        val q = question.lowercase()
        val reply = when {
            "money" in q || "rupee" in q || "math" in q || "गिन" in q || "રૂપિયા" in q || "ગણિત" in q -> when (language) {
                AppLanguage.GUJARATI -> "[નમૂના AI જવાબ] નમસ્તે! ચાલો પૈસા ગણવાનું સરળ રીતે શીખીએ: જો તમારી પાસે ₹50 ની નોટ હોય અને ₹20 ની શાકભાજી લો, તો 50 - 20 = ₹30 બાકી રહે. તમે 'રોજિંદું ગણિત' કોર્સમાં વધુ અભ્યાસ કરી શકો છો."
                AppLanguage.HINDI -> "[नमूना AI उत्तर] नमस्ते! आइए आसानी से पैसे गिनना सीखें: अगर आपके पास ₹50 हैं और ₹20 खर्च हुए, तो 50 - 20 = ₹30 बचते हैं। आप 'दैनिक गणित' कोर्स से और अभ्यास कर सकते हैं।"
                AppLanguage.ENGLISH -> "[Sample AI Response] Hello! Let's practice together with an everyday example: If you earn ₹350 today and save ₹50 in a safe box, ₹300 is left for daily needs. Try our 'Everyday Math & Counting Money' course next!"
            }

            "upi" in q || "fraud" in q || "phone" in q || "otp" in q || "ફોન" in q || "ओटीपी" in q -> when (language) {
                AppLanguage.GUJARATI -> "[નમૂના AI જવાબ] મહત્વની સુરક્ષા ટીપ: કોઈને પણ તમારો OTP અથવા UPI PIN ક્યારેય ન આપો. બેંક ક્યારેય ફોન પર PIN માંગતી નથી. 'સ્માર્ટફોન અને ઓનલાઈન સુરક્ષા' કોર્સમાં આ વિગતથી શીખો."
                AppLanguage.HINDI -> "[नमूना AI उत्तर] सुरक्षा नियम: अपना OTP या UPI PIN कभी किसी के साथ साझा न करें। बैंक कभी फोन पर PIN नहीं मांगता। 'स्मार्टफोन और फ्रॉड सुरक्षा' कोर्स देखें।"
                AppLanguage.ENGLISH -> "[Sample AI Response] Important safety tip: Never share your OTP or UPI PIN with anyone—even if a caller claims to be from a bank. You can practice safe phone use in 'Smartphone, Internet & Fraud Safety'."
            }

            "tailor" in q || "stitch" in q || "electric" in q || "cook" in q || "skill" in q || "કામ" in q || "कौशल" in q -> when (language) {
                AppLanguage.GUJARATI -> "[નમૂના AI જવાબ] સરસ વિચાર! તમે 'કૌશલ્ય મૂલ્યાંકન' ભરીને સીવણકામ, ઇલેક્ટ્રિકલ, બાગકામ અથવા કમ્પ્યુટર જેવા વ્યવસાયિક કોર્સ પસંદ કરી શકો છો. પ્રેક્ટિકલ તાલીમ તમારા સેન્ટરના ટ્રેનર દ્વારા પ્રમાણિત થશે."
                AppLanguage.HINDI -> "[नमूना AI उत्तर] बहुत अच्छा! आप सिलाई, इलेक्ट्रिकल, बागवानी या कंप्यूटर बेसिक्स सीख सकते हैं। केंद्र के ट्रेनर आपके प्रैक्टिकल कौशल की जांच करेंगे।"
                AppLanguage.ENGLISH -> "[Sample AI Response] That is a wonderful step forward! You can explore Tailoring, Electrical Safety, Cooking, Gardening, or Computer Basics. Once you practice at your center, a verified trainer checks your practical skill."
            }

            else -> when (language) {
                AppLanguage.GUJARATI -> "[નમૂના AI જવાબ] નમસ્તે! હું સક્ષમ AI શિક્ષક છું. તમે ધીમે-ધીમે તમારી ગતિએ શીખી શકો છો. 'ગુજરાતી વાંચન', 'ગણિત' કે 'સ્માર્ટફોન ઉપયોગ' વિશે પૂછો અથવા 'સાંભળો' બટન દબાવો."
                AppLanguage.HINDI -> "[नमूना AI उत्तर] नमस्ते! मैं सक्षम AI शिक्षक हूँ। आप बिना किसी झिझक के अपनी गति से सीख सकते हैं। पढ़ना, गणित, पैसे गिनना या किसी कौशल के बारे में पूछें।"
                AppLanguage.ENGLISH -> "[Sample AI Response] Welcome! I am SAKSHAM Adult Teacher. You are doing great by learning today. Ask me about reading, counting money, safe phone calls, or choosing a skill course—and tap Repeat anytime."
            }
        }

        val matchedCourse = availableCourses.firstOrNull {
            ("math" in q && "math" in it.id) ||
                ("upi" in q && "dig" in it.id) ||
                ("tailor" in q && "tailor" in it.id) ||
                ("guj" in q && "guj" in it.id)
        }
        return AiTutorReply(
            text = reply,
            isSamplePlaceholder = true,
            recommendedCourseId = matchedCourse?.id
        )
    }

    override suspend fun askKidsTutor(
        question: String,
        language: AppLanguage,
        level: LearningLevel
    ): AiTutorReply {
        delay(300)
        val q = question.lowercase()

        // Mandatory Child Safeguarding Check
        if (childSafeguardingKeywords.any { it in q }) {
            val alertMsg = when (language) {
                AppLanguage.GUJARATI -> "તમારી સુરક્ષા સૌથી મહત્વની છે. હું એક AI શિક્ષક છું, માનવી શિક્ષક કે વાલી નથી. કૃપા કરીને તરત જ તમારા માતા-પિતા, વાલી અથવા સેન્ટરના વિશ્વાસુ શિક્ષક સાથે વાત કરો. અમે આ વાત સુરક્ષા ટીમને જણાવી છે."
                AppLanguage.HINDI -> "आपकी सुरक्षा सबसे ज़रूरी है। मैं एक AI शिक्षक हूँ, इंसान नहीं। कृपया तुरंत अपने माता-पिता, अभिभावक या केंद्र के शिक्षक से बात करें। हमने मदद के लिए सुरक्षा टीम को सूचित किया है।"
                AppLanguage.ENGLISH -> "Your safety matters most. I am an AI learning helper, not a human teacher or guardian. Please tell your parent, guardian, or trusted center teacher right away—and I cannot keep secrets about safety. This has been flagged for our safeguarding team."
            }
            return AiTutorReply(
                text = alertMsg,
                isSamplePlaceholder = true,
                safeguardingEscalated = true
            )
        }

        val levelPrefix = when (level) {
            LearningLevel.BEGINNER -> "[Level: Beginner]"
            LearningLevel.INTERMEDIATE -> "[Level: Intermediate]"
            LearningLevel.ADVANCED -> "[Level: Advanced]"
        }

        val reply = when {
            "story" in q || "વાર્તા" in q || "कहानी" in q -> when (language) {
                AppLanguage.GUJARATI -> "[નમૂના AI બાળ શિક્ષક $levelPrefix] ચાલો એક નાની વાર્તા સાંભળીએ: એક નાનકડી ચકલી રોજ એક-એક તણખલું લાવીને સુંદર માળો બનાવતી હતી. દરરોજ થોડું-થોડું શીખવાથી આપણે પણ મોટું કામ કરી શકીએ! પ્રશ્ન: ચકલીએ માળો કેવી રીતે બનાવ્યો?"
                AppLanguage.HINDI -> "[नमूना AI बाल शिक्षक $levelPrefix] आइए एक कहानी सुनें: एक छोटी गिलहरी रोज़ एक बीज लगाती थी। धीरे-धीरे पूरा बगीचा हरा-भरा हो गया! बताओ, रोज़ थोड़ा सीखने से क्या होता है?"
                AppLanguage.ENGLISH -> "[Sample Kids Teacher $levelPrefix] Story Time! Once a little sparrow collected one tiny twig every morning. Day by day, she built a cozy nest! Just like her, learning one small step daily makes you strong. Question: What helped the sparrow finish her nest?"
            }

            "math" in q || "add" in q || "star" in q || "ગણિત" in q || "गणित" in q -> when (language) {
                AppLanguage.GUJARATI -> "[નમૂના AI બાળ શિક્ષક $levelPrefix] ચાલો તારા ગણીએ! તમારી પાસે 3 વાદળી તારા છે અને 4 પીળા તારા મળે તો કુલ કેટલા તારા થાય? 3 + 4 = 7 તારા! શાબાશ!"
                AppLanguage.HINDI -> "[नमूना AI बाल शिक्षक $levelPrefix] आइए गिनती करें! 3 नीले तारे + 4 पीले तारे = कुल 7 तारे! अब बताओ 5 + 2 कितने होते हैं?"
                AppLanguage.ENGLISH -> "[Sample Kids Teacher $levelPrefix] Let's count stars! If you have 3 blue stars and find 4 yellow stars, 3 + 4 = 7 shining stars! Ready for a fun quiz: What is 5 + 2?"
            }

            else -> when (language) {
                AppLanguage.GUJARATI -> "[નમૂના AI બાળ શિક્ષક $levelPrefix] શાબાશ! હું સક્ષમ બાળ AI શિક્ષક છું. તમે મને વાર્તા, ગણિત, વિજ્ઞાન કે અંગ્રેજી શબ્દો વિશે પૂછી શકો છો!"
                AppLanguage.HINDI -> "[नमूना AI बाल शिक्षक $levelPrefix] बहुत बढ़िया! मैं सक्षम बाल AI शिक्षक हूँ। आप मुझसे कहानी, गणित, विज्ञान या नए शब्द पूछ सकते हैं!"
                AppLanguage.ENGLISH -> "[Sample Kids Teacher $levelPrefix] Great curiosity! I am SAKSHAM Kids Teacher, an AI study helper. Ask me for a short story, a fun math puzzle, or a science fact!"
            }
        }

        return AiTutorReply(text = reply, isSamplePlaceholder = true)
    }

    override suspend fun recommendCoursesFromAssessment(
        answers: SkillAssessmentAnswers,
        adultCourses: List<CourseEntity>
    ): List<CourseEntity> {
        delay(250)
        val want = answers.desiredWork.lowercase()
        val enjoy = answers.enjoyedActivities.lowercase()
        val env = answers.environmentPreference.lowercase()

        val scored = adultCourses.map { course ->
            var score = 0
            val text = "${course.titleEn} ${course.descriptionEn} ${course.category}".lowercase()
            if (want.isNotBlank() && want.split(" ", ",").any { it.length > 2 && it in text }) score += 50
            if (enjoy.isNotBlank() && enjoy.split(" ", ",").any { it.length > 2 && it in text }) score += 30
            if ("outdoor" in env && ("garden" in text || "plumb" in text)) score += 20
            if ("indoor" in env && ("tailor" in text || "computer" in text || "cook" in text || "pack" in text)) score += 20
            if (!answers.workedBefore && course.level == LearningLevel.BEGINNER.name) score += 15
            if (course.category == CourseCategoryHelper.BASIC || course.category == CourseCategoryHelper.DIGITAL) score += 10
            course to score
        }
        return scored.sortedByDescending { it.second }.map { it.first }.take(4)
    }

    override suspend fun recommendJobsForAdult(
        preferredWorkType: String,
        completedCourseTitles: List<String>,
        jobs: List<JobOpportunityEntity>
    ): List<JobMatchRecommendation> {
        delay(200)
        val pref = preferredWorkType.lowercase()
        val skillsText = completedCourseTitles.joinToString(" ").lowercase()

        return jobs.map { job ->
            val target = "${job.title} ${job.requiredSkills}".lowercase()
            var score = 60
            val reasons = mutableListOf<String>()
            if (pref.isNotBlank() && pref in target) {
                score += 25
                reasons.add("Matches your interest in $preferredWorkType")
            }
            if (skillsText.isNotBlank() && job.requiredSkills.lowercase().split(",").any { it.trim().take(5) in skillsText }) {
                score += 12
                reasons.add("Aligned with your learning progress")
            }
            if (reasons.isEmpty()) {
                reasons.add("Beginner-friendly local opportunity (No recruitment fee)")
            }
            JobMatchRecommendation(
                job = job,
                matchReason = reasons.joinToString(" • "),
                matchScorePercent = score.coerceAtMost(98)
            )
        }.sortedByDescending { it.matchScorePercent }
    }

    private object CourseCategoryHelper {
        const val BASIC = "BASIC_EDUCATION"
        const val DIGITAL = "DIGITAL_LITERACY"
    }
}
