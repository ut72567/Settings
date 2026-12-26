package com.shivansh.settings.core.designsystem

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.shivansh.settings.core.model.CapabilityState
import com.shivansh.settings.core.model.CapabilityStatus

@Composable
fun SettingsScaffold(
    title: String,
    onBack: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
    showLargeTitle: Boolean = onBack == null,
    showCompactTitleImmediately: Boolean = !showLargeTitle,
    content: LazyListScope.() -> Unit,
) {
    val ext = LocalSettingsExtendedColors.current
    val listState = rememberLazyListState()
    val scrolledPastTop by remember {
        derivedStateOf {
            listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 48
        }
    }
    val displayCompactTitle = showCompactTitleImmediately || scrolledPastTop
    val navBg by animateColorAsState(
        targetValue = if (scrolledPastTop) {
            ext.cardSurface.copy(alpha = if (ext.isDark) 0.92f else 0.96f)
        } else {
            ext.groupedBackground
        },
        animationSpec = tween(durationMillis = 160),
        label = "navBarBackground",
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ext.groupedBackground)
            .windowInsetsPadding(WindowInsets.safeDrawing),
    ) {
        // Minimal iOS-inspired navigation bar with circular glass back control
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .background(navBg)
                .padding(horizontal = 12.dp),
        ) {
            if (onBack != null) {
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(ext.glassButtonBg)
                        .border(SettingsSpacing.Hairline, ext.glassButtonBorder, CircleShape)
                        .clickable(onClick = onBack),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                        contentDescription = "Back",
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }

            androidx.compose.animation.AnimatedVisibility(
                visible = displayCompactTitle,
                enter = fadeIn(tween(140)),
                exit = fadeOut(tween(110)),
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(horizontal = 56.dp),
            ) {
                Text(
                    text = title,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = if (!showLargeTitle) Modifier.semantics { heading() } else Modifier,
                )
            }

            Row(
                modifier = Modifier.align(Alignment.CenterEnd),
                verticalAlignment = Alignment.CenterVertically,
                content = actions,
            )
        }

        if (scrolledPastTop) {
            HorizontalDivider(
                thickness = SettingsSpacing.Hairline,
                color = ext.hairlineDivider,
            )
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .weight(1f),
            contentAlignment = Alignment.TopCenter,
        ) {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 720.dp)
                    .testTag("settings_lazy_list"),
                contentPadding = PaddingValues(
                    start = SettingsSpacing.ScreenHorizontal,
                    end = SettingsSpacing.ScreenHorizontal,
                    top = if (showLargeTitle) 2.dp else 10.dp,
                    bottom = 36.dp,
                ),
                verticalArrangement = Arrangement.spacedBy(SettingsSpacing.GroupGap),
            ) {
                if (showLargeTitle) {
                    item(key = "__large_title__") {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.displaySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier
                                .padding(start = 2.dp, top = 0.dp, bottom = 0.dp)
                                .semantics { heading() },
                        )
                    }
                }
                content()
            }
        }
    }
}

/**
 * Rounded category overview card inspired by the iOS 26 General header card:
 * centered squircle glyph, bold category title, and concise description.
 */
@Composable
fun SettingsCategoryHeroCard(
    icon: ImageVector,
    title: String,
    description: String,
    accentColor: Color? = null,
    modifier: Modifier = Modifier,
) {
    val ext = LocalSettingsExtendedColors.current
    val badgeBg = accentColor ?: if (ext.isDark) Color(0xFF3A3A3C) else Color(0xFFD1D1D6)
    val badgeFg = if (accentColor != null || ext.isDark) Color.White else Color(0xFF1C1C1E)
    SettingsGroupedCard(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(58.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                badgeBg.copy(alpha = 0.95f),
                                badgeBg.copy(alpha = 0.72f),
                            ),
                        ),
                    )
                    .border(SettingsSpacing.Hairline, ext.glassButtonBorder, RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = badgeFg,
                    modifier = Modifier.size(32.dp),
                )
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                ),
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = ext.secondaryLabel,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
fun SettingsSectionHeader(
    title: String,
    modifier: Modifier = Modifier,
) {
    Text(
        text = title.uppercase(),
        style = MaterialTheme.typography.labelMedium,
        color = LocalSettingsExtendedColors.current.secondaryLabel,
        modifier = modifier
            .padding(start = 16.dp, end = 16.dp, top = 2.dp, bottom = 6.dp)
            .semantics { heading() },
    )
}

@Composable
fun SettingsSectionFooter(
    text: String,
    modifier: Modifier = Modifier,
) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium.copy(
            fontSize = 12.5.sp,
            lineHeight = 17.sp,
        ),
        color = LocalSettingsExtendedColors.current.secondaryLabel,
        modifier = modifier.padding(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 2.dp),
    )
}

@Composable
fun SettingsGroupedCard(
    modifier: Modifier = Modifier,
    inset: Boolean = false,
    content: @Composable ColumnScope.() -> Unit,
) {
    val ext = LocalSettingsExtendedColors.current
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(SettingsRadii.Card),
        color = if (inset) ext.insetCardSurface else ext.cardSurface,
        border = if (inset) BorderStroke(SettingsSpacing.Hairline, ext.hairlineDivider) else null,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
    ) {
        Column(content = content)
    }
}

@Composable
fun SettingsHairlineDivider(
    hasLeadingIcon: Boolean = true,
) {
    HorizontalDivider(
        modifier = Modifier.padding(
            start = if (hasLeadingIcon) SettingsSpacing.DividerInsetWithIcon else SettingsSpacing.DividerInsetPlain,
        ),
        thickness = SettingsSpacing.Hairline,
        color = LocalSettingsExtendedColors.current.hairlineDivider,
    )
}

/**
 * Crisp 29x29dp rounded squircle icon matching the reference screenshots:
 * solid vibrant fill with white glyph on the Home list, or optional neutral
 * glass fill for secondary grouped screens (like General).
 */
@Composable
fun SettingsIconBadge(
    icon: ImageVector,
    backgroundColor: Color,
    contentDescription: String? = null,
    neutral: Boolean = false,
) {
    val ext = LocalSettingsExtendedColors.current
    val fill = if (neutral) ext.neutralIconBg else backgroundColor
    val fg = if (neutral) ext.neutralIconFg else Color.White
    Box(
        modifier = Modifier
            .size(SettingsSpacing.IconContainer)
            .clip(RoundedCornerShape(SettingsSpacing.IconCorner))
            .background(fill)
            .then(
                if (neutral) {
                    Modifier.border(
                        SettingsSpacing.Hairline,
                        ext.glassButtonBorder,
                        RoundedCornerShape(SettingsSpacing.IconCorner),
                    )
                } else {
                    Modifier
                },
            ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = fg,
            modifier = Modifier.size(SettingsSpacing.IconGlyph),
        )
    }
}

@Composable
fun SettingsNavigationRow(
    title: String,
    subtitle: String? = null,
    value: String? = null,
    icon: ImageVector? = null,
    iconColor: Color = SettingsColors.Blue,
    capabilityState: CapabilityState? = null,
    destructive: Boolean = false,
    neutralIcon: Boolean = false,
    onClick: () -> Unit,
) {
    val ext = LocalSettingsExtendedColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = SettingsSpacing.RowMinHeight)
            .clickable(onClick = onClick)
            .padding(
                horizontal = SettingsSpacing.RowHorizontal,
                vertical = if (subtitle.isNullOrBlank()) 9.dp else SettingsSpacing.RowVertical,
            ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) {
            SettingsIconBadge(
                icon = icon,
                backgroundColor = if (destructive) SettingsColors.Red else iconColor,
                neutral = neutralIcon && !destructive,
            )
            Spacer(modifier = Modifier.width(SettingsSpacing.IconToText))
        }
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                color = if (destructive) SettingsColors.Red else MaterialTheme.colorScheme.onSurface,
                maxLines = if (subtitle.isNullOrBlank()) 1 else 2,
                overflow = TextOverflow.Ellipsis,
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = ext.secondaryLabel,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        if (capabilityState != null && capabilityState != CapabilityState.AVAILABLE) {
            Spacer(modifier = Modifier.width(8.dp))
            CapabilityPill(capabilityState)
        } else if (!value.isNullOrBlank()) {
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontSize = 15.5.sp,
                    fontFeatureSettings = "tnum",
                ),
                color = ext.secondaryLabel,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.End,
                modifier = Modifier.widthIn(max = 136.dp),
            )
        }
        Spacer(modifier = Modifier.width(4.dp))
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = ext.tertiaryLabel,
            modifier = Modifier.size(18.dp),
        )
    }
}

@Composable
fun SettingsInfoRow(
    label: String,
    value: String,
    subtitle: String? = null,
    icon: ImageVector? = null,
    iconColor: Color = SettingsColors.Slate,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    monospacedValue: Boolean = false,
) {
    val ext = LocalSettingsExtendedColors.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 44.dp)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(
                horizontal = SettingsSpacing.RowHorizontal,
                vertical = if (subtitle.isNullOrBlank()) 10.dp else 11.dp,
            ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) {
            SettingsIconBadge(icon = icon, backgroundColor = iconColor)
            Spacer(modifier = Modifier.width(SettingsSpacing.IconToText))
        }
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = ext.secondaryLabel,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.bodyLarge.copy(
                fontSize = if (monospacedValue) 13.sp else 15.5.sp,
                fontFamily = if (monospacedValue) FontFamily.Monospace else FontFamily.Default,
                fontFeatureSettings = "tnum",
            ),
            color = ext.secondaryLabel,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.End,
            modifier = Modifier.widthIn(max = 200.dp),
        )
    }
}

@Composable
fun SettingsSelectionRow(
    title: String,
    subtitle: String? = null,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val ext = LocalSettingsExtendedColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 44.dp)
            .clickable(onClick = onClick)
            .padding(
                horizontal = SettingsSpacing.RowHorizontal,
                vertical = if (subtitle.isNullOrBlank()) 10.dp else 11.dp,
            ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = ext.secondaryLabel,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        Spacer(modifier = Modifier.width(12.dp))
        AnimatedVisibility(
            visible = selected,
            enter = fadeIn(tween(140)),
            exit = fadeOut(tween(100)),
        ) {
            Icon(
                imageVector = Icons.Rounded.Check,
                contentDescription = "Selected",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

@Composable
fun SettingsSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    enabled: Boolean = true,
    modifier: Modifier = Modifier,
) {
    val ext = LocalSettingsExtendedColors.current
    val trackColor by animateColorAsState(
        targetValue = when {
            checked && enabled -> ext.switchOnTrack
            checked && !enabled -> ext.switchOnTrack.copy(alpha = 0.45f)
            else -> ext.switchOffTrack
        },
        animationSpec = tween(durationMillis = 180),
        label = "switchTrack",
    )
    val thumbOffset by animateDpAsState(
        targetValue = if (checked) 22.dp else 2.dp,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMedium,
        ),
        label = "switchThumb",
    )
    val interactionSource = remember { MutableInteractionSource() }

    Box(
        modifier = modifier
            .size(width = 51.dp, height = 31.dp)
            .clip(RoundedCornerShape(SettingsRadii.Pill))
            .background(trackColor)
            .toggleable(
                value = checked,
                enabled = enabled,
                role = Role.Switch,
                interactionSource = interactionSource,
                indication = null,
                onValueChange = onCheckedChange,
            ),
        contentAlignment = Alignment.CenterStart,
    ) {
        Box(
            modifier = Modifier
                .offset(x = thumbOffset)
                .size(27.dp)
                .shadow(
                    elevation = if (enabled) 2.dp else 0.dp,
                    shape = CircleShape,
                    clip = false,
                )
                .clip(CircleShape)
                .background(if (enabled) Color.White else Color.White.copy(alpha = 0.72f)),
        )
    }
}

@Composable
fun SettingsToggleRow(
    title: String,
    subtitle: String? = null,
    checked: Boolean,
    enabled: Boolean = true,
    icon: ImageVector? = null,
    iconColor: Color = SettingsColors.SwitchGreen,
    onCheckedChange: (Boolean) -> Unit,
) {
    val ext = LocalSettingsExtendedColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = SettingsSpacing.RowMinHeight)
            .clickable(enabled = enabled) { onCheckedChange(!checked) }
            .padding(
                horizontal = SettingsSpacing.RowHorizontal,
                vertical = if (subtitle.isNullOrBlank()) 8.dp else 10.dp,
            ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) {
            SettingsIconBadge(icon = icon, backgroundColor = iconColor)
            Spacer(modifier = Modifier.width(SettingsSpacing.IconToText))
        }
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                color = if (enabled) {
                    MaterialTheme.colorScheme.onSurface
                } else {
                    ext.secondaryLabel
                },
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = ext.secondaryLabel,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        Spacer(modifier = Modifier.width(12.dp))
        SettingsSwitch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            enabled = enabled,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsSliderRow(
    title: String,
    valueLabel: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    enabled: Boolean = true,
    onValueChange: (Float) -> Unit,
    onValueChangeFinished: (() -> Unit)? = null,
) {
    val ext = LocalSettingsExtendedColors.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = SettingsSpacing.RowHorizontal, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                color = if (enabled) MaterialTheme.colorScheme.onSurface else ext.secondaryLabel,
            )
            Text(
                text = valueLabel,
                style = MaterialTheme.typography.bodyMedium.copy(fontFeatureSettings = "tnum"),
                color = ext.secondaryLabel,
            )
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            onValueChangeFinished = onValueChangeFinished,
            valueRange = valueRange,
            enabled = enabled,
            colors = SliderDefaults.colors(
                thumbColor = Color.White,
                activeTrackColor = MaterialTheme.colorScheme.primary,
                inactiveTrackColor = ext.switchOffTrack,
            ),
            thumb = {
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .shadow(2.dp, CircleShape, clip = false)
                        .clip(CircleShape)
                        .background(Color.White)
                        .border(0.5.dp, ext.cardBorder, CircleShape),
                )
            },
            track = { sliderState ->
                SliderDefaults.Track(
                    sliderState = sliderState,
                    modifier = Modifier.height(4.dp),
                    drawStopIndicator = null,
                    thumbTrackGapSize = 0.dp,
                )
            },
        )
    }
}

@Composable
fun SettingsSegmentedControl(
    options: List<String>,
    selectedIndex: Int,
    onSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val ext = LocalSettingsExtendedColors.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(34.dp)
            .clip(RoundedCornerShape(9.dp))
            .background(if (ext.isDark) Color(0xFF1C1C1E) else Color(0xFFE3E3E8))
            .padding(2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        options.forEachIndexed { index, label ->
            val selected = index == selectedIndex
            val bg by animateColorAsState(
                targetValue = if (selected) {
                    if (ext.isDark) Color(0xFF636366) else Color.White
                } else {
                    Color.Transparent
                },
                animationSpec = tween(150),
                label = "segmentBg",
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .then(
                        if (selected) {
                            Modifier.shadow(1.dp, RoundedCornerShape(7.dp), clip = false)
                        } else {
                            Modifier
                        },
                    )
                    .clip(RoundedCornerShape(7.dp))
                    .background(bg)
                    .clickable { onSelected(index) },
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                        fontSize = 13.5.sp,
                    ),
                    color = if (selected) MaterialTheme.colorScheme.onSurface else ext.secondaryLabel,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
fun SettingsPillChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val ext = LocalSettingsExtendedColors.current
    val bg by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.primary else ext.neutralIconBg,
        animationSpec = tween(150),
        label = "chipBg",
    )
    val fg by animateColorAsState(
        targetValue = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
        animationSpec = tween(150),
        label = "chipFg",
    )
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(SettingsRadii.Pill))
            .background(bg)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                fontFeatureSettings = "tnum",
            ),
            color = fg,
        )
    }
}

@Composable
fun SettingsProgressBar(
    progress: Float,
    color: Color = SettingsColors.Blue,
    modifier: Modifier = Modifier,
) {
    val ext = LocalSettingsExtendedColors.current
    val clamped = progress.coerceIn(0f, 1f)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(8.dp)
            .clip(RoundedCornerShape(SettingsRadii.Pill))
            .background(ext.switchOffTrack),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(clamped)
                .fillMaxHeight()
                .clip(RoundedCornerShape(SettingsRadii.Pill))
                .background(color),
        )
    }
}

@Composable
fun SettingsPrimaryButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(50.dp)
            .clip(RoundedCornerShape(SettingsRadii.Button))
            .clickable(enabled = enabled, onClick = onClick),
        shape = RoundedCornerShape(SettingsRadii.Button),
        color = if (enabled) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
        },
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = Color.White,
            )
        }
    }
}

@Composable
fun SettingsSecondaryButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    destructive: Boolean = false,
) {
    val ext = LocalSettingsExtendedColors.current
    val textColor = when {
        destructive -> SettingsColors.Red
        else -> MaterialTheme.colorScheme.primary
    }
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(RoundedCornerShape(SettingsRadii.Button))
            .clickable(enabled = enabled, onClick = onClick),
        shape = RoundedCornerShape(SettingsRadii.Button),
        color = ext.cardSurface,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Normal),
                color = if (enabled) textColor else ext.secondaryLabel,
            )
        }
    }
}

@Composable
fun SettingsTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    singleLine: Boolean = true,
) {
    val ext = LocalSettingsExtendedColors.current
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = ext.secondaryLabel,
            modifier = Modifier.padding(start = 2.dp),
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(if (ext.isDark) Color(0xFF2C2C2E) else Color(0xFFF2F2F7))
                .padding(horizontal = 12.dp, vertical = 10.dp),
        ) {
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = singleLine,
                textStyle = MaterialTheme.typography.bodyLarge.copy(
                    color = MaterialTheme.colorScheme.onSurface,
                ),
                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
fun CapabilityPill(state: CapabilityState) {
    val ext = LocalSettingsExtendedColors.current
    val (label, bg, fg) = when (state) {
        CapabilityState.AVAILABLE -> Triple("Ready", ext.successContainer, ext.successContent)
        CapabilityState.PERMISSION_REQUIRED -> Triple("Permission", ext.warningContainer, ext.warningContent)
        CapabilityState.PRIVILEGED_REQUIRED -> Triple("System", ext.warningContainer, ext.warningContent)
        CapabilityState.UNSUPPORTED -> Triple("Unsupported", ext.neutralIconBg, ext.secondaryLabel)
        CapabilityState.UNAVAILABLE -> Triple("Unavailable", ext.neutralIconBg, ext.secondaryLabel)
    }
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(SettingsRadii.Pill))
            .background(bg)
            .padding(horizontal = 9.dp, vertical = 3.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = fg,
        )
    }
}

@Composable
fun CapabilityBanner(
    status: CapabilityStatus,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
) {
    if (status.state == CapabilityState.AVAILABLE) return
    val ext = LocalSettingsExtendedColors.current
    val isWarning = status.state == CapabilityState.PERMISSION_REQUIRED ||
        status.state == CapabilityState.PRIVILEGED_REQUIRED
    val icon = when (status.state) {
        CapabilityState.PERMISSION_REQUIRED -> Icons.Rounded.WarningAmber
        CapabilityState.PRIVILEGED_REQUIRED -> Icons.Rounded.Lock
        else -> Icons.Rounded.Info
    }
    val accentColor = if (isWarning) SettingsColors.Orange else SettingsColors.Slate
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(SettingsRadii.Card),
        color = if (isWarning) ext.warningContainer else ext.cardSurface,
        border = if (isWarning) BorderStroke(SettingsSpacing.Hairline, ext.warningBorder) else null,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SettingsIconBadge(icon = icon, backgroundColor = accentColor)
            Spacer(modifier = Modifier.width(12.dp))
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = status.descriptor.title,
                    style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.sp),
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = status.reason,
                    style = MaterialTheme.typography.bodyMedium,
                    color = ext.secondaryLabel,
                )
            }
            if (onAction != null) {
                Spacer(modifier = Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(SettingsRadii.Pill))
                        .background(accentColor.copy(alpha = if (ext.isDark) 0.24f else 0.14f))
                        .clickable(onClick = onAction)
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                ) {
                    Text(
                        text = actionLabel ?: status.actionHint ?: "Resolve",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = if (isWarning) ext.warningContent else MaterialTheme.colorScheme.onSurface,
                    )
                }
            }
        }
    }
}

@Composable
fun SettingsSearchBar(
    query: String,
    placeholder: String = "Search settings",
    onQueryChange: (String) -> Unit,
    onClick: (() -> Unit)? = null,
    readOnly: Boolean = false,
    onCancel: (() -> Unit)? = null,
) {
    val ext = LocalSettingsExtendedColors.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Surface(
            modifier = Modifier
                .weight(1f)
                .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
            shape = RoundedCornerShape(SettingsRadii.Search),
            color = ext.searchBackground,
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = "Search",
                    tint = ext.secondaryLabel,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Box(modifier = Modifier.weight(1f)) {
                    if (query.isEmpty()) {
                        Text(
                            text = placeholder,
                            style = MaterialTheme.typography.bodyLarge.copy(fontSize = 15.5.sp),
                            color = ext.secondaryLabel,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    if (!readOnly) {
                        BasicTextField(
                            value = query,
                            onValueChange = onQueryChange,
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyLarge.copy(
                                fontSize = 15.5.sp,
                                color = MaterialTheme.colorScheme.onSurface,
                            ),
                            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("settings_search_input"),
                        )
                    }
                }
                if (query.isNotEmpty() && !readOnly) {
                    Icon(
                        imageVector = Icons.Rounded.Cancel,
                        contentDescription = "Clear search",
                        tint = ext.tertiaryLabel,
                        modifier = Modifier
                            .size(18.dp)
                            .clickable { onQueryChange("") },
                    )
                }
            }
        }

        if (onCancel != null) {
            Text(
                text = "Cancel",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onCancel)
                    .padding(horizontal = 4.dp, vertical = 6.dp),
            )
        }
    }
}

@Composable
fun LoadingStateCard(message: String = "Loading system state...") {
    val ext = LocalSettingsExtendedColors.current
    SettingsGroupedCard {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            CircularProgressIndicator(
                modifier = Modifier.size(18.dp),
                strokeWidth = 2.dp,
                color = ext.secondaryLabel,
            )
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = ext.secondaryLabel,
            )
        }
    }
}

@Composable
fun EmptyStateCard(title: String, message: String) {
    val ext = LocalSettingsExtendedColors.current
    SettingsGroupedCard {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 22.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
            )
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = ext.secondaryLabel,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
fun ErrorStateCard(
    message: String,
    onRetry: (() -> Unit)? = null,
) {
    SettingsGroupedCard {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SettingsIconBadge(
                icon = Icons.Rounded.ErrorOutline,
                backgroundColor = SettingsColors.Red,
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.weight(1f),
            )
            if (onRetry != null) {
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Retry",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(onClick = onRetry)
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                )
            }
        }
    }
}

@Composable
fun SettingsConfirmationDialog(
    title: String,
    message: String,
    confirmLabel: String = "Confirm",
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    val ext = LocalSettingsExtendedColors.current
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(SettingsRadii.Dialog),
            color = ext.cardSurface,
            border = BorderStroke(SettingsSpacing.Hairline, ext.hairlineDivider),
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 22.dp, vertical = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center,
                    )
                    Text(
                        text = message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = ext.secondaryLabel,
                        textAlign = TextAlign.Center,
                    )
                }
                HorizontalDivider(thickness = SettingsSpacing.Hairline, color = ext.hairlineDivider)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clickable(onClick = onDismiss),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "Cancel",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                    Box(
                        modifier = Modifier
                            .width(SettingsSpacing.Hairline)
                            .fillMaxHeight()
                            .background(ext.hairlineDivider),
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clickable(onClick = onConfirm),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = confirmLabel,
                            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
            }
        }
    }
}
