package com.tajapp.nativeapp.core

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.composed
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

/** Logo "T" with the cyan dot, drawn natively (no image needed). */
@Composable
fun TajLogo(size: Dp, modifier: Modifier = Modifier) {
    val white = Brush.verticalGradient(listOf(Color.White, Color(0xFFCFE3F5)))
    Box(modifier.size(size)) {
        Box(
            Modifier.offset(size * 0.1f, size * 0.06f).size(size * 0.8f, size * 0.24f)
                .clip(RoundedCornerShape(size * 0.09f)).background(white)
        )
        Box(
            Modifier.offset(size * 0.38f, size * 0.2f).size(size * 0.24f, size * 0.68f)
                .clip(RoundedCornerShape(size * 0.09f)).background(white)
        )
        Box(
            Modifier.offset(size * 0.84f, 0.dp).size(size * 0.16f)
                .clip(CircleShape).background(Color(0xFF19D6C5))
        )
    }
}

fun Modifier.tajClickable(onClick: () -> Unit): Modifier = composed2(onClick)

private fun Modifier.composed2(onClick: () -> Unit): Modifier =
    composed {
        val source = remember { MutableInteractionSource() }
        val pressed by source.collectIsPressedAsState()
        val scale by animateFloatAsState(if (pressed) 0.95f else 1f, tween(120), label = "press")
        this.graphicsLayer { scaleX = scale; scaleY = scale }
            .clickable(interactionSource = source, indication = null, onClick = onClick)
    }

/** Shows [content] with a fade+slide after a staggered delay. */
@Composable
fun Staggered(index: Int, content: @Composable () -> Unit) {
    var shown by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { delay(index * 70L); shown = true }
    AnimatedVisibility(
        visible = shown,
        enter = fadeIn(tween(420)) + slideInVertically(tween(420)) { it / 5 }
    ) { content() }
}

@Composable
fun TajButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true, loading: Boolean = false) {
    val c = LocalTaj.current
    Button(
        onClick = onClick,
        enabled = enabled && !loading,
        modifier = modifier.fillMaxWidth().height(54.dp),
        shape = RoundedCornerShape(18.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = c.accent, contentColor = c.onAccent,
            disabledContainerColor = c.accent.copy(alpha = 0.35f), disabledContentColor = c.onAccent.copy(alpha = 0.7f)
        )
    ) {
        if (loading) CircularProgressIndicator(Modifier.size(22.dp), color = c.onAccent, strokeWidth = 2.5.dp)
        else Text(text, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
    }
}

@Composable
fun TajChip(label: String, selected: Boolean, onClick: () -> Unit) {
    val c = LocalTaj.current
    val bg by animateColorAsState(if (selected) c.accent else c.card, tween(220), label = "chipBg")
    val fg by animateColorAsState(if (selected) c.onAccent else c.text, tween(220), label = "chipFg")
    Box(
        Modifier.height(40.dp).clip(RoundedCornerShape(14.dp)).background(bg)
            .border(BorderStroke(1.dp, if (selected) Color.Transparent else c.border), RoundedCornerShape(14.dp))
            .tajClickable(onClick).padding(horizontal = 14.dp),
        contentAlignment = Alignment.Center
    ) { Text(label, color = fg, fontSize = 13.sp, fontWeight = FontWeight.Bold) }
}

@Composable
fun TajField(
    value: String, onChange: (String) -> Unit, label: String, modifier: Modifier = Modifier,
    keyboardType: KeyboardType = KeyboardType.Text, singleLine: Boolean = true
) {
    val c = LocalTaj.current
    OutlinedTextField(
        value = value, onValueChange = onChange, label = { Text(label) },
        singleLine = singleLine, modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = c.text, unfocusedTextColor = c.text,
            focusedBorderColor = c.accent, unfocusedBorderColor = c.border,
            cursorColor = c.accent, focusedLabelColor = c.accentText, unfocusedLabelColor = c.sub,
            focusedContainerColor = c.card, unfocusedContainerColor = c.card
        )
    )
}

/** Six-digit code input drawn as six boxes, backed by one real text field. */
@Composable
fun OtpInput(value: String, onChange: (String) -> Unit, modifier: Modifier = Modifier) {
    val c = LocalTaj.current
    val focus = remember { FocusRequester() }
    LaunchedEffect(Unit) { runCatching { focus.requestFocus() } }
    BasicTextField(
        value = value,
        onValueChange = { if (it.length <= 6 && it.all(Char::isDigit)) onChange(it) },
        modifier = modifier.fillMaxWidth().focusRequester(focus),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
        textStyle = TextStyle(color = Color.Transparent),
        cursorBrush = SolidColor(Color.Transparent),
        decorationBox = { inner ->
            Box {
                Box(Modifier.size(1.dp).alpha(0f)) { inner() }
                Row(Modifier.fillMaxWidth().clickable { focus.requestFocus() }, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    repeat(6) { i ->
                        val active = i == value.length
                        val border by animateColorAsState(if (active) c.accent else c.border, tween(150), label = "otp")
                        Box(
                            Modifier.weight(1f).height(58.dp).clip(RoundedCornerShape(16.dp)).background(c.accentSoft)
                                .border(BorderStroke(if (active) 2.dp else 1.dp, border), RoundedCornerShape(16.dp)),
                            contentAlignment = Alignment.Center
                        ) { Text(value.getOrNull(i)?.toString() ?: "", color = c.text, fontSize = 22.sp, fontWeight = FontWeight.Bold) }
                    }
                }
            }
        }
    )
}

@Composable
fun BackBar(title: String, subtitle: String? = null, onBack: () -> Unit) {
    val c = LocalTaj.current
    Row(Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 20.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
        IconButton(
            onClick = onBack,
            modifier = Modifier.size(44.dp).clip(RoundedCornerShape(16.dp)).background(c.card).border(BorderStroke(1.dp, c.border), RoundedCornerShape(16.dp))
        ) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Назад", tint = c.text) }
        Spacer(Modifier.width(12.dp))
        Column {
            Text(title, color = c.text, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp)
            if (subtitle != null) Text(subtitle, color = c.accentText, fontSize = 13.sp, fontWeight = FontWeight.Bold)
        }
    }
}

/** Honest placeholder for sections that are not built yet. */
@Composable
fun SoonScreen(title: String, onBack: () -> Unit) {
    val c = LocalTaj.current
    Column(Modifier.fillMaxSize().background(c.bg)) {
        BackBar(title, null, onBack)
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(32.dp)) {
                Text("Раздел в разработке", color = c.text, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.Center)
                Spacer(Modifier.height(8.dp))
                Text("Здесь пока нет данных. Раздел откроется, когда будет готов.", color = c.sub, fontSize = 14.sp, textAlign = TextAlign.Center)
            }
        }
    }
}
