package com.example.chronomate.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.chronomate.R
import com.example.chronomate.model.ChronoData
import com.example.chronomate.model.ConnectionState
import com.example.chronomate.model.Shot
import com.example.chronomate.ui.theme.Warn
import com.example.chronomate.ui.theme.WarnLight

/** Top bar shared by all Dr. Baysinger apps: name on the left, language flag and About on the right. */
@Composable
fun AppTopBar(bulgarian: Boolean, onToggleLanguage: () -> Unit) {
    var about by remember { mutableStateOf(false) }
    if (about) AboutDialog { about = false }
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = stringResource(R.string.app_name),
            color = MaterialTheme.colorScheme.primary,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            LanguageFlag(bulgarian = bulgarian, onClick = onToggleLanguage)
            Text(
                text = stringResource(R.string.drawer_credit),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 11.sp,
                maxLines = 1,
                modifier = Modifier
                    .clickable { about = true }
                    .padding(start = 8.dp, top = 14.dp, bottom = 14.dp)
            )
        }
    }
}

private const val ABOUT_EN = "Donate to Dr. Baysinger. He promises to spend it on hookers and beer."
private const val ABOUT_BG = "Дарете на Dr. Baysinger. Той обещава да ги изхарчи за курви и бело."
private const val REVOLUT = "revolut.me/georgi09qc"
private val BTC = listOf(
    "bc1qr84akpfry7sjs6759wwq722fyert9apcarpst6",
    "bc1p6hp5q20u9t9upsjt7425wgqdrs0cr8wnnlf9atu24z92pzsnq85q62uc8e",
)

@Composable
private fun AboutDialog(onClose: () -> Unit) {
    val context = LocalContext.current
    val accent = MaterialTheme.colorScheme.primary
    AlertDialog(
        onDismissRequest = onClose,
        confirmButton = {
            TextButton(onClick = onClose) { Text("OK", color = accent) }
        },
        title = { Text("About", fontWeight = FontWeight.Bold) },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                Text(ABOUT_EN)
                Text(ABOUT_BG, modifier = Modifier.padding(top = 12.dp))
                Text("Revolut", fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 20.dp))
                CopyLine(REVOLUT, context, accent)
                Text("BTC address", fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 16.dp))
                BTC.forEach { CopyLine(it, context, accent) }
            }
        },
    )
}

@Composable
private fun CopyLine(value: String, context: Context, accent: Color) {
    Text(
        value,
        color = accent,
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                clipboard.setPrimaryClip(ClipData.newPlainText("address", value))
                Toast.makeText(context, "Copied", Toast.LENGTH_SHORT).show()
            }
            .padding(vertical = 6.dp),
    )
}

@Composable
fun connectionColor(state: ConnectionState): Color {
    val isLight = MaterialTheme.colorScheme.surface.red > 0.9f
    return when (state) {
        ConnectionState.CONNECTED -> MaterialTheme.colorScheme.primary
        ConnectionState.CONNECTING, ConnectionState.LINKED -> if (isLight) WarnLight else Warn
        ConnectionState.DISCONNECTED, ConnectionState.FAILED -> MaterialTheme.colorScheme.error
    }
}

/** One full-width row on the main page. */
@Composable
fun MenuButton(
    icon: ImageVector,
    label: String,
    iconColor: Color,
    textColor: Color,
    borderColor: Color,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        enabled = enabled,
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, borderColor),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.heightIn(min = 60.dp).padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = iconColor, modifier = Modifier.size(24.dp))
            Spacer(modifier = Modifier.width(16.dp))
            Text(text = label, color = textColor, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

/** Connect button on the main page; it also shows the state of the link. */
@Composable
fun ConnectButton(state: ConnectionState, error: String?, onClick: () -> Unit) {
    val stateColor = connectionColor(state)
    Column(modifier = Modifier.fillMaxWidth()) {
        MenuButton(
            icon = Icons.Default.Wifi,
            label = stringResource(state.badgeResId),
            iconColor = stateColor,
            textColor = stateColor,
            borderColor = stateColor.copy(alpha = 0.6f),
            // Reconnecting only makes sense when we are not already live and no
            // attempt is currently running.
            enabled = state != ConnectionState.CONNECTED && state != ConnectionState.CONNECTING,
            onClick = onClick
        )
        if (error != null) {
            Text(
                text = error,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}

@Composable
fun StatItem(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = label, 
            style = MaterialTheme.typography.labelSmall, 
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            lineHeight = 12.sp
        )
        Text(
            text = value, 
            style = MaterialTheme.typography.titleMedium, 
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun ShotChart(shots: List<Shot>, modifier: Modifier = Modifier) {
    if (shots.isEmpty()) return
    
    var selectedIndex by remember { mutableStateOf<Int?>(null) }
    val velocities = shots.map { it.velocity }
    val avgVel = velocities.average().toFloat()
    val minVel = velocities.minOrNull() ?: 0f
    val maxVel = velocities.maxOrNull() ?: 0f
    val range = (maxVel - minVel).coerceAtLeast(1f)
    
    val padding = range * 0.3f
    val displayMin = (minVel - padding).coerceAtLeast(0f)
    val displayMax = maxVel + padding
    val displayRange = (displayMax - displayMin).coerceAtLeast(0.1f)
    
    val primaryColor = MaterialTheme.colorScheme.onSurface
    val unitMs = stringResource(R.string.unit_ms)
    val unitG = stringResource(R.string.unit_g)
    val shotAxis = stringResource(R.string.chart_shot_axis)
    val onSurfaceVariant = MaterialTheme.colorScheme.onSurfaceVariant
    val trendColor = MaterialTheme.colorScheme.primary

    Box(modifier = modifier.padding(start = 40.dp, bottom = 20.dp, top = 10.dp, end = 10.dp)) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(shots) {
                    detectTapGestures { offset ->
                        val xStep = if (shots.size > 1) size.width.toFloat() / (shots.size - 1) else 0f
                        val index = if (xStep > 0f) (offset.x / xStep).toInt().coerceIn(0, shots.size - 1) else 0
                        selectedIndex = index
                    }
                }
        ) {
            val xStep = if (shots.size > 1) size.width.toFloat() / (shots.size - 1) else 0f
            
            // Draw Axis Labels
            drawContext.canvas.nativeCanvas.drawText(
                unitMs,
                -35.dp.toPx(),
                -5.dp.toPx(),
                android.graphics.Paint().apply {
                    color = android.graphics.Color.GRAY
                    textSize = 10.sp.toPx()
                }
            )
            
            drawContext.canvas.nativeCanvas.drawText(
                "%.1f".format(displayMax),
                -35.dp.toPx(),
                10.dp.toPx(),
                android.graphics.Paint().apply {
                    color = android.graphics.Color.GRAY
                    textSize = 10.sp.toPx()
                }
            )
            
            drawContext.canvas.nativeCanvas.drawText(
                "%.1f".format(displayMin),
                -35.dp.toPx(),
                size.height,
                android.graphics.Paint().apply {
                    color = android.graphics.Color.GRAY
                    textSize = 10.sp.toPx()
                }
            )

            drawContext.canvas.nativeCanvas.drawText(
                shotAxis,
                size.width / 2,
                size.height + 18.dp.toPx(),
                android.graphics.Paint().apply {
                    color = android.graphics.Color.GRAY
                    textSize = 10.sp.toPx()
                    textAlign = android.graphics.Paint.Align.CENTER
                }
            )

            // Draw Average Line
            val normalizedAvgY = (avgVel - displayMin) / displayRange
            val avgY = size.height - (normalizedAvgY * size.height)
            drawLine(
                color = onSurfaceVariant.copy(alpha = 0.6f),
                start = Offset(0f, avgY),
                end = Offset(size.width, avgY),
                strokeWidth = 1.dp.toPx(),
                pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
            )

            val points = shots.mapIndexed { index, shot ->
                val x = index * xStep
                val normalizedY = (shot.velocity - displayMin) / displayRange
                val y = size.height - (normalizedY * size.height)
                Offset(x, y)
            }

            if (points.size > 1) {
                val path = Path().apply {
                    moveTo(points[0].x, points[0].y)
                    for (i in 1 until points.size) {
                        lineTo(points[i].x, points[i].y)
                    }
                }
                drawPath(
                    path = path,
                    color = trendColor,
                    style = Stroke(width = 2.dp.toPx())
                )
            }

            points.forEachIndexed { index, point ->
                drawCircle(
                    color = if (selectedIndex == index) primaryColor else trendColor,
                    radius = if (selectedIndex == index) 5.dp.toPx() else 3.dp.toPx(),
                    center = point
                )
            }

            selectedIndex?.let { idx ->
                val point = points.getOrNull(idx) ?: return@let
                drawLine(
                    color = onSurfaceVariant.copy(alpha = 0.3f),
                    start = Offset(point.x, 0f),
                    end = Offset(point.x, size.height),
                    strokeWidth = 1.dp.toPx()
                )
            }
        }

        selectedIndex?.let { idx ->
            val shot = shots.getOrNull(idx) ?: return@let
            Surface(
                color = MaterialTheme.colorScheme.surfaceColorAtElevation(8.dp),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(4.dp),
                tonalElevation = 8.dp,
                shadowElevation = 4.dp
            ) {
                Column(modifier = Modifier.padding(8.dp)) {
                    Text(
                        text = stringResource(R.string.chart_shot, idx + 1),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "%.1f $unitMs".format(shot.velocity),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "%.2f J (%.2f $unitG)".format(shot.energyJoules, shot.weightGrams),
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }
    }
}

@Composable
fun ShotRow(shot: Shot, index: Int) {
    val trendColor = MaterialTheme.colorScheme.primary

    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceVariant,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "#%02d".format(index),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "%.2f ${stringResource(R.string.unit_g)}".format(shot.weightGrams),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .background(trendColor, shape = CircleShape)
            )
            Spacer(modifier = Modifier.width(16.dp))
            Text(text = "%.2f J".format(shot.energyJoules), style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.weight(1f))
            Text(
                text = "%.1f ${stringResource(R.string.unit_ms)}".format(shot.velocity),
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun HeroSection(data: ChronoData) {
    val isLight = MaterialTheme.colorScheme.surface.red > 0.9f
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = if (isLight) MaterialTheme.colorScheme.surface else Color.Black),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            val contentColor = MaterialTheme.colorScheme.primary

            Text(
                text = stringResource(R.string.latest_shot),
                style = MaterialTheme.typography.labelMedium,
                color = contentColor.copy(alpha = 0.6f),
                letterSpacing = 1.sp
            )
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = "%.2f".format(data.shots.lastOrNull()?.velocity ?: 0f),
                    fontSize = 52.sp,
                    color = contentColor,
                    fontWeight = FontWeight.Black
                )
                Text(
                    text = " ${stringResource(R.string.unit_ms)}",
                    fontSize = 16.sp,
                    color = contentColor,
                    modifier = Modifier.padding(bottom = 12.dp),
                    fontWeight = FontWeight.Bold
                )
            }
            Text(
                text = "%.2f J".format(data.currentEnergy),
                fontSize = 24.sp,
                color = contentColor,
                fontWeight = FontWeight.Bold
            )
            if (data.selectedWeight > 0f) {
                Text(
                    text = "%.2f ${stringResource(R.string.unit_g)}".format(data.selectedWeight),
                    fontSize = 16.sp,
                    color = contentColor.copy(alpha = 0.8f),
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@Composable
fun StatsGrid(data: ChronoData) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(modifier = Modifier.fillMaxWidth()) {
                StatItem(stringResource(R.string.stat_average), "%.1f".format(data.averageVelocity), Modifier.weight(1f))
                StatItem(stringResource(R.string.stat_max), "%.1f".format(data.maxVelocity), Modifier.weight(1f))
                StatItem(stringResource(R.string.stat_min), "%.1f".format(data.minVelocity), Modifier.weight(1f))
            }
            HorizontalDivider(
                modifier = Modifier.padding(vertical = 8.dp),
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.1f)
            )
            Row(modifier = Modifier.fillMaxWidth()) {
                StatItem(stringResource(R.string.stat_es), "%.1f".format(data.extremeSpread), Modifier.weight(1f))
                StatItem(stringResource(R.string.stat_sd), "%.2f".format(data.standardDeviation), Modifier.weight(1f))
                StatItem(stringResource(R.string.stat_rof), "${data.fireRate.toFloatOrNull()?.let { "%.1f".format(it) } ?: data.fireRate} ${stringResource(R.string.unit_rpm)}", Modifier.weight(1f))
            }
        }
    }
}
