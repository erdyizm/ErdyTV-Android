package com.example.erdytv.ui.common

import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp

@Composable
fun AutoResizingText(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    style: TextStyle = LocalTextStyle.current,
    maxLines: Int = 1,
) {
    var textSize by remember { mutableStateOf(TextUnit.Unspecified) }
    
    // Use the provided style, overriding fontSize if we have calculated a smaller one
    val currentStyle = if (textSize == TextUnit.Unspecified) style else style.copy(fontSize = textSize)

    Text(
        text = text,
        modifier = modifier,
        color = color,
        maxLines = maxLines,
        style = currentStyle,
        overflow = TextOverflow.Visible, // Allow overflow detection
        softWrap = false,
        onTextLayout = { textLayoutResult ->
            if (textLayoutResult.hasVisualOverflow) {
                val currentSize = if (currentStyle.fontSize == TextUnit.Unspecified) 16.sp else currentStyle.fontSize
                if (currentSize.isSp && currentSize.value > 8f) { // Minimum size 8sp
                    textSize = (currentSize.value * 0.9f).sp
                }
            }
        }
    )
}
