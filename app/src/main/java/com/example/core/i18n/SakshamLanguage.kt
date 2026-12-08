package com.example.core.i18n

enum class AppLanguage(
    val code: String,
    val nativeName: String,
    val englishName: String,
    val localeTag: String
) {
    GUJARATI("gu", "ગુજરાતી", "Gujarati", "gu-IN"),
    HINDI("hi", "हिन्दी", "Hindi", "hi-IN"),
    ENGLISH("en", "English", "English", "en-IN");

    companion object {
        fun fromCode(code: String?): AppLanguage =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: ENGLISH
    }
}

object SakshamStrings {
    fun brandTagline(lang: AppLanguage): String = when (lang) {
        AppLanguage.GUJARATI -> "શીખો. કૌશલ્ય વિકસાવો. સારું ભવિષ્ય બનાવો."
        AppLanguage.HINDI -> "सीखें। कौशल बढ़ाएं। बेहतर भविष्य बनाएं।"
        AppLanguage.ENGLISH -> "Learn. Develop Skills. Build a Better Future."
    }

    fun dignityBanner(lang: AppLanguage): String = when (lang) {
        AppLanguage.GUJARATI -> "દરેક વ્યક્તિને શીખવાની, આગળ વધવાની અને ગૌરવ સાથે જીવવાની તક મળવી જોઈએ."
        AppLanguage.HINDI -> "हर व्यक्ति को सीखने, आगे बढ़ने और सम्मान के साथ जीने का अवसर मिलना चाहिए।"
        AppLanguage.ENGLISH -> "Everyone deserves an opportunity to learn, grow and live with dignity."
    }

    fun startLearning(lang: AppLanguage): String = when (lang) {
        AppLanguage.GUJARATI -> "શીખવાનું શરૂ કરો"
        AppLanguage.HINDI -> "सीखना शुरू करें"
        AppLanguage.ENGLISH -> "Start Learning"
    }

    fun loginRegister(lang: AppLanguage): String = when (lang) {
        AppLanguage.GUJARATI -> "લોગિન / નોંધણી"
        AppLanguage.HINDI -> "लॉगिन / पंजीकरण"
        AppLanguage.ENGLISH -> "Login / Register"
    }

    fun welcomeBack(lang: AppLanguage, name: String): String = when (lang) {
        AppLanguage.GUJARATI -> "નમસ્તે, $name!"
        AppLanguage.HINDI -> "नमस्ते, $name!"
        AppLanguage.ENGLISH -> "Welcome, $name!"
    }

    fun continueLearning(lang: AppLanguage): String = when (lang) {
        AppLanguage.GUJARATI -> "શીખવાનું ચાલુ રાખો"
        AppLanguage.HINDI -> "सीखना जारी रखें"
        AppLanguage.ENGLISH -> "Continue Learning"
    }

    fun myCourses(lang: AppLanguage): String = when (lang) {
        AppLanguage.GUJARATI -> "મારા અભ્યાસક્રમો"
        AppLanguage.HINDI -> "मेरे पाठ्यक्रम"
        AppLanguage.ENGLISH -> "My Courses"
    }

    fun aiTeacher(lang: AppLanguage): String = when (lang) {
        AppLanguage.GUJARATI -> "AI શિક્ષક"
        AppLanguage.HINDI -> "AI शिक्षक"
        AppLanguage.ENGLISH -> "AI Teacher"
    }

    fun myProgress(lang: AppLanguage): String = when (lang) {
        AppLanguage.GUJARATI -> "મારી પ્રગતિ"
        AppLanguage.HINDI -> "मेरी प्रगति"
        AppLanguage.ENGLISH -> "My Progress"
    }

    fun skillsAssessment(lang: AppLanguage): String = when (lang) {
        AppLanguage.GUJARATI -> "કૌશલ્ય મૂલ્યાંકન"
        AppLanguage.HINDI -> "कौशल मूल्यांकन"
        AppLanguage.ENGLISH -> "Skill Assessment"
    }

    fun jobOpportunities(lang: AppLanguage): String = when (lang) {
        AppLanguage.GUJARATI -> "રોજગારની તકો"
        AppLanguage.HINDI -> "रोजगार के अवसर"
        AppLanguage.ENGLISH -> "Job Opportunities"
    }

    fun audioLearning(lang: AppLanguage): String = when (lang) {
        AppLanguage.GUJARATI -> "સાંભળીને શીખો"
        AppLanguage.HINDI -> "सुनकर सीखें"
        AppLanguage.ENGLISH -> "Listen & Learn"
    }

    fun offlineReady(lang: AppLanguage): String = when (lang) {
        AppLanguage.GUJARATI -> "ઇન્ટરનેટ વગર પણ ચાલે"
        AppLanguage.HINDI -> "बिना इंटरनेट भी उपलब्ध"
        AppLanguage.ENGLISH -> "Available Offline"
    }

    fun childSafeBadge(lang: AppLanguage): String = when (lang) {
        AppLanguage.GUJARATI -> "બાળ સુરક્ષા સુરક્ષિત"
        AppLanguage.HINDI -> "बाल सुरक्षा सुरक्षित"
        AppLanguage.ENGLISH -> "Child Safe Mode"
    }

    fun askAiHint(lang: AppLanguage, isChild: Boolean): String = when (lang) {
        AppLanguage.GUJARATI -> if (isChild) "AI શિક્ષકને કંઈપણ પૂછો..." else "વાંચન, ગણિત અથવા કામ વિશે પૂછો..."
        AppLanguage.HINDI -> if (isChild) "AI शिक्षक से कुछ भी पूछें..." else "पढ़ाई, गणित या कौशल के बारे में पूछें..."
        AppLanguage.ENGLISH -> if (isChild) "Ask your Kids Teacher anything..." else "Ask about reading, math, money, or skills..."
    }
}
