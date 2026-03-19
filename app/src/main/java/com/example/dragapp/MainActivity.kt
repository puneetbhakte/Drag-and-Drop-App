package com.example.dragapp

import android.content.ClipData
import android.content.ClipDescription
import android.os.Bundle
import android.view.View
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.dragapp.ui.theme.DragAppTheme
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Text
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.CenterAlignedTopAppBar
import kotlin.math.roundToInt

class MainActivity : ComponentActivity() {
    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DragAppTheme {
                var textToDrag by remember { mutableStateOf("RedBoxData") }

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    topBar = {
                        TopAppBar(
                            title = { Text("DRAG") }
                        )
                    }
                ) { innerPadding ->
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("Enter text to drag:")
                        BasicTextField(
                            value = textToDrag,
                            onValueChange = { textToDrag = it },
                            modifier = Modifier
                                .padding(16.dp)
                                .background(Color.LightGray)
                                .size(200.dp, 50.dp)
                        )
                        Spacer(modifier = Modifier.height(32.dp))
                        DraggableRedBox(textToDrag = textToDrag)
                    }
                }
            }
        }
    }
}

@Composable
fun DraggableRedBox(modifier: Modifier = Modifier, textToDrag: String) {
    var offsetX by remember { mutableStateOf(0f) }
    var offsetY by remember { mutableStateOf(0f) }
    val view = LocalView.current

    Box(
        modifier = modifier
            .offset { IntOffset(offsetX.roundToInt(), offsetY.roundToInt()) }
            .size(100.dp)
            .background(Color.Red)
            .pointerInput(textToDrag) { // Changed 'Unit' to 'textToDrag' here
                detectDragGesturesAfterLongPress(
                    onDragStart = { _ ->
                        val item = ClipData.Item(textToDrag)
                        val mimeTypes = arrayOf(ClipDescription.MIMETYPE_TEXT_PLAIN)
                        val data = ClipData(ClipDescription("RedBox", mimeTypes), item)

                        val dragShadowBuilder = object : View.DragShadowBuilder(view) {
                            override fun onProvideShadowMetrics(outMetrics: android.graphics.Point, outShadowSize: android.graphics.Point) {
                                outMetrics.set(100, 100)
                                outShadowSize.set(100, 100)
                            }

                            override fun onDrawShadow(canvas: android.graphics.Canvas) {
                                canvas.drawColor(android.graphics.Color.RED)
                            }
                        }

                        view.startDragAndDrop(
                            data,
                            dragShadowBuilder,
                            null,
                            View.DRAG_FLAG_GLOBAL
                        )
                    },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        offsetX += dragAmount.x
                        offsetY += dragAmount.y
                    },
                    onDragEnd = { /* Optionally reset position or state */ },
                    onDragCancel = { /* Optionally reset position or state */ }
                )
            }
    )
}

@Preview(showBackground = true)
@Composable
fun DraggableRedBoxPreview() {
    DragAppTheme {
        DraggableRedBox(textToDrag = "Preview Text")
    }
}