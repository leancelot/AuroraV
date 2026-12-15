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
import android.app.ActivityManager
import android.location.LocationManager
import android.net.Uri
import android.os.Bundle
import android.os.PowerManager
import android.provider.CalendarContract
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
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

/**
 * Animacoes de vidro liquido: deformacao elastica (squash & stretch) com
 * mola interrompivel, sempre na camada de desenho (graphicsLayer), sem
 * recompor a arvore a cada quadro. Em aparelho fraco/economia de bateria,
 * [reduced] troca as molas por movimento seco, sem overshoot nem brilho.
 */
private object AuroraPerf { var reduced = false }

private fun glassSpring(): AnimationSpec<Float> =
    if (AuroraPerf.reduced) spring(dampingRatio = 1f, stiffness = 520f)
    else spring(dampingRatio = 0.62f, stiffness = 380f)

private fun pressSpring(): AnimationSpec<Float> =
    if (AuroraPerf.reduced) spring(dampingRatio = 1f, stiffness = 900f)
    else spring(dampingRatio = 0.52f, stiffness = 720f)

/** Comprime ao pressionar e volta esticando um pouco, como vidro flexivel. */
@Composable
private fun Modifier.glassSquash(pressed: Boolean, squashY: Float = 0.93f): Modifier {
    val sx = animateFloatAsState(if (pressed) 0.975f else 1f, pressSpring(), label = "glassSx")
    val sy = animateFloatAsState(if (pressed) squashY else 1f, pressSpring(), label = "glassSy")
    return graphicsLayer { scaleX = sx.value; scaleY = sy.value }
}

/** Entrada elastica: nasce comprimido e estica ate o tamanho final. */
@Composable
private fun Modifier.glassEntrance(delayMs: Int = 0): Modifier {
    val p = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        if (delayMs > 0) delay(delayMs.toLong())
        p.animateTo(1f, glassSpring())
    }
    return graphicsLayer {
        val v = p.value
        alpha = v.coerceIn(0f, 1f)
        scaleX = 0.97f + 0.03f * v
        scaleY = 0.82f + 0.18f * v
        translationY = (1f - v) * 36f
        transformOrigin = TransformOrigin(0.5f, 0f)
    }
}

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
        AuroraPerf.reduced = try {
            val pm = getSystemService(PowerManager::class.java)
            val am = getSystemService(ActivityManager::class.java)
            (pm?.isPowerSaveMode == true) || (am?.isLowRamDevice == true)
        } catch (_: Exception) { false }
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
    var drawerMounted by remember { mutableStateOf(false) }
    val drawerProgress = remember { Animatable(0f) }
    LaunchedEffect(drawerOpen) {
        if (drawerOpen) {
            drawerMounted = true
            drawerProgress.animateTo(1f, glassSpring())
        } else if (drawerMounted) {
            drawerProgress.animateTo(0f, glassSpring())
            drawerMounted = false
        }
    }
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
        val screenH = maxHeight
        val density = LocalDensity.current
        // 0.3.0: proporcoes medidas da ilustracao aprovada
        // (aurora-v-layout-aprovado-cards-ajustados): cards com ~78% da
        // largura, margem esquerda ~7%, Hoje ~28% da altura, vao ~2%,
        // Favoritos ~48%, margem inferior ~8%. Trilho A-Z a direita
        // dentro de pilula clara translucida encostada na borda.
        val sideGap = screenW * 0.07f
        val cardWidth = screenW * 0.78f
        var hojeTopY by remember { mutableStateOf(0) }
        var favBottomY by remember { mutableStateOf(0) }
        val columnCenterY = (hojeTopY + favBottomY) / 2
        var railHeight by remember { mutableStateOf(0) }
        Column(
            Modifier
                .graphicsLayer {
                    // A home comprime, recua e SOME de verdade enquanto a
                    // gaveta estica por cima (sem fantasma atras da lista).
                    val v = drawerProgress.value
                    scaleX = 1f - 0.02f * v
                    scaleY = 1f - 0.045f * v
                    alpha = (1f - v * 1.6f).coerceIn(0f, 1f)
                    translationY = -26f * v
                    transformOrigin = TransformOrigin(0.5f, 0f)
                }
                .statusBarsPadding()
                .padding(start = sideGap, top = screenH * 0.02f)
                .width(cardWidth)
                .height(screenH * 0.78f)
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
                modifier = Modifier.width(cardWidth)
                    .height(screenH * 0.28f)
                    .onGloballyPositioned { hojeTopY = it.positionInParent().y.toInt() }
                    .glassEntrance(0),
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
            Spacer(Modifier.height(screenH * 0.02f))
            FavoritosCard(
                modifier = Modifier.width(cardWidth)
                    .weight(1f)
                    .onGloballyPositioned {
                        favBottomY = (it.positionInParent().y + it.size.height).toInt()
                    }
                    .glassEntrance(90),
                favorites = favoriteApps,
                onOpen = { launchApp(context, it) },
                onLongPress = { menuApp = it },
            )
        }

        // Trilho da home some junto com ela; a gaveta tem o seu proprio.
        if (!drawerMounted) {
            AlphabetRail(
                pill = true,
                // Pilula clara translucida encostada na borda direita,
                // centrada verticalmente na coluna de cards.
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(end = 4.dp)
                    .width(28.dp)
                    .height(screenH * 0.56f)
                    .onSizeChanged { railHeight = it.height }
                    .offset(y = with(density) {
                        (columnCenterY - railHeight / 2).coerceAtLeast(0).toDp()
                    }),
                onLetter = { letter -> drawerLetter = letter; drawerOpen = true },
            )
        }

        if (drawerMounted) {
            // Veu opaco atras da gaveta: cobre a foto e a home por completo,
            // pra nenhum texto vazar atras da lista durante/depois da animacao.
            Box(
                Modifier
                    .fillMaxSize()
                    .graphicsLayer { alpha = (drawerProgress.value * 1.8f).coerceIn(0f, 1f) }
                    .background(
                        Brush.verticalGradient(
                            listOf(Color(0xFF141826), Color(0xFF0D1019), Color(0xFF0A0C13))
                        )
                    )
            )
            Box(
                Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        // Gaveta nasce comprimida embaixo e estica como vidro.
                        val v = drawerProgress.value
                        alpha = v.coerceIn(0f, 1f)
                        scaleX = 0.96f + 0.04f * v
                        scaleY = 0.86f + 0.14f * v
                        translationY = (1f - v) * 110f
                        transformOrigin = TransformOrigin(0.5f, 1f)
                    }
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
    }

    menuApp?.let { app ->
        val isFav = favorites.contains(app.key)
        Dialog(
            onDismissRequest = { menuApp = null },
            properties = DialogProperties(usePlatformDefaultWidth = false),
        ) {
            val p = remember { Animatable(0f) }
            LaunchedEffect(Unit) { p.animateTo(1f, glassSpring()) }
            CardSurface(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 28.dp)
                    .graphicsLayer {
                        val v = p.value
                        alpha = v.coerceIn(0f, 1f)
                        scaleX = 0.94f + 0.06f * v
                        scaleY = 0.84f + 0.16f * v
                        transformOrigin = TransformOrigin(0.5f, 0.5f)
                    }
            ) {
                Column {
                    Text(app.label, color = Ink, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        if (isFav) "Remover dos favoritos?" else "Adicionar aos favoritos?",
                        color = InkSoft, fontSize = 14.sp,
                    )
                    Spacer(Modifier.height(14.dp))
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        TextButton(onClick = {
                            menuApp = null
                            try {
                                context.startActivity(
                                    Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
                                        .setData(Uri.parse("package:${app.pkg}"))
                                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                )
                            } catch (_: Exception) { }
                        }) { Text("Detalhes", color = InkSoft) }
                        Spacer(Modifier.weight(1f))
                        TextButton(onClick = { menuApp = null }) { Text("Cancelar", color = InkSoft) }
                        TextButton(onClick = {
                            if (isFav) favorites.remove(app.key) else favorites.add(app.key)
                            FavoritesStore(context).save(favorites)
                            menuApp = null
                        }) { Text(if (isFav) "Remover" else "Favoritar", color = Accent) }
                    }
                }
            }
        }
    }
}

@Composable
private fun CardSurface(
    modifier: Modifier = Modifier,
    fillContent: Boolean = false,
    content: @Composable () -> Unit,
) {
    val shape = RoundedCornerShape(28.dp)
    Box(
        modifier
            .shadow(14.dp, shape, clip = false)
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFAFFFFFF), CardColor, Color(0xF2F1EADD))
                )
            )
            // Borda luminosa fina: clara em cima, quase some embaixo.
            .border(
                1.dp,
                Brush.verticalGradient(
                    listOf(
                        Color.White.copy(alpha = 0.95f),
                        Color.White.copy(alpha = 0.30f),
                        Accent.copy(alpha = 0.16f),
                    )
                ),
                shape,
            )
    ) {
        if (!AuroraPerf.reduced) {
            // Brilho especular sutil descendo do topo, como luz no vidro.
            Box(
                Modifier
                    .matchParentSize()
                    .background(
                        Brush.verticalGradient(
                            0f to Color.White.copy(alpha = 0.38f),
                            0.42f to Color.Transparent,
                        )
                    )
            )
        }
        Box(
            (if (fillContent) Modifier.fillMaxSize() else Modifier)
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) { content() }
    }
}

@Composable
private fun HojeCard(
    modifier: Modifier = Modifier,
    now: Date,
    weather: String?,
    event: NextEvent?,
    onTapClock: () -> Unit,
    onTapDate: () -> Unit,
) {
    val ptBr = Locale("pt", "BR")
    val time = SimpleDateFormat("HH:mm", ptBr).format(now)
    // Data por extenso e centralizada, como na ilustracao:
    // "Terca-feira, 26 de agosto".
    val date = SimpleDateFormat("EEEE, d 'de' MMMM", ptBr).format(now)
        .replaceFirstChar { it.uppercase(ptBr) }
    // Clima "12\u00b0 \u00b7 nevoa" -> temperatura + condicao pequena.
    val temp = weather?.substringBefore(" \u00b7")?.trim()
    val condition = weather?.substringAfter(" \u00b7", "")?.trim()?.ifBlank { null }
    CardSurface(modifier.fillMaxWidth(), fillContent = true) {
        Column(Modifier.fillMaxSize()) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
                Text("Hoje", color = Ink, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.weight(1f))
                if (temp != null) {
                    Column(horizontalAlignment = Alignment.End) {
                        Text("\u2601 $temp", color = Ink, fontSize = 15.sp)
                        if (condition != null) {
                            Text(condition, color = InkSoft, fontSize = 10.sp)
                        }
                    }
                }
            }
            Spacer(Modifier.weight(1f))
            // Relogio digital grande CENTRALIZADO, data fina embaixo.
            val clockInteraction = remember { MutableInteractionSource() }
            val clockPressed by clockInteraction.collectIsPressedAsState()
            Text(
                time,
                color = Ink,
                fontSize = 52.sp,
                fontWeight = FontWeight.Normal,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .glassSquash(clockPressed, squashY = 0.95f)
                    .clickable(interactionSource = clockInteraction, indication = null) { onTapClock() },
            )
            val dateInteraction = remember { MutableInteractionSource() }
            val datePressed by dateInteraction.collectIsPressedAsState()
            Text(
                date,
                color = InkSoft,
                fontSize = 14.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .glassSquash(datePressed, squashY = 0.92f)
                    .clickable(interactionSource = dateInteraction, indication = null) { onTapDate() },
            )
            Spacer(Modifier.weight(1f))
            // Divisoria fina e proximo compromisso a esquerda na base,
            // mantendo a altura/proporcao mesmo sem dado (sem dado falso).
            Box(Modifier.fillMaxWidth().height(1.dp).background(Ink.copy(alpha = 0.14f)))
            Spacer(Modifier.height(8.dp))
            if (event != null) {
                val whenText = SimpleDateFormat("HH:mm", ptBr).format(Date(event.begin))
                Text(
                    "Pr\u00f3x.: ${event.title}",
                    color = Ink, fontSize = 13.sp, maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(whenText, color = InkSoft, fontSize = 12.sp)
            } else {
                Text(
                    "Pr\u00f3x.: toque na data",
                    color = InkSoft, fontSize = 13.sp, maxLines = 1,
                )
                Text("pra ver compromissos e clima", color = InkSoft, fontSize = 12.sp)
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun FavoritosCard(
    modifier: Modifier = Modifier,
    favorites: List<AppEntry>,
    onOpen: (AppEntry) -> Unit,
    onLongPress: (AppEntry) -> Unit,
) {
    CardSurface(modifier.fillMaxWidth(), fillContent = true) {
        Column(Modifier.fillMaxSize()) {
            Text("Favoritos", color = Ink, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            if (favorites.isEmpty()) {
                Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Text(
                        "Deslize pra cima e segure um app pra favoritar.",
                        color = InkSoft, fontSize = 15.sp,
                    )
                }
            } else {
                // Linhas distribuidas pela altura toda do card grande,
                // em vez de apertadas no topo.
                Column(
                    Modifier.weight(1f).fillMaxWidth(),
                    verticalArrangement = Arrangement.SpaceEvenly,
                ) {
                    favorites.forEach { app ->
                        AppRow(app, onOpen, onLongPress)
                    }
                }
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
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    Row(
        Modifier
            .fillMaxWidth()
            .glassSquash(pressed)
            .clip(RoundedCornerShape(14.dp))
            .combinedClickable(
                interactionSource = interaction,
                indication = null,
                onClick = { onOpen(app) },
                onLongClick = { onLongPress(app) },
            )
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (app.icon != null) {
            // Icone pequeno monocromatico (tinta escura), como o icone de
            // linha da ilustracao; sem liquid glass nos icones.
            Image(
                app.icon.asImageBitmap(),
                contentDescription = null,
                Modifier.size(22.dp),
                colorFilter = ColorFilter.tint(Ink.copy(alpha = 0.82f)),
            )
        } else {
            Box(Modifier.size(22.dp).clip(RoundedCornerShape(6.dp)).background(Ink.copy(alpha = 0.18f)))
        }
        Spacer(Modifier.width(14.dp))
        Text(app.label, color = Ink, fontSize = 16.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun AlphabetRail(modifier: Modifier = Modifier, pill: Boolean = false, onLetter: (String) -> Unit) {
    val letters = remember { ('A'..'Z').map { it.toString() } + "#" }
    var activeIndex by remember { mutableStateOf(-1) }
    val haptics = LocalHapticFeedback.current
    fun pick(idx: Int) {
        if (idx != activeIndex) {
            activeIndex = idx
            if (!AuroraPerf.reduced) {
                try { haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove) } catch (_: Exception) { }
            }
            onLetter(letters[idx])
        }
    }
    Column(
        modifier
            .then(
                if (pill) Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.White.copy(alpha = 0.55f))
                    .border(1.dp, Color.White.copy(alpha = 0.65f), RoundedCornerShape(16.dp))
                    .padding(vertical = 8.dp)
                else Modifier
            )
            .pointerInput(letters) {
            detectDragGestures(
                onDragStart = { offset ->
                    pick((offset.y / size.height * letters.size).toInt().coerceIn(0, letters.lastIndex))
                },
                onDrag = { change, _ ->
                    pick((change.position.y / size.height * letters.size).toInt().coerceIn(0, letters.lastIndex))
                },
                onDragEnd = { activeIndex = -1 },
                onDragCancel = { activeIndex = -1 },
            )
        },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = if (pill) Arrangement.SpaceEvenly else Arrangement.Top,
    ) {
        letters.forEachIndexed { index, letter ->
            val dist = if (activeIndex < 0) 99 else kotlin.math.abs(index - activeIndex)
            // Letra sob o polegar amplia; vizinhas acompanham, como lupa de vidro.
            val target = when (dist) { 0 -> 1.65f; 1 -> 1.28f; 2 -> 1.12f; else -> 1f }
            val letterScale = animateFloatAsState(target, pressSpring(), label = "letter")
            val isActive = dist == 0
            Text(
                letter,
                color = if (pill) Ink.copy(alpha = if (isActive) 1f else 0.72f) else Color.White.copy(alpha = if (isActive) 1f else 0.75f),
                fontSize = 11.sp,
                fontWeight = if (isActive) FontWeight.Bold else FontWeight.Normal,
                modifier = Modifier
                    .graphicsLayer { scaleX = letterScale.value; scaleY = letterScale.value }
                    .clip(RoundedCornerShape(10.dp))
                    .then(
                        if (isActive) Modifier
                            .background(if (pill) Ink.copy(alpha = 0.10f) else Color.White.copy(alpha = 0.22f))
                            .border(1.dp, if (pill) Ink.copy(alpha = 0.25f) else Color.White.copy(alpha = 0.55f), RoundedCornerShape(10.dp))
                        else Modifier
                    )
                    .clickable { pick(index); activeIndex = -1 }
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
    var searchFocused by remember { mutableStateOf(false) }
    val keyboard = LocalSoftwareKeyboardController.current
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

    // Fundo proprio, opaco e legivel (vidro fosco escuro): a gaveta cobre a
    // tela inteira, sem foto nem home vazando atras da lista.
    BoxWithConstraints(
        Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF161B2B), Color(0xFF10131F), Color(0xFF0B0E16))
                )
            )
    ) {
        val screenW = maxWidth
        Column(
            Modifier
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
                .padding(start = screenW * 0.07f, end = screenW * 0.16f, top = 28.dp)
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
                shape = RoundedCornerShape(18.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color.White.copy(alpha = 0.75f),
                    unfocusedBorderColor = Color.White.copy(alpha = 0.28f),
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedContainerColor = Color.White.copy(alpha = 0.10f),
                    unfocusedContainerColor = Color.White.copy(alpha = 0.07f),
                    cursorColor = Accent,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .onFocusChanged { searchFocused = it.isFocused }
                    .glassSquash(searchFocused, squashY = 1.06f)
                    .focusRequester(focus),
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
            TextButton(onClick = { keyboard?.hide(); onClose() }) { Text("Voltar", color = Color.White) }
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
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    Row(
        Modifier
            .fillMaxWidth()
            .glassSquash(pressed)
            .clip(RoundedCornerShape(14.dp))
            .combinedClickable(
                interactionSource = interaction,
                indication = null,
                onClick = { onOpen(app) },
                onLongClick = { onLongPress(app) },
            )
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
