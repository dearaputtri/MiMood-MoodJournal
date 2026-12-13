package com.example.mimood_moodjournal.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.example.mimood_moodjournal.data.MimoodViewModel
import com.example.mimood_moodjournal.data.MoodEntry
import com.example.mimood_moodjournal.data.MoodTypes
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

// ==========================================
// Palet Warna Design System Mimood
// ==========================================
private data class MimoodColors(
    val bg: Color,
    val surface: Color,
    val surfaceAlt: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val outline: Color,
    val cardLavender: Color,
    val cardGreen: Color,
    val cardSkyBlue: Color,
    val pillDark: Color,
    val isDark: Boolean
)

private val LightMimoodColors = MimoodColors(
    bg = Color(0xFFF4F1FA),
    surface = Color(0xFFFFFFFF),
    surfaceAlt = Color(0xFFECE8F6),
    textPrimary = Color(0xFF15131F),
    textSecondary = Color(0xFF726E84),
    outline = Color(0xFFDCD6EB),
    cardLavender = Color(0xFFDDD0FF),
    cardGreen = Color(0xFFC9F4AE),
    cardSkyBlue = Color(0xFFD5E9FF),
    pillDark = Color(0xFF15131F),
    isDark = false
)

private val DarkMimoodColors = MimoodColors(
    bg = Color(0xFF0F0D17),
    surface = Color(0xFF1C1929),
    surfaceAlt = Color(0xFF28243B),
    textPrimary = Color(0xFFF3F0FF),
    textSecondary = Color(0xFFA7A2BE),
    outline = Color(0xFF393452),
    cardLavender = Color(0xFF342D61),
    cardGreen = Color(0xFF233F29),
    cardSkyBlue = Color(0xFF223750),
    pillDark = Color(0xFF06050B),
    isDark = true
)

private val LocalMimood = staticCompositionLocalOf { LightMimoodColors }

@Composable
fun MimoodApp(viewModel: MimoodViewModel) {
    val entries by viewModel.entries.collectAsStateWithLifecycle()
    var isDark by remember { mutableStateOf(false) }
    var isLoggedIn by remember { mutableStateOf(true) }
    var userName by remember { mutableStateOf("Putri") }
    var userEmail by remember { mutableStateOf("putri@mimood.id") }
    var reminderEnabled by remember { mutableStateOf(true) }
    var reminderTimes by remember { mutableStateOf(listOf("08.00", "20.00")) }
    var pendingDelete by remember { mutableStateOf<MoodEntry?>(null) }

    val colors = if (isDark) DarkMimoodColors else LightMimoodColors
    val navController = rememberNavController()
    val backStack by navController.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route

    val showBottomBar = currentRoute in setOf("home", "calendar", "stats", "profile")

    CompositionLocalProvider(LocalMimood provides colors) {
        MaterialTheme(
            colorScheme = if (isDark) {
                darkColorScheme(
                    primary = colors.textPrimary,
                    onPrimary = colors.bg,
                    background = colors.bg,
                    surface = colors.surface,
                    surfaceVariant = colors.surfaceAlt,
                    onBackground = colors.textPrimary,
                    onSurface = colors.textPrimary,
                    onSurfaceVariant = colors.textSecondary
                )
            } else {
                lightColorScheme(
                    primary = Color(0xFF15131F),
                    onPrimary = Color.White,
                    background = colors.bg,
                    surface = colors.surface,
                    surfaceVariant = colors.surfaceAlt,
                    onBackground = colors.textPrimary,
                    onSurface = colors.textPrimary,
                    onSurfaceVariant = colors.textSecondary
                )
            }
        ) {
            if (pendingDelete != null) {
                DeleteDialog(
                    entry = pendingDelete!!,
                    onConfirm = {
                        val target = pendingDelete!!
                        pendingDelete = null
                        viewModel.delete(target) {
                            if (currentRoute?.startsWith("detail") == true) navController.popBackStack()
                        }
                    },
                    onDismiss = { pendingDelete = null }
                )
            }

            Scaffold(
                containerColor = colors.bg,
                bottomBar = {
                    if (showBottomBar) {
                        BottomPillNavigation(
                            currentRoute = currentRoute,
                            onNavigate = { target ->
                                navController.navigate(target) {
                                    popUpTo("home") { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            onAddClick = { navController.navigate("editor/0?dateMillis=0") }
                        )
                    }
                }
            ) { innerPadding ->
                NavHost(
                    navController = navController,
                    startDestination = if (isLoggedIn) "home" else "login",
                    modifier = Modifier.padding(top = innerPadding.calculateTopPadding())
                ) {
                    // 0. Login (saat keluar akun)
                    composable("login") {
                        LoginScreen(
                            defaultEmail = userEmail,
                            onLogin = { email ->
                                userEmail = email
                                val derived = email.substringBefore("@").replace(".", " ")
                                    .replaceFirstChar { it.uppercase() }
                                if (derived.isNotBlank()) userName = derived
                                isLoggedIn = true
                                navController.navigate("home") {
                                    popUpTo("login") { inclusive = true }
                                }
                            }
                        )
                    }

                    // 1. Beranda (Halo, Putri + Toples Perasaan)
                    composable("home") {
                        HomeJarScreen(
                            userName = userName,
                            entries = entries,
                            onOpenCollection = { navController.navigate("collection") },
                            onOpenEditor = { navController.navigate("editor/0?dateMillis=0") },
                            onOpenDetail = { id -> navController.navigate("detail/$id") }
                        )
                    }

                    // 2. Tulis Jurnal
                    composable(
                        route = "editor/{id}?dateMillis={dateMillis}",
                        arguments = listOf(
                            navArgument("id") { type = NavType.IntType; defaultValue = 0 },
                            navArgument("dateMillis") { type = NavType.LongType; defaultValue = 0L }
                        )
                    ) { backStackEntry ->
                        val id = backStackEntry.arguments?.getInt("id") ?: 0
                        val dateMillis = backStackEntry.arguments?.getLong("dateMillis") ?: 0L
                        val existing = entries.firstOrNull { it.id == id }

                        WriteJournalScreen(
                            existing = existing,
                            initialDateMillis = if (dateMillis > 0L) dateMillis else System.currentTimeMillis(),
                            onSave = { savedEntry ->
                                viewModel.save(savedEntry) {
                                    if (id == 0) {
                                        navController.navigate("checkin/${savedEntry.mood}") {
                                            popUpTo("editor/{id}?dateMillis={dateMillis}") { inclusive = true }
                                        }
                                    } else {
                                        navController.popBackStack()
                                    }
                                }
                            },
                            onBack = { navController.popBackStack() }
                        )
                    }

                    // 3. Check-in Selesai
                    composable(
                        route = "checkin/{mood}",
                        arguments = listOf(navArgument("mood") { type = NavType.StringType })
                    ) { backStackEntry ->
                        val mood = backStackEntry.arguments?.getString("mood") ?: "Ceria"
                        CheckInSuccessScreen(
                            savedMood = mood,
                            entries = entries,
                            onBackHome = {
                                navController.navigate("home") {
                                    popUpTo("home") { inclusive = true }
                                }
                            },
                            onViewLatest = {
                                val latestId = entries.firstOrNull()?.id
                                if (latestId != null) {
                                    navController.navigate("detail/$latestId") {
                                        popUpTo("home")
                                    }
                                } else {
                                    navController.popBackStack()
                                }
                            }
                        )
                    }

                    // 4. Koleksi Ekspresi
                    composable("collection") {
                        ExpressionCollectionScreen(
                            entries = entries,
                            onBack = { navController.popBackStack() }
                        )
                    }

                    // 5. Riwayat Jurnal / Kalender
                    composable("calendar") {
                        CalendarHistoryScreen(
                            entries = entries,
                            onOpenDetail = { id -> navController.navigate("detail/$id") },
                            onAddForDate = { millis -> navController.navigate("editor/0?dateMillis=$millis") }
                        )
                    }

                    // 6. Detail Catatan
                    composable(
                        route = "detail/{id}",
                        arguments = listOf(navArgument("id") { type = NavType.IntType })
                    ) { backStackEntry ->
                        val id = backStackEntry.arguments?.getInt("id") ?: 0
                        val entry = entries.firstOrNull { it.id == id }
                        DetailNoteScreen(
                            entry = entry,
                            onBack = { navController.popBackStack() },
                            onEdit = { target ->
                                navController.navigate("editor/${target.id}?dateMillis=${target.dateMillis}")
                            },
                            onDeleteRequest = { target -> pendingDelete = target }
                        )
                    }

                    // 7. Statistik
                    composable("stats") {
                        StatisticsScreen(entries = entries)
                    }

                    // 8. Profil
                    composable("profile") {
                        ProfileScreen(
                            userName = userName,
                            entries = entries,
                            reminderEnabled = reminderEnabled,
                            reminderTimes = reminderTimes,
                            isDarkTheme = isDark,
                            onToggleReminder = { reminderEnabled = it },
                            onAddReminderTime = { newTime ->
                                if (newTime !in reminderTimes) {
                                    reminderTimes = (reminderTimes + newTime).sorted()
                                }
                            },
                            onRemoveReminderTime = { targetTime ->
                                reminderTimes = reminderTimes.filterNot { it == targetTime }
                            },
                            onToggleTheme = { isDark = it },
                            onLogout = {
                                isLoggedIn = false
                                navController.navigate("login") {
                                    popUpTo(0) { inclusive = true }
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

// ==========================================
// Helper Asset Karakter Lucu
// ==========================================
@Composable
fun MoodAsset(mood: String, size: Dp = 42.dp, modifier: Modifier = Modifier) {
    val meta = MoodTypes.meta(mood)
    Image(
        painter = painterResource(id = meta.iconRes),
        contentDescription = meta.name,
        modifier = modifier.size(size)
    )
}

// ==========================================
// 0. LAYAR LOGIN (Saat Keluar Akun)
// ==========================================
@Composable
private fun LoginScreen(
    defaultEmail: String,
    onLogin: (String) -> Unit
) {
    val c = LocalMimood.current
    var email by remember { mutableStateOf(defaultEmail) }
    var password by remember { mutableStateOf("mimood123") }
    var showPass by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(c.bg)
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(16.dp))
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(28.dp),
            color = Color(0xFF15131F)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    MoodTypes.orderedForCollection.forEach { meta ->
                        MoodAsset(mood = meta.name, size = 36.dp)
                    }
                }
                Spacer(Modifier.height(16.dp))
                Text("Mimood", fontSize = 32.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                Spacer(Modifier.height(4.dp))
                Text(
                    "Ruang aman untuk memahami ritme perasaanmu setiap hari.",
                    fontSize = 13.sp,
                    color = Color.White.copy(alpha = 0.75f),
                    textAlign = TextAlign.Center
                )
            }
        }

        Spacer(Modifier.height(24.dp))
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = c.surface)
        ) {
            Column(modifier = Modifier.padding(24.dp)) {
                Text("Selamat datang kembali", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = c.textPrimary)
                Text("Masuk untuk melanjutkan jurnal harianmu.", fontSize = 13.sp, color = c.textSecondary)
                Spacer(Modifier.height(20.dp))

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Email") },
                    leadingIcon = { Icon(Icons.Outlined.Email, null) },
                    singleLine = true,
                    shape = CircleShape
                )
                Spacer(Modifier.height(14.dp))
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Kata sandi") },
                    leadingIcon = { Icon(Icons.Outlined.Lock, null) },
                    trailingIcon = {
                        IconButton(onClick = { showPass = !showPass }) {
                            Icon(if (showPass) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility, null)
                        }
                    },
                    singleLine = true,
                    shape = CircleShape,
                    visualTransformation = if (showPass) VisualTransformation.None else PasswordVisualTransformation()
                )

                Spacer(Modifier.height(22.dp))
                Button(
                    onClick = { if (email.isNotBlank()) onLogin(email.trim()) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = c.pillDark, contentColor = Color.White)
                ) {
                    Text("Masuk", fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                }
            }
        }
    }
}

// ==========================================
// 1. BERANDA: Halo, Putri + Toples Perasaan
// ==========================================
@Composable
private fun HomeJarScreen(
    userName: String,
    entries: List<MoodEntry>,
    onOpenCollection: () -> Unit,
    onOpenEditor: () -> Unit,
    onOpenDetail: (Int) -> Unit
) {
    val c = LocalMimood.current
    val todayHeader = SimpleDateFormat("EEE, d MMM yyyy", Locale("id", "ID"))
        .format(Date())
        .uppercase(Locale("id", "ID"))
    val streak = calculateStreakDays(entries)
    val todayCheckedIn = entries.any { dayKey(it.dateMillis) == dayKey(System.currentTimeMillis()) }
    val latestEntry = entries.firstOrNull()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(c.bg),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 14.dp, bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(shape = CircleShape, color = c.pillDark) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF6FD36B))
                        )
                        Spacer(Modifier.width(6.dp))
                        Text("Mimood", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
                Text(todayHeader, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = c.textSecondary)
            }
        }

        item {
            Column {
                Text(
                    "Halo, $userName",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = c.textPrimary
                )
                Text(
                    "Apa warna perasaanmu hari ini?",
                    fontSize = 14.sp,
                    color = c.textSecondary
                )
            }
        }

        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(28.dp))
                    .clickable(onClick = onOpenCollection),
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = c.cardLavender)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "TOPLES PERASAAN",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.8.sp,
                            color = c.textPrimary.copy(alpha = 0.75f)
                        )
                        Surface(
                            shape = CircleShape,
                            color = c.surface.copy(alpha = 0.72f)
                        ) {
                            Text(
                                "${entries.size} EKSPRESI",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = c.textPrimary,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Spacer(Modifier.height(14.dp))

                    EmotionJarIllustration(
                        entries = entries,
                        streakDays = streak
                    )

                    Spacer(Modifier.height(14.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            "Lihat semua ekspresi",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = c.textPrimary
                        )
                        Spacer(Modifier.width(4.dp))
                        Icon(
                            Icons.Rounded.ChevronRight,
                            contentDescription = null,
                            tint = c.textPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = c.surface)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "Check-in hari ini",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = c.textPrimary
                        )
                        Surface(
                            shape = CircleShape,
                            color = if (todayCheckedIn) Color(0xFF6FD36B).copy(alpha = 0.22f) else c.surfaceAlt
                        ) {
                            Text(
                                text = if (todayCheckedIn) "SUDAH TERCATAT" else "BELUM TERCATAT",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = c.textPrimary,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Spacer(Modifier.height(14.dp))

                    Button(
                        onClick = onOpenEditor,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = c.pillDark,
                            contentColor = Color.White
                        )
                    ) {
                        Text("Tulis catatan", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                    }
                }
            }
        }

        if (latestEntry != null) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .clickable { onOpenDetail(latestEntry.id) },
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = c.surface)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        MoodAsset(mood = latestEntry.mood, size = 40.dp)
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = latestEntry.activity.ifBlank { "Catatan ${latestEntry.mood}" },
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = c.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${formatRelativeDay(latestEntry.dateMillis)} · ${formatTimeOnly(latestEntry.dateMillis)}",
                                fontSize = 12.sp,
                                color = c.textSecondary
                            )
                        }
                        Icon(Icons.Rounded.ChevronRight, null, tint = c.textSecondary)
                    }
                }
            }
        }
    }
}

@Composable
private fun EmotionJarIllustration(
    entries: List<MoodEntry>,
    streakDays: Int
) {
    val jarMoods = remember(entries) {
        if (entries.isEmpty()) {
            listOf("Ceria", "Tenang", "Biasa", "Murung", "Ceria", "Tenang", "Kesal", "Ceria", "Tenang", "Biasa", "Ceria", "Tenang")
        } else {
            entries.take(16).map { it.mood }
        }
    }

    Box(
        modifier = Modifier
            .width(214.dp)
            .height(220.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            val lidW = w * 0.56f
            val lidH = h * 0.11f
            val lidLeft = (w - lidW) / 2f
            drawRoundRect(
                color = Color(0xFF2D2644),
                topLeft = Offset(lidLeft, h * 0.02f),
                size = Size(lidW, lidH),
                cornerRadius = CornerRadius(14.dp.toPx(), 14.dp.toPx())
            )
            drawRoundRect(
                color = Color(0xFF564B7A),
                topLeft = Offset(lidLeft + 8.dp.toPx(), h * 0.11f),
                size = Size(lidW - 16.dp.toPx(), h * 0.04f),
                cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
            )

            val jarLeft = w * 0.10f
            val jarTop = h * 0.14f
            val jarW = w * 0.80f
            val jarH = h * 0.83f
            drawRoundRect(
                color = Color.White.copy(alpha = 0.78f),
                topLeft = Offset(jarLeft, jarTop),
                size = Size(jarW, jarH),
                cornerRadius = CornerRadius(32.dp.toPx(), 32.dp.toPx())
            )
            drawRoundRect(
                color = Color.White.copy(alpha = 0.65f),
                topLeft = Offset(jarLeft + 10.dp.toPx(), jarTop + 14.dp.toPx()),
                size = Size(8.dp.toPx(), jarH * 0.28f),
                cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
            )
            drawRoundRect(
                color = Color(0xFF3E3366).copy(alpha = 0.35f),
                topLeft = Offset(jarLeft, jarTop),
                size = Size(jarW, jarH),
                cornerRadius = CornerRadius(32.dp.toPx(), 32.dp.toPx()),
                style = Stroke(width = 2.dp.toPx())
            )
        }

        Column(
            modifier = Modifier
                .padding(top = 36.dp, bottom = 12.dp, start = 26.dp, end = 26.dp)
                .fillMaxSize(),
            verticalArrangement = Arrangement.Bottom,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            val rows = jarMoods.chunked(4).take(4).reversed()
            rows.forEachIndexed { rowIdx, rowItems ->
                Row(
                    horizontalArrangement = Arrangement.spacedBy((-3).dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    rowItems.forEachIndexed { colIdx, m ->
                        val tilt = ((rowIdx + colIdx) % 3 - 1) * 14f
                        MoodAsset(
                            mood = m,
                            size = 34.dp,
                            modifier = Modifier.rotate(tilt)
                        )
                    }
                }
            }
        }

        Surface(
            shape = RoundedCornerShape(14.dp),
            color = Color(0xFF15131F),
            shadowElevation = 4.dp
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "${streakDays.coerceAtLeast(1)} HARI",
                    color = Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = "BERTURUT-TURUT",
                    color = Color(0xFF6FD36B),
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.6.sp
                )
            }
        }
    }
}

// ==========================================
// 2. TULIS JURNAL (Dengan Tambah Kategori Bebas)
// ==========================================
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun WriteJournalScreen(
    existing: MoodEntry?,
    initialDateMillis: Long,
    onSave: (MoodEntry) -> Unit,
    onBack: () -> Unit
) {
    val c = LocalMimood.current
    var selectedMood by remember(existing) { mutableStateOf(existing?.mood ?: "Ceria") }
    var note by remember(existing) { mutableStateOf(existing?.note ?: "") }
    var selectedTag by remember(existing) { mutableStateOf(existing?.activity ?: "Istirahat") }

    val defaultTags = remember {
        listOf("Istirahat", "Kuliah", "Teman", "Keluarga", "Perjalanan", "Olahraga", "Membaca")
    }
    var customTags by remember(existing) {
        val initial = existing?.activity?.takeIf { it.isNotBlank() && it !in defaultTags }
        mutableStateOf(if (initial != null) listOf(initial) else emptyList())
    }
    var showAddTagDialog by remember { mutableStateOf(false) }
    var newTagInput by remember { mutableStateOf("") }

    val allTags = remember(customTags) { defaultTags + customTags }

    val dateLabel = SimpleDateFormat("EEEE, d MMMM yyyy", Locale("id", "ID"))
        .format(Date(existing?.dateMillis ?: initialDateMillis))
        .uppercase(Locale("id", "ID"))

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(c.bg)
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.clickable(onClick = onBack)
        ) {
            Icon(Icons.Rounded.ArrowBack, contentDescription = "Kembali", tint = c.textPrimary)
            Spacer(Modifier.width(8.dp))
            Text(
                text = if (existing != null) "Edit jurnal" else "Tulis jurnal",
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                color = c.textPrimary
            )
        }

        Column {
            Text(dateLabel, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = c.textSecondary)
            Spacer(Modifier.height(2.dp))
            Text("Jeda untuk diri sendiri", fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = c.textPrimary)
            Text("Catat apa yang terasa, tanpa perlu menilainya.", fontSize = 13.sp, color = c.textSecondary)
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = c.surface)
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text("Bagaimana perasaanmu?", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = c.textPrimary)
                Text("Pilih satu ekspresi yang paling pas.", fontSize = 12.sp, color = c.textSecondary)
                Spacer(Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    MoodTypes.orderedForPicker.forEach { meta ->
                        val isSelected = meta.name == selectedMood
                        val scale by animateFloatAsState(
                            targetValue = if (isSelected) 1.12f else 1f,
                            animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                            label = "pickerScale"
                        )
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .scale(scale)
                                .clickable { selectedMood = meta.name }
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(52.dp)
                                    .clip(CircleShape)
                                    .background(if (isSelected) meta.pastelLight else Color.Transparent)
                                    .border(
                                        width = if (isSelected) 2.dp else 0.dp,
                                        color = if (isSelected) c.textPrimary else Color.Transparent,
                                        shape = CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Image(
                                    painter = painterResource(meta.iconRes),
                                    contentDescription = meta.name,
                                    modifier = Modifier.size(38.dp)
                                )
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = meta.name,
                                fontSize = 11.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                color = if (isSelected) c.textPrimary else c.textSecondary
                            )
                        }
                    }
                }
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = c.surface)
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Apa yang terjadi?", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = c.textPrimary)
                    Text("OPSIONAL", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = c.textSecondary)
                }
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 115.dp),
                    placeholder = { Text("Pagi ini aku sempat duduk tanpa buru-buru. Rasanya lebih ringan.") },
                    shape = RoundedCornerShape(16.dp)
                )
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = c.surface)
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text("Apa yang menemanimu?", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = c.textPrimary)
                Spacer(Modifier.height(10.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    allTags.forEach { tag ->
                        val active = selectedTag == tag
                        Surface(
                            onClick = { selectedTag = if (active) "" else tag },
                            shape = CircleShape,
                            color = if (active) c.pillDark else c.surfaceAlt
                        ) {
                            Text(
                                text = if (active) "✓ $tag" else tag,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (active) Color.White else c.textPrimary,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                            )
                        }
                    }

                    // Chip tombol tambah kategori bebas
                    Surface(
                        onClick = {
                            newTagInput = ""
                            showAddTagDialog = true
                        },
                        shape = CircleShape,
                        color = Color.Transparent,
                        border = BorderStroke(1.2.dp, c.outline)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Rounded.Add,
                                contentDescription = "Tambah kategori",
                                tint = c.textPrimary,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = "Tambah",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = c.textPrimary
                            )
                        }
                    }
                }
            }
        }

        Button(
            onClick = {
                onSave(
                    MoodEntry(
                        id = existing?.id ?: 0,
                        mood = selectedMood,
                        note = note.trim(),
                        activity = selectedTag.ifBlank { "Catatan $selectedMood" },
                        dateMillis = existing?.dateMillis ?: initialDateMillis,
                        createdAt = existing?.createdAt ?: System.currentTimeMillis()
                    )
                )
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = CircleShape,
            colors = ButtonDefaults.buttonColors(containerColor = c.pillDark, contentColor = Color.White)
        ) {
            Text("Simpan catatan", fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
        }
    }

    // Dialog input kategori baru
    if (showAddTagDialog) {
        AlertDialog(
            onDismissRequest = { showAddTagDialog = false },
            title = { Text("Tambah kategori", fontWeight = FontWeight.Bold) },
            text = {
                OutlinedTextField(
                    value = newTagInput,
                    onValueChange = { if (it.length <= 24) newTagInput = it },
                    singleLine = true,
                    placeholder = { Text("Misal: Kopi pagi, Musik, Kerja") },
                    shape = CircleShape,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val cleaned = newTagInput.trim()
                        if (cleaned.isNotEmpty()) {
                            if (cleaned !in allTags) {
                                customTags = customTags + cleaned
                            }
                            selectedTag = cleaned
                        }
                        showAddTagDialog = false
                    }
                ) {
                    Text("Tambah", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddTagDialog = false }) {
                    Text("Batal")
                }
            }
        )
    }
}

// ==========================================
// 3. CHECK-IN SELESAI
// ==========================================
@Composable
private fun CheckInSuccessScreen(
    savedMood: String,
    entries: List<MoodEntry>,
    onBackHome: () -> Unit,
    onViewLatest: () -> Unit
) {
    val c = LocalMimood.current
    val streak = calculateStreakDays(entries).coerceAtLeast(1)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(c.bg)
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.clickable(onClick = onBackHome)
        ) {
            Icon(Icons.Rounded.ArrowBack, null, tint = c.textPrimary)
            Spacer(Modifier.width(8.dp))
            Text("Check-in", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = c.textPrimary)
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = c.cardGreen)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 32.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(104.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.78f)),
                    contentAlignment = Alignment.Center
                ) {
                    MoodAsset(mood = savedMood, size = 72.dp)
                }
                Spacer(Modifier.height(16.dp))
                Text(
                    "CHECK-IN SELESAI",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                    color = c.textPrimary.copy(alpha = 0.75f)
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    "Catatan tersimpan!",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = c.textPrimary
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    "Satu ekspresi $savedMood masuk ke toplesmu. Terima kasih sudah meluangkan waktu untuk dirimu hari ini.",
                    fontSize = 13.sp,
                    color = c.textPrimary.copy(alpha = 0.85f),
                    textAlign = TextAlign.Center
                )
            }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Card(
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = c.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("$streak hari", fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = c.textPrimary)
                    Text("Streak saat ini", fontSize = 12.sp, color = c.textSecondary)
                }
            }
            Card(
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = c.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("${entries.size} ekspresi", fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = c.textPrimary)
                    Text("Total isi toples", fontSize = 12.sp, color = c.textSecondary)
                }
            }
        }

        Spacer(Modifier.weight(1f))

        Button(
            onClick = onBackHome,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = CircleShape,
            colors = ButtonDefaults.buttonColors(containerColor = c.pillDark, contentColor = Color.White)
        ) {
            Text("Kembali ke beranda", fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
        }

        OutlinedButton(
            onClick = onViewLatest,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = CircleShape,
            border = BorderStroke(1.2.dp, c.outline),
            colors = ButtonDefaults.outlinedButtonColors(containerColor = c.surface, contentColor = c.textPrimary)
        ) {
            Text("Lihat catatan", fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
        }
    }
}

// ==========================================
// 4. KOLEKSI EKSPRESI
// ==========================================
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ExpressionCollectionScreen(
    entries: List<MoodEntry>,
    onBack: () -> Unit
) {
    val c = LocalMimood.current
    val earliestDate = entries.minOfOrNull { it.dateMillis }?.let {
        SimpleDateFormat("d MMMM yyyy", Locale("id", "ID")).format(Date(it))
    } ?: SimpleDateFormat("d MMMM yyyy", Locale("id", "ID")).format(Date())

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(c.bg),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 14.dp, bottom = 36.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clickable(onClick = onBack)) {
                Icon(Icons.Rounded.ArrowBack, null, tint = c.textPrimary)
                Spacer(Modifier.width(8.dp))
                Text("Koleksi ekspresi", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = c.textPrimary)
            }
            Spacer(Modifier.height(14.dp))
            Text("SEMUA WAKTU", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = c.textSecondary)
            Text("Koleksi perasaanmu", fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = c.textPrimary)
            Text("Setiap catatan menambahkan satu ekspresi.", fontSize = 13.sp, color = c.textSecondary)
        }

        items(MoodTypes.orderedForCollection) { meta ->
            val count = entries.count { it.mood == meta.name }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (c.isDark) meta.pastelDark else meta.pastelLight
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(meta.name, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = c.textPrimary)
                        Text(
                            "$count EKSPRESI",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = c.textPrimary.copy(alpha = 0.72f)
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    if (count == 0) {
                        Text(
                            "Belum ada ekspresi ${meta.name} tercatat.",
                            fontSize = 12.sp,
                            color = c.textPrimary.copy(alpha = 0.65f)
                        )
                    } else {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            repeat(count.coerceAtMost(21)) {
                                Image(
                                    painter = painterResource(meta.iconRes),
                                    contentDescription = meta.name,
                                    modifier = Modifier.size(32.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = "${entries.size} ekspresi sejak $earliestDate.",
                fontSize = 12.sp,
                color = c.textSecondary,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}

// ==========================================
// 5. RIWAYAT JURNAL / KALENDER (Filter per Tanggal Dipilih)
// ==========================================
@Composable
private fun CalendarHistoryScreen(
    entries: List<MoodEntry>,
    onOpenDetail: (Int) -> Unit,
    onAddForDate: (Long) -> Unit
) {
    val c = LocalMimood.current
    var monthOffset by remember { mutableIntStateOf(0) }
    var selectedDay by remember { mutableStateOf(dayKey(System.currentTimeMillis())) }

    val cal = remember(monthOffset) {
        Calendar.getInstance().apply {
            set(Calendar.DAY_OF_MONTH, 1)
            add(Calendar.MONTH, monthOffset)
        }
    }
    val monthTitle = SimpleDateFormat("MMMM yyyy", Locale("id", "ID")).format(cal.time)
        .replaceFirstChar { it.titlecase(Locale("id", "ID")) }
    val byDay = remember(entries) { entries.groupBy { dayKey(it.dateMillis) } }
    val selectedEntries = remember(byDay, selectedDay) { byDay[selectedDay].orEmpty() }
    val selectedDateTitle = remember(selectedDay) {
        SimpleDateFormat("d MMM yyyy", Locale("id", "ID")).format(Date(millisFromKey(selectedDay)))
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(c.bg),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 14.dp, bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text("Riwayat jurnal", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = c.textSecondary)
            Text("Jejak perasaan", fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, color = c.textPrimary)
            Text("Lihat kembali hari-hari yang sudah kamu catat.", fontSize = 13.sp, color = c.textSecondary)
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = c.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(monthTitle, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = c.textPrimary)
                        Row {
                            IconButton(onClick = { monthOffset-- }) {
                                Icon(Icons.Rounded.ChevronLeft, null, tint = c.textPrimary)
                            }
                            IconButton(onClick = { monthOffset++ }) {
                                Icon(Icons.Rounded.ChevronRight, null, tint = c.textPrimary)
                            }
                        }
                    }

                    Row(modifier = Modifier.fillMaxWidth()) {
                        listOf("Sen", "Sel", "Rab", "Kam", "Jum", "Sab", "Min").forEach { d ->
                            Text(d, modifier = Modifier.weight(1f), textAlign = TextAlign.Center, fontSize = 11.sp, color = c.textSecondary)
                        }
                    }
                    Spacer(Modifier.height(8.dp))

                    val firstDow = (cal.get(Calendar.DAY_OF_WEEK) + 5) % 7
                    val daysInMonth = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
                    val rows = (firstDow + daysInMonth + 6) / 7

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        for (r in 0 until rows) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                for (col in 0 until 7) {
                                    val dayNum = (r * 7 + col) - firstDow + 1
                                    if (dayNum in 1..daysInMonth) {
                                        val cellCal = (cal.clone() as Calendar).apply { set(Calendar.DAY_OF_MONTH, dayNum) }
                                        val key = dayKey(cellCal.timeInMillis)
                                        val primaryMood = byDay[key]?.firstOrNull()?.mood
                                        val isSel = key == selectedDay
                                        val meta = primaryMood?.let { MoodTypes.meta(it) }

                                        Column(
                                            modifier = Modifier
                                                .weight(1f)
                                                .aspectRatio(0.84f)
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(
                                                    if (meta != null) {
                                                        if (c.isDark) meta.pastelDark else meta.pastelLight
                                                    } else Color.Transparent
                                                )
                                                .border(
                                                    width = if (isSel) 1.6.dp else 0.dp,
                                                    color = if (isSel) c.textPrimary else Color.Transparent,
                                                    shape = RoundedCornerShape(12.dp)
                                                )
                                                .clickable { selectedDay = key }
                                                .padding(vertical = 3.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(dayNum.toString(), fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = c.textPrimary)
                                            if (primaryMood != null) {
                                                MoodAsset(mood = primaryMood, size = 20.dp)
                                            } else {
                                                Spacer(Modifier.height(20.dp))
                                            }
                                        }
                                    } else {
                                        Spacer(Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Catatan · $selectedDateTitle",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = c.textPrimary
                )
                TextButton(onClick = { onAddForDate(millisFromKey(selectedDay)) }) {
                    Text("+ Tambah di tanggal ini", fontSize = 12.sp)
                }
            }
        }

        if (selectedEntries.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = c.surface)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Belum ada catatan pada $selectedDateTitle",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = c.textSecondary,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        } else {
            items(selectedEntries, key = { it.id }) { entry ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .clickable { onOpenDetail(entry.id) },
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = c.surface)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        MoodAsset(mood = entry.mood, size = 38.dp)
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                entry.activity.ifBlank { entry.mood },
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = c.textPrimary
                            )
                            Text(
                                "${formatShortDate(entry.dateMillis)} · ${formatTimeOnly(entry.dateMillis)}",
                                fontSize = 12.sp,
                                color = c.textSecondary
                            )
                        }
                        Icon(Icons.Rounded.ChevronRight, null, tint = c.textSecondary)
                    }
                }
            }
        }
    }
}

// ==========================================
// 6. DETAIL CATATAN & DIALOG HAPUS
// ==========================================
@Composable
private fun DetailNoteScreen(
    entry: MoodEntry?,
    onBack: () -> Unit,
    onEdit: (MoodEntry) -> Unit,
    onDeleteRequest: (MoodEntry) -> Unit
) {
    val c = LocalMimood.current
    if (entry == null) {
        LaunchedEffect(Unit) { onBack() }
        return
    }
    val meta = MoodTypes.meta(entry.mood)
    val dateHeader = SimpleDateFormat("EEEE, d MMMM yyyy", Locale("id", "ID"))
        .format(Date(entry.dateMillis))
        .uppercase(Locale("id", "ID"))

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(c.bg)
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clickable(onClick = onBack)) {
                Icon(Icons.Rounded.ArrowBack, null, tint = c.textPrimary)
                Spacer(Modifier.width(8.dp))
                Text("Detail catatan", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = c.textPrimary)
            }
            IconButton(onClick = { onDeleteRequest(entry) }) {
                Icon(Icons.Outlined.DeleteOutline, "Hapus", tint = Color(0xFFD9383A))
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (c.isDark) meta.pastelDark else meta.pastelLight
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 28.dp, horizontal = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(dateHeader, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = c.textPrimary.copy(alpha = 0.72f))
                Spacer(Modifier.height(14.dp))
                MoodAsset(mood = entry.mood, size = 82.dp)
                Spacer(Modifier.height(12.dp))
                Text(entry.mood, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = c.textPrimary)
                Spacer(Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.AccessTime, null, modifier = Modifier.size(14.dp), tint = c.textSecondary)
                    Spacer(Modifier.width(4.dp))
                    Text(formatTimeOnly(entry.dateMillis), fontSize = 12.sp, color = c.textSecondary)
                }
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = c.surface)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    entry.activity.ifBlank { "Catatan ${entry.mood}" },
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = c.textPrimary
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    entry.note.ifBlank { "Tidak ada catatan teks tambahan pada sesi ini." },
                    fontSize = 14.sp,
                    lineHeight = 22.sp,
                    color = c.textSecondary
                )
                if (entry.activity.isNotBlank()) {
                    Spacer(Modifier.height(14.dp))
                    Surface(shape = CircleShape, color = c.surfaceAlt) {
                        Text(
                            entry.activity,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = c.textPrimary,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }

        Spacer(Modifier.weight(1f))

        Button(
            onClick = { onEdit(entry) },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = CircleShape,
            colors = ButtonDefaults.buttonColors(containerColor = c.pillDark, contentColor = Color.White)
        ) {
            Text("Edit catatan", fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
        }
    }
}

@Composable
private fun DeleteDialog(entry: MoodEntry, onConfirm: () -> Unit, onDismiss: () -> Unit) {
    val c = LocalMimood.current
    Dialog(onDismissRequest = onDismiss) {
        Card(shape = RoundedCornerShape(28.dp), colors = CardDefaults.cardColors(containerColor = c.surface)) {
            Column(modifier = Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                MoodAsset(mood = "Murung", size = 56.dp)
                Spacer(Modifier.height(12.dp))
                Text("Yakin mau hapus?", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = c.textPrimary)
                Spacer(Modifier.height(6.dp))
                Text(
                    "Catatan ${entry.mood} ini akan dihapus dari toples perasaanmu.",
                    fontSize = 13.sp,
                    color = c.textSecondary,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(20.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f).height(48.dp),
                        shape = CircleShape
                    ) { Text("Batal") }
                    Button(
                        onClick = onConfirm,
                        modifier = Modifier.weight(1f).height(48.dp),
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD9383A), contentColor = Color.White)
                    ) { Text("Hapus") }
                }
            }
        }
    }
}

// ==========================================
// 7. STATISTIK
// ==========================================
@Composable
private fun StatisticsScreen(entries: List<MoodEntry>) {
    val c = LocalMimood.current
    var isWeekly by remember { mutableStateOf(true) }
    val filtered = remember(entries, isWeekly) {
        if (isWeekly) entries.take(7) else entries.take(30)
    }
    val avgScore = if (filtered.isEmpty()) 3.4f else filtered.map { MoodTypes.meta(it.mood).score }.average().toFloat()
    val avgLabel = when {
        avgScore >= 4.5f -> "Ceria"
        avgScore >= 3.6f -> "Tenang"
        avgScore >= 2.6f -> "Biasa"
        avgScore >= 1.8f -> "Murung"
        else -> "Kesal"
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(c.bg),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 14.dp, bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text("Statistik", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = c.textSecondary)
            Text("Pola perasaanmu", fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, color = c.textPrimary)
            Text("Amati perubahannya, tanpa menilai.", fontSize = 13.sp, color = c.textSecondary)
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .height(42.dp)
                        .clip(CircleShape)
                        .clickable { isWeekly = true },
                    shape = CircleShape,
                    color = if (isWeekly) c.pillDark else c.surface
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            "Mingguan",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isWeekly) Color.White else c.textPrimary
                        )
                    }
                }
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .height(42.dp)
                        .clip(CircleShape)
                        .clickable { isWeekly = false },
                    shape = CircleShape,
                    color = if (!isWeekly) c.pillDark else c.surface
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            "Bulanan",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (!isWeekly) Color.White else c.textPrimary
                        )
                    }
                }
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = c.cardSkyBlue)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Tren mood", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = c.textPrimary)
                        Text(if (isWeekly) "7 HARI TERAKHIR" else "30 HARI TERAKHIR", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = c.textSecondary)
                    }
                    Spacer(Modifier.height(14.dp))
                    val pts = if (filtered.size >= 2) filtered.reversed().map { it.mood } else listOf("Tenang", "Biasa", "Ceria", "Tenang", "Ceria")
                    Canvas(modifier = Modifier.fillMaxWidth().height(86.dp)) {
                        val padX = 12.dp.toPx()
                        val padY = 12.dp.toPx()
                        val w = size.width - padX * 2
                        val h = size.height - padY * 2
                        val step = w / (pts.size - 1)
                        val coords = pts.mapIndexed { i, m ->
                            val r = (MoodTypes.meta(m).score - 1f) / 4f
                            Offset(padX + i * step, padY + h * (1f - r))
                        }
                        val path = Path().apply {
                            moveTo(coords.first().x, coords.first().y)
                            for (i in 1 until coords.size) lineTo(coords[i].x, coords[i].y)
                        }
                        drawPath(path, c.textPrimary, style = Stroke(2.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
                        coords.forEachIndexed { i, pt ->
                            drawCircle(MoodTypes.meta(pts[i]).primaryColor, 5.5.dp.toPx(), pt)
                            drawCircle(c.textPrimary, 5.5.dp.toPx(), pt, style = Stroke(1.8.dp.toPx()))
                        }
                    }
                }
            }
        }

        item {
            val norm = ((avgScore - 1f) / 4f).coerceIn(0f, 1f)
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = c.cardLavender)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text("Rata-rata mood", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = c.textPrimary)
                    Spacer(Modifier.height(10.dp))
                    Canvas(modifier = Modifier.fillMaxWidth().height(72.dp)) {
                        val strokeW = 14.dp.toPx()
                        val d = size.height * 1.7f
                        val tl = Offset((size.width - d) / 2f, 8.dp.toPx())
                        val segColors = listOf(Color(0xFFEF5B5B), Color(0xFFFF8A3D), Color(0xFF6FB6FF), Color(0xFFFFD23F), Color(0xFF6FD36B))
                        val sweep = 180f / segColors.size
                        segColors.forEachIndexed { i, col ->
                            drawArc(col, 180f + i * sweep, sweep - 2f, false, tl, Size(d, d), style = Stroke(strokeW))
                        }
                        val center = Offset(size.width / 2f, tl.y + d / 2f)
                        val rad = (180.0 + norm * 180.0) * PI / 180.0
                        val end = Offset(center.x + (d * 0.36f * cos(rad)).toFloat(), center.y + (d * 0.36f * sin(rad)).toFloat())
                        drawLine(c.textPrimary, center, end, 3.2.dp.toPx(), StrokeCap.Round)
                        drawCircle(c.textPrimary, 5.dp.toPx(), center)
                    }
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(String.format(Locale("id", "ID"), "%.1f", avgScore), fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, color = c.textPrimary)
                        Spacer(Modifier.width(8.dp))
                        Text(avgLabel, fontSize = 13.sp, color = c.textSecondary, modifier = Modifier.padding(bottom = 4.dp))
                    }
                }
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = c.surface)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Sebaran ekspresi", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = c.textPrimary)
                        Text("SEMUA WAKTU", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = c.textSecondary)
                    }
                    Spacer(Modifier.height(16.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                        MoodTypes.orderedForCollection.forEach { meta ->
                            val cnt = entries.count { it.mood == meta.name }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Image(painterResource(meta.iconRes), meta.name, modifier = Modifier.size(34.dp))
                                Spacer(Modifier.height(6.dp))
                                Text("$cnt", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = c.textPrimary)
                            }
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// 8. PROFIL: Multi-Jam Pengingat, Switch Tema & Logout
// ==========================================
@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
private fun ProfileScreen(
    userName: String,
    entries: List<MoodEntry>,
    reminderEnabled: Boolean,
    reminderTimes: List<String>,
    isDarkTheme: Boolean,
    onToggleReminder: (Boolean) -> Unit,
    onAddReminderTime: (String) -> Unit,
    onRemoveReminderTime: (String) -> Unit,
    onToggleTheme: (Boolean) -> Unit,
    onLogout: () -> Unit
) {
    val c = LocalMimood.current
    val streak = calculateStreakDays(entries)
    var showTimePicker by remember { mutableStateOf(false) }
    var showLogoutConfirm by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(c.bg)
            .verticalScroll(rememberScrollState())
            .padding(start = 20.dp, end = 20.dp, top = 14.dp, bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Profil", fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, color = c.textPrimary)

        // Kartu Profil Lavender
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = c.cardLavender)
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.78f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Outlined.PersonOutline,
                            contentDescription = null,
                            tint = Color(0xFF15131F),
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    Spacer(Modifier.width(14.dp))
                    Column {
                        Text(userName, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = c.textPrimary)
                        Text("Ruang untuk diriku sendiri", fontSize = 12.sp, color = c.textSecondary)
                    }
                }
                Spacer(Modifier.height(14.dp))
                HorizontalDivider(color = c.textPrimary.copy(alpha = 0.12f))
                Spacer(Modifier.height(10.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(
                        "${streak.coerceAtLeast(1)} hari berturut-turut",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = c.textPrimary
                    )
                    Text(
                        "${entries.size} ekspresi",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = c.textPrimary
                    )
                }
            }
        }

        // Bagian Preferensi
        Text("Preferensi", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = c.textPrimary)
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = c.surface)
        ) {
            Column(modifier = Modifier.padding(vertical = 6.dp)) {
                // 1. Switch Pengingat Harian
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.NotificationsNone, null, tint = c.textPrimary)
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text("Pengingat harian", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = c.textPrimary)
                            Text(
                                if (reminderEnabled) "Aktif (${reminderTimes.size} jadwal)" else "Nonaktif",
                                fontSize = 12.sp,
                                color = c.textSecondary
                            )
                        }
                    }
                    Switch(
                        checked = reminderEnabled,
                        onCheckedChange = onToggleReminder
                    )
                }

                // 2. Waktu Pengingat (Muncul hanya saat ON & bisa tambah banyak jam)
                AnimatedVisibility(
                    visible = reminderEnabled,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut()
                ) {
                    Column {
                        HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = c.outline.copy(alpha = 0.4f))
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Outlined.AccessTime, null, tint = c.textPrimary)
                                    Spacer(Modifier.width(12.dp))
                                    Text("Waktu pengingat", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = c.textPrimary)
                                }
                                // Menggunakan Surface(onClick = ...) agar klik selalu terbaca
                                Surface(
                                    onClick = { showTimePicker = true },
                                    shape = CircleShape,
                                    color = c.pillDark
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Rounded.Add, null, tint = Color.White, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Tambah", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
                                    }
                                }
                            }

                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.padding(start = 36.dp)
                            ) {
                                reminderTimes.forEach { timeItem ->
                                    Surface(
                                        shape = CircleShape,
                                        color = c.surfaceAlt
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(start = 12.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = timeItem,
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = c.textPrimary
                                            )
                                            if (reminderTimes.size > 1) {
                                                Spacer(Modifier.width(4.dp))
                                                Surface(
                                                    onClick = { onRemoveReminderTime(timeItem) },
                                                    shape = CircleShape,
                                                    color = Color.Transparent,
                                                    modifier = Modifier.size(22.dp)
                                                ) {
                                                    Box(contentAlignment = Alignment.Center) {
                                                        Icon(
                                                            Icons.Rounded.Close,
                                                            contentDescription = "Hapus jam $timeItem",
                                                            tint = c.textSecondary,
                                                            modifier = Modifier.size(14.dp)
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

                HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = c.outline.copy(alpha = 0.4f))

                // 3. Switch Mode Gelap / Terang
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            if (isDarkTheme) Icons.Outlined.DarkMode else Icons.Outlined.LightMode,
                            null,
                            tint = c.textPrimary
                        )
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text("Mode gelap", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = c.textPrimary)
                            Text(
                                if (isDarkTheme) "Tema gelap aktif" else "Tema terang aktif",
                                fontSize = 12.sp,
                                color = c.textSecondary
                            )
                        }
                    }
                    Switch(
                        checked = isDarkTheme,
                        onCheckedChange = onToggleTheme
                    )
                }
            }
        }

        // Tombol Keluar (Logout)
        Card(
            onClick = { showLogoutConfirm = true },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = c.surface)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.Logout, contentDescription = null, tint = Color(0xFFD9383A))
                    Spacer(Modifier.width(12.dp))
                    Text(
                        "Keluar",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFD9383A)
                    )
                }
                Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = Color(0xFFD9383A))
            }
        }

        Text(
            "Mimood · Jurnal pribadi",
            fontSize = 12.sp,
            color = c.textSecondary,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
    }

    // Dialog Pemilih Jam (TimePicker)
    if (showTimePicker) {
        val pickerState = rememberTimePickerState(initialHour = 10, initialMinute = 0, is24Hour = true)
        Dialog(onDismissRequest = { showTimePicker = false }) {
            Card(
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = c.surface)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        "Tambah waktu pengingat",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = c.textPrimary
                    )
                    Spacer(Modifier.height(16.dp))
                    TimePicker(state = pickerState)
                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(onClick = { showTimePicker = false }) {
                            Text("Batal")
                        }
                        Spacer(Modifier.width(8.dp))
                        Button(
                            onClick = {
                                val formatted = String.format(Locale.US, "%02d.%02d", pickerState.hour, pickerState.minute)
                                onAddReminderTime(formatted)
                                showTimePicker = false
                            },
                            shape = CircleShape,
                            colors = ButtonDefaults.buttonColors(containerColor = c.pillDark, contentColor = Color.White)
                        ) {
                            Text("Tambah")
                        }
                    }
                }
            }
        }
    }

    // Dialog Konfirmasi Keluar
    if (showLogoutConfirm) {
        AlertDialog(
            onDismissRequest = { showLogoutConfirm = false },
            title = { Text("Keluar dari Mimood?") },
            text = { Text("Catatan jurnalmu tetap tersimpan aman di perangkat ini.") },
            confirmButton = {
                TextButton(onClick = {
                    showLogoutConfirm = false
                    onLogout()
                }) { Text("Keluar", color = Color(0xFFD9383A), fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutConfirm = false }) { Text("Batal") }
            }
        )
    }
}
// ==========================================
// Floating Pill Navigation Bar
// ==========================================
@Composable
private fun BottomPillNavigation(
    currentRoute: String?,
    onNavigate: (String) -> Unit,
    onAddClick: () -> Unit
) {
    val c = LocalMimood.current
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .clip(CircleShape)
                .background(c.pillDark)
                .padding(horizontal = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            PillTabIcon(Icons.Outlined.Home, Icons.Rounded.Home, "Beranda", currentRoute == "home") { onNavigate("home") }
            PillTabIcon(Icons.Outlined.CalendarToday, Icons.Rounded.CalendarMonth, "Kalender", currentRoute == "calendar") { onNavigate("calendar") }

            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF6FD36B))
                    .clickable(onClick = onAddClick),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Tulis jurnal", tint = Color(0xFF15131F), modifier = Modifier.size(26.dp))
            }

            PillTabIcon(Icons.Outlined.BarChart, Icons.Rounded.BarChart, "Statistik", currentRoute == "stats") { onNavigate("stats") }
            PillTabIcon(Icons.Outlined.PersonOutline, Icons.Rounded.Person, "Profil", currentRoute == "profile") { onNavigate("profile") }
        }
    }
}

@Composable
private fun PillTabIcon(
    icon: ImageVector,
    selectedIcon: ImageVector,
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(42.dp)
            .clip(CircleShape)
            .background(if (selected) Color.White.copy(alpha = 0.14f) else Color.Transparent)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = if (selected) selectedIcon else icon,
            contentDescription = label,
            tint = if (selected) Color.White else Color.White.copy(alpha = 0.55f),
            modifier = Modifier.size(21.dp)
        )
    }
}

// ==========================================
// Helper Tanggal & Perhitungan Streak
// ==========================================
private fun formatShortDate(millis: Long): String =
    SimpleDateFormat("d MMM", Locale("id", "ID")).format(Date(millis))

private fun formatTimeOnly(millis: Long): String =
    SimpleDateFormat("HH.mm", Locale("id", "ID")).format(Date(millis))

private fun formatRelativeDay(millis: Long): String {
    val today = dayKey(System.currentTimeMillis())
    val yesterday = dayKey(System.currentTimeMillis() - 86_400_000L)
    return when (dayKey(millis)) {
        today -> "Hari ini"
        yesterday -> "Kemarin"
        else -> formatShortDate(millis)
    }
}

private fun dayKey(millis: Long): String =
    SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(millis))

private fun millisFromKey(key: String): Long =
    runCatching { SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(key)?.time }.getOrNull() ?: System.currentTimeMillis()

private fun calculateStreakDays(entries: List<MoodEntry>): Int {
    if (entries.isEmpty()) return 0
    val keys = entries.map { dayKey(it.dateMillis) }.toSet()
    var streak = 0
    var cursor = System.currentTimeMillis()
    if (!keys.contains(dayKey(cursor))) cursor -= 86_400_000L
    while (keys.contains(dayKey(cursor))) {
        streak++
        cursor -= 86_400_000L
    }
    return streak
}