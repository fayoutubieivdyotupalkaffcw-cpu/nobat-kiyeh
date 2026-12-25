package ir.nobatkiyeh.app

import android.Manifest
import android.app.Activity
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.StartOffset
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.BusinessCenter
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.produceState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.core.app.NotificationManagerCompat
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import java.text.NumberFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay

private data class BusinessCategory(val fa: String, val en: String, val icon: ImageVector, val color: Color)

private val businessCategories = listOf(
    BusinessCategory("پزشک عمومی و متخصص", "General & specialist doctors", Icons.Default.MedicalServices, Color(0xFF167D8D)),
    BusinessCategory("دندان‌پزشکی", "Dental clinic", Icons.Default.MedicalServices, Color(0xFF167D8D)),
    BusinessCategory("کلینیک و آزمایشگاه", "Clinic & laboratory", Icons.Default.MedicalServices, Color(0xFF167D8D)),
    BusinessCategory("فیزیوتراپی", "Physiotherapy", Icons.Default.FitnessCenter, Color(0xFF398575)),
    BusinessCategory("روان‌شناسی و مشاوره", "Psychology & counseling", Icons.Default.BusinessCenter, Color(0xFF5472A3)),
    BusinessCategory("دام‌پزشکی", "Veterinary", Icons.Default.Pets, Color(0xFF63904E)),
    BusinessCategory("آرایشگاه زنانه", "Women's hair salon", Icons.Default.ContentCut, Color(0xFFA45278)),
    BusinessCategory("آرایشگاه مردانه و پیرایش", "Barbershop", Icons.Default.ContentCut, Color(0xFF725778)),
    BusinessCategory("ناخن و زیبایی", "Nail & beauty studio", Icons.Default.ContentCut, Color(0xFFA45278)),
    BusinessCategory("مژه و ابرو", "Lash & brow", Icons.Default.ContentCut, Color(0xFFA45278)),
    BusinessCategory("ماساژ و اسپا", "Massage & spa", Icons.Default.FitnessCenter, Color(0xFF398575)),
    BusinessCategory("پوست و لیزر", "Skin & laser clinic", Icons.Default.MedicalServices, Color(0xFF167D8D)),
    BusinessCategory("تعمیرگاه خودرو و مکانیکی", "Auto repair & mechanic", Icons.Default.Build, Color(0xFFBC712F)),
    BusinessCategory("برق خودرو و صافکاری", "Auto electrical & bodywork", Icons.Default.Build, Color(0xFFBC712F)),
    BusinessCategory("تعویض روغن و لاستیک", "Oil & tire service", Icons.Default.Build, Color(0xFFBC712F)),
    BusinessCategory("تعمیر موتورسیکلت", "Motorcycle repair", Icons.Default.Build, Color(0xFFBC712F)),
    BusinessCategory("تعمیر لوازم خانگی", "Appliance repair", Icons.Default.Build, Color(0xFFBC712F)),
    BusinessCategory("وکیل و خدمات حقوقی", "Lawyer & legal services", Icons.Default.BusinessCenter, Color(0xFF586987)),
    BusinessCategory("مشاورهٔ کسب‌وکار، مالی و مالیاتی", "Business, finance & tax consulting", Icons.Default.BusinessCenter, Color(0xFF586987)),
    BusinessCategory("املاک و مهاجرت", "Real estate & immigration", Icons.Default.BusinessCenter, Color(0xFF586987)),
    BusinessCategory("خدمات اداری", "Administrative services", Icons.Default.BusinessCenter, Color(0xFF586987)),
    BusinessCategory("آموزشگاه زبان و موسیقی", "Language & music school", Icons.Default.School, Color(0xFF5672A5)),
    BusinessCategory("معلم خصوصی و رانندگی", "Tutoring & driving school", Icons.Default.School, Color(0xFF5672A5)),
    BusinessCategory("باشگاه و مربی ورزشی", "Gym & sports coaching", Icons.Default.FitnessCenter, Color(0xFF398575)),
    BusinessCategory("عکاسی، فیلم‌برداری و استودیو", "Photography, video & studio", Icons.Default.CameraAlt, Color(0xFF7763A8)),
    BusinessCategory("مراسم و خدمات رویداد", "Event services", Icons.Default.CameraAlt, Color(0xFF7763A8)),
    BusinessCategory("خیاطی", "Tailoring", Icons.Default.ContentCut, Color(0xFF9B7056)),
    BusinessCategory("تعمیر موبایل و کامپیوتر", "Phone & computer repair", Icons.Default.Build, Color(0xFFBC712F)),
    BusinessCategory("چاپ و خدمات چاپ", "Printing services", Icons.Default.BusinessCenter, Color(0xFF586987)),
    BusinessCategory("نظافت و قالی‌شویی", "Cleaning & carpet care", Icons.Default.Home, Color(0xFF398575)),
    BusinessCategory("خدمات مشتریان", "Customer service", Icons.Default.PersonAdd, Color(0xFF586987)),
    BusinessCategory("سایر کسب‌وکارها", "Other business", Icons.Default.BusinessCenter, Color(0xFF6750A4))
)

private fun categoryFor(value: String?): BusinessCategory? =
    businessCategories.firstOrNull { it.fa == value || it.en == value }

class MainActivity : ComponentActivity() {
    private var notificationsAllowed by mutableStateOf(false)
    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        notificationsAllowed = granted && NotificationManagerCompat.from(this).areNotificationsEnabled()
        if (notificationsAllowed) QueueNotificationService.start(this)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        refreshNotificationPermission()
        val repository = NobatRepository(NobatDatabase.get(this))
        lifecycleScope.launch {
            repository.initialize()
            if (notificationsAllowed) QueueNotificationService.start(this@MainActivity)
            else requestQueueNotificationPermission()
        }
        setContent {
            NobatApp(
                repository,
                notificationsAllowed,
                onEnableNotifications = ::requestQueueNotificationPermission,
                onOpenNotificationSettings = ::openNotificationSettings
            )
        }
    }

    override fun onResume() {
        super.onResume()
        refreshNotificationPermission()
    }

    private fun refreshNotificationPermission() {
        notificationsAllowed = (Build.VERSION.SDK_INT < 33 ||
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED) &&
            NotificationManagerCompat.from(this).areNotificationsEnabled()
    }

    private fun requestQueueNotificationPermission() {
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else if (NotificationManagerCompat.from(this).areNotificationsEnabled()) {
            notificationsAllowed = true
            QueueNotificationService.start(this)
        } else {
            openNotificationSettings()
        }
    }

    private fun openNotificationSettings() {
        startActivity(
            android.content.Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                .putExtra(Settings.EXTRA_APP_PACKAGE, packageName)
        )
    }
}

private val ink = Color(0xFF24304F)
private val accent = Color(0xFF24304F)
private val gold = Color(0xFFC39A50)
private val parchment = Color(0xFFF7F4EC)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun NobatApp(
    repository: NobatRepository,
    notificationsAllowed: Boolean,
    onEnableNotifications: () -> Unit,
    onOpenNotificationSettings: () -> Unit
) {
    val dao = repository.dao
    val business by dao.observeBusiness().collectAsStateWithLifecycle(initialValue = null)
    val queue by dao.observeQueue().collectAsStateWithLifecycle(initialValue = emptyList())
    val customers by dao.observeCustomers().collectAsStateWithLifecycle(initialValue = emptyList())
    val services by dao.observeServices().collectAsStateWithLifecycle(initialValue = emptyList())
    val providers by dao.observeProviders().collectAsStateWithLifecycle(initialValue = emptyList())
    val ledger by dao.observeLedger().collectAsStateWithLifecycle(initialValue = emptyList())
    var tab by remember { mutableIntStateOf(0) }
    var selectedProviderIndex by remember { mutableIntStateOf(0) }
    val scope = rememberCoroutineScope()
    val snackbar = remember { SnackbarHostState() }
    val fa = business?.language != "en"
    var pendingRestore by remember { mutableStateOf<Uri?>(null) }
    val selectedProvider = providers.getOrNull(selectedProviderIndex - 1)
    val providerFilter = selectedProvider?.id
    val filteredQueue by remember(providerFilter) { dao.observeQueue(providerFilter) }
        .collectAsStateWithLifecycle(initialValue = emptyList())
    val context = LocalContext.current
    val backupLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/octet-stream")) { uri ->
        if (uri != null) scope.launch {
            runCatching { repository.backupTo(context, uri) }
                .onSuccess { snackbar.showSnackbar(if (fa) "نسخهٔ پشتیبان ذخیره شد" else "Backup saved") }
                .onFailure { snackbar.showSnackbar(it.message ?: if (fa) "پشتیبان‌گیری ناموفق بود" else "Backup failed") }
        }
    }
    val restoreLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        pendingRestore = uri
    }

    MaterialTheme(
        colorScheme = MaterialTheme.colorScheme.copy(
            primary = accent,
            onPrimary = Color.White,
            secondary = gold,
            onSecondary = ink,
            background = parchment,
            onBackground = ink,
            surface = Color(0xFFFFFEFA),
            onSurface = ink
        )
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides if (fa) LayoutDirection.Rtl else LayoutDirection.Ltr) {
        Scaffold(
            topBar = {
                TopAppBar(title = {
                    Column {
                        Text(if (fa) "نوبت کیه؟" else "Who's next?", fontWeight = FontWeight.Bold)
                        Text(if (fa) "مدیریت هوشمند نوبت‌ها" else "Smart Appointment Management", style = MaterialTheme.typography.labelMedium)
                    }
                })
            },
            snackbarHost = { SnackbarHost(snackbar) },
            bottomBar = {
                NavigationBar {
                    val labels = if (fa) listOf("صف نوبت‌ها", "ثبت مشتری", "حساب‌وکتاب", "تنظیمات")
                    else listOf("Queue", "Customers", "Finances", "Settings")
                    val icons = listOf(Icons.Default.Home, Icons.Default.PersonAdd, Icons.Default.AttachMoney, Icons.Default.Settings)
                    labels.forEachIndexed { index, label ->
                        NavigationBarItem(
                            selected = tab == index,
                            onClick = { tab = index },
                            icon = { Icon(icons[index], contentDescription = label) },
                            label = { Text(label, maxLines = 1, fontSize = 10.sp) }
                        )
                    }
                }
            }
        ) { padding ->
            when (tab) {
                0 -> QueueScreen(
                    filteredQueue, customers, business, providers, selectedProvider, fa, Modifier.padding(padding),
                    onProviderChange = { selectedProviderIndex = it },
                    onStart = { launchAction(scope, snackbar) { repository.startNext(providerFilter) } },
                    onFinish = { launchAction(scope, snackbar) { repository.finishCurrent(providerFilter) } },
                    onSkip = { launchAction(scope, snackbar) { repository.skipCurrent(providerFilter) } },
                    onTimer = { id, enabled, running -> launchAction(scope, snackbar) { repository.setAppointmentTimer(id, enabled, running) } },
                    onTimerReset = { id -> launchAction(scope, snackbar) { repository.resetAppointmentTimer(id) } },
                    onRemove = { id -> launchAction(scope, snackbar) { repository.removeFromQueue(id) } }
                )
                1 -> CustomersScreen(
                    customers, services, providers, business?.currency ?: "تومان", fa, Modifier.padding(padding),
                    onAdd = { name, phone, service, price, duration, appointmentAt, notes, employee, isScheduled ->
                        launchAction(scope, snackbar) {
                            repository.addCustomer(name, phone, service, price, duration, appointmentAt, notes, employee, isScheduled)
                            repository.startNext(employee)
                        }
                    },
                    onEdit = { id, name, phone, service, price, duration, appointmentAt, notes, employee, isScheduled ->
                        launchAction(scope, snackbar) {
                            repository.updateCustomer(id, name, phone, service, price, duration, appointmentAt, notes, employee, isScheduled)
                        }
                    },
                    onRemove = { id -> launchAction(scope, snackbar) { repository.removeFromQueue(id) } },
                    onReturn = { id -> launchAction(scope, snackbar) { repository.returnToQueue(id) } },
                    onDeleteCustomer = { id -> launchAction(scope, snackbar) { repository.deleteCancelledCustomer(id) } },
                    onMove = { id, direction -> launchAction(scope, snackbar) { repository.moveCustomer(id, direction) } }
                )
                2 -> FinanceScreen(ledger, customers, business?.currency ?: "تومان", fa, Modifier.padding(padding),
                    onAddEntry = { kind, desc, amount, category ->
                        launchAction(scope, snackbar) { repository.addLedgerEntry(kind, desc, amount, category) }
                    },
                    onEditEntry = { id, kind, desc, amount, category, at ->
                        launchAction(scope, snackbar) { repository.updateManualLedgerEntry(id, kind, desc, amount, category, at) }
                    },
                    onDeleteEntry = { id -> launchAction(scope, snackbar) { repository.deleteManualLedgerEntry(id) } })
                else -> SettingsScreen(
                    business, services, providers, fa, Modifier.padding(padding),
                    onSave = { settings ->
                        launchAction(scope, snackbar) { repository.saveBusinessSettings(settings) }
                    },
                    onAddService = { name, amount, duration ->
                        launchAction(scope, snackbar) { repository.addService(name, amount, duration) }
                    },
                    onEditService = { id, name, price, duration, description, active ->
                        launchAction(scope, snackbar) { repository.updateService(id, name, price, duration, description, active) }
                    },
                    onDeactivateService = { id -> launchAction(scope, snackbar) { repository.deactivateService(id) } },
                    onAddProvider = { name ->
                        launchAction(scope, snackbar) { dao.insertProvider(ProviderEntity(name = name.trim())) }
                    },
                    onDeactivateProvider = { id -> launchAction(scope, snackbar) { repository.setProviderActive(id, false) } },
                    onResetToday = { launchAction(scope, snackbar) { repository.resetTodayQueue() } },
                    onBackup = { backupLauncher.launch("nobat-kiyeh-backup.db") },
                    onRestore = { restoreLauncher.launch(arrayOf("application/octet-stream", "application/x-sqlite3", "*/*")) },
                    notificationsAllowed = notificationsAllowed,
                    onEnableNotifications = onEnableNotifications,
                    onOpenNotificationSettings = onOpenNotificationSettings
                )
            }
        }
        pendingRestore?.let { uri ->
            AlertDialog(
                onDismissRequest = { pendingRestore = null },
                title = { Text(if (fa) "جایگزینی اطلاعات؟" else "Replace local data?") },
                text = { Text(if (fa) "بازیابی، اطلاعات فعلی این برنامه را با محتوای فایل پشتیبان جایگزین می‌کند." else "Restoring replaces this app's current local data with the selected backup.") },
                confirmButton = {
                    TextButton(onClick = {
                        pendingRestore = null
                        scope.launch {
                            runCatching { repository.restoreFrom(context, uri) }
                                .onSuccess { snackbar.showSnackbar(if (fa) "بازیابی انجام شد؛ برنامه دوباره باز می‌شود" else "Restore complete; restarting app") }
                                .onFailure { snackbar.showSnackbar(it.message ?: if (fa) "بازیابی ناموفق بود" else "Restore failed") }
                            (context as? Activity)?.recreate()
                        }
                    }) { Text(if (fa) "بازیابی و جایگزینی" else "Restore and replace") }
                },
                dismissButton = { TextButton(onClick = { pendingRestore = null }) { Text(if (fa) "انصراف" else "Cancel") } }
            )
        }
    }
}
}

private fun launchAction(
    scope: kotlinx.coroutines.CoroutineScope,
    snackbar: SnackbarHostState,
    action: suspend () -> Unit
) {
    scope.launch {
        try {
            action()
            snackbar.showSnackbar("انجام شد")
        } catch (error: IllegalArgumentException) {
            snackbar.showSnackbar(error.message ?: "اطلاعات واردشده معتبر نیست")
        } catch (error: Exception) {
            snackbar.showSnackbar("ذخیره انجام نشد: ${error.localizedMessage ?: "خطای نامشخص"}")
        }
    }
}

@Composable
private fun BusinessIdentityHeader(name: String?, category: String?, fa: Boolean) {
    val profile = categoryFor(category)
    val color = profile?.color ?: accent
    Card(
        Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
    ) {
        Row(
            Modifier.background(Brush.horizontalGradient(listOf(color.copy(alpha = .94f), color.copy(alpha = .72f))))
                .padding(horizontal = 16.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(profile?.icon ?: Icons.Default.Home, contentDescription = if (fa) "هویت کسب‌وکار" else "Business identity", tint = Color.White, modifier = Modifier.size(42.dp))
            Column(Modifier.padding(start = 12.dp)) {
                Text(name?.takeIf { it.isNotBlank() } ?: if (fa) "کسب‌وکار شما" else "Your business", color = Color.White, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleLarge)
                Text(
                    profile?.let { if (fa) it.fa else it.en } ?: if (fa) "هر مشتری، یک شماره؛ هر نوبت، یک نظم." else "Every customer numbered. Every appointment in order.",
                    color = Color.White.copy(alpha = .92f),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}

@Composable
private fun CategoryPicker(value: String, fa: Boolean, onSelect: (String) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    var custom by remember(value) { mutableStateOf(value !in businessCategories.map { it.fa } && value !in businessCategories.map { it.en }) }
    Column {
        Box {
            OutlinedButton(onClick = { expanded = true }, modifier = Modifier.fillMaxWidth()) {
                val category = categoryFor(value)
                Icon(category?.icon ?: Icons.Default.BusinessCenter, contentDescription = null, tint = category?.color ?: accent)
                Spacer(Modifier.width(8.dp))
                Text(category?.let { if (fa) it.fa else it.en } ?: if (value.isBlank()) if (fa) "انتخاب نوع کسب‌وکار" else "Choose business type" else value)
            }
            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                businessCategories.forEach { category ->
                    DropdownMenuItem(
                        text = { Text(if (fa) category.fa else category.en) },
                        leadingIcon = { Icon(category.icon, null, tint = category.color) },
                        onClick = {
                            custom = category.fa == "سایر کسب‌وکارها"
                            onSelect(if (custom) "" else if (fa) category.fa else category.en)
                            expanded = false
                        }
                    )
                }
            }
        }
        if (custom) {
            OutlinedTextField(
                value = if (value in businessCategories.map { it.fa } || value in businessCategories.map { it.en }) "" else value,
                onValueChange = onSelect,
                label = { Text(if (fa) "نام کسب‌وکار دیگر" else "Other business type") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
        }
    }
}

@Composable
private fun QueueScreen(
    queue: List<CustomerEntity>,
    customers: List<CustomerEntity>,
    business: BusinessEntity?,
    providers: List<ProviderEntity>,
    selectedProvider: ProviderEntity?,
    fa: Boolean,
    modifier: Modifier,
    onProviderChange: (Int) -> Unit,
    onStart: () -> Unit,
    onFinish: () -> Unit,
    onSkip: () -> Unit,
    onTimer: (Long, Boolean, Boolean) -> Unit,
    onTimerReset: (Long) -> Unit,
    onRemove: (Long) -> Unit
) {
    val current = queue.firstOrNull { it.status == "SERVING" }
    val now by produceState(System.currentTimeMillis()) {
        while (true) {
            delay(15_000)
            value = System.currentTimeMillis()
        }
    }
    val waiting = queue.filter { it.status == "WAITING" }
    val nextReady = waiting.firstOrNull { !it.isScheduled || it.appointmentAt <= now }
    val next = nextReady ?: waiting.firstOrNull()
    val canStart = current == null && next != null && (!next.isScheduled || next.appointmentAt <= now)
    Column(modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        Spacer(Modifier.height(8.dp))
        BusinessIdentityHeader(business?.name, business?.category, fa)
        if (providers.isNotEmpty()) ProviderPicker(providers, selectedProvider, fa, onProviderChange)
        Spacer(Modifier.height(12.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            SummaryPill(if (fa) "در صف" else "Waiting", queue.count { it.status == "WAITING" }.toString(), Modifier.weight(1f))
            SummaryPill(if (fa) "تکمیل امروز" else "Completed today", customers.count { it.status == "COMPLETED" && isToday(it.completedAt ?: 0L) }.toString(), Modifier.weight(1f))
        }
        Spacer(Modifier.height(12.dp))
        QueueHighlight(if (fa) "مشتری فعلی" else "Now serving", current, Color(0xFFE4F2E9), if (fa) "—" else "—", fa)
        Spacer(Modifier.height(8.dp))
        QueueHighlight(if (fa) "نفر بعد" else "Up next", next, Color(0xFFFFE8E8), if (fa) "—" else "—", fa)
        if (current != null) AppointmentTimer(current, fa, onTimer, onTimerReset)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = onStart, enabled = canStart, modifier = Modifier.weight(1f)) {
                Text(if (fa) "شروع خدمت" else "Start")
            }
            Button(onClick = onFinish, enabled = current != null, modifier = Modifier.weight(1f)) {
                Icon(Icons.Default.Check, null); Spacer(Modifier.width(4.dp)); Text(if (fa) "پایان خدمت" else "Finish")
            }
            OutlinedButton(onClick = onSkip, enabled = current != null) {
                Icon(Icons.Default.SkipNext, if (fa) "رد" else "Skip")
            }
        }
        Spacer(Modifier.height(4.dp))
        Text(if (fa) "صف تصویری" else "Visual queue", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        val nextId = next?.id
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            itemsIndexed(queue, key = { _, customer -> customer.id }) { index, customer ->
                CustomerAvatar(
                    customer.displayNumber, customer.name, avatarIndex(customer.displayNumber, business?.characterTheme ?: "mixed"),
                    enabled = business?.animationsEnabled != false,
                    theme = business?.characterTheme ?: "people",
                    status = customer.status,
                    isNext = customer.id == nextId,
                    fa = fa
                )
            }
        }
        Spacer(Modifier.height(4.dp))
        Text(if (fa) "افراد منتظر" else "Waiting list", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        if (providers.isNotEmpty()) Text("${if (fa) "ارائه‌دهندگان خدمت" else "Providers"}: ${providers.joinToString { it.name }}", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
        if (queue.isEmpty()) {
            EmptyState(if (fa) "صف خالی است" else "The queue is empty", if (fa) "از بخش «ثبت مشتری» نفر بعدی را اضافه کنید." else "Add someone from Customers.")
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.weight(1f)) {
                items(queue.filter { it.status == "WAITING" }, key = { it.id }) { customer ->
                    Card(Modifier.fillMaxWidth()) {
                        Row(Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                            NumberBadge(customer.displayNumber, Color(0xFF8B8793), fa)
                            Column(Modifier.weight(1f).padding(horizontal = 10.dp)) {
                                Text(customer.name, fontWeight = FontWeight.SemiBold)
                                Text("${customer.serviceName.ifBlank { if (fa) "خدمت" else "Service" }} · ${formatMoney(customer.price, business?.currency ?: "تومان", fa)} · ${if (customer.isScheduled) if (fa) "رزرو" else "Booked" else if (fa) "حضوری" else "Walk-in"}", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                                Text("${simpleDate(customer.appointmentAt, fa)} · ${java.text.SimpleDateFormat("HH:mm", Locale.US).format(Date(customer.appointmentAt))}", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                            }
                            TextButton(onClick = { onRemove(customer.id) }) { Icon(Icons.Default.Delete, if (fa) "لغو" else "Cancel") }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProviderPicker(providers: List<ProviderEntity>, selected: ProviderEntity?, fa: Boolean, onSelect: (Int) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        OutlinedButton(onClick = { expanded = true }, modifier = Modifier.fillMaxWidth()) {
            Text("${if (fa) "صف" else "Queue"}: ${selected?.name ?: if (fa) "مشترک" else "Shared"}")
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            DropdownMenuItem(text = { Text(if (fa) "صف مشترک (بدون انتخاب کارمند)" else "Shared queue (no employee)") }, onClick = { onSelect(0); expanded = false })
            providers.forEachIndexed { index, provider ->
                DropdownMenuItem(text = { Text(provider.name) }, onClick = { onSelect(index + 1); expanded = false })
            }
        }
    }
}

@Composable
private fun AppointmentTimer(
    customer: CustomerEntity,
    fa: Boolean,
    onTimer: (Long, Boolean, Boolean) -> Unit,
    onReset: (Long) -> Unit
) {
    val startedAt by rememberUpdatedState(customer.timerStartedAt)
    val duration by rememberUpdatedState(customer.timerRemainingMillis)
    val remaining by produceState(
        initialValue = timerRemaining(customer),
        key1 = customer.id,
        key2 = customer.timerStartedAt,
        key3 = customer.timerRemainingMillis
    ) {
        while (true) {
            value = timerRemaining(customer.copy(timerStartedAt = startedAt, timerRemainingMillis = duration))
            delay(1000)
        }
    }
    Card(Modifier.fillMaxWidth().padding(top = 8.dp), colors = CardDefaults.cardColors(containerColor = parchment)) {
        Row(Modifier.padding(horizontal = 12.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Timer, contentDescription = null, tint = gold)
            Spacer(Modifier.width(6.dp))
            Text(if (fa) "زمان خدمت: ${formatDuration(remaining)}" else "Service timer: ${formatDuration(remaining)}", fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
            if (!customer.timerEnabled) {
                TextButton(onClick = { onTimer(customer.id, true, true) }) { Text(if (fa) "فعال‌سازی" else "Enable") }
            } else {
                TextButton(onClick = { onTimer(customer.id, true, customer.timerStartedAt == null) }) {
                    Text(if (customer.timerStartedAt == null) if (fa) "ادامه" else "Resume" else if (fa) "مکث" else "Pause")
                }
                TextButton(onClick = { onReset(customer.id) }) { Text(if (fa) "بازنشانی" else "Reset") }
                TextButton(onClick = { onTimer(customer.id, false, false) }) { Text(if (fa) "توقف" else "Stop") }
            }
        }
    }
}

private fun timerRemaining(customer: CustomerEntity): Long {
    val started = customer.timerStartedAt ?: return customer.timerRemainingMillis.takeIf { it > 0 }
        ?: customer.durationMinutes * 60_000L
    return (customer.timerRemainingMillis - (System.currentTimeMillis() - started)).coerceAtLeast(0)
}

private fun formatDuration(millis: Long): String {
    val seconds = (millis / 1000).coerceAtLeast(0)
    return "%02d:%02d".format(seconds / 60, seconds % 60)
}

private fun avatarIndex(number: Int, theme: String): Int {
    val slot = (number - 1).mod(30)
    return when (theme) {
        "female" -> slot % 15
        "male" -> 15 + slot % 15
        else -> slot
    }
}

@Composable
private fun QueueHighlight(title: String, customer: CustomerEntity?, color: Color, empty: String, fa: Boolean) {
    Card(colors = CardDefaults.cardColors(containerColor = color), modifier = Modifier.fillMaxWidth()) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            if (customer != null) NumberBadge(customer.displayNumber, if (customer.status == "WAITING") Color(0xFFCA5252) else statusColor(customer.status), fa)
            Column(Modifier.weight(1f).padding(start = 10.dp)) {
                Text(title, style = MaterialTheme.typography.labelMedium, color = Color.DarkGray)
                Text(customer?.name ?: empty, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                if (customer != null) Text(customer.serviceName.ifBlank { "خدمت" }, style = MaterialTheme.typography.bodySmall)
            }
            if (customer == null) Text("—", fontSize = 24.sp, color = Color.Gray)
        }
    }
}

@Composable
private fun SummaryPill(title: String, value: String, modifier: Modifier = Modifier) {
    Card(modifier, colors = CardDefaults.cardColors(containerColor = Color(0xFFF3EAD5))) {
        Column(Modifier.fillMaxWidth().padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(title, style = MaterialTheme.typography.labelMedium, color = Color.Gray)
            Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = accent)
        }
    }
}

@Composable
private fun CustomerAvatar(number: Int, name: String, index: Int, enabled: Boolean, theme: String, status: String, isNext: Boolean, fa: Boolean) {
    val blink = if (enabled) {
        val transition = rememberInfiniteTransition(label = "blink-$index")
        val animatedBlink by transition.animateFloat(
            initialValue = 1f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = keyframes {
                    durationMillis = 2500 + (index * 197 % 1600)
                    0.12f at 95
                    1f at 190
                },
                initialStartOffset = StartOffset(index * 127 % 1900)
            ),
            label = "eye-blink-$index"
        )
        animatedBlink
    } else 1f
    val badgeColor = when (status) {
        "SERVING" -> Color(0xFF388556)
        "WAITING" -> if (isNext) Color(0xFFC94A4A) else Color(0xFF85838B)
        else -> accent
    }
    val character = customerCharacterLibrary[index.coerceIn(0, customerCharacterLibrary.lastIndex)]
    Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = Color(character.skin).copy(alpha = 0.18f))) {
        Column(Modifier.width(92.dp).padding(7.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            if (theme == "minimal" || theme == "neutral") {
                Spacer(Modifier.height(20.dp))
                NumberBadge(number, badgeColor, fa)
                Text(name, maxLines = 1, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.labelSmall)
                Spacer(Modifier.height(20.dp))
                return@Column
            }
            Canvas(Modifier.size(76.dp, 88.dp)) {
                val w = size.width
                val h = size.height
                val bob = if (enabled) (kotlin.math.sin(System.currentTimeMillis() / 700.0 + index) * 1.8).toFloat() else 0f
                val face = Color(character.skin)
                val hair = Color(character.hair)
                val shirt = Color(character.clothing)
                val male = character.gender == CharacterGender.MALE
                val shoulder = if (male) .72f else .60f
                val faceWidth = when (character.faceShape) {
                    0 -> .50f
                    1 -> .46f
                    2 -> .54f
                    else -> .48f
                }
                drawRoundRect(
                    shirt,
                    topLeft = Offset((1f - shoulder) / 2f * w, h * .65f + bob),
                    size = Size(w * shoulder, h * .34f),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(w * if (male) .13f else .2f)
                )
                drawRoundRect(face, topLeft = Offset(w * .45f, h * .55f + bob), size = Size(w * .1f, h * .18f))
                if (male) {
                    when (character.hairstyle) {
                        0 -> drawRoundRect(hair, Offset(w * .21f, h * .17f + bob), Size(w * .58f, h * .12f), androidx.compose.ui.geometry.CornerRadius(w * .13f))
                        1 -> {
                            drawRoundRect(hair, Offset(w * .20f, h * .15f + bob), Size(w * .60f, h * .15f), androidx.compose.ui.geometry.CornerRadius(w * .16f))
                            drawRoundRect(hair, Offset(w * .50f, h * .15f + bob), Size(w * .26f, h * .07f), androidx.compose.ui.geometry.CornerRadius(w * .08f))
                        }
                        2 -> for (curl in 0..4) drawCircle(hair, w * .09f, Offset(w * (.27f + curl * .115f), h * .22f + bob))
                        3 -> {
                            drawRoundRect(hair, Offset(w * .19f, h * .20f + bob), Size(w * .62f, h * .10f), androidx.compose.ui.geometry.CornerRadius(w * .07f))
                            drawRoundRect(hair, Offset(w * .20f, h * .27f + bob), Size(w * .08f, h * .19f), androidx.compose.ui.geometry.CornerRadius(w * .05f))
                            drawRoundRect(hair, Offset(w * .72f, h * .27f + bob), Size(w * .08f, h * .19f), androidx.compose.ui.geometry.CornerRadius(w * .05f))
                        }
                        else -> {
                            drawRoundRect(hair, Offset(w * .22f, h * .12f + bob), Size(w * .56f, h * .15f), androidx.compose.ui.geometry.CornerRadius(w * .19f))
                            drawRoundRect(hair, Offset(w * .18f, h * .24f + bob), Size(w * .10f, h * .31f), androidx.compose.ui.geometry.CornerRadius(w * .06f))
                            drawRoundRect(hair, Offset(w * .72f, h * .24f + bob), Size(w * .10f, h * .31f), androidx.compose.ui.geometry.CornerRadius(w * .06f))
                        }
                    }
                } else {
                    val hairstyle = when (character.hairstyle) {
                        0 -> w * .32f
                        1 -> w * .29f
                        2 -> w * .35f
                        3 -> w * .31f
                        else -> w * .33f
                    }
                    drawCircle(hair, radius = hairstyle, center = Offset(w * .5f, h * .32f + bob))
                    when (character.hairstyle) {
                        0 -> {
                            drawRoundRect(hair, Offset(w * .18f, h * .30f + bob), Size(w * .15f, h * .34f), androidx.compose.ui.geometry.CornerRadius(w * .07f))
                            drawRoundRect(hair, Offset(w * .67f, h * .30f + bob), Size(w * .15f, h * .34f), androidx.compose.ui.geometry.CornerRadius(w * .07f))
                        }
                        1 -> drawRoundRect(hair, Offset(w * .65f, h * .27f + bob), Size(w * .17f, h * .40f), androidx.compose.ui.geometry.CornerRadius(w * .07f))
                        2 -> {
                            drawCircle(hair, w * .13f, Offset(w * .27f, h * .16f + bob))
                            drawCircle(hair, w * .13f, Offset(w * .73f, h * .16f + bob))
                            drawRoundRect(hair, Offset(w * .23f, h * .11f + bob), Size(w * .54f, h * .09f), androidx.compose.ui.geometry.CornerRadius(w * .06f))
                        }
                        3 -> {
                            drawRoundRect(hair, Offset(w * .18f, h * .28f + bob), Size(w * .16f, h * .25f), androidx.compose.ui.geometry.CornerRadius(w * .07f))
                            drawRoundRect(hair, Offset(w * .66f, h * .28f + bob), Size(w * .16f, h * .25f), androidx.compose.ui.geometry.CornerRadius(w * .07f))
                            drawRoundRect(hair, Offset(w * .25f, h * .11f + bob), Size(w * .50f, h * .10f), androidx.compose.ui.geometry.CornerRadius(w * .06f))
                        }
                        else -> {
                            drawRoundRect(hair, Offset(w * .17f, h * .30f + bob), Size(w * .17f, h * .35f), androidx.compose.ui.geometry.CornerRadius(w * .08f))
                            drawRoundRect(hair, Offset(w * .66f, h * .30f + bob), Size(w * .17f, h * .35f), androidx.compose.ui.geometry.CornerRadius(w * .08f))
                            drawCircle(hair, w * .12f, Offset(w * .5f, h * .12f + bob))
                        }
                    }
                }
                drawOval(
                    face,
                    topLeft = Offset((w * (1f - faceWidth)) / 2f, h * .24f + bob),
                    size = Size(w * faceWidth, h * (if (male) .31f else .33f))
                )
                val eyeY = h * .36f + bob + (character.faceShape - 1) * 1.2f
                val eyeH = (h * .045f * if (enabled) blink.coerceIn(.08f, 1f) else 1f).coerceAtLeast(1.2f)
                val eyeGap = .16f + character.faceShape * .009f
                drawLine(ink, Offset(.5f * w - eyeGap * w, eyeY), Offset(.5f * w - (eyeGap - .04f) * w, eyeY), eyeH, StrokeCap.Round)
                drawLine(ink, Offset(.5f * w + (eyeGap - .04f) * w, eyeY), Offset(.5f * w + eyeGap * w, eyeY), eyeH, StrokeCap.Round)
                drawLine(Color(0xFFAD6C65), Offset(w * .46f, h * .46f + bob), Offset(w * .54f, h * .46f + bob), 2f, StrokeCap.Round)
                if (male) {
                    when (character.facialHair) {
                        1 -> drawRoundRect(hair, Offset(w * .39f, h * .47f + bob), Size(w * .22f, h * .035f), androidx.compose.ui.geometry.CornerRadius(w * .02f))
                        2 -> drawArc(hair, 15f, 150f, false, Offset(w * .35f, h * .39f + bob), Size(w * .30f, h * .18f), style = androidx.compose.ui.graphics.drawscope.Stroke(width = w * .045f))
                        3 -> drawRoundRect(hair, Offset(w * .44f, h * .48f + bob), Size(w * .12f, h * .08f), androidx.compose.ui.geometry.CornerRadius(w * .04f))
                    }
                }
                when (character.accessory) {
                    0 -> {
                        drawCircle(gold, w * .035f, Offset(w * .79f, h * .43f + bob))
                        drawCircle(gold, w * .035f, Offset(w * .21f, h * .43f + bob))
                    }
                    1 -> {
                        drawCircle(ink.copy(alpha = .8f), w * .065f, Offset(w * .40f, eyeY), style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.5f))
                        drawCircle(ink.copy(alpha = .8f), w * .065f, Offset(w * .60f, eyeY), style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.5f))
                        drawLine(ink, Offset(w * .46f, eyeY), Offset(w * .54f, eyeY), 1.5f)
                    }
                    2 -> {
                        drawCircle(Color(0xFF9B6255), w * .018f, Offset(w * .40f, h * .47f + bob))
                        drawCircle(Color(0xFF9B6255), w * .018f, Offset(w * .60f, h * .47f + bob))
                    }
                    3 -> {
                        drawLine(gold, Offset(w * .29f, h * .78f + bob), Offset(w * .50f, h * .68f + bob), w * .035f, StrokeCap.Round)
                        drawLine(gold, Offset(w * .50f, h * .68f + bob), Offset(w * .71f, h * .78f + bob), w * .035f, StrokeCap.Round)
                    }
                    else -> drawCircle(Color(0xFF9B6255), w * .025f, Offset(w * .56f, h * .49f + bob))
                }
                if (!male && character.hairstyle == 2) {
                    drawCircle(gold, w * .055f, Offset(w * .5f, h * .12f + bob))
                }
                if (character.faceShape == 3) {
                    drawLine(Color.White.copy(alpha = .75f), Offset(w * .31f, h * .73f + bob), Offset(w * .69f, h * .73f + bob), w * .035f, StrokeCap.Round)
                }
            }
            Spacer(Modifier.height(4.dp))
            NumberBadge(number, badgeColor, fa)
            Text(name, maxLines = 1, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
private fun NumberBadge(number: Int, color: Color, fa: Boolean = true) {
    Box(Modifier.defaultMinSize(minWidth = 30.dp, minHeight = 28.dp).background(color, CircleShape).padding(horizontal = 7.dp, vertical = 3.dp), contentAlignment = Alignment.Center) {
        Text(formatDigits(number.toString(), fa), color = Color.White, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
private fun CustomersScreen(
    customers: List<CustomerEntity>,
    services: List<ServiceEntity>,
    providers: List<ProviderEntity>,
    currency: String,
    fa: Boolean,
    modifier: Modifier,
    onAdd: (String, String, String, Long, Int, Long, String, Long?, Boolean) -> Unit,
    onEdit: (Long, String, String, String, Long, Int, Long, String, Long?, Boolean) -> Unit,
    onRemove: (Long) -> Unit,
    onReturn: (Long) -> Unit,
    onDeleteCustomer: (Long) -> Unit,
    onMove: (Long, Int) -> Unit
) {
    var showForm by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<CustomerEntity?>(null) }
    var pendingCancel by remember { mutableStateOf<CustomerEntity?>(null) }
    var pendingDelete by remember { mutableStateOf<CustomerEntity?>(null) }
    Column(modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        Row(Modifier.fillMaxWidth().padding(vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(if (fa) "مشتریان" else "Customers", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            FloatingActionButton(onClick = { editing = null; showForm = true }, modifier = Modifier.size(52.dp)) { Icon(Icons.Default.Add, if (fa) "افزودن" else "Add") }
        }
        if (customers.isEmpty()) EmptyState(if (fa) "هنوز مشتری ثبت نشده" else "No customers yet", if (fa) "برای شروع، مشتری جدید ثبت کنید." else "Register your first customer.")
        else LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(customers, key = { it.id }) { customer ->
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            NumberBadge(customer.displayNumber, statusColor(customer.status), fa)
                            Column(Modifier.weight(1f).padding(horizontal = 10.dp)) {
                                Text(customer.name, fontWeight = FontWeight.Bold)
                                Text("${customer.serviceName.ifBlank { if (fa) "خدمت" else "Service" }} · ${statusLabel(customer.status, fa)}", style = MaterialTheme.typography.bodySmall)
                                if (customer.phone.isNotBlank()) Text(customer.phone, style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                                Text(
                                    "${simpleDate(customer.appointmentAt, fa)} · ${formatDigits(java.text.SimpleDateFormat("HH:mm", Locale.US).format(Date(customer.appointmentAt)), fa)} · ${formatDigits(customer.durationMinutes.toString(), fa)} ${if (fa) "دقیقه" else "min"} · ${formatMoney(customer.price, currency, fa)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.Gray
                                )
                                val providerName = providers.firstOrNull { it.id == customer.providerId }?.name
                                if (providerName != null) Text(providerName, style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                                if (customer.notes.isNotBlank()) Text(customer.notes, style = MaterialTheme.typography.bodySmall)
                            }
                            if (customer.status == "WAITING" || customer.status == "SERVING") {
                                TextButton(onClick = { editing = customer; showForm = true }) { Icon(Icons.Default.Edit, if (fa) "ویرایش" else "Edit") }
                                TextButton(onClick = { pendingCancel = customer }) { Icon(Icons.Default.Delete, if (fa) "لغو" else "Cancel") }
                            } else if (customer.status == "CANCELLED") {
                                TextButton(onClick = { onReturn(customer.id) }) { Text(if (fa) "بازگردانی" else "Restore") }
                                TextButton(onClick = { pendingDelete = customer }) {
                                    Icon(Icons.Default.Delete, if (fa) "حذف پرونده" else "Delete record", tint = Color(0xFFB24646))
                                }
                            }
                        }
                        if (customer.status == "WAITING") {
                            Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                                TextButton(onClick = { onMove(customer.id, -1) }) { Text(if (fa) "↑ جابه‌جایی به بالا" else "↑ Move up") }
                                TextButton(onClick = { onMove(customer.id, 1) }) { Text(if (fa) "↓ پایین" else "↓ Move down") }
                            }
                        }
                    }
                }
            }
        }
    }
    if (showForm) CustomerDialog(services, providers, currency, fa, editing, onDismiss = { showForm = false; editing = null }) { id, name, phone, service, amount, duration, appointmentAt, notes, employee, isScheduled ->
        if (id == null) onAdd(name, phone, service, amount, duration, appointmentAt, notes, employee, isScheduled)
        else onEdit(id, name, phone, service, amount, duration, appointmentAt, notes, employee, isScheduled)
        showForm = false
        editing = null
    }
    if (pendingCancel != null) {
        val customer = pendingCancel!!
        AlertDialog(
            onDismissRequest = { pendingCancel = null },
            title = { Text(if (fa) "لغو نوبت؟" else "Cancel appointment?") },
            text = { Text(if (fa) "نوبت ${customer.name} لغو می‌شود و سابقهٔ مشتری حفظ خواهد شد." else "${customer.name}'s appointment will be cancelled and its history preserved.") },
            confirmButton = {
                TextButton(onClick = { onRemove(customer.id); pendingCancel = null }) {
                    Text(if (fa) "لغو نوبت" else "Cancel appointment", color = Color(0xFFB24646))
                }
            },
            dismissButton = { TextButton(onClick = { pendingCancel = null }) { Text(if (fa) "بازگشت" else "Keep") } }
        )
    }
    if (pendingDelete != null) {
        val customer = pendingDelete!!
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text(if (fa) "حذف دائمی پرونده؟" else "Permanently delete record?") },
            text = { Text(if (fa) "پروندهٔ لغوشدهٔ ${customer.name} حذف می‌شود. مشتری دارای تراکنش مالی از این مسیر حذف نمی‌شود." else "This permanently removes ${customer.name}'s cancelled record. Records with financial entries cannot be deleted here.") },
            confirmButton = {
                TextButton(onClick = { onDeleteCustomer(customer.id); pendingDelete = null }) {
                    Text(if (fa) "حذف پرونده" else "Delete record", color = Color(0xFFB24646))
                }
            },
            dismissButton = { TextButton(onClick = { pendingDelete = null }) { Text(if (fa) "انصراف" else "Cancel") } }
        )
    }
}

@Composable
private fun CustomerDialog(
    services: List<ServiceEntity>,
    providers: List<ProviderEntity>,
    currency: String,
    fa: Boolean,
    initial: CustomerEntity?,
    onDismiss: () -> Unit,
    onSave: (Long?, String, String, String, Long, Int, Long, String, Long?, Boolean) -> Unit
) {
    var name by remember(initial?.id) { mutableStateOf(initial?.name.orEmpty()) }
    var phone by remember(initial?.id) { mutableStateOf(initial?.phone.orEmpty()) }
    var service by remember(initial?.id, services) { mutableStateOf(initial?.serviceName ?: services.firstOrNull()?.name.orEmpty()) }
    var amount by remember(initial?.id, services) { mutableStateOf((initial?.price ?: services.firstOrNull()?.price ?: 0).toString()) }
    var duration by remember(initial?.id, services) { mutableStateOf((initial?.durationMinutes ?: services.firstOrNull()?.durationMinutes ?: 30).toString()) }
    var notes by remember(initial?.id) { mutableStateOf(initial?.notes.orEmpty()) }
    var showServices by remember { mutableStateOf(false) }
    var appointmentAt by remember(initial?.id) { mutableStateOf(initial?.appointmentAt ?: System.currentTimeMillis()) }
    var isScheduled by remember(initial?.id) { mutableStateOf(initial?.isScheduled ?: false) }
    var employeeId by remember(initial?.id) { mutableStateOf(initial?.providerId) }
    var providerMenu by remember { mutableStateOf(false) }
    val context = LocalContext.current
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (fa) "ثبت مشتری" else "Add customer") },
        text = {
            Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                OutlinedTextField(name, { name = it }, label = { Text(if (fa) "نام مشتری" else "Customer name") }, singleLine = true)
                OutlinedTextField(phone, { phone = it }, label = { Text(if (fa) "تلفن (اختیاری)" else "Phone (optional)") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(if (fa) "نوبت رزروشده" else "Scheduled appointment", modifier = Modifier.weight(1f))
                    Switch(checked = isScheduled, onCheckedChange = { isScheduled = it })
                }
                OutlinedButton(onClick = {
                    val calendar = Calendar.getInstance().apply { timeInMillis = appointmentAt }
                    DatePickerDialog(context, { _, year, month, day ->
                        calendar.set(year, month, day)
                        TimePickerDialog(context, { _, hour, minute ->
                            calendar.set(Calendar.HOUR_OF_DAY, hour); calendar.set(Calendar.MINUTE, minute)
                            appointmentAt = calendar.timeInMillis
                        }, calendar.get(Calendar.HOUR_OF_DAY), calendar.get(Calendar.MINUTE), true).show()
                    }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)).show()
                }, modifier = Modifier.fillMaxWidth()) { Text("${if (fa) "زمان نوبت" else "Appointment"}: ${simpleDate(appointmentAt, fa)} ${java.text.SimpleDateFormat("HH:mm", Locale.US).format(Date(appointmentAt))}") }
                OutlinedButton(onClick = { showServices = true }, modifier = Modifier.fillMaxWidth()) { Text(service.ifBlank { if (fa) "انتخاب خدمت" else "Choose service" }) }
                if (providers.isNotEmpty()) {
                    Box {
                        OutlinedButton(onClick = { providerMenu = true }, modifier = Modifier.fillMaxWidth()) {
                            Text(providers.firstOrNull { it.id == employeeId }?.name ?: if (fa) "صف مشترک (بدون کارمند)" else "Shared queue (no employee)")
                        }
                        DropdownMenu(expanded = providerMenu, onDismissRequest = { providerMenu = false }) {
                            DropdownMenuItem(text = { Text(if (fa) "صف مشترک (بدون کارمند)" else "Shared queue (no employee)") }, onClick = { employeeId = null; providerMenu = false })
                            providers.forEach { provider ->
                                DropdownMenuItem(text = { Text(provider.name) }, onClick = { employeeId = provider.id; providerMenu = false })
                            }
                        }
                    }
                }
                OutlinedTextField(amount, { amount = it }, label = { Text("${if (fa) "مبلغ" else "Price"} ($currency)") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                OutlinedTextField(duration, { duration = it }, label = { Text(if (fa) "مدت (دقیقه)" else "Duration (minutes)") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                OutlinedTextField(notes, { notes = it }, label = { Text(if (fa) "یادداشت (اختیاری)" else "Notes (optional)") }, minLines = 1)
            }
        },
        confirmButton = {
            TextButton(
                enabled = name.isNotBlank() && (parseLocalizedLong(amount) ?: -1) >= 0 && (parseLocalizedInt(duration) ?: 0) > 0,
                onClick = { onSave(initial?.id, name, phone, service, parseLocalizedLong(amount)!!, parseLocalizedInt(duration)!!, appointmentAt, notes, employeeId, isScheduled) }
            ) { Text(if (fa) "ذخیره مشتری" else "Save customer") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(if (fa) "انصراف" else "Cancel") } }
    )
    if (showServices) AlertDialog(
        onDismissRequest = { showServices = false },
        title = { Text(if (fa) "انتخاب خدمت" else "Choose service") },
        text = {
            Column {
                services.forEach { item ->
                    TextButton(onClick = {
                        service = item.name
                        amount = item.price.toString()
                        duration = item.durationMinutes.toString()
                        showServices = false
                    }, modifier = Modifier.fillMaxWidth()) {
                        Text("${item.name} · ${formatMoney(item.price, currency, fa)} · ${item.durationMinutes} ${if (fa) "دقیقه" else "min"}")
                    }
                }
                TextButton(onClick = { service = ""; showServices = false }) { Text(if (fa) "بدون خدمت مشخص" else "No service selected") }
            }
        },
        confirmButton = {}
    )
}

@Composable
private fun FinanceScreen(
    entries: List<LedgerEntity>,
    customers: List<CustomerEntity>,
    currency: String,
    fa: Boolean,
    modifier: Modifier,
    onAddEntry: (String, String, Long, String) -> Unit,
    onEditEntry: (Long, String, String, Long, String, Long) -> Unit,
    onDeleteEntry: (Long) -> Unit
) {
    var monthOffset by remember { mutableIntStateOf(0) }
    var entryDialog by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<LedgerEntity?>(null) }
    var deleteEntry by remember { mutableStateOf<LedgerEntity?>(null) }
    val monthStart = Calendar.getInstance().apply {
        add(Calendar.MONTH, monthOffset)
        set(Calendar.DAY_OF_MONTH, 1); set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
    }
    val from = monthStart.timeInMillis
    val to = Calendar.getInstance().apply { timeInMillis = from; add(Calendar.MONTH, 1) }.timeInMillis
    val monthEntries = entries.filter { it.createdAt >= from && it.createdAt < to }
    val totals = calculateLedgerTotals(monthEntries)
    val income = totals.income
    val expenses = totals.expenses
    val todayIncome = entries.filter { it.kind == "INCOME" && isToday(it.createdAt) }.sumOf { it.amount }
    val completed = customers.filter { it.status == "COMPLETED" && (it.completedAt ?: 0L) in from until to }
    val serviceIncome = monthEntries.filter { it.kind == "INCOME" && it.customerId != null }.sumOf { it.amount }
    val avg = if (completed.isEmpty()) 0L else serviceIncome / completed.size
    Column(modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        Row(Modifier.fillMaxWidth().padding(vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(if (fa) "حساب‌وکتاب" else "Finances", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            TextButton(onClick = { monthOffset-- }) { Text("‹") }
            Text(monthLabel(monthStart, fa), fontWeight = FontWeight.SemiBold)
            TextButton(onClick = { if (monthOffset < 0) monthOffset++ }) { Text("›") }
        }
        SummaryPill(if (fa) "درآمد ماه" else "Monthly income", formatMoney(income, currency, fa), Modifier.fillMaxWidth())
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SummaryPill(if (fa) "هزینه" else "Expenses", formatMoney(expenses, currency, fa), Modifier.weight(1f))
            SummaryPill(if (fa) "سود خالص" else "Net profit", formatMoney(income - expenses, currency, fa), Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 8.dp)) {
            SummaryPill(if (fa) "درآمد امروز" else "Today's revenue", formatMoney(todayIncome, currency, fa), Modifier.weight(1f))
            SummaryPill(if (fa) "میانگین خدمت" else "Average service", formatMoney(avg, currency, fa), Modifier.weight(1f))
        }
        Text("${if (fa) "خدمت‌های تکمیل‌شده" else "Completed services"}: ${completed.size}", modifier = Modifier.padding(vertical = 8.dp), style = MaterialTheme.typography.bodyMedium)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(if (fa) "تراکنش‌ها" else "Transactions", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            Button(onClick = { editing = null; entryDialog = true }) { Icon(Icons.Default.Add, null); Text(if (fa) "ثبت تراکنش" else "Add entry") }
        }
        if (monthEntries.isEmpty()) EmptyState(if (fa) "تراکنشی در این ماه نیست" else "No transactions this month", if (fa) "درآمد خدمات با پایان خدمت ثبت می‌شود." else "Service income is recorded when service is completed.")
        else LazyColumn(verticalArrangement = Arrangement.spacedBy(7.dp)) {
            items(monthEntries, key = { it.id }) { entry ->
                Card(Modifier.fillMaxWidth()) {
                    Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(entry.description, fontWeight = FontWeight.SemiBold)
                            Text("${entry.category} · ${simpleDate(entry.createdAt, fa)}", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                        }
                        Text("${if (entry.kind == "INCOME") "+" else "−"}${formatMoney(entry.amount, currency, fa)}", color = if (entry.kind == "INCOME") Color(0xFF278253) else Color(0xFFB24646), fontWeight = FontWeight.Bold)
                        if (entry.customerId == null) {
                            Column {
                                TextButton(onClick = { editing = entry; entryDialog = true }) { Icon(Icons.Default.Edit, if (fa) "ویرایش" else "Edit") }
                                TextButton(onClick = { deleteEntry = entry }) { Icon(Icons.Default.Delete, if (fa) "حذف" else "Delete", tint = Color(0xFFB24646)) }
                            }
                        }
                    }
                }
            }
        }
    }
    if (entryDialog) LedgerEntryDialog(fa, editing, onDismiss = { entryDialog = false; editing = null }) { kind, description, amount, category, createdAt ->
        val old = editing
        if (old == null) onAddEntry(kind, description, amount, category)
        else onEditEntry(old.id, kind, description, amount, category, createdAt)
        entryDialog = false
        editing = null
    }
    if (deleteEntry != null) {
        val target = deleteEntry!!
        AlertDialog(
            onDismissRequest = { deleteEntry = null },
            title = { Text(if (fa) "حذف تراکنش؟" else "Delete entry?") },
            text = { Text(if (fa) "این تراکنش دستی حذف می‌شود." else "This manual transaction will be deleted.") },
            confirmButton = {
                TextButton(onClick = { onDeleteEntry(target.id); deleteEntry = null }) {
                    Text(if (fa) "حذف" else "Delete", color = Color(0xFFB24646))
                }
            },
            dismissButton = { TextButton(onClick = { deleteEntry = null }) { Text(if (fa) "انصراف" else "Cancel") } }
        )
    }
}

@Composable
private fun LedgerEntryDialog(
    fa: Boolean,
    initial: LedgerEntity?,
    onDismiss: () -> Unit,
    onSave: (String, String, Long, String, Long) -> Unit
) {
    var kind by remember(initial?.id) { mutableStateOf(initial?.kind ?: "EXPENSE") }
    var description by remember(initial?.id) { mutableStateOf(initial?.description.orEmpty()) }
    var amount by remember(initial?.id) { mutableStateOf(initial?.amount?.toString().orEmpty()) }
    var category by remember(initial?.id) { mutableStateOf(initial?.category ?: if (fa) "اجاره" else "Rent") }
    var createdAt by remember(initial?.id) { mutableStateOf(initial?.createdAt ?: System.currentTimeMillis()) }
    val context = LocalContext.current
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) if (fa) "ثبت تراکنش دستی" else "Add manual entry" else if (fa) "ویرایش تراکنش" else "Edit entry") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { kind = "INCOME" }, modifier = Modifier.weight(1f)) { Text(if (fa) "درآمد" else "Income") }
                    OutlinedButton(onClick = { kind = "EXPENSE" }, modifier = Modifier.weight(1f)) { Text(if (fa) "هزینه" else "Expense") }
                }
                OutlinedTextField(description, { description = it }, label = { Text(if (fa) "شرح هزینه" else "Description") }, singleLine = true)
                OutlinedTextField(amount, { amount = it }, label = { Text(if (fa) "مبلغ" else "Amount") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                OutlinedTextField(category, { category = it }, label = { Text(if (fa) "دسته‌بندی" else "Category") }, singleLine = true)
                OutlinedButton(onClick = {
                    val calendar = Calendar.getInstance().apply { timeInMillis = createdAt }
                    DatePickerDialog(context, { _, year, month, day ->
                        calendar.set(year, month, day)
                        TimePickerDialog(context, { _, hour, minute ->
                            calendar.set(Calendar.HOUR_OF_DAY, hour); calendar.set(Calendar.MINUTE, minute)
                            createdAt = calendar.timeInMillis
                        }, calendar.get(Calendar.HOUR_OF_DAY), calendar.get(Calendar.MINUTE), true).show()
                    }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)).show()
                }, modifier = Modifier.fillMaxWidth()) { Text("${if (fa) "تاریخ" else "Date"}: ${simpleDate(createdAt, fa)}") }
            }
        },
        confirmButton = { TextButton(enabled = description.isNotBlank() && category.isNotBlank() && (parseLocalizedLong(amount) ?: 0) > 0, onClick = { onSave(kind, description, parseLocalizedLong(amount)!!, category, createdAt) }) { Text(if (fa) "ذخیره" else "Save") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(if (fa) "انصراف" else "Cancel") } }
    )
}

@Composable
private fun SettingsScreen(
    business: BusinessEntity?,
    services: List<ServiceEntity>,
    providers: List<ProviderEntity>,
    fa: Boolean,
    modifier: Modifier,
    onSave: (BusinessEntity) -> Unit,
    onAddService: (String, Long, Int) -> Unit,
    onEditService: (Long, String, Long, Int, String, Boolean) -> Unit,
    onDeactivateService: (Long) -> Unit,
    onAddProvider: (String) -> Unit,
    onDeactivateProvider: (Long) -> Unit,
    onResetToday: () -> Unit,
    onBackup: () -> Unit,
    onRestore: () -> Unit,
    notificationsAllowed: Boolean,
    onEnableNotifications: () -> Unit,
    onOpenNotificationSettings: () -> Unit
) {
    var name by remember(business?.name) { mutableStateOf(business?.name.orEmpty()) }
    var category by remember(business?.category) { mutableStateOf(business?.category.orEmpty()) }
    var language by remember(business?.language) { mutableStateOf(business?.language ?: "fa") }
    var theme by remember(business?.characterTheme) { mutableStateOf(business?.characterTheme ?: "people") }
    var animations by remember(business?.animationsEnabled) { mutableStateOf(business?.animationsEnabled ?: true) }
    var currency by remember(business?.currency) { mutableStateOf(business?.currency ?: "تومان") }
    var workingDays by remember(business?.workingDaysMask) { mutableIntStateOf(business?.workingDaysMask ?: 127) }
    var opensAt by remember(business?.opensAtMinute) { mutableStateOf(formatClock(business?.opensAtMinute ?: 540)) }
    var closesAt by remember(business?.closesAtMinute) { mutableStateOf(formatClock(business?.closesAtMinute ?: 1020)) }
    var dailyCapacity by remember(business?.dailyAppointmentCapacity) { mutableStateOf((business?.dailyAppointmentCapacity ?: 0).toString()) }
    var serviceDialog by remember { mutableStateOf(false) }
    var providerDialog by remember { mutableStateOf(false) }
    var confirmReset by remember { mutableStateOf(false) }
    var confirmServiceDeactivate by remember { mutableStateOf<ServiceEntity?>(null) }
    var confirmProviderDeactivate by remember { mutableStateOf<ProviderEntity?>(null) }
    var editingService by remember { mutableStateOf<ServiceEntity?>(null) }
    val dayLabels = if (fa) listOf("ش", "ی", "د", "س", "چ", "پ", "ج") else listOf("Su", "Mo", "Tu", "We", "Th", "Fr", "Sa")
    fun snapshot() = (business ?: BusinessEntity()).copy(
        name = name.trim(),
        category = category.trim(),
        language = language,
        characterTheme = theme,
        animationsEnabled = animations,
        currency = currency,
        workingDaysMask = workingDays,
        opensAtMinute = parseClock(opensAt) ?: -1,
        closesAtMinute = parseClock(closesAt) ?: -1,
        dailyAppointmentCapacity = parseLocalizedInt(dailyCapacity) ?: -1
    )
    Column(modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        Text(if (fa) "تنظیمات کسب‌وکار" else "Business settings", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, modifier = Modifier.padding(vertical = 12.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(9.dp)) {
            item {
                BusinessIdentityHeader(name, category, fa)
                OutlinedTextField(name, { name = it }, label = { Text(if (fa) "نام کسب‌وکار" else "Business name") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                CategoryPicker(category, fa) { category = it }
                Button(onClick = { onSave(snapshot()) }, modifier = Modifier.fillMaxWidth()) { Text(if (fa) "ذخیره تنظیمات کسب‌وکار" else "Save business settings") }
            }
            item { Divider(); Text(if (fa) "زبان" else "Language", fontWeight = FontWeight.Bold) }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(onClick = { language = "fa"; onSave(snapshot().copy(language = "fa")) }) { Text("فارسی") }
                    OutlinedButton(onClick = { language = "en"; onSave(snapshot().copy(language = "en")) }) { Text("English") }
                }
            }
            item {
                Divider()
                Text(if (fa) "واحد پول" else "Currency", fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(onClick = { currency = "تومان"; onSave(snapshot().copy(currency = currency)) }) { Text(if (fa) "تومان" else "Toman") }
                    OutlinedButton(onClick = { currency = "ریال"; onSave(snapshot().copy(currency = currency)) }) { Text(if (fa) "ریال" else "Rial") }
                }
            }
            item {
                Divider()
                Text(if (fa) "ساعت کاری" else "Working hours", fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(opensAt, { opensAt = it }, label = { Text(if (fa) "شروع (HH:mm)" else "Opens (HH:mm)") }, modifier = Modifier.weight(1f), singleLine = true)
                    OutlinedTextField(closesAt, { closesAt = it }, label = { Text(if (fa) "پایان (HH:mm)" else "Closes (HH:mm)") }, modifier = Modifier.weight(1f), singleLine = true)
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    dayLabels.forEachIndexed { index, label ->
                        val bit = 1 shl if (fa) listOf(6, 0, 1, 2, 3, 4, 5)[index] else index
                        OutlinedButton(
                            onClick = {
                                workingDays = if (workingDays and bit != 0) workingDays and bit.inv() else workingDays or bit
                                onSave(snapshot().copy(workingDaysMask = workingDays))
                            },
                            modifier = Modifier.weight(1f).padding(horizontal = 1.dp)
                        ) { Text(label, fontSize = 12.sp) }
                    }
                }
                OutlinedTextField(
                    dailyCapacity,
                    { dailyCapacity = it },
                    label = { Text(if (fa) "ظرفیت روزانه (۰ = بدون محدودیت)" else "Daily capacity (0 = unlimited)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
                OutlinedButton(onClick = { onSave(snapshot()) }, modifier = Modifier.fillMaxWidth()) { Text(if (fa) "ذخیره ساعت و ظرفیت" else "Save hours and capacity") }
            }
            item { Divider(); Text(if (fa) "خدمات" else "Services", fontWeight = FontWeight.Bold) }
            items(services, key = { "service-${it.id}" }) { service ->
                Card(Modifier.fillMaxWidth()) {
                    Row(Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(service.name, fontWeight = FontWeight.SemiBold)
                            Text("${formatMoney(service.price, currency, fa)} · ${service.durationMinutes} ${if (fa) "دقیقه" else "min"}", style = MaterialTheme.typography.bodySmall)
                        }
                        TextButton(onClick = { editingService = service; serviceDialog = true }) { Icon(Icons.Default.Edit, if (fa) "ویرایش" else "Edit") }
                        TextButton(onClick = { confirmServiceDeactivate = service }) { Icon(Icons.Default.Delete, if (fa) "غیرفعال" else "Deactivate") }
                    }
                }
            }
            item { OutlinedButton(onClick = { editingService = null; serviceDialog = true }, modifier = Modifier.fillMaxWidth()) { Icon(Icons.Default.Add, null); Text(if (fa) "افزودن خدمت" else "Add service") } }
            item { Divider(); Text(if (fa) "ارائه‌دهندگان خدمت" else "Service providers", fontWeight = FontWeight.Bold) }
            items(providers, key = { "provider-${it.id}" }) { provider ->
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text("• ${provider.name}", modifier = Modifier.weight(1f).padding(8.dp))
                    TextButton(onClick = { confirmProviderDeactivate = provider }) { Text(if (fa) "غیرفعال‌کردن" else "Deactivate") }
                }
            }
            item { OutlinedButton(onClick = { providerDialog = true }, modifier = Modifier.fillMaxWidth()) { Text(if (fa) "افزودن ارائه‌دهنده" else "Add provider") } }
            item { Divider() }
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(if (fa) "انیمیشن صف تصویری" else "Queue animations", modifier = Modifier.weight(1f))
                    Switch(checked = animations, onCheckedChange = {
                        animations = it
                        onSave(snapshot())
                    })
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(if (fa) "هویت تصویری صف" else "Queue identity style", modifier = Modifier.weight(1f))
                    TextButton(onClick = {
                        theme = when (theme) {
                            "female" -> "male"
                            "male" -> "mixed"
                            "mixed", "people" -> "neutral"
                            "neutral" -> "minimal"
                            else -> "female"
                        }
                        onSave(snapshot())
                    }) { Text(themeLabel(theme, fa)) }
                }
                Text(if (fa) "۳۰ شناسهٔ چهرهٔ دوبعدیِ سبک‌سازی‌شده؛ این‌ها مدل سه‌بعدی نیستند." else "30 stylized 2.5D face identifiers; these are not 3D models.", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                Divider()
                Text(if (fa) "اعلان وضعیت صف" else "Queue status notification", fontWeight = FontWeight.Bold)
                Text(
                    if (fa) {
                        if (notificationsAllowed) "اعلان فعال است. اطلاعات صف فقط روی همین دستگاه نمایش داده می‌شود."
                        else "برای نمایش مشتری فعلی و نفر بعد مجوز اعلان لازم است. اطلاعات به سرور ارسال نمی‌شود."
                    } else {
                        if (notificationsAllowed) "Notifications are enabled. Queue details stay on this device."
                        else "Notification permission is needed to show the current and next customer. No data is sent to a server."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray
                )
                OutlinedButton(onClick = onEnableNotifications, modifier = Modifier.fillMaxWidth()) {
                    Text(if (fa) "درخواست یا فعال‌سازی اعلان" else "Request or enable notifications")
                }
                OutlinedButton(onClick = onOpenNotificationSettings, modifier = Modifier.fillMaxWidth()) {
                    Text(if (fa) "بازکردن تنظیمات اعلان گوشی" else "Open phone notification settings")
                }
                OutlinedButton(onClick = onBackup, modifier = Modifier.fillMaxWidth()) { Text(if (fa) "ذخیرهٔ نسخهٔ پشتیبان" else "Export backup") }
                OutlinedButton(onClick = onRestore, modifier = Modifier.fillMaxWidth()) { Text(if (fa) "بازیابی نسخهٔ پشتیبان" else "Restore backup") }
                TextButton(onClick = { confirmReset = true }) { Text(if (fa) "پاک‌سازی صف امروز" else "Reset today's queue", color = Color(0xFFB24646)) }
            }
        }
    }
    if (serviceDialog) ServiceDialog(fa, editingService, onDismiss = { serviceDialog = false; editingService = null }) { serviceName, price, minutes ->
        val current = editingService
        if (current == null) onAddService(serviceName, price, minutes)
        else onEditService(current.id, serviceName, price, minutes, current.description, current.active)
        serviceDialog = false
        editingService = null
    }
    if (providerDialog) SimpleTextDialog(if (fa) "افزودن ارائه‌دهنده" else "Add provider", if (fa) "نام" else "Name", fa, { providerDialog = false }) {
        onAddProvider(it); providerDialog = false
    }
    if (confirmServiceDeactivate != null) {
        val target = confirmServiceDeactivate!!
        ConfirmDialog(if (fa) "غیرفعال‌کردن خدمت؟" else "Deactivate service?", target.name, fa,
            onDismiss = { confirmServiceDeactivate = null },
            onConfirm = { onDeactivateService(target.id); confirmServiceDeactivate = null })
    }
    if (confirmProviderDeactivate != null) {
        val target = confirmProviderDeactivate!!
        ConfirmDialog(if (fa) "غیرفعال‌کردن ارائه‌دهنده؟" else "Deactivate provider?", target.name, fa,
            onDismiss = { confirmProviderDeactivate = null },
            onConfirm = { onDeactivateProvider(target.id); confirmProviderDeactivate = null })
    }
    if (confirmReset) AlertDialog(
        onDismissRequest = { confirmReset = false },
        title = { Text(if (fa) "پاک‌سازی صف امروز؟" else "Reset today's queue?") },
        text = { Text(if (fa) "مشتریان امروز لغوشده می‌شوند؛ تاریخچه و حساب‌وکتاب حذف نمی‌شود." else "Today's active appointments will be cancelled. History and finances are kept.") },
        confirmButton = {
            TextButton(onClick = { onResetToday(); confirmReset = false }) {
                Text(if (fa) "تأیید پاک‌سازی" else "Confirm reset", color = Color(0xFFB24646))
            }
        },
        dismissButton = { TextButton(onClick = { confirmReset = false }) { Text(if (fa) "انصراف" else "Cancel") } }
    )
}

@Composable
private fun ConfirmDialog(title: String, message: String, fa: Boolean, onDismiss: () -> Unit, onConfirm: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = { Text(message) },
        confirmButton = { TextButton(onClick = onConfirm) { Text(if (fa) "تأیید" else "Confirm", color = Color(0xFFB24646)) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(if (fa) "انصراف" else "Cancel") } }
    )
}

@Composable
private fun ServiceDialog(fa: Boolean, initial: ServiceEntity?, onDismiss: () -> Unit, onSave: (String, Long, Int) -> Unit) {
    var name by remember(initial?.id) { mutableStateOf(initial?.name.orEmpty()) }
    var price by remember(initial?.id) { mutableStateOf((initial?.price ?: 0).toString()) }
    var duration by remember(initial?.id) { mutableStateOf((initial?.durationMinutes ?: 30).toString()) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) if (fa) "خدمت جدید" else "New service" else if (fa) "ویرایش خدمت" else "Edit service") },
        text = { Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(name, { name = it }, label = { Text(if (fa) "نام خدمت" else "Service name") })
            OutlinedTextField(price, { price = it }, label = { Text(if (fa) "قیمت" else "Price") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
            OutlinedTextField(duration, { duration = it }, label = { Text(if (fa) "مدت به دقیقه" else "Duration in minutes") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
        } },
        confirmButton = { TextButton(enabled = name.isNotBlank() && (parseLocalizedLong(price) ?: -1) >= 0 && (parseLocalizedInt(duration) ?: 0) > 0, onClick = { onSave(name, parseLocalizedLong(price)!!, parseLocalizedInt(duration)!!) }) { Text(if (fa) "افزودن" else "Add") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(if (fa) "انصراف" else "Cancel") } }
    )
}

@Composable
private fun SimpleTextDialog(title: String, label: String, fa: Boolean, onDismiss: () -> Unit, onSave: (String) -> Unit) {
    var value by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = { OutlinedTextField(value, { value = it }, label = { Text(label) }, singleLine = true) },
        confirmButton = { TextButton(enabled = value.isNotBlank(), onClick = { onSave(value) }) { Text(if (fa) "ذخیره" else "Save") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(if (fa) "انصراف" else "Cancel") } }
    )
}

@Composable
private fun EmptyState(title: String, body: String) {
    Column(Modifier.fillMaxWidth().padding(30.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Text(body, color = Color.Gray, style = MaterialTheme.typography.bodySmall)
    }
}

private fun statusColor(status: String) = when (status) {
    "SERVING" -> Color(0xFF4B9165)
    "WAITING" -> Color(0xFF85838B)
    "COMPLETED" -> Color(0xFF78957E)
    else -> Color(0xFF85838B)
}

private fun statusLabel(status: String, fa: Boolean) = when (status) {
    "SERVING" -> if (fa) "در حال خدمت" else "In service"
    "WAITING" -> if (fa) "منتظر" else "Waiting"
    "COMPLETED" -> if (fa) "تکمیل‌شده" else "Completed"
    else -> if (fa) "لغوشده" else "Cancelled"
}

private fun formatMoney(value: Long, currency: String, fa: Boolean): String {
    val digits = NumberFormat.getIntegerInstance(if (fa) Locale("fa", "IR") else Locale.US).format(value)
    return "$digits $currency"
}

private fun formatClock(minutes: Int): String = "%02d:%02d".format(minutes / 60, minutes % 60)

internal fun parseClock(value: String): Int? {
    val parts = normalizeLocalizedDigits(value).trim().split(":")
    if (parts.size != 2) return null
    val hour = parts[0].toIntOrNull() ?: return null
    val minute = parts[1].toIntOrNull() ?: return null
    if (minute !in 0..59 || hour !in 0..24 || (hour == 24 && minute != 0)) return null
    return hour * 60 + minute
}

internal fun normalizeLocalizedDigits(value: String): String = value.map { char ->
    when (char) {
        in '۰'..'۹' -> ('0'.code + char.code - '۰'.code).toChar()
        in '٠'..'٩' -> ('0'.code + char.code - '٠'.code).toChar()
        else -> char
    }
}.joinToString("")

internal fun parseLocalizedLong(value: String): Long? =
    normalizeLocalizedDigits(value).replace(",", "").replace("٬", "").trim().toLongOrNull()

internal fun parseLocalizedInt(value: String): Int? =
    normalizeLocalizedDigits(value).replace(",", "").replace("٬", "").trim().toIntOrNull()

private fun themeLabel(theme: String, fa: Boolean): String = when (theme) {
    "female" -> if (fa) "چهره‌های زن" else "Women"
    "male" -> if (fa) "چهره‌های مرد" else "Men"
    "mixed", "people" -> if (fa) "ترکیبی" else "Mixed"
    "neutral" -> if (fa) "شماره‌دار ساده" else "Numbered"
    else -> if (fa) "فهرست مینیمال" else "Minimal list"
}

private fun formatDigits(value: String, fa: Boolean) =
    if (fa) value.map { if (it in '0'..'9') ('۰'.code + it.code - '0'.code).toChar() else it }.joinToString("") else value

private fun isToday(timestamp: Long): Boolean {
    val a = Calendar.getInstance()
    val b = Calendar.getInstance().apply { timeInMillis = timestamp }
    return a.get(Calendar.YEAR) == b.get(Calendar.YEAR) && a.get(Calendar.DAY_OF_YEAR) == b.get(Calendar.DAY_OF_YEAR)
}

private fun monthLabel(calendar: Calendar, fa: Boolean): String =
    java.text.SimpleDateFormat("MMMM yyyy", if (fa) Locale("fa", "IR") else Locale.US).format(calendar.time)

private fun simpleDate(timestamp: Long, fa: Boolean): String {
    val locale = if (fa) Locale("fa", "IR") else Locale.US
    return java.text.SimpleDateFormat("yyyy/MM/dd", locale).format(Date(timestamp))
}
