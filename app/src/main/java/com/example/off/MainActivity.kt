package com.example.off

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.off.ui.theme.OffTheme
import kotlinx.coroutines.launch
import java.io.BufferedReader
import java.io.File
import java.io.FileWriter
import java.io.InputStreamReader
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.absoluteValue
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.Image
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource

// --- Constante și Enum-uri ---


val TRAIL_DIFFICULTY_LIST = listOf("Ușor", "Mediu", "Dificil", "Extrem")
val TRAIL_DURATION_LIST = listOf("1-2 ore", "2-4 ore", "4-8 ore", "Peste 8 ore")
val DAY_NIGHT_LIST = listOf("Zi", "Noapte", "Mixt")

// ** CULORILE PERSONALIZATE ACTUALIZATE **
val LIGHT_GREEN_BG = Color(0xFFE8F5E9) // Verde Pal pentru fundalul principal
val SIMULATED_MAP_COLOR = Color(0xFFEDE7F6) // Gri-Lila/Roz Pal pentru harta simulată
val DARK_GREEN = Color(0xFF1B5E20) // ** VERDE ÎNCHIS NOU: #1B5E20 **
val ERROR_COLOR = Color(0xFFE57373) // Roșu pentru erori/logout
val LIGHT_GRAY_DROPDOWN = Color(0xFFF5F5F5) // Gri deschis pentru Dropdown
val LIGHT_YELLOW = Color(0xFFFFF9C4) // Galben pal pentru favorite
val DARK_YELLOW = Color(0xFFF9A825) // Galben închis pentru text favorite
val GOLD_STAR = Color(0xFFFDD835) // Galben auriu pentru steluțe

// --- Main Activity ---
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            OffTheme {
                AuthScreen()
            }
        }
    }
}

// --- Enum and Data Class ---
enum class AuthState {
    MENU,
    LOGIN,
    REGISTER,
    PRE_REGISTER_ROLE,
    SCOUT_REPORT_CHOICE,
    SCOUT_REPORT,
    VIEW_REPORTS,
    MAIN
}

enum class MainScreenTab {
    REPORT,
    PROFILE
}

enum class ScoutReportTab {
    CHOICE,
    NEW_REPORT,
    VIEW_REPORTS,
    FAVORITES,
    ROUTE_DETAILS
}

enum class VisitorTab {
    CHOICE,
    VIEW_REPORTS,
    FAVORITES,
    ROUTE_DETAILS,
    COMPLETED_ROUTES
}

data class RouteBadge(
    val routeName: String,
    val routeTimestamp: Long,
    val color: Color,
    val completedDate: Long = System.currentTimeMillis()
)

data class User(
    val username: String,
    val email: String,
    val password: String,
    val role: String? = null,
    val specificLocationOrAssociation: String? = null,
    val points: Int = 0
)

data class Badge(
    val name: String,
    val color: Color,
    val minPoints: Int
)

// Badge system - different colors for different point thresholds
val BADGE_LEVELS = listOf(
    Badge("Începător", Color(0xFF9E9E9E), 0),      // Gray - 0 points
    Badge("Explorator", Color(0xFF4CAF50), 10),     // Green - 10 points
    Badge("Aventurier", Color(0xFF2196F3), 30),    // Blue - 30 points
    Badge("Expert", Color(0xFFFF9800), 60),          // Orange - 60 points
    Badge("Maestru", Color(0xFF9C27B0), 100),       // Purple - 100 points
    Badge("Legendar", Color(0xFFFFD700), 200)        // Gold - 200 points
)

// Points awarded based on difficulty
fun getPointsForDifficulty(difficulty: String): Int {
    return when (difficulty) {
        "Ușor" -> 5
        "Mediu" -> 10
        "Dificil" -> 20
        "Extrem" -> 40
        else -> 5
    }
}

fun getCurrentBadge(points: Int): Badge {
    return BADGE_LEVELS.lastOrNull { points >= it.minPoints } ?: BADGE_LEVELS.first()
}

fun getNextBadge(points: Int): Badge? {
    return BADGE_LEVELS.firstOrNull { points < it.minPoints }
}

data class ScoutReport(
    val trailName: String,
    val description: String,
    val duration: String,
    val difficulty: String,
    val dayNight: String,
    val tips: String,
    val timestamp: Long,
    val startingAddress: String,
    // Free content - visible to everyone
    val equipmentNeeded: String = "",
    // Premium content - visible only after payment
    val birds: String = "",
    val rarePlants: String = "",
    val spectacularViews: String = "",
    val interestingSpecies: String = ""
)

data class RouteFeedback(
    val routeTimestamp: Long, // To identify which route this feedback is for
    val username: String,
    val comment: String,
    val rating: Int, // 1-5 stars
    val timestamp: Long = System.currentTimeMillis()
)

data class UnlockedScoutReport(
    val report: ScoutReport,
    val isUnlocked: Boolean = false,
    val isFavorite: Boolean = false,
    val isCompleted: Boolean = false
)

data class TrailAnalysisResult(
    val trailName: String,
    val reportCount: Int,
    val avgDifficulty: Double,
    val latestReportDate: Date
)

// ----------------------------------------------------------------------
// ## 0. AUTH SCREEN (Nucleu de Navigare)
// ----------------------------------------------------------------------
@Composable
fun AuthScreen() {
    val context = LocalContext.current
    var authState by rememberSaveable { mutableStateOf(AuthState.MENU) }
    var loggedInUser by rememberSaveable { mutableStateOf<User?>(null) }
    var snackbarMessage by rememberSaveable { mutableStateOf<String?>(null) }
    var selectedRole by rememberSaveable { mutableStateOf<String?>("Cercetaș") }

    // Shared reports state for scout activities
    val loadedReports = remember { loadAllReportsFromFile(context) }
    var viewReportsState by remember {
        mutableStateOf(loadedReports.map { UnlockedScoutReport(it, isUnlocked = false, isFavorite = false, isCompleted = false) })
    }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()


    LaunchedEffect(snackbarMessage) {
        if (snackbarMessage != null) {
            scope.launch {
                snackbarHostState.showSnackbar(
                    message = snackbarMessage!!,
                    duration = SnackbarDuration.Short
                )
                snackbarMessage = null
            }
        }
    }

    Scaffold(
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState)
        },
        containerColor = LIGHT_GREEN_BG
    ) { paddingValues ->
        Box(modifier = Modifier.padding(paddingValues).fillMaxSize()) {
            when (authState) {
                AuthState.MENU -> AuthMenu(
                    onLoginClick = { authState = AuthState.LOGIN },
                    onRegisterClick = { authState = AuthState.PRE_REGISTER_ROLE }
                )
                AuthState.LOGIN -> LoginForm(
                    onLoginSuccess = { user ->
                        loggedInUser = user
                        authState = AuthState.MAIN
                        snackbarMessage = "Autentificare reușită! Bine ai revenit, ${user.username}."
                    },
                    onBack = { authState = AuthState.MENU }
                )
                AuthState.PRE_REGISTER_ROLE -> PreRegisterRoleScreen(
                    onRoleSelected = { role ->
                        selectedRole = role
                        authState = AuthState.REGISTER
                    },
                    onBack = { authState = AuthState.MENU }
                )
                AuthState.REGISTER -> RegisterForm(
                    role = selectedRole,
                    onRegisterSuccess = { user ->
                        saveUserToFile(context, user)
                        loggedInUser = user
                        authState = AuthState.MAIN
                        snackbarMessage = "Înregistrare reușită! Bun venit, ${user.username}."
                    },
                    onBack = { authState = AuthState.PRE_REGISTER_ROLE }
                )
                AuthState.SCOUT_REPORT_CHOICE -> ScoutReportChoiceScreen(
                    onNewReport = { authState = AuthState.SCOUT_REPORT },
                    onViewReports = { authState = AuthState.VIEW_REPORTS },
                    onViewFavorites = { /* Not used in this context */ },
                    onBackToMain = { authState = AuthState.MAIN }
                )
                AuthState.SCOUT_REPORT -> ScoutReportScreen(
                    onReportSubmitted = { /* report -> */
                        authState = AuthState.MAIN
                    },
                    onShowSnackbar = { msg -> snackbarMessage = msg },
                    onBack = { authState = AuthState.SCOUT_REPORT_CHOICE },
                    modifier = Modifier.fillMaxSize()
                )
                AuthState.VIEW_REPORTS -> ViewExistingReportsScreen(
                    sharedReports = viewReportsState,
                    onReportsUpdate = { viewReportsState = it },
                    onBack = { authState = AuthState.SCOUT_REPORT_CHOICE }
                )
                AuthState.MAIN -> MainAppScreen(
                    user = loggedInUser,
                    onLogout = {
                        loggedInUser = null
                        authState = AuthState.MENU
                        snackbarMessage = "Ai fost deconectat."
                    },
                    onNavigateToReport = { authState = AuthState.SCOUT_REPORT_CHOICE }
                )
            }
        }
    }
}

// ----------------------------------------------------------------------
// ## 1. Raportare Traseu (Scout)
// ----------------------------------------------------------------------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScoutReportScreen(
    onReportSubmitted: (ScoutReport) -> Unit,
    onShowSnackbar: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    var trailName by rememberSaveable { mutableStateOf("") }
    var description by rememberSaveable { mutableStateOf("") }
    var tips by rememberSaveable { mutableStateOf("") }
    var startingAddress by rememberSaveable { mutableStateOf("") }
    var equipmentNeeded by rememberSaveable { mutableStateOf("") }

    // Premium content fields
    var birds by rememberSaveable { mutableStateOf("") }
    var rarePlants by rememberSaveable { mutableStateOf("") }
    var spectacularViews by rememberSaveable { mutableStateOf("") }
    var interestingSpecies by rememberSaveable { mutableStateOf("") }

    var selectedDuration by rememberSaveable { mutableStateOf<String?>(null) }
    var expandedDuration by remember { mutableStateOf(false) }

    var selectedDifficulty by rememberSaveable { mutableStateOf<String?>(null) }
    var expandedDifficulty by remember { mutableStateOf(false) }

    var selectedDayNight by rememberSaveable { mutableStateOf<String?>(null) }
    var expandedDayNight by remember { mutableStateOf(false) }

    val currentCalendar = Calendar.getInstance()
    var reportDate by rememberSaveable { mutableStateOf(currentCalendar.time) }
    var showDatePicker by remember { mutableStateOf(false) }

    val dateFormat = remember { SimpleDateFormat("dd MMM yyyy", Locale.getDefault()) }
    val formattedDate = remember(reportDate) { dateFormat.format(reportDate) }

    val isFormComplete = trailName.isNotBlank() && description.isNotBlank() && tips.isNotBlank() &&
            startingAddress.isNotBlank() && equipmentNeeded.isNotBlank() &&
            selectedDuration != null && selectedDifficulty != null && selectedDayNight != null &&
            birds.isNotBlank() && rarePlants.isNotBlank() && spectacularViews.isNotBlank() &&
            interestingSpecies.isNotBlank()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Traseu Nou: Detalii Traseu") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Înapoi")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = DARK_GREEN,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                )
            )
        },
        containerColor = LIGHT_GREEN_BG
    ) { paddingValues ->
        val scrollState = rememberScrollState()

        Column(
            modifier = modifier
                .padding(paddingValues)
                .fillMaxSize()
                .imePadding()
                .verticalScroll(scrollState)
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(16.dp))

            OutlinedTextField(
                value = trailName,
                onValueChange = { trailName = it },
                label = { Text("Nume Traseu") },
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.Black,
                    unfocusedTextColor = Color.Black,
                    focusedBorderColor = DARK_GREEN,
                    unfocusedBorderColor = Color.Gray,
                    focusedLabelColor = DARK_GREEN,
                    unfocusedLabelColor = Color.DarkGray
                )
            )
            Spacer(Modifier.height(16.dp))

            OutlinedTextField(
                value = formattedDate,
                onValueChange = {},
                label = { Text("Data Traseului (Ziua Observației)") },
                readOnly = true,
                leadingIcon = { Icon(Icons.Filled.DateRange, contentDescription = "Selectează Data") },
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showDatePicker = true },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.Black,
                    unfocusedTextColor = Color.Black,
                    focusedBorderColor = DARK_GREEN,
                    unfocusedBorderColor = Color.Gray,
                    focusedLabelColor = DARK_GREEN,
                    unfocusedLabelColor = Color.DarkGray
                )
            )
            Spacer(Modifier.height(16.dp))

            OutlinedTextField(
                value = startingAddress,
                onValueChange = { startingAddress = it },
                label = { Text("Adresa de Începere a Traseului (Obligatoriu)") },
                leadingIcon = { Icon(Icons.Filled.LocationOn, contentDescription = "Adresa de Start") },
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.Black,
                    unfocusedTextColor = Color.Black,
                    focusedBorderColor = DARK_GREEN,
                    unfocusedBorderColor = Color.Gray,
                    focusedLabelColor = DARK_GREEN,
                    unfocusedLabelColor = Color.DarkGray
                )
            )
            Spacer(Modifier.height(16.dp))

            ExposedDropdownMenuBox(
                expanded = expandedDuration,
                onExpandedChange = { expandedDuration = !expandedDuration },
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = selectedDuration ?: "Selectează Durata Traseului",
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Durata") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedDuration) },
                    modifier = Modifier.menuAnchor().fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.Black,
                        unfocusedTextColor = Color.Black,
                        focusedBorderColor = DARK_GREEN,
                        unfocusedBorderColor = Color.Gray,
                        focusedLabelColor = DARK_GREEN,
                        unfocusedLabelColor = Color.DarkGray
                    )
                )

                // CULOARE POPDOWN: Durata
                ExposedDropdownMenu(
                    expanded = expandedDuration,
                    onDismissRequest = { expandedDuration = false },
                    modifier = Modifier.background(Color.White)
                ) {
                    TRAIL_DURATION_LIST.forEach { duration ->
                        DropdownMenuItem(
                            text = { Text(duration, color = Color.Black) },
                            onClick = {
                                selectedDuration = duration
                                expandedDuration = false
                            }
                        )
                    }
                }
            }
            Spacer(Modifier.height(16.dp))

            ExposedDropdownMenuBox(
                expanded = expandedDifficulty,
                onExpandedChange = { expandedDifficulty = !expandedDifficulty },
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = selectedDifficulty ?: "Selectează Dificultatea",
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Dificultate") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedDifficulty) },
                    modifier = Modifier.menuAnchor().fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.Black,
                        unfocusedTextColor = Color.Black,
                        focusedBorderColor = DARK_GREEN,
                        unfocusedBorderColor = Color.Gray,
                        focusedLabelColor = DARK_GREEN,
                        unfocusedLabelColor = Color.DarkGray
                    )
                )

                // CULOARE POPDOWN: Dificultate
                ExposedDropdownMenu(
                    expanded = expandedDifficulty,
                    onDismissRequest = { expandedDifficulty = false },
                    modifier = Modifier.background(Color.White)
                ) {
                    TRAIL_DIFFICULTY_LIST.forEach { difficulty ->
                        DropdownMenuItem(
                            text = { Text(difficulty, color = Color.Black) },
                            onClick = {
                                selectedDifficulty = difficulty
                                expandedDifficulty = false
                            }
                        )
                    }
                }
            }
            Spacer(Modifier.height(16.dp))

            ExposedDropdownMenuBox(
                expanded = expandedDayNight,
                onExpandedChange = { expandedDayNight = !expandedDayNight },
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = selectedDayNight ?: "Zi sau Noapte?",
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Traseu parcurs (Zi/Noapte)") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedDayNight) },
                    modifier = Modifier.menuAnchor().fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.Black,
                        unfocusedTextColor = Color.Black,
                        focusedBorderColor = DARK_GREEN,
                        unfocusedBorderColor = Color.Gray,
                        focusedLabelColor = DARK_GREEN,
                        unfocusedLabelColor = Color.DarkGray
                    )
                )

                // CULOARE POPDOWN: Zi/Noapte
                ExposedDropdownMenu(
                    expanded = expandedDayNight,
                    onDismissRequest = { expandedDayNight = false },
                    modifier = Modifier.background(Color.White)
                ) {
                    DAY_NIGHT_LIST.forEach { dayNight ->
                        DropdownMenuItem(
                            text = { Text(dayNight, color = Color.Black) },
                            onClick = {
                                selectedDayNight = dayNight
                                expandedDayNight = false
                            }
                        )
                    }
                }
            }
            Spacer(Modifier.height(16.dp))

            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Descriere Detaliată a Traseului și Observații Generale") },
                minLines = 5,
                modifier = Modifier.fillMaxWidth().heightIn(min = 120.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.Black,
                    unfocusedTextColor = Color.Black,
                    focusedBorderColor = DARK_GREEN,
                    unfocusedBorderColor = Color.Gray,
                    focusedLabelColor = DARK_GREEN,
                    unfocusedLabelColor = Color.DarkGray
                )
            )
            Spacer(Modifier.height(16.dp))

            OutlinedTextField(
                value = tips,
                onValueChange = { tips = it },
                label = { Text("Sfaturi utile pentru alți Vizitatori/Călători (Obligatoriu)") },
                minLines = 3,
                modifier = Modifier.fillMaxWidth().heightIn(min = 90.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.Black,
                    unfocusedTextColor = Color.Black,
                    focusedBorderColor = DARK_GREEN,
                    unfocusedBorderColor = Color.Gray,
                    focusedLabelColor = DARK_GREEN,
                    unfocusedLabelColor = Color.DarkGray
                )
            )
            Spacer(Modifier.height(16.dp))

            // Equipment Needed - FREE CONTENT
            Text(
                text = "Conținut Gratuit (Vizibil pentru toți)",
                style = MaterialTheme.typography.titleMedium,
                color = DARK_GREEN,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(vertical = 8.dp)
            )

            OutlinedTextField(
                value = equipmentNeeded,
                onValueChange = { equipmentNeeded = it },
                label = { Text("Echipament Necesar (Obligatoriu)") },
                minLines = 3,
                modifier = Modifier.fillMaxWidth().heightIn(min = 90.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.Black,
                    unfocusedTextColor = Color.Black,
                    focusedBorderColor = DARK_GREEN,
                    unfocusedBorderColor = Color.Gray,
                    focusedLabelColor = DARK_GREEN,
                    unfocusedLabelColor = Color.DarkGray
                )
            )
            Spacer(Modifier.height(24.dp))

            // PREMIUM CONTENT
            Text(
                text = "Conținut Premium (Deblocat după plată)",
                style = MaterialTheme.typography.titleMedium,
                color = DARK_YELLOW,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(vertical = 8.dp)
            )

            OutlinedTextField(
                value = birds,
                onValueChange = { birds = it },
                label = { Text("Păsări Observabile (Obligatoriu)") },
                minLines = 3,
                modifier = Modifier.fillMaxWidth().heightIn(min = 90.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.Black,
                    unfocusedTextColor = Color.Black,
                    focusedBorderColor = DARK_YELLOW,
                    unfocusedBorderColor = Color.Gray,
                    focusedLabelColor = DARK_YELLOW,
                    unfocusedLabelColor = Color.DarkGray
                )
            )
            Spacer(Modifier.height(16.dp))

            OutlinedTextField(
                value = rarePlants,
                onValueChange = { rarePlants = it },
                label = { Text("Plante Rare și Spectaculoase (Obligatoriu)") },
                minLines = 3,
                modifier = Modifier.fillMaxWidth().heightIn(min = 90.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.Black,
                    unfocusedTextColor = Color.Black,
                    focusedBorderColor = DARK_YELLOW,
                    unfocusedBorderColor = Color.Gray,
                    focusedLabelColor = DARK_YELLOW,
                    unfocusedLabelColor = Color.DarkGray
                )
            )
            Spacer(Modifier.height(16.dp))

            OutlinedTextField(
                value = spectacularViews,
                onValueChange = { spectacularViews = it },
                label = { Text("Priveliști Spectaculoase (Obligatoriu)") },
                minLines = 3,
                modifier = Modifier.fillMaxWidth().heightIn(min = 90.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.Black,
                    unfocusedTextColor = Color.Black,
                    focusedBorderColor = DARK_YELLOW,
                    unfocusedBorderColor = Color.Gray,
                    focusedLabelColor = DARK_YELLOW,
                    unfocusedLabelColor = Color.DarkGray
                )
            )
            Spacer(Modifier.height(16.dp))

            OutlinedTextField(
                value = interestingSpecies,
                onValueChange = { interestingSpecies = it },
                label = { Text("Specii Interesante (Păsări, Animale, Plante) (Obligatoriu)") },
                minLines = 4,
                modifier = Modifier.fillMaxWidth().heightIn(min = 120.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.Black,
                    unfocusedTextColor = Color.Black,
                    focusedBorderColor = DARK_YELLOW,
                    unfocusedBorderColor = Color.Gray,
                    focusedLabelColor = DARK_YELLOW,
                    unfocusedLabelColor = Color.DarkGray
                )
            )
            Spacer(Modifier.height(32.dp))

            Button(
                onClick = {
                    if (selectedDuration != null && selectedDifficulty != null && selectedDayNight != null) {
                        val report = ScoutReport(
                            trailName = trailName,
                            description = description,
                            duration = selectedDuration!!,
                            difficulty = selectedDifficulty!!,
                            dayNight = selectedDayNight!!,
                            tips = tips,
                            timestamp = reportDate.time,
                            startingAddress = startingAddress.trim(),
                            equipmentNeeded = equipmentNeeded.trim(),
                            birds = birds.trim(),
                            rarePlants = rarePlants.trim(),
                            spectacularViews = spectacularViews.trim(),
                            interestingSpecies = interestingSpecies.trim()
                        )
                        saveReportToFile(context, report)

                        onReportSubmitted(report)
                        onShowSnackbar("Traseul a fost inregistrat cu succes!")
                    }
                },
                enabled = isFormComplete,
                colors = ButtonDefaults.buttonColors(
                    containerColor = DARK_GREEN,
                    disabledContainerColor = Color.LightGray,
                    disabledContentColor = Color.DarkGray
                ),
                modifier = Modifier.fillMaxWidth().height(56.dp)
            ) {
                Text("Salveaza Traseul")
            }
            Spacer(Modifier.height(24.dp))
        }

        if (showDatePicker) {
            val datePickerState = rememberDatePickerState(
                initialSelectedDateMillis = reportDate.time
            )

            DatePickerDialog(
                onDismissRequest = { showDatePicker = false },
                confirmButton = {
                    TextButton(
                        onClick = {
                            datePickerState.selectedDateMillis?.let { millis ->
                                reportDate = Date(millis)
                            }
                            showDatePicker = false
                        }
                    ) {
                        Text("Confirmă", color = DARK_GREEN)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showDatePicker = false }) {
                        Text("Anulează", color = DARK_GREEN)
                    }
                }
            ) {
                DatePicker(state = datePickerState)
            }
        }
    }
}

// ----------------------------------------------------------------------
// ## 2. Vizualizare Trasee (Funcții modificate pentru acces)
// ----------------------------------------------------------------------

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ViewExistingReportsScreen(
    sharedReports: List<UnlockedScoutReport>,
    onReportsUpdate: (List<UnlockedScoutReport>) -> Unit,
    onBack: () -> Unit,
    onViewRouteDetails: ((UnlockedScoutReport) -> Unit)? = null,
    user: User? = null
) {
    val context = LocalContext.current
    var showAccessDialog by remember { mutableStateOf(false) }
    var selectedReportIndex by remember { mutableStateOf<Int?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Trasee Disponibile (Vizualizare)") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Înapoi")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = DARK_GREEN,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                )
            )
        },
        containerColor = LIGHT_GREEN_BG
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
                .padding(horizontal = 16.dp)
        ) {
            if (sharedReports.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Nu sunt rute salvate",
                        style = MaterialTheme.typography.headlineSmall,
                        color = Color.DarkGray,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            } else {
                Text(
                    text = "Ultimele ${sharedReports.size} trasee trimise (Atinge pentru detalii):",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.Black,
                    modifier = Modifier.padding(vertical = 16.dp)
                )
                LazyColumn(
                    contentPadding = PaddingValues(bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    itemsIndexed(sharedReports) { index, unlockedReport ->
                        ReportCard(
                            unlockedReport = unlockedReport,
                            onClick = {
                                if (!unlockedReport.isUnlocked) {
                                    selectedReportIndex = index
                                    showAccessDialog = true
                                } else {
                                    // If unlocked, show details
                                    onViewRouteDetails?.invoke(unlockedReport)
                                }
                            },
                            onFavoriteToggle = {
                                onReportsUpdate(sharedReports.toMutableList().also { list ->
                                    list[index] = list[index].copy(isFavorite = !list[index].isFavorite)
                                })
                            },
                            onCompletedToggle = {
                                onReportsUpdate(sharedReports.toMutableList().also { list ->
                                    list[index] = list[index].copy(isCompleted = !list[index].isCompleted)
                                })
                                // Save to file for visitors
                                if (user?.role == "Vizitator" && user.username.isNotBlank()) {
                                    if (!unlockedReport.isCompleted) {
                                        saveCompletedRoute(context, user.username, unlockedReport.report)
                                    }
                                }
                            }
                        )
                    }
                }
            }
        }
    }

    if (showAccessDialog && selectedReportIndex != null) {
        val selectedReport = sharedReports[selectedReportIndex!!].report

        TrailAccessDialog(
            reportName = selectedReport.trailName,
            onDismiss = { showAccessDialog = false },
            onConfirm = {
                val updatedReports = sharedReports.toMutableList().also { list ->
                    val updatedReport = list[selectedReportIndex!!].copy(
                        isUnlocked = true,
                        isCompleted = user?.role == "Vizitator" // Mark as completed for visitors
                    )
                    list[selectedReportIndex!!] = updatedReport
                }
                onReportsUpdate(updatedReports)

                // Save completed route badge for visitors
                if (user?.role == "Vizitator" && user.username.isNotBlank()) {
                    saveCompletedRoute(context, user.username, selectedReport)
                }

                showAccessDialog = false
                selectedReportIndex = null
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FavoriteReportsScreen(
    sharedReports: List<UnlockedScoutReport>,
    onReportsUpdate: (List<UnlockedScoutReport>) -> Unit,
    onBack: () -> Unit,
    onViewRouteDetails: ((UnlockedScoutReport) -> Unit)? = null,
    user: User? = null
) {
    val context = LocalContext.current
    val favoriteReports = sharedReports.filter { it.isFavorite }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Traseele Mele Favorite") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Înapoi")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = DARK_YELLOW,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                )
            )
        },
        containerColor = LIGHT_GREEN_BG
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
                .padding(horizontal = 16.dp)
        ) {
            if (favoriteReports.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            Icons.Filled.Star,
                            contentDescription = "Favorite",
                            tint = Color.Gray,
                            modifier = Modifier.size(64.dp)
                        )
                        Spacer(Modifier.height(16.dp))
                        Text(
                            text = "Nu ai trasee favorite",
                            style = MaterialTheme.typography.headlineSmall,
                            color = Color.DarkGray,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "Apasă pe steluță pentru a adăuga trasee la favorite",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.Gray,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                }
            } else {
                Text(
                    text = "${favoriteReports.size} trasee favorite:",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.Black,
                    modifier = Modifier.padding(vertical = 16.dp)
                )
                LazyColumn(
                    contentPadding = PaddingValues(bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(favoriteReports) { unlockedReport ->
                        val originalIndex = sharedReports.indexOf(unlockedReport)
                        ReportCard(
                            unlockedReport = unlockedReport,
                            onClick = {
                                if (unlockedReport.isUnlocked) {
                                    onViewRouteDetails?.invoke(unlockedReport)
                                }
                            },
                            onFavoriteToggle = {
                                onReportsUpdate(sharedReports.toMutableList().also { list ->
                                    list[originalIndex] = list[originalIndex].copy(isFavorite = !list[originalIndex].isFavorite)
                                })
                            },
                            onCompletedToggle = {
                                onReportsUpdate(sharedReports.toMutableList().also { list ->
                                    list[originalIndex] = list[originalIndex].copy(isCompleted = !list[originalIndex].isCompleted)
                                })
                                // Save to file for visitors
                                if (user?.role == "Vizitator" && user.username.isNotBlank()) {
                                    if (!unlockedReport.isCompleted) {
                                        saveCompletedRoute(context, user.username, unlockedReport.report)
                                    }
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RouteDetailsScreen(
    unlockedReport: UnlockedScoutReport,
    user: User?,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val report = unlockedReport.report
    val dateFormat = remember { SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault()) }

    // Load feedback for this route
    var routeFeedbacks by remember(report.timestamp) {
        mutableStateOf(loadFeedbackForRoute(context, report.timestamp))
    }

    // State for adding new feedback (only for visitors)
    var showFeedbackDialog by remember { mutableStateOf(false) }
    var feedbackComment by remember { mutableStateOf("") }
    var feedbackRating by remember { mutableStateOf(5) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(report.trailName) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Înapoi")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = DARK_GREEN,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                )
            )
        },
        containerColor = LIGHT_GREEN_BG
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Basic Information Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Informații Generale",
                        style = MaterialTheme.typography.titleLarge,
                        color = DARK_GREEN,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(12.dp))
                    ProfileDetail("Nume Traseu", report.trailName)
                    ProfileDetail("Dificultate", report.difficulty)
                    ProfileDetail("Durată", report.duration)
                    ProfileDetail("Zi/Noapte", report.dayNight)
                    ProfileDetail("Dată & Oră", dateFormat.format(Date(report.timestamp)))
                    ProfileDetail("Locație Start", report.startingAddress)
                }
            }

            // Description Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Descriere Detaliată",
                        style = MaterialTheme.typography.titleMedium,
                        color = DARK_GREEN,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = report.description,
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color.Black
                    )
                }
            }

            // Tips Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Sfaturi pentru Vizitatori",
                        style = MaterialTheme.typography.titleMedium,
                        color = DARK_GREEN,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = report.tips,
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color.Black
                    )
                }
            }

            // Equipment Card
            if (report.equipmentNeeded.isNotBlank()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Echipament Necesar",
                            style = MaterialTheme.typography.titleMedium,
                            color = DARK_GREEN,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = report.equipmentNeeded,
                            style = MaterialTheme.typography.bodyLarge,
                            color = Color.Black
                        )
                    }
                }
            }

            // PREMIUM CONTENT - Always visible for scouts, only if unlocked for visitors
            val showPremiumContent = user?.role == "Cercetaș" || unlockedReport.isUnlocked
            if (showPremiumContent) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = LIGHT_YELLOW.copy(alpha = 0.3f)),
                    border = BorderStroke(2.dp, DARK_YELLOW),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "🌟 Conținut Premium",
                                style = MaterialTheme.typography.titleLarge,
                                color = DARK_YELLOW,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(Modifier.height(16.dp))

                        // Birds
                        if (report.birds.isNotBlank()) {
                            Card(
                                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text(
                                        text = "🦅 Păsări Observabile",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = DARK_GREEN,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(Modifier.height(8.dp))
                                    Text(
                                        text = report.birds,
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = Color.Black
                                    )
                                }
                            }
                        }

                        // Rare Plants
                        if (report.rarePlants.isNotBlank()) {
                            Card(
                                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text(
                                        text = "🌿 Plante Rare și Spectaculoase",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = DARK_GREEN,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(Modifier.height(8.dp))
                                    Text(
                                        text = report.rarePlants,
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = Color.Black
                                    )
                                }
                            }
                        }

                        // Spectacular Views
                        if (report.spectacularViews.isNotBlank()) {
                            Card(
                                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text(
                                        text = "🏔️ Priveliști Spectaculoase",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = DARK_GREEN,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(Modifier.height(8.dp))
                                    Text(
                                        text = report.spectacularViews,
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = Color.Black
                                    )
                                }
                            }
                        }

                        // Interesting Species
                        if (report.interestingSpecies.isNotBlank()) {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text(
                                        text = "🦋 Specii Interesante (Păsări, Animale, Plante)",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = DARK_GREEN,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(Modifier.height(8.dp))
                                    Text(
                                        text = report.interestingSpecies,
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = Color.Black,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Feedback/Comments Section
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "💬 Feedback și Comentarii (${routeFeedbacks.size})",
                            style = MaterialTheme.typography.titleMedium,
                            color = DARK_GREEN,
                            fontWeight = FontWeight.Bold
                        )
                        // Show add feedback button only for visitors
                        if (user?.role == "Vizitator" || user?.role == null) {
                            Button(
                                onClick = { showFeedbackDialog = true },
                                colors = ButtonDefaults.buttonColors(containerColor = DARK_GREEN),
                                modifier = Modifier.height(36.dp)
                            ) {
                                Icon(Icons.Filled.Star, contentDescription = "Adaugă", modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Adaugă Feedback", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }

                    Spacer(Modifier.height(12.dp))

                    if (routeFeedbacks.isEmpty()) {
                        Text(
                            text = "Niciun feedback încă. Fii primul care lasă un comentariu!",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.Gray,
                            fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                        )
                    } else {
                        routeFeedbacks.forEach { feedback ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 8.dp),
                                colors = CardDefaults.cardColors(containerColor = LIGHT_GREEN_BG.copy(alpha = 0.5f)),
                                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = feedback.username,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = DARK_GREEN,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Row {
                                            repeat(feedback.rating) {
                                                Icon(
                                                    Icons.Filled.Star,
                                                    contentDescription = "Stea",
                                                    tint = GOLD_STAR,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        }
                                    }
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = dateFormat.format(Date(feedback.timestamp)),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.Gray
                                    )
                                    Spacer(Modifier.height(8.dp))
                                    Text(
                                        text = feedback.comment,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = Color.Black
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
        }
    }

    // Feedback Dialog
    if (showFeedbackDialog) {
        AlertDialog(
            onDismissRequest = { showFeedbackDialog = false },
            title = { Text("Adaugă Feedback", color = DARK_GREEN, fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    Text("Rating:", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(bottom = 8.dp))
                    Row {
                        repeat(5) { index ->
                            IconButton(
                                onClick = { feedbackRating = index + 1 }
                            ) {
                                Icon(
                                    Icons.Filled.Star,
                                    contentDescription = "${index + 1} stele",
                                    tint = if (index < feedbackRating) GOLD_STAR else Color.Gray.copy(alpha = 0.3f),
                                    modifier = Modifier.size(32.dp)
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                    OutlinedTextField(
                        value = feedbackComment,
                        onValueChange = { feedbackComment = it },
                        label = { Text("Comentariu") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 4,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.Black,
                            unfocusedTextColor = Color.Black,
                            focusedBorderColor = DARK_GREEN,
                            unfocusedBorderColor = Color.Gray
                        )
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (feedbackComment.isNotBlank()) {
                            val feedback = RouteFeedback(
                                routeTimestamp = report.timestamp,
                                username = user?.username ?: "Anonim",
                                comment = feedbackComment.trim(),
                                rating = feedbackRating
                            )
                            saveFeedbackToFile(context, feedback)
                            // Reload feedback to show the new one
                            routeFeedbacks = loadFeedbackForRoute(context, report.timestamp)
                            showFeedbackDialog = false
                            feedbackComment = ""
                            feedbackRating = 5
                        }
                    },
                    enabled = feedbackComment.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = DARK_GREEN)
                ) {
                    Text("Trimite")
                }
            },
            dismissButton = {
                TextButton(onClick = { showFeedbackDialog = false }) {
                    Text("Anulează", color = DARK_GREEN)
                }
            }
        )
    }
}

@Composable
fun ReportCard(
    unlockedReport: UnlockedScoutReport,
    onClick: () -> Unit,
    onFavoriteToggle: (() -> Unit)? = null,
    onViewDetails: (() -> Unit)? = null,
    onCompletedToggle: (() -> Unit)? = null
) {
    val dateFormat = remember { SimpleDateFormat("dd MMM, HH:mm", Locale.getDefault()) }
    val report = unlockedReport.report

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = report.trailName,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = DARK_GREEN,
                    modifier = Modifier.weight(1f)
                )
                Row {
                    if (onCompletedToggle != null) {
                        IconButton(
                            onClick = onCompletedToggle,
                            modifier = Modifier.size(40.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = if (unlockedReport.isCompleted) "Marcat ca completat" else "Marchează ca completat",
                                tint = if (unlockedReport.isCompleted) Color(0xFF81D4FA) else Color.Gray.copy(alpha = 0.3f),
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }
                    if (onFavoriteToggle != null) {
                        IconButton(
                            onClick = onFavoriteToggle,
                            modifier = Modifier.size(40.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Star,
                                contentDescription = if (unlockedReport.isFavorite) "Elimină din favorite" else "Adaugă la favorite",
                                tint = if (unlockedReport.isFavorite) GOLD_STAR else Color.Gray.copy(alpha = 0.3f),
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(4.dp))
            ProfileDetail(label = "Dificultate", value = report.difficulty, labelColor = Color.DarkGray, valueColor = Color.Black)
            ProfileDetail(label = "Durată", value = report.duration, labelColor = Color.DarkGray, valueColor = Color.Black)
            ProfileDetail(label = "Dată & Oră", value = dateFormat.format(Date(report.timestamp)), labelColor = Color.DarkGray, valueColor = Color.Black)
            Spacer(Modifier.height(8.dp))

            // FREE CONTENT - Always visible
            Text(
                text = "Locație Start: ${report.startingAddress}",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )
            Text(
                text = "Descriere: ${report.description}",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.Black,
                modifier = Modifier.padding(top = 8.dp)
            )
            Text(
                text = "Sfaturi: ${report.tips}",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.Black,
                modifier = Modifier.padding(top = 4.dp)
            )
            if (report.equipmentNeeded.isNotBlank()) {
                Text(
                    text = "Echipament Necesar: ${report.equipmentNeeded}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = DARK_GREEN,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            Spacer(Modifier.height(12.dp))

            // PREMIUM CONTENT - Always visible for scouts, only if unlocked for visitors
            // Note: This is handled in RouteDetailsScreen, but we show preview here
            if (unlockedReport.isUnlocked) {
                Divider(color = DARK_YELLOW, thickness = 2.dp)
                Spacer(Modifier.height(12.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = LIGHT_YELLOW.copy(alpha = 0.3f)),
                    border = BorderStroke(1.dp, DARK_YELLOW)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "🌟 Conținut Premium Deblocat",
                                style = MaterialTheme.typography.titleMedium,
                                color = DARK_YELLOW,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(Modifier.height(12.dp))

                        // Birds Section
                        if (report.birds.isNotBlank()) {
                            Card(
                                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(
                                        text = "🦅 Păsări Observabile",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = DARK_GREEN,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(Modifier.height(6.dp))
                                    Text(
                                        text = report.birds,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = Color.Black
                                    )
                                }
                            }
                        }

                        // Rare Plants Section
                        if (report.rarePlants.isNotBlank()) {
                            Card(
                                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(
                                        text = "🌿 Plante Rare și Spectaculoase",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = DARK_GREEN,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(Modifier.height(6.dp))
                                    Text(
                                        text = report.rarePlants,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = Color.Black
                                    )
                                }
                            }
                        }

                        // Spectacular Views Section
                        if (report.spectacularViews.isNotBlank()) {
                            Card(
                                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(
                                        text = "🏔️ Priveliști Spectaculoase",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = DARK_GREEN,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(Modifier.height(6.dp))
                                    Text(
                                        text = report.spectacularViews,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = Color.Black
                                    )
                                }
                            }
                        }

                        // Interesting Species Section
                        if (report.interestingSpecies.isNotBlank()) {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(
                                        text = "🦋 Specii Interesante (Păsări, Animale, Plante)",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = DARK_GREEN,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(Modifier.height(6.dp))
                                    Text(
                                        text = report.interestingSpecies,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = Color.Black,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                Divider(color = Color.Gray, thickness = 1.dp)
                Spacer(Modifier.height(8.dp))
                Text(
                    "🔒 Apasă pentru a debloca conținut premium (50 Lei)\nPăsări rare, plante spectaculoase și priveliști unice!",
                    style = MaterialTheme.typography.labelMedium,
                    color = ERROR_COLOR,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun TrailAccessDialog(
    reportName: String,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                "Acces Restricționat!",
                fontWeight = FontWeight.Bold,
                color = DARK_GREEN
            )
        },
        text = {
            Column {
                Text(
                    text = "Vrei să experimentezi mai mult? Descoperă acest traseu ($reportName) pentru 50 Lei.",
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                Text(
                    text = "Cost: 50 Lei (Simulare)",
                    style = MaterialTheme.typography.titleLarge,
                    color = ERROR_COLOR
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(containerColor = DARK_GREEN)
            ) {
                Text("Simulează Achitarea și Vezi Detaliile")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text("Anulează", color = DARK_GREEN)
            }
        }
    )
}

@Composable
fun TrailMapScreen() {
    val context = LocalContext.current
    val reports = remember { loadAllReportsFromFile(context) }

    val reportAddresses = remember(reports) {
        reports.map { it.startingAddress }.distinct()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LIGHT_GREEN_BG)
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Harta Traseelor Raportate",
            style = MaterialTheme.typography.headlineSmall,
            color = Color.Black,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(400.dp),
            colors = CardDefaults.cardColors(containerColor = SIMULATED_MAP_COLOR),
            border = BorderStroke(2.dp, DARK_GREEN)
        ) {
            Box(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    Text(
                        "Vizualizare pe Hartă",
                        style = MaterialTheme.typography.titleMedium,
                        color = DARK_GREEN
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Această secțiune ar arăta locațiile de start pe o hartă.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.Black
                    )
                    Divider(Modifier.padding(vertical = 16.dp), color = Color.Gray.copy(alpha = 0.5f))
                    Text(
                        "Locații de Start Raportate (${reportAddresses.size}):",
                        style = MaterialTheme.typography.titleSmall,
                        color = Color.Black
                    )
                    Spacer(Modifier.height(8.dp))
                    LazyColumn(
                        modifier = Modifier.heightIn(max = 200.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        if (reportAddresses.isNotEmpty()) {
                            items(reportAddresses) { address ->
                                Text("• $address", style = MaterialTheme.typography.bodySmall, color = Color.Black)
                            }
                        } else {
                            item {
                                Text("Niciun traseu salvat pentru afișare.", style = MaterialTheme.typography.bodySmall, color = Color.Black)
                            }
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
fun VisitorChoiceScreen(
    onViewReports: () -> Unit,
    onViewFavorites: () -> Unit,
    onViewCompleted: () -> Unit,
    onBackToMain: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp)
            .fillMaxHeight()
            .background(LIGHT_GREEN_BG),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Activitatea Cercetașului pentru o Zi",
            style = MaterialTheme.typography.headlineMedium,
            color = Color.Black,
            modifier = Modifier.padding(bottom = 32.dp)
        )

        OutlinedButton(
            onClick = onViewReports,
            border = BorderStroke(1.dp, DARK_GREEN),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = DARK_GREEN),
            modifier = Modifier.fillMaxWidth().height(60.dp)
        ) {
            Text("Vizualizează Traseele")
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = onViewFavorites,
            colors = ButtonDefaults.buttonColors(
                containerColor = LIGHT_YELLOW,
                contentColor = DARK_YELLOW
            ),
            modifier = Modifier.fillMaxWidth().height(60.dp)
        ) {
            Icon(
                Icons.Filled.Star,
                contentDescription = "Favorite",
                tint = DARK_YELLOW,
                modifier = Modifier.size(20.dp)
            )
            Spacer(Modifier.width(8.dp))
            Text("Traseele Mele Favorite")
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = onViewCompleted,
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF81D4FA),
                contentColor = Color.Black
            ),
            modifier = Modifier.fillMaxWidth().height(60.dp)
        ) {
            Icon(
                Icons.Filled.CheckCircle,
                contentDescription = "Completate",
                tint = Color.Black,
                modifier = Modifier.size(20.dp)
            )
            Spacer(Modifier.width(8.dp))
            Text("Traseele Mele Completate", color = Color.Black)
        }

        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Composable
@OptIn(ExperimentalMaterial3Api::class)

fun CompletedRoutesScreen(
    user: User?,
    sharedReports: List<UnlockedScoutReport>,
    onBack: () -> Unit,
    onReportsUpdate: (List<UnlockedScoutReport>) -> Unit
) {
    val context = LocalContext.current
    // Get completed routes from sharedReports (marked with checkmark)
    val completedRoutesFromReports = remember(sharedReports) {
        sharedReports.filter { it.isCompleted }
    }

    // Also load from file for backward compatibility
    val completedRoutesFromFile = remember(user?.username) {
        if (user?.username != null) {
            loadCompletedRoutes(context, user.username)
        } else {
            emptyList()
        }
    }

    // Combine both sources, prioritizing sharedReports
    val allCompletedRoutes = remember(completedRoutesFromReports, completedRoutesFromFile) {
        val fromReports = completedRoutesFromReports.map { RouteBadge(
            routeName = it.report.trailName,
            routeTimestamp = it.report.timestamp,
            color = getBadgeColorForRoute(it.report.trailName),
            completedDate = System.currentTimeMillis()
        ) }
        // Combine and remove duplicates by routeTimestamp
        (fromReports + completedRoutesFromFile).distinctBy { it.routeTimestamp }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Traseele Mele Completate") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Înapoi")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF81D4FA),
                    titleContentColor = Color.Black,
                    navigationIconContentColor = Color.Black
                )
            )
        },
        containerColor = LIGHT_GREEN_BG
    ) { paddingValues ->
        if (allCompletedRoutes.isEmpty()) {
            Box(
                modifier = Modifier
                    .padding(paddingValues)
                    .fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        Icons.Filled.Star,
                        contentDescription = "Badge",
                        tint = Color.Gray,
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(Modifier.height(16.dp))
                    Text(
                        text = "Nu ai completat niciun traseu încă",
                        style = MaterialTheme.typography.headlineSmall,
                        color = Color.DarkGray,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "Deblochează trasee pentru a câștiga badge-uri!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.Gray,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .padding(paddingValues)
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(allCompletedRoutes) { badge ->
                    val routeColor = getBadgeColorForRoute(badge.routeName)
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = routeColor.copy(alpha = 0.2f)),
                        border = BorderStroke(2.dp, routeColor),
                        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(60.dp)
                                    .background(
                                        routeColor,
                                        androidx.compose.foundation.shape.CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Filled.Star,
                                    contentDescription = "Badge",
                                    tint = Color.White,
                                    modifier = Modifier.size(32.dp)
                                )
                            }
                            Spacer(Modifier.width(16.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = badge.routeName,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.Black
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = "Traseu Completat",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color.DarkGray
                                )
                                Text(
                                    text = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(badge.completedDate)),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.Gray
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

fun getBadgeColorForRoute(routeName: String): Color {
    val colors = listOf(
        Color(0xFFFF5722), // Orange
        Color(0xFF2196F3), // Blue
        Color(0xFF9C27B0), // Purple
        Color(0xFF4CAF50), // Green
        Color(0xFFFF9800), // Deep Orange
        Color(0xFF00BCD4), // Cyan
        Color(0xFFE91E63), // Pink
        Color(0xFF795548)  // Brown
    )
    return colors[routeName.hashCode().absoluteValue % colors.size]
}

fun saveCompletedRoute(context: Context, username: String, route: ScoutReport) {
    val fileName = "completed_routes_$username.txt"
    val file = File(context.filesDir, fileName)

    val routeData = "${route.timestamp}|${route.trailName}|${System.currentTimeMillis()}\n"

    try {
        FileWriter(file, true).use { writer ->
            writer.append(routeData)
        }
    } catch (e: Exception) {
        e.printStackTrace()
    }
}

fun loadCompletedRoutes(context: Context, username: String): List<RouteBadge> {
    val fileName = "completed_routes_$username.txt"
    val file = File(context.filesDir, fileName)
    val badges = mutableListOf<RouteBadge>()

    if (!file.exists()) return badges

    try {
        BufferedReader(InputStreamReader(file.inputStream())).use { reader ->
            var line: String?
            while (reader.readLine().also { line = it } != null) {
                line?.let { currentLine ->
                    val parts = currentLine.split("|")
                    if (parts.size >= 3) {
                        try {
                            val routeTimestamp = parts[0].trim().toLong()
                            val routeName = parts[1].trim()
                            val completedDate = parts[2].trim().toLong()
                            val color = getBadgeColorForRoute(routeName)
                            badges.add(RouteBadge(routeName, routeTimestamp, color, completedDate))
                        } catch (e: Exception) {
                            e.printStackTrace()
                        }
                    }
                }
            }
        }
    } catch (e: Exception) {
        e.printStackTrace()
    }
    return badges.sortedByDescending { it.completedDate }
}

@Composable
fun ScoutReportChoiceScreen(
    onNewReport: () -> Unit,
    onViewReports: () -> Unit,
    onViewFavorites: () -> Unit,
    onBackToMain: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp)
            .fillMaxHeight()
            .background(LIGHT_GREEN_BG),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Activitatea Cercetașului",
            style = MaterialTheme.typography.headlineMedium,
            color = Color.Black,
            modifier = Modifier.padding(bottom = 32.dp)
        )

        Button(
            onClick = onNewReport,
            colors = ButtonDefaults.buttonColors(
                containerColor = DARK_GREEN,
                contentColor = LIGHT_GREEN_BG
            ),
            modifier = Modifier.fillMaxWidth().height(60.dp)
        ) {
            Text("Adauga Traseu Nou")
        }

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedButton(
            onClick = onViewReports,
            border = BorderStroke(1.dp, DARK_GREEN),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = DARK_GREEN),
            modifier = Modifier.fillMaxWidth().height(60.dp)
        ) {
            Text("Vizualizează Traseele")
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = onViewFavorites,
            colors = ButtonDefaults.buttonColors(
                containerColor = LIGHT_YELLOW,
                contentColor = DARK_YELLOW
            ),
            modifier = Modifier.fillMaxWidth().height(60.dp)
        ) {
            Icon(
                Icons.Filled.Star,
                contentDescription = "Favorite",
                tint = DARK_YELLOW,
                modifier = Modifier.size(20.dp)
            )
            Spacer(Modifier.width(8.dp))
            Text("Traseele Mele Favorite")
        }

        Spacer(modifier = Modifier.height(32.dp))
    }
}

// ----------------------------------------------------------------------
// ## 3. Ecrane Profil (Scout și Vizitator)
// ----------------------------------------------------------------------

@Composable
fun ProfileDetail(label: String, value: String, labelColor: Color = Color.DarkGray, valueColor: Color = Color.Black) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = "$label:", style = MaterialTheme.typography.bodyMedium, color = labelColor)
        Text(text = value, style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold), color = valueColor)
    }
}

@Composable
fun StarBadges(count: Int) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.padding(vertical = 8.dp)
    ) {
        repeat(count) {
            Icon(
                Icons.Filled.Star,
                contentDescription = "Insignă Stea ${it + 1}",
                tint = Color(0xFFFDD835),
                modifier = Modifier.size(32.dp)
            )
        }
    }
}

// Interactive Romania Map Component showing all available routes
@Composable
fun InteractiveRomaniaRouteMap(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val allRoutes = remember { loadAllReportsFromFile(context) }
    var routePath by remember { mutableStateOf<List<Offset>>(emptyList()) }
    var selectedRouteIndex by remember { mutableStateOf<Int?>(null) }

    // Generate visual positions for routes on the map
    val routePositions = remember(allRoutes) {
        allRoutes.mapIndexed { index, route ->
            val angle = (index * 360f / allRoutes.size.coerceAtLeast(1)) * Math.PI / 180f
            val centerX = 0.5f
            val centerY = 0.5f
            val radius = 0.25f + (index % 3) * 0.1f // Vary radius for visual distribution
            Pair(
                route,
                Offset(
                    (centerX + radius * kotlin.math.cos(angle).toFloat()),
                    (centerY + radius * kotlin.math.sin(angle).toFloat())
                )
            )
        }
    }

    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(2.dp, DARK_GREEN),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Display Romania map image as background
            Image(
                painter = painterResource(id = R.drawable.romania_map),
                contentDescription = "Harta României",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Fit
            )

            // Canvas layer on top for drawing routes
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(Unit) {
                        detectDragGestures(
                            onDragStart = { offset ->
                                routePath = listOf(offset)
                            },
                            onDrag = { change, _ ->
                                change.consume()
                                routePath = routePath + change.position
                            },
                            onDragEnd = {
                                // Keep the drawn path
                            }
                        )
                    }
            ) {
                val canvasWidth = size.width
                val canvasHeight = size.height

                // Draw all available routes as paths
                routePositions.forEachIndexed { index, (route, startPos) ->
                    val routeColor = when (index % 4) {
                        0 -> androidx.compose.ui.graphics.Color(0xFFFF5722) // Orange
                        1 -> androidx.compose.ui.graphics.Color(0xFF2196F3) // Blue
                        2 -> androidx.compose.ui.graphics.Color(0xFF9C27B0) // Purple
                        else -> androidx.compose.ui.graphics.Color(0xFF4CAF50) // Green
                    }

                    // Create a visual route path (curved line)
                    val endPos = Offset(
                        startPos.x * canvasWidth + (index % 5 - 2) * 30f,
                        startPos.y * canvasHeight + (index % 3 - 1) * 40f
                    )

                    val routePathVisual = Path().apply {
                        moveTo(startPos.x * canvasWidth, startPos.y * canvasHeight)
                        // Create a curved path
                        quadraticBezierTo(
                            (startPos.x + endPos.x / canvasWidth) / 2 * canvasWidth,
                            (startPos.y + endPos.y / canvasHeight) / 2 * canvasHeight,
                            endPos.x,
                            endPos.y
                        )
                    }

                    drawPath(
                        path = routePathVisual,
                        color = routeColor,
                        style = Stroke(width = 4f)
                    )

                    // Draw start point marker
                    drawCircle(
                        color = routeColor,
                        radius = 8f,
                        center = Offset(startPos.x * canvasWidth, startPos.y * canvasHeight)
                    )

                    // Draw end point marker
                    drawCircle(
                        color = routeColor.copy(alpha = 0.7f),
                        radius = 6f,
                        center = endPos
                    )
                }

                // Draw user-drawn route path
                if (routePath.size >= 2) {
                    val path = Path()
                    routePath.forEachIndexed { index, point ->
                        if (index == 0) {
                            path.moveTo(point.x, point.y)
                        } else {
                            path.lineTo(point.x, point.y)
                        }
                    }
                    drawPath(
                        path = path,
                        color = androidx.compose.ui.graphics.Color.Red,
                        style = Stroke(width = 5f)
                    )

                    routePath.forEach { point ->
                        drawCircle(
                            color = androidx.compose.ui.graphics.Color.Red,
                            radius = 6f,
                            center = point
                        )
                    }
                }
            }

            // Legend showing route count
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(12.dp)
            ) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.9f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(8.dp)) {
                        Text(
                            text = "Trasee Disponibile: ${allRoutes.size}",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.Black,
                            fontWeight = FontWeight.Bold
                        )
                        if (allRoutes.isNotEmpty()) {
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "• Trasee colorate pe hartă\n• Apasă și trage pentru traseu nou",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.DarkGray
                            )
                        }
                    }
                }
            }

            // Instructions overlay (only if no routes exist)
            if (allRoutes.isEmpty() && routePath.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Icon(
                            Icons.Filled.LocationOn,
                            contentDescription = "Hartă",
                            tint = DARK_GREEN,
                            modifier = Modifier.size(32.dp)
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "Trasează traseul pe hartă",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.Black,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Apasă și trage cu degetul",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.Gray,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                }
            }

            // Clear button
            if (routePath.isNotEmpty()) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                ) {
                    Button(
                        onClick = { routePath = emptyList() },
                        colors = ButtonDefaults.buttonColors(containerColor = ERROR_COLOR),
                        modifier = Modifier.size(40.dp)
                    ) {
                        Icon(
                            Icons.Filled.Delete,
                            contentDescription = "Șterge",
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ProfileScreen(user: User?, onLogout: () -> Unit) {
    val context = LocalContext.current
    val username = user?.username ?: "N/A"
    val email = user?.email ?: "N/A"
    val role = user?.role ?: "Cercetaș"
    val specificLabel = "Asociație"
    val specificValue = user?.specificLocationOrAssociation ?: "N/A"

    // Load user points (reload from file to get latest)
    val userPoints = remember(user?.username) {
        if (user?.username != null) {
            findUserForLogin(context, user.username, user.password)?.points ?: user.points
        } else {
            user?.points ?: 0
        }
    }

    val currentBadge = getCurrentBadge(userPoints)
    val nextBadge = getNextBadge(userPoints)
    val progressToNext = if (nextBadge != null) {
        val progress = ((userPoints - currentBadge.minPoints).toFloat() / (nextBadge.minPoints - currentBadge.minPoints).toFloat()).coerceIn(0f, 1f)
        progress
    } else {
        1f // Max level reached
    }

    // Load real reports data
    val allReports = remember { loadAllReportsFromFile(context) }
    val totalReports = allReports.size
    val uniqueTrailsCount = allReports.map { it.trailName }.distinct().size

    // Calculate total duration from all reports
    val totalDurationHours = allReports.map { report ->
        when (report.duration) {
            "1-2 ore" -> 2
            "2-4 ore" -> 4
            "4-8 ore" -> 8
            "Peste 8 ore" -> 12 // estimate 12 hours for "Peste 8 ore"
            else -> 0
        }
    }.sum()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LIGHT_GREEN_BG)
            .padding(horizontal = 24.dp)
            .imePadding()
            .systemBarsPadding()
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(modifier = Modifier.fillMaxWidth().padding(top = 16.dp, bottom = 24.dp)) {
            Text(
                text = "Profilul Meu (Cercetaș)",
                style = MaterialTheme.typography.headlineLarge,
                color = Color.Black,
                fontWeight = FontWeight.Bold
            )
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = LIGHT_GREEN_BG),
            border = BorderStroke(1.dp, Color.Transparent),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                ProfileDetail("Nume", username)
                ProfileDetail("Email", email)
                ProfileDetail("Rol", role)
                ProfileDetail(specificLabel, specificValue)
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.LocationOn, contentDescription = "Hartă", tint = DARK_GREEN)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        "Activitate Trasee",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.Black
                    )
                }

                Divider(Modifier.padding(vertical = 8.dp), color = Color.Transparent)

                ProfileDetail("Trasee SALVATE", "$totalReports")
                ProfileDetail("Trasee Unice Documentate", "$uniqueTrailsCount")
                ProfileDetail("Durată Totală Estimată", "$totalDurationHours ore")

                Spacer(modifier = Modifier.height(16.dp))

                // Interactive Romania Map for Route Drawing
                InteractiveRomaniaRouteMap(modifier = Modifier.fillMaxWidth().height(250.dp))
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Punctaj Total", style = MaterialTheme.typography.titleMedium, color = Color.Black)
                Text(
                    text = "$userPoints Puncte",
                    style = MaterialTheme.typography.displaySmall,
                    color = DARK_GREEN,
                    modifier = Modifier.padding(vertical = 8.dp)
                )

                Spacer(Modifier.height(16.dp))

                // Current Badge
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = currentBadge.color.copy(alpha = 0.2f)),
                    border = BorderStroke(2.dp, currentBadge.color)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "🏆 Badge Curent",
                            style = MaterialTheme.typography.titleSmall,
                            color = Color.Black,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(8.dp))
                        Box(
                            modifier = Modifier
                                .size(80.dp)
                                .background(
                                    currentBadge.color,
                                    shape = androidx.compose.foundation.shape.CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = currentBadge.name,
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                        }
                    }
                }

                // Progress to next badge
                if (nextBadge != null) {
                    Spacer(Modifier.height(16.dp))
                    Text(
                        text = "Progres către: ${nextBadge.name}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.Black
                    )
                    Spacer(Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = progressToNext,
                        modifier = Modifier.fillMaxWidth().height(8.dp),
                        color = nextBadge.color,
                        trackColor = Color.LightGray
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "${userPoints} / ${nextBadge.minPoints} puncte",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.Gray
                    )
                } else {
                    Spacer(Modifier.height(16.dp))
                    Text(
                        text = "🎉 Ai atins nivelul maxim!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = DARK_GREEN,
                        fontWeight = FontWeight.Bold
                    )
                }

                Divider(Modifier.padding(vertical = 8.dp), color = Color.Gray.copy(alpha = 0.5f))

                Text("Insigne Disponibile", style = MaterialTheme.typography.titleMedium, color = Color.Black)
                Spacer(Modifier.height(12.dp))

                // Display all badges
                BADGE_LEVELS.forEach { badge ->
                    val isEarned = userPoints >= badge.minPoints
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .background(
                                        if (isEarned) badge.color else Color.Gray.copy(alpha = 0.3f),
                                        shape = androidx.compose.foundation.shape.CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (isEarned) {
                                    Icon(
                                        Icons.Filled.Star,
                                        contentDescription = badge.name,
                                        tint = Color.White,
                                        modifier = Modifier.size(24.dp)
                                    )
                                } else {
                                    Icon(
                                        Icons.Filled.Star,
                                        contentDescription = badge.name,
                                        tint = Color.Gray,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                            }
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = badge.name,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (isEarned) Color.Black else Color.Gray,
                                    fontWeight = if (isEarned) FontWeight.Bold else FontWeight.Normal
                                )
                                Text(
                                    text = "${badge.minPoints} puncte",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.Gray
                                )
                            }
                        }
                        if (isEarned) {
                            Text(
                                text = "✓",
                                style = MaterialTheme.typography.titleMedium,
                                color = badge.color,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }


        Spacer(modifier = Modifier.height(32.dp).weight(1f))

        Button(
            onClick = onLogout,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = ERROR_COLOR)
        ) {
            Icon(Icons.Filled.ExitToApp, contentDescription = "Logout")
            Spacer(Modifier.width(8.dp))
            Text("Deconectare")
        }
    }
}

@Composable
fun VisitorProfileScreen(user: User?, onLogout: () -> Unit) {
    val username = user?.username ?: "N/A"
    val email = user?.email ?: "N/A"
    val specificLabel = "Locație de Interes"
    val specificValue = user?.specificLocationOrAssociation ?: "N/A"

    val totalReportsSeen = 85
    val bookmarkedReports = 15

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LIGHT_GREEN_BG)
            .padding(24.dp)
            .imePadding()
            .systemBarsPadding()
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Profilul Meu (Cercetaș pentru o Zi)",
            style = MaterialTheme.typography.headlineLarge,
            color = Color.Black,
            modifier = Modifier.padding(bottom = 24.dp)
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                ProfileDetail("Nume", username)
                ProfileDetail("Email", email)
                ProfileDetail("Rol", "Cercetaș pentru o Zi")
                ProfileDetail(specificLabel, specificValue)
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.LocationOn, contentDescription = "Vizualizări", tint = DARK_GREEN)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        "Vizualizări Trasee",
                        style = MaterialTheme.typography.titleMedium,
                        color = DARK_GREEN
                    )
                }

                Divider(Modifier.padding(vertical = 8.dp), color = Color.Gray.copy(alpha = 0.5f))

                ProfileDetail("Trasee Văzute", "$totalReportsSeen")
                ProfileDetail("Trasee Salvate", "$bookmarkedReports")
                ProfileDetail("Trasee de Interes", "4")
            }
        }

        Spacer(modifier = Modifier.height(32.dp).weight(1f))

        Button(
            onClick = onLogout,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = ERROR_COLOR)
        ) {
            Icon(Icons.Filled.ExitToApp, contentDescription = "Logout")
            Spacer(Modifier.width(8.dp))
            Text("Deconectare")
        }
    }
}


// ----------------------------------------------------------------------
// ## 4. Main App Screen (Navigare Jos)
// ----------------------------------------------------------------------

@Composable
fun MainAppScreen(user: User?, onLogout: () -> Unit, onNavigateToReport: () -> Unit) {
    var selectedTab by rememberSaveable { mutableStateOf(MainScreenTab.PROFILE) }
    var scoutReportTab by rememberSaveable { mutableStateOf(ScoutReportTab.CHOICE) }
    var visitorTab by rememberSaveable { mutableStateOf(VisitorTab.CHOICE) }
    val context = LocalContext.current
    var snackbarMessage by remember { mutableStateOf<String?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    // Shared state for all reports with their favorite status
    val loadedReports = remember { loadAllReportsFromFile(context) }
    var sharedReports by remember(user?.role) {
        mutableStateOf(loadedReports.map {
            // Automatically unlock all reports for scouts
            UnlockedScoutReport(it, isUnlocked = user?.role == "Cercetaș", isFavorite = false, isCompleted = false)
        })
    }
    var selectedRouteForDetails by remember { mutableStateOf<UnlockedScoutReport?>(null) }

    LaunchedEffect(snackbarMessage) {
        if (snackbarMessage != null) {
            scope.launch {
                snackbarHostState.showSnackbar(
                    message = snackbarMessage!!,
                    duration = SnackbarDuration.Short
                )
                snackbarMessage = null
            }
        }
    }

    Scaffold(
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState)
        },
        bottomBar = {
            NavigationBar(
                containerColor = Color.White
            ) {
                NavigationBarItem(
                    icon = { Icon(Icons.Filled.List, contentDescription = "Trasee") },
                    label = { Text("Trasee") },
                    selected = selectedTab == MainScreenTab.REPORT,
                    onClick = {
                        selectedTab = MainScreenTab.REPORT
                        if (user?.role == "Cercetaș") {
                            scoutReportTab = ScoutReportTab.CHOICE
                        } else {
                            visitorTab = VisitorTab.CHOICE
                        }
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = DARK_GREEN,
                        selectedTextColor = DARK_GREEN,
                        indicatorColor = LIGHT_GREEN_BG
                    )
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Filled.AccountCircle, contentDescription = "Profil") },
                    label = { Text("Profil") },
                    selected = selectedTab == MainScreenTab.PROFILE,
                    onClick = { selectedTab = MainScreenTab.PROFILE },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = DARK_GREEN,
                        selectedTextColor = DARK_GREEN,
                        indicatorColor = LIGHT_GREEN_BG
                    )
                )
            }
        },
        containerColor = LIGHT_GREEN_BG
    ) { paddingValues ->
        Column(modifier = Modifier.padding(paddingValues).fillMaxSize()) {
            when (selectedTab) {
                MainScreenTab.REPORT -> {
                    if (user?.role == "Cercetaș") {
                        when (scoutReportTab) {
                            ScoutReportTab.CHOICE -> ScoutReportChoiceScreen(
                                onNewReport = { scoutReportTab = ScoutReportTab.NEW_REPORT },
                                onViewReports = { scoutReportTab = ScoutReportTab.VIEW_REPORTS },
                                onViewFavorites = { scoutReportTab = ScoutReportTab.FAVORITES },
                                onBackToMain = { /* Already at main */ }
                            )
                            ScoutReportTab.NEW_REPORT -> ScoutReportScreen(
                                onReportSubmitted = { report ->
                                    // Add the new report to sharedReports immediately (auto-unlock for scouts)
                                    sharedReports = listOf(UnlockedScoutReport(report, isUnlocked = user?.role == "Cercetaș", isFavorite = false, isCompleted = false)) + sharedReports

                                    // Award points based on difficulty for scouts
                                    if (user?.role == "Cercetaș" && user.username.isNotBlank()) {
                                        val pointsEarned = getPointsForDifficulty(report.difficulty)
                                        updateUserPoints(context, user.username, pointsEarned)
                                        snackbarMessage = "Traseu salvat cu succes! Ai câștigat $pointsEarned puncte!"
                                    } else {
                                        snackbarMessage = "Traseu salvat cu succes!"
                                    }
                                    scoutReportTab = ScoutReportTab.VIEW_REPORTS // Go directly to view reports
                                },
                                onShowSnackbar = { msg -> snackbarMessage = msg },
                                onBack = { scoutReportTab = ScoutReportTab.CHOICE },
                                modifier = Modifier.fillMaxSize()
                            )
                            ScoutReportTab.VIEW_REPORTS -> ViewExistingReportsScreen(
                                sharedReports = sharedReports,
                                onReportsUpdate = { sharedReports = it },
                                onBack = { scoutReportTab = ScoutReportTab.CHOICE },
                                onViewRouteDetails = { route -> selectedRouteForDetails = route; scoutReportTab = ScoutReportTab.ROUTE_DETAILS },
                                user = user
                            )
                            ScoutReportTab.FAVORITES -> FavoriteReportsScreen(
                                sharedReports = sharedReports,
                                onReportsUpdate = { sharedReports = it },
                                onBack = { scoutReportTab = ScoutReportTab.CHOICE },
                                onViewRouteDetails = { route -> selectedRouteForDetails = route; scoutReportTab = ScoutReportTab.ROUTE_DETAILS },
                                user = user
                            )
                            ScoutReportTab.ROUTE_DETAILS -> selectedRouteForDetails?.let { route ->
                                RouteDetailsScreen(
                                    unlockedReport = route,
                                    user = user,
                                    onBack = {
                                        selectedRouteForDetails = null
                                        scoutReportTab = ScoutReportTab.VIEW_REPORTS
                                    }
                                )
                            } ?: run {
                                scoutReportTab = ScoutReportTab.VIEW_REPORTS
                            }
                        }
                    } else {
                        when (visitorTab) {
                            VisitorTab.CHOICE -> VisitorChoiceScreen(
                                onViewReports = { visitorTab = VisitorTab.VIEW_REPORTS },
                                onViewFavorites = { visitorTab = VisitorTab.FAVORITES },
                                onViewCompleted = { visitorTab = VisitorTab.COMPLETED_ROUTES },
                                onBackToMain = { /* Already at main */ }
                            )
                            VisitorTab.VIEW_REPORTS -> ViewExistingReportsScreen(
                                sharedReports = sharedReports,
                                onReportsUpdate = { sharedReports = it },
                                onBack = { visitorTab = VisitorTab.CHOICE },
                                onViewRouteDetails = { route -> selectedRouteForDetails = route; visitorTab = VisitorTab.ROUTE_DETAILS },
                                user = user
                            )
                            VisitorTab.FAVORITES -> FavoriteReportsScreen(
                                sharedReports = sharedReports,
                                onReportsUpdate = { sharedReports = it },
                                onBack = { visitorTab = VisitorTab.CHOICE },
                                onViewRouteDetails = { route -> selectedRouteForDetails = route; visitorTab = VisitorTab.ROUTE_DETAILS },
                                user = user
                            )
                            VisitorTab.ROUTE_DETAILS -> selectedRouteForDetails?.let { route ->
                                RouteDetailsScreen(
                                    unlockedReport = route,
                                    user = user,
                                    onBack = {
                                        selectedRouteForDetails = null
                                        visitorTab = VisitorTab.VIEW_REPORTS
                                    }
                                )
                            } ?: run {
                                visitorTab = VisitorTab.VIEW_REPORTS
                            }
                            VisitorTab.COMPLETED_ROUTES -> CompletedRoutesScreen(
                                user = user,
                                sharedReports = sharedReports,
                                onBack = { visitorTab = VisitorTab.CHOICE },
                                onReportsUpdate = { sharedReports = it }
                            )
                        }
                    }
                }
                MainScreenTab.PROFILE -> {
                    if (user?.role == "Cercetaș") {
                        ProfileScreen(user = user, onLogout = onLogout)
                    } else {
                        VisitorProfileScreen(user = user, onLogout = onLogout)
                    }
                }
            }
        }
    }
}

// ----------------------------------------------------------------------
// ## 5. Ecrane de Autentificare/Înregistrare
// ----------------------------------------------------------------------

@Composable
fun AuthMenu(
    onLoginClick: () -> Unit,
    onRegisterClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp)
            .background(LIGHT_GREEN_BG),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "OffPath",
            style = MaterialTheme.typography.displayMedium,
            color = DARK_GREEN,
            modifier = Modifier.padding(bottom = 64.dp)
        )

        Button(
            onClick = onLoginClick,
            colors = ButtonDefaults.buttonColors(
                containerColor = DARK_GREEN,
                contentColor = LIGHT_GREEN_BG
            ),
            modifier = Modifier.fillMaxWidth().height(56.dp)
        ) {
            Text("Autentificare")
        }
        Spacer(Modifier.height(16.dp))
        OutlinedButton(
            onClick = onRegisterClick,
            border = BorderStroke(1.dp, DARK_GREEN),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = DARK_GREEN),
            modifier = Modifier.fillMaxWidth().height(56.dp)
        ) {
            Text("Înregistrare Cont Nou")
        }
    }
}

@Composable
fun PreRegisterRoleScreen(
    onRoleSelected: (String) -> Unit,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .background(LIGHT_GREEN_BG),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Înapoi la Meniu")
            }
            Text(
                text = "Alege Rolul",
                style = MaterialTheme.typography.headlineMedium,
                color = Color.Black,
                modifier = Modifier.padding(start = 16.dp)
            )
        }
        Spacer(Modifier.height(32.dp))

        Text(
            text = "Pentru o experiență personalizată, alegeți rolul dumneavoastră:",
            style = MaterialTheme.typography.bodyLarge,
            color = Color.Black,
            modifier = Modifier.padding(bottom = 24.dp)
        )

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
                .padding(vertical = 12.dp)
                .clickable { onRoleSelected("Cercetaș") },
            colors = CardDefaults.cardColors(containerColor = DARK_GREEN)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(start = 24.dp, end = 24.dp, top = 28.dp, bottom = 20.dp),
                verticalArrangement = Arrangement.Top,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(Icons.Filled.Person, contentDescription = "Cercetaș",
                    modifier = Modifier.size(42.dp),
                    tint = Color.White)
                Spacer(Modifier.height(14.dp))
                Text("Cercetaș",
                    style = MaterialTheme.typography.headlineSmall,
                    color = Color.White,
                    fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
                Text("Trimit trasee detaliate",
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color.White.copy(alpha = 0.95f))
            }
        }

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
                .padding(vertical = 12.dp)
                .clickable { onRoleSelected("Vizitator") },
            colors = CardDefaults.cardColors(containerColor = DARK_GREEN)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(start = 24.dp, end = 24.dp, top = 28.dp, bottom = 20.dp),
                verticalArrangement = Arrangement.Top,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(Icons.Filled.Home, contentDescription = "Vizitator",
                    modifier = Modifier.size(42.dp),
                    tint = Color.White)
                Spacer(Modifier.height(14.dp))
                Text("Cercetaș pentru o Zi",
                    style = MaterialTheme.typography.headlineSmall,
                    color = Color.White,
                    fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
                Text("Vreau să văd traseele înregistrate",
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color.White.copy(alpha = 0.95f))
            }
        }
    }
}

@Composable
fun RegisterForm(
    role: String?,
    onRegisterSuccess: (User) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var username by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var confirmPassword by rememberSaveable { mutableStateOf("") }
    var specificLocationOrAssociationInput by rememberSaveable { mutableStateOf("") }

    val roleDisplayText = if (role == "Vizitator") "Cercetaș pentru o Zi" else (role ?: "")

    val isSpecificFieldRequired = role == "Cercetaș" || role == "Vizitator"
    val isSpecificFieldValid = if (isSpecificFieldRequired) {
        specificLocationOrAssociationInput.isNotBlank()
    } else {
        true
    }

    val isFormValid = username.isNotBlank() &&
            email.isNotBlank() &&
            password.length >= 6 &&
            password == confirmPassword &&
            isSpecificFieldValid

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .verticalScroll(rememberScrollState())
            .background(LIGHT_GREEN_BG),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Înapoi la Alegerea Rolului")
            }
            Text(
                text = "Înregistrare ($roleDisplayText)",
                style = MaterialTheme.typography.headlineMedium,
                color = Color.Black,
                modifier = Modifier.padding(start = 16.dp)
            )
        }
        Spacer(Modifier.height(32.dp))

        OutlinedTextField(
            value = username,
            onValueChange = { username = it },
            label = { Text("Nume Utilizator") },
            leadingIcon = { Icon(Icons.Filled.Person, contentDescription = "Nume") },
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Color.Black,
                unfocusedTextColor = Color.Black,
                focusedBorderColor = DARK_GREEN,
                unfocusedBorderColor = Color.Gray,
                focusedLabelColor = DARK_GREEN,
                unfocusedLabelColor = Color.DarkGray
            )
        )
        Spacer(Modifier.height(16.dp))
        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Email") },
            leadingIcon = { Icon(Icons.Filled.Email, contentDescription = "Email") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Color.Black,
                unfocusedTextColor = Color.Black,
                focusedBorderColor = DARK_GREEN,
                unfocusedBorderColor = Color.Gray,
                focusedLabelColor = DARK_GREEN,
                unfocusedLabelColor = Color.DarkGray
            )
        )
        Spacer(Modifier.height(16.dp))

        if (role == "Cercetaș" || role == "Vizitator") {
            val labelText = if (role == "Cercetaș") "Nume Asociație (Obligatoriu)" else "Locație/Zonă de Interes (Obligatoriu)"
            val isError = !isSpecificFieldValid && specificLocationOrAssociationInput.isBlank()

            OutlinedTextField(
                value = specificLocationOrAssociationInput,
                onValueChange = { specificLocationOrAssociationInput = it },
                label = { Text(labelText) },
                leadingIcon = { Icon(Icons.Filled.LocationOn, contentDescription = labelText) },
                isError = isError,
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.Black,
                    unfocusedTextColor = Color.Black,
                    focusedBorderColor = DARK_GREEN,
                    unfocusedBorderColor = Color.Gray,
                    focusedLabelColor = DARK_GREEN,
                    unfocusedLabelColor = Color.DarkGray
                )
            )
            if (isError) {
                Text(
                    text = if (role == "Cercetaș") "Numele Asociației este obligatoriu." else "Locația de Interes este obligatorie.",
                    color = ERROR_COLOR,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(start = 16.dp, top = 4.dp)
                )
            }
            Spacer(Modifier.height(16.dp))
        }

        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Parolă (min. 6 caractere)") },
            leadingIcon = { Icon(Icons.Filled.Lock, contentDescription = "Parolă") },
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Color.Black,
                unfocusedTextColor = Color.Black,
                focusedBorderColor = DARK_GREEN,
                unfocusedBorderColor = Color.Gray,
                focusedLabelColor = DARK_GREEN,
                unfocusedLabelColor = Color.DarkGray
            )
        )
        Spacer(Modifier.height(16.dp))
        OutlinedTextField(
            value = confirmPassword,
            onValueChange = { confirmPassword = it },
            label = { Text("Confirmă Parola") },
            leadingIcon = { Icon(Icons.Filled.Lock, contentDescription = "Confirmă Parola") },
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            isError = password != confirmPassword,
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Color.Black,
                unfocusedTextColor = Color.Black,
                focusedBorderColor = DARK_GREEN,
                unfocusedBorderColor = Color.Gray,
                focusedLabelColor = DARK_GREEN,
                unfocusedLabelColor = Color.DarkGray
            )
        )

        Spacer(Modifier.height(32.dp))

        Button(
            onClick = {
                val locationOrAssociation = specificLocationOrAssociationInput.trim().takeIf { it.isNotBlank() }

                val newUser = User(
                    username = username.trim(),
                    email = email.trim(),
                    password = password.trim(),
                    role = role?.trim(),
                    specificLocationOrAssociation = locationOrAssociation,
                    points = 0
                )
                onRegisterSuccess(newUser)
            },
            enabled = isFormValid,
            colors = ButtonDefaults.buttonColors(
                containerColor = DARK_GREEN,
                disabledContainerColor = Color.LightGray,
                disabledContentColor = Color.DarkGray
            ),
            modifier = Modifier.fillMaxWidth().height(56.dp)
        ) {
            Text("Creează Contul")
        }
    }
}

@Composable
fun LoginForm(
    onLoginSuccess: (User) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var username by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var loginError by rememberSaveable { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .verticalScroll(rememberScrollState())
            .background(LIGHT_GREEN_BG),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Înapoi la Meniu")
            }
            Text(
                text = "Autentificare",
                style = MaterialTheme.typography.headlineMedium,
                color = Color.Black,
                modifier = Modifier.padding(start = 16.dp)
            )
        }
        Spacer(Modifier.height(64.dp))

        OutlinedTextField(
            value = username,
            onValueChange = { username = it },
            label = { Text("Nume Utilizator") },
            leadingIcon = { Icon(Icons.Filled.Person, contentDescription = "Nume") },
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Color.Black,
                unfocusedTextColor = Color.Black,
                focusedBorderColor = DARK_GREEN,
                unfocusedBorderColor = Color.Gray,
                focusedLabelColor = DARK_GREEN,
                unfocusedLabelColor = Color.DarkGray
            )
        )
        Spacer(Modifier.height(16.dp))
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Parolă") },
            leadingIcon = { Icon(Icons.Filled.Lock, contentDescription = "Parolă") },
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Color.Black,
                unfocusedTextColor = Color.Black,
                focusedBorderColor = DARK_GREEN,
                unfocusedBorderColor = Color.Gray,
                focusedLabelColor = DARK_GREEN,
                unfocusedLabelColor = Color.DarkGray
            )
        )

        loginError?.let {
            Text(
                text = it,
                color = ERROR_COLOR,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        Spacer(Modifier.height(32.dp))

        Button(
            onClick = {
                val user = findUserForLogin(context, username, password)
                if (user != null) {
                    onLoginSuccess(user)
                    loginError = null
                } else {
                    loginError = "Nume utilizator sau parolă incorectă."
                }
            },
            enabled = username.isNotBlank() && password.isNotBlank(),
            colors = ButtonDefaults.buttonColors(containerColor = DARK_GREEN),
            modifier = Modifier.fillMaxWidth().height(56.dp)
        ) {
            Text("Intră în Cont")
        }
    }
}


// ----------------------------------------------------------------------
// ## 6. FUNCȚII DE PERSISTENȚĂ ȘI GESTIONARE DATE
// ----------------------------------------------------------------------

fun saveUserToFile(context: Context, user: User) {
    val fileName = "user_data.txt"
    val file = File(context.filesDir, fileName)

    val specificString = user.specificLocationOrAssociation ?: ""
    val userData = "${user.username},${user.email},${user.password},${user.role},${specificString},${user.points}\n"

    try {
        FileWriter(file, true).use { writer ->
            writer.append(userData)
        }
    } catch (e: Exception) {
        e.printStackTrace()
    }
}

fun updateUserPoints(context: Context, username: String, additionalPoints: Int) {
    val fileName = "user_data.txt"
    val file = File(context.filesDir, fileName)

    if (!file.exists()) return

    val users = mutableListOf<String>()
    try {
        BufferedReader(InputStreamReader(file.inputStream())).use { reader ->
            var line: String?
            while (reader.readLine().also { line = it } != null) {
                val parts = line?.split(",")
                if (parts != null && parts.size >= 5) {
                    if (parts[0].trim() == username) {
                        val currentPoints = if (parts.size >= 6) parts[5].trim().toIntOrNull() ?: 0 else 0
                        val newPoints = currentPoints + additionalPoints
                        val specificString = if (parts.size >= 5) parts[4].trim() else ""
                        val role = if (parts.size >= 4) parts[3].trim() else ""
                        users.add("${parts[0]},${parts[1]},${parts[2]},$role,$specificString,$newPoints")
                    } else {
                        users.add(line!!)
                    }
                }
            }
        }

        // Write back all users
        FileWriter(file, false).use { writer ->
            users.forEach { userLine ->
                writer.append("$userLine\n")
            }
        }
    } catch (e: Exception) {
        e.printStackTrace()
    }
}

fun findUserForLogin(context: Context, usernameInput: String, passwordInput: String): User? {
    val fileName = "user_data.txt"
    val file = File(context.filesDir, fileName)

    if (!file.exists()) return null

    try {
        BufferedReader(InputStreamReader(file.inputStream())).use { reader ->
            var line: String?
            while (reader.readLine().also { line = it } != null) {
                val parts = line?.split(",")

                if (parts != null && parts.size >= 4) {
                    val savedUsername = parts[0].trim()
                    val savedEmail = parts[1].trim()
                    val savedPassword = parts[2].trim()
                    val savedRole = parts[3].trim()

                    val savedSpecific = if (parts.size >= 5 && parts[4].trim().isNotBlank()) {
                        parts[4].trim()
                    } else {
                        null
                    }

                    if (usernameInput == savedUsername && passwordInput == savedPassword) {
                        val savedPoints = if (parts.size >= 6) parts[5].trim().toIntOrNull() ?: 0 else 0
                        return User(savedUsername, savedEmail, savedPassword, savedRole, savedSpecific, savedPoints)
                    }
                }
            }
        }
    } catch (e: Exception) {
        e.printStackTrace()
    }
    return null
}

fun saveReportToFile(context: Context, report: ScoutReport) {
    val fileName = "scout_reports.txt"
    val file = File(context.filesDir, fileName)

    val reportData = "${report.trailName}|${report.description.replace("\n", " ")}|${report.duration}|${report.difficulty}|${report.dayNight}|${report.tips.replace("\n", " ")}|${report.timestamp}|${report.startingAddress.replace("\n", " ")}|${report.equipmentNeeded.replace("\n", " ")}|${report.birds.replace("\n", " ")}|${report.rarePlants.replace("\n", " ")}|${report.spectacularViews.replace("\n", " ")}|${report.interestingSpecies.replace("\n", " ")}\n"

    try {
        FileWriter(file, true).use { writer ->
            writer.append(reportData)
        }
    } catch (e: Exception) {
        e.printStackTrace()
    }
}

fun loadAllReportsFromFile(context: Context): List<ScoutReport> {
    val fileName = "scout_reports.txt"
    val file = File(context.filesDir, fileName)
    val reports = mutableListOf<ScoutReport>()

    if (!file.exists()) return reports

    try {
        BufferedReader(InputStreamReader(file.inputStream())).use { reader ->
            var line: String?
            while (reader.readLine().also { line = it } != null) {
                val parts = line?.split("|")

                if (parts != null && parts.size >= 8) {
                    try {
                        val report = ScoutReport(
                            trailName = parts[0].trim(),
                            description = parts[1].trim(),
                            duration = parts[2].trim(),
                            difficulty = parts[3].trim(),
                            dayNight = parts[4].trim(),
                            tips = parts[5].trim(),
                            timestamp = parts[6].trim().toLong(),
                            startingAddress = parts[7].trim(),
                            equipmentNeeded = parts.getOrNull(8)?.trim() ?: "",
                            birds = parts.getOrNull(9)?.trim() ?: "",
                            rarePlants = parts.getOrNull(10)?.trim() ?: "",
                            spectacularViews = parts.getOrNull(11)?.trim() ?: "",
                            interestingSpecies = parts.getOrNull(12)?.trim() ?: ""
                        )
                        reports.add(report)
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
            }
        }
    } catch (e: Exception) {
        e.printStackTrace()
    }
    return reports
}

fun saveFeedbackToFile(context: Context, feedback: RouteFeedback) {
    val fileName = "route_feedback.txt"
    val file = File(context.filesDir, fileName)

    val feedbackData = "${feedback.routeTimestamp}|${feedback.username}|${feedback.comment.replace("\n", " ")}|${feedback.rating}|${feedback.timestamp}\n"

    try {
        FileWriter(file, true).use { writer ->
            writer.append(feedbackData)
        }
    } catch (e: Exception) {
        e.printStackTrace()
    }
}

fun loadFeedbackForRoute(context: Context, routeTimestamp: Long): List<RouteFeedback> {
    val fileName = "route_feedback.txt"
    val file = File(context.filesDir, fileName)
    val feedbacks = mutableListOf<RouteFeedback>()

    if (!file.exists()) return feedbacks

    try {
        BufferedReader(InputStreamReader(file.inputStream())).use { reader ->
            var line: String?
            while (reader.readLine().also { line = it } != null) {
                val parts = line?.split("|")
                if (parts != null && parts.size >= 5) {
                    try {
                        val feedbackRouteTimestamp = parts[0].trim().toLong()
                        // Only load feedback for this specific route
                        if (feedbackRouteTimestamp == routeTimestamp) {
                            val feedback = RouteFeedback(
                                routeTimestamp = feedbackRouteTimestamp,
                                username = parts[1].trim(),
                                comment = parts[2].trim(),
                                rating = parts[3].trim().toInt(),
                                timestamp = parts[4].trim().toLong()
                            )
                            feedbacks.add(feedback)
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
            }
        }
    } catch (e: Exception) {
        e.printStackTrace()
    }
    // Sort by timestamp (newest first)
    return feedbacks.sortedByDescending { it.timestamp }
}

fun analyzeReports(reports: List<ScoutReport>): List<TrailAnalysisResult> {
    val thirtyDaysAgo = Calendar.getInstance().apply {
        add(Calendar.DAY_OF_YEAR, -30)
    }.timeInMillis

    val recentReports = reports.filter { it.timestamp >= thirtyDaysAgo }

    val difficultyMap = TRAIL_DIFFICULTY_LIST.withIndex().associate { (index, value) ->
        value to index + 1
    }

    return recentReports
        .groupBy { it.trailName }
        .map { (trailName, reportsList) ->
            val avgDifficulty = reportsList
                .mapNotNull { difficultyMap[it.difficulty]?.toDouble() }
                .average()
                .let { if (it.isNaN()) 0.0 else it }

            TrailAnalysisResult(
                trailName = trailName,
                reportCount = reportsList.size,
                avgDifficulty = avgDifficulty,
                latestReportDate = Date(reportsList.maxOf { it.timestamp })
            )
        }
        .sortedByDescending { it.reportCount }
}


// --- Preview for Development ---
@Preview(showBackground = true)
@Composable
fun AuthScreenPreview() {
    OffTheme {
        AuthScreen()
    }
}