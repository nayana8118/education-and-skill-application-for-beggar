package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.core.i18n.AppLanguage
import com.example.data.local.LearningLevel
import com.example.data.local.UserEntity
import com.example.data.local.UserRole
import com.example.ui.ActionUiState
import com.example.ui.SakshamDashboardSnapshot
import com.example.ui.components.LanguagePillBar
import com.example.ui.components.SampleDataBanner

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AuthScreen(
    snapshot: SakshamDashboardSnapshot,
    actionState: ActionUiState,
    onBackToLanding: () -> Unit,
    onLoginWithPhone: (String, String) -> Unit,
    onQuickDemoLogin: (UserEntity) -> Unit,
    onRegisterAdultOrStaff: (String, String, String, UserRole, AppLanguage, String?) -> Unit,
    onRegisterChildWithConsent: (String, String, String, String, String, String, AppLanguage, LearningLevel, String?, Boolean) -> Unit,
    onLanguageChange: (AppLanguage) -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) } // 0=Login, 1=Adult/Staff Reg, 2=Child+Guardian Reg

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("SAKSHAM AI Account Access") },
                navigationIcon = {
                    IconButton(
                        onClick = onBackToLanding,
                        modifier = Modifier.size(48.dp).testTag("auth_back_btn")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to home")
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                LanguagePillBar(current = snapshot.prefs.language, onSelect = onLanguageChange)
            }

            item {
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    listOf("Phone Login", "Adult / Staff", "Child + Guardian").forEachIndexed { idx, label ->
                        SegmentedButton(
                            selected = selectedTab == idx,
                            onClick = { selectedTab = idx },
                            shape = SegmentedButtonDefaults.itemShape(index = idx, count = 3),
                            modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                        ) {
                            Text(label, maxLines = 1)
                        }
                    }
                }
            }

            if (actionState is ActionUiState.Error) {
                item {
                    Surface(
                        color = MaterialTheme.colorScheme.errorContainer,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = actionState.message,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            }

            when (selectedTab) {
                0 -> {
                    item {
                        PhoneLoginCard(
                            isLoading = actionState is ActionUiState.Loading,
                            onLogin = onLoginWithPhone
                        )
                    }
                    item {
                        SampleDataBanner(
                            label = "Quick Role-Based Testing Accounts ([Sample] Data — Passcode: 1234)"
                        )
                    }
                    val representativeUsers = UserRole.entries.mapNotNull { role ->
                        snapshot.allUsers.firstOrNull { it.role == role.name }
                    }
                    items(representativeUsers) { user ->
                        val roleTitle = UserRole.entries.firstOrNull { it.name == user.role }?.displayTitle ?: user.role
                        Card(
                            onClick = { onQuickDemoLogin(user) },
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 56.dp)
                                .testTag("quick_login_${user.role.lowercase()}")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(Modifier.weight(1f)) {
                                    Text(roleTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Text("${user.fullName} • Phone: ${user.phone}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                FilledTonalButton(onClick = { onQuickDemoLogin(user) }) {
                                    Text("Enter")
                                }
                            }
                        }
                    }
                }

                1 -> {
                    item {
                        AdultAndStaffRegistrationCard(
                            snapshot = snapshot,
                            isLoading = actionState is ActionUiState.Loading,
                            onSubmit = onRegisterAdultOrStaff
                        )
                    }
                }

                2 -> {
                    item {
                        ChildRegistrationWithConsentCard(
                            snapshot = snapshot,
                            isLoading = actionState is ActionUiState.Loading,
                            onSubmit = onRegisterChildWithConsent
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PhoneLoginCard(
    isLoading: Boolean,
    onLogin: (String, String) -> Unit
) {
    var phone by remember { mutableStateOf("9810000001") }
    var passcode by remember { mutableStateOf("1234") }

    Card(shape = RoundedCornerShape(18.dp)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Sign In with Phone Number", style = MaterialTheme.typography.titleLarge)
            Text(
                "Enter your registered phone number and 4-digit passcode.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            OutlinedTextField(
                value = phone,
                onValueChange = { phone = it },
                label = { Text("Phone Number") },
                leadingIcon = { Icon(Icons.Filled.Phone, contentDescription = null) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("login_phone_input")
            )
            OutlinedTextField(
                value = passcode,
                onValueChange = { passcode = it },
                label = { Text("4-Digit Passcode") },
                leadingIcon = { Icon(Icons.Filled.Lock, contentDescription = null) },
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("login_passcode_input")
            )
            Button(
                onClick = { onLogin(phone, passcode) },
                enabled = !isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 52.dp)
                    .testTag("login_submit_button")
            ) {
                if (isLoading) CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
                else Text("Sign In", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun AdultAndStaffRegistrationCard(
    snapshot: SakshamDashboardSnapshot,
    isLoading: Boolean,
    onSubmit: (String, String, String, UserRole, AppLanguage, String?) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var passcode by remember { mutableStateOf("1234") }
    var selectedRole by remember { mutableStateOf(UserRole.ADULT_LEARNER) }
    var selectedCenterId by remember { mutableStateOf(snapshot.centers.firstOrNull()?.id) }

    val allowedRoles = listOf(
        UserRole.ADULT_LEARNER,
        UserRole.PARENT_GUARDIAN,
        UserRole.VOLUNTEER,
        UserRole.TEACHER,
        UserRole.SKILL_TRAINER,
        UserRole.CENTER_MANAGER
    )

    Card(shape = RoundedCornerShape(18.dp)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Create Account (Adults & Center Staff)", style = MaterialTheme.typography.titleLarge)
            Text(
                "We collect only minimal details needed for learning and support. Children must be registered by a Parent or Guardian.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Full Name") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = phone,
                onValueChange = { phone = it },
                label = { Text("Phone Number") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = passcode,
                onValueChange = { passcode = it },
                label = { Text("Create 4-Digit Passcode") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Text("Select Your Role", style = MaterialTheme.typography.labelLarge)
            FlowRowCompat(allowedRoles) { role ->
                FilterChip(
                    selected = selectedRole == role,
                    onClick = { selectedRole = role },
                    label = { Text(role.displayTitle) },
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                )
            }

            Text("Community Center (Optional)", style = MaterialTheme.typography.labelLarge)
            snapshot.centers.forEach { center ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    RadioButton(
                        selected = selectedCenterId == center.id,
                        onClick = { selectedCenterId = center.id }
                    )
                    Text("${center.name} (${center.city})", style = MaterialTheme.typography.bodyMedium)
                }
            }

            Button(
                onClick = {
                    onSubmit(name, phone, passcode, selectedRole, snapshot.prefs.language, selectedCenterId)
                },
                enabled = !isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 52.dp)
                    .testTag("register_adult_submit")
            ) {
                Text("Register & Start", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun ChildRegistrationWithConsentCard(
    snapshot: SakshamDashboardSnapshot,
    isLoading: Boolean,
    onSubmit: (String, String, String, String, String, String, AppLanguage, LearningLevel, String?, Boolean) -> Unit
) {
    var guardianName by remember { mutableStateOf("") }
    var guardianPhone by remember { mutableStateOf("") }
    var relationship by remember { mutableStateOf("Mother / Father") }
    var childName by remember { mutableStateOf("") }
    var childPasscode by remember { mutableStateOf("1234") }
    var level by remember { mutableStateOf(LearningLevel.BEGINNER) }
    var consentChecked by remember { mutableStateOf(false) }

    Card(shape = RoundedCornerShape(18.dp)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Filled.VerifiedUser, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                Text("Child Learner Registration (Guardian Required)", style = MaterialTheme.typography.titleLarge)
            }
            Text(
                "To keep children safe, children cannot create unrestricted accounts alone. A verified Parent or Guardian must link and approve consent.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            OutlinedTextField(
                value = guardianName,
                onValueChange = { guardianName = it },
                label = { Text("Parent / Guardian Full Name") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = guardianPhone,
                onValueChange = { guardianPhone = it },
                label = { Text("Guardian Phone Number") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = relationship,
                onValueChange = { relationship = it },
                label = { Text("Relationship to Child") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = childName,
                onValueChange = { childName = it },
                label = { Text("Child First Name") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = childPasscode,
                onValueChange = { childPasscode = it },
                label = { Text("Child Learning PIN (4 digits)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Text("Starting Learning Level", style = MaterialTheme.typography.labelLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                LearningLevel.entries.forEach { lvl ->
                    FilterChip(
                        selected = level == lvl,
                        onClick = { level = lvl },
                        label = { Text(lvl.label) },
                        modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                    )
                }
            }

            Surface(
                color = MaterialTheme.colorScheme.secondaryContainer,
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = consentChecked,
                        onCheckedChange = { consentChecked = it },
                        modifier = Modifier.testTag("guardian_consent_checkbox")
                    )
                    Text(
                        text = "I am the authorized Parent/Guardian. I consent to age-appropriate learning and Kids AI Tutor use. No ads, no jobs module, and no raw child transcripts stored.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            Button(
                onClick = {
                    onSubmit(
                        guardianName,
                        guardianPhone,
                        "1234",
                        relationship,
                        childName,
                        childPasscode,
                        snapshot.prefs.language,
                        level,
                        snapshot.centers.firstOrNull()?.id,
                        consentChecked
                    )
                },
                enabled = !isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 52.dp)
                    .testTag("register_child_submit")
            ) {
                Text("Authorize & Create Child Profile", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun <T> FlowRowCompat(
    items: List<T>,
    content: @Composable (T) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        items.chunked(2).forEach { pair ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                pair.forEach { item ->
                    Box(Modifier.weight(1f)) { content(item) }
                }
                if (pair.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}
