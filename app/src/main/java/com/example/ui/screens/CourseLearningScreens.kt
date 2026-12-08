package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ai.JobMatchRecommendation
import com.example.ai.SkillAssessmentAnswers
import com.example.ai.VoiceAssistant
import com.example.core.i18n.AppLanguage
import com.example.core.i18n.SakshamStrings
import com.example.data.local.*
import com.example.ui.SakshamDashboardSnapshot
import com.example.ui.components.*

@Composable
fun CourseCatalogAndPlayer(
    courses: List<CourseEntity>,
    allLessons: List<LessonEntity>,
    completedLessonIds: Set<String>,
    language: AppLanguage,
    voiceAssistant: VoiceAssistant,
    isChild: Boolean,
    initialCategoryFilter: String? = null,
    onToggleOfflineDownload: (CourseEntity) -> Unit,
    onCompleteLesson: (LessonEntity, Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedCourse by remember { mutableStateOf<CourseEntity?>(null) }
    var selectedCategory by remember(initialCategoryFilter) { mutableStateOf(initialCategoryFilter ?: "ALL") }

    if (selectedCourse != null) {
        BackHandler { selectedCourse = null }
        val course = courses.firstOrNull { it.id == selectedCourse?.id } ?: selectedCourse!!
        val courseLessons = allLessons.filter { it.courseId == course.id }.sortedBy { it.orderIndex }

        CourseLessonPlayer(
            course = course,
            lessons = courseLessons,
            completedLessonIds = completedLessonIds,
            language = language,
            voiceAssistant = voiceAssistant,
            onBack = { selectedCourse = null },
            onToggleOfflineDownload = { onToggleOfflineDownload(course) },
            onCompleteLesson = onCompleteLesson,
            modifier = modifier
        )
        return
    }

    val categories = remember(courses) {
        listOf("ALL") + courses.map { it.category }.distinct()
    }
    val filteredCourses = remember(courses, selectedCategory) {
        if (selectedCategory == "ALL") courses else courses.filter { it.category == selectedCategory }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = if (isChild) "Safe Learning Courses" else "Adult Education & Vocational Courses",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(categories) { cat ->
                    val label = if (cat == "ALL") "All" else CourseCategory.entries.firstOrNull { it.name == cat }?.label ?: cat
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = cat },
                        label = { Text(label) },
                        modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                    )
                }
            }
        }

        items(filteredCourses, key = { it.id }) { course ->
            val lessonsCount = allLessons.count { it.courseId == course.id }
            val doneCount = allLessons.count { it.courseId == course.id && it.id in completedLessonIds }
            Card(
                onClick = { selectedCourse = course },
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth().testTag("course_card_${course.id}")
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                text = course.localizedTitle(language),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${course.durationHours} hrs • $lessonsCount lessons • ${course.level}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        IconButton(
                            onClick = { onToggleOfflineDownload(course) },
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(
                                imageVector = if (course.isDownloadedOffline) Icons.Filled.OfflinePin else Icons.Filled.Download,
                                contentDescription = if (course.isDownloadedOffline) "Saved offline" else "Download for offline",
                                tint = if (course.isDownloadedOffline) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Text(
                        text = course.localizedDescription(language),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            if (course.isDownloadedOffline) {
                                AssistChip(onClick = {}, label = { Text(SakshamStrings.offlineReady(language)) })
                            }
                            if (course.requiresPracticalVerification) {
                                AssistChip(onClick = {}, label = { Text("Trainer Check") })
                            }
                        }
                        Text(
                            text = "$doneCount/$lessonsCount done",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                    LinearProgressIndicator(
                        progress = { if (lessonsCount == 0) 0f else doneCount.toFloat() / lessonsCount },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CourseLessonPlayer(
    course: CourseEntity,
    lessons: List<LessonEntity>,
    completedLessonIds: Set<String>,
    language: AppLanguage,
    voiceAssistant: VoiceAssistant,
    onBack: () -> Unit,
    onToggleOfflineDownload: () -> Unit,
    onCompleteLesson: (LessonEntity, Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var activeLessonIndex by remember { mutableIntStateOf(0) }
    val lesson = lessons.getOrNull(activeLessonIndex)
    var selectedAnswer by remember(lesson?.id) { mutableIntStateOf(-1) }
    var quizFeedback by remember(lesson?.id) { mutableStateOf<String?>(null) }

    Column(modifier = modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text(course.localizedTitle(language), maxLines = 1) },
            navigationIcon = {
                IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to courses")
                }
            },
            actions = {
                IconButton(onClick = onToggleOfflineDownload, modifier = Modifier.size(48.dp)) {
                    Icon(
                        imageVector = if (course.isDownloadedOffline) Icons.Filled.OfflinePin else Icons.Filled.Download,
                        contentDescription = "Toggle offline save"
                    )
                }
            }
        )

        if (lesson == null) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No lessons available yet.")
            }
            return
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                ) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Learning Objectives", style = MaterialTheme.typography.labelLarge)
                        Text(course.learningObjectives, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }

            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(lessons.indices.toList()) { idx ->
                        val lsn = lessons[idx]
                        val isDone = lsn.id in completedLessonIds
                        FilterChip(
                            selected = idx == activeLessonIndex,
                            onClick = { activeLessonIndex = idx },
                            label = { Text("Lesson ${idx + 1}" + if (isDone) " ✓" else "") },
                            modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                        )
                    }
                }
            }

            item {
                Card(shape = RoundedCornerShape(20.dp)) {
                    Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(lesson.localizedTitle(language), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Text(lesson.localizedContent(language), style = MaterialTheme.typography.bodyLarge)

                        ReadAloudButton(
                            textToSpeak = lesson.localizedAudioScript(language),
                            language = language,
                            onSpeak = voiceAssistant::speak,
                            label = SakshamStrings.audioLearning(language)
                        )

                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("Demonstration & Practice", style = MaterialTheme.typography.labelLarge)
                                Text(lesson.demoVisualHint, style = MaterialTheme.typography.bodyMedium)
                                Text(lesson.practiceActivity, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                            }
                        }

                        if (lesson.practicalRequirement.isNotBlank()) {
                            Surface(
                                color = MaterialTheme.colorScheme.tertiaryContainer,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "Practical Assessment: ${lesson.practicalRequirement}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Quiz Card
            item {
                val options = lesson.quizOptions.split("|")
                Card(shape = RoundedCornerShape(20.dp)) {
                    Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Practice Quiz", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Text(lesson.quizQuestion, style = MaterialTheme.typography.bodyLarge)

                        options.forEachIndexed { idx, opt ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                RadioButton(
                                    selected = selectedAnswer == idx,
                                    onClick = { selectedAnswer = idx }
                                )
                                Text(opt, style = MaterialTheme.typography.bodyMedium)
                            }
                        }

                        Button(
                            onClick = {
                                if (selectedAnswer < 0) {
                                    quizFeedback = "Please pick an answer first."
                                } else {
                                    val correct = selectedAnswer == lesson.quizCorrectIndex
                                    val score = if (correct) 100 else 50
                                    quizFeedback = if (correct) "Great job! Answer is right." else "Good try! Review the lesson and keep practicing."
                                    onCompleteLesson(lesson, score)
                                }
                            },
                            modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 52.dp).testTag("lesson_quiz_submit")
                        ) {
                            Text("Check Answer & Complete Lesson", fontWeight = FontWeight.Bold)
                        }

                        if (quizFeedback != null) {
                            Text(
                                text = quizFeedback!!,
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.secondary,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AdultSkillAssessmentScreen(
    snapshot: SakshamDashboardSnapshot,
    recommendedCourses: List<CourseEntity>,
    onSubmitAssessment: (SkillAssessmentAnswers) -> Unit,
    modifier: Modifier = Modifier
) {
    val user = snapshot.currentUser
    if (user?.role == UserRole.CHILD_LEARNER.name) {
        Box(modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
            Text("Skill & Employment modules are restricted to Adult Learners only.")
        }
        return
    }

    var desiredWork by remember { mutableStateOf(snapshot.currentLearnerProfile?.preferredWorkType ?: "Tailoring") }
    var workedBefore by remember { mutableStateOf(false) }
    var enjoyedActivities by remember { mutableStateOf("Working with hands, helping community") }
    var envPreference by remember { mutableStateOf(snapshot.currentLearnerProfile?.preferredIndoorOutdoor ?: "Indoor") }
    var dailyHours by remember { mutableIntStateOf(snapshot.currentLearnerProfile?.dailyHoursAvailable ?: 2) }
    var accessibilityNote by remember { mutableStateOf("Audio guidance preferred") }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            GradientMissionHeader(
                title = "Adult AI Skill Assessment",
                subtitle = "Fair, bias-free course recommendations tailored to your goals, comfort, and time."
            )
        }

        item {
            FirebaseRequiredNoticeBanner(
                notice = "AI features require Firebase — showing rule-matched sample recommendations based on your answers."
            )
        }

        item {
            Card(shape = RoundedCornerShape(18.dp)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("1. What work would you like to learn?", style = MaterialTheme.typography.labelLarge)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(listOf("Tailoring", "Cooking", "Housekeeping", "Gardening", "Electrical", "Plumbing", "Packaging", "Computer")) { work ->
                            FilterChip(
                                selected = work.equals(desiredWork, ignoreCase = true),
                                onClick = { desiredWork = work },
                                label = { Text(work) },
                                modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                            )
                        }
                    }
                    OutlinedTextField(
                        value = desiredWork,
                        onValueChange = { desiredWork = it },
                        label = { Text("Or type your work interest") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text("2. Have you worked before?", style = MaterialTheme.typography.labelLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = workedBefore, onClick = { workedBefore = true }, label = { Text("Yes") }, modifier = Modifier.defaultMinSize(minHeight = 48.dp))
                        FilterChip(selected = !workedBefore, onClick = { workedBefore = false }, label = { Text("No / First Time") }, modifier = Modifier.defaultMinSize(minHeight = 48.dp))
                    }

                    OutlinedTextField(
                        value = enjoyedActivities,
                        onValueChange = { enjoyedActivities = it },
                        label = { Text("3. What activities do you enjoy?") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text("4. Do you prefer indoor or outdoor work?", style = MaterialTheme.typography.labelLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("Indoor", "Outdoor", "Flexible").forEach { env ->
                            FilterChip(
                                selected = envPreference == env,
                                onClick = { envPreference = env },
                                label = { Text(env) },
                                modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                            )
                        }
                    }

                    Text("5. How many hours per day can you learn?", style = MaterialTheme.typography.labelLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(1, 2, 3, 4).forEach { hrs ->
                            FilterChip(
                                selected = dailyHours == hrs,
                                onClick = { dailyHours = hrs },
                                label = { Text("$hrs hr${if (hrs > 1) "s" else ""}") },
                                modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                            )
                        }
                    }

                    OutlinedTextField(
                        value = accessibilityNote,
                        onValueChange = { accessibilityNote = it },
                        label = { Text("6. Accessibility or learning comfort preference") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Button(
                        onClick = {
                            onSubmitAssessment(
                                SkillAssessmentAnswers(
                                    desiredWork = desiredWork,
                                    workedBefore = workedBefore,
                                    enjoyedActivities = enjoyedActivities,
                                    environmentPreference = envPreference,
                                    dailyHours = dailyHours,
                                    preferredLanguage = snapshot.prefs.language,
                                    accessibilityNote = accessibilityNote
                                )
                            )
                        },
                        modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 52.dp).testTag("skill_assessment_submit")
                    ) {
                        Text("Get My Recommended Courses", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        if (recommendedCourses.isNotEmpty()) {
            item {
                Text("Recommended Courses For You", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            }
            items(recommendedCourses) { course ->
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
                ) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(course.localizedTitle(snapshot.prefs.language), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(course.localizedDescription(snapshot.prefs.language), style = MaterialTheme.typography.bodyMedium)
                        Text("Duration: ${course.durationHours} hrs • Level: ${course.level}", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }
    }
}

@Composable
fun AdultEmploymentScreen(
    snapshot: SakshamDashboardSnapshot,
    jobMatches: List<JobMatchRecommendation>,
    onRefreshMatches: () -> Unit,
    onApplyJob: (JobOpportunityEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val user = snapshot.currentUser
    if (user == null || user.role == UserRole.CHILD_LEARNER.name) {
        Box(modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
            Text("Access Denied: Children are strictly isolated from adult employment and recruitment modules.")
        }
        return
    }

    LaunchedEffect(user.id, snapshot.jobs.size) {
        onRefreshMatches()
    }

    val userApps = snapshot.jobApplications.filter { it.adultLearnerUserId == user.id }
    val appliedJobIds = userApps.map { it.jobId }.toSet()

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            GradientMissionHeader(
                title = "Adult Employment Support",
                subtitle = "Zero recruitment fees allowed. Employment is never guaranteed, and all sample listings below are clearly marked [DEMO]."
            )
        }

        item {
            SampleDataBanner(
                label = "5 [DEMO SAMPLE] Employers shown below. Never mixed with live verified employers."
            )
        }

        if (userApps.isNotEmpty()) {
            item {
                Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("My Job Applications & Interviews", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        userApps.forEach { app ->
                            val jobTitle = snapshot.jobs.firstOrNull { it.id == app.jobId }?.title ?: app.jobId
                            Text("• $jobTitle — Status: ${app.status}", style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
        }

        val itemsToShow = if (jobMatches.isNotEmpty()) jobMatches else snapshot.jobs.map {
            JobMatchRecommendation(it, "Local opportunity (Zero Fee)", 70)
        }

        items(itemsToShow, key = { it.job.id }) { match ->
            val job = match.job
            val employer = snapshot.employers.firstOrNull { it.id == job.employerId }
            val alreadyApplied = job.id in appliedJobIds

            Card(shape = RoundedCornerShape(18.dp)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(job.title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                        AssistChip(
                            onClick = {},
                            label = { Text("${match.matchScorePercent}% Match") }
                        )
                    }
                    Text(
                        text = "${employer?.organizationName ?: "Employer"} • Status: ${employer?.verificationStatus ?: "DEMO"}",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text("Skills: ${job.requiredSkills}", style = MaterialTheme.typography.bodyMedium)
                    Text("Location: ${job.workLocation} • Hours: ${job.workingHours}", style = MaterialTheme.typography.bodyMedium)
                    Text("Compensation: ${job.compensationInfo}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.secondary)
                    Text("AI Match Note: ${match.matchReason}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)

                    Button(
                        onClick = { onApplyJob(job) },
                        enabled = !alreadyApplied,
                        modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp).testTag("apply_job_${job.id}")
                    ) {
                        Text(if (alreadyApplied) "Application Submitted" else "Apply (Zero Fee)")
                    }
                }
            }
        }
    }
}
