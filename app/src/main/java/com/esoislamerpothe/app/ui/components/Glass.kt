package com.esoislamerpothe.app.ui.components

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.esoislamerpothe.app.R
import kotlinx.coroutines.delay

/** Central design tokens for the Emerald + Gold glass design system. */
object GlassTokens {
    val Emerald = Color(0xFF0E6B43)
    val EmeraldDeep = Color(0xFF04261A)
    val Gold = Color(0xFFE9C875)
    val GoldDeep = Color(0xFFC9A227)
    val Ivory = Color(0xFFF8F1DC)

    /** Glass fill opacity (top / bottom) for dashboard cards and for long-form reading surfaces. */
    const val CardTop = 0.46f
    const val CardBottom = 0.62f
    const val ReadingTop = 0.70f
    const val ReadingBottom = 0.80f

    val Corner: Dp = 22.dp
    val BorderWidth: Dp = 1.dp
    val Elevation: Dp = 10.dp
    val Gap: Dp = 9.dp
    val ScreenPadding: Dp = 12.dp
}

/** Accent colours used by feature screens (kept from the earlier palette, retuned to emerald and gold). */
object GlassColors {
    val Mint = Color(0xFF7EE0B0)
    val Aqua = Color(0xFF8FD9CF)
    val Lilac = Color(0xFFB794FF)
    val Gold = GlassTokens.Gold
    val Rose = Color(0xFFFF91BC)
}

/** True when the app's own theme is dark (independent of the phone's system setting). */
@Composable
fun isAppDark(): Boolean = MaterialTheme.colorScheme.background.luminance() < 0.5f

enum class GlassBackdrop { Scene, Calm }

/** The heavily blurred copy of the current background, used to give every glass card a real frosted look. */
class FrostBackdrop(val blurred: ImageBitmap, val size: IntSize)

val LocalFrostBackdrop = compositionLocalOf<FrostBackdrop?> { null }

/**
 * Full-screen background: the Islamic night-scene artwork. Home shows the full scene; other screens
 * show the calmer, softly blurred version so reading stays comfortable. A light emerald overlay
 * (not a heavy black one) keeps text readable while the artwork stays recognisable.
 */
@Composable
fun GlassBackground(
    modifier: Modifier = Modifier,
    backdrop: GlassBackdrop = GlassBackdrop.Scene,
    content: @Composable () -> Unit
) {
    var rootSize by remember { mutableStateOf(IntSize.Zero) }
    val sceneBlur = ImageBitmap.imageResource(R.drawable.bg_scene_blur)
    val calmBlur = ImageBitmap.imageResource(R.drawable.bg_calm_blur)
    val frost = remember(backdrop, rootSize, sceneBlur, calmBlur) {
        FrostBackdrop(if (backdrop == GlassBackdrop.Scene) sceneBlur else calmBlur, rootSize)
    }
    Box(
        modifier = modifier
            .fillMaxSize()
            .onSizeChanged { rootSize = it }
            .background(GlassTokens.EmeraldDeep)
    ) {
        Crossfade(targetState = backdrop, animationSpec = tween(350), label = "backdrop") { b ->
            Box(Modifier.fillMaxSize()) {
                Image(
                    painter = painterResource(
                        if (b == GlassBackdrop.Scene) R.drawable.bg_scene else R.drawable.bg_calm
                    ),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                if (b == GlassBackdrop.Scene) {
                                    listOf(
                                        Color(0xFF020805).copy(alpha = 0.65f),
                                        Color(0xFF020805).copy(alpha = 0.80f),
                                        Color.Black.copy(alpha = 0.94f)
                                    )
                                } else {
                                    listOf(
                                        Color(0xFF031A10).copy(alpha = 0.30f),
                                        Color(0xFF031A10).copy(alpha = 0.42f),
                                        Color(0xFF031A10).copy(alpha = 0.58f)
                                    )
                                }
                            )
                        )
                )
            }
        }
        // Default text colour: ivory (without this, plain Text on the transparent Scaffold turns black).
        CompositionLocalProvider(
            LocalContentColor provides GlassTokens.Ivory,
            LocalFrostBackdrop provides frost
        ) { content() }
    }
}

/**
 * Translucent emerald glass: soft gradient fill, a pale-gold edge that is brightest at the top-left,
 * and a diffused drop shadow. [reading] makes the surface more opaque for Arabic and long-form text.
 */
fun Modifier.glassSurface(
    shape: Shape = RoundedCornerShape(GlassTokens.Corner),
    reading: Boolean = false,
    accent: Color = GlassTokens.Gold,
    elevation: Dp = GlassTokens.Elevation
): Modifier = composed {
    val frost = LocalFrostBackdrop.current
    var pos by remember { mutableStateOf(Offset.Zero) }
    val top = if (reading) GlassTokens.ReadingTop else GlassTokens.CardTop
    val bottom = if (reading) GlassTokens.ReadingBottom else GlassTokens.CardBottom
    val hue = if (accent == GlassTokens.Gold) Color(0xFF36D78D) else accent
    val base = androidx.compose.ui.graphics.lerp(Color(0xFF07100E), hue, if (reading) 0.24f else 0.46f)
    val fill = Brush.linearGradient(listOf(
        androidx.compose.ui.graphics.lerp(base, hue, 0.28f).copy(alpha = 0.88f),
        base.copy(alpha = 0.94f),
        androidx.compose.ui.graphics.lerp(Color.Black, base, 0.68f).copy(alpha = 0.96f)
    ))
    val edge = Brush.linearGradient(listOf(Color.White.copy(alpha = 0.70f), hue.copy(alpha = 0.90f), hue.copy(alpha = 0.25f), Color.White.copy(alpha = 0.38f)))
    this
        .onGloballyPositioned { pos = it.positionInRoot() }
        .shadow(
            elevation = elevation,
            shape = shape,
            ambientColor = hue.copy(alpha = 0.55f),
            spotColor = hue.copy(alpha = 0.40f)
        )
        .clip(shape)
        // Frost: the blurred background, drawn so that it lines up exactly with the real background.
        .drawBehind {
            val f = frost ?: return@drawBehind
            val rw = f.size.width
            val rh = f.size.height
            if (rw <= 0 || rh <= 0) return@drawBehind
            val img = f.blurred
            val scale = maxOf(rw / img.width.toFloat(), rh / img.height.toFloat())
            val srcW = (rw / scale).toInt().coerceIn(1, img.width)
            val srcH = (rh / scale).toInt().coerceIn(1, img.height)
            translate(left = -pos.x, top = -pos.y) {
                drawImage(
                    image = img,
                    srcOffset = IntOffset((img.width - srcW) / 2, (img.height - srcH) / 2),
                    srcSize = IntSize(srcW, srcH),
                    dstOffset = IntOffset.Zero,
                    dstSize = IntSize(rw, rh)
                )
            }
        }
        .background(fill)
        // Frosted veil: a faint pale-ivory haze on top of the blur.
        .background(GlassTokens.Ivory.copy(alpha = if (reading) 0.06f else 0.09f))
        .border(1.5.dp, edge, shape)
}

/**
 * The basic glass card. Clickable cards sink slightly when pressed. A soft inner highlight along
 * the top edge gives the raised, glassy look.
 */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(GlassTokens.Corner),
    accent: Color = GlassTokens.Gold,
    reading: Boolean = false,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) 0.975f else 1f, tween(120), label = "press")
    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .glassSurface(shape = shape, reading = reading, accent = accent)
            .then(
                if (onClick != null) {
                    Modifier.clickable(interactionSource = source, indication = null, onClick = onClick)
                } else {
                    Modifier
                }
            )
    ) {
        Box(
            Modifier
                .matchParentSize()
                .background(
                    Brush.verticalGradient(
                        0f to Color.White.copy(alpha = 0.25f),
                        0.30f to Color.Transparent,
                        1f to Color.Transparent
                    )
                )
        )
        content()
    }
}

/** Backwards-compatible name used by the feature screens. */
@Composable
fun GlassBox(
    modifier: Modifier = Modifier,
    tint: Color = GlassColors.Mint,
    shape: Shape = RoundedCornerShape(GlassTokens.Corner),
    content: @Composable () -> Unit
) {
    GlassCard(modifier = modifier, shape = shape, accent = tint, content = content)
}

/** A section: gold heading and a stack of glass content below it. */
@Composable
fun GlassSectionContainer(
    title: String,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            title,
            modifier = Modifier.padding(start = 4.dp),
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = GlassTokens.Gold
        )
        content()
    }
}

/** Compact glass button with an icon slot and a label (quick actions). */
@Composable
fun GlassActionButton(
    label: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    icon: @Composable () -> Unit
) {
    GlassCard(modifier = modifier, shape = RoundedCornerShape(18.dp), accent = holographicAccent(label), onClick = onClick) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp, horizontal = 3.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            icon()
            Text(label, fontSize = 12.sp, fontWeight = FontWeight.Medium, color = GlassTokens.Ivory, textAlign = TextAlign.Center)
        }
    }
}

/** Gentle one-time entrance: fades in and slides up a little, staggered by [index]. */
fun Modifier.entrance(index: Int): Modifier = composed {
    var shown by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(70L * index.coerceIn(0, 6))
        shown = true
    }
    val p by animateFloatAsState(if (shown) 1f else 0f, tween(420), label = "entrance")
    this.graphicsLayer {
        alpha = p
        translationY = (1f - p) * 22.dp.toPx()
    }
}

fun holographicAccent(label: String): Color = when (label) {
    "তাসবিহ", "কোরআন" -> Color(0xFF32DC89)
    "কিবলা", "নামাজ শিক্ষা" -> Color(0xFF448DFF)
    "আমল", "দোয়া" -> Color(0xFFB46AFF)
    "রমজান", "লাইব্রেরি" -> Color(0xFFEAB15C)
    "ক্যালেন্ডার" -> Color(0xFF68DDEB)
    "হাদিস" -> Color(0xFFEC9861)
    "অডিও" -> Color(0xFFFF91BC)
    "ব্যাকআপ" -> Color(0xFF85A5FF)
    else -> listOf(Color(0xFF32DC89), Color(0xFF448DFF), Color(0xFFB46AFF), Color(0xFFEAB15C), Color(0xFFFF91BC), Color(0xFF68DDEB))[((label.hashCode() % 6) + 6) % 6]
}
