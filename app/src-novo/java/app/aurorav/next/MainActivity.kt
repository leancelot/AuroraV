package app.aurorav.next

import android.Manifest
import android.app.Activity
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.Drawable
import android.location.LocationManager
import android.net.Uri
import android.os.Bundle
import android.provider.CalendarContract
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import java.net.HttpURLConnection
import java.net.URL
import java.text.Normalizer
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class AppEntry(val label: String, val pkg: String, val cls: String, val icon: Bitmap?) {
    val key: String get() = "$pkg/$cls"
}

private val CardColor = Color(0xF7FBF7F0)
private val Ink = Color(0xFF1D1B16)
private val InkSoft = Color(0xFF5A554B)
private val Accent = Color(0xFFB7791F)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Maior taxa de atualizacao da tela (120 Hz no S23 FE).
        try {
            val modes = display?.supportedModes.orEmpty()
            val best = modes.maxByOrNull { it.refreshRate }
            if (best != null) {
                val attrs = window.attributes
                attrs.preferredDisplayModeId = best.modeId
                window.attributes = attrs
            }
        } catch (_: Exception) { }
        setContent {
            MaterialTheme(colorScheme = lightColorScheme()) { AuroraHome() }
        }
    }
}

private fun loadApps(context: Context): List<AppEntry> {
    val pm = context.packageManager
    val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
    val resolved = pm.queryIntentActivities(intent, PackageManager.MATCH_ALL)
    return resolved.mapNotNull { ri ->
        val ai = ri.activityInfo ?: return@mapNotNull null
        if (ai.packageName == context.packageName) return@mapNotNull null
        AppEntry(
            label = ri.loadLabel(pm).toString(),
            pkg = ai.packageName,
            cls = ai.name,
            icon = drawableToBitmap(ri.loadIcon(pm)),
        )
    }.distinctBy { it.key }
        .sortedBy { normalize(it.label) }
}

private fun drawableToBitmap(d: Drawable?): Bitmap? {
    if (d == null) return null
    return try {
        val size = 96
        val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        d.setBounds(0, 0, size, size)
        d.draw(canvas)
        bmp
    } catch (_: Exception) { null }
}

fun normalize(s: String): String =
    Normalizer.normalize(s.lowercase(Locale.ROOT), Normalizer.Form.NFD)
        .replace(Regex("\\p{Mn}+"), "")

private fun launchApp(context: Context, app: AppEntry) {
    try {
        val intent = Intent(Intent.ACTION_MAIN)
            .addCategory(Intent.CATEGORY_LAUNCHER)
            .setComponent(ComponentName(app.pkg, app.cls))
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)
        context.startActivity(intent)
    } catch (_: Exception) { }
}

private class FavoritesStore(context: Context) {
    private val prefs = context.getSharedPreferences("aurora_novo", Context.MODE_PRIVATE)
    fun load(): List<String> =
        prefs.getString("favorites", null)?.split("\n")?.filter { it.isNotBlank() } ?: emptyList()
    fun save(keys: List<String>) {
        prefs.edit().putString("favorites", keys.joinToString("\n")).apply()
    }
    fun isFirstRun(): Boolean = !prefs.contains("favorites")
}

private data class NextEvent(val title: String, val begin: Long)

private fun nextEvent(context: Context): NextEvent? {
    if (ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CALENDAR)
        != PackageManager.PERMISSION_GRANTED
    ) return null
    return try {
        val now = System.currentTimeMillis()
        val uri = CalendarContract.Instances.CONTENT_URI.buildUpon()
            .appendPath(now.toString())
            .appendPath((now + 7L * 24 * 3600 * 1000).toString())
            .build()
        context.contentResolver.query(
            uri,
            arrayOf(CalendarContract.Instances.TITLE, CalendarContract.Instances.BEGIN),
            null, null, CalendarContract.Instances.BEGIN + " ASC",
        )?.use { c ->
            if (c.moveToFirst()) NextEvent(c.getString(0) ?: "Compromisso", c.getLong(1)) else null
        }
    } catch (_: Exception) { null }
}

/** Clima via Open-Meteo (gratuito, sem chave). So com localizacao concedida. */
private suspend fun fetchWeather(context: Context): String? = withContext(Dispatchers.IO) {
    try {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION)
            != PackageManager.PERMISSION_GRANTED
        ) return@withContext null
        val lm = context.getSystemService(LocationManager::class.java) ?: return@withContext null
        val loc = listOf(LocationManager.NETWORK_PROVIDER, LocationManager.GPS_PROVIDER, LocationManager.PASSIVE_PROVIDER)
            .firstNotNullOfOrNull { p -> try { lm.getLastKnownLocation(p) } catch (_: Exception) { null } }
            ?: return@withContext null
        val url = URL(
            "https://api.open-meteo.com/v1/forecast?latitude=${loc.latitude}&longitude=${loc.longitude}" +
                "&current=temperature_2m,weather_code&timezone=auto"
        )
        val conn = url.openConnection() as HttpURLConnection
        conn.connectTimeout = 6000; conn.readTimeout = 6000
        val body = conn.inputStream.bufferedReader().readText()
        val temp = Regex(""""temperature_2m":\s*(-?[\d.]+)""").find(body)?.groupValues?.get(1)?.toDoubleOrNull()
        val code = Regex(""""weather_code":\s*(\d+)""").find(body)?.groupValues?.get(1)?.toIntOrNull()
        if (temp == null) null else "${temp.toInt()}° · ${weatherLabel(code)}"
    } catch (_: Exception) { null }
}

private fun weatherLabel(code: Int?): String = when (code) {
    0 -> "céu limpo"; 1, 2 -> "parcialmente nublado"; 3 -> "nublado"
    45, 48 -> "névoa"; in 51..57 -> "garoa"; in 61..67 -> "chuva"
    in 71..77 -> "neve"; in 80..82 -> "pancadas de chuva"; in 95..99 -> "trovoada"
    else -> "clima"
}

@Composable
private fun AuroraHome() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var apps by remember { mutableStateOf<List<AppEntry>>(emptyList()) }
    val favorites = remember { mutableStateListOf<String>() }
    var drawerOpen by remember { mutableStateOf(false) }
    var drawerLetter by remember { mutableStateOf<String?>(null) }
    var menuApp by remember { mutableStateOf<AppEntry?>(null) }
    var now by remember { mutableStateOf(Date()) }
    var event by remember { mutableStateOf<NextEvent?>(null) }
    var weather by remember { mutableStateOf<String?>(null) }
    var permTick by remember { mutableStateOf(0) }

    val permLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permTick++ }

    LaunchedEffect(Unit) {
        val loaded = withContext(Dispatchers.IO) { loadApps(context) }
        apps = loaded
        val store = FavoritesStore(context)
        if (store.isFirstRun()) {
            val preferred = listOf("telefone", "camera", "chrome", "gmail", "whatsapp")
            val picks = preferred.mapNotNull { p ->
                loaded.firstOrNull { normalize(it.label).contains(p) }
            }.map { it.key }
            favorites.addAll(picks.ifEmpty { loaded.take(5).map { it.key } })
            store.save(favorites)
        } else {
            favorites.addAll(store.load().filter { k -> loaded.any { it.key == k } })
        }
    }
    LaunchedEffect(permTick) {
        event = withContext(Dispatchers.IO) { nextEvent(context) }
        weather = fetchWeather(context)
    }
    LaunchedEffect(Unit) {
        while (true) {
            now = Date()
            val cal = Calendar.getInstance()
            delay((60 - cal.get(Calendar.SECOND)) * 1000L + 50)
        }
    }

    val favoriteApps = favorites.mapNotNull { k -> apps.firstOrNull { it.key == k } }

    BoxWithConstraints(Modifier.fillMaxSize()) {
        val screenW = maxWidth
        // Coluna estreita a esquerda, como na ilustracao aprovada.
        Column(
            Modifier
                .statusBarsPadding()
                .padding(start = screenW * 0.07f, top = 56.dp)
                .width(screenW * 0.62f)
                .pointerInput(Unit) {
                    var total = 0f
                    detectVerticalDragGestures(
                        onDragStart = { total = 0f },
                        onVerticalDrag = { _, drag -> total += drag },
                        onDragEnd = { if (total < -60f) drawerOpen = true },
                    )
                }
        ) {
            HojeCard(
                now = now,
                weather = weather,
                event = event,
                onTapClock = {
                    try {
                        context.startActivity(
                            Intent(android.provider.AlarmClock.ACTION_SHOW_ALARMS)
                                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        )
                    } catch (_: Exception) { }
                },
                onTapDate = {
                    permLauncher.launch(
                        arrayOf(Manifest.permission.READ_CALENDAR, Manifest.permission.ACCESS_COARSE_LOCATION)
                    )
                },
            )
            Spacer(Modifier.height(14.dp))
            FavoritosCard(
                favorites = favoriteApps,
                onOpen = { launchApp(context, it) },
                onLongPress = { menuApp = it },
            )
        }

        AlphabetRail(
            modifier = Modifier.align(Alignment.CenterEnd).padding(end = 10.dp),
            onLetter = { letter -> drawerLetter = letter; drawerOpen = true },
        )

        AnimatedVisibility(
            visible = drawerOpen,
            enter = slideInVertically(spring(stiffness = Spring.StiffnessMediumLow)) { it / 3 } + fadeIn(),
            exit = slideOutVertically(spring(stiffness = Spring.StiffnessMediumLow)) { it / 3 } + fadeOut(),
        ) {
            Drawer(
                apps = apps,
                favorites = favorites,
                initialLetter = drawerLetter,
                onClose = { drawerOpen = false; drawerLetter = null },
                onOpen = { app -> drawerOpen = false; launchApp(context, app) },
                onLongPress = { menuApp = it },
            )
        }
    }

    menuApp?.let { app ->
        val isFav = favorites.contains(app.key)
        AlertDialog(
            onDismissRequest = { menuApp = null },
            title = { Text(app.label) },
            text = { Text(if (isFav) "Remover dos favoritos?" else "Adicionar aos favoritos?") },
            confirmButton = {
                TextButton(onClick = {
                    if (isFav) favorites.remove(app.key) else favorites.add(app.key)
                    FavoritesStore(context).save(favorites)
                    menuApp = null
                }) { Text(if (isFav) "Remover" else "Favoritar") }
            },
            dismissButton = {
                Row {
                    TextButton(onClick = {
                        menuApp = null
                        try {
                            context.startActivity(
                                Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
                                    .setData(Uri.parse("package:${app.pkg}"))
                                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            )
                        } catch (_: Exception) { }
                    }) { Text("Detalhes") }
                    TextButton(onClick = { menuApp = null }) { Text("Cancelar") }
                }
            },
        )
    }
}

@Composable
private fun CardSurface(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Box(
        modifier
            .clip(RoundedCornerShape(28.dp))
            .background(CardColor)
            .border(1.dp, Color.White.copy(alpha = 0.65f), RoundedCornerShape(28.dp))
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) { content() }
}

@Composable
private fun HojeCard(
    now: Date,
    weather: String?,
    event: NextEvent?,
    onTapClock: () -> Unit,
    onTapDate: () -> Unit,
) {
    val ptBr = Locale("pt", "BR")
    val time = SimpleDateFormat("HH:mm", ptBr).format(now)
    val date = SimpleDateFormat("EEE, d 'de' MMM", ptBr).format(now)
    CardSurface(Modifier.fillMaxWidth()) {
        Column {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
                Text("Hoje", color = Ink, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.weight(1f))
                if (weather != null) {
                    Text(weather, color = InkSoft, fontSize = 12.sp)
                }
            }
            Text(
                time,
                color = Ink,
                fontSize = 40.sp,
                fontWeight = FontWeight.Light,
                modifier = Modifier.clickable { onTapClock() },
            )
            Text(
                date,
                color = InkSoft,
                fontSize = 13.sp,
                modifier = Modifier.clickable { onTapDate() },
            )
            if (event != null) {
                Spacer(Modifier.height(8.dp))
                val whenText = SimpleDateFormat("HH:mm", ptBr).format(Date(event.begin))
                Text(
                    "Próx.: ${event.title} · $whenText",
                    color = InkSoft,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun FavoritosCard(
    favorites: List<AppEntry>,
    onOpen: (AppEntry) -> Unit,
    onLongPress: (AppEntry) -> Unit,
) {
    CardSurface(Modifier.fillMaxWidth()) {
        Column {
            Text("Favoritos", color = Ink, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(6.dp))
            if (favorites.isEmpty()) {
                Text(
                    "Deslize pra cima e segure um app pra favoritar.",
                    color = InkSoft, fontSize = 13.sp,
                )
            }
            favorites.forEach { app ->
                AppRow(app, onOpen, onLongPress)
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun AppRow(
    app: AppEntry,
    onOpen: (AppEntry) -> Unit,
    onLongPress: (AppEntry) -> Unit,
) {
    var pressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        if (pressed) 0.985f else 1f,
        spring(stiffness = Spring.StiffnessHigh),
        label = "press",
    )
    Row(
        Modifier
            .fillMaxWidth()
            .scale(scale)
            .clip(RoundedCornerShape(14.dp))
            .combinedClickable(
                onClick = { onOpen(app) },
                onLongClick = { onLongPress(app) },
            )
            .padding(vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (app.icon != null) {
            Image(app.icon.asImageBitmap(), contentDescription = null, Modifier.size(26.dp))
        } else {
            Box(Modifier.size(26.dp).clip(RoundedCornerShape(7.dp)).background(Accent.copy(alpha = 0.25f)))
        }
        Spacer(Modifier.width(14.dp))
        Text(app.label, color = Ink, fontSize = 16.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun AlphabetRail(modifier: Modifier = Modifier, onLetter: (String) -> Unit) {
    val letters = remember { ('A'..'Z').map { it.toString() } + "#" }
    var active by remember { mutableStateOf<String?>(null) }
    Column(
        modifier.pointerInput(letters) {
            detectDragGestures(
                onDragStart = { offset ->
                    val idx = (offset.y / size.height * letters.size).toInt().coerceIn(0, letters.lastIndex)
                    active = letters[idx]; onLetter(letters[idx])
                },
                onDrag = { change, _ ->
                    val idx = (change.position.y / size.height * letters.size).toInt().coerceIn(0, letters.lastIndex)
                    if (letters[idx] != active) { active = letters[idx]; onLetter(letters[idx]) }
                },
                onDragEnd = { active = null },
                onDragCancel = { active = null },
            )
        },
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        letters.forEach { letter ->
            val isActive = letter == active
            Text(
                letter,
                color = Color.White.copy(alpha = if (isActive) 1f else 0.75f),
                fontSize = if (isActive) 15.sp else 11.sp,
                fontWeight = if (isActive) FontWeight.Bold else FontWeight.Normal,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { onLetter(letter) }
                    .padding(horizontal = 6.dp, vertical = 1.dp),
            )
        }
    }
}

@Composable
private fun Drawer(
    apps: List<AppEntry>,
    favorites: List<String>,
    initialLetter: String?,
    onClose: () -> Unit,
    onOpen: (AppEntry) -> Unit,
    onLongPress: (AppEntry) -> Unit,
) {
    var query by remember { mutableStateOf("") }
    val focus = remember { FocusRequester() }
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val filtered = remember(apps, query) {
        if (query.isBlank()) apps
        else {
            val q = normalize(query)
            apps.filter { normalize(it.label).contains(q) }
                .sortedBy { if (normalize(it.label).startsWith(q)) 0 else 1 }
        }
    }
    val grouped = remember(filtered) {
        filtered.groupBy { app ->
            val first = normalize(app.label).firstOrNull()?.uppercaseChar()
            if (first != null && first in 'A'..'Z') first.toString() else "#"
        }.toSortedMap()
    }
    // Indice plano (cabecalhos + apps) pra rolar ate a letra.
    val flatIndex = remember(grouped) {
        val map = mutableMapOf<String, Int>()
        var i = 0
        grouped.forEach { (letter, list) -> map[letter] = i; i += 1 + list.size }
        map
    }
    LaunchedEffect(initialLetter, grouped) {
        val idx = initialLetter?.let { flatIndex[it] }
        if (idx != null) listState.scrollToItem(idx)
    }
    LaunchedEffect(Unit) { try { focus.requestFocus() } catch (_: Exception) { } }

    BoxWithConstraints(Modifier.fillMaxSize().background(Color(0xE610131F))) {
        val screenW = maxWidth
        Column(
            Modifier
                .statusBarsPadding()
                .padding(start = screenW * 0.07f, end = screenW * 0.16f, top = 40.dp)
                .fillMaxHeight()
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Buscar app", color = Color.White.copy(alpha = 0.6f)) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = {
                    filtered.firstOrNull()?.let(onOpen)
                }),
                modifier = Modifier.fillMaxWidth().focusRequester(focus),
            )
            Spacer(Modifier.height(10.dp))
            LazyColumn(state = listState, modifier = Modifier.weight(1f)) {
                grouped.forEach { (letter, list) ->
                    item(key = "h-$letter") {
                        Text(
                            letter,
                            color = Accent,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(vertical = 8.dp),
                        )
                    }
                    items(list, key = { it.key }) { app ->
                        DrawerRow(app, favorites.contains(app.key), onOpen, onLongPress)
                    }
                }
            }
            TextButton(onClick = onClose) { Text("Voltar", color = Color.White) }
            Spacer(Modifier.height(24.dp))
        }
        AlphabetRail(
            modifier = Modifier.align(Alignment.CenterEnd).padding(end = 10.dp),
            onLetter = { letter ->
                query = ""
                flatIndex[letter]?.let { idx -> scope.launch { listState.animateScrollToItem(idx) } }
            },
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun DrawerRow(
    app: AppEntry,
    isFavorite: Boolean,
    onOpen: (AppEntry) -> Unit,
    onLongPress: (AppEntry) -> Unit,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .combinedClickable(onClick = { onOpen(app) }, onLongClick = { onLongPress(app) })
            .padding(vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (app.icon != null) {
            Image(app.icon.asImageBitmap(), contentDescription = null, Modifier.size(26.dp))
        } else {
            Box(Modifier.size(26.dp).clip(RoundedCornerShape(7.dp)).background(Accent.copy(alpha = 0.35f)))
        }
        Spacer(Modifier.width(14.dp))
        Text(app.label, color = Color.White, fontSize = 16.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        if (isFavorite) {
            Spacer(Modifier.width(8.dp))
            Text("★", color = Accent, fontSize = 12.sp)
        }
    }
}
