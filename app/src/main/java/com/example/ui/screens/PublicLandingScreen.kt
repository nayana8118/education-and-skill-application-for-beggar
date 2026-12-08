package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.i18n.AppLanguage
import com.example.core.i18n.SakshamStrings
import com.example.ui.SakshamDashboardSnapshot
import com.example.ui.components.LanguagePillBar
import com.example.ui.components.MetricTile
import kotlinx.coroutines.launch

@Composable
fun PublicLandingScreen(
    snapshot: SakshamDashboardSnapshot,
    onLanguageChange: (AppLanguage) -> Unit,
    onOpenAccessibility: () -> Unit,
    onNavigateToLogin: () -> Unit,
    onStartLearningPublic: () -> Unit,
    modifier: Modifier = Modifier
) {
    val lang = snapshot.prefs.language
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    val adultCount = snapshot.allUsers.count { it.role == "ADULT_LEARNER" }
    val childCount = snapshot.allUsers.count { it.role == "CHILD_LEARNER" }
    val courseCount = snapshot.courses.size
    val centerCount = snapshot.centers.size

    var contactName by remember { mutableStateOf("") }
    var contactMessage by remember { mutableStateOf("") }
    var contactSent by remember { mutableStateOf(false) }

    val navTargets = listOf(
        "Home" to 0,
        "About" to 2,
        "Adult Learning" to 3,
        "Children's Learning" to 4,
        "Skill Development" to 5,
        "Centers" to 7,
        "Contact" to 9
    )

    LazyColumn(
        state = listState,
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // 0. Brand & Navigation Bar
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Image(
                            painter = painterResource(R.drawable.img_saksham_logo),
                            contentDescription = "SAKSHAM AI logo",
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(12.dp)),
                            contentScale = ContentScale.Crop
                        )
                        Column {
                            Text(
                                text = "SAKSHAM AI",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = SakshamStrings.brandTagline(lang),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        IconButton(
                            onClick = onOpenAccessibility,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("public_accessibility_btn")
                        ) {
                            Icon(Icons.Filled.AccessibilityNew, contentDescription = "Language and accessibility options")
                        }
                        Button(
                            onClick = onNavigateToLogin,
                            modifier = Modifier
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("public_login_button")
                        ) {
                            Text(SakshamStrings.loginRegister(lang))
                        }
                    }
                }

                LanguagePillBar(current = lang, onSelect = onLanguageChange)

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(navTargets) { (label, index) ->
                        AssistChip(
                            onClick = { scope.launch { listState.animateScrollToItem(index) } },
                            label = { Text(label) },
                            modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                        )
                    }
                }
            }
        }

        // 1. Hero Section + Dignity Mission Banner
        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column {
                    if (!snapshot.prefs.lowBandwidthMode) {
                        Image(
                            painter = painterResource(R.drawable.img_hero_saksham),
                            contentDescription = "Community learners at SAKSHAM AI",
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp),
                            contentScale = ContentScale.Crop
                        )
                    }
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Text(
                                text = "\"${SakshamStrings.dignityBanner(lang)}\"",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(14.dp)
                            )
                        }

                        Text(
                            text = "Free education, practical skills, voice-first AI tutoring, and dignified livelihoods for adults and children—on personal phones, community tablets, and center desktops.",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Button(
                                onClick = onStartLearningPublic,
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minHeight = 52.dp)
                                    .testTag("start_learning_cta")
                            ) {
                                Icon(Icons.Filled.PlayArrow, contentDescription = null)
                                Spacer(Modifier.width(6.dp))
                                Text(SakshamStrings.startLearning(lang), fontWeight = FontWeight.Bold)
                            }
                            OutlinedButton(
                                onClick = onNavigateToLogin,
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 52.dp)
                                    .testTag("hero_signin_btn")
                            ) {
                                Text("Sign In")
                            }
                        }
                    }
                }
            }
        }

        // 2. Learn for Free & About Section
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Filled.VolunteerActivism, contentDescription = null, tint = MaterialTheme.colorScheme.onSecondaryContainer)
                        Text(
                            text = "Learn for Free — Built for Limited Literacy & Low Internet",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                    Text(
                        text = "Every foundational and vocational lesson is 100% free with Gujarati, Hindi, and English audio explanations, downloadable offline modules, and zero recruitment fees.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }
        }

        // 3. Adult Education Section
        item {
            SectionFeatureCard(
                title = "Adult Education & Empowerment",
                subtitle = "Basic Literacy • Money & Math • Safe Digital Payments • Financial Literacy",
                bullets = listOf(
                    "Gujarati, Hindi & Basic English reading with voice playback",
                    "Counting rupees, daily wages, and simple banking",
                    "Smartphone safety, UPI awareness, and online fraud protection",
                    "Personal AI Adult Teacher & Adult-only zero-fee job support"
                ),
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                icon = Icons.Filled.School,
                ctaLabel = "Explore Adult Learning",
                onClick = onStartLearningPublic
            )
        }

        // 4. Children's Education Section
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column {
                    if (!snapshot.prefs.lowBandwidthMode) {
                        Image(
                            painter = painterResource(R.drawable.img_kids_adventure),
                            contentDescription = "Safe children learning illustration",
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(150.dp),
                            contentScale = ContentScale.Crop
                        )
                    }
                    Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Filled.Shield, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                            Text("Children's Safe Learning Journey", style = MaterialTheme.typography.titleLarge)
                        }
                        Text(
                            text = "Age-appropriate Beginner, Intermediate & Advanced levels in Gujarati, Hindi, English, Math, Science, Stories & Drawing. Strictly protected by Guardian Consent—never exposed to job portals or open chat.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        FilledTonalButton(
                            onClick = onNavigateToLogin,
                            modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                        ) {
                            Text("Register Child via Guardian Consent")
                        }
                    }
                }
            }
        }

        // 5. Skill Development Section
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column {
                    if (!snapshot.prefs.lowBandwidthMode) {
                        Image(
                            painter = painterResource(R.drawable.img_vocational_skills),
                            contentDescription = "Vocational skill development courses",
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(150.dp),
                            contentScale = ContentScale.Crop
                        )
                    }
                    Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Practical Vocational Skill Development", style = MaterialTheme.typography.titleLarge)
                        Text(
                            text = "Tailoring • Cooking • Housekeeping • Gardening • Basic Electrical • Plumbing • Packaging • Computer Basics — with hands-on practical verification by certified human trainers.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // 6. How It Works Section
        item {
            Card(shape = RoundedCornerShape(20.dp)) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("How SAKSHAM AI Works", style = MaterialTheme.typography.titleLarge)
                    listOf(
                        "1. Join via Smartphone or Community Center Tablet with simple phone sign-in (or Guardian Consent for children).",
                        "2. Learn in Gujarati, Hindi, or English with audio read-aloud and offline downloads.",
                        "3. Practice with SAKSHAM AI Teacher and complete center trainer practical checks.",
                        "4. Adults unlock verified zero-fee job opportunities aligned with their verified skills."
                    ).forEach { step ->
                        Text(step, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }

        // 7. Community Centers Section (Live from DB)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Community Learning Centers", style = MaterialTheme.typography.titleLarge)
                snapshot.centers.forEach { center ->
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(Icons.Filled.LocationOn, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Column(Modifier.weight(1f)) {
                                Text(center.name, style = MaterialTheme.typography.titleMedium)
                                Text("${center.address} (${center.city}, ${center.state})", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("Capacity: ${center.capacity} learners • Phone: ${center.contactPhone}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.secondary)
                            }
                        }
                    }
                }
            }
        }

        // 8. Our Impact & NGO Partnership Section
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Our Social Impact (Live Platform Records)", style = MaterialTheme.typography.titleLarge)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    MetricTile("Adult Learners", "$adultCount", Icons.Filled.Person, modifier = Modifier.weight(1f))
                    MetricTile("Child Learners", "$childCount", Icons.Filled.ChildCare, MaterialTheme.colorScheme.secondaryContainer, MaterialTheme.colorScheme.onSecondaryContainer, modifier = Modifier.weight(1f))
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    MetricTile("Courses", "$courseCount", Icons.Filled.MenuBook, MaterialTheme.colorScheme.tertiaryContainer, MaterialTheme.colorScheme.onTertiaryContainer, modifier = Modifier.weight(1f))
                    MetricTile("Centers", "$centerCount", Icons.Filled.Apartment, modifier = Modifier.weight(1f))
                }

                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("NGO & Volunteer Partnership", style = MaterialTheme.typography.titleLarge)
                        Text(
                            text = "Partner NGOs and local volunteers coordinate outreach, attendance, healthcare/documentation referrals, and center workshops.",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Button(
                            onClick = onNavigateToLogin,
                            modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                        ) {
                            Text("Join as Volunteer or NGO Partner")
                        }
                    }
                }
            }
        }

        // 9. Contact & Footer Section
        item {
            Card(shape = RoundedCornerShape(20.dp)) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Contact & Center Support", style = MaterialTheme.typography.titleLarge)
                    OutlinedTextField(
                        value = contactName,
                        onValueChange = { contactName = it },
                        label = { Text("Your Name or Organization") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = contactMessage,
                        onValueChange = { contactMessage = it },
                        label = { Text("How can we help?") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 2
                    )
                    Button(
                        onClick = { if (contactName.isNotBlank() && contactMessage.isNotBlank()) contactSent = true },
                        modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                    ) {
                        Text("Send Inquiry")
                    }
                    if (contactSent) {
                        Text(
                            text = "Thank you! Your inquiry has been noted for our community support team.",
                            color = MaterialTheme.colorScheme.secondary,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                    HorizontalDivider()
                    Text(
                        text = "SAKSHAM AI • ${SakshamStrings.brandTagline(lang)} • Built with Child Safeguarding & Indian DPDP Privacy Principles.",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun SectionFeatureCard(
    title: String,
    subtitle: String,
    bullets: List<String>,
    containerColor: Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    ctaLabel: String,
    onClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor)
    ) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(icon, contentDescription = null)
                Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            }
            Text(subtitle, style = MaterialTheme.typography.labelLarge)
            bullets.forEach { bullet ->
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("•", fontWeight = FontWeight.Bold)
                    Text(bullet, style = MaterialTheme.typography.bodyMedium)
                }
            }
            Button(
                onClick = onClick,
                modifier = Modifier.defaultMinSize(minHeight = 48.dp)
            ) {
                Text(ctaLabel)
            }
        }
    }
}
