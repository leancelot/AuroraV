package app.aurorav.next

import android.Manifest
import android.app.Activity
import android.content.ComponentName
import android.content.ContentUris
import android.content.Context
import android.content.Intent
import android.content.pm.LauncherApps
import android.content.pm.PackageManager
import android.content.pm.ShortcutInfo
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path as AndroidPath
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Color as AndroidColor
import android.graphics.Rect
import android.graphics.drawable.Drawable
import android.app.ActivityManager
import android.app.PendingIntent
import android.app.WallpaperManager
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import androidx.core.app.NotificationManagerCompat
import android.location.LocationManager
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.net.Uri
import android.os.Bundle
import android.os.Process
import android.os.PowerManager
import android.provider.AlarmClock
import android.provider.CalendarContract
import android.provider.ContactsContract
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.LinearEasing
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Typography
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.text.TextStyle
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.zIndex
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect as ComposeRect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.input.pointer.PointerEventPass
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
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.text.Normalizer
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import org.json.JSONArray
import org.json.JSONObject

data class AppEntry(val label: String, val norm: String, val pkg: String, val cls: String, val icon: ImageBitmap?) {
    val key: String get() = "$pkg/$cls"
}

// Veu do vidro (0.3.2): o wallpaper desfocado vai clipado dentro do
// card (GlassBackdrop); sem ele, o fallback claro mantem o texto legivel.
// No modo tela inteira (0.7.0) a folha e escura e o texto clareia;
// nas outras superficies (configuracoes/popup/pasta) volta ao escuro.
private val Ink: Color get() = if (AuroraPerf.darkSheet) Color(0xFFF7F2E7) else Color(0xFF1D1B16)
private val InkSoft: Color get() = if (AuroraPerf.darkSheet) Color(0xFFCFC8B8) else Color(0xFF5A554B)
private val Accent: Color get() = if (AuroraPerf.darkSheet) Color(0xFFF2C46D) else Color(0xFFB7791F)

/**
 * Animacoes de vidro liquido: deformacao elastica (squash & stretch) com
 * mola interrompivel, sempre na camada de desenho (graphicsLayer), sem
 * recompor a arvore a cada quadro. Em aparelho fraco/economia de bateria,
 * [reduced] troca as molas por movimento seco, sem overshoot nem brilho.
 */
private object AuroraPerf {
    var reduced = false
    // Configuracoes ao vivo (0.6.0)
    var elastic = 1 // 0 desligado, 1 sutil, 2 normal
    var reduceMotion = false
    var haptics = true
    var glassVeil = 0.22f // veu claro padrao (calibracao 0.8.0); slider modula em torno dele
    var darkSheet = false // modo tela inteira (0.7.0)
    var appFont = 18f // fonte de favoritos/apps em sp (0.7.0)
    var glassShine = true // brilho vivo do vidro (0.7.0)
    var glassSounds = false // sons de vidro (1.0.0), desligados por padrao
    val motionOff: Boolean get() = reduced || reduceMotion || elastic == 0
}

/** Tique fino (0.8.0), respeitando o toggle de haptica. */
@Composable
private fun rememberHapticTick(): () -> Unit {
    val haptics = LocalHapticFeedback.current
    return {
        if (AuroraPerf.haptics) try {
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        } catch (_: Exception) { }
    }
}

/**
 * Sons de vidro (1.0.0): tilintar curto sintetizado na hora (senoides
 * com harmonicos e decaimento exponencial), sem nenhum asset. So toca
 * com o toggle ligado; abrir sobe o tom, fechar desce.
 */
private object GlassSound {
    fun play(open: Boolean) {
        if (!AuroraPerf.glassSounds) return
        try {
            val sampleRate = 22050
            val count = sampleRate * 220 / 1000
            val samples = ShortArray(count)
            val f1 = if (open) 1567.98 else 1174.66
            for (i in 0 until count) {
                val t = i.toDouble() / sampleRate
                val env = kotlin.math.exp(-t * 18.0)
                val v = (kotlin.math.sin(2.0 * Math.PI * f1 * t) * 0.55 +
                    kotlin.math.sin(2.0 * Math.PI * f1 * 2.0 * t) * 0.28 +
                    kotlin.math.sin(2.0 * Math.PI * f1 * 2.99 * t) * 0.14) * env
                samples[i] = (v * 9000.0).toInt().coerceIn(-32768, 32767).toShort()
            }
            val track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(sampleRate)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(count * 2)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()
            track.write(samples, 0, count)
            track.play()
            Thread {
                try { Thread.sleep(350) } catch (_: Exception) { }
                try { track.release() } catch (_: Exception) { }
            }.start()
        } catch (_: Throwable) { }
    }
}

/** Sombra de texto sutil (0.6.0): legibilidade sobre foto clara sem fosco. */
private fun auroraTypography(): Typography {
    val shadow = Shadow(color = Color.White.copy(alpha = 0.55f), offset = Offset(0f, 1f), blurRadius = 3f)
    val base = Typography()
    fun st(t: TextStyle) = t.copy(shadow = shadow)
    return Typography(
        displayLarge = st(base.displayLarge), displayMedium = st(base.displayMedium),
        displaySmall = st(base.displaySmall), headlineLarge = st(base.headlineLarge),
        headlineMedium = st(base.headlineMedium), headlineSmall = st(base.headlineSmall),
        titleLarge = st(base.titleLarge), titleMedium = st(base.titleMedium),
        titleSmall = st(base.titleSmall), bodyLarge = st(base.bodyLarge),
        bodyMedium = st(base.bodyMedium), bodySmall = st(base.bodySmall),
        labelLarge = st(base.labelLarge), labelMedium = st(base.labelMedium),
        labelSmall = st(base.labelSmall),
    )
}

private fun glassSpring(): AnimationSpec<Float> = when {
    AuroraPerf.motionOff -> spring(dampingRatio = 1f, stiffness = 900f)
    AuroraPerf.elastic >= 2 -> spring(dampingRatio = 0.78f, stiffness = 340f)
    else -> spring(dampingRatio = 0.88f, stiffness = 380f)
}

private fun pressSpring(): AnimationSpec<Float> = when {
    AuroraPerf.motionOff -> spring(dampingRatio = 1f, stiffness = 1200f)
    AuroraPerf.elastic >= 2 -> spring(dampingRatio = 0.82f, stiffness = 600f)
    else -> spring(dampingRatio = 0.90f, stiffness = 650f)
}

/** Comprime ao pressionar e volta esticando um pouco, como vidro flexivel. */
@Composable
private fun Modifier.glassSquash(pressed: Boolean, squashY: Float = 0.975f): Modifier {
    val amt = if (AuroraPerf.motionOff) 0f else if (AuroraPerf.elastic >= 2) 1.6f else 1f
    val sx = animateFloatAsState(if (pressed) 1f - 0.01f * amt else 1f, pressSpring(), label = "glassSx")
    val sy = animateFloatAsState(if (pressed) 1f - (1f - squashY) * amt else 1f, pressSpring(), label = "glassSy")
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
        scaleX = 0.99f + 0.01f * v
        scaleY = if (AuroraPerf.motionOff) 1f else (1f - (if (AuroraPerf.elastic >= 2) 0.11f else 0.07f) * (1f - v))
        translationY = (1f - v) * 14f
        transformOrigin = TransformOrigin(0.5f, 0f)
    }
}


/** Estado do vidro que estica seguindo o dedo (deslocamento ja amortecido). */
private class GlassStretchState {
    val offsetX = Animatable(0f)
    val offsetY = Animatable(0f)
}

@Composable
private fun rememberGlassStretchState(): GlassStretchState = remember { GlassStretchState() }

/**
 * Vidro que estica: arrastar o card deforma na direcao do dedo (squash &
 * stretch elastico, origem da transformacao no lado oposto, leve inclinacao
 * 3D) e ao soltar volta com mola e overshoot visivel. Observa o gesto na
 * fase inicial e so consome depois do limiar, pra toque/segurar dos filhos
 * continuarem funcionando. Puxar bem pra cima abre a gaveta (onSwipeUp).
 */
@Composable
private fun Modifier.glassStretchDrag(
    state: GlassStretchState,
    onSwipeUp: () -> Unit = {},
    onSwipeDown: () -> Unit = {},
    // Gaveta 1:1 (0.8.0): progresso continuo do arrasto vertical e
    // decisao ao soltar (totalX, totalY em px, velocidade Y em px/s).
    // Quando presentes, substituem os swipes por limiar.
    onDragY: ((Float, Float, Float) -> Unit)? = null,
    onDragYEnd: ((Float, Float, Float) -> Unit)? = null,
): Modifier {
    val scope = rememberCoroutineScope()
    val swipeUpNow by rememberUpdatedState(onSwipeUp)
    val swipeDownNow by rememberUpdatedState(onSwipeDown)
    val dragYNow by rememberUpdatedState(onDragY)
    val dragYEndNow by rememberUpdatedState(onDragYEnd)
    val gesture = Modifier.pointerInput(state) {
        val slop = viewConfiguration.touchSlop
        val swipeUpPx = 140.dp.toPx()
        awaitPointerEventScope {
            while (true) {
                val downEvent = awaitPointerEvent(PointerEventPass.Initial)
                val down = downEvent.changes.firstOrNull { it.pressed && !it.previousPressed }
                    ?: continue
                val id = down.id
                val start = down.position
                var lastPos = start
                var lastTime = down.uptimeMillis
                var velX = 0f
                var velY = 0f
                var dragging = false
                var totalX = 0f
                var totalY = 0f
                while (true) {
                    val event = awaitPointerEvent(PointerEventPass.Initial)
                    val change = event.changes.firstOrNull { it.id == id } ?: break
                    totalX = change.position.x - start.x
                    totalY = change.position.y - start.y
                    val dt = (change.uptimeMillis - lastTime).coerceAtLeast(1)
                    // Velocidade suavizada: decisao ao soltar sem ruido.
                    velX = velX * 0.65f + (change.position.x - lastPos.x) / dt * 1000f * 0.35f
                    velY = velY * 0.65f + (change.position.y - lastPos.y) / dt * 1000f * 0.35f
                    lastPos = change.position
                    lastTime = change.uptimeMillis
                    if (!dragging &&
                        kotlin.math.hypot(totalX, totalY) > slop
                    ) dragging = true
                    if (dragging) {
                        // Consome pra nao disparar clique do filho ao soltar.
                        change.consume()
                        val f = when { AuroraPerf.motionOff -> 0f; AuroraPerf.elastic >= 2 -> 0.24f; else -> 0.16f }
                        val ox = (totalX * f).coerceIn(-56f, 56f)
                        val oy = (totalY * f * 0.9f).coerceIn(-56f, 48f)
                        scope.launch { state.offsetX.snapTo(ox) }
                        scope.launch { state.offsetY.snapTo(oy) }
                        dragYNow?.invoke(totalX, totalY, velY)
                    }
                    if (!change.pressed) break
                }
                if (dragging) {
                    val end = dragYEndNow
                    if (end != null) {
                        end(totalX, totalY, velY)
                    } else {
                        if (totalY < -swipeUpPx && kotlin.math.abs(totalY) > kotlin.math.abs(totalX)) {
                            swipeUpNow()
                        }
                        if (totalY > swipeUpPx && kotlin.math.abs(totalY) > kotlin.math.abs(totalX)) {
                            swipeDownNow()
                        }
                    }
                    val springBack = spring<Float>(dampingRatio = if (AuroraPerf.elastic >= 2) 0.78f else 0.86f, stiffness = 340f)
                    scope.launch {
                        state.offsetX.animateTo(0f, springBack, initialVelocity = velX * 0.16f)
                    }
                    scope.launch {
                        state.offsetY.animateTo(0f, springBack, initialVelocity = velY * 0.14f)
                    }
                }
            }
        }
    }
    return this.then(gesture).graphicsLayer {
        val ox = state.offsetX.value
        val oy = state.offsetY.value
        // Deformacao sutil: material premium respondendo ao dedo,
        // sem inclinacao 3D e sem virar gelatina.
        scaleX = 1f + kotlin.math.abs(ox) / 1500f - kotlin.math.abs(oy) / 6000f
        scaleY = 1f + kotlin.math.abs(oy) / 1800f - kotlin.math.abs(ox) / 6000f
        translationX = ox * 0.5f
        translationY = oy * 0.5f
        transformOrigin = TransformOrigin(
            when { ox > 2f -> 0.08f; ox < -2f -> 0.92f; else -> 0.5f },
            when { oy > 2f -> 0.08f; oy < -2f -> 0.92f; else -> 0.5f },
        )
    }
}

/**
 * Fechar a gaveta seguindo o dedo (0.8.0): na superficie de apps,
 * arrastar pra baixo QUANDO A LISTA ESTA NO TOPO acompanha o morph
 * 1:1 e ao soltar decide por posicao/velocidade. Fora do topo (ou
 * arrastando pra cima/lado) nao consome nada: a rolagem da lista e o
 * toque nos itens seguem intactos.
 */
@Composable
private fun Modifier.drawerCloseDrag(
    atTop: () -> Boolean,
    onProgress: (Float) -> Unit,
    onRelease: (Float, Float) -> Unit,
): Modifier {
    val atTopNow by rememberUpdatedState(atTop)
    val progressNow by rememberUpdatedState(onProgress)
    val releaseNow by rememberUpdatedState(onRelease)
    return pointerInput(Unit) {
        val slop = viewConfiguration.touchSlop
        awaitPointerEventScope {
            while (true) {
                val down = awaitPointerEvent(PointerEventPass.Initial).changes
                    .firstOrNull { it.pressed && !it.previousPressed } ?: continue
                val id = down.id
                val start = down.position
                val startedAtTop = atTopNow()
                var lastPos = start
                var lastTime = down.uptimeMillis
                var velY = 0f
                var active = false
                var totalY = 0f
                while (true) {
                    val event = awaitPointerEvent(PointerEventPass.Initial)
                    val change = event.changes.firstOrNull { it.id == id } ?: break
                    val totalX = change.position.x - start.x
                    totalY = change.position.y - start.y
                    val dt = (change.uptimeMillis - lastTime).coerceAtLeast(1)
                    velY = velY * 0.65f +
                        (change.position.y - lastPos.y) / dt * 1000f * 0.35f
                    lastPos = change.position
                    lastTime = change.uptimeMillis
                    if (!active && startedAtTop && totalY > slop &&
                        totalY > kotlin.math.abs(totalX) * 1.3f
                    ) active = true
                    if (active) {
                        change.consume()
                        progressNow(totalY)
                    }
                    if (!change.pressed) break
                }
                if (active) releaseNow(totalY, velY)
            }
        }
    }
}

/**
 * Centro de notificacoes proprio (0.4.0), ideia do True Liquid Glass:
 * deslizar pra baixo na home morfa a mesma tela -- relogio grande
 * translucido e notificacoes reais em cards de vidro. So funciona com o
 * acesso a notificacoes concedido pelo usuario nas configuracoes do
 * Android; sem acesso, a tela explica e leva pra conceder. Sem dado falso.
 */
private data class NotifItem(
    val key: String,
    val pkg: String,
    val appLabel: String,
    val title: String,
    val text: String,
    val postTime: Long,
    val icon: ImageBitmap?,
    val contentIntent: PendingIntent?,
    val clearable: Boolean,
)

private object NotificationStore {
    var items by mutableStateOf<List<NotifItem>>(emptyList())
    var listener: AuroraNotificationListener? = null
}

class AuroraNotificationListener : NotificationListenerService() {
    override fun onListenerConnected() {
        NotificationStore.listener = this
        refresh()
    }

    override fun onListenerDisconnected() {
        if (NotificationStore.listener === this) NotificationStore.listener = null
        NotificationStore.items = emptyList()
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) { refresh() }
    override fun onNotificationRemoved(sbn: StatusBarNotification?) { refresh() }

    private fun refresh() {
        val pm = packageManager
        NotificationStore.items = try {
            activeNotifications.orEmpty()
                .filter { it.packageName != packageName && it.isClearable }
                .sortedByDescending { it.postTime }
                .map { sbn ->
                    val extras = sbn.notification.extras
                    val appLabel = try {
                        pm.getApplicationLabel(pm.getApplicationInfo(sbn.packageName, 0)).toString()
                    } catch (_: Exception) { sbn.packageName }
                    NotifItem(
                        key = sbn.key,
                        pkg = sbn.packageName,
                        appLabel = appLabel,
                        title = extras.getCharSequence("android.title")?.toString().orEmpty(),
                        text = extras.getCharSequence("android.text")?.toString().orEmpty(),
                        postTime = sbn.postTime,
                        icon = try {
                            drawableToBitmap(sbn.notification.smallIcon?.loadDrawable(this))
                                ?.asImageBitmap()
                        } catch (_: Exception) { null },
                        contentIntent = sbn.notification.contentIntent,
                        clearable = sbn.isClearable,
                    )
                }
        } catch (_: Exception) { emptyList() }
    }
}

private fun hasNotificationAccess(context: Context): Boolean = try {
    NotificationManagerCompat.getEnabledListenerPackages(context)
        .contains(context.packageName)
} catch (_: Exception) { false }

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
        // Sem blur de janela inteira: o vidro e localizado em cada
        // card, a partir do papel de parede desfocado (GlassBackdrop).
        setContent {
            MaterialTheme(colorScheme = lightColorScheme(), typography = auroraTypography()) { AuroraHome() }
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
        val label = ri.loadLabel(pm).toString()
        AppEntry(
            label = label,
            norm = normalize(label),
            pkg = ai.packageName,
            cls = ai.name,
            // Icone convertido UMA vez no carregamento e cacheado:
            // nada de recriar bitmap/wrapper a cada recomposicao.
            icon = drawableToBitmap(ri.loadIcon(pm))?.asImageBitmap(),
        )
    }.distinctBy { it.key }
        .sortedBy { it.norm }
}

private fun drawableToBitmap(d: Drawable?): Bitmap? {
    if (d == null) return null
    return try {
        val size = 72
        val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        d.setBounds(0, 0, size, size)
        d.draw(canvas)
        bmp
    } catch (_: Exception) { null }
}


/**
 * Vidro de verdade (0.3.2): o papel de parede e capturado uma vez,
 * desfocado + saturado em cache, e desenhado CLIPADO dentro de cada card
 * alinhado a posicao dele na tela -- backdrop blur localizado, com a foto
 * nitida fora dos cards. Sem permissao invasiva: se o sistema nao entregar
 * o wallpaper, retorna null e o card usa o fallback claro quase opaco.
 * Nada de blur por quadro: a imagem ja nasce pronta.
 */
private class GlassBackdrop(
    val light: ImageBitmap,
    val dark: ImageBitmap,
    val scale: Float,
) {
    val image: ImageBitmap get() = if (AuroraPerf.darkSheet) dark else light
}

private fun glassPhotoFile(context: Context): File =
    File(context.filesDir, "glass_photo.jpg")

/**
 * Foto do vidro escolhida pelo usuario (0.4.1): caminho garantido quando
 * o Samsung/Android nao entrega o wallpaper ao app. Copia a imagem pro
 * armazenamento interno e tenta defini-la como papel de parede, pra foto
 * nitida fora dos cards e desfocada dentro serem a mesma.
 */
private fun saveGlassPhoto(context: Context, uri: Uri): Boolean = try {
    val input = context.contentResolver.openInputStream(uri) ?: return false
    val tmp = File(context.filesDir, "glass_photo.tmp")
    input.use { inp -> FileOutputStream(tmp).use { out -> inp.copyTo(out) } }
    if (!tmp.renameTo(glassPhotoFile(context))) {
        tmp.copyTo(glassPhotoFile(context), overwrite = true); tmp.delete()
    }
    // Opcional: vira papel de parede de verdade (permissao SET_WALLPAPER).
    try {
        val bmp = decodeSampled(glassPhotoFile(context), 1440)
        if (bmp != null) WallpaperManager.getInstance(context).setBitmap(bmp)
    } catch (_: Throwable) { }
    true
} catch (_: Throwable) { false }

/**
 * Papel de parede proprio do Aurora V (1.0.0): amanhecer desenhado em
 * codigo -- ceu em gradiente, estrelas apagando, sol nascendo, arco de
 * vidro fino e o V luminoso. Sem asset, gerado uma vez ao aplicar.
 */
private fun createAuroraWallpaperBitmap(width: Int = 1080, height: Int = 1920): Bitmap {
    val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bmp)
    val w = width.toFloat()
    val h = height.toFloat()
    val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    // Ceu do amanhecer.
    paint.shader = LinearGradient(
        0f, 0f, 0f, h,
        intArrayOf(
            AndroidColor.rgb(11, 16, 32),
            AndroidColor.rgb(43, 42, 74),
            AndroidColor.rgb(122, 74, 99),
            AndroidColor.rgb(201, 111, 123),
            AndroidColor.rgb(232, 168, 124),
            AndroidColor.rgb(242, 196, 109),
        ),
        floatArrayOf(0f, 0.38f, 0.58f, 0.74f, 0.88f, 1f),
        Shader.TileMode.CLAMP,
    )
    canvas.drawRect(0f, 0f, w, h, paint)
    paint.shader = null
    // Estrelas deterministas na metade de cima.
    paint.style = Paint.Style.FILL
    for (i in 0 until 110) {
        val rx = kotlin.math.abs(kotlin.math.sin(i * 12.9898) * 43758.5453) % 1.0
        val ry = kotlin.math.abs(kotlin.math.sin(i * 78.233) * 12543.123) % 1.0
        val alpha = (140 * (1.0 - ry)).toInt().coerceIn(20, 140)
        paint.color = AndroidColor.argb(alpha, 255, 250, 235)
        canvas.drawCircle(
            (rx * w).toFloat(), (ry * h * 0.5).toFloat(),
            if (i % 7 == 0) 2.6f else 1.6f, paint,
        )
    }
    // Sol nascendo: halo radial + nucleo.
    val sunX = w * 0.5f
    val sunY = h * 0.72f
    paint.shader = RadialGradient(
        sunX, sunY, w * 0.46f,
        intArrayOf(
            AndroidColor.argb(200, 255, 224, 160),
            AndroidColor.argb(90, 242, 196, 109),
            AndroidColor.argb(0, 242, 196, 109),
        ),
        floatArrayOf(0f, 0.45f, 1f),
        Shader.TileMode.CLAMP,
    )
    canvas.drawCircle(sunX, sunY, w * 0.46f, paint)
    paint.shader = RadialGradient(
        sunX, sunY, w * 0.13f,
        intArrayOf(
            AndroidColor.rgb(255, 246, 220),
            AndroidColor.rgb(242, 196, 109),
        ),
        null,
        Shader.TileMode.CLAMP,
    )
    canvas.drawCircle(sunX, sunY, w * 0.13f, paint)
    paint.shader = null
    // Arco de vidro fino (a janela).
    paint.style = Paint.Style.STROKE
    paint.strokeCap = Paint.Cap.ROUND
    fun arch(inset: Float, alpha: Int, stroke: Float) {
        val path = AndroidPath()
        val left = w * 0.20f + inset
        val right = w * 0.80f - inset
        path.moveTo(left, h * 0.88f)
        path.lineTo(left, h * 0.42f)
        path.arcTo(RectF(left, h * 0.14f + inset, right, h * 0.70f), 180f, 180f)
        path.lineTo(right, h * 0.88f)
        paint.color = AndroidColor.argb(alpha, 255, 255, 255)
        paint.strokeWidth = stroke
        canvas.drawPath(path, paint)
    }
    arch(0f, 210, 6f)
    arch(18f, 90, 3f)
    // V luminoso de vidro.
    val vPath = AndroidPath()
    vPath.moveTo(w * 0.34f, h * 0.50f)
    vPath.lineTo(w * 0.50f, h * 0.80f)
    vPath.lineTo(w * 0.66f, h * 0.50f)
    paint.color = AndroidColor.argb(235, 255, 232, 180)
    paint.strokeWidth = 11f
    paint.strokeJoin = Paint.Join.ROUND
    canvas.drawPath(vPath, paint)
    paint.color = AndroidColor.argb(110, 255, 255, 255)
    paint.strokeWidth = 4f
    canvas.drawPath(vPath, paint)
    // Reflexo fino na base.
    paint.color = AndroidColor.argb(70, 255, 255, 255)
    paint.strokeWidth = 3f
    canvas.drawLine(w * 0.28f, h * 0.90f, w * 0.72f, h * 0.90f, paint)
    return bmp
}

/**
 * Aplica o papel de parede aurora e guarda a mesma imagem como foto do
 * vidro, pra o backdrop desfocado combinar com o fundo nitido.
 */
private fun applyAuroraWallpaper(context: Context): Boolean = try {
    val bmp = createAuroraWallpaperBitmap()
    FileOutputStream(glassPhotoFile(context)).use { out ->
        bmp.compress(Bitmap.CompressFormat.JPEG, 92, out)
    }
    WallpaperManager.getInstance(context).setBitmap(bmp)
    true
} catch (_: Throwable) { false }

private fun decodeSampled(file: File, maxDim: Int): Bitmap? {
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeFile(file.absolutePath, bounds)
    if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
    var sample = 1
    while (maxOf(bounds.outWidth, bounds.outHeight) / (sample * 2) >= maxDim) sample *= 2
    return BitmapFactory.decodeFile(
        file.absolutePath,
        BitmapFactory.Options().apply { inSampleSize = sample },
    )
}

/** Box blur separavel com janela deslizante (3 passadas ~ gaussiano). */
private fun boxBlurBitmap(src: Bitmap, radius: Int): Bitmap {
    val w = src.width; val h = src.height
    var px = IntArray(w * h)
    src.getPixels(px, 0, w, 0, 0, w, h)
    fun pass(horizontal: Boolean) {
        val out = IntArray(w * h)
        val lines = if (horizontal) h else w
        val len = if (horizontal) w else h
        for (line in 0 until lines) {
            var r = 0; var g = 0; var b = 0
            fun idx(i: Int): Int {
                val c = i.coerceIn(0, len - 1)
                return if (horizontal) line * w + c else c * w + line
            }
            for (i in -radius..radius) {
                val c = px[idx(i)]
                r += (c shr 16) and 0xFF; g += (c shr 8) and 0xFF; b += c and 0xFF
            }
            val div = radius * 2 + 1
            for (i in 0 until len) {
                out[idx(i)] = (0xFF shl 24) or ((r / div) shl 16) or
                    ((g / div) shl 8) or (b / div)
                val cOut = px[idx(i - radius)]; val cIn = px[idx(i + radius + 1)]
                r += ((cIn shr 16) and 0xFF) - ((cOut shr 16) and 0xFF)
                g += ((cIn shr 8) and 0xFF) - ((cOut shr 8) and 0xFF)
                b += (cIn and 0xFF) - (cOut and 0xFF)
            }
        }
        px = out
    }
    repeat(3) { pass(true); pass(false) }
    return Bitmap.createBitmap(px, w, h, Bitmap.Config.ARGB_8888)
}

private fun loadGlassBackdrop(context: Context, screenW: Int, screenH: Int): GlassBackdrop? {
    if (screenW <= 0 || screenH <= 0) return null
    return try {
        // 1) Foto escolhida pelo usuario: sempre funciona.
        // 2) Wallpaper do sistema: pode ser negado (Samsung/Android 14+).
        val src: Bitmap = run {
            val chosen = glassPhotoFile(context)
            if (chosen.exists()) decodeSampled(chosen, 1440) else null
        } ?: run {
            val wm = WallpaperManager.getInstance(context)
            val drawable = try {
                if (android.os.Build.VERSION.SDK_INT >= 34) {
                    wm.peekDrawable(WallpaperManager.FLAG_SYSTEM)
                } else {
                    @Suppress("DEPRECATION") wm.peekDrawable()
                }
            } catch (_: Throwable) { null } ?: try {
                @Suppress("DEPRECATION") wm.drawable
            } catch (_: Throwable) { null } ?: return null
            val iw = drawable.intrinsicWidth
            val ih = drawable.intrinsicHeight
            if (iw <= 0 || ih <= 0) return null
            val srcW = iw.coerceAtMost(1440)
            val srcH = (ih.toLong() * srcW / iw).toInt().coerceAtLeast(1)
            Bitmap.createBitmap(srcW, srcH, Bitmap.Config.ARGB_8888).also { bmp ->
                drawable.setBounds(0, 0, srcW, srcH)
                drawable.draw(Canvas(bmp))
            }
        }
        val srcW = src.width
        val srcH = src.height
        // Recorte central na proporcao da tela, em 1/3 da resolucao:
        // base do desfoque forte (raio ~20dp: detalhe some, cor fica).
        // 1.1.0: metade da resolucao + blur de verdade (sem pixelado).
        val targetW = (screenW / 2).coerceAtLeast(180)
        val targetH = (screenH / 2).coerceAtLeast(320)
        val targetAspect = targetW.toFloat() / targetH
        val srcAspect = srcW.toFloat() / srcH
        val cropW: Int
        val cropH: Int
        if (srcAspect > targetAspect) {
            cropH = srcH; cropW = (srcH * targetAspect).toInt().coerceIn(1, srcW)
        } else {
            cropW = srcW; cropH = (srcW / targetAspect).toInt().coerceIn(1, srcH)
        }
        val crop = Bitmap.createBitmap(
            src, (srcW - cropW) / 2, (srcH - cropH) / 2, cropW, cropH,
        )
        // Saturacao 1,40 (calibracao 0.8.0): cor viva sob o veu,
        // sem o cinza "mushy" do desfoque dessaturado.
        val saturated = Bitmap.createBitmap(targetW, targetH, Bitmap.Config.ARGB_8888)
        val paint = Paint(Paint.FILTER_BITMAP_FLAG).apply {
            colorFilter = ColorMatrixColorFilter(ColorMatrix().apply { setSaturation(1.40f) })
        }
        Canvas(saturated).drawBitmap(
            crop, Rect(0, 0, cropW, cropH), Rect(0, 0, targetW, targetH), paint,
        )
        // Desfoque cinematografico (1.1.0): box blur separavel em 3
        // passadas sobre a imagem em meia resolucao -- suave, sem os
        // blocos pixelados do downscale grosseiro. Uma vez, em cache.
        val blurred = boxBlurBitmap(saturated, radius = 14)
        // Normalizacao (0.8.0), uma vez em cache via LUT por canal:
        // claro = brilho x1,16 + levantamento de sombras (gamma ~0,72),
        // pra o veu branco 0,22 nao apagar a cor; escuro = brilho x0,94.
        val lightLut = IntArray(256) { v ->
            (255.0 * Math.pow(v / 255.0, 0.72) * 1.16).toInt().coerceIn(0, 255)
        }
        val darkLut = IntArray(256) { v -> (v * 0.94f).toInt().coerceIn(0, 255) }
        fun remap(src: Bitmap, lut: IntArray): Bitmap {
            val px = IntArray(src.width * src.height)
            src.getPixels(px, 0, src.width, 0, 0, src.width, src.height)
            for (i in px.indices) {
                val c = px[i]
                px[i] = (c and 0xFF000000.toInt()) or
                    (lut[(c shr 16) and 0xFF] shl 16) or
                    (lut[(c shr 8) and 0xFF] shl 8) or
                    lut[c and 0xFF]
            }
            return Bitmap.createBitmap(px, src.width, src.height, Bitmap.Config.ARGB_8888)
        }
        GlassBackdrop(
            remap(blurred, lightLut).asImageBitmap(),
            remap(blurred, darkLut).asImageBitmap(),
            targetW.toFloat() / screenW,
        )
    } catch (_: Exception) { null }
}

/** Desenha o wallpaper desfocado alinhado a tela, clipado pela forma pai. */
private fun Modifier.glassBackdrop(
    backdrop: GlassBackdrop?,
    offsetInScreen: () -> Offset,
    forceDark: Boolean = false,
): Modifier {
    if (backdrop == null) return this
    return drawBehind {
        val off = offsetInScreen()
        val img = if (forceDark) backdrop.dark else backdrop.image
        val srcX = (off.x * backdrop.scale).toInt().coerceIn(0, img.width - 1)
        val srcY = (off.y * backdrop.scale).toInt().coerceIn(0, img.height - 1)
        val srcW = (size.width * backdrop.scale).toInt().coerceIn(1, img.width - srcX)
        val srcH = (size.height * backdrop.scale).toInt().coerceIn(1, img.height - srcY)
        drawImage(
            image = img,
            srcOffset = IntOffset(srcX, srcY),
            srcSize = IntSize(srcW, srcH),
            dstSize = IntSize(size.width.toInt() + 1, size.height.toInt() + 1),
            filterQuality = FilterQuality.High,
        )
    }
}

/**
 * Refracao na borda (0.8.0): anel de ~9dp junto a borda redesenha o
 * backdrop com zoom 1,10 (deslocamento optico simples, em cache --
 * nada de shader por quadro), clipado entre a forma externa e a
 * interna. Le a posicao do card na tela como o backdrop principal.
 */
private fun Modifier.glassRefraction(
    backdrop: GlassBackdrop?,
    offsetInScreen: () -> Offset,
    cornerDp: Float = 28f,
): Modifier {
    if (backdrop == null) return this
    return drawBehind {
        val ringPx = 9.dp.toPx()
        if (size.width <= ringPx * 2 || size.height <= ringPx * 2) return@drawBehind
        val off = offsetInScreen()
        val img = backdrop.image
        val srcCx = (off.x + size.width / 2f) * backdrop.scale
        val srcCy = (off.y + size.height / 2f) * backdrop.scale
        val srcW = (size.width * backdrop.scale / 1.10f).coerceAtLeast(1f)
        val srcH = (size.height * backdrop.scale / 1.10f).coerceAtLeast(1f)
        val srcX = (srcCx - srcW / 2f).toInt().coerceIn(0, (img.width - srcW.toInt()).coerceAtLeast(0))
        val srcY = (srcCy - srcH / 2f).toInt().coerceIn(0, (img.height - srcH.toInt()).coerceAtLeast(0))
        val outer = Path().apply {
            addRoundRect(
                androidx.compose.ui.geometry.RoundRect(
                    0f, 0f, size.width, size.height,
                    CornerRadius(cornerDp.dp.toPx()),
                )
            )
        }
        val inner = Path().apply {
            addRoundRect(
                androidx.compose.ui.geometry.RoundRect(
                    ringPx, ringPx, size.width - ringPx, size.height - ringPx,
                    CornerRadius((cornerDp - 9f).coerceAtLeast(4f).dp.toPx()),
                )
            )
        }
        val ring = Path().apply { op(outer, inner, PathOperation.Difference) }
        clipPath(ring) {
            drawImage(
                image = img,
                srcOffset = IntOffset(srcX, srcY),
                srcSize = IntSize(
                    srcW.toInt().coerceIn(1, img.width - srcX),
                    srcH.toInt().coerceIn(1, img.height - srcY),
                ),
                dstSize = IntSize(size.width.toInt() + 1, size.height.toInt() + 1),
                alpha = 0.50f,
                filterQuality = FilterQuality.High,
            )
        }
    }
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
    // Mao do polegar (0.4.0): espelha coluna de cards e alfabeto.
    fun leftHanded(): Boolean = prefs.getBoolean("left_handed", false)
    fun saveLeftHanded(v: Boolean) { prefs.edit().putBoolean("left_handed", v).apply() }
    // Altura manual da regiao dos cards (0.4.2): fracao da tela,
    // 60%-92%, padrao 78% (proporcao da ilustracao), persistida.
    fun cardHeightPct(): Float =
        prefs.getFloat("card_height_pct", 0.78f).coerceIn(0.60f, 0.92f)
    fun saveCardHeightPct(v: Float) {
        prefs.edit().putFloat("card_height_pct", v.coerceIn(0.60f, 0.92f)).apply()
    }
    // Configuracoes categorizadas (0.6.0)
    fun bool(key: String, def: Boolean) = prefs.getBoolean(key, def)
    fun saveBool(key: String, v: Boolean) { prefs.edit().putBoolean(key, v).apply() }
    fun float(key: String, def: Float) = prefs.getFloat(key, def)
    fun saveFloat(key: String, v: Float) { prefs.edit().putFloat(key, v).apply() }
    fun int(key: String, def: Int) = prefs.getInt(key, def)
    fun saveInt(key: String, v: Int) { prefs.edit().putInt(key, v).apply() }
    fun string(key: String, def: String? = null): String? = prefs.getString(key, def)
    fun saveString(key: String, v: String) { prefs.edit().putString(key, v).apply() }
    fun has(key: String): Boolean = prefs.contains(key)

    // Favoritos por modo do dia (0.9.0): um conjunto por modo,
    // "favorites_manha" / "favorites_trabalho" / "favorites_noite".
    fun loadFavoritesSlot(slot: String): List<String>? =
        prefs.getString(slot, null)?.split("\n")?.filter { it.isNotBlank() }
    fun saveFavoritesSlot(slot: String, keys: List<String>) {
        prefs.edit().putString(slot, keys.joinToString("\n")).apply()
    }
    // Apps ocultos (0.9.0): somem da lista e da busca.
    fun loadHidden(): Set<String> =
        prefs.getString("hidden_apps", null)?.split("\n")
            ?.filter { it.isNotBlank() }?.toSet() ?: emptySet()
    fun saveHidden(keys: Set<String>) {
        prefs.edit().putString("hidden_apps", keys.joinToString("\n")).apply()
    }
    // Nomes personalizados (0.9.0): "chave\tnome" por linha.
    fun loadRenames(): Map<String, String> =
        prefs.getString("renames", null)?.split("\n")
            ?.mapNotNull { line ->
                val tab = line.indexOf('\t')
                if (tab <= 0) null else line.substring(0, tab) to line.substring(tab + 1)
            }?.filter { it.second.isNotBlank() }?.toMap() ?: emptyMap()
    fun saveRenames(renames: Map<String, String>) {
        prefs.edit().putString(
            "renames",
            renames.entries.joinToString("\n") { (k, v) ->
                k + "\t" + v.replace("\t", " ").replace("\n", " ")
            },
        ).apply()
    }
    // Contagem de aberturas no aparelho (0.9.0), so local.
    fun loadLaunchCounts(): Map<String, Int> =
        prefs.getString("launch_counts", null)?.split("\n")
            ?.mapNotNull { line ->
                val tab = line.lastIndexOf('\t')
                if (tab <= 0) null else {
                    val n = line.substring(tab + 1).toIntOrNull()
                    if (n == null || n <= 0) null else line.substring(0, tab) to n
                }
            }?.toMap() ?: emptyMap()
    fun saveLaunchCounts(counts: Map<String, Int>) {
        prefs.edit().putString(
            "launch_counts",
            counts.entries.joinToString("\n") { (k, v) -> k + "\t" + v },
        ).apply()
    }
    // Pastas persistidas: uma por linha "id|nome|chave1,chave2".
    fun loadFolders(): List<Folder> =
        prefs.getString("folders", null)?.split("\n")?.filter { it.isNotBlank() }
            ?.mapNotNull { line ->
                val parts = line.split("|")
                if (parts.size < 2) null else Folder(
                    id = parts[0],
                    name = parts[1].ifBlank { "Pasta" },
                    appKeys = parts.getOrNull(2)?.split(",")
                        ?.filter { it.isNotBlank() } ?: emptyList(),
                )
            } ?: emptyList()
    /**
     * Backup completo (1.0.0): todas as preferencias (configuracoes,
     * favoritos e modos, pastas, ocultos, renomes, contagens) em JSON.
     * O arquivo so existe onde o usuario escolher no seletor.
     */
    fun exportJson(): String {
        val prefsObj = JSONObject()
        for ((key, value) in prefs.all) {
            when (value) {
                is String, is Boolean, is Int, is Float, is Long ->
                    prefsObj.put(key, value)
                is Set<*> ->
                    prefsObj.put(key, JSONArray(value.map { it.toString() }))
            }
        }
        return JSONObject()
            .put("aurora_v_backup", 1)
            .put("app", "Aurora V")
            .put("version", "1.0.0")
            .put("exported_at", System.currentTimeMillis())
            .put("prefs", prefsObj)
            .toString(2)
    }

    /** Restaura um backup exportado; false se o arquivo nao for um. */
    fun importJson(text: String): Boolean = try {
        val root = JSONObject(text)
        if (root.optInt("aurora_v_backup", 0) != 1) {
            false
        } else {
            val obj = root.optJSONObject("prefs")
            if (obj == null) {
                false
            } else {
                val editor = prefs.edit().clear()
                val keys = obj.keys()
                while (keys.hasNext()) {
                    val key = keys.next()
                    when (val v = obj.opt(key)) {
                        is String -> editor.putString(key, v)
                        is Boolean -> editor.putBoolean(key, v)
                        is Int -> editor.putInt(key, v)
                        is Long -> editor.putLong(key, v)
                        // Float exportado volta como Double no JSON.
                        is Double -> editor.putFloat(key, v.toFloat())
                        is JSONArray -> editor.putStringSet(
                            key,
                            (0 until v.length()).map { v.optString(it) }.toSet(),
                        )
                    }
                }
                editor.commit()
            }
        }
    } catch (_: Throwable) { false }

    fun saveFolders(folders: List<Folder>) {
        prefs.edit().putString(
            "folders",
            folders.joinToString("\n") { f ->
                val safeName = f.name.replace("|", " ").replace("\n", " ")
                "${f.id}|$safeName|${f.appKeys.joinToString(",")}"
            },
        ).apply()
    }
}

/** Pasta de vidro (0.5.0): vive na lista de favoritos como "folder:<id>". */
private data class Folder(val id: String, val name: String, val appKeys: List<String>)

private sealed interface FavItem {
    data class App(val app: AppEntry) : FavItem
    data class Fld(val folder: Folder, val apps: List<AppEntry>) : FavItem
}

/** Popup de vidro nascendo do ponto tocado (0.5.0). */
private data class PopupState(
    val app: AppEntry,
    val anchor: Offset,
    val fromFolderId: String? = null,
)

/**
 * Modos do dia (0.9.0): manha / trabalho / noite por horario de inicio
 * configuravel. Cada modo tem seu conjunto de favoritos persistido e o
 * card Hoje mostra o modo de forma discreta. Tudo local, desligavel.
 */
private enum class DayMode(val slot: String, val label: String, val greeting: String) {
    MANHA("favorites_manha", "Manhã", "Bom dia — comece leve."),
    TRABALHO("favorites_trabalho", "Trabalho", "Hora de focar."),
    NOITE("favorites_noite", "Noite", "Boa noite — desacelere."),
}

/** Modo vigente: o de inicio mais recente ate agora (com volta da meia-noite). */
private fun dayModeAt(nowMinutes: Int, starts: Map<DayMode, Int>): DayMode {
    val ordered = DayMode.entries.sortedBy { starts[it] ?: 0 }
    var current = ordered.last()
    for (mode in ordered) {
        if (nowMinutes >= (starts[mode] ?: 0)) current = mode
    }
    return current
}

private fun minutesToText(minutes: Int): String =
    "%02d:%02d".format((minutes / 60) % 24, minutes % 60)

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

/**
 * Busca universal (0.8.0): alem de apps, contatos e compromissos reais
 * do aparelho e acoes do sistema (timer/alarme/ligar) quando o padrao
 * casa. Permissoes so sao pedidas ao buscar (convite na secao); sem
 * permissao, nada e lido e nenhum dado falso aparece.
 */
private data class ContactHit(val contactId: Long, val name: String, val number: String)
private data class EventHit(val eventId: Long, val title: String, val begin: Long)
private data class UniversalAction(
    val label: String, val sub: String, val kind: String,
    val a: Int = 0, val b: Int = 0, val text: String = "",
)

private fun hasContactsPermission(context: Context): Boolean =
    ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CONTACTS) ==
        PackageManager.PERMISSION_GRANTED

private fun hasCalendarPermission(context: Context): Boolean =
    ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CALENDAR) ==
        PackageManager.PERMISSION_GRANTED

private fun searchContacts(context: Context, query: String): List<ContactHit> {
    if (!hasContactsPermission(context)) return emptyList()
    val q = normalize(query.trim())
    if (q.isBlank()) return emptyList()
    return try {
        val uri = ContactsContract.CommonDataKinds.Phone.CONTENT_URI
        context.contentResolver.query(
            uri,
            arrayOf(
                ContactsContract.CommonDataKinds.Phone.CONTACT_ID,
                ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
                ContactsContract.CommonDataKinds.Phone.NUMBER,
            ),
            null, null,
            ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME + " ASC",
        )?.use { c ->
            val out = mutableListOf<ContactHit>()
            val seen = mutableSetOf<Long>()
            var scanned = 0
            // Filtro local normalizado: "joao" acha o nome com acento.
            while (c.moveToNext() && out.size < 5 && scanned < 3000) {
                scanned++
                val name = c.getString(1) ?: continue
                if (!normalize(name).contains(q)) continue
                val id = c.getLong(0)
                if (!seen.add(id)) continue
                out.add(ContactHit(id, name, c.getString(2) ?: ""))
            }
            out
        } ?: emptyList()
    } catch (_: Exception) { emptyList() }
}

private fun searchEvents(context: Context, query: String): List<EventHit> {
    if (!hasCalendarPermission(context)) return emptyList()
    val q = normalize(query.trim())
    if (q.isBlank()) return emptyList()
    return try {
        val now = System.currentTimeMillis()
        val uri = CalendarContract.Instances.CONTENT_URI.buildUpon()
            .appendPath(now.toString())
            .appendPath((now + 7L * 24 * 3600 * 1000).toString())
            .build()
        context.contentResolver.query(
            uri,
            arrayOf(
                CalendarContract.Instances.EVENT_ID,
                CalendarContract.Instances.TITLE,
                CalendarContract.Instances.BEGIN,
            ),
            null, null, CalendarContract.Instances.BEGIN + " ASC",
        )?.use { c ->
            val out = mutableListOf<EventHit>()
            while (c.moveToNext() && out.size < 5) {
                val title = c.getString(1) ?: continue
                if (normalize(title).contains(q)) {
                    out.add(EventHit(c.getLong(0), title, c.getLong(2)))
                }
            }
            out
        } ?: emptyList()
    } catch (_: Exception) { emptyList() }
}

/** Acoes so quando o padrao casa: "timer 10", "alarme 7:30", "ligar ana". */
private fun parseUniversalActions(query: String): List<UniversalAction> {
    val q = normalize(query.trim())
    val out = mutableListOf<UniversalAction>()
    Regex("^(?:timer|temporizador|cronometro)\\s+(\\d{1,3})(?:\\s*(min|minutos?|s|seg|segundos?))?$")
        .find(q)?.let { m ->
            val n = m.groupValues[1].toIntOrNull() ?: return@let
            val unit = m.groupValues[2]
            val seconds = if (unit.startsWith("s")) n else n * 60
            if (seconds in 1..86400) out.add(
                UniversalAction(
                    label = if (unit.startsWith("s")) "Timer de $n s" else "Timer de $n min",
                    sub = "abrir no relógio do sistema",
                    kind = "timer", a = seconds,
                )
            )
        }
    Regex("^alarme\\s+(\\d{1,2})(?:[:h](\\d{2})?)?$").find(q)?.let { m ->
        val hour = m.groupValues[1].toIntOrNull() ?: return@let
        val minute = m.groupValues[2].toIntOrNull() ?: 0
        if (hour in 0..23 && minute in 0..59) out.add(
            UniversalAction(
                label = "Alarme às %02d:%02d".format(hour, minute),
                sub = "abrir no relógio do sistema",
                kind = "alarm", a = hour, b = minute,
            )
        )
    }
    Regex("^ligar\\s+(.+)$").find(q)?.let { m ->
        val name = query.trim().substringAfter(' ').trim()
        if (name.isNotBlank()) out.add(
            UniversalAction(
                label = "Ligar para $name",
                sub = "abrir no discador",
                kind = "call", text = m.groupValues[1].trim(),
            )
        )
    }
    return out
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
    var apps by remember { mutableStateOf<List<AppEntry>>(emptyList()) }
    val favorites = remember { mutableStateListOf<String>() }
    // Mesma tela, dois estados: home (0) <-> apps (1). Tocar/arrastar no
    // alfabeto NAO abre outra janela: os cards de vidro esticam e morfam
    // no lugar (Hoje vira busca, Favoritos vira a lista). Voltar reverte
    // com a mesma elasticidade; a animacao e interrompivel.
    var appsMode by remember { mutableStateOf(false) }
    var appsMounted by remember { mutableStateOf(false) }
    var autoFocusSearch by remember { mutableStateOf(false) }
    val morph = remember { Animatable(0f) }
    // Gaveta 1:1 (0.8.0): o morph e dirigido pelo dedo durante o
    // arrasto e por uma unica mola ao soltar/abrir/fechar
    // (animateDrawer) -- sem efeito concorrente disputando o Animatable.
    var drawerJob by remember { mutableStateOf<Job?>(null) }
    var drawerSnapJob by remember { mutableStateOf<Job?>(null) }
    val tick = rememberHapticTick()
    // Centro de notificacoes: deslizar pra baixo morfa a mesma tela.
    var notifMode by remember { mutableStateOf(false) }
    var notifMounted by remember { mutableStateOf(false) }
    val notifMorph = remember { Animatable(0f) }
    LaunchedEffect(notifMode) {
        if (notifMode) {
            notifMounted = true
            notifMorph.animateTo(1f, spring(dampingRatio = 0.90f, stiffness = 300f))
        } else if (notifMounted) {
            notifMorph.animateTo(0f, spring(dampingRatio = 0.90f, stiffness = 300f))
            notifMounted = false
        }
    }
    var leftHanded by remember { mutableStateOf(FavoritesStore(context).leftHanded()) }
    var cardHeightPct by remember { mutableStateOf(FavoritesStore(context).cardHeightPct()) }
    var showSettings by remember { mutableStateOf(false) }
    var settingsMounted by remember { mutableStateOf(false) }
    val settingsMorph = remember { Animatable(0f) }
    LaunchedEffect(showSettings) {
        if (showSettings) { settingsMounted = true; settingsMorph.animateTo(1f, glassSpring()) }
        else if (settingsMounted) { settingsMorph.animateTo(0f, glassSpring()); settingsMounted = false }
    }
    // Configuracoes (0.6.0), persistidas e aplicadas ao vivo
    val store0 = remember { FavoritesStore(context) }
    var glassVeil by remember { mutableStateOf(store0.float("glass_veil", 0.22f).coerceIn(0f, 0.45f)) }
    var showHoje by remember { mutableStateOf(store0.bool("show_hoje", true)) }
    var weatherOn by remember { mutableStateOf(store0.bool("weather_on", true)) }
    var eventOn by remember { mutableStateOf(store0.bool("event_on", true)) }
    var alphabetHome by remember { mutableStateOf(store0.bool("alphabet_home", store0.bool("alphabet_on", true))) }
    var alphabetApps by remember { mutableStateOf(store0.bool("alphabet_apps", true)) }
    // 1.1.0: estilo do alfabeto (0 pilula, 1 discreto) e espacamento
    // da lista de apps (0 compacto, 1 confortavel).
    var alphabetStyle by remember { mutableStateOf(store0.int("alphabet_style", 0)) }
    var listSpacing by remember { mutableStateOf(store0.int("list_spacing", 1)) }
    var layoutFull by remember { mutableStateOf(store0.bool("layout_full", false)) }
    var appFont by remember { mutableStateOf(store0.float("app_font", 18f).coerceIn(14f, 22f)) }
    var glassShine by remember { mutableStateOf(store0.bool("glass_shine", true)) }
    var searchKeyboard by remember { mutableStateOf(store0.bool("search_keyboard", true)) }
    var notifCenterOn by remember { mutableStateOf(store0.bool("notif_center_on", true)) }
    var elastic by remember { mutableStateOf(store0.int("elastic", 1).coerceIn(0, 2)) }
    var reduceMotion by remember { mutableStateOf(store0.bool("reduce_motion", false)) }
    var hapticsOn by remember { mutableStateOf(store0.bool("haptics_on", true)) }
    // 0.9.0: modos do dia, mais usados, ocultos e renomes (tudo local).
    var dayModesOn by remember { mutableStateOf(store0.bool("day_modes_on", true)) }
    var modeStartManha by remember { mutableStateOf(store0.int("mode_start_manha", 6 * 60).coerceIn(0, 1439)) }
    var modeStartTrabalho by remember { mutableStateOf(store0.int("mode_start_trabalho", 9 * 60).coerceIn(0, 1439)) }
    var modeStartNoite by remember { mutableStateOf(store0.int("mode_start_noite", 18 * 60).coerceIn(0, 1439)) }
    var mostUsedOn by remember { mutableStateOf(store0.bool("most_used_on", true)) }
    var hiddenKeys by remember { mutableStateOf(store0.loadHidden()) }
    var renames by remember { mutableStateOf(store0.loadRenames()) }
    var launchCounts by remember { mutableStateOf(store0.loadLaunchCounts()) }
    // De qual modo o conjunto visivel de favoritos foi carregado.
    var loadedMode by remember { mutableStateOf<DayMode?>(null) }
    var favoritesLoaded by remember { mutableStateOf(false) }
    var favDragActive by remember { mutableStateOf(false) }
    var renameApp by remember { mutableStateOf<AppEntry?>(null) }
    // 1.0.0: sons de vidro, abertura, backup e papel de parede aurora.
    var glassSoundsOn by remember { mutableStateOf(store0.bool("glass_sounds", false)) }
    var showOnboarding by remember {
        mutableStateOf(!store0.bool("onboarding_done", false))
    }
    var backupMessage by remember { mutableStateOf<String?>(null) }
    var wallpaperDone by remember { mutableStateOf(false) }
    fun modeStartsMap(): Map<DayMode, Int> = mapOf(
        DayMode.MANHA to modeStartManha,
        DayMode.TRABALHO to modeStartTrabalho,
        DayMode.NOITE to modeStartNoite,
    )
    fun currentModeNow(): DayMode {
        val cal = Calendar.getInstance()
        return dayModeAt(
            cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE),
            modeStartsMap(),
        )
    }
    LaunchedEffect(
        glassVeil, elastic, reduceMotion, hapticsOn, appFont, glassShine,
        glassSoundsOn,
    ) {
        AuroraPerf.glassVeil = glassVeil
        AuroraPerf.elastic = elastic
        AuroraPerf.reduceMotion = reduceMotion
        AuroraPerf.haptics = hapticsOn
        AuroraPerf.appFont = appFont
        AuroraPerf.glassShine = glassShine
        AuroraPerf.glassSounds = glassSoundsOn
    }
    var selectedLetter by remember { mutableStateOf<String?>(null) }
    var query by remember { mutableStateOf("") }
    val listState = rememberLazyListState()
    // Busca universal (0.8.0): resultados reais, recarregados com
    // debounce a cada tecla; acoes derivam do padrao digitado.
    var contactHits by remember { mutableStateOf<List<ContactHit>>(emptyList()) }
    var eventHits by remember { mutableStateOf<List<EventHit>>(emptyList()) }
    val universalActions = remember(query) { parseUniversalActions(query) }
    val keyboard = LocalSoftwareKeyboardController.current
    val folders = remember { mutableStateListOf<Folder>() }
    var popup by remember { mutableStateOf<PopupState?>(null) }
    var folderMenu by remember { mutableStateOf<Folder?>(null) }
    var renameFolder by remember { mutableStateOf<Folder?>(null) }
    var openFolderId by remember { mutableStateOf<String?>(null) }
    var folderMounted by remember { mutableStateOf(false) }
    val folderMorph = remember { Animatable(0f) }
    LaunchedEffect(openFolderId) {
        if (openFolderId != null) {
            folderMounted = true
            folderMorph.animateTo(1f, spring(dampingRatio = 0.90f, stiffness = 300f))
        } else if (folderMounted) {
            folderMorph.animateTo(0f, spring(dampingRatio = 0.90f, stiffness = 300f))
            folderMounted = false
        }
    }
    var now by remember { mutableStateOf(Date()) }
    var event by remember { mutableStateOf<NextEvent?>(null) }
    var weather by remember { mutableStateOf<String?>(null) }
    var permTick by remember { mutableStateOf(0) }

    val scope = rememberCoroutineScope()
    var backdropTick by remember { mutableStateOf(0) }
    val photoLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                withContext(Dispatchers.IO) { saveGlassPhoto(context, uri) }
                backdropTick++
            }
        }
    }
    val permLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permTick++ }
    // Contatos/calendario da busca: permissao pedida so ao buscar,
    // pelo convite discreto na secao correspondente.
    val searchPermLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { permTick++ }
    // Backup (1.0.0): arquivo escolhido pelo usuario, JSON completo.
    val exportBackupLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val ok = withContext(Dispatchers.IO) {
                    try {
                        val out = context.contentResolver.openOutputStream(uri)
                            ?: return@withContext false
                        out.use {
                            it.write(store0.exportJson().toByteArray(Charsets.UTF_8))
                        }
                        true
                    } catch (_: Throwable) { false }
                }
                backupMessage = if (ok) "Backup exportado."
                    else "Não consegui exportar o backup."
            }
        }
    }
    val importBackupLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val ok = withContext(Dispatchers.IO) {
                    try {
                        val text = context.contentResolver.openInputStream(uri)
                            ?.bufferedReader()?.readText()
                            ?: return@withContext false
                        store0.importJson(text)
                    } catch (_: Throwable) { false }
                }
                if (ok) {
                    // Recarrega tudo do zero com o backup restaurado.
                    (context as? Activity)?.recreate()
                } else {
                    backupMessage = "Não consegui ler esse backup."
                }
            }
        }
    }
    LaunchedEffect(query, permTick) {
        if (query.isBlank()) {
            contactHits = emptyList(); eventHits = emptyList()
        } else {
            delay(250)
            val contactQuery =
                if (normalize(query.trim()).startsWith("ligar ")) {
                    query.trim().substringAfter(' ')
                } else query
            val (c, e) = withContext(Dispatchers.IO) {
                searchContacts(context, contactQuery) to searchEvents(context, query)
            }
            contactHits = c; eventHits = e
        }
    }

    // Superficies EXCLUSIVAS (0.4.1): home XOR apps XOR notificacoes.
    // Abrir uma fecha a outra -- nada de relogio duplicado nem card
    // vazando atras da superficie ativa.
    fun animateDrawer(open: Boolean) {
        drawerJob?.cancel()
        drawerSnapJob?.cancel()
        if (open) appsMounted = true
        drawerJob = scope.launch {
            morph.animateTo(
                if (open) 1f else 0f,
                spring(dampingRatio = 0.90f, stiffness = 300f),
            )
            if (!open && !appsMode) {
                appsMounted = false
                query = ""
                selectedLetter = null
            }
        }
    }
    fun openApps(letter: String?, focusSearch: Boolean) {
        if (letter != null) { selectedLetter = letter; query = "" }
        autoFocusSearch = focusSearch && searchKeyboard
        notifMode = false
        openFolderId = null
        if (!appsMode) { tick(); GlassSound.play(true) }
        appsMode = true
        animateDrawer(true)
    }
    fun openNotif() {
        if (!notifCenterOn) return
        keyboard?.hide()
        appsMode = false
        animateDrawer(false)
        openFolderId = null
        if (!notifMode) { tick(); GlassSound.play(true) }
        notifMode = true
    }
    fun closeApps(withTick: Boolean = true) {
        keyboard?.hide()
        if (withTick && (appsMode || morph.value > 0.02f)) {
            tick(); GlassSound.play(false)
        }
        appsMode = false
        animateDrawer(false)
    }
    // Cliques da busca universal: fecha a gaveta e abre no sistema.
    fun openContact(hit: ContactHit) {
        tick(); closeApps(withTick = false)
        try {
            val intent = if (hit.number.isNotBlank()) {
                Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + hit.number))
            } else {
                Intent(
                    Intent.ACTION_VIEW,
                    ContentUris.withAppendedId(
                        ContactsContract.Contacts.CONTENT_URI, hit.contactId,
                    ),
                )
            }
            context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        } catch (_: Exception) { }
    }
    fun openEvent(hit: EventHit) {
        tick(); closeApps(withTick = false)
        try {
            context.startActivity(
                Intent(
                    Intent.ACTION_VIEW,
                    ContentUris.withAppendedId(
                        CalendarContract.Events.CONTENT_URI, hit.eventId,
                    ),
                ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            )
        } catch (_: Exception) { }
    }
    fun runUniversalAction(action: UniversalAction) {
        tick(); closeApps(withTick = false)
        try {
            val intent = when (action.kind) {
                "timer" -> Intent(AlarmClock.ACTION_SET_TIMER)
                    .putExtra(AlarmClock.EXTRA_LENGTH, action.a)
                    .putExtra(AlarmClock.EXTRA_SKIP_UI, false)
                "alarm" -> Intent(AlarmClock.ACTION_SET_ALARM)
                    .putExtra(AlarmClock.EXTRA_HOUR, action.a)
                    .putExtra(AlarmClock.EXTRA_MINUTES, action.b)
                    .putExtra(AlarmClock.EXTRA_SKIP_UI, false)
                else -> {
                    val hit = contactHits.firstOrNull {
                        normalize(it.name).contains(action.text)
                    }
                    if (hit != null && hit.number.isNotBlank()) {
                        Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + hit.number))
                    } else Intent(Intent.ACTION_DIAL)
                }
            }
            context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        } catch (_: Exception) { }
    }
    fun persistAll() {
        val store = FavoritesStore(context)
        store.save(favorites)
        // Espelha no conjunto do modo carregado (0.9.0).
        loadedMode?.let { store.saveFavoritesSlot(it.slot, favorites) }
        store.saveFolders(folders)
    }
    fun validFavKeys(keys: List<String>): List<String> = keys.filter { k ->
        k !in hiddenKeys && (apps.any { it.key == k } ||
            (k.startsWith("folder:") &&
                folders.any { it.id == k.removePrefix("folder:") }))
    }
    /** Troca o conjunto visivel pro modo [mode], salvando o atual antes. */
    fun switchToMode(mode: DayMode) {
        if (loadedMode == mode) return
        val store = FavoritesStore(context)
        loadedMode?.let { store.saveFavoritesSlot(it.slot, favorites) }
        val slotKeys = store.loadFavoritesSlot(mode.slot)
        if (slotKeys != null) {
            val valid = validFavKeys(slotKeys)
            favorites.clear(); favorites.addAll(valid)
        } else {
            // Primeiro uso do modo: nasce igual ao conjunto atual.
            store.saveFavoritesSlot(mode.slot, favorites)
        }
        loadedMode = mode
        persistAll()
    }
    fun setDayModesOn(on: Boolean) {
        dayModesOn = on
        store0.saveBool("day_modes_on", on)
        if (!favoritesLoaded) return
        if (on) {
            switchToMode(currentModeNow())
        } else {
            loadedMode?.let {
                FavoritesStore(context).saveFavoritesSlot(it.slot, favorites)
            }
            loadedMode = null
            persistAll()
        }
    }
    /** Conta a abertura no aparelho (0.9.0) e abre o app. */
    fun launchCounted(app: AppEntry) {
        val updated = launchCounts + (app.key to ((launchCounts[app.key] ?: 0) + 1))
        launchCounts = updated
        store0.saveLaunchCounts(updated)
        launchApp(context, app)
    }
    fun hideApp(app: AppEntry) {
        val updated = hiddenKeys + app.key
        hiddenKeys = updated
        store0.saveHidden(updated)
        favorites.remove(app.key)
        // Tambem sai dos conjuntos dos outros modos.
        val store = FavoritesStore(context)
        DayMode.entries.forEach { mode ->
            store.loadFavoritesSlot(mode.slot)?.let { keys ->
                if (app.key in keys) {
                    store.saveFavoritesSlot(mode.slot, keys - app.key)
                }
            }
        }
        persistAll()
    }
    fun restoreHidden(key: String) {
        val updated = hiddenKeys - key
        hiddenKeys = updated
        store0.saveHidden(updated)
    }
    fun setRename(app: AppEntry, name: String?) {
        val clean = name?.trim().orEmpty()
        val updated = if (clean.isBlank()) renames - app.key
            else renames + (app.key to clean)
        renames = updated
        store0.saveRenames(updated)
    }
    /** Soltar um favorito sobre outro cria pasta com os dois (0.9.0). */
    fun createFolderFromPair(dragged: AppEntry, target: AppEntry) {
        val targetIndex = favorites.indexOf(target.key)
        val id = System.currentTimeMillis().toString()
        val folder = Folder(id, "Pasta", listOf(target.key, dragged.key))
        folders.add(folder)
        favorites.remove(dragged.key)
        favorites.remove(target.key)
        val insertAt = targetIndex.coerceIn(0, favorites.size)
        favorites.add(insertAt, "folder:$id")
        persistAll()
        tick()
        renameFolder = folder
    }
    fun addToFolder(app: AppEntry, folderId: String?) {
        val targetId = folderId ?: System.currentTimeMillis().toString()
        if (folderId == null) {
            folders.add(Folder(targetId, "Pasta", listOf(app.key)))
        } else {
            val idx = folders.indexOfFirst { it.id == folderId }
            if (idx >= 0 && app.key !in folders[idx].appKeys) {
                folders[idx] = folders[idx].copy(appKeys = folders[idx].appKeys + app.key)
            }
        }
        // Sai da lista solta e a pasta entra nos favoritos.
        favorites.remove(app.key)
        val entry = "folder:$targetId"
        if (entry !in favorites) favorites.add(entry)
        persistAll()
        if (folderId == null) {
            renameFolder = folders.firstOrNull { it.id == targetId }
        }
    }
    fun removeFromFolder(app: AppEntry, folderId: String) {
        val idx = folders.indexOfFirst { it.id == folderId }
        if (idx < 0) return
        val updated = folders[idx].copy(appKeys = folders[idx].appKeys - app.key)
        if (updated.appKeys.isEmpty()) {
            folders.removeAt(idx)
            favorites.remove("folder:$folderId")
            if (openFolderId == folderId) openFolderId = null
        } else {
            folders[idx] = updated
        }
        if (app.key !in favorites) favorites.add(app.key)
        persistAll()
    }
    fun deleteFolder(folder: Folder) {
        folders.removeAll { it.id == folder.id }
        favorites.remove("folder:${folder.id}")
        folder.appKeys.forEach { k -> if (k !in favorites) favorites.add(k) }
        if (openFolderId == folder.id) openFolderId = null
        persistAll()
    }
    /**
     * Soltura de favorito arrastado (0.9.0): zona "folder" (meio da
     * linha alvo) cria pasta / entra na pasta; "before"/"after"
     * (bordas da linha) reordena. Arrastar pasta so reordena.
     */
    fun dropFavorite(dragKey: String, targetKey: String, zone: String) {
        if (dragKey == targetKey) return
        if (zone == "folder" && !dragKey.startsWith("folder:")) {
            val draggedApp = apps.firstOrNull { it.key == dragKey }
            if (draggedApp != null) {
                if (targetKey.startsWith("folder:")) {
                    tick()
                    addToFolder(draggedApp, targetKey.removePrefix("folder:"))
                    return
                }
                val targetApp = apps.firstOrNull { it.key == targetKey }
                if (targetApp != null) {
                    createFolderFromPair(draggedApp, targetApp)
                    return
                }
            }
        }
        val from = favorites.indexOf(dragKey)
        if (from < 0) return
        favorites.removeAt(from)
        var to = favorites.indexOf(targetKey)
        if (to < 0) to = favorites.size - 1
        if (zone == "after") to += 1
        favorites.add(to.coerceIn(0, favorites.size), dragKey)
        persistAll()
        tick()
    }
    fun finishOnboarding() {
        store0.saveBool("onboarding_done", true)
        showOnboarding = false
        GlassSound.play(true)
    }
    // Folha escura so na home/apps/notificacoes; configuracoes, popup e
    // pasta mantem vidro claro com texto escuro.
    AuroraPerf.darkSheet = layoutFull && !showSettings && popup == null &&
        openFolderId == null && folderMenu == null && renameFolder == null &&
        renameApp == null && !showOnboarding
    BackHandler(enabled = showOnboarding) { finishOnboarding() }
    BackHandler(enabled = popup != null) { popup = null }
    BackHandler(enabled = openFolderId != null) {
        tick(); GlassSound.play(false); openFolderId = null
    }
    BackHandler(enabled = appsMode) { closeApps() }
    BackHandler(enabled = notifMode) {
        tick(); GlassSound.play(false); notifMode = false
    }
    BackHandler(enabled = showSettings) {
        GlassSound.play(false); showSettings = false
    }

    LaunchedEffect(Unit) {
        val loaded = withContext(Dispatchers.IO) { loadApps(context) }
        apps = loaded
        val store = FavoritesStore(context)
        if (store.isFirstRun()) {
            val preferred = listOf("telefone", "camera", "chrome", "gmail", "whatsapp")
            val picks = preferred.mapNotNull { p ->
                loaded.firstOrNull { it.norm.contains(p) }
            }.map { it.key }
            favorites.addAll(picks.ifEmpty { loaded.take(5).map { it.key } })
            store.save(favorites)
            if (dayModesOn) {
                // Todos os modos nascem com o mesmo conjunto inicial.
                DayMode.entries.forEach {
                    store.saveFavoritesSlot(it.slot, favorites)
                }
                loadedMode = currentModeNow()
            }
        } else {
            val loadedFolders = store.loadFolders()
            folders.addAll(loadedFolders)
            favorites.addAll(store.load().filter { k ->
                loaded.any { it.key == k } ||
                    (k.startsWith("folder:") &&
                        loadedFolders.any { it.id == k.removePrefix("folder:") })
            })
            if (dayModesOn) {
                val mode = currentModeNow()
                val slotKeys = store.loadFavoritesSlot(mode.slot)
                if (slotKeys != null) {
                    val valid = slotKeys.filter { k ->
                        k !in hiddenKeys && (loaded.any { it.key == k } ||
                            (k.startsWith("folder:") &&
                                loadedFolders.any { it.id == k.removePrefix("folder:") }))
                    }
                    favorites.clear(); favorites.addAll(valid)
                } else {
                    DayMode.entries.forEach {
                        store.saveFavoritesSlot(it.slot, favorites)
                    }
                }
                loadedMode = mode
            }
        }
        favoritesLoaded = true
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

    val currentMode = remember(now, modeStartManha, modeStartTrabalho, modeStartNoite) {
        val cal = Calendar.getInstance().apply { time = now }
        dayModeAt(
            cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE),
            modeStartsMap(),
        )
    }
    // Virada de modo pelo relogio: troca o conjunto de favoritos.
    LaunchedEffect(currentMode, dayModesOn, favoritesLoaded) {
        if (favoritesLoaded && dayModesOn && loadedMode != null &&
            loadedMode != currentMode
        ) {
            switchToMode(currentMode)
        }
    }
    // Nome personalizado vale em favoritos, busca e lista (0.9.0):
    // a copia exibida ja nasce com label/norm trocados.
    val displayApps = remember(apps, renames) {
        if (renames.isEmpty()) apps else apps.map { app ->
            val custom = renames[app.key]
            if (custom == null) app
            else app.copy(label = custom, norm = normalize(custom))
        }.sortedBy { it.norm }
    }
    val visibleApps = remember(displayApps, hiddenKeys) {
        if (hiddenKeys.isEmpty()) displayApps
        else displayApps.filter { it.key !in hiddenKeys }
    }
    val mostUsedApps = remember(visibleApps, launchCounts, mostUsedOn) {
        if (!mostUsedOn) emptyList() else visibleApps
            .filter { (launchCounts[it.key] ?: 0) > 0 }
            .sortedByDescending { launchCounts[it.key] ?: 0 }
            .take(5)
    }
    val favoriteItems = remember(displayApps, favorites.toList(), folders.toList(), hiddenKeys) {
        favorites.mapNotNull { k ->
            if (k.startsWith("folder:")) {
                folders.firstOrNull { it.id == k.removePrefix("folder:") }?.let { f ->
                    FavItem.Fld(
                        f,
                        f.appKeys.filter { it !in hiddenKeys }
                            .mapNotNull { ak -> displayApps.firstOrNull { it.key == ak } },
                    )
                }
            } else if (k in hiddenKeys) {
                null
            } else {
                displayApps.firstOrNull { it.key == k }?.let { FavItem.App(it) }
            }
        }
    }
    val hojeStretch = rememberGlassStretchState()
    val favStretch = rememberGlassStretchState()

    BoxWithConstraints(Modifier.fillMaxSize()) {
        val screenW = maxWidth
        val screenH = maxHeight
        val density = LocalDensity.current
        val screenWpx = with(density) { screenW.toPx() }
        val screenHpx = with(density) { screenH.toPx() }
        val statusTopPx = WindowInsets.statusBars.getTop(density).toFloat()
        // Wallpaper desfocado em cache, carregado uma vez fora da UI.
        var backdrop by remember(screenW, screenH) { mutableStateOf<GlassBackdrop?>(null) }
        LaunchedEffect(screenW, screenH, backdropTick) {
            if (!AuroraPerf.reduced) {
                backdrop = withContext(Dispatchers.IO) {
                    loadGlassBackdrop(context, screenWpx.toInt(), screenHpx.toInt())
                }
            }
        }
        // Proporcoes da ilustracao aprovada: cards ~78% da largura, margem
        // esquerda ~7%, Hoje ~28% da altura, vao ~2%, Favoritos ~48%.
        // No modo apps a coluna estica: Hoje encolhe virando busca e a
        // lista ocupa o restante, na MESMA coluna de vidro.
        val railVisible = if (appsMode) alphabetApps else alphabetHome
        val sideGap = if (layoutFull) 18.dp else screenW * 0.07f
        val cardWidth = if (layoutFull) {
            screenW - 36.dp - if (railVisible) 40.dp else 0.dp
        } else screenW * 0.78f
        // Mao esquerda: coluna encosta a direita, alfabeto a esquerda.
        val cardXpx = if (leftHanded) {
            screenWpx - with(density) { (sideGap + cardWidth).toPx() }
        } else {
            with(density) { sideGap.toPx() }
        }
        val topYpx = statusTopPx + with(density) { (screenH * 0.02f).toPx() }
        val gapPx = with(density) { (screenH * 0.02f).toPx() }
        // Altura manual (0.4.2): a coluna Hoje+Favoritos segue o
        // ajuste do usuario ao vivo, mantendo a proporcao 28:48.
        // Alturas derivadas do morph (0.8.0): arrastar move a gaveta
        // 1:1 com o dedo; a mola do morph anima abrir/fechar.
        val mv = morph.value.coerceIn(0f, 1f)
        val homeTop = when {
            !showHoje -> 0.dp
            layoutFull -> screenH * 0.27f
            else -> screenH * ((cardHeightPct - 0.02f) * 28f / 76f)
        }
        val topHeight = homeTop + (screenH * 0.165f - homeTop) * mv
        val homeColumn = if (layoutFull) screenH * 0.93f else screenH * cardHeightPct
        val columnHeight = homeColumn + (screenH * 0.88f - homeColumn) * mv
        // Percurso do dedo pra gaveta inteira e decisoes ao soltar.
        val drawerRangePx = screenHpx * 0.42f
        val homeDragY: (Float, Float, Float) -> Unit = { _, totalY, _ ->
            // Arrastando favorito pra pasta/reordenar: a gaveta nao mexe.
            if (!favDragActive && (totalY < 0f || morph.value > 0f)) {
                appsMounted = true
                drawerJob?.cancel()
                val prog = (-totalY / drawerRangePx).coerceIn(0f, 1f)
                drawerSnapJob?.cancel()
                drawerSnapJob = scope.launch { morph.snapTo(prog) }
            }
        }
        val homeDragYEnd: (Float, Float, Float) -> Unit = { totalX, totalY, velY ->
            if (favDragActive) {
                // Soltura do favorito: quem decide e o drop, nao a gaveta.
            } else {
            val prog = (-totalY / drawerRangePx).coerceIn(0f, 1f)
            when {
                prog >= 0.32f || velY < -1000f -> openApps(null, true)
                totalY > with(density) { 140.dp.toPx() } &&
                    kotlin.math.abs(totalY) > kotlin.math.abs(totalX) -> openNotif()
                morph.value > 0.01f || prog > 0.01f -> closeApps()
            }
            }
        }
        val closeDragProgress: (Float) -> Unit = { totalY ->
            drawerJob?.cancel()
            val prog = (1f - totalY / drawerRangePx).coerceIn(0f, 1f)
            drawerSnapJob?.cancel()
            drawerSnapJob = scope.launch { morph.snapTo(prog) }
        }
        val closeDragRelease: (Float, Float) -> Unit = { totalY, velY ->
            if (totalY / drawerRangePx >= 0.32f || velY > 1000f) closeApps()
            else { tick(); animateDrawer(true) }
        }
        // Modo tela inteira (0.7.0): folha unica de vidro escuro cobrindo
        // a tela toda -- foco no uso, sem cards separados.
        if (layoutFull) {
            Box(
                Modifier.fillMaxSize()
                    .glassBackdrop(backdrop, { Offset.Zero }, forceDark = true)
                    .background(
                        // Veu escuro preto-azulado 0,26 sobre o backdrop
                        // normalizado x0,94 (calibracao 0.8.0).
                        Brush.verticalGradient(
                            listOf(
                                Color(0xFF0B1020).copy(alpha = 0.29f),
                                Color(0xFF0B1020).copy(alpha = 0.26f),
                                Color(0xFF0B1020).copy(alpha = 0.30f),
                            )
                        )
                    )
                    .drawBehind {
                        drawRect(
                            Brush.verticalGradient(
                                0f to Color.White.copy(alpha = 0.20f),
                                0.18f to Color.Transparent,
                            )
                        )
                        drawRect(
                            Brush.verticalGradient(
                                0.82f to Color.Transparent,
                                1f to Color.Black.copy(alpha = 0.16f),
                            )
                        )
                    }
                    .glassShineSweep()
            )
        }
        // Toque cinematografico (1.1.0): vinheta suave nas bordas +
        // degradê amanhecer (rosa/dourado) sobre o vidro, sem tocar
        // nos gestos. Lido na fase de desenho.
        Box(
            Modifier.fillMaxSize().drawBehind {
                drawRect(
                    Brush.radialGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.Transparent,
                            Color.Black.copy(alpha = 0.20f),
                        ),
                        center = Offset(size.width / 2f, size.height * 0.42f),
                        radius = size.maxDimension * 0.78f,
                    )
                )
                drawRect(
                    Brush.verticalGradient(
                        0f to Color(0xFFF2C46D).copy(alpha = 0.07f),
                        0.35f to Color(0xFFE8A0B4).copy(alpha = 0.045f),
                        0.75f to Color.Transparent,
                        1f to Color(0xFF0B1020).copy(alpha = 0.10f),
                    )
                )
            }
        )
        // Veu suave atras dos cards no modo apps (legibilidade), lido na
        // fase de desenho: nao recompoe a arvore durante a animacao.
        Box(
            Modifier.fillMaxSize()
                .graphicsLayer { alpha = (morph.value * 0.30f).coerceIn(0f, 0.30f) }
                .background(Color(0xFF10131F))
        )
        Column(
            Modifier
                .graphicsLayer {
                    // Sob o centro de notificacoes a home some por
                    // completo (alpha zero), sem fantasma atras.
                    val v = maxOf(notifMorph.value, folderMorph.value, settingsMorph.value)
                    alpha = (1f - v * 2.6f).coerceIn(0f, 1f)
                    scaleY = 1f - 0.03f * v
                    translationY = -28f * v
                    transformOrigin = TransformOrigin(0.5f, 0f)
                }
                .align(if (leftHanded) Alignment.TopEnd else Alignment.TopStart)
                .statusBarsPadding()
                .imePadding()
                .padding(
                    start = if (leftHanded) 0.dp else sideGap,
                    end = if (leftHanded) sideGap else 0.dp,
                    top = screenH * 0.02f,
                )
                .width(cardWidth)
                .height(columnHeight)
        ) {
            CardSurface(
                modifier = Modifier.width(cardWidth).height(topHeight)
                    .glassEntrance(0)
                    .then(
                        if (appsMode) Modifier.drawerCloseDrag(
                            atTop = {
                                listState.firstVisibleItemIndex == 0 &&
                                    listState.firstVisibleItemScrollOffset == 0
                            },
                            onProgress = closeDragProgress,
                            onRelease = closeDragRelease,
                        )
                        else Modifier.glassStretchDrag(
                            hojeStretch,
                            onDragY = homeDragY, onDragYEnd = homeDragYEnd,
                        )
                    ),
                fillContent = true,
                plain = layoutFull,
                stretch = hojeStretch,
                backdrop = backdrop,
                backdropOffset = { Offset(cardXpx, topYpx) },
            ) {
                Box(Modifier.fillMaxSize()) {
                    Box(
                        Modifier.fillMaxSize().graphicsLayer {
                            val v = morph.value
                            alpha = (1f - v * 3.2f).coerceIn(0f, 1f)
                            scaleY = 1f - 0.04f * v
                            transformOrigin = TransformOrigin(0.5f, 0f)
                        }
                    ) {
                        HojeContent(
                            now = now,
                            weather = if (weatherOn) weather else null,
                            event = if (eventOn) event else null,
                            showEvent = eventOn,
                            modeLabel = if (dayModesOn) currentMode.label else null,
                            modeGreeting = if (dayModesOn) currentMode.greeting else null,
                            enabled = !appsMode,
                            onTapClock = {
                                try {
                                    context.startActivity(
                                        Intent(android.provider.AlarmClock.ACTION_SHOW_ALARMS)
                                            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                    )
                                } catch (_: Exception) { }
                            },
                            onLongPressClock = {
                                GlassSound.play(true); showSettings = true
                            },
                            onTapDate = {
                                permLauncher.launch(
                                    arrayOf(
                                        Manifest.permission.READ_CALENDAR,
                                        Manifest.permission.ACCESS_COARSE_LOCATION,
                                    )
                                )
                            },
                        )
                    }
                    if (appsMounted) {
                        Box(
                            Modifier.fillMaxSize().graphicsLayer {
                                val v = morph.value
                                alpha = ((v - 0.38f) * 2.6f).coerceIn(0f, 1f)
                                scaleY = 0.94f + 0.06f * v
                                transformOrigin = TransformOrigin(0.5f, 0.5f)
                            }
                        ) {
                            SearchContent(
                                query = query,
                                onQuery = { query = it },
                                letter = selectedLetter,
                                autoFocus = autoFocusSearch,
                                enabled = appsMode,
                                onClose = { closeApps() },
                                onSearch = {
                                    visibleApps.firstOrNull {
                                        query.isBlank() || it.norm.contains(normalize(query))
                                    }?.let { app ->
                                        tick(); closeApps(withTick = false)
                                        launchCounted(app)
                                    }
                                },
                            )
                        }
                    }
                }
            }
            if (layoutFull) {
                Box(Modifier.width(cardWidth).padding(horizontal = 20.dp).height(1.dp)
                    .background(Color.White.copy(alpha = 0.16f)))
            } else Spacer(Modifier.height(screenH * 0.02f))
            CardSurface(
                modifier = Modifier.width(cardWidth).weight(1f)
                    .glassEntrance(90)
                    .then(
                        if (appsMode) Modifier.drawerCloseDrag(
                            atTop = {
                                listState.firstVisibleItemIndex == 0 &&
                                    listState.firstVisibleItemScrollOffset == 0
                            },
                            onProgress = closeDragProgress,
                            onRelease = closeDragRelease,
                        )
                        else Modifier.glassStretchDrag(
                            favStretch,
                            onDragY = homeDragY, onDragYEnd = homeDragYEnd,
                        )
                    ),
                fillContent = true,
                plain = layoutFull,
                stretch = favStretch,
                backdrop = backdrop,
                backdropOffset = {
                    Offset(cardXpx, topYpx + with(density) { topHeight.toPx() } + gapPx)
                },
            ) {
                Box(Modifier.fillMaxSize()) {
                    Box(
                        Modifier.fillMaxSize().graphicsLayer {
                            val v = morph.value
                            alpha = (1f - v * 3.2f).coerceIn(0f, 1f)
                            scaleY = 1f + 0.025f * v
                            transformOrigin = TransformOrigin(0.5f, 1f)
                        }
                    ) {
                        FavoritosContent(
                            items = favoriteItems,
                            enabled = !appsMode && openFolderId == null,
                            onOpenApp = { tick(); launchCounted(it) },
                            onDropFavorite = { dragKey, targetKey, zone ->
                                dropFavorite(dragKey, targetKey, zone)
                            },
                            onDragActive = { favDragActive = it },
                            onOpenFolder = { f ->
                                tick(); GlassSound.play(true)
                                appsMode = false
                                notifMode = false
                                openFolderId = f.id
                            },
                            onLongPressApp = { app, anchor ->
                                popup = PopupState(app, anchor)
                            },
                            onLongPressFolder = { folderMenu = it },
                        )
                    }
                    if (appsMounted) {
                        Box(
                            Modifier.fillMaxSize().graphicsLayer {
                                val v = morph.value
                                alpha = ((v - 0.38f) * 2.6f).coerceIn(0f, 1f)
                                // A lista nasce esticando de baixo, como vidro.
                                scaleY = 0.95f + 0.05f * v
                                translationY = (1f - v) * 24f
                                transformOrigin = TransformOrigin(0.5f, 1f)
                            }
                        ) {
                            AppsListContent(
                                apps = visibleApps,
                                mostUsed = mostUsedApps,
                                favorites = favorites,
                                query = query,
                                selectedLetter = selectedLetter,
                                listState = listState,
                                enabled = appsMode,
                                contacts = contactHits,
                                events = eventHits,
                                actions = universalActions,
                                contactsGranted = hasContactsPermission(context),
                                calendarGranted = hasCalendarPermission(context),
                                onRequestContacts = {
                                    searchPermLauncher.launch(
                                        Manifest.permission.READ_CONTACTS
                                    )
                                },
                                onRequestCalendar = {
                                    searchPermLauncher.launch(
                                        Manifest.permission.READ_CALENDAR
                                    )
                                },
                                onContact = { openContact(it) },
                                onEvent = { openEvent(it) },
                                onAction = { runUniversalAction(it) },
                                onOpen = { app ->
                                    tick(); closeApps(withTick = false)
                                    launchCounted(app)
                                },
                                onLongPress = { app, anchor -> popup = PopupState(app, anchor) },
                                listSpacing = listSpacing,
                                onOpenAuroraSettings = {
                                    GlassSound.play(true); showSettings = true
                                },
                            )
                        }
                    }
                    if (!appsMode && !notifMode && !layoutFull) {
                        // Arrastar a borda inferior ajusta a altura dos
                        // cards direto na home (0.4.2), persistido.
                        Box(
                            Modifier
                                .align(Alignment.BottomCenter)
                                .padding(bottom = 7.dp)
                                .width(64.dp)
                                .height(18.dp)
                                .clip(RoundedCornerShape(9.dp))
                                .background(Color.White.copy(alpha = 0.30f))
                                .border(1.dp, Color.White.copy(alpha = 0.75f), RoundedCornerShape(9.dp))
                                .pointerInput(screenHpx) {
                                    detectVerticalDragGestures(
                                        onDragEnd = {
                                            FavoritesStore(context)
                                                .saveCardHeightPct(cardHeightPct)
                                        },
                                        onVerticalDrag = { change, dragAmount ->
                                            change.consume()
                                            cardHeightPct = (cardHeightPct +
                                                dragAmount / screenHpx)
                                                .coerceIn(0.60f, 0.92f)
                                        },
                                    )
                                },
                            contentAlignment = Alignment.Center,
                        ) {
                            Box(
                                Modifier.width(28.dp).height(3.dp)
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(Ink.copy(alpha = 0.45f))
                            )
                        }
                    }
                }
            }
        }

        // (handle inserido dentro do card abaixo via overlay)
        // Alfabeto ancorado EMBAIXO, na zona do polegar (nunca no topo),
        // pilula de vidro com A-Z inteiro. Persistente nos dois estados:
        // tocar/arrastar morfa a mesma tela pra lista da letra.
        if (railVisible) AlphabetRail(
            enabled = !notifMode && openFolderId == null && !showSettings,
            modifier = Modifier
                .graphicsLayer {
                    alpha = (1f - maxOf(notifMorph.value, folderMorph.value, settingsMorph.value) * 2.6f).coerceIn(0f, 1f)
                }
                .align(if (leftHanded) Alignment.BottomStart else Alignment.BottomEnd)
                .padding(
                    start = if (leftHanded) 4.dp else 0.dp,
                    end = if (leftHanded) 0.dp else 4.dp,
                    bottom = screenH * 0.09f,
                )
                .width(34.dp)
                .height(screenH * 0.68f),
            style = alphabetStyle,
            onLetter = { letter -> openApps(letter, false) },
            backdrop = backdrop,
            backdropOffset = {
                Offset(
                    if (leftHanded) with(density) { 4.dp.toPx() }
                    else screenWpx - with(density) { 34.dp.toPx() },
                    screenHpx * 0.29f,
                )
            },
        )

        // Centro de notificacoes morfando na mesma tela (vidro sutil):
        // relogio grande translucido + cards de vidro das notificacoes.
        if (notifMounted) {
            NotificationCenter(
                now = now,
                morph = { notifMorph.value },
                backdrop = backdrop,
                onClose = { tick(); GlassSound.play(false); notifMode = false },
            )
        }

        // Pasta de vidro aberta morfando na mesma tela (0.5.0):
        // superficie exclusiva, home some atras, voltar fecha elastico.
        if (folderMounted) {
            val folder = folders.firstOrNull { it.id == openFolderId }
            if (folder != null) {
                FolderOverlay(
                    folder = folder,
                    apps = folder.appKeys.filter { it !in hiddenKeys }
                        .mapNotNull { k -> displayApps.firstOrNull { it.key == k } },
                    morph = { folderMorph.value },
                    backdrop = backdrop,
                    onClose = { tick(); GlassSound.play(false); openFolderId = null },
                    onOpenApp = { app ->
                        tick()
                        openFolderId = null
                        launchCounted(app)
                    },
                    onLongPressApp = { app, anchor ->
                        popup = PopupState(app, anchor, fromFolderId = folder.id)
                    },
                )
            }
        }

        // 1.1.0: home limpa -- sem engrenagem nem A-/A+ na tela.
        // Configuracoes vivem como ultimo item da lista de apps.
        // Area de configuracao (0.6.0): superficie exclusiva de vidro,
        // minimalista -- categorias como cards espacados, so o essencial.
        if (settingsMounted) {
            SettingsSurface(
                morph = { settingsMorph.value },
                backdrop = backdrop,
                glassVeil = glassVeil,
                onGlassVeil = { glassVeil = it; store0.saveFloat("glass_veil", it) },
                onPickPhoto = { photoLauncher.launch("image/*") },
                hasPhoto = glassPhotoFile(context).exists(),
                onRemovePhoto = {
                    glassPhotoFile(context).delete(); backdropTick++
                },
                cardHeightPct = cardHeightPct,
                onCardHeight = { cardHeightPct = it; store0.saveCardHeightPct(it) },
                leftHanded = leftHanded,
                onLeftHanded = { leftHanded = it; store0.saveLeftHanded(it) },
                showHoje = showHoje,
                onShowHoje = { showHoje = it; store0.saveBool("show_hoje", it) },
                weatherOn = weatherOn,
                onWeather = { weatherOn = it; store0.saveBool("weather_on", it) },
                eventOn = eventOn,
                onEvent = { eventOn = it; store0.saveBool("event_on", it) },
                favoriteItems = favoriteItems,
                onMoveFavorite = { key, dir ->
                    val i = favorites.indexOf(key)
                    val j = i + dir
                    if (i >= 0 && j in favorites.indices) {
                        favorites[i] = favorites[j]; favorites[j] = key; persistAll()
                    }
                },
                onRemoveFavorite = { key -> favorites.remove(key); persistAll() },
                onClearFavorites = { favorites.clear(); persistAll() },
                layoutFull = layoutFull,
                onLayoutFull = { layoutFull = it; store0.saveBool("layout_full", it) },
                appFont = appFont,
                onAppFont = { appFont = it; store0.saveFloat("app_font", it) },
                glassShine = glassShine,
                onGlassShine = { glassShine = it; store0.saveBool("glass_shine", it) },
                alphabetHome = alphabetHome,
                onAlphabetHome = { alphabetHome = it; store0.saveBool("alphabet_home", it) },
                alphabetApps = alphabetApps,
                onAlphabetApps = { alphabetApps = it; store0.saveBool("alphabet_apps", it) },
                alphabetStyle = alphabetStyle,
                onAlphabetStyle = { alphabetStyle = it; store0.saveInt("alphabet_style", it) },
                listSpacing = listSpacing,
                onListSpacing = { listSpacing = it; store0.saveInt("list_spacing", it) },
                searchKeyboard = searchKeyboard,
                onSearchKeyboard = { searchKeyboard = it; store0.saveBool("search_keyboard", it) },
                notifAccess = hasNotificationAccess(context),
                notifCenterOn = notifCenterOn,
                onNotifCenter = { notifCenterOn = it; store0.saveBool("notif_center_on", it) },
                onOpenNotifAccess = {
                    try {
                        context.startActivity(
                            Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)
                                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        )
                    } catch (_: Exception) { }
                },
                elastic = elastic,
                onElastic = { elastic = it; store0.saveInt("elastic", it) },
                reduceMotion = reduceMotion,
                onReduceMotion = { reduceMotion = it; store0.saveBool("reduce_motion", it) },
                hapticsOn = hapticsOn,
                onHaptics = { hapticsOn = it; store0.saveBool("haptics_on", it) },
                dayModesOn = dayModesOn,
                onDayModes = { setDayModesOn(it) },
                currentModeLabel = currentMode.label,
                modeStartManha = modeStartManha,
                onModeStartManha = {
                    modeStartManha = it; store0.saveInt("mode_start_manha", it)
                },
                modeStartTrabalho = modeStartTrabalho,
                onModeStartTrabalho = {
                    modeStartTrabalho = it; store0.saveInt("mode_start_trabalho", it)
                },
                modeStartNoite = modeStartNoite,
                onModeStartNoite = {
                    modeStartNoite = it; store0.saveInt("mode_start_noite", it)
                },
                mostUsedOn = mostUsedOn,
                onMostUsed = { mostUsedOn = it; store0.saveBool("most_used_on", it) },
                hiddenApps = apps.filter { it.key in hiddenKeys }
                    .sortedBy { it.norm },
                onRestoreHidden = { restoreHidden(it) },
                glassSoundsOn = glassSoundsOn,
                onGlassSounds = {
                    glassSoundsOn = it; store0.saveBool("glass_sounds", it)
                    AuroraPerf.glassSounds = it
                    if (it) GlassSound.play(true)
                },
                wallpaperDone = wallpaperDone,
                onApplyAuroraWallpaper = {
                    scope.launch {
                        val ok = withContext(Dispatchers.IO) {
                            applyAuroraWallpaper(context)
                        }
                        wallpaperDone = ok
                        if (ok) backdropTick++
                    }
                },
                backupMessage = backupMessage,
                onExportBackup = {
                    exportBackupLauncher.launch("aurora-v-backup.json")
                },
                onImportBackup = {
                    importBackupLauncher.launch(
                        arrayOf("application/json", "text/plain", "*/*")
                    )
                },
                onReplayOnboarding = {
                    showSettings = false
                    showOnboarding = true
                },
                onClose = { GlassSound.play(false); showSettings = false },
            )
        }

        // Popup de vidro nascendo do ponto tocado (0.5.0).
        popup?.let { state ->
            AppPopup(
                state = state,
                folders = folders,
                isFavorite = favorites.contains(state.app.key),
                isHidden = state.app.key in hiddenKeys,
                customName = renames[state.app.key],
                originalLabel = apps.firstOrNull { it.key == state.app.key }?.label
                    ?: state.app.label,
                onHideToggle = {
                    val app = state.app
                    popup = null
                    if (app.key in hiddenKeys) restoreHidden(app.key)
                    else hideApp(app)
                    tick()
                },
                onRename = {
                    renameApp = state.app
                    popup = null
                },
                backdrop = backdrop,
                screenWpx = screenWpx,
                screenHpx = screenHpx,
                onDismiss = { popup = null },
                onToggleFavorite = {
                    if (favorites.contains(state.app.key)) {
                        favorites.remove(state.app.key)
                    } else {
                        favorites.add(state.app.key)
                    }
                    persistAll()
                    popup = null
                },
                onAddToFolder = { folderId ->
                    popup = null
                    addToFolder(state.app, folderId)
                },
                onRemoveFromFolder = {
                    val fid = state.fromFolderId
                    popup = null
                    if (fid != null) removeFromFolder(state.app, fid)
                },
            )
        }

        // Abertura do amanhecer (1.0.0): superficie exclusiva, so na
        // primeira vez (ou ao rever pelas configuracoes).
        if (showOnboarding) {
            DawnOnboarding(
                reducedMotion = reduceMotion,
                onFinish = { finishOnboarding() },
            )
        }
    }

    folderMenu?.let { folder ->
        Dialog(
            onDismissRequest = { folderMenu = null },
            properties = DialogProperties(usePlatformDefaultWidth = false),
        ) {
            CardSurface(Modifier.fillMaxWidth().padding(horizontal = 28.dp)) {
                Column {
                    Text(folder.name, color = Ink, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "${folder.appKeys.size} app(s) nesta pasta",
                        color = InkSoft, fontSize = 14.sp,
                    )
                    Spacer(Modifier.height(14.dp))
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        TextButton(onClick = {
                            folderMenu = null
                            deleteFolder(folder)
                        }) { Text("Excluir pasta", color = InkSoft) }
                        Spacer(Modifier.weight(1f))
                        TextButton(onClick = { folderMenu = null }) {
                            Text("Cancelar", color = InkSoft)
                        }
                        TextButton(onClick = {
                            folderMenu = null
                            renameFolder = folder
                        }) { Text("Renomear", color = Accent) }
                    }
                }
            }
        }
    }

    renameFolder?.let { folder ->
        var name by remember(folder.id) { mutableStateOf(folder.name) }
        Dialog(
            onDismissRequest = { renameFolder = null },
            properties = DialogProperties(usePlatformDefaultWidth = false),
        ) {
            CardSurface(Modifier.fillMaxWidth().padding(horizontal = 28.dp)) {
                Column {
                    Text("Nome da pasta", color = Ink, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        singleLine = true,
                        shape = RoundedCornerShape(18.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Ink.copy(alpha = 0.55f),
                            unfocusedBorderColor = Ink.copy(alpha = 0.22f),
                            focusedTextColor = Ink,
                            unfocusedTextColor = Ink,
                            focusedContainerColor = Color.White.copy(alpha = 0.20f),
                            unfocusedContainerColor = Color.White.copy(alpha = 0.12f),
                            cursorColor = Accent,
                        ),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(Modifier.height(14.dp))
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Spacer(Modifier.weight(1f))
                        TextButton(onClick = { renameFolder = null }) {
                            Text("Cancelar", color = InkSoft)
                        }
                        TextButton(onClick = {
                            val idx = folders.indexOfFirst { it.id == folder.id }
                            if (idx >= 0) {
                                folders[idx] = folders[idx].copy(
                                    name = name.trim().ifBlank { "Pasta" },
                                )
                                persistAll()
                            }
                            renameFolder = null
                        }) { Text("Salvar", color = Accent) }
                    }
                }
            }
        }
    }

    renameApp?.let { app ->
        val original = apps.firstOrNull { it.key == app.key }?.label ?: app.label
        var name by remember(app.key) {
            mutableStateOf(renames[app.key] ?: original)
        }
        Dialog(
            onDismissRequest = { renameApp = null },
            properties = DialogProperties(usePlatformDefaultWidth = false),
        ) {
            CardSurface(Modifier.fillMaxWidth().padding(horizontal = 28.dp)) {
                Column {
                    Text(
                        "Renomear app", color = Ink, fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "Vale nos favoritos e na busca. Nome original: $original",
                        color = InkSoft, fontSize = 13.sp,
                    )
                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        singleLine = true,
                        shape = RoundedCornerShape(18.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Ink.copy(alpha = 0.55f),
                            unfocusedBorderColor = Ink.copy(alpha = 0.22f),
                            focusedTextColor = Ink,
                            unfocusedTextColor = Ink,
                            focusedContainerColor = Color.White.copy(alpha = 0.20f),
                            unfocusedContainerColor = Color.White.copy(alpha = 0.12f),
                            cursorColor = Accent,
                        ),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(Modifier.height(14.dp))
                    Row(
                        Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (renames.containsKey(app.key)) {
                            TextButton(onClick = {
                                setRename(app, null)
                                renameApp = null
                            }) { Text("Restaurar original", color = InkSoft) }
                        }
                        Spacer(Modifier.weight(1f))
                        TextButton(onClick = { renameApp = null }) {
                            Text("Cancelar", color = InkSoft)
                        }
                        TextButton(onClick = {
                            // Igual ao original = sem nome personalizado.
                            setRename(
                                app,
                                if (name.trim() == original) null else name,
                            )
                            renameApp = null
                        }) { Text("Salvar", color = Accent) }
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchContent(
    query: String,
    onQuery: (String) -> Unit,
    letter: String?,
    autoFocus: Boolean,
    enabled: Boolean,
    onClose: () -> Unit,
    onSearch: () -> Unit,
) {
    val focus = remember { FocusRequester() }
    var searchFocused by remember { mutableStateOf(false) }
    LaunchedEffect(autoFocus, enabled) {
        if (autoFocus && enabled) {
            delay(180)
            try { focus.requestFocus() } catch (_: Exception) { }
        }
    }
    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(
                "‹",
                color = Ink,
                fontSize = 34.sp,
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(enabled = enabled) { onClose() }
                    .padding(horizontal = 8.dp, vertical = 2.dp),
            )
            OutlinedTextField(
                value = query,
                onValueChange = onQuery,
                enabled = enabled,
                placeholder = {
                    Text("Buscar", color = InkSoft, fontSize = 19.sp)
                },
                leadingIcon = {
                    Text("⌕", color = InkSoft, fontSize = 24.sp)
                },
                textStyle = androidx.compose.ui.text.TextStyle(
                    fontSize = 19.sp, color = Ink,
                ),
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { onSearch() }),
                shape = RoundedCornerShape(24.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Ink.copy(alpha = 0.55f),
                    unfocusedBorderColor = Ink.copy(alpha = 0.22f),
                    focusedTextColor = Ink,
                    unfocusedTextColor = Ink,
                    disabledTextColor = Ink,
                    focusedContainerColor = Color.White.copy(alpha = 0.20f),
                    unfocusedContainerColor = Color.White.copy(alpha = 0.12f),
                    disabledContainerColor = Color.White.copy(alpha = 0.12f),
                    cursorColor = Accent,
                ),
                modifier = Modifier
                    .weight(1f)
                    .height(66.dp)
                    .onFocusChanged { searchFocused = it.isFocused }
                    .glassSquash(searchFocused, squashY = 1.02f)
                    .focusRequester(focus),
            )
            if (letter != null && query.isBlank()) {
                Spacer(Modifier.width(10.dp))
                Text(letter, color = Accent, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(
            "Apps, contatos, compromissos · arraste pra baixo pra fechar",
            color = InkSoft, fontSize = 12.5.sp,
            modifier = Modifier.padding(start = 44.dp, top = 2.dp),
        )
    }
}

/** Secao compacta de vidro da busca universal (0.8.0). */
@Composable
private fun UniversalSection(title: String, content: @Composable () -> Unit) {
  Column(Modifier.fillMaxWidth()) {
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(
                if (AuroraPerf.darkSheet) Color(0xFF0B1020).copy(alpha = 0.26f)
                else Color.White.copy(alpha = 0.22f)
            )
            .border(
                1.dp,
                Brush.verticalGradient(
                    listOf(
                        Color.White.copy(alpha = 0.65f),
                        Color.White.copy(alpha = 0.25f),
                    )
                ),
                RoundedCornerShape(18.dp),
            )
            .padding(horizontal = 14.dp, vertical = 10.dp)
    ) {
        Text(title, color = Accent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(4.dp))
        content()
    }
    Spacer(Modifier.height(10.dp))
  }
}

@Composable
private fun UniversalRow(label: String, sub: String, enabled: Boolean, onClick: () -> Unit) {
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(enabled = enabled) { onClick() }
            .padding(vertical = 6.dp)
    ) {
        Text(
            label, color = Ink, fontSize = 16.sp, maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        if (sub.isNotBlank()) {
            Text(
                sub, color = InkSoft, fontSize = 12.sp, maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun AppsListContent(
    apps: List<AppEntry>,
    mostUsed: List<AppEntry> = emptyList(),
    favorites: List<String>,
    query: String,
    selectedLetter: String?,
    listState: androidx.compose.foundation.lazy.LazyListState,
    enabled: Boolean,
    contacts: List<ContactHit> = emptyList(),
    events: List<EventHit> = emptyList(),
    actions: List<UniversalAction> = emptyList(),
    contactsGranted: Boolean = false,
    calendarGranted: Boolean = false,
    onRequestContacts: () -> Unit = {},
    onRequestCalendar: () -> Unit = {},
    onContact: (ContactHit) -> Unit = {},
    onEvent: (EventHit) -> Unit = {},
    onAction: (UniversalAction) -> Unit = {},
    onOpen: (AppEntry) -> Unit,
    onLongPress: (AppEntry, Offset) -> Unit,
    listSpacing: Int = 1,
    onOpenAuroraSettings: () -> Unit = {},
) {
    val filtered = remember(apps, query) {
        if (query.isBlank()) apps
        else {
            val q = normalize(query)
            apps.filter { it.norm.contains(q) }
                .sortedBy { if (it.norm.startsWith(q)) 0 else 1 }
        }
    }
    val grouped = remember(filtered) {
        filtered.groupBy { app ->
            val first = app.norm.firstOrNull()?.uppercaseChar()
            if (first != null && first in 'A'..'Z') first.toString() else "#"
        }.toSortedMap()
    }
    // A secao Mais usados ocupa um item antes das letras.
    val headerOffset = if (query.isBlank() && mostUsed.isNotEmpty()) 1 else 0
    val flatIndex = remember(grouped, headerOffset) {
        val map = HashMap<String, Int>(grouped.size * 2)
        var i = headerOffset
        grouped.forEach { (letter, list) -> map[letter] = i; i += 1 + list.size }
        map
    }
    // Arrastar no alfabeto rola direto (sem animacao longa por letra):
    // resposta imediata no dedo, sem engasgar a taxa de quadros.
    LaunchedEffect(selectedLetter, flatIndex) {
        val idx = selectedLetter?.let { flatIndex[it] }
        if (idx != null && query.isBlank()) listState.scrollToItem(idx)
    }
    Column(Modifier.fillMaxSize()) {
        Text(
            if (query.isBlank()) "Apps" else "Resultados",
            color = Ink, fontSize = 16.sp, fontWeight = FontWeight.SemiBold,
        )
        Spacer(Modifier.height(4.dp))
        LazyColumn(state = listState, modifier = Modifier.weight(1f).fillMaxWidth()) {
            // Busca universal (0.8.0): acoes, contatos e compromissos
            // reais acima dos apps, so com busca digitada.
            if (query.isNotBlank()) {
                if (actions.isNotEmpty()) {
                    item(key = "u-acoes", contentType = "universal") {
                        UniversalSection("Ações") {
                            actions.forEach { action ->
                                UniversalRow(action.label, action.sub, enabled) {
                                    onAction(action)
                                }
                            }
                        }
                    }
                }
                item(key = "u-contatos", contentType = "universal") {
                    UniversalSection("Contatos") {
                        when {
                            !contactsGranted -> UniversalRow(
                                "Buscar nos contatos",
                                "toque pra permitir o acesso",
                                enabled,
                            ) { onRequestContacts() }
                            contacts.isEmpty() -> Text(
                                "Nenhum contato encontrado.",
                                color = InkSoft, fontSize = 13.sp,
                                modifier = Modifier.padding(vertical = 6.dp),
                            )
                            else -> contacts.forEach { hit ->
                                UniversalRow(hit.name, hit.number, enabled) {
                                    onContact(hit)
                                }
                            }
                        }
                    }
                }
                item(key = "u-compromissos", contentType = "universal") {
                    UniversalSection("Compromissos · 7 dias") {
                        when {
                            !calendarGranted -> UniversalRow(
                                "Buscar nos compromissos",
                                "toque pra permitir o acesso",
                                enabled,
                            ) { onRequestCalendar() }
                            events.isEmpty() -> Text(
                                "Nenhum compromisso encontrado.",
                                color = InkSoft, fontSize = 13.sp,
                                modifier = Modifier.padding(vertical = 6.dp),
                            )
                            else -> events.forEach { hit ->
                                UniversalRow(
                                    hit.title,
                                    SimpleDateFormat(
                                        "EEE, d MMM · HH:mm", Locale("pt", "BR"),
                                    ).format(Date(hit.begin)),
                                    enabled,
                                ) { onEvent(hit) }
                            }
                        }
                    }
                }
            }
            // Mais usados (0.9.0): discreto, so com a busca vazia.
            if (query.isBlank() && mostUsed.isNotEmpty()) {
                item(key = "mais-usados", contentType = "universal") {
                    UniversalSection("Mais usados") {
                        mostUsed.forEach { app ->
                            AppListRow(
                                app, favorites.contains(app.key), enabled,
                                onOpen, onLongPress,
                            )
                        }
                    }
                }
            }
            grouped.forEach { (letter, list) ->
                item(key = "h-$letter", contentType = "header") {
                    // Cabecalho de letra claro (1.1.0): circulo de vidro
                    // com a letra + fio fino, secoes bem separadas.
                    Row(
                        Modifier.fillMaxWidth()
                            .padding(top = if (listSpacing == 1) 18.dp else 10.dp, bottom = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            Modifier.size(26.dp)
                                .clip(RoundedCornerShape(13.dp))
                                .background(Accent.copy(alpha = 0.16f))
                                .border(1.dp, Accent.copy(alpha = 0.35f), RoundedCornerShape(13.dp)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(letter, color = Accent, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }
                        Spacer(Modifier.width(10.dp))
                        Box(Modifier.weight(1f).height(1.dp).background(Ink.copy(alpha = 0.12f)))
                        Spacer(Modifier.width(10.dp))
                        Text("${list.size}", color = InkSoft, fontSize = 11.sp)
                    }
                }
                items(list, key = { it.key }, contentType = { "app" }) { app ->
                    AppListRow(
                        app, favorites.contains(app.key), enabled, onOpen, onLongPress,
                        comfortable = listSpacing == 1,
                    )
                }
            }
            // Ultimo item do menu (1.1.0): Configuracoes do Aurora.
            if (query.isBlank() ||
                "configuracoes do aurora".contains(normalize(query)) ||
                normalize(query).let { it.isNotBlank() && "configuracoes aurora".contains(it) }
            ) {
                item(key = "aurora-settings", contentType = "settings") {
                    Column {
                        Spacer(Modifier.height(22.dp))
                        Box(Modifier.fillMaxWidth().height(1.dp).background(Ink.copy(alpha = 0.12f)))
                        Row(
                            Modifier.fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .clickable(enabled = enabled) { onOpenAuroraSettings() }
                                .padding(vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                Modifier.size(34.dp)
                                    .clip(RoundedCornerShape(17.dp))
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(
                                                Color.White.copy(alpha = 0.35f),
                                                Color.White.copy(alpha = 0.14f),
                                            )
                                        )
                                    )
                                    .border(
                                        1.dp, Color.White.copy(alpha = 0.65f),
                                        RoundedCornerShape(17.dp),
                                    ),
                                contentAlignment = Alignment.Center,
                            ) { Text("⚙", color = Ink, fontSize = 18.sp) }
                            Spacer(Modifier.width(14.dp))
                            Column {
                                Text(
                                    "Configurações do Aurora", color = Ink,
                                    fontSize = AuroraPerf.appFont.sp,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                Text(
                                    "aparência, alfabeto, animações e mais",
                                    color = InkSoft, fontSize = 12.sp,
                                )
                            }
                        }
                        Spacer(Modifier.height(18.dp))
                    }
                }
            }
        }
    }
}

/**
 * Brilho vivo do vidro (0.7.0): varredura especular suave e lenta -- uma
 * faixa de luz atravessa o card a cada poucos segundos, como reflexo em
 * vidro de verdade. Lido na fase de desenho; desligado em bateria
 * fraca/reduzir movimento ou pelo toggle nas configuracoes.
 */
@Composable
private fun Modifier.glassShineSweep(): Modifier {
    if (!AuroraPerf.glassShine || AuroraPerf.motionOff) return this
    val p = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        while (true) {
            p.snapTo(0f)
            p.animateTo(1f, tween(durationMillis = 1600, easing = LinearEasing))
            delay(4200)
        }
    }
    return drawBehind {
        val t = p.value
        if (t <= 0f || t >= 1f) return@drawBehind
        val bandW = size.width * 0.55f
        val x = -bandW + (size.width + bandW * 2f) * t
        val fade = kotlin.math.sin(t * Math.PI).toFloat()
        drawRect(
            Brush.linearGradient(
                colors = listOf(
                    Color.Transparent,
                    Color.White.copy(alpha = 0.025f * fade),
                    Color.White.copy(alpha = 0.04f * fade),
                    Color.Transparent,
                ),
                start = Offset(x, size.height),
                end = Offset(x + bandW, 0f),
            )
        )
    }
}

@Composable
private fun CardSurface(
    modifier: Modifier = Modifier,
    fillContent: Boolean = false,
    stretch: GlassStretchState? = null,
    backdrop: GlassBackdrop? = null,
    backdropOffset: () -> Offset = { Offset.Zero },
    veilBoost: Float = 0f,
    plain: Boolean = false,
    content: @Composable () -> Unit,
) {
    val shape = RoundedCornerShape(28.dp)
    // Calibracao final 0.8.0: veu claro branco 0,22 (padrao do slider)
    // sobre backdrop normalizado; veu escuro preto-azulado 0,26,
    // modulado pelo mesmo slider em torno do padrao.
    val dark = AuroraPerf.darkSheet
    val veil = (AuroraPerf.glassVeil + veilBoost).coerceIn(0f, 0.85f)
    val darkVeil = (0.26f + (AuroraPerf.glassVeil - 0.22f) + veilBoost * 0.5f)
        .coerceIn(0.08f, 0.60f)
    Box(
        modifier
            .then(
                if (plain) Modifier else Modifier.shadow(
                    16.dp, shape, clip = false,
                    ambientColor = Color.Black.copy(alpha = 0.18f),
                    spotColor = Color.Black.copy(alpha = 0.22f),
                )
            )
            // Hairline escuro externo 0,7dp alfa 0,16: separa o vidro
            // de fundos claros sem moldura pesada.
            .then(
                if (plain) Modifier else Modifier.drawBehind {
                    val hair = 0.7.dp.toPx()
                    drawRoundRect(
                        color = Color.Black.copy(alpha = 0.16f),
                        topLeft = Offset(-hair, -hair),
                        size = Size(size.width + hair * 2, size.height + hair * 2),
                        cornerRadius = CornerRadius(28.dp.toPx() + hair),
                        style = Stroke(width = hair),
                    )
                }
            )
            .clip(shape)
            // Vidro de verdade: wallpaper desfocado clipado e alinhado a
            // tela dentro do card; por cima, o veu calibrado.
            .then(if (plain) Modifier else Modifier.glassBackdrop(backdrop, backdropOffset))
            .then(if (plain) Modifier else Modifier.background(
                when {
                    dark && backdrop != null -> Brush.verticalGradient(
                        listOf(
                            Color(0xFF0B1020).copy(alpha = darkVeil + 0.03f),
                            Color(0xFF0B1020).copy(alpha = darkVeil),
                            Color(0xFF0B1020).copy(alpha = darkVeil + 0.04f),
                        )
                    )
                    dark -> Brush.verticalGradient(
                        listOf(
                            Color(0xFF141826).copy(alpha = 0.62f),
                            Color(0xFF10131F).copy(alpha = 0.66f),
                        )
                    )
                    backdrop != null -> Brush.verticalGradient(
                        listOf(
                            Color.White.copy(alpha = veil + 0.02f),
                            Color.White.copy(alpha = veil),
                            Color(0xFFFBF7F0).copy(alpha = veil + 0.01f),
                        )
                    )
                    else -> Brush.linearGradient(
                        listOf(
                            Color(0xFFF3D9E2).copy(alpha = 0.14f + veil),
                            Color(0xFFF7E3BC).copy(alpha = 0.12f + veil),
                            Color(0xFFC9D8F0).copy(alpha = 0.11f + veil),
                        )
                    )
                }
            ))
            // Refracao: anel de ~9dp com backdrop em zoom 1,10.
            .then(if (plain) Modifier else Modifier.glassRefraction(backdrop, backdropOffset))
            // Borda branca 1,4dp, alfa 0,85 no topo -> 0,28 na base,
            // sem franja colorida.
            .then(if (plain) Modifier else Modifier.border(
                1.4.dp,
                Brush.verticalGradient(
                    listOf(
                        Color.White.copy(alpha = 0.85f),
                        Color.White.copy(alpha = 0.50f),
                        Color.White.copy(alpha = 0.28f),
                    )
                ),
                shape,
            ))
            .glassShineSweep()
    ) {
        if (!plain && !AuroraPerf.reduced) {
            // Especular branco 0,20 no topo decaindo nos ~18%
            // superiores + sombra interna inferior (0,07 claro /
            // 0,16 escuro), lidos na fase de desenho.
            Box(
                Modifier
                    .matchParentSize()
                    .drawBehind {
                        drawRect(
                            Brush.verticalGradient(
                                0f to Color.White.copy(alpha = 0.20f),
                                0.18f to Color.Transparent,
                            )
                        )
                        drawRect(
                            Brush.verticalGradient(
                                0.82f to Color.Transparent,
                                1f to Color.Black.copy(
                                    alpha = if (dark) 0.16f else 0.07f
                                ),
                            )
                        )
                    }
            )
        }
        Box(
            (if (fillContent) Modifier.fillMaxSize() else Modifier)
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) { content() }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun HojeContent(
    now: Date,
    weather: String?,
    event: NextEvent?,
    enabled: Boolean,
    onTapClock: () -> Unit,
    onLongPressClock: () -> Unit = {},
    onTapDate: () -> Unit,
    showEvent: Boolean = true,
    modeLabel: String? = null,
    modeGreeting: String? = null,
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
    Column(Modifier.fillMaxSize()) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
                Text("Hoje", color = Ink, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                if (modeLabel != null) {
                    Spacer(Modifier.width(8.dp))
                    Text(
                        "· $modeLabel", color = Accent, fontSize = 12.sp,
                        modifier = Modifier.padding(top = 4.dp),
                    )
                }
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
                fontWeight = FontWeight.Light,
                letterSpacing = 1.5.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .glassSquash(clockPressed, squashY = 0.985f)
                    .combinedClickable(enabled = enabled, interactionSource = clockInteraction, indication = null, onClick = { onTapClock() }, onLongClick = { onLongPressClock() }),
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
                    .glassSquash(datePressed, squashY = 0.98f)
                    .clickable(enabled = enabled, interactionSource = dateInteraction, indication = null) { onTapDate() },
            )
            if (modeGreeting != null) {
                Text(
                    modeGreeting, color = InkSoft, fontSize = 12.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(top = 2.dp),
                )
            }
            Spacer(Modifier.weight(1f))
            if (showEvent) {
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

/**
 * Gesto do favorito (0.9.0): toque abre; segurar e soltar sem mover
 * abre o popup; segurar e arrastar move o favorito (soltar no meio de
 * outra linha cria pasta, nas bordas reordena). Arrastar sem segurar
 * continua sendo o gesto do card (gaveta), sem disputa: se o dedo se
 * move antes do segurar, este gesto desiste.
 */
private fun Modifier.favDragGesture(
    enabled: Boolean,
    key: String,
    rowRoot: () -> Offset,
    onPressChange: (Boolean) -> Unit,
    onTap: () -> Unit,
    onDragStart: () -> Unit,
    onDrag: (Float, Float) -> Unit,
    onDragEnd: (Float, Float, Offset) -> Unit,
): Modifier = pointerInput(key, enabled) {
    if (!enabled) return@pointerInput
    val slop = viewConfiguration.touchSlop
    awaitPointerEventScope {
        while (true) {
            val down = awaitPointerEvent(PointerEventPass.Initial).changes
                .firstOrNull { it.pressed && !it.previousPressed } ?: continue
            val id = down.id
            val start = down.position
            val startTime = down.uptimeMillis
            var longPressed = false
            var cancelled = false
            var elapsed = 0L
            var totalY = 0f
            onPressChange(true)
            var finished = false
            while (!finished) {
                val event = if (longPressed || cancelled) {
                    awaitPointerEvent(PointerEventPass.Initial)
                } else {
                    withTimeoutOrNull((420L - elapsed).coerceAtLeast(1L)) {
                        awaitPointerEvent(PointerEventPass.Initial)
                    }
                }
                if (event == null) {
                    // Segurar parado: entra no modo arrastar.
                    longPressed = true
                    onDragStart()
                    continue
                }
                val change = event.changes.firstOrNull { it.id == id }
                if (change == null) {
                    finished = true
                    break
                }
                elapsed = change.uptimeMillis - startTime
                val totalX = change.position.x - start.x
                totalY = change.position.y - start.y
                if (!longPressed && !cancelled &&
                    kotlin.math.hypot(totalX, totalY) > slop
                ) {
                    // Swipe do card: desiste sem consumir nada.
                    cancelled = true
                }
                if (longPressed) {
                    change.consume()
                    onDrag(totalY, rowRoot().y + change.position.y)
                }
                if (!change.pressed) {
                    when {
                        longPressed -> onDragEnd(
                            rowRoot().y + change.position.y,
                            totalY,
                            rowRoot() + change.position,
                        )
                        cancelled -> Unit
                        else -> onTap()
                    }
                    finished = true
                }
            }
            onPressChange(false)
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun FavoritosContent(
    items: List<FavItem>,
    enabled: Boolean,
    onOpenApp: (AppEntry) -> Unit,
    onOpenFolder: (Folder) -> Unit,
    onLongPressApp: (AppEntry, Offset) -> Unit,
    onLongPressFolder: (Folder) -> Unit,
    onDropFavorite: (String, String, String) -> Unit = { _, _, _ -> },
    onDragActive: (Boolean) -> Unit = {},
) {
    var dragKey by remember { mutableStateOf<String?>(null) }
    var dragOffsetY by remember { mutableStateOf(0f) }
    var targetKey by remember { mutableStateOf<String?>(null) }
    val bounds = remember { mutableStateMapOf<String, Pair<Float, Float>>() }
    val density = LocalDensity.current
    val smallDragPx = with(density) { 24.dp.toPx() }

    fun endDrag(
        key: String, rootY: Float, totalY: Float, anchor: Offset,
        longPress: () -> Unit,
    ) {
        val target = targetKey
        dragKey = null
        dragOffsetY = 0f
        targetKey = null
        onDragActive(false)
        if (kotlin.math.abs(totalY) < smallDragPx) {
            longPress()
            return
        }
        if (target != null) {
            val b = bounds[target]
            val zone = if (b == null) "before" else {
                val frac = (rootY - b.first) / (b.second - b.first).coerceAtLeast(1f)
                when {
                    frac < 0.28f -> "before"
                    frac > 0.72f -> "after"
                    else -> "folder"
                }
            }
            onDropFavorite(key, target, zone)
            return
        }
        // Soltou fora das linhas: vai pro inicio ou pro fim.
        val sorted = bounds.entries.sortedBy { it.value.first }
        val first = sorted.firstOrNull()
        val last = sorted.lastOrNull()
        when {
            first != null && rootY < first.value.first ->
                onDropFavorite(key, first.key, "before")
            last != null && rootY > last.value.second ->
                onDropFavorite(key, last.key, "after")
        }
    }

    Box(Modifier.fillMaxSize()) {
    Column(Modifier.fillMaxSize()) {
            Text("Favoritos", color = Ink, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            if (items.isEmpty()) {
                Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Text(
                        "Toque numa letra ao lado e segure um app pra favoritar.",
                        color = InkSoft, fontSize = 15.sp,
                    )
                }
            } else {
                Column(
                    Modifier.weight(1f).fillMaxWidth()
                        .padding(top = if (items.size <= 5) 14.dp else 0.dp),
                    verticalArrangement = if (items.size <= 5) {
                        Arrangement.spacedBy(20.dp)
                    } else {
                        Arrangement.SpaceEvenly
                    },
                ) {
                    items.forEach { item ->
                        val key = when (item) {
                            is FavItem.App -> item.app.key
                            is FavItem.Fld -> "folder:${item.folder.id}"
                        }
                        val highlighted = targetKey == key && dragKey != null && dragKey != key
                        Box(
                            Modifier.fillMaxWidth()
                                .onGloballyPositioned { coords ->
                                    val y = coords.positionInRoot().y
                                    val b = y to y + coords.size.height
                                    if (bounds[key] != b) bounds[key] = b
                                }
                                .zIndex(if (dragKey == key) 1f else 0f)
                                .graphicsLayer {
                                    if (dragKey == key) {
                                        translationY = dragOffsetY
                                        scaleX = 1.02f
                                        scaleY = 1.02f
                                        alpha = 0.94f
                                    }
                                }
                        ) {
                            val onStart = {
                                dragKey = key
                                dragOffsetY = 0f
                                targetKey = null
                                onDragActive(true)
                            }
                            val onDrag: (Float, Float) -> Unit = { off, rootY ->
                                dragOffsetY = off
                                targetKey = bounds.entries.firstOrNull { (k, b) ->
                                    k != key && rootY >= b.first && rootY <= b.second
                                }?.key
                            }
                            when (item) {
                                is FavItem.App -> AppRow(
                                    item.app, enabled, onOpenApp, onLongPressApp,
                                    highlighted = highlighted,
                                    onDragStart = onStart,
                                    onDrag = onDrag,
                                    onDragEnd = { rootY, totalY, anchor ->
                                        endDrag(key, rootY, totalY, anchor) {
                                            onLongPressApp(item.app, anchor)
                                        }
                                    },
                                )
                                is FavItem.Fld -> FolderRow(
                                    item.folder, item.apps, enabled,
                                    onOpenFolder, onLongPressFolder,
                                    highlighted = highlighted,
                                    onDragStart = onStart,
                                    onDrag = onDrag,
                                    onDragEnd = { rootY, totalY, anchor ->
                                        endDrag(key, rootY, totalY, anchor) {
                                            onLongPressFolder(item.folder)
                                        }
                                    },
                                )
                            }
                        }
                    }
                }
            }
        }
        if (dragKey != null) {
            // Dica discreta sem mexer no layout das linhas.
            Text(
                "Solte sobre um app pra criar pasta · nas bordas, reordena",
                color = Ink, fontSize = 11.sp, textAlign = TextAlign.Center,
                modifier = Modifier.align(Alignment.BottomCenter)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.White.copy(alpha = 0.55f))
                    .padding(horizontal = 10.dp, vertical = 5.dp),
            )
        }
    }
}

/** Linha da pasta: icone de vidro com mini-icones dos apps dentro. */
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun FolderRow(
    folder: Folder,
    apps: List<AppEntry>,
    enabled: Boolean,
    onOpen: (Folder) -> Unit,
    onLongPress: (Folder) -> Unit,
    highlighted: Boolean = false,
    onDragStart: () -> Unit = {},
    onDrag: (Float, Float) -> Unit = { _, _ -> },
    onDragEnd: (Float, Float, Offset) -> Unit = { _, _, _ -> },
) {
    var pressed by remember { mutableStateOf(false) }
    var rowPos by remember { mutableStateOf(Offset.Zero) }
    Row(
        Modifier
            .fillMaxWidth()
            .onGloballyPositioned { rowPos = it.positionInRoot() }
            .glassSquash(pressed)
            .clip(RoundedCornerShape(14.dp))
            .background(if (highlighted) Accent.copy(alpha = 0.18f) else Color.Transparent)
            .border(
                1.dp,
                if (highlighted) Accent.copy(alpha = 0.55f) else Color.Transparent,
                RoundedCornerShape(14.dp),
            )
            .favDragGesture(
                enabled = enabled,
                key = "folder:${folder.id}",
                rowRoot = { rowPos },
                onPressChange = { pressed = it },
                onTap = { onOpen(folder) },
                onDragStart = onDragStart,
                onDrag = onDrag,
                onDragEnd = onDragEnd,
            )
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(11.dp))
                .background(Color.White.copy(alpha = 0.22f))
                .border(1.dp, Color.White.copy(alpha = 0.55f), RoundedCornerShape(11.dp))
                .padding(5.dp),
        ) {
            Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
                repeat(2) { row ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        repeat(2) { col ->
                            val app = apps.getOrNull(row * 2 + col)
                            if (app?.icon != null) {
                                Image(
                                    app.icon, contentDescription = null,
                                    Modifier.size(12.dp).clip(RoundedCornerShape(3.dp)),
                                )
                            } else {
                                Box(
                                    Modifier.size(12.dp).clip(RoundedCornerShape(3.dp))
                                        .background(Color.White.copy(alpha = 0.35f))
                                )
                            }
                        }
                    }
                }
            }
        }
        Spacer(Modifier.width(14.dp))
        Text(folder.name, color = Ink, fontSize = AuroraPerf.appFont.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Spacer(Modifier.width(8.dp))
        Text("${apps.size}", color = InkSoft, fontSize = 12.sp)
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun AppRow(
    app: AppEntry,
    enabled: Boolean = true,
    onOpen: (AppEntry) -> Unit,
    onLongPress: (AppEntry, Offset) -> Unit,
    highlighted: Boolean = false,
    onDragStart: () -> Unit = {},
    onDrag: (Float, Float) -> Unit = { _, _ -> },
    onDragEnd: (Float, Float, Offset) -> Unit = { _, _, _ -> },
) {
    var pressed by remember { mutableStateOf(false) }
    var rowPos by remember { mutableStateOf(Offset.Zero) }
    Row(
        Modifier
            .fillMaxWidth()
            .onGloballyPositioned { rowPos = it.positionInRoot() }
            .glassSquash(pressed)
            .clip(RoundedCornerShape(14.dp))
            .background(if (highlighted) Accent.copy(alpha = 0.18f) else Color.Transparent)
            .border(
                1.dp,
                if (highlighted) Accent.copy(alpha = 0.55f) else Color.Transparent,
                RoundedCornerShape(14.dp),
            )
            .favDragGesture(
                enabled = enabled,
                key = app.key,
                rowRoot = { rowPos },
                onPressChange = { pressed = it },
                onTap = { onOpen(app) },
                onDragStart = onDragStart,
                onDrag = onDrag,
                onDragEnd = onDragEnd,
            )
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (app.icon != null) {
            // Icone real pequeno e legivel (sem tinta: nada de borrao preto).
            Image(
                app.icon,
                contentDescription = null,
                Modifier.size(26.dp).clip(RoundedCornerShape(6.dp)),
            )
        } else {
            Box(Modifier.size(24.dp).clip(RoundedCornerShape(6.dp)).background(Ink.copy(alpha = 0.18f)))
        }
        Spacer(Modifier.width(14.dp))
        Text(app.label, color = Ink, fontSize = AuroraPerf.appFont.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun AlphabetRail(
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    style: Int = 0,
    onLetter: (String) -> Unit,
    backdrop: GlassBackdrop? = null,
    backdropOffset: () -> Offset = { Offset.Zero },
) {
    val letters = remember { ('A'..'Z').map { it.toString() } + "#" }
    var activeIndex by remember { mutableStateOf(-1) }
    // Posicao animada do polegar: a ampliacao das letras e lida na fase de
    // desenho (graphicsLayer/drawBehind), sem 27 animacoes recompondo.
    val activePos = remember { Animatable(-10f) }
    val scope = rememberCoroutineScope()
    val haptics = LocalHapticFeedback.current
    fun pick(idx: Int) {
        if (idx != activeIndex) {
            activeIndex = idx
            if (!AuroraPerf.motionOff) {
                scope.launch {
                    activePos.animateTo(
                        idx.toFloat(),
                        spring(dampingRatio = 0.85f, stiffness = 650f),
                    )
                }
                if (AuroraPerf.haptics) try { haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove) } catch (_: Exception) { }
            } else {
                scope.launch { activePos.snapTo(idx.toFloat()) }
            }
            onLetter(letters[idx])
        }
    }
    // Homogeneo e adepto (1.1.0): mesmo material dos cards, letras
    // uniformes com respiro confortavel. Estilo 1 = discreto, sem
    // pilula (so as letras sobre o vidro da tela).
    Column(
        modifier
            .clip(RoundedCornerShape(17.dp))
            .then(
                if (style == 1) Modifier
                else Modifier
                    .glassBackdrop(backdrop, backdropOffset)
                    .background(
                        if (AuroraPerf.darkSheet) Color(0xFF0B1020).copy(alpha = 0.22f)
                        else Color.White.copy(alpha = if (backdrop != null) 0.18f else 0.30f)
                    )
                    .border(
                        1.dp,
                        Brush.verticalGradient(
                            listOf(
                                Color.White.copy(alpha = 0.70f),
                                Color.White.copy(alpha = 0.22f),
                            )
                        ),
                        RoundedCornerShape(17.dp),
                    )
            )
            .padding(vertical = 10.dp)
            // Gesto unico do trilho inteiro (tocar ou arrastar): sem clique
            // por letra disputando o gesto nem recompondo a lista.
            .pointerInput(letters, enabled) {
                if (!enabled) return@pointerInput
                awaitPointerEventScope {
                    while (true) {
                        val down = awaitPointerEvent().changes
                            .firstOrNull { it.pressed && !it.previousPressed } ?: continue
                        val id = down.id
                        fun indexAt(y: Float): Int =
                            (y / size.height * letters.size).toInt()
                                .coerceIn(0, letters.lastIndex)
                        pick(indexAt(down.position.y))
                        while (true) {
                            val event = awaitPointerEvent()
                            val change = event.changes.firstOrNull { it.id == id } ?: break
                            if (change.pressed) {
                                change.consume()
                                pick(indexAt(change.position.y))
                            } else break
                        }
                        activeIndex = -1
                        scope.launch { activePos.animateTo(-10f, spring(stiffness = 500f)) }
                    }
                }
            },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceEvenly,
    ) {
        letters.forEachIndexed { index, letter ->
            val isActive = index == activeIndex
            Text(
                letter,
                color = Ink.copy(alpha = if (isActive) 1f else 0.78f),
                fontSize = 11.sp,
                fontWeight = if (isActive) FontWeight.Bold else FontWeight.Normal,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .weight(1f)
                    .wrapContentHeight(Alignment.CenterVertically)
                    .fillMaxWidth()
                    .drawBehind {
                        // Bolha de vidro sob a letra do polegar.
                        val dist = kotlin.math.abs(index - activePos.value)
                        if (dist < 0.9f) {
                            drawCircle(
                                color = Color.White.copy(alpha = 0.55f * (1f - dist)),
                                radius = size.minDimension * 0.72f,
                            )
                        }
                    }
                    .graphicsLayer {
                        val dist = kotlin.math.abs(index - activePos.value)
                        val scale = when {
                            dist >= 3f -> 1f
                            else -> 1f + 0.32f * kotlin.math.exp(-dist * dist * 1.4f)
                        }
                        scaleX = scale
                        scaleY = scale
                    },
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun AppListRow(
    app: AppEntry,
    isFavorite: Boolean,
    enabled: Boolean,
    onOpen: (AppEntry) -> Unit,
    onLongPress: (AppEntry, Offset) -> Unit,
    comfortable: Boolean = true,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    var rowPos by remember { mutableStateOf(Offset.Zero) }
    Row(
        Modifier
            .fillMaxWidth()
            .onGloballyPositioned { rowPos = it.positionInRoot() }
            .glassSquash(pressed)
            .clip(RoundedCornerShape(14.dp))
            .pointerInput(app.key, enabled) {
                if (!enabled) return@pointerInput
                detectTapGestures(
                    onTap = { onOpen(app) },
                    onLongPress = { offset -> onLongPress(app, rowPos + offset) },
                )
            }
            .padding(vertical = if (comfortable) 11.dp else 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (app.icon != null) {
            Image(app.icon, contentDescription = null, Modifier.size(if (comfortable) 32.dp else 28.dp))
        } else {
            Box(Modifier.size(26.dp).clip(RoundedCornerShape(7.dp)).background(Accent.copy(alpha = 0.35f)))
        }
        Spacer(Modifier.width(14.dp))
        Text(app.label, color = Ink, fontSize = AuroraPerf.appFont.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        if (isFavorite) {
            Spacer(Modifier.width(8.dp))
            Text("★", color = Accent, fontSize = 12.sp)
        }
    }
}

/**
 * Centro de notificacoes na mesma tela: veu escuro suave, relogio grande
 * translucido e notificacoes reais em cards de vidro. Tocar abre,
 * deslizar dispensa, voltar (ou tocar no relogio) reverte elastico.
 */
@Composable
private fun NotificationCenter(
    now: Date,
    morph: () -> Float,
    backdrop: GlassBackdrop?,
    onClose: () -> Unit,
) {
    val context = LocalContext.current
    val ptBr = Locale("pt", "BR")
    val time = SimpleDateFormat("HH:mm", ptBr).format(now)
    val date = SimpleDateFormat("EEEE, d 'de' MMMM", ptBr).format(now)
        .replaceFirstChar { it.uppercase(ptBr) }
    val access = remember { hasNotificationAccess(context) }
    val items = NotificationStore.items
    Box(
        Modifier
            .fillMaxSize()
            .graphicsLayer { alpha = (morph() * 0.80f).coerceIn(0f, 0.80f) }
            .background(Color(0xFF10131F))
    )
    Column(
        Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 12.dp)
            .graphicsLayer {
                val v = morph()
                // Entra so depois que a home ja sumiu: sem dois
                // relogios sobrepostos durante a morfagem.
                alpha = ((v - 0.30f) * 1.9f).coerceIn(0f, 1f)
                scaleY = 0.96f + 0.04f * v
                translationY = (1f - v) * -36f
                transformOrigin = TransformOrigin(0.5f, 0f)
            }
    ) {
        Text(
            time,
            color = Color.White.copy(alpha = 0.92f),
            fontSize = 76.sp,
            fontWeight = FontWeight.Light,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .clickable { onClose() },
        )
        Text(
            date,
            color = Color.White.copy(alpha = 0.75f),
            fontSize = 15.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(18.dp))
        when {
            !access -> {
                CardSurface(Modifier.fillMaxWidth(), backdrop = backdrop) {
                    Column {
                        Text(
                            "Centro de notificações",
                            color = Ink, fontSize = 17.sp, fontWeight = FontWeight.SemiBold,
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "Pra mostrar suas notificações aqui, o Aurora V precisa do " +
                                "acesso a notificações do Android. É você quem concede, " +
                                "e pode tirar quando quiser.",
                            color = InkSoft, fontSize = 14.sp,
                        )
                        Spacer(Modifier.height(12.dp))
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Spacer(Modifier.weight(1f))
                            TextButton(onClick = onClose) { Text("Agora não", color = InkSoft) }
                            TextButton(onClick = {
                                try {
                                    context.startActivity(
                                        Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)
                                            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                    )
                                } catch (_: Exception) { }
                            }) { Text("Conceder acesso", color = Accent) }
                        }
                    }
                }
            }
            items.isEmpty() -> {
                CardSurface(Modifier.fillMaxWidth(), backdrop = backdrop) {
                    Text(
                        "Nenhuma notificação por aqui. Tudo calmo.",
                        color = InkSoft, fontSize = 15.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
            else -> {
                LazyColumn(
                    Modifier.weight(1f).fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(items, key = { it.key }, contentType = { "notif" }) { item ->
                        NotificationCard(item, backdrop, onClose)
                    }
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(
            "‹ voltar",
            color = Color.White.copy(alpha = 0.8f),
            fontSize = 14.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .clickable { onClose() }
                .padding(vertical = 8.dp),
        )
    }
}

@Composable
private fun NotificationCard(item: NotifItem, backdrop: GlassBackdrop?, onClose: () -> Unit) {
    val scope = rememberCoroutineScope()
    val tick = rememberHapticTick()
    val offsetX = remember(item.key) { Animatable(0f) }
    val timeText = remember(item.postTime) {
        SimpleDateFormat("HH:mm", Locale("pt", "BR")).format(Date(item.postTime))
    }
    CardSurface(
        Modifier
            .fillMaxWidth()
            .offset { IntOffset(offsetX.value.toInt(), 0) }
            .pointerInput(item.key) {
                detectHorizontalDragGestures(
                    onDragEnd = {
                        scope.launch {
                            if (kotlin.math.abs(offsetX.value) > 180f) {
                                tick()
                                offsetX.animateTo(
                                    if (offsetX.value > 0) 900f else -900f,
                                    spring(dampingRatio = 0.90f, stiffness = 300f),
                                )
                                try {
                                    NotificationStore.listener?.cancelNotification(item.key)
                                } catch (_: Exception) { }
                            } else {
                                offsetX.animateTo(
                                    0f,
                                    spring(dampingRatio = 0.88f, stiffness = 380f),
                                )
                            }
                        }
                    },
                    onHorizontalDrag = { change, dragAmount ->
                        change.consume()
                        scope.launch { offsetX.snapTo(offsetX.value + dragAmount) }
                    },
                )
            }
            .clickable {
                try { item.contentIntent?.send() } catch (_: Exception) { }
                onClose()
            },
        backdrop = backdrop,
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
            if (item.icon != null) {
                Image(
                    item.icon,
                    contentDescription = null,
                    Modifier.size(26.dp).clip(RoundedCornerShape(7.dp)),
                )
                Spacer(Modifier.width(12.dp))
            }
            Column(Modifier.weight(1f)) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        item.appLabel,
                        color = InkSoft, fontSize = 12.sp, maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    Text(timeText, color = InkSoft, fontSize = 12.sp)
                }
                if (item.title.isNotBlank()) {
                    Text(
                        item.title,
                        color = Ink, fontSize = 15.sp, fontWeight = FontWeight.SemiBold,
                        maxLines = 2, overflow = TextOverflow.Ellipsis,
                    )
                }
                if (item.text.isNotBlank()) {
                    Text(
                        item.text,
                        color = InkSoft, fontSize = 14.sp,
                        maxLines = 3, overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

/**
 * Pasta aberta (0.5.0): morfa na mesma tela com o material glass,
 * superficie exclusiva -- a home some atras, tocar fora ou voltar
 * fecha com o mesmo elastico sutil.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun FolderOverlay(
    folder: Folder,
    apps: List<AppEntry>,
    morph: () -> Float,
    backdrop: GlassBackdrop?,
    onClose: () -> Unit,
    onOpenApp: (AppEntry) -> Unit,
    onLongPressApp: (AppEntry, Offset) -> Unit,
) {
    Box(
        Modifier
            .fillMaxSize()
            .graphicsLayer { alpha = (morph() * 0.55f).coerceIn(0f, 0.55f) }
            .background(Color(0xFF10131F))
            .clickable { onClose() }
    )
    Column(
        Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp, vertical = 20.dp)
            .graphicsLayer {
                val v = morph()
                alpha = ((v - 0.38f) * 2.6f).coerceIn(0f, 1f)
                scaleX = 0.97f + 0.03f * v
                scaleY = 0.94f + 0.06f * v
                transformOrigin = TransformOrigin(0.5f, 0.72f)
            },
        verticalArrangement = Arrangement.Bottom,
    ) {
        CardSurface(Modifier.fillMaxWidth(), backdrop = backdrop) {
            Column {
                Text(folder.name, color = Ink, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(16.dp))
                if (apps.isEmpty()) {
                    Text("Pasta vazia.", color = InkSoft, fontSize = 15.sp)
                } else {
                    apps.chunked(4).forEach { rowApps ->
                        Row(Modifier.fillMaxWidth()) {
                            rowApps.forEach { app ->
                                var cellPos by remember(app.key) { mutableStateOf(Offset.Zero) }
                                Column(
                                    Modifier
                                        .weight(1f)
                                        .onGloballyPositioned { cellPos = it.positionInRoot() }
                                        .clip(RoundedCornerShape(16.dp))
                                        .pointerInput(app.key) {
                                            detectTapGestures(
                                                onTap = { onOpenApp(app) },
                                                onLongPress = { offset ->
                                                    onLongPressApp(app, cellPos + offset)
                                                },
                                            )
                                        }
                                        .padding(vertical = 10.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                ) {
                                    if (app.icon != null) {
                                        Image(
                                            app.icon, contentDescription = null,
                                            Modifier.size(44.dp).clip(RoundedCornerShape(11.dp)),
                                        )
                                    } else {
                                        Box(
                                            Modifier.size(44.dp).clip(RoundedCornerShape(11.dp))
                                                .background(Ink.copy(alpha = 0.18f))
                                        )
                                    }
                                    Spacer(Modifier.height(6.dp))
                                    Text(
                                        app.label, color = Ink, fontSize = 12.sp,
                                        maxLines = 1, overflow = TextOverflow.Ellipsis,
                                        textAlign = TextAlign.Center,
                                    )
                                }
                            }
                            repeat(4 - rowApps.size) { Spacer(Modifier.weight(1f)) }
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    "‹ fechar",
                    color = InkSoft, fontSize = 14.sp, textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onClose() }
                        .padding(vertical = 8.dp),
                )
            }
        }
        Spacer(Modifier.height(28.dp))
    }
}

/** Atalhos reais do app (deep shortcuts) via LauncherApps, se houver. */
private fun loadShortcuts(context: Context, pkg: String): List<ShortcutInfo> = try {
    val launcherApps = context.getSystemService(LauncherApps::class.java)
    val query = LauncherApps.ShortcutQuery()
        .setPackage(pkg)
        .setQueryFlags(
            LauncherApps.ShortcutQuery.FLAG_MATCH_DYNAMIC or
                LauncherApps.ShortcutQuery.FLAG_MATCH_MANIFEST or
                LauncherApps.ShortcutQuery.FLAG_MATCH_PINNED
        )
    launcherApps?.getShortcuts(query, Process.myUserHandle()).orEmpty()
        .filter { it.isEnabled }
        .take(4)
} catch (_: Throwable) { emptyList() }

/**
 * Popup de vidro (0.5.0): nasce do ponto tocado esticando sutil, com
 * atalhos reais, favoritar, pasta, informacoes e desinstalar. Veu
 * proprio atras -- sem fantasma sobre a home.
 */
@Composable
private fun AppPopup(
    state: PopupState,
    folders: List<Folder>,
    isFavorite: Boolean,
    isHidden: Boolean = false,
    customName: String? = null,
    originalLabel: String = state.app.label,
    onHideToggle: () -> Unit = {},
    onRename: () -> Unit = {},
    backdrop: GlassBackdrop?,
    screenWpx: Float,
    screenHpx: Float,
    onDismiss: () -> Unit,
    onToggleFavorite: () -> Unit,
    onAddToFolder: (String?) -> Unit,
    onRemoveFromFolder: () -> Unit,
) {
    val context = LocalContext.current
    val density = LocalDensity.current
    val app = state.app
    var shortcuts by remember(app.pkg) { mutableStateOf<List<ShortcutInfo>>(emptyList()) }
    LaunchedEffect(app.pkg) {
        shortcuts = withContext(Dispatchers.IO) { loadShortcuts(context, app.pkg) }
    }
    val p = remember { Animatable(0f) }
    val tick = rememberHapticTick()
    LaunchedEffect(Unit) {
        tick(); GlassSound.play(true); p.animateTo(1f, glassSpring())
    }
    val popupWpx = with(density) { 300.dp.toPx() }
    val xPx = (state.anchor.x - popupWpx / 2)
        .coerceIn(with(density) { 16.dp.toPx() }, screenWpx - popupWpx - with(density) { 16.dp.toPx() })
    val yPx = (state.anchor.y - with(density) { 24.dp.toPx() })
        .coerceIn(with(density) { 48.dp.toPx() }, screenHpx * 0.42f)
    Box(
        Modifier
            .fillMaxSize()
            .graphicsLayer { alpha = (p.value * 0.58f).coerceIn(0f, 0.58f) }
            .background(Color(0xFF10131F))
            .clickable { onDismiss() }
    )
    CardSurface(
        modifier = Modifier
            .offset { IntOffset(xPx.toInt(), yPx.toInt()) }
            .width(300.dp)
            .graphicsLayer {
                val v = p.value
                alpha = v.coerceIn(0f, 1f)
                scaleX = 0.92f + 0.08f * v
                scaleY = 0.86f + 0.14f * v
                transformOrigin = TransformOrigin(
                    ((state.anchor.x - xPx) / popupWpx).coerceIn(0f, 1f), 0f,
                )
            },
        backdrop = backdrop,
        backdropOffset = { Offset(xPx, yPx) },
        veilBoost = 0.18f,
    ) {
        Column {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                if (app.icon != null) {
                    Image(
                        app.icon, contentDescription = null,
                        Modifier.size(34.dp).clip(RoundedCornerShape(9.dp)),
                    )
                    Spacer(Modifier.width(12.dp))
                }
                Column {
                    Text(
                        app.label, color = Ink, fontSize = 17.sp,
                        fontWeight = FontWeight.SemiBold, maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (customName != null) {
                        Text(
                            originalLabel, color = InkSoft, fontSize = 12.sp,
                            maxLines = 1, overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
            if (shortcuts.isNotEmpty()) {
                Spacer(Modifier.height(10.dp))
                shortcuts.forEach { shortcut ->
                    val label = (shortcut.shortLabel ?: shortcut.longLabel ?: "")
                        .toString()
                    if (label.isNotBlank()) {
                        TextButton(onClick = {
                            try {
                                context.getSystemService(LauncherApps::class.java)
                                    ?.startShortcut(shortcut, null, null)
                            } catch (_: Throwable) { }
                            onDismiss()
                        }) { Text("↗ $label", color = Ink, fontSize = 15.sp) }
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            Box(Modifier.fillMaxWidth().height(1.dp).background(Ink.copy(alpha = 0.14f)))
            Spacer(Modifier.height(6.dp))
            TextButton(onClick = onToggleFavorite) {
                Text(
                    if (isFavorite) "Remover dos favoritos" else "Favoritar",
                    color = Ink, fontSize = 15.sp,
                )
            }
            TextButton(onClick = onRename) {
                Text("Renomear", color = Ink, fontSize = 15.sp)
            }
            TextButton(onClick = onHideToggle) {
                Text(
                    if (isHidden) "Mostrar app" else "Ocultar app",
                    color = Ink, fontSize = 15.sp,
                )
            }
            if (state.fromFolderId != null) {
                TextButton(onClick = onRemoveFromFolder) {
                    Text("Remover da pasta", color = Ink, fontSize = 15.sp)
                }
            }
            TextButton(onClick = { onAddToFolder(null) }) {
                Text("Nova pasta com este app", color = Ink, fontSize = 15.sp)
            }
            folders.forEach { folder ->
                if (folder.id != state.fromFolderId) {
                    TextButton(onClick = { onAddToFolder(folder.id) }) {
                        Text("Adicionar à pasta ${folder.name}", color = Ink, fontSize = 15.sp)
                    }
                }
            }
            TextButton(onClick = {
                onDismiss()
                try {
                    context.startActivity(
                        Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
                            .setData(Uri.parse("package:${app.pkg}"))
                            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    )
                } catch (_: Exception) { }
            }) { Text("Informações do app", color = Ink, fontSize = 15.sp) }
            TextButton(onClick = {
                onDismiss()
                try {
                    context.startActivity(
                        Intent(Intent.ACTION_DELETE)
                            .setData(Uri.parse("package:${app.pkg}"))
                            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    )
                } catch (_: Exception) { }
            }) { Text("Desinstalar", color = InkSoft, fontSize = 15.sp) }
        }
    }
}

/** Alpha de uma fase da abertura: entra, fica, sai (1.0.0). */
private fun phaseAlpha(p: Float, inStart: Float, inEnd: Float, outStart: Float, outEnd: Float): Float =
    when {
        p < inStart -> 0f
        p < inEnd -> (p - inStart) / (inEnd - inStart).coerceAtLeast(0.001f)
        p < outStart -> 1f
        p < outEnd -> 1f - (p - outStart) / (outEnd - outStart).coerceAtLeast(0.001f)
        else -> 0f
    }.coerceIn(0f, 1f)

/**
 * Abertura do amanhecer (1.0.0), so na primeira vez: arco de vidro
 * fino, sol nascendo atras dele, as duas frases e a marca com o botao
 * "Abrir minha janela". Canvas leve (~6 s, um unico progresso lido na
 * fase de desenho), pulavel, e reduzida com reduzir movimento.
 * Tocar na tela acelera pro final.
 */
@Composable
private fun DawnOnboarding(reducedMotion: Boolean, onFinish: () -> Unit) {
    val progress = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()
    var showButton by remember { mutableStateOf(false) }
    val fast = reducedMotion || AuroraPerf.motionOff
    LaunchedEffect(Unit) {
        if (fast) {
            progress.animateTo(1f, tween(durationMillis = 500))
            showButton = true
        } else {
            launch {
                delay(4600)
                showButton = true
            }
            progress.animateTo(1f, tween(durationMillis = 6000, easing = LinearEasing))
        }
    }
    Box(
        Modifier.fillMaxSize()
            .background(Color(0xFF0B1020))
            .clickable {
                if (progress.value < 1f) {
                    showButton = true
                    scope.launch {
                        progress.animateTo(1f, tween(durationMillis = 400))
                    }
                }
            }
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val p = progress.value
            val w = size.width
            val h = size.height
            // Ceu clareando com o progresso.
            drawRect(
                Brush.verticalGradient(
                    listOf(
                        Color(0xFF0B1020),
                        Color(0xFF2B2A4A),
                        Color(0xFF7A4A63).copy(alpha = 0.35f + 0.65f * p),
                        Color(0xFFC96F7B).copy(alpha = 0.25f + 0.75f * p),
                        Color(0xFFF2C46D).copy(alpha = 0.20f + 0.80f * p),
                    )
                )
            )
            // Estrelas apagando.
            if (p < 0.85f) {
                for (i in 0 until 70) {
                    val rx = kotlin.math.abs(kotlin.math.sin(i * 12.9898) * 43758.5453) % 1.0
                    val ry = kotlin.math.abs(kotlin.math.sin(i * 78.233) * 12543.123) % 1.0
                    drawCircle(
                        color = Color.White.copy(
                            alpha = (0.55f * (1f - p) * (1.0 - ry)).toFloat()
                                .coerceIn(0f, 0.6f)
                        ),
                        radius = if (i % 7 == 0) 2.4f else 1.5f,
                        center = Offset((rx * w).toFloat(), (ry * h * 0.5).toFloat()),
                    )
                }
            }
            // Sol nascendo atras do arco.
            val sunY = h * (0.86f - 0.20f * p)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFFFFE0A0).copy(alpha = 0.85f),
                        Color(0xFFF2C46D).copy(alpha = 0.35f),
                        Color.Transparent,
                    ),
                    center = Offset(w * 0.5f, sunY),
                    radius = w * 0.46f,
                ),
                radius = w * 0.46f,
                center = Offset(w * 0.5f, sunY),
            )
            drawCircle(
                color = Color(0xFFFFF2D8),
                radius = w * 0.115f,
                center = Offset(w * 0.5f, sunY),
            )
            // Arco de vidro fino + V luminoso, surgindo com o sol.
            val archAlpha = (0.25f + 0.75f * p).coerceIn(0f, 1f)
            val arch = Path().apply {
                moveTo(w * 0.20f, h * 0.88f)
                lineTo(w * 0.20f, h * 0.42f)
                arcTo(
                    ComposeRect(w * 0.20f, h * 0.14f, w * 0.80f, h * 0.70f),
                    180f, 180f, false,
                )
                lineTo(w * 0.80f, h * 0.88f)
            }
            drawPath(
                arch,
                color = Color.White.copy(alpha = 0.85f * archAlpha),
                style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round),
            )
            val v = Path().apply {
                moveTo(w * 0.34f, h * 0.50f)
                lineTo(w * 0.50f, h * 0.80f)
                lineTo(w * 0.66f, h * 0.50f)
            }
            drawPath(
                v,
                color = Color(0xFFFFE8B4).copy(alpha = 0.95f * archAlpha),
                style = Stroke(
                    width = 4.dp.toPx(), cap = StrokeCap.Round,
                ),
            )
        }
        // Pular, sempre disponivel.
        TextButton(
            onClick = onFinish,
            modifier = Modifier.align(Alignment.TopEnd)
                .statusBarsPadding()
                .padding(horizontal = 10.dp, vertical = 6.dp),
        ) { Text("Pular", color = Color.White.copy(alpha = 0.85f), fontSize = 15.sp) }
        // Frases e marca, em fases sobre o mesmo progresso.
        Box(
            Modifier.align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(horizontal = 32.dp, vertical = 56.dp)
                .fillMaxWidth()
                .height(210.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                "Toda manhã, você abre um vidro.",
                color = Color.White, fontSize = 24.sp,
                fontWeight = FontWeight.Light, textAlign = TextAlign.Center,
                modifier = Modifier.graphicsLayer {
                    alpha = phaseAlpha(progress.value, 0.02f, 0.12f, 0.30f, 0.40f)
                },
            )
            Text(
                "Que tal ver o amanhecer através dele?",
                color = Color.White, fontSize = 24.sp,
                fontWeight = FontWeight.Light, textAlign = TextAlign.Center,
                modifier = Modifier.graphicsLayer {
                    alpha = phaseAlpha(progress.value, 0.40f, 0.50f, 0.62f, 0.72f)
                },
            )
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.graphicsLayer {
                    alpha = phaseAlpha(progress.value, 0.72f, 0.86f, 2f, 3f)
                },
            ) {
                Text(
                    "AURORA V", color = Color.White, fontSize = 34.sp,
                    fontWeight = FontWeight.Light, letterSpacing = 8.sp,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    "O amanhecer, através do vidro.",
                    color = Color.White.copy(alpha = 0.85f), fontSize = 15.sp,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(24.dp))
                Box(
                    Modifier.clip(RoundedCornerShape(24.dp))
                        .background(Color.White.copy(alpha = 0.16f))
                        .border(
                            1.dp, Color.White.copy(alpha = 0.65f),
                            RoundedCornerShape(24.dp),
                        )
                        .clickable(enabled = showButton) { onFinish() }
                        .padding(horizontal = 26.dp, vertical = 13.dp),
                ) {
                    Text(
                        "Abrir minha janela", color = Color.White,
                        fontSize = 16.sp, fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }
    }
}

/**
 * Area de configuracao (0.6.0) -- minimalista de proposito: categorias
 * como cards de vidro espacados, muito respiro, so o essencial em cada
 * uma. Nada de lista densa de interruptores. Busca filtra as categorias.
 */
@Composable
private fun SettingsSurface(
    morph: () -> Float,
    backdrop: GlassBackdrop?,
    glassVeil: Float, onGlassVeil: (Float) -> Unit,
    onPickPhoto: () -> Unit, hasPhoto: Boolean, onRemovePhoto: () -> Unit,
    cardHeightPct: Float, onCardHeight: (Float) -> Unit,
    leftHanded: Boolean, onLeftHanded: (Boolean) -> Unit,
    showHoje: Boolean, onShowHoje: (Boolean) -> Unit,
    weatherOn: Boolean, onWeather: (Boolean) -> Unit,
    eventOn: Boolean, onEvent: (Boolean) -> Unit,
    favoriteItems: List<FavItem>,
    onMoveFavorite: (String, Int) -> Unit,
    onRemoveFavorite: (String) -> Unit,
    onClearFavorites: () -> Unit,
    layoutFull: Boolean, onLayoutFull: (Boolean) -> Unit,
    appFont: Float, onAppFont: (Float) -> Unit,
    glassShine: Boolean, onGlassShine: (Boolean) -> Unit,
    alphabetHome: Boolean, onAlphabetHome: (Boolean) -> Unit,
    alphabetApps: Boolean, onAlphabetApps: (Boolean) -> Unit,
    alphabetStyle: Int = 0, onAlphabetStyle: (Int) -> Unit = {},
    listSpacing: Int = 1, onListSpacing: (Int) -> Unit = {},
    searchKeyboard: Boolean, onSearchKeyboard: (Boolean) -> Unit,
    notifAccess: Boolean,
    notifCenterOn: Boolean, onNotifCenter: (Boolean) -> Unit,
    onOpenNotifAccess: () -> Unit,
    elastic: Int, onElastic: (Int) -> Unit,
    reduceMotion: Boolean, onReduceMotion: (Boolean) -> Unit,
    hapticsOn: Boolean, onHaptics: (Boolean) -> Unit,
    dayModesOn: Boolean = true, onDayModes: (Boolean) -> Unit = {},
    currentModeLabel: String = "",
    modeStartManha: Int = 360, onModeStartManha: (Int) -> Unit = {},
    modeStartTrabalho: Int = 540, onModeStartTrabalho: (Int) -> Unit = {},
    modeStartNoite: Int = 1080, onModeStartNoite: (Int) -> Unit = {},
    mostUsedOn: Boolean = true, onMostUsed: (Boolean) -> Unit = {},
    hiddenApps: List<AppEntry> = emptyList(),
    onRestoreHidden: (String) -> Unit = {},
    glassSoundsOn: Boolean = false, onGlassSounds: (Boolean) -> Unit = {},
    wallpaperDone: Boolean = false, onApplyAuroraWallpaper: () -> Unit = {},
    backupMessage: String? = null,
    onExportBackup: () -> Unit = {}, onImportBackup: () -> Unit = {},
    onReplayOnboarding: () -> Unit = {},
    onClose: () -> Unit,
) {
    var query by remember { mutableStateOf("") }
    val q = normalize(query.trim())
    fun visible(name: String, keywords: String) =
        q.isBlank() || normalize(name).contains(q) || normalize(keywords).contains(q)

    Box(
        Modifier.fillMaxSize()
            .graphicsLayer { alpha = (morph() * 0.45f).coerceIn(0f, 0.45f) }
            .background(Color(0xFF10131F))
    )
    Column(
        Modifier.fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
            .padding(horizontal = 20.dp)
            .graphicsLayer {
                val v = morph()
                alpha = ((v - 0.25f) * 2.4f).coerceIn(0f, 1f)
                scaleY = 0.97f + 0.03f * v
                translationY = (1f - v) * 30f
                transformOrigin = TransformOrigin(0.5f, 1f)
            }
    ) {
        Spacer(Modifier.height(14.dp))
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(
                "‹", color = Color.White, fontSize = 30.sp,
                modifier = Modifier.clip(RoundedCornerShape(12.dp))
                    .clickable { onClose() }.padding(horizontal = 8.dp),
            )
            Text(
                "Configurações", color = Color.White, fontSize = 22.sp,
                fontWeight = FontWeight.SemiBold,
            )
        }
        Spacer(Modifier.height(14.dp))
        OutlinedTextField(
            value = query, onValueChange = { query = it },
            placeholder = { Text("Buscar nas configurações", color = InkSoft) },
            singleLine = true, shape = RoundedCornerShape(20.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color.White.copy(alpha = 0.8f),
                unfocusedBorderColor = Color.White.copy(alpha = 0.4f),
                focusedTextColor = Ink, unfocusedTextColor = Ink,
                focusedContainerColor = Color.White.copy(alpha = 0.55f),
                unfocusedContainerColor = Color.White.copy(alpha = 0.38f),
                cursorColor = Accent,
            ),
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(18.dp))
        LazyColumn(
            Modifier.weight(1f).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            if (visible("Aparência", "vidro foto papel parede aurora amanhecer altura mão esquerda direita transparência layout tela inteira fonte tamanho brilho")) {
                item(key = "aparencia") {
                    SettingsCard("Aparência", backdrop) {
                        SettingsSegmented(
                            "Layout",
                            listOf("Cards", "Tela inteira"),
                            if (layoutFull) 1 else 0,
                        ) { onLayoutFull(it == 1) }
                        SettingsSlider(
                            "Fonte dos apps · ${appFont.toInt()}sp",
                            appFont, 14f..22f, onAppFont,
                        )
                        SettingsSlider("Intensidade do vidro", glassVeil, 0f..0.45f, onGlassVeil)
                        SettingsAction(
                            if (hasPhoto) "Trocar foto do vidro" else "Escolher foto do vidro",
                            onPickPhoto,
                        )
                        if (hasPhoto) SettingsAction("Remover foto do vidro", onRemovePhoto)
                        SettingsAction(
                            if (wallpaperDone) {
                                "Papel de parede Aurora aplicado ✓"
                            } else {
                                "Usar papel de parede Aurora V"
                            },
                            onApplyAuroraWallpaper,
                        )
                        if (!layoutFull) SettingsSlider("Altura dos cards", cardHeightPct, 0.60f..0.92f, onCardHeight)
                        SettingsSegmented(
                            "Mão do polegar",
                            listOf("Direita", "Esquerda"),
                            if (leftHanded) 1 else 0,
                        ) { onLeftHanded(it == 1) }
                    }
                }
            }
            if (visible("Tela inicial", "hoje clima compromisso favoritos reordenar limpar")) {
                item(key = "inicio") {
                    SettingsCard("Tela inicial", backdrop) {
                        SettingsToggle("Card Hoje", showHoje, onShowHoje)
                        SettingsToggle("Clima", weatherOn, onWeather)
                        SettingsToggle("Próximo compromisso", eventOn, onEvent)
                        if (favoriteItems.isNotEmpty()) {
                            Spacer(Modifier.height(10.dp))
                            Text("Favoritos", color = InkSoft, fontSize = 13.sp)
                            favoriteItems.forEach { item ->
                                val key = when (item) {
                                    is FavItem.App -> item.app.key
                                    is FavItem.Fld -> "folder:${item.folder.id}"
                                }
                                val label = when (item) {
                                    is FavItem.App -> item.app.label
                                    is FavItem.Fld -> item.folder.name
                                }
                                Row(
                                    Modifier.fillMaxWidth().padding(vertical = 3.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        label, color = Ink, fontSize = 15.sp,
                                        maxLines = 1, overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f),
                                    )
                                    SettingsMini("↑") { onMoveFavorite(key, -1) }
                                    SettingsMini("↓") { onMoveFavorite(key, 1) }
                                    SettingsMini("✕") { onRemoveFavorite(key) }
                                }
                            }
                            SettingsAction("Limpar favoritos", onClearFavorites)
                        }
                    }
                }
            }
            if (visible("Modos do dia", "modos manha trabalho noite horario favoritos hoje")) {
                item(key = "modos") {
                    SettingsCard("Modos do dia", backdrop) {
                        SettingsToggle("Modos do dia", dayModesOn, onDayModes)
                        if (dayModesOn) {
                            Text(
                                "Agora: $currentModeLabel · os favoritos e o " +
                                    "card Hoje trocam sozinhos pelo horário.",
                                color = InkSoft, fontSize = 13.sp,
                                modifier = Modifier.padding(vertical = 4.dp),
                            )
                            SettingsHour("Manhã começa", modeStartManha, onModeStartManha)
                            SettingsHour("Trabalho começa", modeStartTrabalho, onModeStartTrabalho)
                            SettingsHour("Noite começa", modeStartNoite, onModeStartNoite)
                        }
                    }
                }
            }
            if (visible("Apps", "apps mais usados ocultos ocultar restaurar")) {
                item(key = "apps") {
                    SettingsCard("Apps", backdrop) {
                        SettingsToggle("Mais usados na busca", mostUsedOn, onMostUsed)
                        Spacer(Modifier.height(8.dp))
                        Text("Apps ocultos", color = InkSoft, fontSize = 13.sp)
                        if (hiddenApps.isEmpty()) {
                            Text(
                                "Nenhum. Segure um app e toque em Ocultar app.",
                                color = InkSoft, fontSize = 13.sp,
                                modifier = Modifier.padding(vertical = 6.dp),
                            )
                        } else {
                            hiddenApps.forEach { app ->
                                Row(
                                    Modifier.fillMaxWidth().padding(vertical = 3.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        app.label, color = Ink, fontSize = 15.sp,
                                        maxLines = 1, overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f),
                                    )
                                    TextButton(onClick = { onRestoreHidden(app.key) }) {
                                        Text("Restaurar", color = Accent)
                                    }
                                }
                            }
                        }
                    }
                }
            }
            if (visible("Alfabeto e busca", "alfabeto letras busca teclado")) {
                item(key = "alfabeto") {
                    SettingsCard("Alfabeto e busca", backdrop) {
                        SettingsToggle("Alfabeto na tela inicial", alphabetHome, onAlphabetHome)
                        SettingsToggle("Alfabeto na lista de apps", alphabetApps, onAlphabetApps)
                        SettingsSegmented(
                            "Estilo do alfabeto",
                            listOf("Pílula", "Discreto"),
                            alphabetStyle, onAlphabetStyle,
                        )
                        SettingsSegmented(
                            "Espaçamento da lista",
                            listOf("Compacto", "Confortável"),
                            listSpacing, onListSpacing,
                        )
                        SettingsToggle("Busca abre com teclado", searchKeyboard, onSearchKeyboard)
                    }
                }
            }
            if (visible("Notificações", "notificações centro acesso")) {
                item(key = "notificacoes") {
                    SettingsCard("Notificações", backdrop) {
                        SettingsToggle("Centro de notificações", notifCenterOn, onNotifCenter)
                        Row(
                            Modifier.fillMaxWidth().padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                if (notifAccess) "Acesso concedido" else "Acesso não concedido",
                                color = Ink, fontSize = 15.sp,
                                modifier = Modifier.weight(1f),
                            )
                            TextButton(onClick = onOpenNotifAccess) {
                                Text("Abrir", color = Accent)
                            }
                        }
                    }
                }
            }
            if (visible("Animações", "elástico movimento háptica vibração brilho vidro sons som")) {
                item(key = "animacoes") {
                    SettingsCard("Animações", backdrop) {
                        SettingsSegmented(
                            "Elástico do vidro",
                            listOf("Desligado", "Sutil", "Normal"),
                            elastic,
                        ) { onElastic(it) }
                        SettingsToggle("Brilho do vidro", glassShine, onGlassShine)
                        SettingsToggle("Reduzir movimento", reduceMotion, onReduceMotion)
                        SettingsToggle("Háptica", hapticsOn, onHaptics)
                        SettingsToggle("Sons de vidro", glassSoundsOn, onGlassSounds)
                    }
                }
            }
            if (visible("Dados", "dados backup exportar importar restaurar arquivo json")) {
                item(key = "dados") {
                    SettingsCard("Dados", backdrop) {
                        Text(
                            "Um arquivo JSON com configurações, favoritos, " +
                                "pastas, ocultos, renomes e modos do dia. " +
                                "Nada sai do aparelho sem você escolher o arquivo.",
                            color = InkSoft, fontSize = 13.sp,
                            modifier = Modifier.padding(vertical = 4.dp),
                        )
                        SettingsAction("Exportar backup", onExportBackup)
                        SettingsAction("Importar backup", onImportBackup)
                        if (backupMessage != null) {
                            Text(
                                backupMessage, color = Accent, fontSize = 13.sp,
                                modifier = Modifier.padding(vertical = 4.dp),
                            )
                        }
                    }
                }
            }
            if (visible("Sobre", "sobre versão créditos aurora abertura amanhecer")) {
                item(key = "sobre") {
                    SettingsCard("Sobre", backdrop) {
                        Text("Aurora V", color = Ink, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(4.dp))
                        Text("O amanhecer, através do vidro.", color = InkSoft, fontSize = 14.sp)
                        Text("Versão 1.1.0", color = InkSoft, fontSize = 13.sp)
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "Launcher feito do zero, leve e privado: " +
                                "nada sai do seu aparelho.",
                            color = InkSoft, fontSize = 13.sp,
                        )
                        SettingsAction("Ver abertura de novo", onReplayOnboarding)
                    }
                }
            }
            item(key = "fim") { Spacer(Modifier.height(26.dp)) }
        }
    }
}

@Composable
private fun SettingsCard(
    title: String,
    backdrop: GlassBackdrop?,
    content: @Composable () -> Unit,
) {
    CardSurface(Modifier.fillMaxWidth(), backdrop = backdrop, veilBoost = 0.10f) {
        Column {
            Text(title, color = Ink, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(12.dp))
            content()
        }
    }
}

@Composable
private fun SettingsToggle(label: String, value: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, color = Ink, fontSize = 15.sp, modifier = Modifier.weight(1f))
        Switch(
            checked = value, onCheckedChange = onChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = Accent,
                uncheckedThumbColor = Color.White,
                uncheckedTrackColor = Ink.copy(alpha = 0.25f),
                uncheckedBorderColor = Color.Transparent,
            ),
        )
    }
}

@Composable
private fun SettingsSlider(
    label: String, value: Float, range: ClosedFloatingPointRange<Float>,
    onChange: (Float) -> Unit,
) {
    Column(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Text(label, color = Ink, fontSize = 15.sp)
        Slider(
            value = value, onValueChange = onChange, valueRange = range,
            colors = SliderDefaults.colors(
                thumbColor = Accent, activeTrackColor = Accent,
                inactiveTrackColor = Ink.copy(alpha = 0.20f),
            ),
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun SettingsSegmented(
    label: String, options: List<String>, selected: Int, onSelect: (Int) -> Unit,
) {
    Column(Modifier.fillMaxWidth().padding(vertical = 7.dp)) {
        Text(label, color = Ink, fontSize = 15.sp)
        Spacer(Modifier.height(8.dp))
        Row(
            Modifier.fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(Color.White.copy(alpha = 0.25f))
                .border(1.dp, Color.White.copy(alpha = 0.6f), RoundedCornerShape(16.dp))
                .padding(4.dp),
        ) {
            options.forEachIndexed { i, opt ->
                Box(
                    Modifier.weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            if (i == selected) Color.White.copy(alpha = 0.75f)
                            else Color.Transparent
                        )
                        .clickable { onSelect(i) }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        opt, fontSize = 14.sp,
                        color = if (i == selected) Ink else InkSoft,
                        fontWeight = if (i == selected) FontWeight.SemiBold else FontWeight.Normal,
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingsAction(label: String, onClick: () -> Unit) {
    Text(
        label, color = Accent, fontSize = 15.sp,
        modifier = Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable { onClick() }
            .padding(vertical = 9.dp),
    )
}

@Composable
private fun SettingsMini(label: String, onClick: () -> Unit) {
    Box(
        Modifier.size(34.dp)
            .clip(RoundedCornerShape(17.dp))
            .background(Color.White.copy(alpha = 0.30f))
            .clickable { onClick() },
        contentAlignment = Alignment.Center,
    ) { Text(label, color = Ink, fontSize = 15.sp) }
    Spacer(Modifier.width(6.dp))
}

/** Horario de inicio do modo, em passos de 30 min (0.9.0). */
@Composable
private fun SettingsHour(label: String, minutes: Int, onChange: (Int) -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, color = Ink, fontSize = 15.sp, modifier = Modifier.weight(1f))
        SettingsMini("−") { onChange((minutes - 30 + 1440) % 1440) }
        Text(
            minutesToText(minutes), color = Ink, fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 4.dp),
        )
        SettingsMini("+") { onChange((minutes + 30) % 1440) }
    }
}
