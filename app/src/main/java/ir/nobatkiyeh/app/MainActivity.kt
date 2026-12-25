package ir.nobatkiyeh.app

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import java.text.NumberFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) QueueNotificationService.start(this)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val repository = NobatRepository(NobatDatabase.get(this))
        lifecycleScope.launch {
            repository.initialize()
            if (Build.VERSION.SDK_INT >= 33 &&
                ContextCompat.checkSelfPermission(this@MainActivity, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
            ) {
                permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            } else {
                QueueNotificationService.start(this@MainActivity)
            }
        }
        setContent { NobatApp(repository) }
    }
}

private val ink = Color(0xFF202638)
private val accent = Color(0xFF6750A4)
private val palette = listOf(
    Color(0xFFE9D5C5), Color(0xFFF2CDB7), Color(0xFFD8B29D), Color(0xFFC99277), Color(0xFFA96F56),
    Color(0xFFE7BD9C), Color(0xFFD5A78A), Color(0xFFF0D7C2), Color(0xFFB77D68), Color(0xFFD8B7A0),
    Color(0xFFF1C9B0), Color(0xFFBB876E), Color(0xFFE3C0A5), Color(0xFFC8957B), Color(0xFFECD0B9)
)
private val hairPalette = listOf(
    Color(0xFF39271F), Color(0xFF1E1B1A), Color(0xFF704B37), Color(0xFF211E24), Color(0xFF965D37),
    Color(0xFF3B2A25), Color(0xFF4F372F), Color(0xFF201B1B), Color(0xFF6D382B), Color(0xFF34251F),
    Color(0xFF8A6349), Color(0xFF241E1D), Color(0xFF684A37), Color(0xFF3B2929), Color(0xFF5A382B)
)
private val clothesPalette = listOf(
    Color(0xFF3C6170), Color(0xFF9B5770), Color(0xFF587A67), Color(0xFF705D93), Color(0xFFBD765A),
    Color(0xFF495D91), Color(0xFFB58B56), Color(0xFF5B7184), Color(0xFF806552), Color(0xFF526D65),
    Color(0xFF976478), Color(0xFF52608C), Color(0xFF6D7770), Color(0xFF9A6256), Color(0xFF536F83)
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun NobatApp(repository: NobatRepository) {
    val dao = repository.dao
    val business by dao.observeBusiness().collectAsStateWithLifecycle(initialValue = null)
    val queue by dao.observeQueue().collectAsStateWithLifecycle(initialValue = emptyList())
    val customers by dao.observeCustomers().collectAsStateWithLifecycle(initialValue = emptyList())
    val services by dao.observeServices().collectAsStateWithLifecycle(initialValue = emptyList())
    val providers by dao.observeProviders().collectAsStateWithLifecycle(initialValue = emptyList())
    val ledger by dao.observeLedger().collectAsStateWithLifecycle(initialValue = emptyList())
    var tab by remember { mutableIntStateOf(0) }
    val scope = rememberCoroutineScope()
    val snackbar = remember { SnackbarHostState() }
    val fa = business?.language != "en"

    MaterialTheme(
        colorScheme = MaterialTheme.colorScheme.copy(
            primary = accent,
            secondary = Color(0xFF4D8074),
            background = Color(0xFFF8F6FB),
            surface = Color.White
        )
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides if (fa) LayoutDirection.Rtl else LayoutDirection.Ltr) {
        Scaffold(
            topBar = {
                TopAppBar(title = {
                    Column {
                        Text(if (fa) "نوبت کیه؟" else "Who's next?", fontWeight = FontWeight.Bold)
                        Text(if (fa) "مدیریت هوشمند نوبت‌ها" else "Smart Appointment Management", style = MaterialTheme.typography.labelSmall)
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
                    queue, customers, business, providers, fa, Modifier.padding(padding),
                    onStart = { launchAction(scope, snackbar) { repository.startNext() } },
                    onFinish = { launchAction(scope, snackbar) { repository.finishCurrent() } },
                    onSkip = { launchAction(scope, snackbar) { repository.skipCurrent() } },
                    onRemove = { id -> launchAction(scope, snackbar) { repository.removeFromQueue(id) } }
                )
                1 -> CustomersScreen(
                    customers, services, business?.currency ?: "تومان", fa, Modifier.padding(padding),
                    onAdd = { name, phone, service, price, duration, appointmentAt, notes ->
                        launchAction(scope, snackbar) {
                            repository.addCustomer(name, phone, service, price, duration, appointmentAt, notes)
                            repository.startNext()
                        }
                    },
                    onEdit = { id, name, phone, service, price, duration, appointmentAt, notes ->
                        launchAction(scope, snackbar) {
                            repository.updateCustomer(id, name, phone, service, price, duration, appointmentAt, notes)
                        }
                    },
                    onRemove = { id -> launchAction(scope, snackbar) { repository.removeFromQueue(id) } },
                    onReturn = { id -> launchAction(scope, snackbar) { repository.returnToQueue(id) } },
                    onMove = { id, direction -> launchAction(scope, snackbar) { repository.moveCustomer(id, direction) } }
                )
                2 -> FinanceScreen(ledger, customers, business?.currency ?: "تومان", fa, Modifier.padding(padding),
                    onExpense = { desc, amount, category -> launchAction(scope, snackbar) { repository.addExpense(desc, amount, category) } })
                else -> SettingsScreen(
                    business, services, providers, fa, Modifier.padding(padding),
                    onSave = { name, category, language, theme, animations ->
                        launchAction(scope, snackbar) { repository.saveBusiness(name, category, language, theme, animations) }
                    },
                    onAddService = { name, amount, duration ->
                        launchAction(scope, snackbar) { repository.addService(name, amount, duration) }
                    },
                    onAddProvider = { name ->
                        launchAction(scope, snackbar) { dao.insertProvider(ProviderEntity(name = name.trim())) }
                    },
                    onResetToday = { launchAction(scope, snackbar) { repository.resetTodayQueue() } }
                )
            }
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
private fun QueueScreen(
    queue: List<CustomerEntity>,
    customers: List<CustomerEntity>,
    business: BusinessEntity?,
    providers: List<ProviderEntity>,
    fa: Boolean,
    modifier: Modifier,
    onStart: () -> Unit,
    onFinish: () -> Unit,
    onSkip: () -> Unit,
    onRemove: (Long) -> Unit
) {
    val current = queue.firstOrNull { it.status == "SERVING" }
    val next = queue.firstOrNull { it.status == "WAITING" }
    Column(modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        Spacer(Modifier.height(8.dp))
        Text(business?.name?.ifBlank { if (fa) "کسب‌وکار شما" else "Your business" } ?: "نوبت کیه؟", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        if (!business?.category.isNullOrBlank()) Text(business?.category.orEmpty(), color = Color.Gray)
        Spacer(Modifier.height(12.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            SummaryPill(if (fa) "در صف" else "Waiting", queue.count { it.status == "WAITING" }.toString(), Modifier.weight(1f))
            SummaryPill(if (fa) "تکمیل امروز" else "Completed today", customers.count { it.status == "COMPLETED" && isToday(it.completedAt ?: 0L) }.toString(), Modifier.weight(1f))
        }
        Spacer(Modifier.height(12.dp))
        QueueHighlight(if (fa) "مشتری فعلی" else "Now serving", current, Color(0xFFE4F2E9), if (fa) "—" else "—")
        Spacer(Modifier.height(8.dp))
        QueueHighlight(if (fa) "نفر بعد" else "Up next", next, Color(0xFFFFE8E8), if (fa) "—" else "—")
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = onStart, enabled = current == null && next != null, modifier = Modifier.weight(1f)) {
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
        val nextId = queue.firstOrNull { it.status == "WAITING" }?.id
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            itemsIndexed(queue, key = { _, customer -> customer.id }) { index, customer ->
                CustomerAvatar(
                    customer.displayNumber, customer.name, index,
                    enabled = business?.animationsEnabled != false,
                    theme = business?.characterTheme ?: "people",
                    status = customer.status,
                    isNext = customer.id == nextId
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
                            NumberBadge(customer.displayNumber, Color(0xFF8B8793))
                            Column(Modifier.weight(1f).padding(horizontal = 10.dp)) {
                                Text(customer.name, fontWeight = FontWeight.SemiBold)
                                Text("${customer.serviceName.ifBlank { if (fa) "خدمت" else "Service" }} · ${formatMoney(customer.price, business?.currency ?: "تومان", fa)}", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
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
private fun QueueHighlight(title: String, customer: CustomerEntity?, color: Color, empty: String) {
    Card(colors = CardDefaults.cardColors(containerColor = color), modifier = Modifier.fillMaxWidth()) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            if (customer != null) NumberBadge(customer.displayNumber, accent)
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
    Card(modifier, colors = CardDefaults.cardColors(containerColor = Color(0xFFF0ECF8))) {
        Column(Modifier.fillMaxWidth().padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(title, style = MaterialTheme.typography.labelMedium, color = Color.Gray)
            Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = accent)
        }
    }
}

@Composable
private fun CustomerAvatar(number: Int, name: String, index: Int, enabled: Boolean, theme: String, status: String, isNext: Boolean) {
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
        "WAITING" -> if (isNext) Color(0xFFC94A4A) else accent
        else -> accent
    }
    Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = palette[index % palette.size].copy(alpha = 0.22f))) {
        Column(Modifier.width(92.dp).padding(7.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            if (theme == "minimal" || theme == "neutral") {
                Spacer(Modifier.height(20.dp))
                NumberBadge(number, badgeColor)
                Text(name, maxLines = 1, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.labelSmall)
                Spacer(Modifier.height(20.dp))
                return@Column
            }
            Canvas(Modifier.size(76.dp, 88.dp)) {
                val w = size.width
                val h = size.height
                val bob = if (enabled) (kotlin.math.sin(System.currentTimeMillis() / 700.0 + index) * 1.8).toFloat() else 0f
                val face = palette[index % palette.size]
                val hair = hairPalette[index % hairPalette.size]
                val shirt = clothesPalette[index % clothesPalette.size]
                drawRoundRect(shirt, topLeft = Offset(w * .2f, h * .65f + bob), size = Size(w * .6f, h * .34f), cornerRadius = androidx.compose.ui.geometry.CornerRadius(w * .2f))
                drawRoundRect(face, topLeft = Offset(w * .45f, h * .55f + bob), size = Size(w * .1f, h * .18f))
                drawCircle(hair, radius = w * .34f, center = Offset(w * .5f, h * .32f + bob))
                drawCircle(face, radius = w * .255f, center = Offset(w * .5f, h * .36f + bob))
                val eyeY = h * .36f + bob
                val eyeH = (h * .045f * if (enabled) blink.coerceIn(.08f, 1f) else 1f).coerceAtLeast(1.2f)
                drawLine(ink, Offset(w * .39f, eyeY), Offset(w * .43f, eyeY), eyeH, StrokeCap.Round)
                drawLine(ink, Offset(w * .57f, eyeY), Offset(w * .61f, eyeY), eyeH, StrokeCap.Round)
                drawLine(Color(0xFFAD6C65), Offset(w * .46f, h * .46f + bob), Offset(w * .54f, h * .46f + bob), 2f, StrokeCap.Round)
                when (index % 5) {
                    0 -> drawCircle(hair, w * .12f, Offset(w * .5f, h * .13f + bob))
                    1 -> drawRoundRect(hair, Offset(w * .2f, h * .18f + bob), Size(w * .6f, h * .11f), androidx.compose.ui.geometry.CornerRadius(20f))
                    2 -> drawCircle(Color(0xFFD6AE61), w * .045f, Offset(w * .78f, h * .4f + bob))
                    3 -> drawLine(Color.White, Offset(w * .29f, h * .75f + bob), Offset(w * .7f, h * .75f + bob), 3f, StrokeCap.Round)
                    4 -> drawCircle(Color(0xFFB98D76), w * .045f, Offset(w * .5f, h * .53f + bob))
                }
            }
            Spacer(Modifier.height(4.dp))
            NumberBadge(number, badgeColor)
            Text(name, maxLines = 1, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
private fun NumberBadge(number: Int, color: Color) {
    Box(Modifier.defaultMinSize(minWidth = 30.dp, minHeight = 28.dp).background(color, CircleShape).padding(horizontal = 7.dp, vertical = 3.dp), contentAlignment = Alignment.Center) {
        Text(formatDigits(number.toString(), true), color = Color.White, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
private fun CustomersScreen(
    customers: List<CustomerEntity>,
    services: List<ServiceEntity>,
    currency: String,
    fa: Boolean,
    modifier: Modifier,
    onAdd: (String, String, String, Long, Int, Long, String) -> Unit,
    onEdit: (Long, String, String, String, Long, Int, Long, String) -> Unit,
    onRemove: (Long) -> Unit,
    onReturn: (Long) -> Unit,
    onMove: (Long, Int) -> Unit
) {
    var showForm by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<CustomerEntity?>(null) }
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
                            NumberBadge(customer.displayNumber, statusColor(customer.status))
                            Column(Modifier.weight(1f).padding(horizontal = 10.dp)) {
                                Text(customer.name, fontWeight = FontWeight.Bold)
                                Text("${customer.serviceName.ifBlank { if (fa) "خدمت" else "Service" }} · ${statusLabel(customer.status, fa)}", style = MaterialTheme.typography.bodySmall)
                                if (customer.phone.isNotBlank()) Text(customer.phone, style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                            }
                            if (customer.status == "WAITING" || customer.status == "SERVING") {
                                TextButton(onClick = { editing = customer; showForm = true }) { Icon(Icons.Default.Edit, if (fa) "ویرایش" else "Edit") }
                                TextButton(onClick = { onRemove(customer.id) }) { Icon(Icons.Default.Delete, if (fa) "لغو" else "Cancel") }
                            } else if (customer.status == "CANCELLED") {
                                TextButton(onClick = { onReturn(customer.id) }) { Text(if (fa) "بازگردانی" else "Restore") }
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
    if (showForm) CustomerDialog(services, currency, fa, editing, onDismiss = { showForm = false; editing = null }) { id, name, phone, service, amount, duration, appointmentAt, notes ->
        if (id == null) onAdd(name, phone, service, amount, duration, appointmentAt, notes)
        else onEdit(id, name, phone, service, amount, duration, appointmentAt, notes)
        showForm = false
        editing = null
    }
}

@Composable
private fun CustomerDialog(
    services: List<ServiceEntity>,
    currency: String,
    fa: Boolean,
    initial: CustomerEntity?,
    onDismiss: () -> Unit,
    onSave: (Long?, String, String, String, Long, Int, Long, String) -> Unit
) {
    var name by remember(initial?.id) { mutableStateOf(initial?.name.orEmpty()) }
    var phone by remember(initial?.id) { mutableStateOf(initial?.phone.orEmpty()) }
    var service by remember(initial?.id, services) { mutableStateOf(initial?.serviceName ?: services.firstOrNull()?.name.orEmpty()) }
    var amount by remember(initial?.id, services) { mutableStateOf((initial?.price ?: services.firstOrNull()?.price ?: 0).toString()) }
    var duration by remember(initial?.id, services) { mutableStateOf((initial?.durationMinutes ?: services.firstOrNull()?.durationMinutes ?: 30).toString()) }
    var notes by remember(initial?.id) { mutableStateOf(initial?.notes.orEmpty()) }
    var showServices by remember { mutableStateOf(false) }
    var appointmentAt by remember(initial?.id) { mutableStateOf(initial?.appointmentAt ?: System.currentTimeMillis()) }
    val context = LocalContext.current
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (fa) "ثبت مشتری" else "Add customer") },
        text = {
            Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                OutlinedTextField(name, { name = it }, label = { Text(if (fa) "نام مشتری" else "Customer name") }, singleLine = true)
                OutlinedTextField(phone, { phone = it }, label = { Text(if (fa) "تلفن (اختیاری)" else "Phone (optional)") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone))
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
                OutlinedTextField(amount, { amount = it }, label = { Text("${if (fa) "مبلغ" else "Price"} ($currency)") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                OutlinedTextField(duration, { duration = it }, label = { Text(if (fa) "مدت (دقیقه)" else "Duration (minutes)") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                OutlinedTextField(notes, { notes = it }, label = { Text(if (fa) "یادداشت (اختیاری)" else "Notes (optional)") }, minLines = 1)
            }
        },
        confirmButton = {
            TextButton(
                enabled = name.isNotBlank() && (amount.toLongOrNull() ?: -1) >= 0 && (duration.toIntOrNull() ?: 0) > 0,
                onClick = { onSave(initial?.id, name, phone, service, amount.toLong(), duration.toInt(), appointmentAt, notes) }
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
    onExpense: (String, Long, String) -> Unit
) {
    var monthOffset by remember { mutableIntStateOf(0) }
    var expenseDialog by remember { mutableStateOf(false) }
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
    val completed = customers.filter { it.status == "COMPLETED" && (it.completedAt ?: 0L) in from until to }
    val avg = if (completed.isEmpty()) 0L else income / completed.size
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
        Text("${if (fa) "خدمت‌های تکمیل‌شده" else "Completed services"}: ${completed.size}   ·   ${if (fa) "میانگین دریافتی" else "Average"}: ${formatMoney(avg, currency, fa)}", modifier = Modifier.padding(vertical = 10.dp), style = MaterialTheme.typography.bodySmall)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(if (fa) "تراکنش‌ها" else "Transactions", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            Button(onClick = { expenseDialog = true }) { Icon(Icons.Default.Add, null); Text(if (fa) "هزینه" else "Expense") }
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
                    }
                }
            }
        }
    }
    if (expenseDialog) ExpenseDialog(fa, onDismiss = { expenseDialog = false }) { description, amount, category ->
        onExpense(description, amount, category)
        expenseDialog = false
    }
}

@Composable
private fun ExpenseDialog(fa: Boolean, onDismiss: () -> Unit, onSave: (String, Long, String) -> Unit) {
    var description by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(if (fa) "سایر هزینه‌ها" else "Other") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (fa) "ثبت هزینه" else "Add expense") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                OutlinedTextField(description, { description = it }, label = { Text(if (fa) "شرح هزینه" else "Description") }, singleLine = true)
                OutlinedTextField(amount, { amount = it }, label = { Text(if (fa) "مبلغ" else "Amount") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                OutlinedTextField(category, { category = it }, label = { Text(if (fa) "دسته‌بندی" else "Category") }, singleLine = true)
            }
        },
        confirmButton = { TextButton(enabled = description.isNotBlank() && (amount.toLongOrNull() ?: 0) > 0, onClick = { onSave(description, amount.toLong(), category) }) { Text(if (fa) "ذخیره" else "Save") } },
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
    onSave: (String, String, String, String, Boolean) -> Unit,
    onAddService: (String, Long, Int) -> Unit,
    onAddProvider: (String) -> Unit,
    onResetToday: () -> Unit
) {
    var name by remember(business?.name) { mutableStateOf(business?.name.orEmpty()) }
    var category by remember(business?.category) { mutableStateOf(business?.category.orEmpty()) }
    var language by remember(business?.language) { mutableStateOf(business?.language ?: "fa") }
    var theme by remember(business?.characterTheme) { mutableStateOf(business?.characterTheme ?: "people") }
    var animations by remember(business?.animationsEnabled) { mutableStateOf(business?.animationsEnabled ?: true) }
    var serviceDialog by remember { mutableStateOf(false) }
    var providerDialog by remember { mutableStateOf(false) }
    var confirmReset by remember { mutableStateOf(false) }
    Column(modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        Text(if (fa) "تنظیمات" else "Settings", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, modifier = Modifier.padding(vertical = 12.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(9.dp)) {
            item {
                OutlinedTextField(name, { name = it }, label = { Text(if (fa) "نام کسب‌وکار" else "Business name") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                OutlinedTextField(category, { category = it }, label = { Text(if (fa) "نوع شغل (قابل‌تنظیم)" else "Business category") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                Button(onClick = { onSave(name, category, language, theme, animations) }, modifier = Modifier.fillMaxWidth()) { Text(if (fa) "ذخیره تنظیمات" else "Save settings") }
            }
            item { Divider(); Text(if (fa) "زبان" else "Language", fontWeight = FontWeight.Bold) }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(onClick = { language = "fa"; onSave(name, category, language, theme, animations) }) { Text("فارسی") }
                    OutlinedButton(onClick = { language = "en"; onSave(name, category, language, theme, animations) }) { Text("English") }
                }
            }
            item { Divider(); Text(if (fa) "خدمات" else "Services", fontWeight = FontWeight.Bold) }
            items(services, key = { "service-${it.id}" }) { service ->
                Card(Modifier.fillMaxWidth()) {
                    Row(Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(service.name, fontWeight = FontWeight.SemiBold)
                            Text("${formatMoney(service.price, business?.currency ?: "تومان", fa)} · ${service.durationMinutes} ${if (fa) "دقیقه" else "min"}", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
            item { OutlinedButton(onClick = { serviceDialog = true }, modifier = Modifier.fillMaxWidth()) { Icon(Icons.Default.Add, null); Text(if (fa) "افزودن خدمت" else "Add service") } }
            item { Divider(); Text(if (fa) "ارائه‌دهندگان خدمت" else "Service providers", fontWeight = FontWeight.Bold) }
            items(providers, key = { "provider-${it.id}" }) { Text("• ${it.name}", modifier = Modifier.padding(8.dp)) }
            item { OutlinedButton(onClick = { providerDialog = true }, modifier = Modifier.fillMaxWidth()) { Text(if (fa) "افزودن ارائه‌دهنده" else "Add provider") } }
            item { Divider() }
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(if (fa) "انیمیشن صف تصویری" else "Queue animations", modifier = Modifier.weight(1f))
                    Switch(checked = animations, onCheckedChange = {
                        animations = it
                        onSave(name, category, language, theme, animations)
                    })
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(if (fa) "نمای صف" else "Queue theme", modifier = Modifier.weight(1f))
                    TextButton(onClick = {
                        theme = when (theme) { "people" -> "neutral"; "neutral" -> "minimal"; else -> "people" }
                        onSave(name, category, language, theme, animations)
                    }) { Text(when (theme) {
                        "neutral" -> if (fa) "خنثی" else "Neutral"
                        "minimal" -> if (fa) "فهرستی" else "List"
                        else -> if (fa) "شخصیت‌ها" else "Characters"
                    }) }
                }
                Text(if (fa) "واحد پول: تومان (قابل تغییر در نسخهٔ بعد)" else "Currency: Toman (customization planned)", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                TextButton(onClick = { confirmReset = true }) { Text(if (fa) "پاک‌سازی صف امروز" else "Reset today's queue", color = Color(0xFFB24646)) }
                Text(if (fa) "نسخهٔ پشتیبان و بازیابی هنوز در این نسخه موجود نیست." else "Backup and restore are not available in this version.", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
            }
        }
    }
    if (serviceDialog) ServiceDialog(fa, onDismiss = { serviceDialog = false }) { serviceName, price, minutes ->
        onAddService(serviceName, price, minutes); serviceDialog = false
    }
    if (providerDialog) SimpleTextDialog(if (fa) "افزودن ارائه‌دهنده" else "Add provider", if (fa) "نام" else "Name", fa, { providerDialog = false }) {
        onAddProvider(it); providerDialog = false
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
private fun ServiceDialog(fa: Boolean, onDismiss: () -> Unit, onSave: (String, Long, Int) -> Unit) {
    var name by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("0") }
    var duration by remember { mutableStateOf("30") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (fa) "خدمت جدید" else "New service") },
        text = { Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(name, { name = it }, label = { Text(if (fa) "نام خدمت" else "Service name") })
            OutlinedTextField(price, { price = it }, label = { Text(if (fa) "قیمت" else "Price") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
            OutlinedTextField(duration, { duration = it }, label = { Text(if (fa) "مدت به دقیقه" else "Duration in minutes") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
        } },
        confirmButton = { TextButton(enabled = name.isNotBlank() && (price.toLongOrNull() ?: -1) >= 0 && (duration.toIntOrNull() ?: 0) > 0, onClick = { onSave(name, price.toLong(), duration.toInt()) }) { Text(if (fa) "افزودن" else "Add") } },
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
    "WAITING" -> Color(0xFFCA5252)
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
