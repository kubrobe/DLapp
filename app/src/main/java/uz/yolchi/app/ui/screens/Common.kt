package uz.yolchi.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import uz.yolchi.app.i18n.S
import uz.yolchi.app.i18n.t
import uz.yolchi.app.ui.components.ButtonKind
import uz.yolchi.app.ui.components.Glass
import uz.yolchi.app.ui.components.GlassButton
import uz.yolchi.app.ui.components.SageBar
import uz.yolchi.app.ui.theme.Palette
import uz.yolchi.app.ui.theme.Type
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExamDatePicker(initial: Long?, onDismiss: () -> Unit, onPick: (Long) -> Unit) {
    val today = LocalDate.now().toEpochDay()
    val state = rememberDatePickerState(
        initialSelectedDateMillis = initial?.let { LocalDate.ofEpochDay(it).atStartOfDay().toInstant(ZoneOffset.UTC).toEpochMilli() },
        selectableDates = object : SelectableDates {
            override fun isSelectableDate(utcTimeMillis: Long): Boolean =
                Instant.ofEpochMilli(utcTimeMillis).atZone(ZoneOffset.UTC).toLocalDate().toEpochDay() >= today
        },
    )
    val colors = DatePickerDefaults.colors(
        containerColor = Color(0xFF111111),
        titleContentColor = Palette.Secondary,
        headlineContentColor = Palette.Cream,
        weekdayContentColor = Palette.Muted,
        dayContentColor = Palette.Secondary,
        selectedDayContainerColor = Palette.Sage,
        selectedDayContentColor = Palette.OnSage,
        todayContentColor = Palette.Cream,
        todayDateBorderColor = Palette.Muted,
    )
    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = {
                state.selectedDateMillis?.let { onPick(Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate().toEpochDay()) } ?: onDismiss()
            }) { Text("OK", style = Type.bodyMedium.copy(color = Palette.Sage)) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(S.cancel.t(), style = Type.bodyMedium.copy(color = Palette.Secondary)) } },
        colors = colors,
    ) { DatePicker(state = state, colors = colors) }
}

@Composable
fun SectionTitle(text: String, modifier: Modifier = Modifier, trailing: String? = null) {
    Row(modifier.fillMaxWidth().padding(top = 8.dp, bottom = 12.dp), verticalAlignment = Alignment.Bottom) {
        Text(text, style = Type.h3, modifier = Modifier.weight(1f))
        if (trailing != null) Text(trailing, style = Type.label)
    }
}

/** Glass stat card: small label, mono number, optional thin sage bar. */
@Composable
fun StatCard(label: String, value: String, modifier: Modifier = Modifier, progress: Float? = null, sub: String? = null) {
    Glass(modifier) {
        Text(label, style = Type.label)
        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.Bottom) {
            Text(value, style = Type.number.copy(fontSize = Type.number.fontSize * 1.2f))
            if (sub != null) {
                Spacer(Modifier.width(4.dp))
                Text(sub, style = Type.small, modifier = Modifier.padding(bottom = 2.dp))
            }
        }
        if (progress != null) {
            Spacer(Modifier.height(10.dp))
            SageBar(progress, height = 4.dp)
        }
    }
}

/** Glass bottom sheet with a handle and centred title, used instead of centred dialogs. */
@Composable
fun GlassSheet(visible: Boolean, onDismiss: () -> Unit, content: @Composable () -> Unit) {
    Box(Modifier.fillMaxSize()) {
        AnimatedVisibility(visible, enter = fadeIn(), exit = fadeOut()) {
            Box(
                Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.6f))
                    .clickable(remember { MutableInteractionSource() }, indication = null, onClick = onDismiss)
            )
        }
        AnimatedVisibility(
            visible,
            modifier = Modifier.align(Alignment.BottomCenter),
            enter = slideInVertically { it } + fadeIn(),
            exit = slideOutVertically { it } + fadeOut(),
        ) {
            val shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
            Column(
                Modifier.fillMaxWidth().clip(shape).background(Color(0xFF121212)).border(1.dp, Palette.Hairline, shape)
                    .clickable(remember { MutableInteractionSource() }, indication = null) {}
                    .navigationBarsPadding().padding(horizontal = 24.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(Modifier.width(36.dp).height(4.dp).clip(RoundedCornerShape(50)).background(Palette.Muted))
                Spacer(Modifier.height(20.dp))
                content()
                Spacer(Modifier.height(12.dp))
            }
        }
    }
}

@Composable
fun ConfirmSheet(visible: Boolean, title: String, body: String, confirm: String, onConfirm: () -> Unit, onDismiss: () -> Unit) {
    GlassSheet(visible, onDismiss) {
        Text(title, style = Type.h3, textAlign = TextAlign.Center)
        Spacer(Modifier.height(8.dp))
        Text(body, style = Type.small, textAlign = TextAlign.Center)
        Spacer(Modifier.height(24.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            GlassButton(S.stay.t(), Modifier.weight(1f), ButtonKind.Secondary, onClick = onDismiss)
            GlassButton(confirm, Modifier.weight(1f), ButtonKind.Primary, onClick = onConfirm)
        }
    }
}

