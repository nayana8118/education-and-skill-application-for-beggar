package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ai.VoiceAssistant
import com.example.core.i18n.AppLanguage
import com.example.core.i18n.SakshamStrings
import com.example.data.local.*
import com.example.ui.SakshamDashboardSnapshot
import com.example.ui.components.*

@Composable
fun AdultLearnerHomeTab(
    snapshot: SakshamDashboardSnapshot,
    voiceAssistant: VoiceAssistant,
    onOpenTab: (String) -> Unit,
    onSyncOffline: () -> Unit,
    modifier: Modifier = Modifier
) {
    val user = snapshot.currentUser ?: return
    val lang = snapshot.prefs.language
    val profile = snapshot.currentLearnerProfile
    val completedLessons = snapshot.lessonProgress.count { it.learnerUserId == user.id && it.isCompleted }
    val adultCourses = snapshot.courses.filter { it.audience == "ADULT" }
    val practicals = snapshot.practicalAssessments.filter { it.learnerUserId == user.id }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            GradientMissionHeader(
                title = SakshamStrings.welcomeBack(lang, user.fullName),
                subtitle = SakshamStrings.brandTagline(lang)
            )
        }

        item {
            ReadAloudButton(
                textToSpeak = "${SakshamStrings.welcomeBack(lang, user.fullName)} ${SakshamStrings.brandTagline(lang)}",
                language = lang,
                onSpeak = voiceAssistant::speak,
                label = SakshamStrings.audioLearning(lang)
            )
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MetricTile("Lessons Done", "$completedLessons", Icons.Filled.CheckCircle, modifier = Modifier.weight(1f))
                MetricTile("Points", "${profile?.pointsEarned ?: 0}", Icons.Filled.EmojiEvents, MaterialTheme.colorScheme.secondaryContainer, MaterialTheme.colorScheme.onSecondaryContainer, modifier = Modifier.weight(1f))
                MetricTile("Streak", "${profile?.streakDays ?: 1}d", Icons.Filled.LocalFireDepartment, MaterialTheme.colorScheme.tertiaryContainer, MaterialTheme.colorScheme.onTertiaryContainer, modifier = Modifier.weight(1f))
            }
        }

        item {
            Card(shape = RoundedCornerShape(18.dp)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(SakshamStrings.continueLearning(lang), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    adultCourses.take(2).forEach { course ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(course.localizedTitle(lang), style = MaterialTheme.typography.titleMedium)
                                Text("${course.durationHours} hrs • ${if (course.isDownloadedOffline) "Saved Offline" else "Online"}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                            }
                            FilledTonalButton(onClick = { onOpenTab("learn") }, modifier = Modifier.defaultMinSize(minHeight = 48.dp)) {
                                Text("Open")
                            }
                        }
                    }
                }
            }
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = { onOpenTab("ai") },
                    modifier = Modifier.weight(1f).defaultMinSize(minHeight = 56.dp).testTag("adult_open_ai_btn")
                ) {
                    Icon(Icons.Filled.Psychology, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text(SakshamStrings.aiTeacher(lang))
                }
                FilledTonalButton(
                    onClick = { onOpenTab("skills") },
                    modifier = Modifier.weight(1f).defaultMinSize(minHeight = 56.dp).testTag("adult_open_skills_btn")
                ) {
                    Icon(Icons.Filled.Build, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("Skill Quiz")
                }
            }
        }

        if (practicals.isNotEmpty()) {
            item {
                Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Trainer Practical Verifications", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        practicals.forEach { pa ->
                            Text("• ${pa.skillArea}: ${pa.competencyStatus} (${pa.trainerFeedback})", style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
        }

        if (snapshot.pendingSyncCount > 0) {
            item {
                Button(onClick = onSyncOffline, modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp)) {
                    Text("Sync ${snapshot.pendingSyncCount} Offline Progress Items")
                }
            }
        }
    }
}

@Composable
fun ChildLearnerHomeAndModules(
    tabKey: String, // "learn", "stories", "math", "languages", "progress", "draw"
    snapshot: SakshamDashboardSnapshot,
    voiceAssistant: VoiceAssistant,
    onSelectCourseTab: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val user = snapshot.currentUser ?: return
    val lang = snapshot.prefs.language
    val profile = snapshot.currentLearnerProfile
    val childCourses = snapshot.courses.filter { it.audience == "CHILD" }
    val completedCount = snapshot.lessonProgress.count { it.learnerUserId == user.id && it.isCompleted }

    when (tabKey) {
        "draw" -> ChildDrawingCanvasScreen(modifier = modifier)
        "progress" -> {
            LazyColumn(
                modifier = modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    GradientMissionHeader(
                        title = "My Learning Stars",
                        subtitle = "Level: ${profile?.learningLevel ?: "BEGINNER"} • Protected by Guardian Consent"
                    )
                }
                item {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        MetricTile("Stars Earned", "${profile?.pointsEarned ?: 0}", Icons.Filled.Star, modifier = Modifier.weight(1f))
                        MetricTile("Lessons Done", "$completedCount", Icons.Filled.CheckCircle, MaterialTheme.colorScheme.secondaryContainer, MaterialTheme.colorScheme.onSecondaryContainer, modifier = Modifier.weight(1f))
                    }
                }
                item {
                    Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)) {
                        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Icon(Icons.Filled.VerifiedUser, contentDescription = null)
                            Text("Safe Learning Zone: No ads, no open chat with strangers, and no adult job portals.", style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
        }

        else -> {
            LazyColumn(
                modifier = modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    Card(shape = RoundedCornerShape(22.dp)) {
                        Column {
                            if (!snapshot.prefs.lowBandwidthMode) {
                                Image(
                                    painter = painterResource(R.drawable.img_kids_adventure),
                                    contentDescription = "Kids learning adventure banner",
                                    modifier = Modifier.fillMaxWidth().height(145.dp),
                                    contentScale = ContentScale.Crop
                                )
                            }
                            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    AssistChip(onClick = {}, label = { Text(SakshamStrings.childSafeBadge(lang)) })
                                    AssistChip(onClick = {}, label = { Text("Level: ${profile?.learningLevel ?: "BEGINNER"}") })
                                }
                                Text(SakshamStrings.welcomeBack(lang, user.fullName), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                                ReadAloudButton(
                                    textToSpeak = SakshamStrings.welcomeBack(lang, user.fullName),
                                    language = lang,
                                    onSpeak = voiceAssistant::speak,
                                    label = "Hear Greeting"
                                )
                            }
                        }
                    }
                }

                item {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        FilledTonalButton(onClick = { onSelectCourseTab("ai") }, modifier = Modifier.weight(1f).defaultMinSize(minHeight = 52.dp)) {
                            Icon(Icons.Filled.Face, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("Kids AI Teacher")
                        }
                        FilledTonalButton(onClick = { onSelectCourseTab("draw") }, modifier = Modifier.weight(1f).defaultMinSize(minHeight = 52.dp)) {
                            Icon(Icons.Filled.Brush, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("Drawing Pad")
                        }
                    }
                }

                item {
                    Text("Your Learning Adventures", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                }

                items(childCourses) { course ->
                    Card(
                        onClick = { onSelectCourseTab("courses") },
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(course.localizedTitle(lang), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                            Text(course.localizedDescription(lang), style = MaterialTheme.typography.bodyMedium)
                            Text("Level: ${course.level} • ${course.durationHours} hrs", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ChildDrawingCanvasScreen(modifier: Modifier = Modifier) {
    val strokes = remember { mutableStateListOf<Pair<List<Offset>, Color>>() }
    var currentPoints by remember { mutableStateOf<List<Offset>>(emptyList()) }
    var activeColor by remember { mutableStateOf(Color(0xFF1565C0)) }
    val palette = listOf(Color(0xFF1565C0), Color(0xFF2E7D32), Color(0xFFEF6C00), Color(0xFFC62828), Color(0xFF6A1B9A))

    Column(modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Drawing & Creativity Studio", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            OutlinedButton(onClick = { strokes.clear() }, modifier = Modifier.defaultMinSize(minHeight = 48.dp)) {
                Text("Clear")
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            palette.forEach { color ->
                FilledIconButton(
                    onClick = { activeColor = color },
                    colors = IconButtonDefaults.filledIconButtonColors(containerColor = color),
                    modifier = Modifier.size(48.dp)
                ) {
                    if (activeColor == color) Icon(Icons.Filled.Check, contentDescription = "Selected color", tint = Color.White)
                }
            }
        }
        Card(
            modifier = Modifier.fillMaxSize(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(activeColor) {
                        detectDragGestures(
                            onDragStart = { offset -> currentPoints = listOf(offset) },
                            onDrag = { change, _ ->
                                change.consume()
                                currentPoints = currentPoints + change.position
                            },
                            onDragEnd = {
                                if (currentPoints.isNotEmpty()) strokes.add(currentPoints to activeColor)
                                currentPoints = emptyList()
                            }
                        )
                    }
            ) {
                (strokes + (currentPoints to activeColor)).forEach { (pts, col) ->
                    if (pts.size > 1) {
                        val path = Path().apply {
                            moveTo(pts.first().x, pts.first().y)
                            pts.drop(1).forEach { lineTo(it.x, it.y) }
                        }
                        drawPath(path, color = col, style = Stroke(width = 10f, cap = StrokeCap.Round))
                    }
                }
            }
        }
    }
}

@Composable
fun GuardianPortalScreen(
    tabKey: String, // "children", "progress", "consent", "notifications"
    snapshot: SakshamDashboardSnapshot,
    notifications: List<NotificationEntity>,
    onToggleConsent: (ConsentRecordEntity, Boolean, Boolean) -> Unit,
    onUpdateNotificationPrefs: (Boolean, Boolean, Boolean, Boolean) -> Unit,
    onMarkNotificationRead: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val user = snapshot.currentUser ?: return
    val guardian = snapshot.guardians.firstOrNull { it.userId == user.id }
    val linkedIds = if (guardian != null) {
        snapshot.guardianLinks.filter { it.guardianId == guardian.id && it.isAuthorized }.map { it.childLearnerId }.toSet()
    } else emptySet()
    val linkedChildren = snapshot.allUsers.filter { it.id in linkedIds }
    val guardianConsents = if (guardian != null) {
        snapshot.consents.filter { it.guardianId == guardian.id }
    } else emptyList()

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            GradientMissionHeader(
                title = "Parent & Guardian Portal",
                subtitle = "Authorized access only to your linked children's learning progress and consent controls."
            )
        }

        when (tabKey) {
            "consent" -> {
                items(guardianConsents, key = { it.id }) { record ->
                    val childName = snapshot.allUsers.firstOrNull { it.id == record.childLearnerId }?.fullName ?: "Linked Child"
                    Card(shape = RoundedCornerShape(18.dp)) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(childName, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                            Text("Scope: ${record.consentScope}", style = MaterialTheme.typography.bodyMedium)
                            Text(
                                text = when {
                                    record.deletionRequested -> "Status: WITHDRAWN — Deletion Request Logged"
                                    record.isGranted -> "Status: CONSENT ACTIVE"
                                    else -> "Status: CONSENT PAUSED"
                                },
                                style = MaterialTheme.typography.labelLarge,
                                color = if (record.isGranted) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.error
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = { onToggleConsent(record, !record.isGranted, false) },
                                    modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                                ) {
                                    Text(if (record.isGranted) "Pause Consent" else "Grant Consent")
                                }
                                OutlinedButton(
                                    onClick = { onToggleConsent(record, false, true) },
                                    modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                                ) {
                                    Text("Withdraw & Request Deletion")
                                }
                            }
                        }
                    }
                }
            }

            "notifications" -> {
                item {
                    var nLessons by remember { mutableStateOf(snapshot.prefs.notifyLessons) }
                    var nSchedules by remember { mutableStateOf(snapshot.prefs.notifySchedules) }
                    var nGuardian by remember { mutableStateOf(snapshot.prefs.notifyGuardianReports) }
                    Card(shape = RoundedCornerShape(18.dp)) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Notification Preferences (Zero Marketing)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text("Guardian Weekly Learning Reports")
                                Switch(checked = nGuardian, onCheckedChange = { nGuardian = it })
                            }
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text("Center Attendance & Schedules")
                                Switch(checked = nSchedules, onCheckedChange = { nSchedules = it })
                            }
                            Button(
                                onClick = { onUpdateNotificationPrefs(nLessons, nSchedules, nGuardian, snapshot.prefs.notifyVolunteerUpdates) },
                                modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                            ) {
                                Text("Save Preferences")
                            }
                        }
                    }
                }
                items(notifications) { item ->
                    Card(onClick = { onMarkNotificationRead(item.id) }, shape = RoundedCornerShape(16.dp)) {
                        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(item.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(item.body, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }

            else -> {
                if (linkedChildren.isEmpty()) {
                    item { Text("No authorized children linked to this guardian account yet.") }
                } else {
                    items(linkedChildren, key = { it.id }) { child ->
                        val profile = snapshot.allProfiles.firstOrNull { it.userId == child.id }
                        val doneLessons = snapshot.lessonProgress.count { it.learnerUserId == child.id && it.isCompleted }
                        val attendanceCount = snapshot.attendance.count { it.learnerUserId == child.id && it.status == "PRESENT" }
                        Card(shape = RoundedCornerShape(18.dp)) {
                            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(child.fullName, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                                Text("Learning Level: ${profile?.learningLevel ?: "BEGINNER"}", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                                Text("Completed Lessons: $doneLessons • Stars: ${profile?.pointsEarned ?: 0} • Days Attended: $attendanceCount", style = MaterialTheme.typography.bodyMedium)
                                Text("Privacy Note: Child AI conversations do not store unrestricted transcripts.", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }
    }
}
