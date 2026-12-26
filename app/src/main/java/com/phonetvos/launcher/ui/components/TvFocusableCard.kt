package com.phonetvos.launcher.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.phonetvos.launcher.ui.theme.TvPalette

/**
 * Core 10-foot TV focusable card. Responds to D-pad focus, Enter/DPAD_CENTER, USB keyboard,
 * air mouse clicks, and touch with smooth spring scaling and an illuminated focus ring.
 */
@Composable
fun TvFocusableCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(18.dp),
    containerColor: Color = TvPalette.SurfaceGlass,
    focusedContainerColor: Color = TvPalette.SurfaceElevated,
    focusedScale: Float = 1.055f,
    focusRequester: FocusRequester? = null,
    onFocused: (() -> Unit)? = null,
    content: @Composable BoxScope.(isFocused: Boolean) -> Unit
) {
    var isFocused by remember { mutableStateOf(false) }
    val interactionSource = remember { MutableInteractionSource() }

    val scale by animateFloatAsState(
        targetValue = if (isFocused) focusedScale else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "tvCardScale"
    )
    val borderWidth: Dp by animateDpAsState(
        targetValue = if (isFocused) 2.5.dp else 1.dp,
        label = "tvCardBorder"
    )
    val borderColor by animateColorAsState(
        targetValue = if (isFocused) TvPalette.FocusRing else TvPalette.SurfaceBorder,
        label = "tvCardBorderColor"
    )
    val bgColor by animateColorAsState(
        targetValue = if (isFocused) focusedContainerColor else containerColor,
        label = "tvCardBg"
    )

    val requesterMod = if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier

    Box(
        modifier = modifier
            .zIndex(if (isFocused) 1f else 0f)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                shadowElevation = if (isFocused) 24f else 4f
                this.shape = shape
                clip = false
            }
            .then(requesterMod)
            .clip(shape)
            .background(bgColor, shape)
            .border(BorderStroke(borderWidth, borderColor), shape)
            .onFocusChanged { state ->
                isFocused = state.isFocused
                if (state.isFocused) onFocused?.invoke()
            }
            .onKeyEvent { event ->
                if (event.type == KeyEventType.KeyUp &&
                    (event.key == Key.Enter ||
                        event.key == Key.DirectionCenter ||
                        event.key == Key.NumPadEnter ||
                        event.key == Key.Spacebar)
                ) {
                    onClick()
                    true
                } else {
                    false
                }
            }
            .focusable(interactionSource = interactionSource)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
    ) {
        content(isFocused)
    }
}

/**
 * Compact focusable pill button for TV top navigation bar and media controls.
 */
@Composable
fun TvNavPill(
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    focusRequester: FocusRequester? = null,
    content: @Composable BoxScope.(isFocused: Boolean) -> Unit
) {
    var isFocused by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (isFocused) 1.07f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "navPillScale"
    )
    val bgColor by animateColorAsState(
        targetValue = when {
            isFocused -> Color(0xFFFFFFFF)
            selected -> Color(0x33FFFFFF)
            else -> Color.Transparent
        },
        label = "navPillBg"
    )
    val shape = RoundedCornerShape(999.dp)
    val requesterMod = if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier

    Box(
        modifier = modifier
            .scale(scale)
            .then(requesterMod)
            .clip(shape)
            .background(bgColor, shape)
            .border(
                width = if (isFocused) 1.5.dp else 1.dp,
                color = when {
                    isFocused -> Color.White
                    selected -> Color(0x44FFFFFF)
                    else -> Color.Transparent
                },
                shape = shape
            )
            .onFocusChanged { isFocused = it.isFocused }
            .onKeyEvent { event ->
                if (event.type == KeyEventType.KeyUp &&
                    (event.key == Key.Enter || event.key == Key.DirectionCenter || event.key == Key.Spacebar)
                ) {
                    onClick()
                    true
                } else {
                    false
                }
            }
            .focusable()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            )
    ) {
        content(isFocused)
    }
}
