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
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            IA08TechnicalITheme {
                var selectedColor by remember { mutableStateOf(Color.Black) }
                var brushSize by remember { mutableFloatStateOf(15f) }

                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Column(modifier = Modifier.padding(innerPadding)) {
                        toolPanel(
                            selectedColor = selectedColor,
                            onColorSelected = { selectedColor = it },
                            brushSize = brushSize,
                            onChangeBrushSize = { brushSize = it },
                            onClearCanvas = { /* TODO: clear strokes later */ }
                        )
                    }
                }
            }
        }
    }
}

data class Stroke(
    val path: Path,
    val color: Color,
    val width: Float
)


//tool panel
@Composable
fun toolPanel(selectedColor: Color, onColorSelected: (Color)-> Unit, brushSize: Float,
              onChangeBrushSize: (Float) -> Unit, onClearCanvas: () -> Unit, modifier: Modifier = Modifier) {
    val colors = listOf(Color.Blue, Color.Green, Color.Cyan, Color.Magenta, Color.Black)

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
    }//end to column
}//end to toolPanel




@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun ToolPanelPreview() {
    IA08TechnicalITheme {
        toolPanel(
            selectedColor = Color.Blue,
            onColorSelected = {},
            brushSize = 20f,
            onChangeBrushSize = {},
            onClearCanvas = {}
        )
    }
}