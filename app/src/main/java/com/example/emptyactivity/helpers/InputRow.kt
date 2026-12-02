package com.example.emptyactivity.helpers
// Main Code: Vlad
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicSecureTextField
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.TextObfuscationMode
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@ExperimentalMaterial3Api
@Composable
/**
 * Composable for a basic input row, in other words a textfield with a label.
 *
 * @param title The label of this input (username, password, etc.)
 * @param textFieldText The default text (label) of the textfield, displayed when it's empty
 * @param dataField The current contents of the textfield
 * @param updateDataField The function used to update the current content of the textfield, outside of the composable
 * @param fillMaxHeight Should the textfield fill all possible vertical space?
 * @param isPassword Is this textfield a password field? If yes, uses a different type of textfield that hides the characters as circles
 */
fun InputRowString(
    title: String,
    textFieldText: String,
    dataField: String,
    updateDataField: (String) -> Unit,
    fillMaxHeight: Boolean = false,
    isPassword: Boolean = false
    ) {
    var mod: Modifier = Modifier

    // If the textfield should fill as much height as possible
    if (fillMaxHeight) {
        mod = mod.fillMaxHeight()
    }

    // TextFieldState used if it's a password field
    val textFieldState = remember { TextFieldState() }

    if (isPassword) {
        // This gets the textfield text from the provided string
        LaunchedEffect(dataField) {
            val current = textFieldState.text.toString()
            if (current != dataField) {
                textFieldState.edit {
                    replace(0, length, dataField)
                }
            }
        }

        // This calls the provided update function each time the text of the field is changed
        LaunchedEffect(textFieldState) {
            snapshotFlow { textFieldState.text.toString() }
                .collect { newText ->
                    if (newText != dataField) {
                        updateDataField(newText)
                    }
                }
        }
    }

    Row (Modifier.padding(5.dp).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        // The label
        Text(
            title,
            color = Color.White,
            fontSize = 16.sp,
            modifier = Modifier.width(125.dp)
        )

        // If it's a password, use a basicsecuretextfield with a textfieldstate, and align it to look like a textfield
        if (isPassword) {
            BasicSecureTextField(
                state = textFieldState,
                modifier = mod.padding(start = 10.dp).fillMaxWidth().weight(0.5f),
                textStyle = TextStyle(textAlign = TextAlign.Justify),
                textObfuscationMode = TextObfuscationMode.RevealLastTyped,
                decorator = { innerTextField ->
                    Card(
                        shape = RoundedCornerShape(10.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 50.dp)
                    ) {
                        Row(Modifier.fillMaxSize().padding(horizontal = 10.dp, vertical = 15.dp),
                            verticalAlignment = Alignment.CenterVertically) {
                            innerTextField()
                        }
                    }
                }
            )
        // If not, use instead a regular textfield and use the parameter function to update
        } else {
            TextField(
                value = dataField,
                onValueChange = { updateDataField(it) },
                label = { Text(textFieldText) },
                textStyle = TextStyle(textAlign = TextAlign.Justify),
                shape = RoundedCornerShape(10.dp),
                colors = TextFieldDefaults.textFieldColors(
                    containerColor = Color.White.copy(alpha = 0.5f)
                ),
                modifier = mod.padding(start = 10.dp).fillMaxWidth().weight(0.5f)
            )
        }
    }
}