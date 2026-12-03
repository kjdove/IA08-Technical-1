package com.example.ia08technicali

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.ia08technicali.ui.theme.IA08TechnicalITheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.runtime.*
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke as DrawStroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StampedPathEffectStyle
import androidx.compose.ui.graphics.drawscope.DrawScope
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            IA08TechnicalITheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    Doodle()
                }
            }
        }
    }
}//end to mainactivity

enum class BrushPattern(val label: String) {
    SOLID("Solid"),
    DASHED("Dashed"),
    DOTTED("Dotted"),
    STAR_STAMP("Stars"),
}

data class Stroke(
    val path: Path,
    val color: Color,
    val width: Float,
    val pattern: BrushPattern
)

fun createStarPath(radius: Float): Path {
    return Path().apply {
        val innerRadius = radius * 0.45f
        for (i in 0 until 10) {
            val angle = Math.toRadians((i * 36.0) - 90.0)
            val r = if (i % 2 == 0) radius else innerRadius
            val x = (r * kotlin.math.cos(angle)).toFloat()
            val y = (r * kotlin.math.sin(angle)).toFloat()
            if (i == 0) moveTo(x, y) else lineTo(x, y)
        }
        close()
    }
}

fun buildPathEffect(pattern: BrushPattern, strokeWidth: Float): PathEffect? {
    return when (pattern) {
        BrushPattern.SOLID -> null
        BrushPattern.DASHED -> PathEffect.dashPathEffect(
            intervals = floatArrayOf(strokeWidth * 2.5f, strokeWidth * 1.5f),
            phase = 0f
        )
        BrushPattern.DOTTED -> PathEffect.dashPathEffect(
            intervals = floatArrayOf(1f, strokeWidth * 1.8f),
            phase = 0f
        )
        BrushPattern.STAR_STAMP -> PathEffect.stampedPathEffect(
            shape = createStarPath(strokeWidth * 0.8f),
            advance = strokeWidth * 2.2f,
            phase = 0f,
            style = StampedPathEffectStyle.Rotate
        )
    }
}

private fun DrawScope.drawDoodlePath(
    path: Path, color: Color, width: Float, pattern: BrushPattern
) {
    drawPath(
        path = path,
        color = color,
        style = DrawStroke(
            width = width,
            cap = if (pattern == BrushPattern.DOTTED) StrokeCap.Round else StrokeCap.Round,
            join = StrokeJoin.Round,
            pathEffect = buildPathEffect(pattern, width)
        )
    )
}

//tool panel
@Composable
fun ToolPanel(selectedColor: Color, onColorSelected: (Color)-> Unit, brushSize: Float,
              onChangeBrushSize: (Float) -> Unit, onClearCanvas: () -> Unit,
              selectedPattern: BrushPattern, onPatternSelected: (BrushPattern)->Unit, modifier: Modifier = Modifier) {
    val colors = listOf(Color.Blue, Color.Green, Color.Cyan, Color.Magenta, Color.Black)
    val patterns = listOf(BrushPattern.SOLID, BrushPattern.STAR_STAMP,
        BrushPattern.DOTTED, BrushPattern.DASHED )
    Column(
        modifier = modifier.fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ){
        //brush color and clear button
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                colors.forEach { color ->
                    val isSelected = color == selectedColor
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(color)
                            .border(
                                width = if (isSelected) 3.dp else 1.dp,
                                color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Gray,
                                shape = CircleShape
                            )
                            .clickable { onColorSelected(color) }
                    )
                }//end to forEach colors
            }

            Button(onClick = onClearCanvas) {
                Text("Clear")
            }
        }//end to row brush color and clear button
        //brush size
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(text = "Size: ${brushSize.toInt()}px", style = MaterialTheme.typography.bodyMedium)
            Slider(
                value = brushSize,
                onValueChange = onChangeBrushSize,
                valueRange = 5f..50f,
                modifier = Modifier.weight(1f)
            )
        }//end to row brush size

        //brush pattern
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ){
            patterns.forEach { pattern ->
                val isSelected = pattern == selectedPattern
                Box(
                    modifier = Modifier

                        .clickable { onPatternSelected(pattern) }
                ){
                    Text(pattern.label, style = MaterialTheme.typography.labelSmall)
                }
            }
        }
    }//end to column
}//end to toolPanel


//canvas
@Composable
fun DrawingCanvas(strokes: MutableList<Stroke>, currentColor: Color,
                  currentBrushSize: Float, currentBrushPattern: BrushPattern,
                  modifier: Modifier = Modifier) {
    var currentPath by remember { mutableStateOf<Path?>(null) }
    var dragTick by remember { mutableIntStateOf(0) }

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
            .clipToBounds()
            .pointerInput(currentColor, currentBrushSize, currentBrushPattern) {
                detectDragGestures(
                    onDragStart = { offset ->
                        currentPath = Path().apply {
                            moveTo(offset.x, offset.y)
                        }
                        dragTick++
                    },
                    onDrag = { change, _ ->
                        change.consume()
                        currentPath?.lineTo(change.position.x, change.position.y)
                        dragTick++
                    },
                    onDragEnd = {
                        currentPath?.let { path ->
                            strokes.add(
                                Stroke(
                                    path = path,
                                    color = currentColor,
                                    width = currentBrushSize,
                                    pattern = currentBrushPattern
                                )
                            )
                        }
                        currentPath = null
                    },
                    onDragCancel = {
                        currentPath = null
                    }
                )//end to detectdraggestures
            }//end to pointerinput
    ){
        val tick = dragTick
        strokes.forEach { drawDoodlePath(it.path, it.color, it.width, it.pattern) }
        currentPath?.let { drawDoodlePath(it, currentColor, currentBrushSize, currentBrushPattern) }
    }//end to canvas
}//end to drawingcanvas

@Composable
fun Doodle() {
    val strokes = remember { mutableStateListOf<Stroke>() }
    var selectedColor by remember { mutableStateOf(Color.Black) }
    var brushSize by remember { mutableFloatStateOf(12f) }
    var selectedPattern by remember { mutableStateOf(value = BrushPattern.SOLID) }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .systemBarsPadding()
    ) {
        ToolPanel(
            selectedColor = selectedColor,
            onColorSelected = { selectedColor = it },
            brushSize = brushSize,
            onChangeBrushSize = { brushSize = it },
            onClearCanvas = { strokes.clear() },
            onPatternSelected = {selectedPattern = it},
            selectedPattern = selectedPattern
        )
        DrawingCanvas(
            strokes = strokes,
            currentColor = selectedColor,
            currentBrushSize = brushSize,
            currentBrushPattern = selectedPattern,
            modifier = Modifier.weight(1f),
        )
    }//end to column
}//end to doodle


@Preview(showBackground = true)
@Composable
fun ToolPanelPreview() {
    IA08TechnicalITheme {
        ToolPanel(
            selectedColor = Color.Blue,
            onColorSelected = {},
            brushSize = 20f,
            onChangeBrushSize = {},
            onClearCanvas = {},
            selectedPattern = BrushPattern.SOLID,
            onPatternSelected = {}
        )
    }
}//end to toolpanelpreview