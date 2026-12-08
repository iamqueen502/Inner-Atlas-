package com.example.ui.screens

import android.graphics.RuntimeShader
import android.os.Build
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CenterFocusStrong
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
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
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.gestures.detectTransformGestures
import com.example.data.InnerAtlasContent
import com.example.data.PlanetSurfaceStyle
import com.example.data.UniverseWorld
import com.example.ui.theme.CosmicPanel
import com.example.ui.theme.CrownLavender
import com.example.ui.theme.ElevatedPanel
import com.example.ui.theme.IndigoAccent
import com.example.ui.theme.MidnightBg
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonPink
import com.example.ui.theme.PanelBorder
import com.example.ui.theme.SolarGold
import com.example.ui.theme.StarlightMuted
import com.example.ui.theme.StarlightWhite
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt

private const val NEBULA_AGSL_SRC = """
    uniform float2 uResolution;
    uniform float uTime;
    uniform float2 uCameraOffset;

    float hash(float2 p) {
        return fract(sin(dot(p, float2(127.1, 311.7))) * 43758.5453123);
    }

    float noise(float2 p) {
        float2 i = floor(p);
        float2 f = fract(p);
        float2 u = f * f * (3.0 - 2.0 * f);
        float a = hash(i);
        float b = hash(i + float2(1.0, 0.0));
        float c = hash(i + float2(0.0, 1.0));
        float d = hash(i + float2(1.0, 1.0));
        return mix(mix(a, b, u.x), mix(c, d, u.x), u.y);
    }

    float fbm(float2 p) {
        float value = 0.0;
        float amp = 0.52;
        for (int i = 0; i < 4; i++) {
            value += amp * noise(p);
            p = p * 2.05 + float2(1.7, 9.2);
            amp *= 0.5;
        }
        return value;
    }

    half4 main(float2 fragCoord) {
        float2 uv = (fragCoord - 0.5 * uResolution) / max(min(uResolution.x, uResolution.y), 1.0);
        float2 drift = uv + uCameraOffset * 0.22;

        float n1 = fbm(drift * 1.9 + float2(uTime * 0.025, -uTime * 0.018));
        float n2 = fbm(drift * 3.1 - float2(uTime * 0.015, uTime * 0.022) + n1 * 0.85);
        float cloud = smoothstep(0.28, 0.88, n1 * 0.65 + n2 * 0.45);
        float radialFade = clamp(1.15 - length(uv) * 0.72, 0.0, 1.0);

        half3 deepSpace = half3(0.027, 0.031, 0.090);
        half3 indigoGlow = half3(0.11, 0.14, 0.36);
        half3 cyanMist = half3(0.08, 0.34, 0.44);
        half3 violetMist = half3(0.26, 0.12, 0.42);

        half3 nebula = mix(indigoGlow, cyanMist, half(smoothstep(0.35, 0.82, n2)));
        nebula = mix(nebula, violetMist, half(smoothstep(0.45, 0.90, n1) * 0.55));
        half3 col = mix(deepSpace, nebula, half(cloud * radialFade * 0.78));
        return half4(col, 1.0);
    }
"""

private data class ParallaxStar(
    val normX: Float,
    val normY: Float,
    val depth: Float, // 0.18 (far) to 1.0 (near)
    val baseRadius: Float,
    val alpha: Float,
    val color: Color,
    val twinklePhase: Float
)

private data class ProjectedPlanet(
    val world: UniverseWorld,
    val screenX: Float,
    val screenY: Float,
    val screenRadius: Float,
    val depthZ: Float
)

private data class OrbitalShell(
    val radius: Float,
    val tiltX: Float,
    val tiltZ: Float,
    val color: Color,
    val baseAlpha: Float
)

private class ProjectionHolder {
    var items: List<ProjectedPlanet> = emptyList()
}

@Composable
fun UniverseMapScreen(
    onBack: () -> Unit,
    onEnterWorld: (String) -> Unit
) {
    val worlds = InnerAtlasContent.UNIVERSE_WORLDS
    var selectedWorldId by remember { mutableStateOf("inner_core") }
    val selectedWorld = remember(selectedWorldId) {
        worlds.firstOrNull { it.id == selectedWorldId } ?: worlds.first()
    }

    // Orbit rotation & zoom state
    var orbitYaw by remember { mutableFloatStateOf(0f) }
    var orbitPitch by remember { mutableFloatStateOf(0.16f) }
    var cameraDistance by remember { mutableFloatStateOf(21.5f) }

    // Camera focus target coordinates (tweens smoothly when a planet is selected)
    var targetFocusX by remember { mutableFloatStateOf(0f) }
    var targetFocusY by remember { mutableFloatStateOf(0f) }
    var targetFocusZ by remember { mutableFloatStateOf(0f) }

    val focusX by animateFloatAsState(
        targetValue = targetFocusX,
        animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
        label = "cameraFocusX"
    )
    val focusY by animateFloatAsState(
        targetValue = targetFocusY,
        animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
        label = "cameraFocusY"
    )
    val focusZ by animateFloatAsState(
        targetValue = targetFocusZ,
        animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
        label = "cameraFocusZ"
    )

    // Gentle planetary spin & shader clock
    var spinTime by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(16L)
            spinTime += 0.016f
        }
    }

    fun selectWorld(world: UniverseWorld) {
        selectedWorldId = world.id
        targetFocusX = world.position.first
        targetFocusY = world.position.second
        targetFocusZ = world.position.third
    }

    val nebulaShader = remember {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            runCatching { RuntimeShader(NEBULA_AGSL_SRC) }.getOrNull()
        } else {
            null
        }
    }

    val orbitalShells = remember {
        listOf(
            OrbitalShell(radius = 5.4f, tiltX = 0.14f, tiltZ = -0.10f, color = NeonCyan, baseAlpha = 0.24f),
            OrbitalShell(radius = 7.4f, tiltX = -0.18f, tiltZ = 0.16f, color = CrownLavender, baseAlpha = 0.20f),
            OrbitalShell(radius = 9.4f, tiltX = 0.22f, tiltZ = 0.08f, color = SolarGold, baseAlpha = 0.16f)
        )
    }

    // Multi-depth parallax star field
    val stars = remember {
        val tints = listOf(
            StarlightWhite,
            StarlightMuted,
            NeonCyan.copy(alpha = 0.85f),
            SolarGold.copy(alpha = 0.82f),
            CrownLavender.copy(alpha = 0.85f)
        )
        List(135) { i ->
            val h1 = ((i * 73856093) xor 19349663) and 0x7fffffff
            val h2 = ((i * 83492791) xor 297121507) and 0x7fffffff
            val h3 = ((i * 49979687) xor 15485863) and 0x7fffffff
            val depth = 0.18f + ((h3 % 1000) / 1000f) * 0.82f
            ParallaxStar(
                normX = (h1 % 10000) / 10000f,
                normY = (h2 % 10000) / 10000f,
                depth = depth,
                baseRadius = 0.9f + depth * 2.15f,
                alpha = 0.30f + depth * 0.65f,
                color = tints[i % tints.size],
                twinklePhase = (i * 0.73f)
            )
        }
    }

    val textMeasurer = rememberTextMeasurer()
    val projectionHolder = remember { ProjectionHolder() }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MidnightBg)
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .testTag("universe_canvas")
                .pointerInput(Unit) {
                    detectTransformGestures { _, pan, zoom, _ ->
                        if (zoom != 1f) {
                            cameraDistance = (cameraDistance / zoom).coerceIn(11f, 28f)
                        }
                        orbitYaw -= pan.x * 0.0045f
                        orbitPitch = (orbitPitch - pan.y * 0.0035f).coerceIn(-0.65f, 0.65f)
                    }
                }
                .pointerInput(Unit) {
                    awaitPointerEventScope {
                        while (true) {
                            val down = awaitPointerEvent(PointerEventPass.Main)
                            val firstChange = down.changes.firstOrNull()
                            if (firstChange != null && firstChange.pressed && !firstChange.previousPressed) {
                                val startPos = firstChange.position
                                var maxMove = 0f
                                var upPos = startPos
                                while (true) {
                                    val event = awaitPointerEvent(PointerEventPass.Main)
                                    val change = event.changes.firstOrNull { it.id == firstChange.id }
                                        ?: event.changes.firstOrNull()
                                    if (change == null) break
                                    upPos = change.position
                                    val dist = hypot(upPos.x - startPos.x, upPos.y - startPos.y)
                                    if (dist > maxMove) maxMove = dist
                                    if (!change.pressed) break
                                }
                                if (maxMove < 22f) {
                                    val hit = projectionHolder.items
                                        .sortedByDescending { it.depthZ }
                                        .firstOrNull { p ->
                                            val hitRadius = max(p.screenRadius * 1.45f, 44f)
                                            hypot(upPos.x - p.screenX, upPos.y - p.screenY) <= hitRadius
                                        }
                                    if (hit != null) {
                                        selectWorld(hit.world)
                                    }
                                }
                            }
                        }
                    }
                }
        ) {
            val w = size.width
            val h = size.height
            val centerX = w * 0.5f
            val centerY = h * 0.44f

            // 1. Volumetric Nebula Backdrop (AGSL RuntimeShader on API 33+, layered Brush fallback on API 24-32)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && nebulaShader != null) {
                nebulaShader.setFloatUniform("uResolution", w.coerceAtLeast(1f), h.coerceAtLeast(1f))
                nebulaShader.setFloatUniform("uTime", spinTime)
                nebulaShader.setFloatUniform("uCameraOffset", -orbitYaw * 0.6f, -orbitPitch * 0.6f)
                drawRect(brush = ShaderBrush(nebulaShader))
            } else {
                drawFallbackNebula(
                    width = w,
                    height = h,
                    centerX = centerX,
                    centerY = centerY,
                    orbitYaw = orbitYaw,
                    orbitPitch = orbitPitch,
                    spinTime = spinTime
                )
            }

            // 2. Parallax Star Field (moves opposite camera rotation & focus)
            val yawOffset = -orbitYaw * 0.42f - focusX * 0.015f
            val pitchOffset = -orbitPitch * 0.42f + focusY * 0.015f
            stars.forEach { star ->
                val parallaxSpeed = 0.25f + star.depth * 1.45f
                val sxNorm = (((star.normX + yawOffset * parallaxSpeed) % 1f) + 1f) % 1f
                val syNorm = (((star.normY + pitchOffset * parallaxSpeed) % 1f) + 1f) % 1f
                val twinkle = 0.72f + 0.28f * sin(spinTime * 1.9f + star.twinklePhase)
                val starCenter = Offset(sxNorm * w, syNorm * h)
                val starAlpha = (star.alpha * twinkle).coerceIn(0.08f, 1f)
                drawCircle(
                    color = star.color.copy(alpha = starAlpha),
                    radius = star.baseRadius,
                    center = starCenter
                )
                if (star.depth > 0.82f) {
                    val flare = star.baseRadius * 2.3f
                    drawLine(
                        color = star.color.copy(alpha = starAlpha * 0.45f),
                        start = Offset(starCenter.x - flare, starCenter.y),
                        end = Offset(starCenter.x + flare, starCenter.y),
                        strokeWidth = 1f
                    )
                    drawLine(
                        color = star.color.copy(alpha = starAlpha * 0.45f),
                        start = Offset(starCenter.x, starCenter.y - flare),
                        end = Offset(starCenter.x, starCenter.y + flare),
                        strokeWidth = 1f
                    )
                }
            }

            // 3D Projection Math
            val focalLength = min(w, h) * 1.42f
            val cosY = cos(orbitYaw)
            val sinY = sin(orbitYaw)
            val cosP = cos(orbitPitch)
            val sinP = sin(orbitPitch)

            fun projectPoint(px: Float, py: Float, pz: Float): Triple<Float, Float, Float>? {
                val wx = px - focusX
                val wy = py - focusY
                val wz = pz - focusZ
                val rx = wx * cosY - wz * sinY
                val rz1 = wx * sinY + wz * cosY
                val ry = wy * cosP - rz1 * sinP
                val rz = wy * sinP + rz1 * cosP
                val distFromCamera = cameraDistance - rz
                if (distFromCamera <= 1.5f) return null
                val scale = focalLength / distFromCamera
                return Triple(centerX + rx * scale, centerY - ry * scale, rz)
            }

            // 3. Projected 3D Tilted Orbital Shells around Inner Core
            orbitalShells.forEachIndexed { shellIdx, shell ->
                drawProjected3DOrbitRing(
                    shell = shell,
                    spinTime = spinTime * (0.08f + shellIdx * 0.03f),
                    projectPoint = ::projectPoint
                )
            }

            // 4. Project Each Planet Relative to Tweened Focus
            val projected = worlds.mapNotNull { world ->
                val proj = projectPoint(world.position.first, world.position.second, world.position.third)
                    ?: return@mapNotNull null
                val distFromCamera = (cameraDistance - proj.third).coerceAtLeast(1.5f)
                val scale = focalLength / distFromCamera
                ProjectedPlanet(
                    world = world,
                    screenX = proj.first,
                    screenY = proj.second,
                    screenRadius = world.radius * scale,
                    depthZ = proj.third
                )
            }.sortedBy { it.depthZ }

            projectionHolder.items = projected

            // 5. Constellation Links from Inner Core
            val coreProjected = projected.firstOrNull { it.world.id == "inner_core" }
            if (coreProjected != null) {
                projected.forEach { p ->
                    if (p.world.id != "inner_core") {
                        drawLine(
                            color = p.world.color.copy(alpha = if (p.world.id == selectedWorldId) 0.44f else 0.14f),
                            start = Offset(coreProjected.screenX, coreProjected.screenY),
                            end = Offset(p.screenX, p.screenY),
                            strokeWidth = if (p.world.id == selectedWorldId) 2.3f else 1.1f
                        )
                    }
                }
            }

            // 6. Procedural 3D Planets + Double Planetary Rings
            projected.forEach { planet ->
                drawProceduralPlanet(
                    planet = planet,
                    isSelected = planet.world.id == selectedWorldId,
                    spinTime = spinTime,
                    textMeasurer = textMeasurer
                )
            }
        }

        // Top Overlay Bar
        Surface(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .widthIn(max = 640.dp)
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 12.dp, vertical = 10.dp)
                .pointerInput(Unit) {
                    awaitPointerEventScope {
                        while (true) {
                            awaitPointerEvent(PointerEventPass.Main).changes.forEach { it.consume() }
                        }
                    }
                },
            shape = RoundedCornerShape(16.dp),
            color = CosmicPanel.copy(alpha = 0.92f),
            border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.8f))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.Explore,
                    contentDescription = null,
                    tint = NeonCyan
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "INNER ATLAS UNIVERSE",
                        style = MaterialTheme.typography.titleMedium,
                        color = NeonCyan
                    )
                    Text(
                        text = "Drag to orbit • Pinch to zoom • Tap a world",
                        style = MaterialTheme.typography.labelMedium,
                        color = StarlightMuted
                    )
                }
                Surface(
                    onClick = {
                        orbitYaw = 0f
                        orbitPitch = 0.16f
                        cameraDistance = 21.5f
                        targetFocusX = 0f
                        targetFocusY = 0f
                        targetFocusZ = 0f
                        selectedWorldId = "inner_core"
                    },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("universe_recenter_button"),
                    shape = RoundedCornerShape(10.dp),
                    color = ElevatedPanel,
                    border = BorderStroke(1.dp, PanelBorder)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CenterFocusStrong,
                            contentDescription = "Recenter universe",
                            tint = SolarGold
                        )
                    }
                }
                Spacer(modifier = Modifier.width(6.dp))
                Surface(
                    onClick = onBack,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("universe_back_button"),
                    shape = RoundedCornerShape(10.dp),
                    color = ElevatedPanel,
                    border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.7f))
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = SolarGold,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Back",
                            style = MaterialTheme.typography.labelLarge,
                            color = SolarGold
                        )
                    }
                }
            }
        }

        // Bottom Overlay: World Quick-Chips + Selected World Info Panel
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .widthIn(max = 640.dp)
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            LazyRow(
                modifier = Modifier.testTag("world_chips_row"),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(horizontal = 2.dp)
            ) {
                items(worlds, key = { it.id }) { world ->
                    val isSelected = world.id == selectedWorldId
                    Surface(
                        onClick = { selectWorld(world) },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("world_chip_${world.id}"),
                        shape = RoundedCornerShape(20.dp),
                        color = if (isSelected) world.color.copy(alpha = 0.22f) else CosmicPanel.copy(alpha = 0.90f),
                        border = BorderStroke(1.dp, if (isSelected) world.color else PanelBorder)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(9.dp)
                                    .background(world.color, CircleShape)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = world.title,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (isSelected) StarlightWhite else StarlightMuted,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            )
                        }
                    }
                }
            }

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .pointerInput(Unit) {
                        awaitPointerEventScope {
                            while (true) {
                                awaitPointerEvent(PointerEventPass.Main).changes.forEach { it.consume() }
                            }
                        }
                    },
                shape = RoundedCornerShape(18.dp),
                color = CosmicPanel.copy(alpha = 0.94f),
                border = BorderStroke(1.dp, selectedWorld.color.copy(alpha = 0.85f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = selectedWorld.title,
                        style = MaterialTheme.typography.titleLarge,
                        color = lerp(selectedWorld.color, StarlightWhite, 0.25f)
                    )
                    Text(
                        text = selectedWorld.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = StarlightWhite
                    )
                    Button(
                        onClick = { onEnterWorld(selectedWorld.id) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .testTag("enter_world_button"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ElevatedPanel,
                            contentColor = SolarGold
                        ),
                        border = BorderStroke(1.dp, selectedWorld.color)
                    ) {
                        Text(
                            text = "Enter this world",
                            style = MaterialTheme.typography.labelLarge,
                            color = SolarGold
                        )
                    }
                }
            }
        }
    }
}

private fun DrawScope.drawFallbackNebula(
    width: Float,
    height: Float,
    centerX: Float,
    centerY: Float,
    orbitYaw: Float,
    orbitPitch: Float,
    spinTime: Float
) {
    drawRect(color = MidnightBg)
    val driftX = sin(spinTime * 0.15f - orbitYaw) * width * 0.08f
    val driftY = cos(spinTime * 0.12f - orbitPitch) * height * 0.06f

    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(IndigoAccent.copy(alpha = 0.24f), Color.Transparent),
            center = Offset(centerX + driftX, centerY + driftY),
            radius = max(width, height) * 0.65f
        ),
        radius = max(width, height) * 0.65f,
        center = Offset(centerX + driftX, centerY + driftY)
    )
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(NeonCyan.copy(alpha = 0.14f), Color.Transparent),
            center = Offset(centerX - width * 0.22f - driftX * 0.6f, centerY - height * 0.16f),
            radius = max(width, height) * 0.46f
        ),
        radius = max(width, height) * 0.46f,
        center = Offset(centerX - width * 0.22f - driftX * 0.6f, centerY - height * 0.16f)
    )
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(CrownLavender.copy(alpha = 0.15f), Color.Transparent),
            center = Offset(centerX + width * 0.24f, centerY + height * 0.12f + driftY * 0.7f),
            radius = max(width, height) * 0.44f
        ),
        radius = max(width, height) * 0.44f,
        center = Offset(centerX + width * 0.24f, centerY + height * 0.12f + driftY * 0.7f)
    )
}

private fun DrawScope.drawProjected3DOrbitRing(
    shell: OrbitalShell,
    spinTime: Float,
    projectPoint: (Float, Float, Float) -> Triple<Float, Float, Float>?
) {
    val segments = 56
    val cosTiltX = cos(shell.tiltX)
    val sinTiltX = sin(shell.tiltX)
    val cosTiltZ = cos(shell.tiltZ)
    val sinTiltZ = sin(shell.tiltZ)

    val path = Path()
    var hasPrev = false
    var beaconPos: Offset? = null

    for (i in 0..segments) {
        val theta = (i.toFloat() / segments) * 2f * PI.toFloat() + spinTime
        val x0 = cos(theta) * shell.radius
        val z0 = sin(theta) * shell.radius

        // Tilt ring around X then Z in world space
        val y1 = -z0 * sinTiltX
        val z1 = z0 * cosTiltX
        val x2 = x0 * cosTiltZ - y1 * sinTiltZ
        val y2 = x0 * sinTiltZ + y1 * cosTiltZ

        val proj = projectPoint(x2, y2, z1)
        if (proj != null) {
            if (!hasPrev) {
                path.moveTo(proj.first, proj.second)
                hasPrev = true
            } else {
                path.lineTo(proj.first, proj.second)
            }
            if (i == segments / 3) {
                beaconPos = Offset(proj.first, proj.second)
            }
        }
    }

    if (hasPrev) {
        drawPath(
            path = path,
            color = shell.color.copy(alpha = shell.baseAlpha),
            style = Stroke(width = 1.4f)
        )
    }
    if (beaconPos != null) {
        drawCircle(
            color = shell.color.copy(alpha = shell.baseAlpha * 2.1f),
            radius = 2.6f,
            center = beaconPos
        )
    }
}

private fun DrawScope.drawProceduralPlanet(
    planet: ProjectedPlanet,
    isSelected: Boolean,
    spinTime: Float,
    textMeasurer: TextMeasurer
) {
    val world = planet.world
    val cx = planet.screenX
    val cy = planet.screenY
    val r = (planet.screenRadius * if (isSelected) 1.12f else 1.0f).coerceAtLeast(10f)
    val spinSpeed = if (world.id == "inner_core") 0.45f else 0.28f
    val phase = spinTime * spinSpeed

    // Outer atmosphere halo
    val haloRadius = r * (if (isSelected) 1.62f else 1.30f)
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                world.color.copy(alpha = if (isSelected) 0.46f else 0.22f),
                world.color.copy(alpha = 0.06f),
                Color.Transparent
            ),
            center = Offset(cx, cy),
            radius = haloRadius
        ),
        radius = haloRadius,
        center = Offset(cx, cy)
    )

    if (world.hasRing) {
        drawPlanetaryRing(cx, cy, r, world.color, frontHalf = false)
    }

    val lightOffset = Offset(cx - r * 0.34f, cy - r * 0.34f)
    val baseColor = lerp(world.color, Color.Black, 0.45f)
    val accentColor = lerp(world.color, StarlightWhite, 0.35f)

    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(accentColor, world.color, baseColor),
            center = lightOffset,
            radius = r * 1.45f
        ),
        radius = r,
        center = Offset(cx, cy)
    )

    when (world.surfaceStyle) {
        PlanetSurfaceStyle.BANDED -> {
            for (b in -2..2) {
                val bandY = cy + b * r * 0.27f
                val halfWidth = sqrt((r * r - (bandY - cy) * (bandY - cy)).coerceAtLeast(0f)) * 0.92f
                if (halfWidth > 2f) {
                    val shift = sin(phase + b * 1.3f) * halfWidth * 0.14f
                    drawLine(
                        color = accentColor.copy(alpha = 0.32f),
                        start = Offset(cx - halfWidth + shift, bandY),
                        end = Offset(cx + halfWidth + shift, bandY),
                        strokeWidth = (r * 0.11f).coerceAtLeast(1.5f)
                    )
                }
            }
        }
        PlanetSurfaceStyle.MOLTEN -> {
            for (i in 0 until 5) {
                val a = phase + i * (2f * PI.toFloat() / 5f)
                val px = cx + cos(a) * r * 0.42f
                val py = cy + sin(a * 0.8f) * r * 0.32f
                drawCircle(
                    color = SolarGold.copy(alpha = 0.45f),
                    radius = r * 0.22f,
                    center = Offset(px, py)
                )
            }
        }
        PlanetSurfaceStyle.ICY -> {
            for (i in 0 until 4) {
                val a = phase * 0.6f + i * 1.55f
                val px = cx + cos(a) * r * 0.38f
                val py = cy + sin(a) * r * 0.28f
                drawCircle(
                    color = StarlightWhite.copy(alpha = 0.26f),
                    radius = r * 0.19f,
                    center = Offset(px, py),
                    style = Stroke(width = 1.5f)
                )
            }
        }
        PlanetSurfaceStyle.TERRESTRIAL -> {
            for (i in 0 until 4) {
                val a = phase + i * 1.57f
                val px = cx + cos(a) * r * 0.36f
                val py = cy + sin(a * 1.2f) * r * 0.28f
                drawCircle(
                    color = accentColor.copy(alpha = 0.25f),
                    radius = r * 0.26f,
                    center = Offset(px, py)
                )
            }
        }
    }

    drawCircle(
        color = if (isSelected) StarlightWhite.copy(alpha = 0.88f) else accentColor.copy(alpha = 0.35f),
        radius = r,
        center = Offset(cx, cy),
        style = Stroke(width = if (isSelected) 2.6f else 1.2f)
    )

    if (world.hasRing) {
        drawPlanetaryRing(cx, cy, r, world.color, frontHalf = true)
    }

    val labelResult = textMeasurer.measure(
        text = world.title,
        style = TextStyle(
            fontSize = if (isSelected) 12.sp else 10.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            color = if (isSelected) StarlightWhite else StarlightMuted
        )
    )
    drawText(
        textLayoutResult = labelResult,
        topLeft = Offset(cx - labelResult.size.width * 0.5f, cy + r + 8f)
    )
}

private fun DrawScope.drawPlanetaryRing(
    cx: Float,
    cy: Float,
    r: Float,
    color: Color,
    frontHalf: Boolean
) {
    val outerW = r * 3.35f
    val outerH = r * 0.92f
    val innerW = r * 2.55f
    val innerH = r * 0.68f
    val dustColor = lerp(color, SolarGold, 0.35f)

    withTransform({
        rotate(degrees = -18f, pivot = Offset(cx, cy))
    }) {
        drawArc(
            color = dustColor.copy(alpha = if (frontHalf) 0.42f else 0.18f),
            startAngle = if (frontHalf) 0f else 180f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = Offset(cx - outerW * 0.5f, cy - outerH * 0.5f),
            size = Size(outerW, outerH),
            style = Stroke(width = (r * 0.08f).coerceAtLeast(1.4f))
        )
        drawArc(
            color = color.copy(alpha = if (frontHalf) 0.82f else 0.36f),
            startAngle = if (frontHalf) 0f else 180f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = Offset(cx - innerW * 0.5f, cy - innerH * 0.5f),
            size = Size(innerW, innerH),
            style = Stroke(width = (r * 0.13f).coerceAtLeast(2.2f))
        )
    }
}
