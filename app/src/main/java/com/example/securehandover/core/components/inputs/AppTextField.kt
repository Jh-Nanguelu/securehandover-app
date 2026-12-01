package com.example.securehandover.core.components.inputs

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.securehandover.core.ui.theme.*

enum class TextFieldState {
    NEUTRAL,
    TRUST,
    ERROR
}

@Composable
fun AppTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
    modifier: Modifier = Modifier,
    leadingIconPainter: Painter? = null,
    trailingIconPainter: Painter? = null,
    onTrailingIconClick: (() -> Unit)? = null,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    state: TextFieldState = TextFieldState.NEUTRAL,
    supportingText: String? = null,
    singleLine: Boolean = true,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    enabled: Boolean = true
) {
    var isFocused by remember { mutableStateOf(false) }

    val borderColor = when {
        state == TextFieldState.ERROR -> RiskText
        state == TextFieldState.TRUST || isFocused -> ActionGreen
        else -> BorderColor
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        if (label.isNotBlank()) {
            Text(
                text = label,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = PrimaryText
            )
        }

        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier
                .fillMaxWidth()
                .onFocusChanged { isFocused = it.isFocused },
            enabled = enabled,
            singleLine = singleLine,
            visualTransformation = visualTransformation,
            cursorBrush = SolidColor(ActionGreen),
            textStyle = TextStyle(
                color = PrimaryText,
                fontSize = 13.sp,
                fontWeight = FontWeight.Normal
            ),
            keyboardOptions = keyboardOptions,
            keyboardActions = keyboardActions,
            decorationBox = { innerTextField ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = if (singleLine) 48.dp else 84.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(SurfaceColor)
                        .border(BorderStroke(1.dp, borderColor), RoundedCornerShape(12.dp))
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = if (singleLine) Alignment.CenterVertically else Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (leadingIconPainter != null) {
                        Icon(
                            painter = leadingIconPainter,
                            contentDescription = null,
                            tint = SecondaryText,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    Box(modifier = Modifier.weight(1f)) {
                        if (value.isEmpty()) {
                            Text(
                                text = placeholder,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Normal,
                                color = SecondaryText
                            )
                        }
                        innerTextField()
                    }

                    if (trailingIconPainter != null) {
                        Icon(
                            painter = trailingIconPainter,
                            contentDescription = null,
                            tint = SecondaryText,
                            modifier = Modifier
                                .size(18.dp)
                                .then(
                                    if (onTrailingIconClick != null) {
                                        Modifier.clickable { onTrailingIconClick() }
                                    } else {
                                        Modifier
                                    }
                                )
                        )
                    }
                }
            }
        )

        if (!supportingText.isNullOrBlank()) {
            Text(
                text = supportingText,
                fontSize = 11.sp,
                fontWeight = FontWeight.Normal,
                color = if (state == TextFieldState.ERROR) RiskText else SecondaryText
            )
        }
    }
}