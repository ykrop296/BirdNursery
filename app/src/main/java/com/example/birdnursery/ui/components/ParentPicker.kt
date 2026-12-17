package com.example.birdnursery.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.birdnursery.data.model.Bird
import com.example.birdnursery.theme.BeigeDark
import com.example.birdnursery.theme.BeigeLight
import com.example.birdnursery.theme.BrownDark
import com.example.birdnursery.theme.BrownGold
import com.example.birdnursery.theme.BrownMedium

@Composable
fun ParentSelectorButton(
    label: String,
    displayValue: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = BrownGold)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("$label: ", fontWeight = FontWeight.Medium)
            Text(
                displayValue,
                color = BrownMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun ParentPickerDialog(
    title: String,
    birds: List<Bird>,
    selectedId: Long?,
    manualText: String,
    onSelectBird: (Long?) -> Unit,
    onSaveManual: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var manual by remember(manualText) { mutableStateOf(manualText) }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = BeigeLight,
        title = { Text(title, color = BrownDark) },
        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 420.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelectBird(null) }
                        .padding(vertical = 2.dp)
                ) {
                    RadioButton(
                        selected = selectedId == null && manualText.isBlank(),
                        onClick = { onSelectBird(null) },
                        colors = RadioButtonDefaults.colors(selectedColor = BrownGold)
                    )
                    Text("Не указана", color = BrownDark, fontSize = 15.sp)
                }
                birds.forEach { bird ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelectBird(bird.id) }
                            .padding(vertical = 2.dp)
                    ) {
                        RadioButton(
                            selected = selectedId == bird.id,
                            onClick = { onSelectBird(bird.id) },
                            colors = RadioButtonDefaults.colors(selectedColor = BrownGold)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(bird.name, color = BrownDark, fontSize = 15.sp)
                            if (bird.species.isNotBlank()) {
                                Text(
                                    bird.species,
                                    color = BrownMedium,
                                    fontSize = 12.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
                HorizontalDivider(color = BeigeDark)
                Text(
                    "Нет в списке? Впишите вручную",
                    fontWeight = FontWeight.Medium,
                    color = BrownDark,
                    fontSize = 14.sp,
                    modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)
                )
                OutlinedTextField(
                    value = manual,
                    onValueChange = { manual = it },
                    placeholder = { Text("Например: Зеленая КГ БГ") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = BrownGold,
                        unfocusedBorderColor = BrownMedium,
                        focusedTextColor = BrownDark,
                        unfocusedTextColor = BrownDark,
                        cursorColor = BrownGold
                    )
                )
                Button(
                    onClick = { onSaveManual(manual.trim()) },
                    enabled = manual.isNotBlank(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BrownGold,
                        contentColor = Color.White
                    )
                ) {
                    Text("Сохранить вручную")
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Закрыть", color = BrownGold)
            }
        }
    )
}
