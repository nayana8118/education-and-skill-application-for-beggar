package com.example.ui.screens

import androidx.compose.foundation.Canvas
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.*
import com.example.ui.SakshamDashboardSnapshot
import com.example.ui.components.GradientMissionHeader
import com.example.ui.components.MetricTile
import com.example.ui.components.SampleDataBanner

@Composable
fun VolunteerAndNgoDashboard(
    tabKey: String, // "dashboard", "learners", "attendance", "activities"
    snapshot: SakshamDashboardSnapshot,
    onMarkAttendance: (String, String, String, String) -> Unit,
    onAddReferral: (String, String, String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    val user = snapshot.currentUser ?: return
    val centerId = user.centerId ?: snapshot.centers.firstOrNull()?.id ?: "ctr-amd"
    val center = snapshot.centers.firstOrNull { it.id == centerId }
    val volunteerRecord = snapshot.volunteers.firstOrNull { it.userId == user.id }
    val ngo = snapshot.ngos.firstOrNull { it.id == volunteerRecord?.ngoId } ?: snapshot.ngos.firstOrNull()
    val assignedLearners = snapshot.allUsers.filter {
        it.centerId == centerId && (it.role == UserRole.ADULT_LEARNER.name || it.role == UserRole.CHILD_LEARNER.name)
    }

    var referralNote by remember { mutableStateOf("") }
    var referralType by remember { mutableStateOf("HEALTHCARE") }
    var selectedLearnerId by remember(assignedLearners) { mutableStateOf(assignedLearners.firstOrNull()?.id ?: "") }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            GradientMissionHeader(
                title = "Volunteer & NGO Support",
                subtitle = "${ngo?.name ?: "NGO Partner"} • Assigned Center: ${center?.name ?: centerId}"
            )
        }

        when (tabKey) {
            "learners" -> {
                item { Text("Assigned Center Learners (Scoped Access Only)", style = MaterialTheme.typography.titleLarge) }
                items(assignedLearners, key = { it.id }) { learner ->
                    Card(shape = RoundedCornerShape(16.dp)) {
                        Row(Modifier.fillMaxWidth().padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(learner.fullName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text("Role: ${if (learner.role == UserRole.CHILD_LEARNER.name) "Child Learner" else "Adult Learner"}", style = MaterialTheme.typography.bodyMedium)
                            }
                            FilledTonalButton(
                                onClick = { onMarkAttendance(centerId, learner.id, "PRESENT", "Marked by volunteer") },
                                modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                            ) {
                                Text("Mark Present")
                            }
                        }
                    }
                }
            }

            "attendance" -> {
                item { Text("Center Attendance Log", style = MaterialTheme.typography.titleLarge) }
                items(snapshot.attendance.filter { it.centerId == centerId }) { att ->
                    val learnerName = snapshot.allUsers.firstOrNull { it.id == att.learnerUserId }?.fullName ?: att.learnerUserId
                    Card(shape = RoundedCornerShape(14.dp)) {
                        Column(Modifier.padding(12.dp)) {
                            Text("$learnerName — ${att.status}", style = MaterialTheme.typography.titleMedium)
                            Text("${att.sessionDate} • ${att.notes}", style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }

            "activities" -> {
                item {
                    Card(shape = RoundedCornerShape(18.dp)) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("Log Support Referral", style = MaterialTheme.typography.titleLarge)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf("HEALTHCARE", "HOUSING", "DOCUMENTATION", "NUTRITION").forEach { t ->
                                    FilterChip(
                                        selected = referralType == t,
                                        onClick = { referralType = t },
                                        label = { Text(t.lowercase().replaceFirstChar { it.uppercase() }) },
                                        modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                                    )
                                }
                            }
                            OutlinedTextField(
                                value = referralNote,
                                onValueChange = { referralNote = it },
                                label = { Text("Support / Referral Details") },
                                modifier = Modifier.fillMaxWidth()
                            )
                            Button(
                                onClick = {
                                    if (selectedLearnerId.isNotBlank() && referralNote.isNotBlank()) {
                                        onAddReferral(centerId, selectedLearnerId, referralType, referralNote)
                                        referralNote = ""
                                    }
                                },
                                modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                            ) {
                                Text("Submit Referral")
                            }
                        }
                    }
                }
                items(snapshot.referrals.filter { it.centerId == centerId }) { ref ->
                    Card(shape = RoundedCornerShape(14.dp)) {
                        Column(Modifier.padding(14.dp)) {
                            Text("${ref.referralType} (${ref.status})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(ref.notes, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }

            else -> {
                item {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        MetricTile("Assigned Learners", "${assignedLearners.size}", Icons.Filled.Groups, modifier = Modifier.weight(1f))
                        MetricTile("Hours Logged", "${volunteerRecord?.hoursContributed ?: 18}", Icons.Filled.Schedule, MaterialTheme.colorScheme.secondaryContainer, MaterialTheme.colorScheme.onSecondaryContainer, modifier = Modifier.weight(1f))
                    }
                }
                item {
                    Card(shape = RoundedCornerShape(18.dp)) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("NGO Partner Overview", style = MaterialTheme.typography.titleLarge)
                            Text("NGO: ${ngo?.name ?: "Partner NGO"}", style = MaterialTheme.typography.titleMedium)
                            Text("Focus: ${ngo?.focusArea ?: "Literacy & Community Outreach"}", style = MaterialTheme.typography.bodyMedium)
                            Text("Active Referrals in Center: ${snapshot.referrals.count { it.centerId == centerId }}", style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TeacherTrainerAndCenterDashboard(
    tabKey: String, // "dashboard", "learners", "courses", "assessments", "reports"
    snapshot: SakshamDashboardSnapshot,
    onMarkAttendance: (String, String, String, String) -> Unit,
    onAssignCourse: (String, String) -> Unit,
    onVerifyPractical: (String, String, String, String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    val user = snapshot.currentUser ?: return
    val isTrainer = user.role == UserRole.SKILL_TRAINER.name
    val isCenterManager = user.role == UserRole.CENTER_MANAGER.name
    val centerId = user.centerId ?: snapshot.centers.firstOrNull()?.id ?: "ctr-amd"
    val center = snapshot.centers.firstOrNull { it.id == centerId }

    val centerLearners = snapshot.allUsers.filter {
        it.centerId == centerId && (it.role == UserRole.ADULT_LEARNER.name || it.role == UserRole.CHILD_LEARNER.name)
    }
    val adultLearners = centerLearners.filter { it.role == UserRole.ADULT_LEARNER.name }

    var selectedLearnerId by remember(adultLearners) { mutableStateOf(adultLearners.firstOrNull()?.id ?: "") }
    var skillArea by remember { mutableStateOf("Straight Seam & Safety") }
    var feedback by remember { mutableStateOf("Demonstrated clean technique and safety checklist.") }
    var competencyStatus by remember { mutableStateOf("COMPETENT") }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            GradientMissionHeader(
                title = when {
                    isCenterManager -> "Community Center Portal"
                    isTrainer -> "Skill Trainer Dashboard"
                    else -> "Teacher Dashboard"
                },
                subtitle = "Center: ${center?.name ?: centerId} • Scoped strictly to authorized center records"
            )
        }

        when (tabKey) {
            "learners" -> {
                items(centerLearners, key = { it.id }) { learner ->
                    val done = snapshot.lessonProgress.count { it.learnerUserId == learner.id && it.isCompleted }
                    val isChild = learner.role == UserRole.CHILD_LEARNER.name
                    val suggestedCourse = snapshot.courses.firstOrNull {
                        it.audience == if (isChild) "CHILD" else "ADULT"
                    }
                    Card(shape = RoundedCornerShape(16.dp)) {
                        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(learner.fullName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text("Type: ${if (isChild) "Child Learner" else "Adult Learner"} • Lessons Completed: $done", style = MaterialTheme.typography.bodyMedium)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(
                                    onClick = { onMarkAttendance(centerId, learner.id, "PRESENT", "Recorded in class") },
                                    modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                                ) {
                                    Text("Present")
                                }
                                if (suggestedCourse != null) {
                                    FilledTonalButton(
                                        onClick = { onAssignCourse(learner.id, suggestedCourse.id) },
                                        modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                                    ) {
                                        Text("Assign Course")
                                    }
                                }
                            }
                        }
                    }
                }
            }

            "assessments" -> {
                if (isTrainer) {
                    item {
                        Card(shape = RoundedCornerShape(18.dp)) {
                            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text("Verify Practical Vocational Skill", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                                Text("Only qualified Skill Trainers may certify practical competency.", style = MaterialTheme.typography.bodyMedium)
                                adultLearners.forEach { al ->
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        RadioButton(selected = selectedLearnerId == al.id, onClick = { selectedLearnerId = al.id })
                                        Text(al.fullName)
                                    }
                                }
                                OutlinedTextField(value = skillArea, onValueChange = { skillArea = it }, label = { Text("Practical Skill Area") }, modifier = Modifier.fillMaxWidth())
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    FilterChip(selected = competencyStatus == "COMPETENT", onClick = { competencyStatus = "COMPETENT" }, label = { Text("Competent") }, modifier = Modifier.defaultMinSize(minHeight = 48.dp))
                                    FilterChip(selected = competencyStatus == "NEEDS_PRACTICE", onClick = { competencyStatus = "NEEDS_PRACTICE" }, label = { Text("Needs Practice") }, modifier = Modifier.defaultMinSize(minHeight = 48.dp))
                                }
                                OutlinedTextField(value = feedback, onValueChange = { feedback = it }, label = { Text("Trainer Feedback") }, modifier = Modifier.fillMaxWidth())
                                Button(
                                    onClick = {
                                        if (selectedLearnerId.isNotBlank()) {
                                            onVerifyPractical(selectedLearnerId, "crs-voc-tailor", skillArea, competencyStatus, feedback)
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 50.dp).testTag("verify_practical_submit")
                                ) {
                                    Text("Record Practical Competency")
                                }
                            }
                        }
                    }
                } else {
                    item {
                        Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer)) {
                            Text(
                                "Note: Practical vocational competency sign-off is restricted to certified Skill Trainers. Below are assessment records for your center.",
                                modifier = Modifier.padding(14.dp),
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
                items(snapshot.practicalAssessments) { pa ->
                    val name = snapshot.allUsers.firstOrNull { it.id == pa.learnerUserId }?.fullName ?: pa.learnerUserId
                    Card(shape = RoundedCornerShape(14.dp)) {
                        Column(Modifier.padding(14.dp)) {
                            Text("$name • ${pa.skillArea}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text("Status: ${pa.competencyStatus} • ${pa.trainerFeedback}", style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }

            else -> {
                item {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        MetricTile("Center Learners", "${centerLearners.size}", Icons.Filled.People, modifier = Modifier.weight(1f))
                        MetricTile("Attendance Today", "${snapshot.attendance.count { it.centerId == centerId }}", Icons.Filled.FactCheck, MaterialTheme.colorScheme.secondaryContainer, MaterialTheme.colorScheme.onSecondaryContainer, modifier = Modifier.weight(1f))
                    }
                }
                item {
                    val centerStaff = snapshot.allUsers.filter {
                        it.centerId == centerId && it.role in listOf(UserRole.VOLUNTEER.name, UserRole.TEACHER.name, UserRole.SKILL_TRAINER.name)
                    }
                    Card(shape = RoundedCornerShape(18.dp)) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("Center Staff & Volunteers (${centerStaff.size})", style = MaterialTheme.typography.titleLarge)
                            centerStaff.forEach { st ->
                                Text("• ${st.fullName} (${UserRole.entries.firstOrNull { it.name == st.role }?.displayTitle ?: st.role})", style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }
                item {
                    val centerConsents = snapshot.consents.filter { c ->
                        centerLearners.any { it.id == c.childLearnerId }
                    }
                    Card(shape = RoundedCornerShape(18.dp)) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("Guardian Consent Status (${centerConsents.size} children)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text("Active Consents: ${centerConsents.count { it.isGranted }} • Withdrawn: ${centerConsents.count { !it.isGranted }}", style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SuperAdminDashboard(
    tabKey: String, // "overview", "users", "centers", "employers", "safeguarding", "analytics"
    snapshot: SakshamDashboardSnapshot,
    onUpdateUserRole: (UserEntity, UserRole, Boolean) -> Unit,
    onVerifyEmployer: (EmployerEntity, String) -> Unit,
    onReviewSafeguarding: (SafeguardingReportEntity, String, String) -> Unit,
    onRegisterCenter: (String, String, String, String, String, Int) -> Unit,
    onCreateCourse: (String, String, String, String, String, Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val adultsCount = snapshot.allUsers.count { it.role == UserRole.ADULT_LEARNER.name }
    val childrenCount = snapshot.allUsers.count { it.role == UserRole.CHILD_LEARNER.name }
    val staffCount = snapshot.allUsers.count {
        it.role in listOf(UserRole.VOLUNTEER.name, UserRole.TEACHER.name, UserRole.SKILL_TRAINER.name)
    }

    var newCenterName by remember { mutableStateOf("") }
    var newCenterCity by remember { mutableStateOf("") }
    var newCourseTitle by remember { mutableStateOf("") }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            GradientMissionHeader(
                title = "Super Administrator Console",
                subtitle = "Platform impact, governance, safeguarding review, and audit logs (Child PII excluded from analytics)."
            )
        }

        when (tabKey) {
            "users" -> {
                item { SampleDataBanner("Manage Users, Roles & Active Status") }
                items(snapshot.allUsers, key = { it.id }) { u ->
                    Card(shape = RoundedCornerShape(16.dp)) {
                        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            val displayName = if (u.role == UserRole.CHILD_LEARNER.name) "Child Account #${u.id.takeLast(4)} (PII Protected)" else u.fullName
                            Text(displayName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text("Role: ${u.role} • Active: ${u.isActive}", style = MaterialTheme.typography.bodyMedium)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(
                                    onClick = {
                                        val r = UserRole.entries.firstOrNull { it.name == u.role } ?: UserRole.ADULT_LEARNER
                                        onUpdateUserRole(u, r, !u.isActive)
                                    },
                                    modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                                ) {
                                    Text(if (u.isActive) "Deactivate" else "Activate")
                                }
                            }
                        }
                    }
                }
            }

            "centers" -> {
                item {
                    Card(shape = RoundedCornerShape(18.dp)) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Register New Community Center", style = MaterialTheme.typography.titleLarge)
                            OutlinedTextField(value = newCenterName, onValueChange = { newCenterName = it }, label = { Text("Center Name") }, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(value = newCenterCity, onValueChange = { newCenterCity = it }, label = { Text("City") }, modifier = Modifier.fillMaxWidth())
                            Button(
                                onClick = {
                                    if (newCenterName.isNotBlank() && newCenterCity.isNotBlank()) {
                                        onRegisterCenter(newCenterName, newCenterCity, newCenterCity, "Gujarat", "$newCenterCity Main Road", 100)
                                        newCenterName = ""
                                        newCenterCity = ""
                                    }
                                },
                                modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                            ) { Text("Add Center") }
                        }
                    }
                }
                item {
                    Card(shape = RoundedCornerShape(18.dp)) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Add New Course", style = MaterialTheme.typography.titleLarge)
                            OutlinedTextField(value = newCourseTitle, onValueChange = { newCourseTitle = it }, label = { Text("Course Title (English)") }, modifier = Modifier.fillMaxWidth())
                            Button(
                                onClick = {
                                    if (newCourseTitle.isNotBlank()) {
                                        onCreateCourse(newCourseTitle, newCourseTitle, newCourseTitle, "ADULT", CourseCategory.VOCATIONAL.name, 16)
                                        newCourseTitle = ""
                                    }
                                },
                                modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                            ) { Text("Publish Adult Course") }
                        }
                    }
                }
                items(snapshot.centers) { ctr ->
                    Card(shape = RoundedCornerShape(14.dp)) {
                        Column(Modifier.padding(14.dp)) {
                            Text(ctr.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text("${ctr.city}, ${ctr.state} • Capacity ${ctr.capacity}", style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }

            "employers" -> {
                item { SampleDataBanner("Demo Employers are isolated from Verified Employers") }
                items(snapshot.employers, key = { it.id }) { emp ->
                    Card(shape = RoundedCornerShape(16.dp)) {
                        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(emp.organizationName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text("${emp.industry} • ${emp.city} • Status: ${emp.verificationStatus}", style = MaterialTheme.typography.bodyMedium)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = { onVerifyEmployer(emp, "VERIFIED") },
                                    modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                                ) { Text("Verify Employer") }
                                OutlinedButton(
                                    onClick = { onVerifyEmployer(emp, "DEMO_SAMPLE") },
                                    modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                                ) { Text("Mark Demo") }
                            }
                        }
                    }
                }
            }

            "safeguarding" -> {
                item { Text("Safeguarding Incidents & Audit Logs", style = MaterialTheme.typography.titleLarge) }
                items(snapshot.safeguardingReports, key = { it.id }) { rep ->
                    Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)) {
                        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("Severity: ${rep.severity} • Status: ${rep.status}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(rep.summary, style = MaterialTheme.typography.bodyMedium)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(onClick = { onReviewSafeguarding(rep, "UNDER_REVIEW", "Assigned to safeguarding officer") }, modifier = Modifier.defaultMinSize(minHeight = 48.dp)) {
                                    Text("Review")
                                }
                                OutlinedButton(onClick = { onReviewSafeguarding(rep, "RESOLVED", "Human safeguarding review completed") }, modifier = Modifier.defaultMinSize(minHeight = 48.dp)) {
                                    Text("Resolve")
                                }
                            }
                        }
                    }
                }
                item { Text("Recent Audit Logs", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) }
                items(snapshot.auditLogs.take(10)) { log ->
                    Text("• [${log.actorRole}] ${log.action} on ${log.targetEntity}: ${log.details}", style = MaterialTheme.typography.bodyMedium)
                }
            }

            else -> {
                item {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        MetricTile("Adults", "$adultsCount", Icons.Filled.Person, modifier = Modifier.weight(1f))
                        MetricTile("Children", "$childrenCount", Icons.Filled.ChildCare, MaterialTheme.colorScheme.secondaryContainer, MaterialTheme.colorScheme.onSecondaryContainer, modifier = Modifier.weight(1f))
                    }
                }
                item {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        MetricTile("Centers", "${snapshot.centers.size}", Icons.Filled.Apartment, MaterialTheme.colorScheme.tertiaryContainer, MaterialTheme.colorScheme.onTertiaryContainer, modifier = Modifier.weight(1f))
                        MetricTile("Staff/Vol", "$staffCount", Icons.Filled.VolunteerActivism, modifier = Modifier.weight(1f))
                    }
                }
                item {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        MetricTile("Courses", "${snapshot.courses.size}", Icons.Filled.MenuBook, modifier = Modifier.weight(1f))
                        MetricTile("Job Apps", "${snapshot.jobApplications.size}", Icons.Filled.Work, MaterialTheme.colorScheme.secondaryContainer, MaterialTheme.colorScheme.onSecondaryContainer, modifier = Modifier.weight(1f))
                    }
                }

                // Native Canvas Bar Chart 1: Participation & Outcomes
                item {
                    AdminBarChartCard(
                        title = "Participation & Impact Breakdown",
                        bars = listOf(
                            "Adults" to adultsCount.toFloat(),
                            "Children" to childrenCount.toFloat(),
                            "Practicals" to snapshot.practicalAssessments.size.toFloat(),
                            "Referrals" to snapshot.referrals.size.toFloat(),
                            "Jobs" to snapshot.jobApplications.size.toFloat()
                        )
                    )
                }

                // Native Canvas Bar Chart 2: Center Performance
                item {
                    val centerBars = snapshot.centers.map { c ->
                        val count = snapshot.allUsers.count { it.centerId == c.id }.toFloat()
                        c.city to count
                    }
                    AdminBarChartCard(
                        title = "Center-Wise Learner & Staff Enrollment",
                        bars = centerBars
                    )
                }
            }
        }
    }
}

@Composable
private fun AdminBarChartCard(
    title: String,
    bars: List<Pair<String, Float>>
) {
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    val maxVal = (bars.maxOfOrNull { it.second } ?: 1f).coerceAtLeast(1f)

    Card(shape = RoundedCornerShape(20.dp)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
            ) {
                val count = bars.size.coerceAtLeast(1)
                val slotWidth = size.width / count
                val barWidth = slotWidth * 0.48f
                bars.forEachIndexed { idx, (_, value) ->
                    val ratio = (value / maxVal).coerceIn(0.05f, 1f)
                    val barHeight = size.height * ratio
                    val x = idx * slotWidth + (slotWidth - barWidth) / 2f
                    val y = size.height - barHeight
                    drawRoundRect(
                        color = if (idx % 2 == 0) primary else secondary,
                        topLeft = Offset(x, y),
                        size = Size(barWidth, barHeight),
                        cornerRadius = CornerRadius(14f, 14f)
                    )
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                bars.forEach { (label, value) ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("${value.toInt()}", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}
