package com.galaxyrio.gracelauncher.ui

import android.content.Context
import android.os.PowerManager
import android.provider.Settings
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.galaxyrio.gracelauncher.data.CategoryPlacement
import com.galaxyrio.gracelauncher.data.FavoritesCategoryId
import com.galaxyrio.gracelauncher.ui.components.AppIcon
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Aurora V first run: a light opening animation followed by a clean setup
 * screen (behavior switches + favorite selection). The opening is a single
 * vector Canvas driven by one progress value read only in the draw/layer
 * phase, with no blur or backdrop, so it stays at a high frame rate on any
 * phone. Reduced-motion and battery-saver get a short version.
 */
private val NightBlue = Color(0xFF0B1026)
private val AuroraRose = Color(0xFFE88CA0)
private val SunflowerGold = Color(0xFFF2B33D)
private val GlassWhite = Color(0xFFF5F7FF)

@Composable
internal fun AuroraOnboarding(
    uiState: LauncherUiState,
    actions: LauncherActions,
    onFinish: () -> Unit,
) {
    var setup by remember { mutableStateOf(false) }
    if (setup) {
        AuroraSetup(uiState, actions, onFinish)
    } else {
        AuroraOpening(onDone = { setup = true })
    }
}

@Composable
private fun AuroraOpening(onDone: () -> Unit) {
    val context = LocalContext.current
    val reducedMotion = remember {
        val scale = Settings.Global.getFloat(
            context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f,
        )
        val power = context.getSystemService(Context.POWER_SERVICE) as? PowerManager
        scale == 0f || power?.isPowerSaveMode == true
    }
    val progress = remember { Animatable(0f) }
    LaunchedEffect(reducedMotion) {
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(
                durationMillis = if (reducedMotion) 1400 else 6000,
                easing = LinearEasing,
            ),
        )
    }
    Box(Modifier.fillMaxSize().background(NightBlue)) {
        Canvas(Modifier.fillMaxSize()) {
            val p = progress.value
            val w = size.width
            val h = size.height
            val horizon = h * 0.72f
            // Sky: night blue warming into dawn rose and gold as the sun rises.
            drawRect(
                Brush.verticalGradient(
                    0f to NightBlue,
                    0.55f to Color(0xFF2A2A55).lerp(AuroraRose, p * 0.45f),
                    0.72f to AuroraRose.copy(alpha = 0.35f + 0.65f * p),
                    1f to Color(0xFF14102E),
                ),
            )
            // Last stars, fading out.
            val starAlpha = (1f - p * 1.6f).coerceIn(0f, 1f) * 0.8f
            if (starAlpha > 0f) {
                val stars = listOf(
                    0.16f to 0.12f, 0.30f to 0.07f, 0.68f to 0.10f, 0.82f to 0.18f,
                    0.22f to 0.26f, 0.76f to 0.30f, 0.55f to 0.06f, 0.42f to 0.16f,
                )
                stars.forEach { (x, y) ->
                    drawCircle(GlassWhite.copy(alpha = starAlpha), radius = 2.2f, center = Offset(w * x, h * y))
                }
            }
            // Crescent moon saying goodbye, top right.
            val moonAlpha = (1f - p * 1.2f).coerceIn(0f, 1f)
            if (moonAlpha > 0f) {
                val moonCenter = Offset(w * 0.78f, h * 0.16f)
                drawCircle(GlassWhite.copy(alpha = 0.9f * moonAlpha), radius = w * 0.035f, center = moonCenter)
                drawCircle(
                    Color(0xFF1B1E42).copy(alpha = moonAlpha),
                    radius = w * 0.032f,
                    center = moonCenter + Offset(w * 0.018f, -w * 0.010f),
                )
            }
            // Glass arch: one thin luminous line with a prism glint, no thick sides.
            val archLeft = w * 0.14f
            val archRight = w * 0.86f
            val archTop = h * 0.16f
            val archPath = Path().apply {
                moveTo(archLeft, horizon)
                lineTo(archLeft, archTop + (archRight - archLeft) / 2f)
                arcTo(
                    rect = androidx.compose.ui.geometry.Rect(
                        archLeft, archTop, archRight, archTop + (archRight - archLeft),
                    ),
                    startAngleDegrees = 180f,
                    sweepAngleDegrees = 180f,
                    forceMoveTo = false,
                )
                lineTo(archRight, horizon)
            }
            val archAlpha = 0.25f + 0.75f * p
            drawPath(
                archPath,
                Brush.verticalGradient(
                    listOf(GlassWhite.copy(alpha = archAlpha), AuroraRose.copy(alpha = archAlpha * 0.8f)),
                ),
                style = Stroke(width = 3f, cap = StrokeCap.Round),
            )
            // Prism refraction: faint rainbow echoes hugging the arch edge.
            listOf(Color(0xFFFF8A80) to -3f, Color(0xFFFFD180) to 0f, Color(0xFF82B1FF) to 3f)
                .forEach { (color, offsetX) ->
                    withTransform({ translate(left = offsetX, top = 0f) }) {
                        drawPath(
                            archPath,
                            color.copy(alpha = 0.16f * p),
                            style = Stroke(width = 1.6f, cap = StrokeCap.Round),
                        )
                    }
                }
            // Rising sun inside the arch, with a soft glow (radial gradient, no blur).
            val sunRise = ((p - 0.15f) / 0.7f).coerceIn(0f, 1f)
            val sunCenter = Offset(w / 2f, horizon - sunRise * h * 0.16f)
            val sunRadius = w * 0.085f
            drawCircle(
                Brush.radialGradient(
                    listOf(SunflowerGold.copy(alpha = 0.55f * sunRise), Color.Transparent),
                    center = sunCenter,
                    radius = sunRadius * 3.4f,
                ),
                radius = sunRadius * 3.4f,
                center = sunCenter,
            )
            // Light rays fanning from the sun.
            if (sunRise > 0f) {
                for (i in 0 until 12) {
                    val angle = (i / 12f) * 2f * PI.toFloat() + p * 0.15f
                    val inner = sunRadius * 1.25f
                    val outer = sunRadius * (1.7f + 0.35f * sin(p * PI.toFloat()))
                    drawLine(
                        SunflowerGold.copy(alpha = 0.35f * sunRise),
                        start = sunCenter + Offset(cos(angle) * inner, sin(angle) * inner),
                        end = sunCenter + Offset(cos(angle) * outer, sin(angle) * outer),
                        strokeWidth = 2.4f,
                        cap = StrokeCap.Round,
                    )
                }
            }
            drawCircle(SunflowerGold, radius = sunRadius, center = sunCenter)
            drawCircle(Color(0xFFFFE3A3), radius = sunRadius * 0.72f, center = sunCenter)
            // Ground shadow under the horizon.
            drawRect(
                Brush.verticalGradient(
                    listOf(Color(0xFF1A1433).copy(alpha = 0.85f), Color(0xFF0B1026)),
                    startY = horizon,
                    endY = h,
                ),
                topLeft = Offset(0f, horizon),
                size = Size(w, h - horizon),
            )
            // Horizon line and the luminous V reflection below it.
            drawLine(
                AuroraRose.copy(alpha = 0.5f + 0.5f * p),
                start = Offset(archLeft, horizon),
                end = Offset(archRight, horizon),
                strokeWidth = 2.6f,
                cap = StrokeCap.Round,
            )
            val vDepth = h * 0.13f * ((p - 0.35f) / 0.65f).coerceIn(0f, 1f)
            if (vDepth > 0f) {
                drawLine(
                    GlassWhite.copy(alpha = 0.75f * p),
                    start = Offset(w * 0.34f, horizon + 6f),
                    end = Offset(w / 2f, horizon + vDepth),
                    strokeWidth = 3f,
                    cap = StrokeCap.Round,
                )
                drawLine(
                    GlassWhite.copy(alpha = 0.75f * p),
                    start = Offset(w * 0.66f, horizon + 6f),
                    end = Offset(w / 2f, horizon + vDepth),
                    strokeWidth = 3f,
                    cap = StrokeCap.Round,
                )
            }
        }
        // Phrases cross-fade with the same progress, read in the layer phase.
        Column(
            Modifier.fillMaxSize().statusBarsPadding().padding(horizontal = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(Modifier.height(72.dp))
            Box(Modifier.fillMaxWidth().height(120.dp), contentAlignment = Alignment.Center) {
                Text(
                    "Toda manhã, você abre um vidro.",
                    color = GlassWhite,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Light,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.graphicsLayer {
                        alpha = phaseAlpha(progress.value, 0f, 0.36f)
                    },
                )
                Text(
                    "Que tal ver o amanhecer através dele?",
                    color = GlassWhite,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Light,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.graphicsLayer {
                        alpha = phaseAlpha(progress.value, 0.36f, 0.68f)
                    },
                )
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.graphicsLayer {
                        alpha = phaseAlpha(progress.value, 0.68f, 1.01f)
                    },
                ) {
                    Text(
                        "A U R O R A   V",
                        color = GlassWhite,
                        fontSize = 30.sp,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "O amanhecer, através do vidro.",
                        color = AuroraRose,
                        fontSize = 16.sp,
                        textAlign = TextAlign.Center,
                    )
                }
            }
            Spacer(Modifier.weight(1f))
            Button(
                onClick = onDone,
                colors = ButtonDefaults.buttonColors(
                    containerColor = GlassWhite.copy(alpha = 0.16f),
                    contentColor = GlassWhite,
                ),
                shape = RoundedCornerShape(50),
                modifier = Modifier
                    .padding(bottom = 56.dp)
                    .graphicsLayer {
                        val appear = ((progress.value - 0.8f) / 0.2f).coerceIn(0f, 1f)
                        alpha = appear
                        translationY = (1f - appear) * 24f
                    },
            ) {
                Text("Abrir minha janela", fontSize = 17.sp, modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp))
            }
        }
        TextButton(
            onClick = onDone,
            modifier = Modifier.align(Alignment.TopEnd).statusBarsPadding().padding(8.dp),
        ) {
            Text("Pular", color = GlassWhite.copy(alpha = 0.75f))
        }
    }
}

private fun phaseAlpha(progress: Float, start: Float, end: Float): Float {
    val fade = 0.07f
    val inAlpha = ((progress - start) / fade).coerceIn(0f, 1f)
    val outAlpha = if (end > 1f) 1f else ((end - progress) / fade).coerceIn(0f, 1f)
    return minOf(inAlpha, outAlpha)
}

private fun Color.lerp(other: Color, fraction: Float): Color = Color(
    red = red + (other.red - red) * fraction,
    green = green + (other.green - green) * fraction,
    blue = blue + (other.blue - blue) * fraction,
    alpha = alpha + (other.alpha - alpha) * fraction,
)

@Composable
private fun AuroraSetup(
    uiState: LauncherUiState,
    actions: LauncherActions,
    onFinish: () -> Unit,
) {
    // Smooth profile pre-selected: clean home, expensive effects off.
    var showFavorites by remember { mutableStateOf(true) }
    var mostUsed by remember { mutableStateOf(false) }
    var glassEffects by remember { mutableStateOf(false) }
    var mediaPlayer by remember { mutableStateOf(false) }
    var agenda by remember { mutableStateOf(false) }
    var widgetScreen by remember { mutableStateOf(false) }
    var clock by remember { mutableStateOf(true) }

    val apps = remember(uiState.apps) {
        uiState.apps.filter { it.folderId == null && it.shortcut == null && !it.isArchived }
            .sortedBy { it.label.lowercase() }
    }
    var selected by remember(uiState.favoriteKeys, apps) {
        mutableStateOf(uiState.favoriteKeys.intersect(apps.map { it.key }.toSet()))
    }
    var query by remember { mutableStateOf("") }
    val visibleApps = remember(apps, query) {
        if (query.isBlank()) apps
        else apps.filter { it.label.contains(query.trim(), ignoreCase = true) }
    }

    fun finish() {
        // Favorites: toggle only the difference against the real favorites.
        apps.forEach { app ->
            val shouldBeFavorite = app.key in selected
            val isFavorite = app.key in uiState.favoriteKeys
            if (shouldBeFavorite != isFavorite) actions.toggleFavorite(app)
        }
        actions.updateAppCategory(FavoritesCategoryId) { category ->
            category.copy(
                placement = if (showFavorites) CategoryPlacement.Home else CategoryPlacement.None,
            )
        }
        actions.updateSettings { settings ->
            settings.copy(
                clockEnabled = clock,
                calendarAgenda = agenda,
                mediaPlayer = mediaPlayer,
                blurWallpaper = glassEffects,
                digitalWellbeing = settings.digitalWellbeing.copy(
                    enabled = mostUsed,
                    sortApps = mostUsed,
                    showUsage = mostUsed,
                ),
                widgetScreen = settings.widgetScreen.copy(enabled = widgetScreen),
            )
        }
        onFinish()
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(NightBlue, Color(0xFF1E1B45), Color(0xFF2A1E3E)),
                ),
            )
            .statusBarsPadding()
            .padding(horizontal = 24.dp),
    ) {
        Spacer(Modifier.height(20.dp))
        Text(
            "Sua janela, do seu jeito",
            color = GlassWhite,
            fontSize = 26.sp,
            fontWeight = FontWeight.SemiBold,
        )
        Spacer(Modifier.height(6.dp))
        Text(
            "Já deixamos o perfil suave marcado: tela inicial limpa e animações " +
                "leves. Desligue o que não quiser ver ao abrir — dá pra mudar " +
                "depois nas configurações.",
            color = GlassWhite.copy(alpha = 0.75f),
            fontSize = 15.sp,
        )
        Spacer(Modifier.height(16.dp))
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
        ) {
            SetupSwitch(
                "Favoritos na tela inicial",
                "Seus apps escolhidos, perto do polegar",
                showFavorites,
            ) { showFavorites = it }
            SetupSwitch(
                "Apps mais usados",
                "Ordena a lista pelo seu uso (precisa de acesso ao uso)",
                mostUsed,
            ) { mostUsed = it }
            SetupSwitch(
                "Efeitos de vidro ao iniciar",
                "Desfoque do fundo atrás da lista; desligado = mais quadros",
                glassEffects,
            ) { glassEffects = it }
            SetupSwitch(
                "Relógio",
                "Hora e data no topo da tela inicial",
                clock,
            ) { clock = it }
            SetupSwitch(
                "Agenda do calendário",
                "Compromissos do dia na tela inicial",
                agenda,
            ) { agenda = it }
            SetupSwitch(
                "Player de música",
                "Controles da música tocando na tela inicial",
                mediaPlayer,
            ) { mediaPlayer = it }
            SetupSwitch(
                "Tela de widgets",
                "Uma página extra de widgets deslizando para o lado",
                widgetScreen,
            ) { widgetScreen = it }

            Spacer(Modifier.height(20.dp))
            Text(
                "Escolha seus favoritos",
                color = GlassWhite,
                fontSize = 19.sp,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                "${selected.size} selecionado(s). Eles aparecem na tela inicial limpa.",
                color = GlassWhite.copy(alpha = 0.7f),
                fontSize = 14.sp,
            )
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Buscar app…", color = GlassWhite.copy(alpha = 0.5f)) },
                singleLine = true,
                shape = RoundedCornerShape(50),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = GlassWhite,
                    unfocusedTextColor = GlassWhite,
                    focusedBorderColor = AuroraRose,
                    unfocusedBorderColor = GlassWhite.copy(alpha = 0.35f),
                    cursorColor = SunflowerGold,
                ),
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(8.dp))
            if (uiState.isLoadingApps) {
                Text(
                    "Carregando seus apps…",
                    color = GlassWhite.copy(alpha = 0.7f),
                    modifier = Modifier.padding(vertical = 16.dp),
                )
            } else {
                LazyColumn(Modifier.height(340.dp)) {
                    items(visibleApps, key = { it.key }) { app ->
                        val checked = app.key in selected
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .clickable {
                                    selected = if (checked) selected - app.key else selected + app.key
                                }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            AppIcon(app, size = 36.dp)
                            Text(
                                app.label,
                                color = GlassWhite,
                                fontSize = 16.sp,
                                modifier = Modifier.weight(1f),
                            )
                            Checkbox(
                                checked = checked,
                                onCheckedChange = { value ->
                                    selected = if (value) selected + app.key else selected - app.key
                                },
                                colors = CheckboxDefaults.colors(
                                    checkedColor = SunflowerGold,
                                    checkmarkColor = NightBlue,
                                    uncheckedColor = GlassWhite.copy(alpha = 0.6f),
                                ),
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
        }
        Button(
            onClick = { finish() },
            colors = ButtonDefaults.buttonColors(
                containerColor = SunflowerGold,
                contentColor = NightBlue,
            ),
            shape = RoundedCornerShape(50),
            modifier = Modifier.fillMaxWidth().padding(vertical = 18.dp),
        ) {
            Text(
                "Começar",
                fontSize = 17.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(vertical = 6.dp),
            )
        }
    }
}

@Composable
private fun SetupSwitch(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, color = GlassWhite, fontSize = 16.sp, fontWeight = FontWeight.Medium)
            Text(subtitle, color = GlassWhite.copy(alpha = 0.65f), fontSize = 13.sp)
        }
        Spacer(Modifier.size(12.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = NightBlue,
                checkedTrackColor = SunflowerGold,
                uncheckedThumbColor = GlassWhite.copy(alpha = 0.8f),
                uncheckedTrackColor = GlassWhite.copy(alpha = 0.18f),
                uncheckedBorderColor = Color.Transparent,
            ),
        )
    }
}
