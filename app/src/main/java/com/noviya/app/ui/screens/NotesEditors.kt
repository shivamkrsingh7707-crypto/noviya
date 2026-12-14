package com.noviya.app.ui.screens

import android.graphics.Bitmap
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Undo
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.noviya.app.ui.theme.IceWhite
import com.noviya.app.ui.theme.LocalNoviyaTheme
import com.noviya.app.ui.theme.MidnightBg
import com.noviya.app.ui.theme.NavyBorder
import com.noviya.app.ui.theme.NavySurface
import com.noviya.app.ui.theme.SlateMuted
import org.json.JSONArray
import org.json.JSONObject
import kotlin.math.cos
import kotlin.math.sin

data class DrawStroke(
    val points: List<Offset>,
    val color: Color,
    val widthPx: Float
)

@Composable
fun PencilSketchDialog(
    onDismiss: () -> Unit,
    onSaveBitmap: (title: String, bitmap: Bitmap) -> Unit
) {
    val theme = LocalNoviyaTheme.current
    var title by remember { mutableStateOf("") }
    val strokes = remember { mutableStateListOf<DrawStroke>() }
    val currentPoints = remember { mutableStateListOf<Offset>() }
    var selectedColor by remember { mutableStateOf(IceWhite) }
    var strokeWidth by remember { mutableFloatStateOf(7f) }
    var canvasWidth by remember { mutableStateOf(900) }
    var canvasHeight by remember { mutableStateOf(900) }

    val colors = listOf(
        IceWhite,
        Color(0xFF38BDF8),
        Color(0xFF3B82F6),
        Color(0xFFF59E0B),
        Color(0xFF10B981),
        Color(0xFFF43F5E)
    )

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier.fillMaxSize().padding(12.dp),
            shape = RoundedCornerShape(20.dp),
            color = NavySurface,
            border = BorderStroke(1.dp, NavyBorder)
        ) {
            Column(modifier = Modifier.fillMaxSize().padding(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Pencil & Color Sketch", style = MaterialTheme.typography.titleMedium, color = IceWhite, fontWeight = FontWeight.Bold)
                    Row {
                        IconButton(onClick = { if (strokes.isNotEmpty()) strokes.removeAt(strokes.lastIndex) }) {
                            Icon(Icons.Default.Undo, contentDescription = "Undo", tint = theme.glow)
                        }
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Default.Close, contentDescription = "Close", tint = SlateMuted)
                        }
                    }
                }

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Sketch Title") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))

                // Color & brush bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        colors.forEach { c ->
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(c)
                                    .border(
                                        width = if (selectedColor == c) 2.5.dp else 1.dp,
                                        color = if (selectedColor == c) theme.glow else NavyBorder,
                                        shape = CircleShape
                                    )
                                    .clickable { selectedColor = c }
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("S" to 5f, "M" to 10f, "L" to 18f).forEach { (label, w) ->
                            TextButton(onClick = { strokeWidth = w }) {
                                Text(label, color = if (strokeWidth == w) theme.glow else SlateMuted, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(MidnightBg)
                        .border(1.dp, NavyBorder, RoundedCornerShape(16.dp))
                ) {
                    Canvas(
                        modifier = Modifier
                            .fillMaxSize()
                            .pointerInput(selectedColor, strokeWidth) {
                                detectDragGestures(
                                    onDragStart = { offset ->
                                        currentPoints.clear()
                                        currentPoints.add(offset)
                                    },
                                    onDrag = { change, _ ->
                                        change.consume()
                                        currentPoints.add(change.position)
                                    },
                                    onDragEnd = {
                                        if (currentPoints.isNotEmpty()) {
                                            strokes.add(DrawStroke(currentPoints.toList(), selectedColor, strokeWidth))
                                            currentPoints.clear()
                                        }
                                    }
                                )
                            }
                    ) {
                        canvasWidth = size.width.toInt().coerceAtLeast(1)
                        canvasHeight = size.height.toInt().coerceAtLeast(1)

                        (strokes + listOf(DrawStroke(currentPoints.toList(), selectedColor, strokeWidth))).forEach { stroke ->
                            if (stroke.points.size >= 2) {
                                val path = Path().apply {
                                    moveTo(stroke.points.first().x, stroke.points.first().y)
                                    for (i in 1 until stroke.points.size) {
                                        lineTo(stroke.points[i].x, stroke.points[i].y)
                                    }
                                }
                                drawPath(
                                    path = path,
                                    color = stroke.color,
                                    style = Stroke(width = stroke.widthPx, cap = StrokeCap.Round, join = StrokeJoin.Round)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = { strokes.clear() },
                        modifier = Modifier.weight(1f),
                        border = BorderStroke(1.dp, NavyBorder)
                    ) { Text("Clear", color = IceWhite) }
                    Button(
                        onClick = {
                            val bmp = Bitmap.createBitmap(canvasWidth, canvasHeight, Bitmap.Config.ARGB_8888)
                            val androidCanvas = android.graphics.Canvas(bmp)
                            androidCanvas.drawColor(android.graphics.Color.parseColor("#040814"))
                            val paint = android.graphics.Paint().apply {
                                style = android.graphics.Paint.Style.STROKE
                                strokeCap = android.graphics.Paint.Cap.ROUND
                                strokeJoin = android.graphics.Paint.Join.ROUND
                                isAntiAlias = true
                            }
                            for (s in strokes) {
                                if (s.points.size < 2) continue
                                paint.color = s.color.toArgb()
                                paint.strokeWidth = s.widthPx
                                val p = android.graphics.Path()
                                p.moveTo(s.points.first().x, s.points.first().y)
                                for (i in 1 until s.points.size) {
                                    p.lineTo(s.points[i].x, s.points[i].y)
                                }
                                androidCanvas.drawPath(p, paint)
                            }
                            onSaveBitmap(title, bmp)
                        },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = theme.primary)
                    ) { Text("Save Sketch", color = IceWhite) }
                }
            }
        }
    }
}

data class MindmapNode(
    val id: Int,
    val text: String,
    val parentId: Int?,
    val colorHex: Long
)

fun encodeMindmap(nodes: List<MindmapNode>): String {
    val arr = JSONArray()
    nodes.forEach { n ->
        arr.put(JSONObject().apply {
            put("id", n.id)
            put("text", n.text)
            put("parentId", n.parentId ?: -1)
            put("colorHex", n.colorHex)
        })
    }
    return arr.toString()
}

fun decodeMindmap(json: String?): List<MindmapNode> {
    if (json.isNullOrBlank()) return emptyList()
    return runCatching {
        val arr = JSONArray(json)
        (0 until arr.length()).map { idx ->
            val obj = arr.getJSONObject(idx)
            val pid = obj.getInt("parentId")
            MindmapNode(
                id = obj.getInt("id"),
                text = obj.getString("text"),
                parentId = if (pid < 0) null else pid,
                colorHex = obj.getLong("colorHex")
            )
        }
    }.getOrDefault(emptyList())
}

@Composable
fun MindmapCanvasView(
    nodes: List<MindmapNode>,
    modifier: Modifier = Modifier
) {
    val theme = LocalNoviyaTheme.current
    Canvas(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(MidnightBg)
            .border(1.dp, NavyBorder, RoundedCornerShape(16.dp))
    ) {
        if (nodes.isEmpty()) return@Canvas
        val center = Offset(size.width / 2f, size.height / 2f)
        val positions = mutableMapOf<Int, Offset>()
        val root = nodes.firstOrNull { it.parentId == null } ?: nodes.first()
        positions[root.id] = center

        val children = nodes.filter { it.id != root.id }
        val radius = (minOf(size.width, size.height) * 0.34f).coerceAtLeast(80f)
        children.forEachIndexed { idx, node ->
            val angle = (2.0 * Math.PI * idx) / children.size.coerceAtLeast(1)
            val parentPos = positions[node.parentId] ?: center
            val pos = Offset(
                x = parentPos.x + (radius * cos(angle)).toFloat(),
                y = parentPos.y + (radius * sin(angle)).toFloat()
            )
            positions[node.id] = pos
        }

        // Draw curved connections
        children.forEach { node ->
            val from = positions[node.parentId] ?: center
            val to = positions[node.id] ?: center
            val path = Path().apply {
                moveTo(from.x, from.y)
                quadraticTo((from.x + to.x) / 2f, from.y, to.x, to.y)
            }
            drawPath(path, color = theme.glow.copy(alpha = 0.7f), style = Stroke(width = 4f))
        }

        // Draw nodes
        nodes.forEach { node ->
            val pos = positions[node.id] ?: center
            val r = if (node.parentId == null) 34f else 24f
            drawCircle(color = Color(node.colorHex), radius = r, center = pos)
            drawCircle(color = IceWhite.copy(alpha = 0.7f), radius = r, center = pos, style = Stroke(width = 2.5f))
        }
    }
}

@Composable
fun MindmapCreatorDialog(
    onDismiss: () -> Unit,
    onSaveMindmap: (title: String, json: String) -> Unit
) {
    val theme = LocalNoviyaTheme.current
    var title by remember { mutableStateOf("") }
    var branchText by remember { mutableStateOf("") }
    val nodes = remember {
        mutableStateListOf(
            MindmapNode(id = 1, text = "Main Topic", parentId = null, colorHex = 0xFF3B82F6)
        )
    }
    var selectedColorHex by remember { mutableStateOf(0xFF38BDF8L) }
    val branchColors = listOf(0xFF38BDF8L, 0xFF3B82F6L, 0xFF10B981L, 0xFFF59E0BL, 0xFFF43F5EL)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier.fillMaxSize().padding(12.dp),
            shape = RoundedCornerShape(20.dp),
            color = NavySurface,
            border = BorderStroke(1.dp, NavyBorder)
        ) {
            Column(modifier = Modifier.fillMaxSize().padding(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Mindmap Creator", style = MaterialTheme.typography.titleMedium, color = IceWhite, fontWeight = FontWeight.Bold)
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = SlateMuted)
                    }
                }

                OutlinedTextField(
                    value = title,
                    onValueChange = {
                        title = it
                        nodes[0] = nodes[0].copy(text = it.ifBlank { "Main Topic" })
                    },
                    label = { Text("Central Topic / Mindmap Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))

                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = branchText,
                        onValueChange = { branchText = it },
                        label = { Text("Add Branch Node") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    Button(
                        onClick = {
                            if (branchText.isNotBlank()) {
                                val nextId = (nodes.maxOfOrNull { it.id } ?: 1) + 1
                                nodes.add(MindmapNode(nextId, branchText.trim(), 1, selectedColorHex))
                                branchText = ""
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = theme.primary)
                    ) { Icon(Icons.Default.Add, contentDescription = "Add", tint = IceWhite) }
                }

                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    branchColors.forEach { hex ->
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(Color(hex))
                                .border(
                                    width = if (selectedColorHex == hex) 2.5.dp else 1.dp,
                                    color = if (selectedColorHex == hex) IceWhite else NavyBorder,
                                    shape = CircleShape
                                )
                                .clickable { selectedColorHex = hex }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                MindmapCanvasView(nodes = nodes.toList(), modifier = Modifier.weight(1f).fillMaxWidth())
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    "Nodes: " + nodes.joinToString(" • ") { it.text },
                    style = MaterialTheme.typography.bodySmall,
                    color = SlateMuted
                )
                Spacer(modifier = Modifier.height(10.dp))

                Button(
                    onClick = { onSaveMindmap(title.ifBlank { "Mindmap" }, encodeMindmap(nodes)) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = theme.primary)
                ) {
                    Text("Save Mindmap to Notes", color = IceWhite)
                }
            }
        }
    }
}
