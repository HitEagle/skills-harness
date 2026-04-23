package com.healthmgmt.parent

import android.content.Context
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.roundToInt

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val repository = HealthRepository(applicationContext)
        setContent {
            PulseCareApp(repository = repository)
        }
    }
}

private enum class AppScreen { Dashboard, Record, Profile, Settings }

private data class HealthRecord(
    val id: String,
    val date: String,
    val dateTime: String,
    val sys: Int,
    val dia: Int,
    val pulse: Int,
    val note: String? = null,
    val positionSide: String? = null,
    val positionLimb: String? = null,
    val postureOptions: String? = null,
)

private data class FamilyMember(
    val id: String,
    val name: String,
    val nickname: String,
    val role: String,
    val relation: String = "",
    val age: Int = 56,
    val bloodType: String = "O+",
    val height: Int = 168,
    val weight: Int = 62,
)

private data class BpPoint(
    val label: String,
    val subLabel: String,
    val sys: Int,
    val dia: Int,
)

private data class PeriodSummary(
    val totalEntries: Int,
    val activeDays: Int,
    val longestStreak: Int,
    val averageSys: Int,
    val averageDia: Int,
    val averagePulse: Int,
    val maxSys: Int,
    val normalRate: Int,
    val latestRecord: HealthRecord?,
)

private class HealthRepository(context: Context) {
    private val prefs = context.getSharedPreferences("health_mgmt_parent_native", Context.MODE_PRIVATE)

    fun isLoggedIn() = prefs.getBoolean(KEY_LOGGED_IN, false)

    fun userName() = prefs.getString(KEY_USER_NAME, null) ?: "妈妈"

    fun setLoggedIn(loggedIn: Boolean, userName: String = "妈妈") {
        prefs.edit()
            .putBoolean(KEY_LOGGED_IN, loggedIn)
            .putString(KEY_USER_NAME, userName.ifBlank { "妈妈" })
            .apply()
        if (loggedIn && loadFamilyMembers().isEmpty()) {
            saveFamilyMembers(defaultMembers(userName.ifBlank { "妈妈" }))
        }
    }

    fun activeMemberId() = prefs.getString(KEY_ACTIVE_MEMBER, null) ?: PRIMARY_MEMBER_ID

    fun setActiveMemberId(memberId: String) {
        prefs.edit().putString(KEY_ACTIVE_MEMBER, memberId).apply()
    }

    fun loadFamilyMembers(): List<FamilyMember> {
        val raw = prefs.getString(KEY_MEMBERS, null) ?: return defaultMembers(userName()).also(::saveFamilyMembers)
        return runCatching {
            val array = JSONArray(raw)
            List(array.length()) { index ->
                val item = array.getJSONObject(index)
                FamilyMember(
                    id = item.optString("id"),
                    name = item.optString("name"),
                    nickname = item.optString("nickname"),
                    role = item.optString("role", "member"),
                    relation = item.optString("relation"),
                    age = item.optInt("age", 56),
                    bloodType = item.optString("bloodType", "O+"),
                    height = item.optInt("height", 168),
                    weight = item.optInt("weight", 62),
                )
            }
        }.getOrElse { defaultMembers(userName()).also(::saveFamilyMembers) }
    }

    fun saveFamilyMembers(members: List<FamilyMember>) {
        val array = JSONArray()
        members.forEach { member ->
            array.put(
                JSONObject()
                    .put("id", member.id)
                    .put("name", member.name)
                    .put("nickname", member.nickname)
                    .put("role", member.role)
                    .put("relation", member.relation)
                    .put("age", member.age)
                    .put("bloodType", member.bloodType)
                    .put("height", member.height)
                    .put("weight", member.weight),
            )
        }
        prefs.edit().putString(KEY_MEMBERS, array.toString()).apply()
    }

    fun loadRecords(memberId: String): List<HealthRecord> {
        val raw = prefs.getString(recordsKey(memberId), null) ?: return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            List(array.length()) { index ->
                val item = array.getJSONObject(index)
                val dateTime = normalizeRecordDateTime(
                    item.optString("dateTime", item.optString("date")),
                )
                HealthRecord(
                    id = item.optString("id"),
                    date = dateTime,
                    dateTime = dateTime,
                    sys = item.optInt("sys"),
                    dia = item.optInt("dia"),
                    pulse = item.optInt("pulse"),
                    note = item.optString("note").ifBlank { null },
                    positionSide = item.optString("positionSide").ifBlank { null },
                    positionLimb = item.optString("positionLimb").ifBlank { null },
                    postureOptions = item.optString("postureOptions").ifBlank { null },
                )
            }
        }.getOrElse { emptyList() }
    }

    fun saveRecords(memberId: String, records: List<HealthRecord>) {
        val array = JSONArray()
        records.forEach { record ->
            array.put(
                JSONObject()
                    .put("id", record.id)
                    .put("date", record.date)
                    .put("dateTime", record.dateTime)
                    .put("sys", record.sys)
                    .put("dia", record.dia)
                    .put("pulse", record.pulse)
                    .put("note", record.note)
                    .put("positionSide", record.positionSide)
                    .put("positionLimb", record.positionLimb)
                    .put("postureOptions", record.postureOptions),
            )
        }
        prefs.edit().putString(recordsKey(memberId), array.toString()).apply()
    }

    private fun defaultMembers(name: String) = listOf(
        FamilyMember(
            id = PRIMARY_MEMBER_ID,
            name = name,
            nickname = name,
            role = "primary",
            relation = "Hub Admin",
            age = 56,
            bloodType = "O+",
            height = 168,
            weight = 62,
        ),
    )

    private fun recordsKey(memberId: String) = "member_records_$memberId"

    companion object {
        private const val KEY_LOGGED_IN = "is_logged_in"
        private const val KEY_USER_NAME = "user_name"
        private const val KEY_MEMBERS = "family_members"
        private const val KEY_ACTIVE_MEMBER = "active_member"
        private const val PRIMARY_MEMBER_ID = "primary-user"
    }
}

private val DateTimeFormat: DateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")

private object Sunstone {
    val Background = Color(0xFFFBF9F5)
    val Surface = Color(0xFFFFFFFF)
    val SurfaceLow = Color(0xFFF5F3EF)
    val SurfaceAmber = Color(0xFFFFF3D6)
    val Primary = Color(0xFF855300)
    val Glow = Color(0xFFF59E0B)
    val Ink = Color(0xFF2F2418)
    val InkSoft = Color(0xFF766A5A)
    val Outline = Color(0xFFD8C3AD)
    val Danger = Color(0xFFBA1A1A)
    val Success = Color(0xFF166534)
}

@Composable
private fun PulseCareApp(repository: HealthRepository) {
    var loggedIn by remember { mutableStateOf(repository.isLoggedIn()) }
    var activeScreen by rememberSaveable { mutableStateOf(AppScreen.Dashboard) }
    var members by remember { mutableStateOf(repository.loadFamilyMembers()) }
    var activeMemberId by remember { mutableStateOf(repository.activeMemberId()) }
    var records by remember { mutableStateOf(repository.loadRecords(activeMemberId)) }
    var remindersEnabled by rememberSaveable { mutableStateOf(false) }

    val activeMember by remember(members, activeMemberId) {
        derivedStateOf {
            members.firstOrNull { it.id == activeMemberId } ?: members.firstOrNull()
        }
    }

    LaunchedEffect(activeMemberId) {
        repository.setActiveMemberId(activeMemberId)
        records = repository.loadRecords(activeMemberId)
    }

    PulseCareTheme {
        if (!loggedIn) {
            LoginScreen(
                onLogin = { name ->
                    repository.setLoggedIn(true, name)
                    loggedIn = true
                    members = repository.loadFamilyMembers()
                    activeMemberId = repository.activeMemberId()
                    activeScreen = AppScreen.Dashboard
                },
            )
            return@PulseCareTheme
        }

        Scaffold(
            containerColor = Sunstone.Background,
            bottomBar = {
                if (activeScreen != AppScreen.Record) {
                    BottomDock(
                        activeScreen = activeScreen,
                        onNavigate = { activeScreen = it },
                        onAdd = { activeScreen = AppScreen.Record },
                    )
                }
            },
        ) { innerPadding ->
            when (activeScreen) {
                AppScreen.Dashboard -> DashboardScreen(
                    modifier = Modifier.padding(innerPadding),
                    members = members,
                    activeMember = activeMember,
                    activeMemberId = activeMemberId,
                    records = records,
                    onSelectMember = { activeMemberId = it },
                    onOpenRecord = { activeScreen = AppScreen.Record },
                    onOpenProfile = { activeScreen = AppScreen.Profile },
                )

                AppScreen.Record -> RecordScreen(
                    activeMember = activeMember,
                    records = records,
                    onBack = { activeScreen = AppScreen.Dashboard },
                    onSave = { record ->
                        val next = listOf(record) + records
                        records = next
                        repository.saveRecords(activeMemberId, next)
                        activeScreen = AppScreen.Dashboard
                    },
                )

                AppScreen.Profile -> ProfileScreen(
                    modifier = Modifier.padding(innerPadding),
                    members = members,
                    records = records,
                    onBack = { activeScreen = AppScreen.Dashboard },
                    onSettings = { activeScreen = AppScreen.Settings },
                )

                AppScreen.Settings -> SettingsScreen(
                    modifier = Modifier.padding(innerPadding),
                    members = members,
                    activeMember = activeMember,
                    remindersEnabled = remindersEnabled,
                    onReminderChange = { remindersEnabled = it },
                    onBack = { activeScreen = AppScreen.Dashboard },
                    onLogout = {
                        repository.setLoggedIn(false)
                        loggedIn = false
                    },
                    onAddMember = { member ->
                        val next = members + member
                        members = next
                        repository.saveFamilyMembers(next)
                    },
                )
            }
        }
    }
}

@Composable
private fun PulseCareTheme(content: @Composable () -> Unit) {
    val lexend = FontFamily(
        Font(R.font.lexend_regular, FontWeight.Normal),
        Font(R.font.lexend_medium, FontWeight.Medium),
        Font(R.font.lexend_semibold, FontWeight.SemiBold),
        Font(R.font.lexend_bold, FontWeight.Bold),
    )
    val colors = lightColorScheme(
        background = Sunstone.Background,
        surface = Sunstone.Surface,
        primary = Sunstone.Primary,
        secondary = Sunstone.Glow,
        onBackground = Sunstone.Ink,
        onSurface = Sunstone.Ink,
        outline = Sunstone.Outline,
    )

    MaterialTheme(
        colorScheme = colors,
        typography = MaterialTheme.typography.copy(
            displaySmall = MaterialTheme.typography.displaySmall.copy(fontFamily = lexend),
            headlineSmall = MaterialTheme.typography.headlineSmall.copy(fontFamily = lexend),
            titleLarge = MaterialTheme.typography.titleLarge.copy(fontFamily = lexend),
            titleMedium = MaterialTheme.typography.titleMedium.copy(fontFamily = lexend),
            bodyLarge = MaterialTheme.typography.bodyLarge.copy(fontFamily = lexend),
            bodyMedium = MaterialTheme.typography.bodyMedium.copy(fontFamily = lexend),
            labelLarge = MaterialTheme.typography.labelLarge.copy(fontFamily = lexend),
        ),
        content = content,
    )
}

@Composable
private fun LoginScreen(onLogin: (String) -> Unit) {
    var name by rememberSaveable { mutableStateOf("妈妈") }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFFFFF8E7), Sunstone.Background, Color(0xFFF1E7D8)),
                ),
            )
            .statusBarsPadding()
            .padding(24.dp),
    ) {
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .size(112.dp)
                    .clip(CircleShape)
                    .background(Brush.linearGradient(listOf(Sunstone.Primary, Sunstone.Glow))),
                contentAlignment = Alignment.Center,
            ) {
                Text("BP", color = Color.White, fontSize = 34.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(24.dp))
            Text(
                text = stringResource(R.string.login_title),
                style = MaterialTheme.typography.displaySmall,
                fontWeight = FontWeight.Bold,
                color = Sunstone.Ink,
            )
            Text(
                text = stringResource(R.string.login_body),
                modifier = Modifier.padding(top = 12.dp),
                color = Sunstone.InkSoft,
                textAlign = TextAlign.Center,
                lineHeight = 24.sp,
            )
            Spacer(Modifier.height(28.dp))
            GlassCard {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text(stringResource(R.string.login_name_label)) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    PrimaryButton(
                        text = stringResource(R.string.login_button),
                        onClick = { onLogin(name) },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
    }
}

@Composable
private fun DashboardScreen(
    modifier: Modifier,
    members: List<FamilyMember>,
    activeMember: FamilyMember?,
    activeMemberId: String,
    records: List<HealthRecord>,
    onSelectMember: (String) -> Unit,
    onOpenRecord: () -> Unit,
    onOpenProfile: () -> Unit,
) {
    var showHistory by rememberSaveable { mutableStateOf(false) }
    val displayName = activeMember?.name ?: stringResource(R.string.default_user_name)
    val summary = remember(records) { buildPeriodSummary(records, "weekly") }
    val greeting = currentGreeting()

    if (showHistory) {
        HistoryDialog(records = records, onDismiss = { showHistory = false })
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Sunstone.Background),
    ) {
        AppBar {
            FamilyMemberSwitcher(
                members = members,
                activeMemberId = activeMemberId,
                onSelect = onSelectMember,
            )
        }
        LazyColumn(
            contentPadding = PaddingValues(start = 24.dp, end = 24.dp, top = 20.dp, bottom = 120.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            item {
                Column {
                    Text("$greeting,", fontSize = 30.sp, fontWeight = FontWeight.Normal, color = Sunstone.Ink)
                    Text(displayName, fontSize = 31.sp, fontWeight = FontWeight.Bold, color = Sunstone.Primary)
                    Text(
                        text = recommendationHeadline(records),
                        modifier = Modifier.padding(top = 4.dp),
                        color = Sunstone.InkSoft,
                        fontWeight = FontWeight.Medium,
                    )
                }
            }
            item {
                VoiceAgentDock(onClick = onOpenProfile)
            }
            item {
                HealthIndexCard(records = records, onOpenHistory = { showHistory = true })
            }
            item {
                DashboardOverview(records = records, summary = summary, onOpenHistory = { showHistory = true })
            }
            item {
                RecommendationsCard(records = records, onAddRecord = onOpenRecord)
            }
            item {
                FamilyShareCard(memberCount = members.size)
            }
        }
    }
}

@Composable
private fun RecordScreen(
    activeMember: FamilyMember?,
    records: List<HealthRecord>,
    onBack: () -> Unit,
    onSave: (HealthRecord) -> Unit,
) {
    val context = LocalContext.current
    var sys by rememberSaveable { mutableStateOf(120) }
    var dia by rememberSaveable { mutableStateOf(80) }
    var pulse by rememberSaveable { mutableStateOf(72) }
    var side by rememberSaveable { mutableStateOf("Left") }
    var limb by rememberSaveable { mutableStateOf("Arm") }
    var posture by rememberSaveable { mutableStateOf("Sitting") }
    val latest = records.firstOrNull()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Sunstone.Background),
    ) {
        AppBar {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                TextButton(onClick = onBack) { Text("← 返回", color = Sunstone.Primary) }
                Text(stringResource(R.string.new_measurement), fontWeight = FontWeight.Bold)
                Spacer(Modifier.width(52.dp))
            }
        }
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .clip(RoundedCornerShape(30.dp))
                    .background(Color(0xFF2B2118)),
            ) {
                Image(
                    painter = painterResource(R.drawable.bp_example),
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(Color.Black.copy(alpha = 0.22f)),
                )
                GlassPill(
                    text = stringResource(R.string.tap_to_scan),
                    modifier = Modifier
                        .align(Alignment.Center)
                        .clickable {
                            sys = latest?.sys ?: 126
                            dia = latest?.dia ?: 84
                            pulse = latest?.pulse ?: 73
                            Toast.makeText(context, "已模拟识别并填入读数", Toast.LENGTH_SHORT).show()
                        },
                )
            }
            Text(stringResource(R.string.ocr_hint), color = Sunstone.InkSoft, lineHeight = 22.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                VitalSlider(stringResource(R.string.sys), stringResource(R.string.unit_mmhg), sys, 60, 250, { sys = it }, Modifier.weight(1f))
                VitalSlider(stringResource(R.string.dia), stringResource(R.string.unit_mmhg), dia, 40, 150, { dia = it }, Modifier.weight(1f))
                VitalSlider(stringResource(R.string.pulse), stringResource(R.string.unit_bpm), pulse, 40, 200, { pulse = it }, Modifier.weight(1f))
            }
            SectionLabel(stringResource(R.string.measuring_position))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                ChoiceGroup(
                    options = listOf("Left" to stringResource(R.string.left), "Right" to stringResource(R.string.right)),
                    selected = side,
                    onSelect = { side = it },
                    modifier = Modifier.weight(1f),
                )
                ChoiceGroup(
                    options = listOf("Arm" to stringResource(R.string.arm), "Wrist" to stringResource(R.string.wrist)),
                    selected = limb,
                    onSelect = { limb = it },
                    modifier = Modifier.weight(1f),
                )
            }
            SectionLabel(stringResource(R.string.current_posture))
            ChoiceGroup(
                options = listOf(
                    "Sitting" to stringResource(R.string.sitting),
                    "Standing" to stringResource(R.string.standing),
                    "Lying" to stringResource(R.string.lying),
                ),
                selected = posture,
                onSelect = { posture = it },
                modifier = Modifier.fillMaxWidth(),
            )
        }
        GlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            radius = 28,
        ) {
            PrimaryButton(
                text = stringResource(R.string.save_record),
                onClick = {
                    val now = LocalDateTime.now().format(DateTimeFormat)
                    onSave(
                        HealthRecord(
                            id = System.currentTimeMillis().toString(),
                            date = now,
                            dateTime = now,
                            sys = sys,
                            dia = dia,
                            pulse = pulse,
                            note = "Mood: Calm",
                            positionSide = side,
                            positionLimb = limb,
                            postureOptions = posture,
                        ),
                    )
                    Toast.makeText(context, "健康记录已保存", Toast.LENGTH_SHORT).show()
                },
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun ProfileScreen(
    modifier: Modifier,
    members: List<FamilyMember>,
    records: List<HealthRecord>,
    onBack: () -> Unit,
    onSettings: () -> Unit,
) {
    val primary = members.firstOrNull { it.role == "primary" } ?: members.firstOrNull()
    val latest = latestRecord(records)
    val avgSys = records.takeIf { it.isNotEmpty() }?.let { it.sumOf { r -> r.sys } / it.size } ?: 0
    val avgDia = records.takeIf { it.isNotEmpty() }?.let { it.sumOf { r -> r.dia } / it.size } ?: 0

    Column(modifier.fillMaxSize().background(Sunstone.Background)) {
        AppBar {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = onBack) { Text("←", color = Sunstone.Primary, fontSize = 24.sp) }
                Column(Modifier.weight(1f)) {
                    Text(stringResource(R.string.profile_title), fontWeight = FontWeight.Bold, fontSize = 20.sp)
                    Text(stringResource(R.string.comprehensive_health_details), color = Sunstone.InkSoft, fontSize = 12.sp)
                }
                TextButton(onClick = onSettings) { Text(stringResource(R.string.settings), color = Sunstone.Primary) }
            }
        }
        LazyColumn(
            contentPadding = PaddingValues(start = 24.dp, end = 24.dp, top = 28.dp, bottom = 120.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            item {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    Box(
                        modifier = Modifier
                            .size(128.dp)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(listOf(Color(0xFFFFF6D9), Color(0xFFFFDA85)))),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(primary?.name?.take(1) ?: "妈", fontSize = 48.sp, color = Sunstone.Primary, fontWeight = FontWeight.Bold)
                    }
                    GlassPill(text = primary?.relation?.ifBlank { "Hub Admin" } ?: "Hub Admin", modifier = Modifier.padding(top = 8.dp))
                    Spacer(Modifier.height(18.dp))
                    SectionLabel(stringResource(R.string.full_name))
                    GlassCard(Modifier.fillMaxWidth(), radius = 22) {
                        Text(primary?.name ?: stringResource(R.string.default_user_name), fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    }
                }
            }
            item {
                GlassCard {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        SectionLabel(stringResource(R.string.health_overview))
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            MetricTile(stringResource(R.string.avg_bp), if (records.isEmpty()) "--" else "$avgSys/$avgDia", Modifier.weight(1f))
                            MetricTile(stringResource(R.string.heart_rate), latest?.pulse?.toString() ?: "--", Modifier.weight(1f))
                        }
                        StatusBadge(record = latest)
                    }
                }
            }
            item {
                SectionHeader(stringResource(R.string.family_members), trailing = "${members.size}")
                LazyRow(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    items(members) { member ->
                        FamilyMemberCard(member)
                    }
                }
            }
            item {
                GlassCard {
                    SectionLabel(stringResource(R.string.emergency_contacts))
                    Text("家属紧急联系人 · 138 0000 0000", color = Sunstone.Ink, fontWeight = FontWeight.SemiBold)
                    Text("保留原应用的快速呼叫入口语义，后续可接入系统拨号。", color = Sunstone.InkSoft, fontSize = 13.sp)
                }
            }
            item {
                GlassCard {
                    SectionLabel(stringResource(R.string.connected_devices))
                    Text("Omron Complete BP5250", fontWeight = FontWeight.Bold, color = Sunstone.Ink)
                    Text("Bluetooth blood pressure monitor · Nearby", color = Sunstone.InkSoft, fontSize = 13.sp)
                }
            }
        }
    }
}

@Composable
private fun SettingsScreen(
    modifier: Modifier,
    members: List<FamilyMember>,
    activeMember: FamilyMember?,
    remindersEnabled: Boolean,
    onReminderChange: (Boolean) -> Unit,
    onBack: () -> Unit,
    onLogout: () -> Unit,
    onAddMember: (FamilyMember) -> Unit,
) {
    var showAddMember by rememberSaveable { mutableStateOf(false) }

    if (showAddMember) {
        AddFamilyMemberDialog(
            onDismiss = { showAddMember = false },
            onConfirm = {
                onAddMember(it)
                showAddMember = false
            },
        )
    }

    Column(modifier.fillMaxSize().background(Sunstone.Background)) {
        AppBar {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = onBack) { Text("←", color = Sunstone.Primary, fontSize = 24.sp) }
                Text(stringResource(R.string.settings), fontWeight = FontWeight.Bold, fontSize = 20.sp)
            }
        }
        LazyColumn(
            contentPadding = PaddingValues(start = 24.dp, end = 24.dp, top = 24.dp, bottom = 120.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                SettingsRow(
                    title = stringResource(R.string.profile_title),
                    body = "${activeMember?.name ?: "妈妈"} · ${activeMember?.age ?: 56}${stringResource(R.string.years_old)}",
                    action = stringResource(R.string.settings),
                )
            }
            item {
                SettingsRow(
                    title = stringResource(R.string.family_members),
                    body = "${members.size} 位家庭成员",
                    action = stringResource(R.string.add_member),
                    onClick = { showAddMember = true },
                )
            }
            item {
                GlassCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(stringResource(R.string.daily_reminders), fontWeight = FontWeight.Bold, color = Sunstone.Ink)
                            Text("08:00 · 推送通知", color = Sunstone.InkSoft, fontSize = 13.sp)
                        }
                        Switch(checked = remindersEnabled, onCheckedChange = onReminderChange)
                    }
                }
            }
            item {
                SettingsRow(
                    title = stringResource(R.string.appearance),
                    body = stringResource(R.string.theme_system),
                    action = stringResource(R.string.theme_light),
                )
            }
            item {
                SettingsRow(
                    title = stringResource(R.string.connected_devices),
                    body = "血压计、手表与健康设备",
                    action = "Pair",
                )
            }
            item {
                PrimaryButton(
                    text = stringResource(R.string.logout),
                    onClick = onLogout,
                    modifier = Modifier.fillMaxWidth(),
                    danger = true,
                )
            }
        }
    }
}

@Composable
private fun AppBar(content: @Composable () -> Unit) {
    Surface(
        color = Sunstone.Surface.copy(alpha = 0.94f),
        tonalElevation = 6.dp,
        shadowElevation = 10.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Box(
            modifier = Modifier
                .statusBarsPadding()
                .padding(horizontal = 20.dp, vertical = 14.dp),
        ) {
            content()
        }
    }
}

@Composable
private fun BottomDock(activeScreen: AppScreen, onNavigate: (AppScreen) -> Unit, onAdd: () -> Unit) {
    Surface(
        color = Color.Transparent,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .padding(horizontal = 24.dp, vertical = 14.dp)
                .clip(RoundedCornerShape(30.dp))
                .background(Sunstone.Surface.copy(alpha = 0.96f))
                .padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            DockItem("首页", "H", activeScreen == AppScreen.Dashboard) { onNavigate(AppScreen.Dashboard) }
            DockItem("记录", "+", false, prominent = true, onClick = onAdd)
            DockItem("我的", "P", activeScreen == AppScreen.Profile) { onNavigate(AppScreen.Profile) }
            DockItem("设置", "S", activeScreen == AppScreen.Settings) { onNavigate(AppScreen.Settings) }
        }
    }
}

@Composable
private fun DockItem(label: String, mark: String, selected: Boolean, prominent: Boolean = false, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .size(if (prominent) 48.dp else 34.dp)
                .clip(CircleShape)
                .background(
                    when {
                        prominent -> Brush.linearGradient(listOf(Sunstone.Primary, Sunstone.Glow))
                        selected -> Brush.linearGradient(listOf(Sunstone.SurfaceAmber, Color(0xFFFFE8AE)))
                        else -> Brush.linearGradient(listOf(Sunstone.SurfaceLow, Sunstone.SurfaceLow))
                    },
                ),
            contentAlignment = Alignment.Center,
        ) {
            Text(mark, color = if (prominent || selected) Sunstone.Primary else Sunstone.InkSoft, fontWeight = FontWeight.Bold)
        }
        Text(label, color = if (selected) Sunstone.Primary else Sunstone.InkSoft, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun FamilyMemberSwitcher(members: List<FamilyMember>, activeMemberId: String, onSelect: (String) -> Unit) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        items(members) { member ->
            val selected = member.id == activeMemberId
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(if (selected) Sunstone.SurfaceAmber else Sunstone.SurfaceLow)
                    .clickable { onSelect(member.id) }
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(if (selected) Sunstone.Glow.copy(alpha = 0.25f) else Color.White),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(member.name.take(1), color = Sunstone.Primary, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.width(8.dp))
                Text(member.nickname, color = Sunstone.Ink, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun VoiceAgentDock(onClick: () -> Unit) {
    GlassCard(modifier = Modifier.clickable(onClick = onClick)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Box(
                Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(Brush.linearGradient(listOf(Sunstone.Primary, Sunstone.Glow))),
                contentAlignment = Alignment.Center,
            ) {
                Text("AI", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp)
            }
            Column(Modifier.weight(1f)) {
                Text(stringResource(R.string.voice_agent_title), color = Sunstone.Ink, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text(stringResource(R.string.voice_agent_body), color = Sunstone.InkSoft, fontSize = 13.sp, lineHeight = 20.sp)
            }
            Text("›", color = Sunstone.Primary, fontSize = 32.sp)
        }
    }
}

@Composable
private fun HealthIndexCard(records: List<HealthRecord>, onOpenHistory: () -> Unit) {
    val points = remember(records) { aggregateDaily(records) }
    GlassCard(modifier = Modifier.clickable(onClick = onOpenHistory)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                SectionLabel(stringResource(R.string.weekly_health_index))
                Text(
                    text = if (points.isEmpty()) stringResource(R.string.no_data) else "${points.last().sys}/${points.last().dia}",
                    color = Sunstone.Primary,
                    fontSize = 34.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
            GlassPill(text = stringResource(R.string.history))
        }
        Spacer(Modifier.height(18.dp))
        if (points.isEmpty()) {
            EmptyState()
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(130.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.Bottom,
            ) {
                val maxSys = points.maxOf { it.sys }.coerceAtLeast(1)
                points.forEach { point ->
                    Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .height((34 + point.sys.toFloat() / maxSys * 74).dp)
                                .clip(RoundedCornerShape(999.dp))
                                .background(Brush.verticalGradient(listOf(Sunstone.Glow, Sunstone.Primary))),
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(point.label, color = Sunstone.InkSoft, fontSize = 11.sp)
                        Text(point.subLabel, color = Sunstone.InkSoft, fontSize = 10.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun DashboardOverview(records: List<HealthRecord>, summary: PeriodSummary, onOpenHistory: () -> Unit) {
    GlassCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            SectionHeader(stringResource(R.string.health_overview), trailing = "${summary.totalEntries}")
        }
        Spacer(Modifier.height(14.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            MetricTile("记录次数", summary.totalEntries.toString(), Modifier.weight(1f))
            MetricTile("活跃天数", summary.activeDays.toString(), Modifier.weight(1f))
            MetricTile("达标占比", "${summary.normalRate}%", Modifier.weight(1f))
        }
        Spacer(Modifier.height(14.dp))
        MonthCalendar(records = records)
        Spacer(Modifier.height(14.dp))
        summary.latestRecord?.let { record ->
            RecentRecordRow(record = record, onClick = onOpenHistory)
        } ?: EmptyState()
    }
}

@Composable
private fun MonthCalendar(records: List<HealthRecord>) {
    val daysWithRecords = remember(records) { records.mapNotNull { parseRecordDateTime(it.dateTime)?.toLocalDate() }.toSet() }
    val today = LocalDate.now()
    val days = (1..today.lengthOfMonth()).map { today.withDayOfMonth(it) }
    LazyVerticalGrid(
        columns = GridCells.Fixed(7),
        modifier = Modifier.height(178.dp),
        userScrollEnabled = false,
        verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(days) { day ->
            val hasRecord = day in daysWithRecords
            Box(
                modifier = Modifier
                    .aspectRatio(1f)
                    .clip(CircleShape)
                    .background(
                        when {
                            day == today -> Sunstone.Primary
                            hasRecord -> Sunstone.SurfaceAmber
                            else -> Sunstone.SurfaceLow
                        },
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = day.dayOfMonth.toString(),
                    color = if (day == today) Color.White else if (hasRecord) Sunstone.Primary else Sunstone.InkSoft,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
    }
}

@Composable
private fun RecommendationsCard(records: List<HealthRecord>, onAddRecord: () -> Unit) {
    val latest = latestRecord(records)
    val title = stringResource(R.string.recommendations)
    GlassCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                SectionLabel(title)
                Text(stringResource(R.string.ai_insight), color = Sunstone.Ink, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            }
            GlassPill(text = if (latest == null) "待记录" else statusLabel(latest))
        }
        Spacer(Modifier.height(12.dp))
        Text(
            text = localRecommendation(records),
            color = Sunstone.InkSoft,
            lineHeight = 22.sp,
        )
        Spacer(Modifier.height(16.dp))
        PrimaryButton(
            text = if (records.isEmpty()) stringResource(R.string.new_measurement) else "刷新本地建议",
            onClick = onAddRecord,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun FamilyShareCard(memberCount: Int) {
    GlassCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(stringResource(R.string.family_share), color = Sunstone.Ink, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text(
                    text = "$memberCount ${stringResource(R.string.family_access)}",
                    color = Sunstone.InkSoft,
                    modifier = Modifier.padding(top = 4.dp),
                )
            }
            Box(
                Modifier
                    .size(58.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Sunstone.SurfaceLow),
                contentAlignment = Alignment.Center,
            ) {
                Text("QR", color = Sunstone.Primary, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun VitalSlider(
    label: String,
    unit: String,
    value: Int,
    min: Int,
    max: Int,
    onValueChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    GlassCard(modifier = modifier, radius = 20, contentPadding = 10) {
        Text(label.uppercase(Locale.getDefault()), color = Sunstone.InkSoft, fontSize = 10.sp, fontWeight = FontWeight.Bold)
        Text(value.toString(), color = Sunstone.Primary, fontSize = 28.sp, fontWeight = FontWeight.Bold)
        Text(unit, color = Sunstone.InkSoft, fontSize = 10.sp)
        Slider(
            value = value.toFloat(),
            onValueChange = { onValueChange(it.roundToInt()) },
            valueRange = min.toFloat()..max.toFloat(),
        )
    }
}

@Composable
private fun ChoiceGroup(
    options: List<Pair<String, String>>,
    selected: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(modifier = modifier, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        options.forEach { (value, label) ->
            val isSelected = selected == value
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(18.dp))
                    .background(if (isSelected) Sunstone.SurfaceAmber else Sunstone.SurfaceLow)
                    .clickable { onSelect(value) }
                    .padding(vertical = 13.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(label, color = if (isSelected) Sunstone.Primary else Sunstone.InkSoft, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun HistoryDialog(records: List<HealthRecord>, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.confirm), color = Sunstone.Primary) }
        },
        title = { Text(stringResource(R.string.history), fontWeight = FontWeight.Bold) },
        text = {
            LazyColumn(modifier = Modifier.heightIn(max = 420.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (records.isEmpty()) {
                    item { EmptyState() }
                } else {
                    items(records.sortedByDescending { it.dateTime }) { record ->
                        RecentRecordRow(record = record, onClick = {})
                    }
                }
            }
        },
        containerColor = Sunstone.Surface,
        shape = RoundedCornerShape(30.dp),
    )
}

@Composable
private fun AddFamilyMemberDialog(onDismiss: () -> Unit, onConfirm: (FamilyMember) -> Unit) {
    var name by rememberSaveable { mutableStateOf("") }
    var relation by rememberSaveable { mutableStateOf("家人") }
    var age by rememberSaveable { mutableStateOf("56") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.add_family_title), fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text(stringResource(R.string.full_name)) })
                OutlinedTextField(value = relation, onValueChange = { relation = it }, label = { Text(stringResource(R.string.relation)) })
                OutlinedTextField(value = age, onValueChange = { age = it.filter(Char::isDigit) }, label = { Text(stringResource(R.string.age)) })
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (name.isNotBlank()) {
                        onConfirm(
                            FamilyMember(
                                id = "member-${System.currentTimeMillis()}",
                                name = name.trim(),
                                nickname = name.trim(),
                                role = "member",
                                relation = relation.trim(),
                                age = age.toIntOrNull() ?: 56,
                            ),
                        )
                    }
                },
            ) {
                Text(stringResource(R.string.confirm), color = Sunstone.Primary)
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) } },
        containerColor = Sunstone.Surface,
        shape = RoundedCornerShape(30.dp),
    )
}

@Composable
private fun GlassCard(
    modifier: Modifier = Modifier,
    radius: Int = 32,
    contentPadding: Int = 18,
    content: @Composable () -> Unit,
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(radius.dp),
        colors = CardDefaults.cardColors(containerColor = Sunstone.Surface.copy(alpha = 0.96f)),
        border = BorderStroke(1.dp, Sunstone.Outline.copy(alpha = 0.28f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
    ) {
        Box(Modifier.padding(contentPadding.dp)) {
            content()
        }
    }
}

@Composable
private fun PrimaryButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, danger: Boolean = false) {
    val brush = if (danger) {
        Brush.linearGradient(listOf(Sunstone.Danger, Color(0xFFEF4444)))
    } else {
        Brush.linearGradient(listOf(Sunstone.Primary, Sunstone.Glow))
    }
    Box(
        modifier = modifier
            .height(56.dp)
            .clip(RoundedCornerShape(999.dp))
            .background(brush)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
    }
}

@Composable
private fun GlassPill(text: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(999.dp))
            .background(Sunstone.SurfaceAmber)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, color = Sunstone.Primary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text.uppercase(Locale.getDefault()),
        color = Sunstone.InkSoft,
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 1.4.sp,
    )
}

@Composable
private fun SectionHeader(title: String, trailing: String = "") {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(title, color = Sunstone.Ink, fontWeight = FontWeight.Bold, fontSize = 18.sp, modifier = Modifier.weight(1f))
        if (trailing.isNotBlank()) {
            GlassPill(text = trailing)
        }
    }
}

@Composable
private fun MetricTile(label: String, value: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(22.dp))
            .background(Sunstone.SurfaceLow)
            .padding(14.dp),
    ) {
        Column {
            Text(label, color = Sunstone.InkSoft, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            Text(value, color = Sunstone.Primary, fontWeight = FontWeight.Bold, fontSize = 22.sp)
        }
    }
}

@Composable
private fun RecentRecordRow(record: HealthRecord, onClick: () -> Unit) {
    val statusColor = when (resolveBloodPressureStatus(record.sys, record.dia)) {
        "high" -> Sunstone.Danger
        "elevated" -> Color(0xFFB45309)
        else -> Sunstone.Success
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(Sunstone.SurfaceLow)
            .clickable(onClick = onClick)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(record.dateTime, color = Sunstone.InkSoft, fontSize = 12.sp)
            Text("${record.sys}/${record.dia}", color = Sunstone.Ink, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        }
        Column(horizontalAlignment = Alignment.End) {
            Text("${record.pulse} ${stringResource(R.string.unit_bpm)}", color = Sunstone.InkSoft, fontSize = 12.sp)
            Text(statusLabel(record), color = statusColor, fontWeight = FontWeight.Bold, fontSize = 12.sp)
        }
    }
}

@Composable
private fun FamilyMemberCard(member: FamilyMember) {
    GlassCard(modifier = Modifier.width(154.dp), radius = 28) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(Sunstone.SurfaceAmber),
                contentAlignment = Alignment.Center,
            ) {
                Text(member.name.take(1), color = Sunstone.Primary, fontSize = 28.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(10.dp))
            Text(member.name, color = Sunstone.Ink, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text("${member.relation.ifBlank { "Family" }} · ${member.age}岁", color = Sunstone.InkSoft, fontSize = 12.sp)
        }
    }
}

@Composable
private fun SettingsRow(title: String, body: String, action: String, onClick: (() -> Unit)? = null) {
    GlassCard(modifier = Modifier.clickable(enabled = onClick != null) { onClick?.invoke() }) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(title, color = Sunstone.Ink, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                Text(body, color = Sunstone.InkSoft, fontSize = 13.sp, modifier = Modifier.padding(top = 4.dp))
            }
            GlassPill(text = action)
        }
    }
}

@Composable
private fun StatusBadge(record: HealthRecord?) {
    val text = record?.let { statusLabel(it) } ?: stringResource(R.string.no_data)
    val color = record?.let {
        when (resolveBloodPressureStatus(it.sys, it.dia)) {
            "high" -> Sunstone.Danger
            "elevated" -> Color(0xFFB45309)
            else -> Sunstone.Success
        }
    } ?: Sunstone.InkSoft
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .background(color.copy(alpha = 0.12f))
            .padding(horizontal = 14.dp, vertical = 8.dp),
    ) {
        Text(text, color = color, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun EmptyState() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(Sunstone.SurfaceLow)
            .padding(24.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(stringResource(R.string.no_data), color = Sunstone.InkSoft)
    }
}

@Composable
private fun currentGreeting(): String {
    val hour = remember { LocalTime.now().hour }
    return when {
        hour < 12 -> stringResource(R.string.good_morning)
        hour < 18 -> stringResource(R.string.good_afternoon)
        else -> stringResource(R.string.good_evening)
    }
}

@Composable
private fun statusLabel(record: HealthRecord): String = when (resolveBloodPressureStatus(record.sys, record.dia)) {
    "high" -> stringResource(R.string.high)
    "elevated" -> stringResource(R.string.elevated)
    else -> stringResource(R.string.normal)
}

private fun aggregateDaily(records: List<HealthRecord>): List<BpPoint> {
    if (records.isEmpty()) return emptyList()
    val dayLabels = listOf("日", "一", "二", "三", "四", "五", "六")
    return records
        .groupBy { it.dateTime.substringBefore(" ") }
        .toSortedMap()
        .entries
        .toList()
        .takeLast(7)
        .map { (dateStamp, group) ->
            val date = runCatching { LocalDate.parse(dateStamp) }.getOrNull()
            BpPoint(
                label = date?.let { dayLabels[it.dayOfWeek.value % 7] } ?: dateStamp,
                subLabel = date?.dayOfMonth?.toString() ?: "",
                sys = (group.sumOf { it.sys }.toDouble() / group.size).roundToInt(),
                dia = (group.sumOf { it.dia }.toDouble() / group.size).roundToInt(),
            )
        }
}

private fun buildPeriodSummary(records: List<HealthRecord>, period: String): PeriodSummary {
    val now = LocalDate.now()
    val filtered = records.filter { record ->
        val date = parseRecordDateTime(record.dateTime)?.toLocalDate() ?: return@filter false
        when (period) {
            "weekly" -> !date.isBefore(now.minusDays(6)) && !date.isAfter(now)
            "monthly" -> date.year == now.year && date.month == now.month
            else -> date.year == now.year
        }
    }.sortedByDescending { parseRecordDateTime(it.dateTime) }

    val activeDays = filtered.mapNotNull { parseRecordDateTime(it.dateTime)?.toLocalDate() }.toSet()
    val normalCount = filtered.count { resolveBloodPressureStatus(it.sys, it.dia) == "normal" }

    return PeriodSummary(
        totalEntries = filtered.size,
        activeDays = activeDays.size,
        longestStreak = longestStreak(activeDays),
        averageSys = filtered.takeIf { it.isNotEmpty() }?.let { it.sumOf { record -> record.sys } / it.size } ?: 0,
        averageDia = filtered.takeIf { it.isNotEmpty() }?.let { it.sumOf { record -> record.dia } / it.size } ?: 0,
        averagePulse = filtered.takeIf { it.isNotEmpty() }?.let { it.sumOf { record -> record.pulse } / it.size } ?: 0,
        maxSys = filtered.maxOfOrNull { it.sys } ?: 0,
        normalRate = if (filtered.isEmpty()) 0 else ((normalCount.toDouble() / filtered.size) * 100).roundToInt(),
        latestRecord = filtered.firstOrNull(),
    )
}

private fun longestStreak(days: Set<LocalDate>): Int {
    if (days.isEmpty()) return 0
    val sorted = days.sorted()
    var best = 1
    var current = 1
    for (index in 1 until sorted.size) {
        current = if (sorted[index - 1].plusDays(1) == sorted[index]) current + 1 else 1
        best = maxOf(best, current)
    }
    return best
}

private fun latestRecord(records: List<HealthRecord>) = records.maxByOrNull {
    parseRecordDateTime(it.dateTime) ?: LocalDateTime.MIN
}

private fun resolveBloodPressureStatus(sys: Int, dia: Int): String = when {
    sys > 140 || dia > 90 -> "high"
    sys > 120 || dia > 80 -> "elevated"
    else -> "normal"
}

private fun localRecommendation(records: List<HealthRecord>): String {
    val latest = latestRecord(records) ?: return "请先添加一条血压记录，随后这里会生成与原应用一致的今日建议入口。"
    return when (resolveBloodPressureStatus(latest.sys, latest.dia)) {
        "high" -> "最近一次血压偏高。建议今天减少钠盐摄入，保持安静休息，并在固定时间复测；如持续偏高，请联系医生。"
        "elevated" -> "最近一次读数轻度偏高。建议保持清淡饮食、补充水分、避免剧烈情绪波动，并观察一周趋势。"
        else -> "整体平稳。继续保持规律作息、适度运动和固定时段测量，帮助家人更容易看见长期趋势。"
    }
}

private fun recommendationHeadline(records: List<HealthRecord>): String {
    val latest = latestRecord(records) ?: return "今天您的体征看起来很稳定。"
    return when (resolveBloodPressureStatus(latest.sys, latest.dia)) {
        "high" -> "最近一次读数偏高，请留意复测与休息。"
        "elevated" -> "近期血压略有波动，建议继续观察趋势。"
        else -> "今天您的体征看起来很稳定。"
    }
}

private fun normalizeRecordDateTime(value: String): String {
    val candidate = value.trim()
    if (candidate.isBlank()) return LocalDateTime.now().format(DateTimeFormat)
    return if (Regex("""\d{4}-\d{2}-\d{2}""").matches(candidate)) {
        "$candidate 00:00"
    } else {
        candidate
    }
}

private fun parseRecordDateTime(value: String): LocalDateTime? {
    val normalized = normalizeRecordDateTime(value).replace("T", " ")
    return runCatching { LocalDateTime.parse(normalized.take(16), DateTimeFormat) }.getOrNull()
}
