package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.database.*
import com.example.ui.viewmodel.StudyViewModel
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

// --- MAIN WRAPPER SCREEN DIRECTING USER SHIFT ---

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudyMasterAppMain(viewModel: StudyViewModel) {
    val user by viewModel.currentUser.collectAsStateWithLifecycle()
    var currentScreenName by remember { mutableStateOf("home") } // home, subjects, leaderboard, doubts, etc.
    val context = LocalContext.current

    // App Open Ad Launch Overlay
    var showAppOpenAd by remember { mutableStateOf(true) }

    // Direct Integration with AI solver's isWatchingAd StateFlow
    val isWatchingAd by viewModel.isWatchingAd.collectAsStateWithLifecycle()

    Box(modifier = Modifier.fillMaxSize()) {
        if (user == null) {
            // Show Signup/Login Screen
            AuthScreen(viewModel)
        } else {
            Scaffold(
                topBar = {
                    TopAppBar(
                        title = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.MenuBook,
                                    contentDescription = "App Logo",
                                    modifier = Modifier.size(28.dp),
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = "STUDY MASTER",
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.titleMedium,
                                    letterSpacing = 2.sp
                                )
                            }
                        },
                        actions = {
                            if (user?.isAdmin == true) {
                                Badge(containerColor = MaterialTheme.colorScheme.primary, contentColor = MaterialTheme.colorScheme.onPrimary) {
                                    Text("ADMIN PANEL", modifier = Modifier.padding(2.dp))
                                }
                            } else {
                                Text(
                                    text = "${user?.targetClass}",
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(end = 8.dp),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            }
                            IconButton(
                                onClick = {
                                    viewModel.logout()
                                    Toast.makeText(context, "Logged out safely", Toast.LENGTH_SHORT).show()
                                },
                                modifier = Modifier.testTag("logout_button")
                            ) {
                                Icon(Icons.Default.Logout, contentDescription = "Logout")
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.background,
                            titleContentColor = MaterialTheme.colorScheme.primary
                        )
                    )
                },
                bottomBar = {
                    if (user?.isAdmin == false) {
                        Column {
                            HorizontalDivider(
                                color = PureWhiteText.copy(alpha = 0.05f),
                                thickness = 1.dp
                            )
                            NavigationBar(
                                containerColor = Color(0xFF0F0F0F),
                                tonalElevation = 0.dp,
                                modifier = Modifier.height(80.dp)
                            ) {
                                NavigationBarItem(
                                    selected = currentScreenName == "home",
                                    onClick = { currentScreenName = "home" },
                                    icon = { Icon(Icons.Default.Dashboard, contentDescription = "Dashboard") },
                                    label = { Text("Home", fontSize = 10.sp, fontWeight = FontWeight.SemiBold) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = PureWhiteText,
                                        selectedTextColor = PureWhiteText,
                                        unselectedIconColor = PureWhiteText.copy(alpha = 0.3f),
                                        unselectedTextColor = PureWhiteText.copy(alpha = 0.3f),
                                        indicatorColor = Color(0xFF222222)
                                    )
                                )
                                NavigationBarItem(
                                    selected = currentScreenName == "subjects",
                                    onClick = { currentScreenName = "subjects" },
                                    icon = { Icon(Icons.Default.School, contentDescription = "Subjects") },
                                    label = { Text("Study", fontSize = 10.sp, fontWeight = FontWeight.SemiBold) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = PureWhiteText,
                                        selectedTextColor = PureWhiteText,
                                        unselectedIconColor = PureWhiteText.copy(alpha = 0.3f),
                                        unselectedTextColor = PureWhiteText.copy(alpha = 0.3f),
                                        indicatorColor = Color(0xFF222222)
                                    )
                                )
                                NavigationBarItem(
                                    selected = currentScreenName == "ai_quiz",
                                    onClick = { currentScreenName = "ai_quiz" },
                                    icon = { Icon(Icons.Default.AutoAwesome, contentDescription = "AI Quiz") },
                                    label = { Text("AI Quiz", fontSize = 10.sp, fontWeight = FontWeight.SemiBold) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = PureWhiteText,
                                        selectedTextColor = PureWhiteText,
                                        unselectedIconColor = PureWhiteText.copy(alpha = 0.3f),
                                        unselectedTextColor = PureWhiteText.copy(alpha = 0.3f),
                                        indicatorColor = Color(0xFF222222)
                                    )
                                )
                                NavigationBarItem(
                                    selected = currentScreenName == "leaderboard",
                                    onClick = { currentScreenName = "leaderboard" },
                                    icon = { Icon(Icons.Default.Leaderboard, contentDescription = "Rank") },
                                    label = { Text("Rankings", fontSize = 10.sp, fontWeight = FontWeight.SemiBold) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = PureWhiteText,
                                        selectedTextColor = PureWhiteText,
                                        unselectedIconColor = PureWhiteText.copy(alpha = 0.3f),
                                        unselectedTextColor = PureWhiteText.copy(alpha = 0.3f),
                                        indicatorColor = Color(0xFF222222)
                                    )
                                )
                                NavigationBarItem(
                                    selected = currentScreenName == "offline",
                                    onClick = { currentScreenName = "offline" },
                                    icon = { Icon(Icons.Default.CloudDownload, contentDescription = "Offline Files") },
                                    label = { Text("Downloads", fontSize = 10.sp, fontWeight = FontWeight.SemiBold) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = PureWhiteText,
                                        selectedTextColor = PureWhiteText,
                                        unselectedIconColor = PureWhiteText.copy(alpha = 0.3f),
                                        unselectedTextColor = PureWhiteText.copy(alpha = 0.3f),
                                        indicatorColor = Color(0xFF222222)
                                    )
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .background(MaterialTheme.colorScheme.background)
                ) {
                    if (user?.isAdmin == true) {
                        AdminDashboardPanel(viewModel)
                    } else {
                        when (currentScreenName) {
                            "home" -> StudentDashboard(
                                viewModel = viewModel,
                                onNavigateToStudy = { currentScreenName = "subjects" }
                            )
                            "subjects" -> StudentSubjectExplorerScreen(viewModel)
                            "ai_quiz" -> StudentAiQuizScreen(viewModel)
                            "leaderboard" -> StudentLeaderboardScreen(viewModel)
                            "offline" -> StudentOfflineLibraryScreen(viewModel)
                        }
                    }
                }
            }
        }

        // App Open Ad launched on Startup (Fullscreen Dialog/Overlay)
        if (showAppOpenAd) {
            SimulatedAppOpenAdOverlay(
                adUnitId = "ca-app-pub-8067933822391581/9287328070",
                onDismiss = { showAppOpenAd = false }
            )
        }

        // Global integration with AI Doubt solver isWatchingAd StateFlow
        if (isWatchingAd) {
            val adProgressSeconds by viewModel.adProgressSeconds.collectAsStateWithLifecycle()
            SimulatedRewardedAdOverlay(
                adUnitId = "ca-app-pub-8067933822391581/1001412433",
                countdown = adProgressSeconds,
                onDismiss = {} // Dismissal is safely driven by watchAdToUnlock coroutine
            )
        }
    }
}


// --- AUTHENTICATION MODULE (LOGIN, SIGNUP, RE-PASSWORD) ---

@Composable
fun AuthScreen(viewModel: StudyViewModel) {
    var isLoginMode by remember { mutableStateOf(true) }
    var isForgotPasswordMode by remember { mutableStateOf(false) }

    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var rememberMe by remember { mutableStateOf(false) }
    var selectedClass by remember { mutableStateOf("Class 10") }

    val classes = listOf(
        "Class 6", "Class 7", "Class 8", "Class 9", "Class 10",
        "Intermediate 1st Year", "Intermediate 2nd Year"
    )

    val loginError by viewModel.loginError.collectAsStateWithLifecycle()
    val signupSuccess by viewModel.signupSuccess.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var isDropdownExpanded by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 420.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Elegant Monochromatic Graphic Logo
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(16.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.MenuBook,
                    contentDescription = "Study App",
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(44.dp)
                )
            }

            Spacer(modifier = Modifier.height(18.dp))
            Text(
                text = "Study Master",
                fontWeight = FontWeight.Bold,
                fontSize = 28.sp,
                color = MaterialTheme.colorScheme.primary,
                letterSpacing = 1.sp
            )
            Text(
                text = "Your Offline AI Learning Companion",
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.padding(bottom = 24.dp)
            )

            // Dynamic error output
            if (loginError != null) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.error.copy(alpha = 0.12f)),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error)
                ) {
                    Text(
                        text = loginError ?: "",
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(12.dp),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            if (isForgotPasswordMode) {
                // --- Forgot Password View ---
                Text(
                    text = "Recover Password",
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                Text(
                    text = "Enter your study email address to receive password instructions.",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.padding(bottom = 20.dp),
                    textAlign = TextAlign.Center
                )

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email Address") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("reset_email_input"),
                    shape = RoundedCornerShape(8.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
                )

                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = {
                        if (email.isEmpty()) {
                            Toast.makeText(context, "Please enter your email", Toast.LENGTH_SHORT).show()
                        } else {
                            viewModel.resetPassword(email) { success ->
                                if (success) {
                                    Toast.makeText(context, "Password recovery link simulation successful!", Toast.LENGTH_LONG).show()
                                    isForgotPasswordMode = false
                                } else {
                                    Toast.makeText(context, "Email study account not found.", Toast.LENGTH_SHORT).show()
                                }
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("reset_password_button"),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Text("SEND RECOVERY INFO", fontWeight = FontWeight.SemiBold)
                }

                Spacer(modifier = Modifier.height(12.dp))
                TextButton(onClick = { isForgotPasswordMode = false }) {
                    Text("Back to Login", color = MaterialTheme.colorScheme.primary)
                }

            } else if (isLoginMode) {
                // --- Login View ---
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Student/Admin Email") },
                    placeholder = { Text("admin@studymaster.com") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("login_email_input"),
                    shape = RoundedCornerShape(8.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Password") },
                    placeholder = { Text("Admin pw: PAVAN SVSS") },
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("login_password_input"),
                    shape = RoundedCornerShape(8.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(
                            checked = rememberMe,
                            onCheckedChange = { rememberMe = it },
                            modifier = Modifier.testTag("remember_me_checkbox")
                        )
                        Text("Remember Me", fontSize = 12.sp, color = MaterialTheme.colorScheme.secondary)
                    }
                    TextButton(onClick = { isForgotPasswordMode = true }) {
                        Text("Forgot Password?", fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = {
                        if (email.isEmpty() || password.isEmpty()) {
                            Toast.makeText(context, "Please complete credentials fields.", Toast.LENGTH_SHORT).show()
                        } else {
                            viewModel.login(email, password, rememberMe) { success ->
                                if (success) {
                                    Toast.makeText(context, "Welcome Study Master!", Toast.LENGTH_SHORT).show()
                                }
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("login_button"),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Text("SECURE STUDY LOGIN", fontWeight = FontWeight.Bold)
                }

                // --- Admin Quick Access Card ---
                Spacer(modifier = Modifier.height(20.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                Spacer(modifier = Modifier.height(14.dp))
                
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_login_card"),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.15f)
                    ),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Security,
                                contentDescription = "Admin Portal",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "ADMIN MANAGEMENT PORTAL",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                letterSpacing = 0.5.sp
                            )
                        }
                        
                        Spacer(modifier = Modifier.height(10.dp))
                        
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    email = "admin@studymaster.com"
                                    password = "PAVAN SVSS"
                                    Toast.makeText(context, "Admin credentials filled!", Toast.LENGTH_SHORT).show()
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(38.dp)
                                    .testTag("admin_autofill_button"),
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                                contentPadding = PaddingValues(horizontal = 4.dp)
                            ) {
                                Text("Autofill Creds", fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                            }
                            
                            Button(
                                onClick = {
                                    viewModel.login("admin@studymaster.com", "PAVAN SVSS", rememberMe) { success ->
                                        if (success) {
                                            Toast.makeText(context, "Admin logged in successfully!", Toast.LENGTH_SHORT).show()
                                        }
                                    }
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(38.dp)
                                    .testTag("quick_admin_login_button"),
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary
                                ),
                                contentPadding = PaddingValues(horizontal = 4.dp)
                            ) {
                                Text("Instant Login", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("New Scholar? ", color = MaterialTheme.colorScheme.secondary, fontSize = 13.sp)
                    TextButton(onClick = { isLoginMode = false }) {
                        Text("Signup Here", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    }
                }

            } else {
                // --- Signup View ---
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Student Full Name") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("signup_name_input"),
                    shape = RoundedCornerShape(8.dp)
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Academic Email Address") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("signup_email_input"),
                    shape = RoundedCornerShape(8.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Secure Password") },
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("signup_password_input"),
                    shape = RoundedCornerShape(8.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Standard dropdown class picker as requested: Class 6 to Inter 2nd Year
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = { isDropdownExpanded = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("class_picker_button"),
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Assigned Class: $selectedClass", color = MaterialTheme.colorScheme.secondary)
                            Icon(Icons.Default.ArrowDropDown, contentDescription = "Dropdown")
                        }
                    }
                    DropdownMenu(
                        expanded = isDropdownExpanded,
                        onDismissRequest = { isDropdownExpanded = false },
                        modifier = Modifier
                            .fillMaxWidth(0.9f)
                            .background(MaterialTheme.colorScheme.surface)
                    ) {
                        classes.forEach { className ->
                            DropdownMenuItem(
                                text = { Text(className, fontWeight = FontWeight.Bold) },
                                onClick = {
                                    selectedClass = className
                                    isDropdownExpanded = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                Button(
                    onClick = {
                        if (name.isEmpty() || email.isEmpty() || password.isEmpty()) {
                            Toast.makeText(context, "Please fill out all registration fields.", Toast.LENGTH_SHORT).show()
                        } else {
                            viewModel.signup(name, email, password, selectedClass) { success ->
                                if (success) {
                                    Toast.makeText(context, "Academic Profile configured successfully!", Toast.LENGTH_LONG).show()
                                }
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("signup_button"),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Text("CREATE ENROLLED PROFILE", fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.height(16.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Have profile? ", color = MaterialTheme.colorScheme.secondary, fontSize = 13.sp)
                    TextButton(onClick = { isLoginMode = true }) {
                        Text("Log In Now", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }
    }
}


// --- STUDENT DASHBOARD PANEL VIEW (timer, streaks, graphs, badges) ---

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StudentDashboard(
    viewModel: StudyViewModel,
    onNavigateToStudy: () -> Unit
) {
    val user by viewModel.currentUser.collectAsStateWithLifecycle()
    val goals by viewModel.studyGoals.collectAsStateWithLifecycle()
    val announcements by viewModel.announcements.collectAsStateWithLifecycle()

    // Timer States
    val timerSecsLeft by viewModel.timerTimeLeft.collectAsStateWithLifecycle()
    val timerIsRunning by viewModel.timerIsRunning.collectAsStateWithLifecycle()

    var newGoalText by remember { mutableStateOf("") }
    var newGoalIsWeekly by remember { mutableStateOf(false) }

    val context = LocalContext.current

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Welcome Header (Sleek Interface style)
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "${user?.targetClass ?: "Class 10"} • SCIENCE",
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        letterSpacing = 1.5.sp,
                        color = PureWhiteText.copy(alpha = 0.5f)
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Hello, ${user?.name}!",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 24.sp,
                        color = PureWhiteText,
                        letterSpacing = (-0.5).sp
                    )
                }
                
                // Profile Avatar with high-contrast indicator dot
                Box(contentAlignment = Alignment.TopEnd) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .background(PureWhiteText.copy(alpha = 0.1f), CircleShape)
                            .border(BorderStroke(1.dp, PureWhiteText.copy(alpha = 0.2f)), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = (user?.name ?: "S").take(1).uppercase(),
                            fontWeight = FontWeight.Bold,
                            color = PureWhiteText,
                            fontSize = 16.sp
                        )
                    }
                    // Small active dot green/white
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .background(SoftEmerald, CircleShape)
                            .border(BorderStroke(1.5.dp, BlackBackground), CircleShape)
                            .offset(x = (2).dp, y = (-2).dp)
                    )
                }
            }
        }

        // --- SPONSORED BANNER AD FOR STANDARD FREE USERS ---
        item {
            SimulatedBannerAdCard(viewModel = viewModel)
        }

        // Firebase Sync Card
        item {
            FirebaseCloudSyncCard(viewModel = viewModel, isAdmin = false)
        }

        // Stats Row (Sleek Interface Style)
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Focus container (charcoal surface + subtle border)
                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(containerColor = CharcoalSurface),
                    border = BorderStroke(1.dp, PureWhiteText.copy(alpha = 0.05f)),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "Focus",
                            style = MaterialTheme.typography.bodySmall,
                            color = PureWhiteText.copy(alpha = 0.4f),
                            fontSize = 11.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "${user?.totalStudyMinutes}m",
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 18.sp,
                            color = PureWhiteText
                        )
                    }
                }

                // Streak container (white bg, black text - high contrast premium)
                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(containerColor = PureWhiteText),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "STREAK",
                            fontWeight = FontWeight.Bold,
                            color = BlackBackground.copy(alpha = 0.6f),
                            fontSize = 9.sp,
                            letterSpacing = 1.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "${user?.studyStreak}",
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = BlackBackground
                        )
                    }
                }

                // Lessons container (charcoal surface + subtle border)
                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(containerColor = CharcoalSurface),
                    border = BorderStroke(1.dp, PureWhiteText.copy(alpha = 0.05f)),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "Lessons",
                            style = MaterialTheme.typography.bodySmall,
                            color = PureWhiteText.copy(alpha = 0.4f),
                            fontSize = 11.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "${user?.completedVideosCount}",
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 18.sp,
                            color = PureWhiteText
                        )
                    }
                }
            }
        }

        // Continue Learning Section
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Text(
                        text = "Continue Learning",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp,
                        color = PureWhiteText.copy(alpha = 0.7f)
                    )
                    Text(
                        text = "85% COMPLETED",
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp,
                        color = PureWhiteText.copy(alpha = 0.3f),
                        letterSpacing = 0.5.sp
                    )
                }
                
                Spacer(modifier = Modifier.height(10.dp))
                
                // Card layout
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp)
                        .background(Color(0xFF1A1A1A), RoundedCornerShape(24.dp))
                        .border(BorderStroke(1.dp, PureWhiteText.copy(alpha = 0.1f)), RoundedCornerShape(24.dp))
                        .clickable { onNavigateToStudy() }
                ) {
                    // Dark ambient gradient background
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                brush = androidx.compose.ui.graphics.Brush.verticalGradient(
                                    colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.8f))
                                ),
                                shape = RoundedCornerShape(24.dp)
                            )
                    )
                    
                    // Glass-morphic Play button centered
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .background(PureWhiteText.copy(alpha = 0.12f), CircleShape)
                            .border(BorderStroke(1.dp, PureWhiteText.copy(alpha = 0.25f)), CircleShape)
                            .align(Alignment.Center),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.PlayArrow,
                            contentDescription = "Play Continue",
                            tint = PureWhiteText,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    
                    // Custom overlay progress bar at the bottom
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .height(6.dp)
                            .background(PureWhiteText.copy(alpha = 0.2f))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(0.92f)
                                .background(PureWhiteText)
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Text(
                    text = "Chapter 4: Carbon & Its Compounds",
                    fontWeight = FontWeight.Medium,
                    fontSize = 15.sp,
                    color = PureWhiteText,
                    lineHeight = 18.sp
                )
                Text(
                    text = "Science • 24 mins remaining",
                    fontSize = 12.sp,
                    color = PureWhiteText.copy(alpha = 0.4f)
                )
            }
        }

        // --- INTERACTIVE POMODORO STUDY TIMER (COUNTDOWN RING) ---
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, PureWhiteText.copy(alpha = 0.05f)),
                shape = RoundedCornerShape(24.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        "POMODORO STUDY TIMER",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(
                        "Study persistently in high focus blocks of 25 minutes",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    // Timer Counter Clock
                    val mins = timerSecsLeft / 60
                    val secs = timerSecsLeft % 60
                    val timerDisplay = String.format("%02d:%02d", mins, secs)

                    Box(
                        modifier = Modifier
                            .size(150.dp)
                            .background(BlackBackground, CircleShape)
                            .border(BorderStroke(4.dp, if (timerIsRunning) SoftEmerald else PureSilver), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = timerDisplay,
                                fontWeight = FontWeight.Bold,
                                fontSize = 34.sp,
                                fontFamily = FontFamily.Monospace,
                                color = PureWhiteText
                            )
                            Text(
                                text = if (timerIsRunning) "FOCUS TICKING" else "PAUSED",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (timerIsRunning) SoftEmerald else MutedSlateText
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Button(
                            onClick = {
                                if (timerIsRunning) viewModel.pauseTimer() else viewModel.startTimer()
                            },
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.testTag("start_timer_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = if (timerIsRunning) Icons.Default.Pause else Icons.Default.PlayArrow,
                                    contentDescription = "Trigger"
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(if (timerIsRunning) "Pause focus" else "Start focus")
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        OutlinedButton(
                            onClick = { viewModel.stopTimer() },
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Text("Reset", color = MaterialTheme.colorScheme.primary)
                        }
                    }

                    // Configuration buttons
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
                    ) {
                        Text(
                            "Preset Block:",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.align(Alignment.CenterVertically)
                        )
                        PresetTimerChip("5m", 5, viewModel)
                        PresetTimerChip("15m", 15, viewModel)
                        PresetTimerChip("25m", 25, viewModel)
                        PresetTimerChip("45m", 45, viewModel)
                    }
                }
            }
        }

        // --- DAILY & WEEKLY GOALS MANAGER ---
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, PureWhiteText.copy(alpha = 0.05f)),
                shape = RoundedCornerShape(24.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        "STUDY GOALS PLANNER",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        "Set daily challenges and weekly academic assignments",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = newGoalText,
                            onValueChange = { newGoalText = it },
                            placeholder = { Text("Write new checklist item...", fontSize = 12.sp) },
                            modifier = Modifier
                                .weight(1f)
                                .height(56.dp)
                                .testTag("goal_text_input"),
                            shape = RoundedCornerShape(8.dp),
                            singleLine = true
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        IconButton(
                            onClick = {
                                if (newGoalText.isNotEmpty()) {
                                    viewModel.addNewStudyGoal(newGoalText, newGoalIsWeekly)
                                    newGoalText = ""
                                    Toast.makeText(context, "Goal added!", Toast.LENGTH_SHORT).show()
                                }
                            },
                            modifier = Modifier
                                .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(8.dp))
                                .size(48.dp)
                                .testTag("add_goal_button")
                        ) {
                            Icon(Icons.Default.Add, contentDescription = "Add Goal", tint = MaterialTheme.colorScheme.onPrimary)
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(
                            selected = !newGoalIsWeekly,
                            onClick = { newGoalIsWeekly = false },
                            modifier = Modifier.testTag("goal_type_daily")
                        )
                        Text("Daily", fontSize = 12.sp, modifier = Modifier.padding(end = 12.dp))

                        RadioButton(
                            selected = newGoalIsWeekly,
                            onClick = { newGoalIsWeekly = true },
                            modifier = Modifier.testTag("goal_type_weekly")
                        )
                        Text("Weekly Plan", fontSize = 12.sp)
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    if (goals.isEmpty()) {
                        Text(
                            "No customized goals planned. Enter tasks to track your schedule!",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.secondary,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp)
                        )
                    } else {
                        goals.forEach { g ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                    Checkbox(
                                        checked = g.isCompleted,
                                        onCheckedChange = { viewModel.toggleGoalComplete(g.id, it) },
                                        colors = CheckboxDefaults.colors(checkedColor = MaterialTheme.colorScheme.primary)
                                    )
                                    Text(
                                        text = g.goalText,
                                        fontSize = 13.sp,
                                        color = if (g.isCompleted) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary,
                                        textDecoration = if (g.isCompleted) androidx.compose.ui.text.style.TextDecoration.LineThrough else null,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Badge(
                                        containerColor = if (g.isWeekly) DarkGunmetal else PureSilver,
                                        contentColor = if (g.isWeekly) PureWhiteText else DeepObsidianText
                                    ) {
                                        Text(if (g.isWeekly) "Weekly" else "Daily", modifier = Modifier.padding(2.dp), fontSize = 9.sp)
                                    }
                                    IconButton(
                                        onClick = { viewModel.deleteGoal(g.id) },
                                        modifier = Modifier.size(36.dp)
                                    ) {
                                        Icon(Icons.Default.DeleteOutline, contentDescription = "Delete Goal", modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // --- SCHOOL/CLASS ANNOUNCEMENTS BOARD ---
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, PureWhiteText.copy(alpha = 0.05f)),
                shape = RoundedCornerShape(24.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        "ANNOUNCEMENTS BOARD",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        "Instant broadcast notifications and class guidelines",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    if (announcements.isEmpty()) {
                        Text(
                            "No broadcasts posted recently. Check back later!",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            textAlign = TextAlign.Center
                        )
                    } else {
                        announcements.forEach { a ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 6.dp)
                                    .background(MaterialTheme.colorScheme.background, RoundedCornerShape(8.dp))
                                    .border(BorderStroke(1.dp, MaterialTheme.colorScheme.outline), RoundedCornerShape(8.dp))
                                    .padding(12.dp)
                            ) {
                                Icon(
                                    Icons.Default.Announcement,
                                    contentDescription = "Alert",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = a.title,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Text(
                                            text = SimpleDateFormat("MMM d, h:mm a", Locale.getDefault()).format(Date(a.timestamp)),
                                            fontSize = 9.sp,
                                            color = MaterialTheme.colorScheme.secondary
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = a.content,
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Action Trigger Button redirection
        item {
            Button(
                onClick = onNavigateToStudy,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("launch_syllabus_view"),
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.AutoStories, contentDescription = "Syllabus")
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("START SYLLABUS LESSONS", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun PresetTimerChip(label: String, minutes: Int, viewModel: StudyViewModel) {
    AssistChip(
        onClick = { viewModel.changeTimerDuration(minutes) },
        label = { Text(label, fontSize = 11.sp, color = MaterialTheme.colorScheme.primary) }
    )
}

@Composable
fun StatChip(label: String, count: String, icon: ImageVector) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.padding(4.dp)
    ) {
        Icon(icon, contentDescription = label, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.height(4.dp))
        Text(count, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        Text(label, fontSize = 10.sp, color = MutedSlateText)
    }
}


// --- SUBJECTS EXPLORER SCREEN (CLASS-WISE FILTERS, CHAPTERS, MEDIA TILES) ---

@Composable
fun StudentSubjectExplorerScreen(viewModel: StudyViewModel) {
    val context = LocalContext.current
    val subjects by viewModel.subjects.collectAsStateWithLifecycle()
    val selectedSub by viewModel.selectedSubject.collectAsStateWithLifecycle()
    val selectedCh by viewModel.selectedChapter.collectAsStateWithLifecycle()

    val chapters by viewModel.chapters.collectAsStateWithLifecycle()
    val videos by viewModel.chapterVideos.collectAsStateWithLifecycle()
    val notes by viewModel.chapterPdfNotes.collectAsStateWithLifecycle()

    val currentPlayingVideo by viewModel.currentPlayingVideo.collectAsStateWithLifecycle()

    if (currentPlayingVideo != null) {
        // Render Full featured simulated Video Playback desk with homework quiz desk
        VideoPlayerViewScreen(viewModel)
    } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (selectedSub == null) "YOUR SUBJECTS" 
                           else if (selectedCh == null) "${selectedSub?.name} CHAPTERS"
                           else "${selectedCh?.title}",
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = MaterialTheme.colorScheme.primary
                )

                if (selectedSub != null) {
                    TextButton(
                        onClick = {
                            if (selectedCh != null) {
                                viewModel.selectChapter(selectedCh!!) // Reset back standard
                                viewModel.selectSubject(selectedSub!!) 
                            } else {
                                // Full reset
                                viewModel.logout()
                                viewModel.login("dummy", "dummy", false){} // forces reload trigger
                            }
                        }
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "Clear", modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Back")
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (selectedSub == null) {
                // --- Choose Standard Class Subjects ---
                if (subjects.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.School, contentDescription = "Locked", modifier = Modifier.size(54.dp), tint = MutedSlateText)
                            Spacer(modifier = Modifier.height(12.dp))
                            Text("No syllabus loaded for this Grade.", color = MaterialTheme.colorScheme.secondary)
                        }
                    }
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(subjects) { subject ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(130.dp)
                                    .clickable { viewModel.selectSubject(subject) }
                                    .testTag("subject_card_${subject.id}"),
                                colors = CardDefaults.cardColors(containerColor = CharcoalSurface),
                                border = BorderStroke(1.dp, PureWhiteText.copy(alpha = 0.05f)),
                                shape = RoundedCornerShape(24.dp)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(14.dp),
                                    verticalArrangement = Arrangement.SpaceBetween
                                ) {
                                    // Custom small square icon holder from Sleek Theme
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .background(PureWhiteText.copy(alpha = 0.05f), RoundedCornerShape(12.dp)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.AutoStories,
                                            contentDescription = "Book",
                                            tint = PureWhiteText,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    
                                    Column {
                                        Text(
                                            text = "Axioms & Topics",
                                            fontSize = 11.sp,
                                            color = PureWhiteText.copy(alpha = 0.5f)
                                        )
                                        Text(
                                            text = subject.name,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 15.sp,
                                            color = PureWhiteText
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            } else if (selectedCh == null) {
                // --- Show Subject Chapters ---
                if (chapters.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("No active academic chapters uploaded yet for ${selectedSub?.name}.", color = MaterialTheme.colorScheme.secondary)
                    }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(chapters) { ch ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { viewModel.selectChapter(ch) }
                                    .testTag("chapter_card_${ch.id}"),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.FolderOpen, contentDescription = "Folder", tint = MaterialTheme.colorScheme.primary)
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Text(ch.title, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    }
                                    Icon(Icons.Default.ArrowForward, contentDescription = "Pick")
                                }
                            }
                        }
                    }
                }
            } else {
                // --- Show Chapter Video Lectures & PDF revision notes ---
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    // Lectures list
                    item {
                        Text(
                            "VIDEO LECTURES",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }

                    if (videos.isEmpty()) {
                        item {
                            Text(
                                "No learning lectures uploaded yet.",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.padding(8.dp)
                            )
                        }
                    } else {
                        items(videos) { video ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { viewModel.selectVideo(video) }
                                    .testTag("video_card_${video.id}"),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                        Box(
                                            modifier = Modifier
                                                .size(48.dp)
                                                .background(BlackBackground, RoundedCornerShape(8.dp)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                Icons.Default.PlayCircleOutline,
                                                contentDescription = "Video Play",
                                                tint = PureWhiteText
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column {
                                            Text(
                                                video.title,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 13.sp,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(Icons.Default.AccessTime, contentDescription = "Time", modifier = Modifier.size(12.dp), tint = MutedSlateText)
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(
                                                    "${video.durationSeconds / 60} mins",
                                                    fontSize = 11.sp,
                                                    color = MaterialTheme.colorScheme.secondary
                                                )
                                                if (video.isCompleted) {
                                                    Spacer(modifier = Modifier.width(12.dp))
                                                    Icon(Icons.Default.CheckCircle, contentDescription = "Completed", tint = SoftEmerald, modifier = Modifier.size(14.dp))
                                                    Spacer(modifier = Modifier.width(4.dp))
                                                    Text("Watched", fontSize = 10.sp, color = SoftEmerald, fontWeight = FontWeight.Bold)
                                                }
                                            }
                                        }
                                    }
                                    Icon(
                                        imageVector = if (video.isCompleted) Icons.Default.CheckCircleOutline else Icons.Default.PlayArrow,
                                        contentDescription = "Play"
                                    )
                                }
                            }
                        }
                    }

                    // PDF Notes section
                    item {
                        Text(
                            "PDF STUDY NOTES & DOCUMENTS",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }

                    if (notes.isEmpty()) {
                        item {
                            Text(
                                "No study notes documents available.",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.padding(8.dp)
                            )
                        }
                    } else {
                        items(notes) { doc ->
                            var showNotesReader by remember { mutableStateOf(false) }

                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("pdf_notes_card_${doc.id}"),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Default.PictureAsPdf, contentDescription = "PDF", tint = CrimsonError)
                                            Spacer(modifier = Modifier.width(10.dp))
                                            Column {
                                                Text(doc.title, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                                Text(doc.fileName, fontSize = 10.sp, color = MaterialTheme.colorScheme.secondary)
                                            }
                                        }
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            if (doc.isDownloaded) {
                                                Icon(
                                                    Icons.Default.OfflinePin,
                                                    contentDescription = "Offline Cache Available",
                                                    tint = SoftEmerald,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                            } else {
                                                IconButton(
                                                    onClick = {
                                                        viewModel.downloadNotesOffline(doc.id)
                                                        Toast.makeText(context, "Notes Downloaded Offline Safely!", Toast.LENGTH_SHORT).show()
                                                    }
                                                ) {
                                                    Icon(Icons.Default.CloudDownload, contentDescription = "Download Notes", modifier = Modifier.size(20.dp))
                                                }
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(10.dp))

                                    Button(
                                        onClick = { showNotesReader = !showNotesReader },
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(8.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                                    ) {
                                        Text(if (showNotesReader) "Close Document Reader" else "Open Document Reader", fontSize = 12.sp)
                                    }

                                    AnimatedVisibility(visible = showNotesReader) {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(top = 12.dp)
                                                .background(BlackBackground, RoundedCornerShape(8.dp))
                                                .border(BorderStroke(1.dp, MaterialTheme.colorScheme.outline), RoundedCornerShape(8.dp))
                                                .padding(12.dp)
                                        ) {
                                            Text(
                                                "DOCUMENT VIEWER (OFFLINE READY)",
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 10.sp,
                                                color = SoftEmerald,
                                                letterSpacing = 1.sp
                                            )
                                            Spacer(modifier = Modifier.height(6.dp))
                                            Text(
                                                text = doc.content,
                                                fontSize = 13.sp,
                                                color = PureWhiteText,
                                                lineHeight = 18.sp
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}


// --- ACTIVE VIDEO SIMULATION PLAYER DESK (SPEEDS, NOTES, AI QUIZ DESK) ---

@Composable
fun VideoPlayerViewScreen(viewModel: StudyViewModel) {
    val context = LocalContext.current
    val video by viewModel.currentPlayingVideo.collectAsStateWithLifecycle()
    val isPlaying by viewModel.playbackIsPlaying.collectAsStateWithLifecycle()
    val playbackSecs by viewModel.playbackSeconds.collectAsStateWithLifecycle()
    val progress by viewModel.playbackProgress.collectAsStateWithLifecycle()
    val speed by viewModel.videoPlaybackSpeed.collectAsStateWithLifecycle()

    val doubts by viewModel.currentVideoDoubts.collectAsStateWithLifecycle()
    val activeQuiz by viewModel.activeQuiz.collectAsStateWithLifecycle()
    val quizQuestions by viewModel.quizQuestions.collectAsStateWithLifecycle()
    val quizLoading by viewModel.quizGenerationLoading.collectAsStateWithLifecycle()

    var doubtInput by remember { mutableStateOf("") }
    var noteInput by remember { mutableStateOf("") }

    // Quiz taking states
    var currentQuizQuestionIndex by remember { mutableStateOf(0) }
    var selectedAnswer by remember { mutableStateOf("") }
    var quizScoreState by remember { mutableStateOf(0) }
    var correctFeedbackShow by remember { mutableStateOf<Boolean?>(null) } // True = correct, False = wrong, Null = unresolved
    var quizCompletedState by remember { mutableStateOf(false) }

    // Simulated Ad watch state
    var showAdSimulatorDialog by remember { mutableStateOf(false) }
    var adCountdown by remember { mutableStateOf(5) }

    LaunchedEffect(showAdSimulatorDialog) {
        if (showAdSimulatorDialog) {
            adCountdown = 5
            while (adCountdown > 0) {
                delay(1000L)
                adCountdown--
            }
        }
    }

    LaunchedEffect(video) {
        // Load note taking state if draft exists
        video?.let {
            viewModel.triggerAiQuizForActiveVideo(it.id)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Playback Canvas representation
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = BlackBackground),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { viewModel.selectVideo(video!!) // force close playing
                        viewModel.logout()
                        viewModel.login("dummy", "dummy", false){} // refresh tree
                    }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Close Player", tint = PureWhiteText)
                    }
                    Text(
                        "VIDEO MEDIA PLAYER",
                        color = PureWhiteText,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        letterSpacing = 1.sp
                    )
                    IconButton(
                        onClick = {
                            viewModel.toggleBookmarkVideo(video?.id ?: 0, !video!!.isBookmarked)
                            Toast.makeText(context, if (video!!.isBookmarked) "Unbookmarked" else "Bookmarked!", Toast.LENGTH_SHORT).show()
                        }
                    ) {
                        Icon(
                            imageVector = if (video?.isBookmarked == true) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = "Bookmark",
                            tint = PureWhiteText
                        )
                    }
                }

                // Visual Representation of Player
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp)
                        .background(Color.DarkGray, RoundedCornerShape(8.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = if (isPlaying) Icons.Default.PauseCircle else Icons.Default.PlayCircle,
                            contentDescription = "Player Control",
                            tint = PureWhiteText,
                            modifier = Modifier
                                .size(64.dp)
                                .clickable { viewModel.togglePlayVideo() }
                                .testTag("media_play_pause")
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = if (isPlaying) "PLAYING AT ${speed}x" else "PAUSED",
                            fontWeight = FontWeight.Bold,
                            color = PureWhiteText,
                            fontSize = 11.sp,
                            letterSpacing = 1.sp
                        )
                        Text(
                            text = video?.title ?: "",
                            fontSize = 12.sp,
                            color = MutedSlateText
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Progress Bar Timeline slider
                Slider(
                    value = progress,
                    onValueChange = {}, // read only simulation
                    modifier = Modifier.fillMaxWidth()
                )

                // Timeline clocks
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    val currentMins = playbackSecs / 60
                    val currentSecs = playbackSecs % 60
                    val totalMins = video!!.durationSeconds / 60
                    val totalSecs = video!!.durationSeconds % 60

                    Text(
                        text = String.format("%02d:%02d", currentMins, currentSecs),
                        color = PureWhiteText,
                        fontSize = 11.sp
                    )
                    Text(
                        text = String.format("%02d:%02d", totalMins, totalSecs),
                        color = MutedSlateText,
                        fontSize = 11.sp
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Control panel speeds / favorites
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    SpeedPlaybackChip("0.5x", 0.5f, speed, viewModel)
                    SpeedPlaybackChip("1.0x", 1.0f, speed, viewModel)
                    SpeedPlaybackChip("1.5x", 1.5f, speed, viewModel)
                    SpeedPlaybackChip("2.0x", 2.0f, speed, viewModel)
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = {
                            viewModel.toggleFavoriteVideo(video?.id ?: 0, !video!!.isFavorite)
                            Toast.makeText(context, if (video!!.isFavorite) "Removed Favorite" else "Moved Favorites!", Toast.LENGTH_SHORT).show()
                        },
                        border = BorderStroke(1.dp, PureSilver)
                    ) {
                        Icon(
                            imageVector = if (video?.isFavorite == true) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = "Favorite",
                            tint = if (video?.isFavorite == true) CrimsonError else PureWhiteText,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Favorite", color = PureWhiteText, fontSize = 11.sp)
                    }

                    if (video?.isDownloaded == true) {
                        AssistChip(
                            onClick = {},
                            label = { Text("Available Offline", color = SoftEmerald, fontSize = 11.sp) },
                            leadingIcon = { Icon(Icons.Default.OfflinePin, contentDescription = "Active", tint = SoftEmerald, modifier = Modifier.size(16.dp)) }
                        )
                    } else {
                        Button(
                            onClick = {
                                viewModel.downloadVideoOffline(video!!.id)
                                Toast.makeText(context, "Lesson downloaded to local library cached offline!", Toast.LENGTH_SHORT).show()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = PureWhiteText, contentColor = BlackBackground)
                        ) {
                            Icon(Icons.Default.CloudDownload, contentDescription = "Down", modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("SAVE OFFLINE", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // --- EXCELLENCE BADGING / STUDY PROGRESS HIGHLIGHT ---
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    "ACADEMIC CONCEPT REFERENCE SUMMARY",
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.secondary,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = video?.conceptSummary ?: "No curriculum axioms described for this topic.",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.primary,
                    lineHeight = 17.sp
                )
            }
        }

        // --- SPONSORED BANNER AD FOR STANDARD FREE USERS ---
        SimulatedBannerAdCard(viewModel = viewModel)

        // --- AI DOUBT SOLVER - VIDEO EXPLANATION & NOTE MAKER (GEMINI DRIVEN) ---
        val user by viewModel.currentUser.collectAsStateWithLifecycle()
        val isLocked = false

        val explanation by viewModel.aiVideoExplanation.collectAsStateWithLifecycle()
        val explanationLoading by viewModel.aiVideoExplanationLoading.collectAsStateWithLifecycle()
        val notesResult by viewModel.aiVideoNotesResult.collectAsStateWithLifecycle()
        val notesLoading by viewModel.aiVideoNotesLoading.collectAsStateWithLifecycle()
        val saveNoteSuccess by viewModel.saveNoteSuccess.collectAsStateWithLifecycle()

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("ai_video_doubt_solver_card"),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, SoftEmerald.copy(alpha = 0.4f)),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = "AI doubt solver",
                            tint = SoftEmerald,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "AI DOUBT SOLVER & LECTURE EXPLAINER",
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            color = SoftEmerald,
                            letterSpacing = 1.sp
                        )
                    }

                    // Status Badge
                    Box(
                        modifier = Modifier
                            .background(
                                color = SoftEmerald.copy(alpha = 0.15f),
                                shape = RoundedCornerShape(4.dp)
                            )
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "👑 UNLIMITED AI",
                            fontWeight = FontWeight.Bold,
                            fontSize = 8.sp,
                            color = SoftEmerald
                        )
                    }
                }

                Text(
                    text = "Explain the admin uploaded video lecture in simple terms or generate comprehensive revision notes based on the lecture contents.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { viewModel.explainVideoLecture(video!!) },
                        enabled = !explanationLoading && !notesLoading,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("ai_explain_video_btn"),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("EXPLAIN VIDEO", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = { viewModel.generateNotesForVideoLecture(video!!) },
                        enabled = !explanationLoading && !notesLoading,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("ai_make_notes_btn"),
                        colors = ButtonDefaults.buttonColors(containerColor = SoftEmerald, contentColor = BlackBackground),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Book,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("MAKE NOTES", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }

                // Show loading for explanation
                if (explanationLoading) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator(modifier = Modifier.size(28.dp), color = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "AI is interpreting this video's curriculum syllabus...",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                    }
                }

                // Show loading for notes
                if (notesLoading) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator(modifier = Modifier.size(28.dp), color = SoftEmerald)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Preparing official, structured revision notebook guides...",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                    }
                }

                // Show explanation output
                explanation?.let { text ->
                    Spacer(modifier = Modifier.height(16.dp))
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f),
                                RoundedCornerShape(8.dp)
                            )
                            .border(
                                BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
                                RoundedCornerShape(8.dp)
                            )
                            .padding(12.dp)
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                        ) {
                            Text("AI COMPREHENSIVE LECTURE EXPLANATION", fontWeight = FontWeight.Bold, fontSize = 10.sp, color = MaterialTheme.colorScheme.primary)
                            IconButton(
                                onClick = { viewModel.clearAiVideoStates() },
                                modifier = Modifier.size(24.dp)
                            ) {
                                Icon(Icons.Default.Close, contentDescription = "Clear", modifier = Modifier.size(16.dp))
                            }
                        }
                        Text(
                            text = text,
                            style = MaterialTheme.typography.bodyMedium,
                            lineHeight = 20.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                // Show notes output
                notesResult?.let { text ->
                    Spacer(modifier = Modifier.height(16.dp))
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f),
                                RoundedCornerShape(8.dp)
                            )
                            .border(
                                BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
                                RoundedCornerShape(8.dp)
                            )
                            .padding(12.dp)
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                        ) {
                            Text("AI FORMULATED STUDY REFERENCE GUIDES", fontWeight = FontWeight.Bold, fontSize = 10.sp, color = SoftEmerald)
                            IconButton(
                                onClick = { viewModel.clearAiVideoStates() },
                                modifier = Modifier.size(24.dp)
                            ) {
                                Icon(Icons.Default.Close, contentDescription = "Clear", modifier = Modifier.size(16.dp))
                            }
                        }
                        Text(
                            text = text,
                            style = MaterialTheme.typography.bodyMedium,
                            lineHeight = 20.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = {
                                viewModel.saveGeneratedNotesToLocal(video!!, text)
                                Toast.makeText(context, "Successfully saved in study records!", Toast.LENGTH_SHORT).show()
                            },
                            enabled = !saveNoteSuccess,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("save_ai_notes_to_local_btn"),
                            colors = ButtonDefaults.buttonColors(containerColor = SoftEmerald, contentColor = BlackBackground),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Icon(Icons.Default.Bookmark, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (saveNoteSuccess) "SAVED IN REVISION SYSTEM!" else "SAVE TO MY OFFLINE STUDY NOTES",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        if (saveNoteSuccess) {
                            Text(
                                text = "Successfully saved! You can view this summary anytime inside your offline notes deck.",
                                style = MaterialTheme.typography.bodySmall,
                                color = SoftEmerald,
                                modifier = Modifier.padding(top = 4.dp, start = 4.dp)
                            )
                        }
                    }
                }
            }
        }

        // --- AUTOMATIC AI QUIZ SECURE HARNESS ---
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    "AI HOMEWORK CHALLENGE PORTAL",
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    color = SoftEmerald,
                    letterSpacing = 1.sp,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                if (quizLoading) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(24.dp), color = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(12.dp))
                        Text("AI generates quiz questions standard formats...", fontSize = 12.sp)
                    }
                } else if (activeQuiz != null && quizQuestions.isNotEmpty()) {
                    if (quizCompletedState) {
                        // Show Quiz Completed Score metrics
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                            Icon(Icons.Default.WorkspacePremium, contentDescription = "Pass", tint = SoftEmerald, modifier = Modifier.size(48.dp))
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("AI HOMEWORK CHALLENGE PASSED!", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            Text("Subject metrics score: $quizScoreState / ${quizQuestions.size}", fontWeight = FontWeight.Bold, color = SoftEmerald)

                            Spacer(modifier = Modifier.height(12.dp))
                            Button(
                                onClick = {
                                    // Submit result and save permanently
                                    viewModel.submitQuizTry(activeQuiz!!, quizScoreState, quizQuestions.size) {
                                        Toast.makeText(context, "Quiz scores permanent saved!", Toast.LENGTH_SHORT).show()
                                    }
                                    quizCompletedState = false
                                    selectedAnswer = ""
                                    currentQuizQuestionIndex = 0
                                    quizScoreState = 0
                                    correctFeedbackShow = null
                                },
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                            ) {
                                Text("SAVE TRYS PERMANENTLY")
                            }
                        }
                    } else {
                        // Quiz is active
                        val q = quizQuestions[currentQuizQuestionIndex]
                        Text("Question ${currentQuizQuestionIndex + 1} of ${quizQuestions.size}:", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text(q.questionText, fontSize = 14.sp, modifier = Modifier.padding(vertical = 8.dp))

                        if (q.type == "MCQ" || q.type == "TF") {
                            // Render Options
                            val opts = q.getOptions()
                            opts.forEach { opt ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp)
                                        .background(
                                            if (selectedAnswer == opt) MaterialTheme.colorScheme.outline 
                                            else MaterialTheme.colorScheme.background,
                                            RoundedCornerShape(8.dp)
                                        )
                                        .border(BorderStroke(1.dp, MaterialTheme.colorScheme.outline), RoundedCornerShape(8.dp))
                                        .clickable { selectedAnswer = opt }
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    RadioButton(
                                        selected = selectedAnswer == opt,
                                        onClick = { selectedAnswer = opt }
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(opt, fontSize = 13.sp)
                                }
                            }
                        } else {
                            // FILL or SHORT text inputs
                            OutlinedTextField(
                                value = selectedAnswer,
                                onValueChange = { selectedAnswer = it },
                                placeholder = { Text("Write your exact response here...") },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 10.dp),
                                shape = RoundedCornerShape(8.dp)
                            )
                        }

                        // Feedback Output
                        if (correctFeedbackShow != null) {
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (correctFeedbackShow == true) SoftEmerald.copy(alpha = 0.15f) 
                                                     else CrimsonError.copy(alpha = 0.15f)
                                )
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text(
                                        text = if (correctFeedbackShow == true) "CORRECT WORK!" else "INCORRECT TRIAL!",
                                        fontWeight = FontWeight.Bold,
                                        color = if (correctFeedbackShow == true) SoftEmerald else CrimsonError,
                                        fontSize = 12.sp
                                    )
                                    Text("Explanation: ${q.explanation}", fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            if (correctFeedbackShow == null) {
                                Button(
                                    onClick = {
                                        if (selectedAnswer.isEmpty()) {
                                            Toast.makeText(context, "Pick standard selected response.", Toast.LENGTH_SHORT).show()
                                        } else {
                                            val isCorrect = selectedAnswer.trim().lowercase() == q.correctAnswer.trim().lowercase()
                                            if (isCorrect) {
                                                quizScoreState++
                                            }
                                            correctFeedbackShow = isCorrect
                                        }
                                    },
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text("CHECK ANSWER")
                                }
                            } else {
                                Button(
                                    onClick = {
                                        // Advance question indexes
                                        if (currentQuizQuestionIndex + 1 < quizQuestions.size) {
                                            currentQuizQuestionIndex++
                                            selectedAnswer = ""
                                            correctFeedbackShow = null
                                        } else {
                                            quizCompletedState = true
                                        }
                                    },
                                    shape = RoundedCornerShape(8.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                                ) {
                                    Text(if (currentQuizQuestionIndex + 1 < quizQuestions.size) "NEXT QUESTION" else "COMPLETE HARNESS")
                                }
                            }
                        }
                    }
                } else {
                    Text(
                        "AI generation is locked or unavailable offline. Video completed check triggers dynamic exam modules.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
            }
        }

        // --- STUDY NOTES WRITING FIELD DESK ---
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    "DIGITAL NOTEPAD TERMINAL",
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.primary,
                    letterSpacing = 1.sp
                )
                Text(
                    "Save curriculum formulas, definitions, and remarks on sqlite safely",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                OutlinedTextField(
                    value = noteInput,
                    onValueChange = { noteInput = it },
                    placeholder = { Text("Draft active revision annotations directly...") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(84.dp)
                        .testTag("notes_input_field"),
                    shape = RoundedCornerShape(8.dp)
                )

                Spacer(modifier = Modifier.height(10.dp))
                Button(
                    onClick = {
                        if (noteInput.isEmpty()) {
                            Toast.makeText(context, "Draft can't be empty", Toast.LENGTH_SHORT).show()
                        } else {
                            viewModel.saveVideoStudyNote(video?.id ?: 0, video!!.title, noteInput)
                            Toast.makeText(context, "Revision notes recorded!", Toast.LENGTH_SHORT).show()
                            noteInput = ""
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Text("SAVE TO SECURE SQLITE")
                }
            }
        }

        // --- ACTIVE DOUBTS / HELP DESK DESK ---
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    "DOUBT CLEARANCE CONSOLE",
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.primary,
                    letterSpacing = 1.sp
                )
                Text(
                    "Post your inquiry. AI clear concepts instantly.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = doubtInput,
                        onValueChange = { doubtInput = it },
                        placeholder = { Text("Ask: Explain the axioms of gravity...", fontSize = 12.sp) },
                        modifier = Modifier
                            .weight(1f)
                            .height(56.dp)
                            .testTag("doubt_input_field"),
                        shape = RoundedCornerShape(8.dp),
                        singleLine = true
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    IconButton(
                        onClick = {
                            if (doubtInput.isNotEmpty()) {
                                viewModel.postDoubt(doubtInput)
                                doubtInput = ""
                                Toast.makeText(context, "AI processes concepts query!", Toast.LENGTH_SHORT).show()
                            }
                        },
                        modifier = Modifier
                            .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(8.dp))
                            .size(48.dp)
                    ) {
                        Icon(Icons.Default.Send, contentDescription = "Query", tint = MaterialTheme.colorScheme.onPrimary)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                if (doubts.isEmpty()) {
                    Text("No doubt entries submitted for this lecture. Submit above!", fontSize = 11.sp, color = MaterialTheme.colorScheme.secondary)
                } else {
                    doubts.forEach { d ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .background(MaterialTheme.colorScheme.background, RoundedCornerShape(8.dp))
                                .border(BorderStroke(1.dp, MaterialTheme.colorScheme.outline), RoundedCornerShape(8.dp))
                                .padding(10.dp)
                        ) {
                            Text("Q: ${d.questionText}", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("AI EXPLANATION:", fontWeight = FontWeight.Bold, fontSize = 10.sp, color = SoftEmerald)
                            Text(d.aiResponseText, fontSize = 12.sp, color = MaterialTheme.colorScheme.secondary)
                        }
                    }
                }
            }
        }
    }

    if (showAdSimulatorDialog) {
        AlertDialog(
            onDismissRequest = { /* Prevent dismiss during ad until finished */ },
            confirmButton = {
                if (adCountdown <= 0) {
                    Button(
                        onClick = {
                            viewModel.bypassCooldownByWatchingAd()
                            showAdSimulatorDialog = false
                            Toast.makeText(context, "1 Extra Free AI Explainer unlocked successfully in simulated pass!", Toast.LENGTH_LONG).show()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = SoftEmerald, contentColor = BlackBackground),
                        modifier = Modifier.testTag("claim_ad_reward_unlock_btn")
                    ) {
                        Text("CLAIM REWARD & UNLOCK")
                    }
                }
            },
            dismissButton = {
                if (adCountdown > 0) {
                    Text(
                        text = "Ad countdown: ${adCountdown}s",
                        modifier = Modifier.padding(16.dp),
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    TextButton(onClick = { showAdSimulatorDialog = false }) {
                        Text("CLOSE")
                    }
                }
            },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.OndemandVideo, contentDescription = null, tint = SoftEmerald)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("SPONSORED EDUCATION AD", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = SoftEmerald)
                }
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "This content is supported by Study Master Premium. Watch this short sponsor message to bypass the 8-hour free tier limit on this lecture!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp)
                            .background(Brush.verticalGradient(listOf(Color.DarkGray, Color.Black)), RoundedCornerShape(12.dp))
                            .border(BorderStroke(1.dp, Color.White.copy(alpha = 0.2f)), RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Default.WorkspacePremium,
                                contentDescription = "Sponsor Logo",
                                tint = SoftEmerald,
                                modifier = Modifier.size(36.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "🎓 Study Master Premium",
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                fontSize = 16.sp
                            )
                            Text(
                                text = "Get unrestricted instant explanations & custom study sheets online.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.LightGray,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 12.dp)
                            )
                        }
                    }
                }
            }
        )
    }
}

@Composable
fun SpeedPlaybackChip(label: String, targetSpeed: Float, currentSpeed: Float, viewModel: StudyViewModel) {
    ElevatedFilterChip(
        selected = currentSpeed == targetSpeed,
        onClick = { viewModel.setPlaybackSpeed(targetSpeed) },
        label = { Text(label, color = if (currentSpeed == targetSpeed) CharcoalSurface else PureWhiteText) },
        colors = FilterChipDefaults.elevatedFilterChipColors(
            selectedContainerColor = PureWhiteText,
            containerColor = Color.DarkGray
        )
    )
}


// --- LEADERBOARDS SCREEN (CLASS RANKINGS, MONTHLY, WEEKLY ACCUMULATION) ---

@Composable
fun StudentLeaderboardScreen(viewModel: StudyViewModel) {
    val users by viewModel.classLeaderboard.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            "CLASSROOM LEADERBOARD",
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            "Scholars rank based on streak metrics and total watch study minutes",
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.secondary,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Rank / Name", fontWeight = FontWeight.SemiBold, fontSize = 12.sp, color = MaterialTheme.colorScheme.secondary)
                    Text("Study Score", fontWeight = FontWeight.SemiBold, fontSize = 12.sp, color = MaterialTheme.colorScheme.secondary)
                }
            }

            if (users.isEmpty()) {
                item {
                    Text("No students currently ranked standard.", color = MaterialTheme.colorScheme.secondary, modifier = Modifier.padding(12.dp))
                }
            } else {
                itemsIndexed(users) { index, student ->
                    val rank = index + 1
                    val rankSymbol = when (rank) {
                        1 -> "🥇"
                        2 -> "🥈"
                        3 -> "🥉"
                        else -> "#$rank"
                    }

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(rankSymbol, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.width(14.dp))
                                Column {
                                    Text(student.name, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.LocalFireDepartment, contentDescription = "S", tint = SoftEmerald, modifier = Modifier.size(12.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("${student.studyStreak} Days", fontSize = 11.sp, color = MaterialTheme.colorScheme.secondary)
                                    }
                                }
                            }

                            // Calculate Score representation
                            val points = student.totalStudyMinutes * 10L + (student.studyStreak * 50L)
                            Text(
                                "$points pts",
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                fontSize = 14.sp
                            )
                        }
                    }
                }
            }
        }
    }
}


// --- STUDENT DOWNLOADS / OFFLINE LIBRARY SCREEN ---

@Composable
fun StudentOfflineLibraryScreen(viewModel: StudyViewModel) {
    val downloadedVideos by viewModel.offlineVideos.collectAsStateWithLifecycle()
    val downloadedPdfNotes by viewModel.offlinePdfNotes.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column {
            Text(
                "OFFLINE STUDY LIBRARY",
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                "Access saved lecture videos and documents safely without connection",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.secondary
            )
        }

        // Section Videos
        Text(
            "OFFLINE VIDEO LECTURES",
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.secondary
        )

        if (downloadedVideos.isEmpty()) {
            Text(
                "No videos downloaded offline. Save lectures inside Explorer to learn offline!",
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.padding(bottom = 12.dp)
            )
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(downloadedVideos) { v ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { viewModel.selectVideo(v) },
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.OfflinePin, contentDescription = "Ready", tint = SoftEmerald)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(v.title, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Text("${v.durationSeconds / 60} mins offline ready", fontSize = 11.sp, color = MaterialTheme.colorScheme.secondary)
                            }
                        }
                    }
                }
            }
        }

        // Section PDF Notes
        Text(
            "OFFLINE DOCUMENT NOTES",
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.secondary
        )

        if (downloadedPdfNotes.isEmpty()) {
            Text(
                "No documents or PDF notes cached locally.",
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.secondary
            )
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(downloadedPdfNotes) { n ->
                    var showNotesReader by remember { mutableStateOf(false) }

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.PictureAsPdf, contentDescription = "PDF", tint = CrimsonError)
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(n.title, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    Text("Downloaded Offline Ready", fontSize = 10.sp, color = SoftEmerald)
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            Button(
                                onClick = { showNotesReader = !showNotesReader },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(if (showNotesReader) "Close Offline Document" else "Read Offline Document")
                            }

                            AnimatedVisibility(visible = showNotesReader) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 10.dp)
                                        .background(BlackBackground, RoundedCornerShape(8.dp))
                                        .padding(12.dp)
                                ) {
                                    Text(n.content, fontSize = 12.sp, color = PureWhiteText, lineHeight = 16.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}


// --- EXTRAS: ADMIN CONTROLS DASHBOARD (PASSWORD PAVAN SVSS) ---

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminDashboardPanel(viewModel: StudyViewModel) {
    val activeClassFilter by viewModel.adminSelectedClass.collectAsStateWithLifecycle()
    val studentsList by viewModel.adminStudentsFlow.collectAsStateWithLifecycle()
    val fullVideos by viewModel.adminAllVideos.collectAsStateWithLifecycle()
    val doubtsList by viewModel.adminAllDoubts.collectAsStateWithLifecycle()

    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    var isExportLoading by remember { mutableStateOf(false) }
    var exportCompletedState by remember { mutableStateOf(false) }

    // Forms
    var tabSelected by remember { mutableStateOf("students") } // students, create, reports

    val classes = listOf(
        "Class 6", "Class 7", "Class 8", "Class 9", "Class 10",
        "Intermediate 1st Year", "Intermediate 2nd Year"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Firebase Cloud Sync Manager Card
        FirebaseCloudSyncCard(viewModel = viewModel, isAdmin = true)

        // Class Selector filtration
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    "ADMIN ACADEMIC CLASS MANAGER",
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.primary,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(10.dp))

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    classes.forEach { cls ->
                        ElevatedFilterChip(
                            selected = cls == activeClassFilter,
                            onClick = { viewModel.setAdminClassFilter(cls) },
                            label = { Text(cls, fontSize = 11.sp) }
                        )
                    }
                }
            }
        }

        // Sub tab navigation
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            Button(
                onClick = { tabSelected = "students" },
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (tabSelected == "students") MaterialTheme.colorScheme.primary 
                                     else Color.DarkGray
                )
            ) {
                Text("STUDENT DIRECTORY", fontSize = 11.sp)
            }
            Button(
                onClick = { tabSelected = "create" },
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (tabSelected == "create") MaterialTheme.colorScheme.primary 
                                     else Color.DarkGray
                )
            ) {
                Text("UPLOAD CONTENT", fontSize = 11.sp)
            }
            Button(
                onClick = { tabSelected = "reports" },
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (tabSelected == "reports") MaterialTheme.colorScheme.primary 
                                     else Color.DarkGray
                )
            ) {
                Text("REPORTS DESK", fontSize = 11.sp)
            }
        }

        if (tabSelected == "students") {
            // --- TAB SHOWS CLASSROOM DIRECTORY ---
            Text(
                "STUDENTS LIST IN $activeClassFilter (${studentsList.size})",
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.secondary
            )

            if (studentsList.isEmpty()) {
                Text("No students currently enrolled in class $activeClassFilter.", color = MaterialTheme.colorScheme.secondary)
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(studentsList) { student ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(student.name, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    Badge(containerColor = SoftEmerald, contentColor = PureWhiteText) {
                                        Text("Streak: ${student.studyStreak} Days", modifier = Modifier.padding(2.dp))
                                    }
                                }
                                Text("Email academic profile: ${student.email}", fontSize = 11.sp, color = MaterialTheme.colorScheme.secondary)
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Cumulative: ${student.totalStudyMinutes} focus minutes", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                    TextButton(onClick = {
                                        Toast.makeText(context, "Directing communication to ${student.name}", Toast.LENGTH_SHORT).show()
                                    }) {
                                        Text("Alert Student", color = MaterialTheme.colorScheme.primary, fontSize = 11.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } else if (tabSelected == "create") {
            // --- TAB ALLOWS VIDEO, NOTS, EXAM CREATION ---
            AdminContentUploadView(viewModel)
        } else {
            // --- TAB ANALYTICS REPORTS EXPORT CSV/EXCEL PANEL ---
            Text(
                "ADMIN REPORTS & DATA EXPORTER",
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.secondary
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        "EXPORT ANALYTICS DATABASE",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        "Compile active performance profiles, test scoring sheets, streaks, and focus metrics directly into a downloadable XLS/PDF structured archive.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )

                    if (isExportLoading) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.height(10.dp))
                            Text("Compiling enrolled standard profiles...", fontSize = 12.sp)
                        }
                    } else if (exportCompletedState) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(Icons.Default.CloudDone, contentDescription = "Done", tint = SoftEmerald, modifier = Modifier.size(48.dp))
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("ARCHIVE DOWNLOAD INITIATED", fontWeight = FontWeight.Bold)
                            Text("Export complete: study_performance_sheets.xls (PDF ready)", fontSize = 11.sp, color = SoftEmerald)

                            Spacer(modifier = Modifier.height(12.dp))
                            OutlinedButton(
                                onClick = { exportCompletedState = false },
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                            ) {
                                Text("Generate New Report Sheet", color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    } else {
                        Button(
                            onClick = {
                                coroutineScope.launch {
                                    isExportLoading = true
                                    delay(2000)
                                    isExportLoading = false
                                    exportCompletedState = true
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.DownloadForOffline, contentDescription = "Export")
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("COMPILE & EXPORT COMPLETE SHEETS")
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Aggregated student metrics lists inline
            Text("STUDENT STUDY MINUTES METRICS LOG", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = MaterialTheme.colorScheme.secondary)
            
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(studentsList) { s ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(8.dp))
                            .border(BorderStroke(1.dp, MaterialTheme.colorScheme.outline), RoundedCornerShape(8.dp))
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(s.name, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text("Class: ${s.targetClass}", fontSize = 10.sp, color = MaterialTheme.colorScheme.secondary)
                        }
                        Text("${s.totalStudyMinutes} Mins Watched", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = SoftEmerald)
                    }
                }
            }
        }
    }
}


// --- ADMINISTRATIVE CONTENT UPLOAD HARNESS FORM ---

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminContentUploadView(viewModel: StudyViewModel) {
    val activeClassFilter by viewModel.adminSelectedClass.collectAsStateWithLifecycle()
    val fullVideos by viewModel.adminAllVideos.collectAsStateWithLifecycle()

    val context = LocalContext.current

    // Forms state
    var categoryPicked by remember { mutableStateOf("lecture") } // lecture, document, announcement

    // Lecture Input Form
    var videoTitle by remember { mutableStateOf("") }
    var videoUrl by remember { mutableStateOf("https://www.w3schools.com/html/mov_bbb.mp4") }

    val videoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let {
            videoUrl = it.toString()
            Toast.makeText(context, "Local video selected successfully from mobile!", Toast.LENGTH_LONG).show()
        }
    }
    var conceptSummary by remember { mutableStateOf("") }
    var subjectIdInput by remember { mutableStateOf("1") }
    var chapterIdInput by remember { mutableStateOf("1") }

    // Doc inputs
    var docTitle by remember { mutableStateOf("") }
    var docContent by remember { mutableStateOf("") }
    var docFileName by remember { mutableStateOf("syllabus_revision.pdf") }

    // Announcements
    var annTitle by remember { mutableStateOf("") }
    var annContent by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ElevatedAssistChip(
                onClick = { categoryPicked = "lecture" },
                label = { Text("Lecture Video") },
                leadingIcon = { Icon(Icons.Default.UploadFile, contentDescription = "U") }
            )
            ElevatedAssistChip(
                onClick = { categoryPicked = "document" },
                label = { Text("PDF Revision Note") },
                leadingIcon = { Icon(Icons.Default.PictureAsPdf, contentDescription = "D") }
            )
            ElevatedAssistChip(
                onClick = { categoryPicked = "announcement" },
                label = { Text("Broadcast") },
                leadingIcon = { Icon(Icons.Default.Campaign, contentDescription = "A") }
            )
        }

        Text(
            text = "TARGET DISTRIBUTION CLASS: $activeClassFilter",
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            color = SoftEmerald
        )

        when (categoryPicked) {
            "lecture" -> {
                OutlinedTextField(
                    value = videoTitle,
                    onValueChange = { videoTitle = it },
                    label = { Text("Syllabus Lecture Title") },
                    placeholder = { Text("Mathematical Proofs") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp)
                )

                OutlinedTextField(
                    value = videoUrl,
                    onValueChange = { videoUrl = it },
                    label = { Text("Video Stream/Resource URL") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp)
                )

                Button(
                    onClick = { videoPickerLauncher.launch("video/*") },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.secondary,
                        contentColor = MaterialTheme.colorScheme.onSecondary
                    ),
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.UploadFile,
                        contentDescription = "Choose Local Video",
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("CHOOSE VIDEO FROM MOBILE RECENT/GALLERY 📱", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                }

                OutlinedTextField(
                    value = conceptSummary,
                    onValueChange = { conceptSummary = it },
                    label = { Text("Axioms & Chapter Concepts Summary (For Quiz generation)") },
                    placeholder = { Text("Axiom 1 deals with basic mathematical numbers...") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(96.dp),
                    shape = RoundedCornerShape(8.dp)
                )

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = subjectIdInput,
                        onValueChange = { subjectIdInput = it },
                        label = { Text("Subject ID") },
                        modifier = Modifier.weight(1f),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(8.dp)
                    )
                    OutlinedTextField(
                        value = chapterIdInput,
                        onValueChange = { chapterIdInput = it },
                        label = { Text("Chapter ID") },
                        modifier = Modifier.weight(1f),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(8.dp)
                    )
                }

                Button(
                    onClick = {
                        if (videoTitle.isEmpty() || conceptSummary.isEmpty()) {
                            Toast.makeText(context, "Clear target variables.", Toast.LENGTH_SHORT).show()
                        } else {
                            viewModel.adminCreateVideo(
                                title = videoTitle,
                                url = videoUrl,
                                concept = conceptSummary,
                                subjectId = subjectIdInput.toIntOrNull() ?: 1,
                                chapterId = chapterIdInput.toIntOrNull() ?: 1,
                                targetClass = activeClassFilter
                            )
                            Toast.makeText(context, "Syllabus lecture uploaded!", Toast.LENGTH_SHORT).show()
                            videoTitle = ""
                            conceptSummary = ""
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Text("UPLOAD SYLLABUS LECTURE")
                }
            }

            "document" -> {
                OutlinedTextField(
                    value = docTitle,
                    onValueChange = { docTitle = it },
                    label = { Text("Academic Document Title") },
                    placeholder = { Text("Algebra revision roadmap") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp)
                )

                OutlinedTextField(
                    value = docContent,
                    onValueChange = { docContent = it },
                    label = { Text("Revision Notes Plaintext Contents") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(110.dp),
                    shape = RoundedCornerShape(8.dp)
                )

                OutlinedTextField(
                    value = docFileName,
                    onValueChange = { docFileName = it },
                    label = { Text("Download PDF Filename") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp)
                )

                Button(
                    onClick = {
                        if (docTitle.isEmpty() || docContent.isEmpty()) {
                            Toast.makeText(context, "Fill academic doc sheets.", Toast.LENGTH_SHORT).show()
                        } else {
                            viewModel.adminCreatePdfNotes(
                                title = docTitle,
                                content = docContent,
                                fileName = docFileName,
                                subjectId = 1,
                                chapterId = 1,
                                targetClass = activeClassFilter
                            )
                            Toast.makeText(context, "PDF revision summary attached!", Toast.LENGTH_SHORT).show()
                            docTitle = ""
                            docContent = ""
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Text("ADD COMPREHENSIVE DOCUMENT")
                }
            }

            "announcement" -> {
                OutlinedTextField(
                    value = annTitle,
                    onValueChange = { annTitle = it },
                    label = { Text("Announcements Header") },
                    placeholder = { Text("Urgent Semester Examination Schedule") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp)
                )

                OutlinedTextField(
                    value = annContent,
                    onValueChange = { annContent = it },
                    label = { Text("Announcements Message details") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(96.dp),
                    shape = RoundedCornerShape(8.dp)
                )

                Button(
                    onClick = {
                        if (annTitle.isEmpty() || annContent.isEmpty()) {
                            Toast.makeText(context, "Incomplete notification fields.", Toast.LENGTH_SHORT).show()
                        } else {
                            viewModel.adminSendAnnouncement(
                                title = annTitle,
                                content = annContent,
                                targetClass = activeClassFilter
                            )
                            Toast.makeText(context, "Class guidelines broadcast posted!", Toast.LENGTH_SHORT).show()
                            annTitle = ""
                            annContent = ""
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Text("BROADCAST MESSAGE NOW")
                }
            }
        }
    }
}

// --- STUDENT REAL-TIME AI QUIZ & STUDY ENGINE ---

@Composable
fun StudentAiQuizScreen(viewModel: StudyViewModel) {
    val context = LocalContext.current
    val customAiStudyQuiz by viewModel.customAiStudyQuiz.collectAsStateWithLifecycle()
    val customAiQuizLoading by viewModel.customAiQuizLoading.collectAsStateWithLifecycle()
    val customAiQuizError by viewModel.customAiQuizError.collectAsStateWithLifecycle()

    var topicInput by remember { mutableStateOf("") }
    
    // Manage current step inside custom quiz:
    // 0 = Input screen
    // 1 = Reading Pane (Study notes)
    // 2 = Active MCQs play
    // 3 = Summary scoreboard review
    var currentStep by remember { mutableStateOf(0) }
    var currentQuestionIdx by remember { mutableStateOf(0) }
    var selectedOption by remember { mutableStateOf<String?>(null) }
    var isAnswerSubmitted by remember { mutableStateOf(false) }
    var score by remember { mutableStateOf(0) }
    
    val userAnswers = remember { mutableStateListOf<String?>() }
    var showInterstitialAd by remember { mutableStateOf(false) }

    val currentUserState by viewModel.currentUser.collectAsStateWithLifecycle()

    LaunchedEffect(customAiStudyQuiz) {
        if (customAiStudyQuiz != null) {
            currentStep = 1
            currentQuestionIdx = 0
            selectedOption = null
            isAnswerSubmitted = false
            score = 0
            userAnswers.clear()
        } else {
            currentStep = 0
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        when (currentStep) {
            0 -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.12f)
                        ),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = "AI Generation",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(52.dp)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "Instant AI Study Portal",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Enter any topic below. Study Master AI will instantly synthesize rich learning materials and generate a custom MCQ assessment to test your recall!",
                                style = MaterialTheme.typography.bodyMedium,
                                textAlign = TextAlign.Center,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 8.dp)
                            )
                        }
                    }

                    OutlinedTextField(
                        value = topicInput,
                        onValueChange = { topicInput = it },
                        label = { Text("What topic are you studying today?") },
                        placeholder = { Text("e.g. Photosynthesis, French Revolution, Trigonometry...") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("ai_quiz_topic_input"),
                        shape = RoundedCornerShape(12.dp),
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.MenuBook,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                        },
                        trailingIcon = {
                            if (topicInput.isNotEmpty()) {
                                IconButton(onClick = { topicInput = "" }) {
                                    Icon(imageVector = Icons.Default.Cancel, contentDescription = "Clear")
                                }
                            }
                        },
                        singleLine = true
                    )

                    if (customAiQuizError != null) {
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.2f)
                            ),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.error),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Cancel,
                                    contentDescription = "Error",
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = customAiQuizError ?: "Unknown generation failure.",
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "RECOMMENDED STUDY TOPICS",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            letterSpacing = 1.sp
                        )
                        
                        val recommended = listOf(
                            "Cell Structure & Functions",
                            "Newton's Three Laws of Motion",
                            "Active Recall Study Methods",
                            "Climate Change Impacts",
                            "Solving Quadratic Equations"
                        )
                        
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            recommended.forEach { topic ->
                                Card(
                                    modifier = Modifier
                                        .clickable { topicInput = topic }
                                        .testTag("recommended_topic_${topic.replace(" ", "_")}"),
                                    shape = RoundedCornerShape(20.dp),
                                    colors = CardDefaults.cardColors(
                                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                                    ),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Lightbulb,
                                            contentDescription = null,
                                            modifier = Modifier.size(13.dp),
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(topic, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    Button(
                        onClick = {
                            if (topicInput.isBlank()) {
                                Toast.makeText(context, "Please write a topic name first!", Toast.LENGTH_SHORT).show()
                            } else {
                                viewModel.generateStudyAndQuizForTopic(topicInput)
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("ai_quiz_generate_button"),
                        enabled = !customAiQuizLoading,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        )
                    ) {
                        if (customAiQuizLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(24.dp),
                                color = MaterialTheme.colorScheme.onPrimary,
                                strokeWidth = 2.5.dp
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text("AI IS SYNTHESIZING...", fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                        } else {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("GENERATE STUDY GUIDE & QUIZ", fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(40.dp))
                }
            }

            1 -> {
                val data = customAiStudyQuiz
                if (data != null) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "STUDY GUIDE",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                    letterSpacing = 1.sp
                                )
                                Text(
                                    text = topicInput.uppercase(),
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                                )
                            }
                            
                            IconButton(onClick = { viewModel.resetCustomStudyQuiz() }) {
                                Icon(imageVector = Icons.Default.Refresh, contentDescription = "Reset")
                            }
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .padding(vertical = 12.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .verticalScroll(rememberScrollState())
                                    .background(
                                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.15f),
                                        shape = RoundedCornerShape(12.dp)
                                    )
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = data.studyMaterial,
                                    style = MaterialTheme.typography.bodyMedium,
                                    lineHeight = 22.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }

                        Button(
                            onClick = { currentStep = 2 },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("start_ai_mcq_quiz_button"),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                        ) {
                            Icon(imageVector = Icons.Default.AutoAwesome, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("START ASSESSMENT (${data.questions.size} MCQS)", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            2 -> {
                val data = customAiStudyQuiz
                if (data != null && currentQuestionIdx < data.questions.size) {
                    val currentQuestion = data.questions[currentQuestionIdx]

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "QUESTION ${currentQuestionIdx + 1} OF ${data.questions.size}",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "Score: $score",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            }
                            
                            Spacer(modifier = Modifier.height(8.dp))
                            
                            LinearProgressIndicator(
                                progress = (currentQuestionIdx + 1).toFloat() / data.questions.size.coerceAtLeast(1).toFloat(),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp),
                                color = MaterialTheme.colorScheme.primary,
                                trackColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.2f),
                                strokeCap = androidx.compose.ui.graphics.StrokeCap.Round
                            )
                        }

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f)
                            ),
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(modifier = Modifier.padding(18.dp)) {
                                Text(
                                    text = currentQuestion.questionText,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    lineHeight = 24.sp
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        currentQuestion.options.forEach { option ->
                            val isSelected = selectedOption == option
                            val isCorrect = option == currentQuestion.correctAnswer
                            
                            val containerColor = when {
                                isAnswerSubmitted && isCorrect -> Color(0xFF1B5E20).copy(alpha = 0.15f)
                                isAnswerSubmitted && isSelected && !isCorrect -> Color(0xFFB71C1C).copy(alpha = 0.15f)
                                isSelected -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f)
                                else -> MaterialTheme.colorScheme.surface
                            }
                            
                            val borderColor = when {
                                isAnswerSubmitted && isCorrect -> Color(0xFF4CAF50)
                                isAnswerSubmitted && isSelected && !isCorrect -> Color(0xFFF44336)
                                isSelected -> MaterialTheme.colorScheme.primary
                                else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.18f)
                            }
                            
                            val iconColor = when {
                                isAnswerSubmitted && isCorrect -> Color(0xFF4CAF50)
                                isAnswerSubmitted && isSelected && !isCorrect -> Color(0xFFF44336)
                                isSelected -> MaterialTheme.colorScheme.primary
                                else -> MaterialTheme.colorScheme.onSurfaceVariant
                            }

                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable(enabled = !isAnswerSubmitted) {
                                        selectedOption = option
                                    }
                                    .testTag("quiz_option_${option.replace(" ", "_")}"),
                                colors = CardDefaults.cardColors(containerColor = containerColor),
                                border = BorderStroke(1.5.dp, borderColor),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = when {
                                            isAnswerSubmitted && isCorrect -> Icons.Default.CheckCircle
                                            isAnswerSubmitted && isSelected && !isCorrect -> Icons.Default.Cancel
                                            else -> if (isSelected) Icons.Default.CheckCircle else Icons.Default.QuestionMark
                                        },
                                        contentDescription = null,
                                        tint = iconColor,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    
                                    Spacer(modifier = Modifier.width(12.dp))
                                    
                                    Text(
                                        text = option,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }

                        if (isAnswerSubmitted) {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.15f)
                                ),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.2f))
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = "EXPLANATION",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.secondary,
                                            letterSpacing = 0.5.sp
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = currentQuestion.explanation,
                                        style = MaterialTheme.typography.bodySmall,
                                        lineHeight = 18.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        if (!isAnswerSubmitted) {
                            Button(
                                onClick = {
                                    if (selectedOption == null) {
                                        Toast.makeText(context, "Select an option first!", Toast.LENGTH_SHORT).show()
                                    } else {
                                        isAnswerSubmitted = true
                                        userAnswers.add(selectedOption)
                                        if (selectedOption == currentQuestion.correctAnswer) {
                                            score++
                                        }
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("submit_ai_mcq_answer_button"),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text("SUBMIT ANSWER", fontWeight = FontWeight.Bold)
                            }
                        } else {
                            val isLast = currentQuestionIdx == data.questions.size - 1
                            Button(
                                onClick = {
                                    if (isLast) {
                                        showInterstitialAd = true
                                    } else {
                                        currentQuestionIdx++
                                        selectedOption = null
                                        isAnswerSubmitted = false
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("advance_quiz_button"),
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isLast) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary
                                )
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Text(
                                        text = if (isLast) "SEE RESULTS & SCORECARD" else "NEXT QUESTION",
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Icon(
                                        imageVector = Icons.Default.ArrowForward,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(30.dp))
                    }
                }
            }

            3 -> {
                val data = customAiStudyQuiz
                if (data != null) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.2f)
                            ),
                            shape = RoundedCornerShape(20.dp),
                            border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.4f))
                        ) {
                            Column(
                                modifier = Modifier.padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    imageVector = Icons.Default.EmojiEvents,
                                    contentDescription = "Trophy",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(64.dp)
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = "Quiz Synthesizer Score!",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                
                                Text(
                                    text = "$score / ${data.questions.size}",
                                    fontSize = 44.sp,
                                    fontWeight = FontWeight.Black,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                
                                val pct = (score.toFloat() / data.questions.size.toFloat() * 100).toInt()
                                Text(
                                    text = "Accuracy: $pct%",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                                
                                Spacer(modifier = Modifier.height(8.dp))
                                
                                val msg = when {
                                    pct == 100 -> "Perfect! Complete mastery displayed!"
                                    pct >= 80 -> "Outstanding effort! Excellent details scanning!"
                                    pct >= 60 -> "Good job! Review the explanations for complete concepts correction."
                                    else -> "Keep studying! Try reviewing details again or select recommended topics."
                                }
                                Text(
                                    text = msg,
                                    style = MaterialTheme.typography.bodySmall,
                                    textAlign = TextAlign.Center,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                                )
                            }
                        }

                        Text(
                            text = "DETAILED PERFORMANCE REVIEW",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            letterSpacing = 1.sp,
                            modifier = Modifier.align(Alignment.Start)
                        )

                        data.questions.forEachIndexed { idx, q ->
                            val userAnswer = userAnswers.getOrNull(idx)
                            val isCorrect = userAnswer == q.correctAnswer
                            
                            val outlineColor = if (isCorrect) Color(0xFF4CAF50).copy(alpha = 0.4f) else Color(0xFFF44336).copy(alpha = 0.4f)
                            val headerBg = if (isCorrect) Color(0xFF1B5E20).copy(alpha = 0.1f) else Color(0xFFB71C1C).copy(alpha = 0.1f)
                            val headerTextColor = if (isCorrect) Color(0xFF4CAF50) else Color(0xFFF44336)

                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, outlineColor),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                            ) {
                                Column {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(headerBg)
                                            .padding(horizontal = 14.dp, vertical = 10.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "QUESTION ${idx + 1}",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = if (isCorrect) Icons.Default.CheckCircle else Icons.Default.Cancel,
                                                contentDescription = null,
                                                tint = headerTextColor,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = if (isCorrect) "CORRECT" else "INCORRECT",
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = headerTextColor
                                            )
                                        }
                                    }

                                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Text(
                                            text = q.questionText,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        
                                        Spacer(modifier = Modifier.height(2.dp))

                                        Text(
                                            text = "Your Answer: ${userAnswer ?: "Skipped"}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = if (isCorrect) Color(0xFF4CAF50) else Color(0xFFF44336),
                                            fontWeight = FontWeight.Bold
                                        )

                                        if (!isCorrect) {
                                            Text(
                                                text = "Correct Answer: ${q.correctAnswer}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = Color(0xFF4CAF50),
                                                fontWeight = FontWeight.Bold
                                            )
                                        }

                                        Spacer(modifier = Modifier.height(2.dp))
                                        
                                        Text(
                                            text = q.explanation,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            lineHeight = 16.sp
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Button(
                            onClick = {
                                viewModel.resetCustomStudyQuiz()
                                currentStep = 0
                                topicInput = ""
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("try_another_topic_button"),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(imageVector = Icons.Default.Refresh, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("TRY ANOTHER TOPIC", fontWeight = FontWeight.Bold)
                        }

                        Spacer(modifier = Modifier.height(40.dp))
                    }
                }
            }
        }

        if (showInterstitialAd) {
            SimulatedInterstitialAdOverlay(
                adUnitId = "ca-app-pub-8067933822391581/1001412433",
                onDismiss = {
                    showInterstitialAd = false
                    currentStep = 3
                }
            )
        }
    }
}

@Composable
fun FirebaseCloudSyncCard(viewModel: StudyViewModel, isAdmin: Boolean) {
    val syncStatus by viewModel.dbSyncStatus.collectAsStateWithLifecycle()
    val syncMessage by viewModel.dbSyncMessage.collectAsStateWithLifecycle()
    val lastSyncTime by viewModel.lastSyncTime.collectAsStateWithLifecycle()
    
    val dbUrl = com.example.data.network.FirebaseDbClient.getFirebaseUrl()
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("firebase_sync_card"),
        colors = CardDefaults.cardColors(containerColor = CharcoalSurface),
        border = BorderStroke(1.dp, PureWhiteText.copy(alpha = 0.08f)),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Cloud,
                        contentDescription = "Cloud Sync Area",
                        tint = when (syncStatus) {
                            "SYNCING" -> SoftEmerald.copy(alpha = 0.5f)
                            "SUCCESS" -> SoftEmerald
                            "ERROR" -> Color(0xFFEF5350)
                            else -> PureWhiteText.copy(alpha = 0.6f)
                        },
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "FIREBASE REALTIME DATABASE",
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            letterSpacing = 1.2.sp,
                            color = PureWhiteText
                        )
                        Text(
                            text = dbUrl,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 10.sp,
                            color = PureWhiteText.copy(alpha = 0.4f),
                            modifier = Modifier.padding(top = 2.dp)
                        )
                    }
                }
                
                // Status badge
                Box(
                    modifier = Modifier
                        .background(
                            color = when (syncStatus) {
                                "SYNCING" -> Color(0xFF222222)
                                "SUCCESS" -> SoftEmerald.copy(alpha = 0.15f)
                                "ERROR" -> Color(0xFFEF5350).copy(alpha = 0.15f)
                                else -> PureWhiteText.copy(alpha = 0.05f)
                            },
                            shape = RoundedCornerShape(4.dp)
                        )
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = syncStatus,
                        fontWeight = FontWeight.Bold,
                        fontSize = 9.sp,
                        color = when (syncStatus) {
                            "SYNCING" -> PureWhiteText.copy(alpha = 0.7f)
                            "SUCCESS" -> SoftEmerald
                            "ERROR" -> Color(0xFFEF5350)
                            else -> PureWhiteText.copy(alpha = 0.5f)
                        }
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            if (syncMessage.isNotEmpty()) {
                Text(
                    text = syncMessage,
                    style = MaterialTheme.typography.bodySmall,
                    color = when (syncStatus) {
                        "SUCCESS" -> SoftEmerald
                        "ERROR" -> Color(0xFFEF5350)
                        else -> PureWhiteText.copy(alpha = 0.8f)
                    },
                    modifier = Modifier.padding(bottom = 12.dp)
                )
            }
            
            if (syncStatus == "SYNCING") {
                LinearProgressIndicator(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.dp)
                        .padding(bottom = 12.dp),
                    color = SoftEmerald,
                    trackColor = PureWhiteText.copy(alpha = 0.08f)
                )
            }
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (!isAdmin) {
                    // Student Sync Buttons
                    Button(
                        onClick = { viewModel.backupToFirebase() },
                        modifier = Modifier
                            .weight(1f)
                            .height(40.dp)
                            .testTag("backup_to_firebase_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = PureWhiteText, contentColor = BlackBackground),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CloudUpload,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("BACKUP DATA", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                    }
                    
                    OutlinedButton(
                        onClick = { viewModel.restoreFromFirebase() },
                        modifier = Modifier
                            .weight(1f)
                            .height(40.dp)
                            .testTag("restore_from_firebase_button"),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = PureWhiteText),
                        border = BorderStroke(1.dp, PureWhiteText.copy(alpha = 0.15f)),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CloudDownload,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("RESTORE PROFILE", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                    }
                } else {
                    // Admin Sync Buttons
                    Button(
                        onClick = { viewModel.uploadSyllabusToFirebase() },
                        modifier = Modifier
                            .weight(1f)
                            .height(40.dp)
                            .testTag("upload_syllabus_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = PureWhiteText, contentColor = BlackBackground),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CloudUpload,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("PUSH SYLLABUS", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                    }
                    
                    OutlinedButton(
                        onClick = { viewModel.downloadSyllabusFromFirebase() },
                        modifier = Modifier
                            .weight(1f)
                            .height(40.dp)
                            .testTag("download_syllabus_button"),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = PureWhiteText),
                        border = BorderStroke(1.dp, PureWhiteText.copy(alpha = 0.15f)),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CloudDownload,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("PULL COURSE", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                    }
                }
            }
            
            if (lastSyncTime > 0L) {
                val formattedTime = remember(lastSyncTime) {
                    val sdf = SimpleDateFormat("hh:mm:ss a dd-MMM", Locale.US)
                    sdf.format(Date(lastSyncTime))
                }
                Text(
                    text = "LAST SYNC: $formattedTime",
                    fontSize = 9.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    color = PureWhiteText.copy(alpha = 0.3f),
                    modifier = Modifier.padding(top = 10.dp)
                )
            }
        }
    }
}

@Composable
fun SimulatedBannerAdCard(viewModel: StudyViewModel) {
    val user by viewModel.currentUser.collectAsStateWithLifecycle()

    val context = LocalContext.current
    var currentAdIndex by remember { mutableStateOf(0) }
    
    // Auto-rotate ads every 8 seconds
    LaunchedEffect(Unit) {
        while (true) {
            delay(8000L)
            currentAdIndex = (currentAdIndex + 1) % 3
        }
    }

    val adTitles = listOf(
        "📚 CBSE Master Notes Handbook!",
        "🔥 Master Physics in 7 Days",
        "🧠 AI Memory booster Cards"
    )
    val adDescriptions = listOf(
        "Access high-yield study material, visual concept mapping, & offline practice papers free!",
        "Join 100,000+ top students using interactive 3D simulations. Try Free now!",
        "Learn smarter with scientifically proven spaced-repetition active-recall."
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                Toast.makeText(context, "Clicked banner ad! Realizing Ad Unit ca-app-pub-8067933822391581/7987678529 interaction.", Toast.LENGTH_SHORT).show()
            }
            .testTag("simulated_banner_ad_card_container"),
        colors = CardDefaults.cardColors(containerColor = CharcoalSurface),
        border = BorderStroke(1.dp, SoftEmerald.copy(alpha = 0.2f)),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Campaign,
                        contentDescription = "Sponsored Banner Ad",
                        tint = SoftEmerald,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "SPONSORED EDUCATION BANNER",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = SoftEmerald,
                        letterSpacing = 1.sp
                    )
                }
                
                // Ad Badge showing Ad Unit ID
                Box(
                    modifier = Modifier
                        .background(SoftEmerald.copy(alpha = 0.12f), RoundedCornerShape(4.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "Banner ID: 7987678529",
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold,
                        color = SoftEmerald
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f), RoundedCornerShape(8.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.WorkspacePremium,
                        contentDescription = null,
                        tint = SoftEmerald,
                        modifier = Modifier.size(20.dp)
                    )
                }
                
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = adTitles[currentAdIndex],
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = PureWhiteText
                    )
                    Text(
                        text = adDescriptions[currentAdIndex],
                        fontSize = 10.sp,
                        color = PureWhiteText.copy(alpha = 0.6f),
                        maxLines = 2
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Ad Unit ID: ca-app-pub-8067933822391581/7987678529",
                fontFamily = FontFamily.Monospace,
                fontSize = 8.sp,
                color = PureWhiteText.copy(alpha = 0.3f),
                modifier = Modifier.align(Alignment.End)
            )
        }
    }
}

@Composable
fun SimulatedAppOpenAdOverlay(
    adUnitId: String,
    onDismiss: () -> Unit
) {
    var countdown by remember { mutableStateOf(5) }
    
    LaunchedEffect(Unit) {
        while (countdown > 0) {
            delay(100L) // 10x faster countdown for premium experience
            countdown--
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0F0F0F)) // Matches system dark look
            .clickable(enabled = false) {}, // Absorbs click events
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Header Info
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 32.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Campaign,
                        contentDescription = "Ad Icon",
                        tint = SoftEmerald,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "SPONSORED LAUNCH AD",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = SoftEmerald,
                        letterSpacing = 1.2.sp
                    )
                }
                
                Box(
                    modifier = Modifier
                        .background(SoftEmerald.copy(alpha = 0.12f), RoundedCornerShape(4.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "Startup ID: 9287328070",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = SoftEmerald
                    )
                }
            }

            // Central Ad Content
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .background(SoftEmerald.copy(alpha = 0.08f), CircleShape)
                        .border(BorderStroke(1.dp, SoftEmerald.copy(alpha = 0.2f)), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.School,
                        contentDescription = null,
                        tint = SoftEmerald,
                        modifier = Modifier.size(36.dp)
                    )
                }
                
                Spacer(modifier = Modifier.height(20.dp))
                
                Text(
                    text = "Welcome to Study Master",
                    fontWeight = FontWeight.Bold,
                    fontSize = 24.sp,
                    color = PureWhiteText,
                    textAlign = TextAlign.Center
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Text(
                    text = "Your personalized AI study companion & concept booster.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = PureWhiteText.copy(alpha = 0.7f),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                
                Spacer(modifier = Modifier.height(24.dp))
                
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp),
                    colors = CardDefaults.cardColors(containerColor = CharcoalSurface),
                    border = BorderStroke(1.dp, SoftEmerald.copy(alpha = 0.15f)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.WorkspacePremium,
                                contentDescription = null,
                                tint = SoftEmerald,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Study Master PRO Upgrade",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = PureWhiteText
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Get 100% ad-free experience, unlimited custom active recall quizzes, high-fidelity lectures, and offline sheets.",
                            fontSize = 11.sp,
                            color = PureWhiteText.copy(alpha = 0.6f),
                            textAlign = TextAlign.Center,
                            lineHeight = 16.sp
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Box(
                            modifier = Modifier
                                .background(SoftEmerald.copy(alpha = 0.1f), RoundedCornerShape(4.dp))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "$0 SIMULATED FREE TRIAL",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = SoftEmerald
                            )
                        }
                    }
                }
            }

            // Bottom Countdowns
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 32.dp)
            ) {
                if (countdown > 0) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .background(PureWhiteText.copy(alpha = 0.05f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            progress = { countdown / 5f },
                            color = SoftEmerald,
                            strokeWidth = 3.dp,
                            trackColor = Color.Transparent,
                            modifier = Modifier.fillMaxSize()
                        )
                        Text(
                            text = "$countdown",
                            color = SoftEmerald,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Loading application resources securely...",
                        fontSize = 11.sp,
                        color = PureWhiteText.copy(alpha = 0.4f)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    OutlinedButton(
                        onClick = onDismiss,
                        border = BorderStroke(1.dp, SoftEmerald.copy(alpha = 0.5f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = SoftEmerald),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth().height(40.dp).testTag("app_open_ad_skip_btn")
                    ) {
                        Text("SKIP AD (INSTANT)", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                    }
                } else {
                    Button(
                        onClick = onDismiss,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SoftEmerald,
                            contentColor = BlackBackground
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("app_open_ad_dismiss_btn"),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "CONTINUE TO STUDY MASTER",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            letterSpacing = 0.5.sp
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                Text(
                    text = "Ad Unit ID: $adUnitId",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 8.sp,
                    color = PureWhiteText.copy(alpha = 0.25f)
                )
            }
        }
    }
}

@Composable
fun SimulatedInterstitialAdOverlay(
    adUnitId: String = "ca-app-pub-8067933822391581/1001412433",
    onDismiss: () -> Unit
) {
    var countdown by remember { mutableStateOf(3) }
    
    LaunchedEffect(Unit) {
        while (countdown > 0) {
            delay(100L) // 10x faster countdown for premium experience
            countdown--
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF080808)) // High luxury absolute black background
            .clickable(enabled = false) {}, // Intercepts touches
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 28.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Campaign,
                        contentDescription = "Interstitial Ad",
                        tint = SoftEmerald,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "SPONSORED BRIEF BREAK",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = SoftEmerald,
                        letterSpacing = 1.sp
                    )
                }

                // Close / Skip Button
                if (countdown > 0) {
                    Box(
                        modifier = Modifier
                            .background(Color.White.copy(alpha = 0.08f), CircleShape)
                            .clickable { onDismiss() } // Skip immediately on click
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "Skip in $countdown | Skip Now",
                            color = PureWhiteText.copy(alpha = 0.8f),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                } else {
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .background(SoftEmerald, CircleShape)
                            .size(32.dp)
                            .testTag("interstitial_ad_close_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Dismiss Ad",
                            tint = BlackBackground,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            // Main Creative Visual Ad
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(vertical = 32.dp),
                colors = CardDefaults.cardColors(containerColor = CharcoalSurface),
                border = BorderStroke(1.dp, SoftEmerald.copy(alpha = 0.25f)),
                shape = RoundedCornerShape(20.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Feature Icon
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .background(SoftEmerald.copy(alpha = 0.1f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.WorkspacePremium,
                            contentDescription = null,
                            tint = SoftEmerald,
                            modifier = Modifier.size(36.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Text(
                        text = "Go Premium. Skyrocket Results.",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 20.sp,
                        color = PureWhiteText,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "Zero interrupts. Infinite Gemini-powered video explanations, personalized notes offline, and AI-simulated full-length exams designed by top educators.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = PureWhiteText.copy(alpha = 0.65f),
                        textAlign = TextAlign.Center,
                        lineHeight = 22.sp,
                        modifier = Modifier.padding(horizontal = 12.dp)
                    )

                    Spacer(modifier = Modifier.height(28.dp))

                    Button(
                        onClick = {
                            onDismiss()
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SoftEmerald.copy(alpha = 0.15f),
                            contentColor = SoftEmerald
                        ),
                        border = BorderStroke(1.dp, SoftEmerald),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.height(46.dp)
                    ) {
                        Text(
                            text = "START 3-DAY TRIAL - $0",
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            letterSpacing = 0.8.sp
                        )
                    }
                }
            }

            // Footer info
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "This sponsored interruption keeps Study Master free for everyone.",
                    fontSize = 10.sp,
                    color = PureWhiteText.copy(alpha = 0.4f),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                Text(
                    text = "Ad Unit ID: $adUnitId",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 8.sp,
                    color = PureWhiteText.copy(alpha = 0.25f)
                )
            }
        }
    }
}

@Composable
fun SimulatedRewardedAdOverlay(
    adUnitId: String,
    countdown: Int,
    onDismiss: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF030303)) // High luxury deep pitch-black background
            .clickable(enabled = false) {}, // Intercepts clicks
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 28.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Campaign,
                        contentDescription = "Rewarded Video Ad",
                        tint = SoftEmerald,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "SPONSORED REWARD VIDEO",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = SoftEmerald,
                        letterSpacing = 1.sp
                    )
                }

                // Close / Reward Indicator
                Box(
                    modifier = Modifier
                        .background(Color.White.copy(alpha = 0.08f), CircleShape)
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = if (countdown > 0) "Reward in ${countdown}s" else "Completed! Close ad",
                        color = if (countdown > 0) PureWhiteText.copy(alpha = 0.8f) else SoftEmerald,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Main Video Creative Layout
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(vertical = 32.dp),
                colors = CardDefaults.cardColors(containerColor = CharcoalSurface),
                border = BorderStroke(1.dp, SoftEmerald.copy(alpha = 0.3f)),
                shape = RoundedCornerShape(20.dp)
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    // Video Simulate background ripple effect
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(24.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(80.dp)
                                .background(SoftEmerald.copy(alpha = 0.1f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.PlayCircle,
                                contentDescription = "Sponsor Video logo",
                                tint = SoftEmerald,
                                modifier = Modifier.size(44.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        Text(
                            text = "Aakash BYJU's Booster Classes!",
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = PureWhiteText,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "Score 99%+ with live dual-teacher interactive schedules engineered for your state boards & IIT/NEET scanning. Watch to instantly clear your study cooldown!",
                            fontSize = 12.sp,
                            color = PureWhiteText.copy(alpha = 0.6f),
                            textAlign = TextAlign.Center,
                            lineHeight = 18.sp
                        )

                        Spacer(modifier = Modifier.height(24.dp))

                        // Video progress bars simulation
                        LinearProgressIndicator(
                            progress = { ((5 - countdown).coerceAtLeast(0) / 5f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp)),
                            color = SoftEmerald,
                            trackColor = Color.White.copy(alpha = 0.1f)
                        )
                    }
                }
            }

            // Footer / Close Button trigger
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (countdown <= 0) {
                    Button(
                        onClick = onDismiss,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SoftEmerald,
                            contentColor = BlackBackground
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("rewarded_ad_close_btn"),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Close, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("CLAIM REWARD & RETURN", fontWeight = FontWeight.Bold)
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                }

                Text(
                    text = "Ad Unit ID: $adUnitId",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 8.sp,
                    color = PureWhiteText.copy(alpha = 0.25f)
                )
            }
        }
    }
}


