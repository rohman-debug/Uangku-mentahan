package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.SubcomposeLayout
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.TransactionEntity
import com.example.model.FinanceCategories
import com.example.ui.theme.DarkOnNeon
import com.example.ui.theme.GlassSurface
import com.example.ui.theme.GlassSurfaceElevated
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.NeonPink
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.OrbitronFontFamily
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VoidBlack
import com.example.util.FormatUtils

/**
 * Ambient deep obsidian background with slowly breathing neon radial aurora glows.
 */
@Composable
fun NeonAuroraBackground(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val transition = rememberInfiniteTransition(label = "aurora")
    val pulse by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 8000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "auroraPulse"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(VoidBlack)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Subtle top-left electric cyan orb
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        NeonCyan.copy(alpha = 0.12f + 0.04f * pulse),
                        Color.Transparent
                    ),
                    center = Offset(w * 0.12f, h * 0.10f),
                    radius = w * 0.72f
                ),
                center = Offset(w * 0.12f, h * 0.10f),
                radius = w * 0.72f
            )

            // Subtle center-right neon purple orb
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        NeonPurple.copy(alpha = 0.14f - 0.03f * pulse),
                        Color.Transparent
                    ),
                    center = Offset(w * 0.92f, h * 0.34f),
                    radius = w * 0.78f
                ),
                center = Offset(w * 0.92f, h * 0.34f),
                radius = w * 0.78f
            )

            // Subtle bottom-left neon green orb
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        NeonGreen.copy(alpha = 0.09f + 0.03f * pulse),
                        Color.Transparent
                    ),
                    center = Offset(w * 0.2f, h * 0.85f),
                    radius = w * 0.75f
                ),
                center = Offset(w * 0.2f, h * 0.85f),
                radius = w * 0.75f
            )
        }
        content()
    }
}

/**
 * Permanent pinned top neon marquee displaying "KEUANGAN BY ROHMAN" continuously.
 */
@Composable
fun NeonMarqueeHeader(
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "marquee_glow")
    val scrollProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 12000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "marquee_scroll"
    )
    val glowShift by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4200, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow_shift"
    )

    val neonTextBrush = Brush.horizontalGradient(
        colorStops = arrayOf(
            0f to if (glowShift < 0.5f) NeonCyan else NeonGreen,
            0.5f to NeonPurple,
            1f to if (glowShift < 0.5f) NeonGreen else NeonCyan
        )
    )

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("permanent_marquee_header")
            .semantics { contentDescription = "Keuangan By Rohman" },
        color = Color(0xE6050712),
        tonalElevation = 8.dp
    ) {
        Column(
            modifier = Modifier.windowInsetsPadding(
                WindowInsets.statusBars
                    .union(WindowInsets.displayCutout)
                    .only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal)
            )
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
                    .clipToBounds(),
                contentAlignment = Alignment.CenterStart
            ) {
                // Soft ambient neon strip glow behind text
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    NeonCyan.copy(alpha = 0.08f),
                                    NeonPurple.copy(alpha = 0.12f),
                                    NeonGreen.copy(alpha = 0.08f)
                                )
                            )
                        )
                )

                val segmentText = "KEUANGAN BY ROHMAN   ✦   "

                SubcomposeLayout(modifier = Modifier.fillMaxWidth()) { constraints ->
                    val loose = constraints.copy(minWidth = 0, maxWidth = Int.MAX_VALUE)
                    val samplePlaceable = subcompose("sample") {
                        MarqueeTextSegment(segmentText, neonTextBrush)
                    }.first().measure(loose)

                    val segWidth = samplePlaceable.width.coerceAtLeast(1)
                    val neededCopies = ((constraints.maxWidth / segWidth) + 2).coerceAtLeast(3)
                    val placeables = subcompose("copies") {
                        repeat(neededCopies) {
                            MarqueeTextSegment(segmentText, neonTextBrush)
                        }
                    }.map { it.measure(loose) }

                    val offsetPx = (scrollProgress * segWidth).toInt()
                    layout(constraints.maxWidth, samplePlaceable.height) {
                        var x = -offsetPx
                        placeables.forEach { p ->
                            p.placeRelative(x, 0)
                            x += segWidth
                        }
                    }
                }
            }

            // Bottom luminous gradient hairline
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp)
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                NeonCyan,
                                NeonPurple,
                                NeonGreen,
                                NeonCyan
                            )
                        )
                    )
            )
        }
    }
}

@Composable
private fun MarqueeTextSegment(text: String, brush: Brush) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(vertical = 8.dp)
    ) {
        Text(
            text = text,
            maxLines = 1,
            softWrap = false,
            style = TextStyle(
                fontFamily = OrbitronFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                letterSpacing = 2.2.sp,
                brush = brush,
                shadow = Shadow(
                    color = NeonCyan.copy(alpha = 0.55f),
                    offset = Offset(0f, 0f),
                    blurRadius = 12f
                )
            )
        )
    }
}

/**
 * Glassmorphic neon card container with crisp translucent fill and luminous border.
 */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(22.dp),
    borderColors: List<Color> = listOf(
        NeonCyan.copy(alpha = 0.45f),
        NeonPurple.copy(alpha = 0.25f),
        Color.White.copy(alpha = 0.08f)
    ),
    backgroundColor: Color = GlassSurface,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    Box(
        modifier = modifier
            .clip(shape)
            .background(backgroundColor)
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(borderColors),
                shape = shape
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(contentPadding),
            content = content
        )
    }
}

/**
 * Glowing 3D glassmorphic Hero Balance Card ("SALDO KITA").
 */
@Composable
fun HeroBalanceCard(
    finalBalance: Long,
    initialBalance: Long,
    transactionCount: Int,
    onEditInitialBalance: () -> Unit,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "hero_3d")
    val shimmerX by infiniteTransition.animateFloat(
        initialValue = -0.5f,
        targetValue = 1.5f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 5200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmerX"
    )

    val balanceGlowColor by animateColorAsState(
        targetValue = if (finalBalance >= 0) NeonCyan else NeonPink,
        animationSpec = tween(300),
        label = "balanceGlow"
    )

    val cardShape = RoundedCornerShape(28.dp)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .testTag("hero_balance_card")
            .drawBehind {
                // Soft 3D neon drop glow beneath card
                drawRoundRect(
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            NeonCyan.copy(alpha = 0.24f),
                            NeonPurple.copy(alpha = 0.26f),
                            NeonGreen.copy(alpha = 0.20f)
                        )
                    ),
                    topLeft = Offset(12.dp.toPx(), 16.dp.toPx()),
                    size = androidx.compose.ui.geometry.Size(
                        size.width - 24.dp.toPx(),
                        size.height - 8.dp.toPx()
                    ),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(32.dp.toPx())
                )
            }
            .shadow(
                elevation = 20.dp,
                shape = cardShape,
                ambientColor = NeonPurple.copy(alpha = 0.5f),
                spotColor = NeonCyan.copy(alpha = 0.5f)
            )
            .clip(cardShape)
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        Color(0xE0111936),
                        Color(0xD90B0E22),
                        Color(0xE00C1A26)
                    )
                )
            )
            .border(
                width = 1.5.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        NeonCyan.copy(alpha = 0.85f),
                        NeonPurple.copy(alpha = 0.72f),
                        NeonGreen.copy(alpha = 0.72f)
                    )
                ),
                shape = cardShape
            )
    ) {
        // Subtle 3D glass diagonal highlight sheen
        Canvas(modifier = Modifier.matchParentSize()) {
            val w = size.width
            val h = size.height
            drawRect(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.Transparent,
                        Color.White.copy(alpha = 0.06f),
                        Color.Transparent
                    ),
                    start = Offset(w * (shimmerX - 0.3f), 0f),
                    end = Offset(w * (shimmerX + 0.3f), h)
                )
            )
            // Subtle bottom-right accent ring
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        NeonGreen.copy(alpha = 0.14f),
                        Color.Transparent
                    ),
                    center = Offset(w * 0.92f, h * 0.92f),
                    radius = w * 0.45f
                ),
                center = Offset(w * 0.92f, h * 0.92f),
                radius = w * 0.45f
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(22.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(NeonCyan.copy(alpha = 0.15f))
                            .border(1.dp, NeonCyan.copy(alpha = 0.5f), RoundedCornerShape(10.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AccountBalanceWallet,
                            contentDescription = null,
                            tint = NeonCyan,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Text(
                        text = "SALDO KITA",
                        style = MaterialTheme.typography.headlineSmall.copy(
                            color = TextSecondary,
                            letterSpacing = 2.4.sp,
                            fontSize = 14.sp
                        )
                    )
                }

                // Chip count badge
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(NeonPurple.copy(alpha = 0.18f))
                        .border(1.dp, NeonPurple.copy(alpha = 0.45f), RoundedCornerShape(50))
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = NeonPurple,
                        modifier = Modifier.size(12.dp)
                    )
                    Text(
                        text = "$transactionCount Trx",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = TextPrimary,
                            fontFamily = MonoFontFamily
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Main Hero Balance Figure
            Text(
                text = FormatUtils.formatRupiah(finalBalance),
                modifier = Modifier.testTag("hero_balance_value"),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = TextStyle(
                    fontFamily = MonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 31.sp,
                    letterSpacing = (-0.5).sp,
                    color = TextPrimary,
                    shadow = Shadow(
                        color = balanceGlowColor.copy(alpha = 0.65f),
                        offset = Offset(0f, 0f),
                        blurRadius = 18f
                    )
                )
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Subtle divider line
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                NeonCyan.copy(alpha = 0.4f),
                                NeonPurple.copy(alpha = 0.2f),
                                Color.Transparent
                            )
                        )
                    )
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Saldo Awal",
                        style = MaterialTheme.typography.labelSmall.copy(color = TextMuted)
                    )
                    Text(
                        text = FormatUtils.formatRupiah(initialBalance),
                        style = MaterialTheme.typography.titleSmall.copy(
                            color = NeonGreen,
                            fontFamily = MonoFontFamily
                        )
                    )
                }

                // Edit Saldo Awal Button (48.dp touch target)
                Surface(
                    onClick = onEditInitialBalance,
                    modifier = Modifier
                        .testTag("edit_initial_balance_button")
                        .clip(RoundedCornerShape(14.dp)),
                    shape = RoundedCornerShape(14.dp),
                    color = NeonCyan.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.45f))
                ) {
                    Row(
                        modifier = Modifier
                            .height(48.dp)
                            .padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Tune,
                            contentDescription = "Atur Saldo Awal",
                            tint = NeonCyan,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Atur",
                            style = MaterialTheme.typography.labelMedium.copy(
                                color = NeonCyan,
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                    }
                }
            }
        }
    }
}

/**
 * Compact Neon Summary Card for TOTAL PEMASUKAN, TOTAL PENGELUARAN, SALDO AKHIR.
 */
@Composable
fun SummaryMiniCard(
    title: String,
    amount: Long,
    accentColor: Color,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    GlassCard(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        borderColors = listOf(
            accentColor.copy(alpha = 0.55f),
            accentColor.copy(alpha = 0.14f)
        ),
        backgroundColor = Color(0xCC0A1022),
        contentPadding = PaddingValues(12.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(26.dp)
                    .clip(CircleShape)
                    .background(accentColor.copy(alpha = 0.18f))
                    .border(1.dp, accentColor.copy(alpha = 0.45f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(14.dp)
                )
            }
            Text(
                text = title,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.labelSmall.copy(
                    color = TextSecondary,
                    letterSpacing = 0.5.sp,
                    fontWeight = FontWeight.SemiBold
                )
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = FormatUtils.formatRupiah(amount),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = TextStyle(
                fontFamily = MonoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 13.5.sp,
                color = accentColor,
                shadow = Shadow(
                    color = accentColor.copy(alpha = 0.4f),
                    blurRadius = 10f
                )
            )
        )
    }
}

/**
 * Primary Glowing Neon Action Button.
 */
@Composable
fun NeonGradientButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    colors: List<Color> = listOf(NeonCyan, NeonPurple, NeonGreen),
    textColor: Color = DarkOnNeon,
    enabled: Boolean = true
) {
    val shape = RoundedCornerShape(16.dp)
    val interactionSource = remember { MutableInteractionSource() }
    val alpha = if (enabled) 1f else 0.45f

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp)
            .shadow(
                elevation = if (enabled) 12.dp else 0.dp,
                shape = shape,
                ambientColor = colors.first().copy(alpha = 0.55f),
                spotColor = colors.last().copy(alpha = 0.55f)
            )
            .clip(shape)
            .background(
                Brush.horizontalGradient(
                    colors = colors.map { it.copy(alpha = alpha) }
                )
            )
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = ripple(color = Color.White),
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = textColor,
                    modifier = Modifier.size(20.dp)
                )
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontFamily = OrbitronFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = textColor,
                    letterSpacing = 1.4.sp
                )
            )
        }
    }
}

/**
 * Reusable Transaction Item Row with category neon icon badge, amounts, edit & delete buttons.
 */
@Composable
fun TransactionRowItem(
    transaction: TransactionEntity,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val catInfo = remember(transaction.category) { FinanceCategories.infoFor(transaction.category) }

    GlassCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("transaction_item_${transaction.id}"),
        shape = RoundedCornerShape(18.dp),
        borderColors = listOf(
            catInfo.color.copy(alpha = 0.35f),
            Color.White.copy(alpha = 0.06f)
        ),
        backgroundColor = Color(0xC20C1226),
        contentPadding = PaddingValues(start = 14.dp, top = 12.dp, bottom = 12.dp, end = 6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Category Icon Badge
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(catInfo.color.copy(alpha = 0.14f))
                    .border(1.dp, catInfo.color.copy(alpha = 0.4f), RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = catInfo.icon,
                    contentDescription = transaction.category,
                    tint = catInfo.color,
                    modifier = Modifier.size(22.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = transaction.title,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.titleMedium.copy(color = TextPrimary)
                )
                Spacer(modifier = Modifier.height(3.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = transaction.category,
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = catInfo.color,
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                    Text(
                        text = "•",
                        style = MaterialTheme.typography.labelSmall.copy(color = TextMuted)
                    )
                    Text(
                        text = FormatUtils.formatDateShort(transaction.dateMillis),
                        style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary)
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Income & Expense chips
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (transaction.income > 0L) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ArrowDownward,
                                contentDescription = "Pemasukan",
                                tint = NeonGreen,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = FormatUtils.formatRupiah(transaction.income, showPlusSign = true),
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontFamily = MonoFontFamily,
                                    color = NeonGreen,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                    }
                    if (transaction.expense > 0L) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ArrowUpward,
                                contentDescription = "Pengeluaran",
                                tint = NeonPink,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = "-${FormatUtils.formatRupiah(transaction.expense)}",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontFamily = MonoFontFamily,
                                    color = NeonPink,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                    }
                }
            }

            // Edit & Delete buttons (strictly unsized IconButton -> 48.dp touch target)
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onEdit,
                    modifier = Modifier.testTag("edit_tx_${transaction.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Edit,
                        contentDescription = "Edit transaksi",
                        tint = NeonCyan,
                        modifier = Modifier.size(20.dp)
                    )
                }
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.testTag("delete_tx_${transaction.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = "Hapus transaksi",
                        tint = NeonPink,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

/**
 * Reusable Styled Dialog container.
 */
@Composable
fun NeonGlassDialogCard(
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = GlassSurfaceElevated,
        border = BorderStroke(
            width = 1.dp,
            brush = Brush.linearGradient(listOf(NeonCyan.copy(alpha = 0.6f), NeonPurple.copy(alpha = 0.45f)))
        ),
        tonalElevation = 16.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(22.dp),
            content = content
        )
    }
}

/**
 * Separate glowing glassmorphic balance card for each category wallet
 * (Uang Sendiri, Uang Orang Lain, Tabungan Luar, Tabungan ATM).
 */
@Composable
fun CategoryBalanceCard(
    category: String,
    balance: Long,
    totalIncome: Long,
    totalExpense: Long,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val info = remember(category) { FinanceCategories.infoFor(category) }
    val shape = RoundedCornerShape(20.dp)
    val borderColor = if (isSelected) info.color else info.color.copy(alpha = 0.42f)

    Surface(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .testTag("category_balance_card_${category.lowercase().replace(" ", "_")}"),
        shape = shape,
        color = if (isSelected) info.color.copy(alpha = 0.16f) else Color(0xCC0A1022),
        border = BorderStroke(
            width = if (isSelected) 1.6.dp else 1.dp,
            brush = Brush.linearGradient(
                listOf(borderColor, info.color.copy(alpha = if (isSelected) 0.7f else 0.12f))
            )
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(info.color.copy(alpha = 0.18f))
                        .border(1.dp, info.color.copy(alpha = 0.45f), RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = info.icon,
                        contentDescription = category,
                        tint = info.color,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Text(
                    text = category,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    ),
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = FormatUtils.formatRupiah(balance),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = TextStyle(
                    fontFamily = MonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.5.sp,
                    color = if (balance >= 0) info.color else NeonPink,
                    shadow = Shadow(
                        color = (if (balance >= 0) info.color else NeonPink).copy(alpha = 0.45f),
                        blurRadius = 10f
                    )
                )
            )

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "+${FormatUtils.formatCompactRupiah(totalIncome)}",
                    maxLines = 1,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = MonoFontFamily,
                        color = NeonGreen.copy(alpha = 0.9f),
                        fontSize = 10.sp
                    )
                )
                Text(
                    text = "-${FormatUtils.formatCompactRupiah(totalExpense)}",
                    maxLines = 1,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = MonoFontFamily,
                        color = NeonPink.copy(alpha = 0.9f),
                        fontSize = 10.sp
                    )
                )
            }
        }
    }
}

