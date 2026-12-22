package com.example.birdnursery.ui.screens.nesting

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.birdnursery.data.model.Bird
import com.example.birdnursery.data.model.NestingRecord
import com.example.birdnursery.data.model.NestingStatus
import com.example.birdnursery.data.model.formatRemainingTime
import com.example.birdnursery.data.model.hasHatched
import com.example.birdnursery.theme.BeigeDark
import com.example.birdnursery.theme.BeigeLight
import com.example.birdnursery.theme.BeigeMedium
import com.example.birdnursery.theme.BrownDark
import com.example.birdnursery.theme.BrownGold
import com.example.birdnursery.theme.BrownMedium
import com.example.birdnursery.theme.FeedingFed
import com.example.birdnursery.theme.FeedingHungry
import com.example.birdnursery.ui.components.AppBottomBar
import com.example.birdnursery.ui.components.OffspringForecast
import com.example.birdnursery.ui.components.ParentPickerDialog
import com.example.birdnursery.ui.components.ParentSelectorButton
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NestingScreen(
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: NestingViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    var selectedRecordId by rememberSaveable { mutableStateOf<Long?>(null) }
    var showAddDialog by remember { mutableStateOf(false) }
    var recordToDelete by remember { mutableStateOf<NestingRecord?>(null) }

    val selectedRecord = uiState.records.find { it.id == selectedRecordId }

    BackHandler(enabled = selectedRecordId != null) {
        selectedRecordId = null
    }

    LaunchedEffect(selectedRecordId, uiState.records) {
        if (selectedRecordId != null && selectedRecord == null) {
            selectedRecordId = null
        }
    }

    Scaffold(
        modifier = modifier,
        containerColor = BeigeLight,
        topBar = {
            if (selectedRecord != null) {
                TopAppBar(
                    title = {
                        Text(
                            text = "Запись о гнездовании",
                            color = BrownDark,
                            fontWeight = FontWeight.Bold
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = { selectedRecordId = null }) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Назад к списку",
                                tint = BrownDark
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = BeigeMedium
                    )
                )
            } else {
                TopAppBar(
                    title = {
                        Text(
                            text = "Гнездование",
                            color = BrownDark,
                            fontWeight = FontWeight.Bold
                        )
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = BeigeMedium
                    )
                )
            }
        },
        bottomBar = {
            AppBottomBar(
                selected = "nesting",
                onBirds = onNavigateBack,
                onNesting = {},
                onAddBird = { showAddDialog = true }
            )
        }
    ) { innerPadding ->
        if (selectedRecord != null) {
            NestingDetailContent(
                record = selectedRecord,
                birds = uiState.birds,
                onHatchedChange = { count -> viewModel.updateHatchedCount(selectedRecord.id, count) },
                onDelete = { recordToDelete = selectedRecord },
                modifier = Modifier.padding(innerPadding)
            )
        } else if (uiState.records.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(text = "🥚", fontSize = 48.sp)
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Пока нет записей о гнездовании",
                    color = BrownDark,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Нажмите «Добавить» внизу, чтобы добавить",
                    color = BrownMedium,
                    fontSize = 14.sp
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 88.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(uiState.records, key = { it.id }) { record ->
                    NestingRecordCard(
                        record = record,
                        birds = uiState.birds,
                        onClick = { selectedRecordId = record.id }
                    )
                }
            }
        }
    }

    if (showAddDialog) {
        AddNestingDialog(
            birds = uiState.birds,
            onSave = { motherId, fatherId, motherManual, fatherManual, date, eggsCount, expectedHatchDate, notes ->
                viewModel.addRecord(
                    motherId = motherId,
                    fatherId = fatherId,
                    motherManual = motherManual,
                    fatherManual = fatherManual,
                    date = date,
                    eggsCount = eggsCount,
                    expectedHatchDate = expectedHatchDate,
                    notes = notes
                )
                showAddDialog = false
            },
            onDismiss = { showAddDialog = false }
        )
    }

    recordToDelete?.let { record ->
        AlertDialog(
            onDismissRequest = { recordToDelete = null },
            containerColor = BeigeLight,
            title = {
                Text(
                    text = "Удалить запись?",
                    color = BrownDark,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "Запись о гнездовании будет удалена",
                    color = BrownMedium
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteRecord(record)
                        if (selectedRecordId == record.id) selectedRecordId = null
                        recordToDelete = null
                    }
                ) {
                    Text(text = "Удалить", color = FeedingHungry)
                }
            },
            dismissButton = {
                TextButton(onClick = { recordToDelete = null }) {
                    Text(text = "Отмена", color = BrownMedium)
                }
            }
        )
    }
}

@Composable
private fun NestingRecordCard(
    record: NestingRecord,
    birds: List<Bird>,
    onClick: () -> Unit
) {
    val motherLabel = motherName(record, birds)
    val fatherLabel = fatherName(record, birds)
    val badgeColor = statusColor(record)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable { onClick() }
            .border(
                width = 1.dp,
                color = BeigeDark,
                shape = RoundedCornerShape(14.dp)
            ),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = BeigeMedium)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = formatDate(record.date),
                    color = BrownDark,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
                Spacer(modifier = Modifier.weight(1f))
                Box(
                    modifier = Modifier
                        .background(
                            color = badgeColor.copy(alpha = 0.15f),
                            shape = RoundedCornerShape(6.dp)
                        )
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = statusLabel(record),
                        color = badgeColor,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.Default.KeyboardArrowRight,
                    contentDescription = null,
                    tint = BrownMedium
                )
            }

            Text(
                text = "Мать: $motherLabel · Отец: $fatherLabel",
                color = BrownDark,
                fontSize = 14.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = "Яиц: ${record.eggsCount}",
                color = BrownMedium,
                fontSize = 13.sp
            )
        }
    }
}

@Composable
private fun NestingDetailContent(
    record: NestingRecord,
    birds: List<Bird>,
    onHatchedChange: (Int) -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val now by produceState(initialValue = System.currentTimeMillis()) {
        while (true) {
            delay(60_000L)
            value = System.currentTimeMillis()
        }
    }

    val mother = birds.find { it.id == record.motherId }
    val father = birds.find { it.id == record.fatherId }
    val motherLabel = motherName(record, birds)
    val fatherLabel = fatherName(record, birds)
    val expected = record.expectedHatchDate
    val badgeColor = statusColor(record)

    var hatchedText by remember(record.id) { mutableStateOf(record.hatchedCount.toString()) }
    LaunchedEffect(record.hatchedCount) {
        hatchedText = record.hatchedCount.toString()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(
                    width = 1.dp,
                    color = BeigeDark,
                    shape = RoundedCornerShape(16.dp)
                ),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = BeigeMedium)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = formatDate(record.date),
                        color = BrownDark,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    Box(
                        modifier = Modifier
                            .background(
                                color = badgeColor.copy(alpha = 0.15f),
                                shape = RoundedCornerShape(6.dp)
                            )
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = statusFullLabel(record),
                            color = badgeColor,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Text(
                    text = "Мать: $motherLabel",
                    color = BrownDark,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = "Отец: $fatherLabel",
                    color = BrownDark,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )

                if (record.eggsCount > 0) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                color = BeigeLight,
                                shape = RoundedCornerShape(12.dp)
                            )
                            .padding(10.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "🥚 Яиц в гнезде: ${record.eggsCount}",
                                color = BrownDark,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                            if (record.hatchedCount > 0) {
                                Text(
                                    text = "🐣 Вылупилось: ${record.hatchedCount}",
                                    color = FeedingFed,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            if (expected != null) {
                                val hatched = hasHatched(expected, now)
                                Text(
                                    text = if (hatched) {
                                        "🐣 Птенец вылупился!"
                                    } else {
                                        "Осталось: ${formatRemainingTime(expected - now)}"
                                    },
                                    color = if (hatched) FeedingFed else BrownMedium,
                                    fontSize = 14.sp,
                                    fontWeight = if (hatched) FontWeight.Bold else FontWeight.Normal
                                )
                                Text(
                                    text = "Примерная дата: ${formatDate(expected)}",
                                    color = BrownMedium,
                                    fontSize = 13.sp
                                )
                            }
                        }
                    }
                }

                if (record.notes.isNotBlank()) {
                    Text(
                        text = "Заметки: ${record.notes}",
                        color = BrownMedium,
                        fontSize = 13.sp
                    )
                }
            }
        }

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(
                    width = 1.dp,
                    color = BeigeDark,
                    shape = RoundedCornerShape(16.dp)
                ),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = BeigeMedium)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Сколько птенцов вылупилось?",
                    color = BrownDark,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
                Text(
                    text = "Всего яиц: ${record.eggsCount}",
                    color = BrownMedium,
                    fontSize = 13.sp
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = hatchedText,
                        onValueChange = { value ->
                            hatchedText = value.filter { it.isDigit() }.take(3)
                        },
                        label = { Text("Вылупилось") },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = BrownGold,
                            unfocusedBorderColor = BeigeDark,
                            focusedLabelColor = BrownGold,
                            unfocusedLabelColor = BrownMedium,
                            cursorColor = BrownGold,
                            focusedTextColor = BrownDark,
                            unfocusedTextColor = BrownDark
                        )
                    )
                    Button(
                        onClick = {
                            val maxCount = if (record.eggsCount > 0) record.eggsCount else 999
                            val count = (hatchedText.toIntOrNull() ?: 0).coerceIn(0, maxCount)
                            hatchedText = count.toString()
                            onHatchedChange(count)
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = BrownGold,
                            contentColor = Color.White
                        )
                    ) {
                        Text("Сохранить")
                    }
                }
            }
        }

        if (mother != null && father != null) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        width = 1.dp,
                        color = BeigeDark,
                        shape = RoundedCornerShape(16.dp)
                    ),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = BeigeMedium)
            ) {
                OffspringForecast(
                    mother = mother,
                    father = father,
                    modifier = Modifier.padding(14.dp)
                )
            }
        }

        OutlinedButton(
            onClick = onDelete,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = FeedingHungry)
        ) {
            Icon(
                imageVector = Icons.Default.Delete,
                contentDescription = null
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = "Удалить запись")
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

private fun statusLabel(record: NestingRecord): String = when {
    record.hatchedCount > 0 -> "Вылупилось: ${record.hatchedCount}"
    record.status == NestingStatus.NOT_HATCHED -> "Не вылупился"
    else -> "Ожидание"
}

private fun statusFullLabel(record: NestingRecord): String = when {
    record.hatchedCount > 0 -> "✅ Вылупилось: ${record.hatchedCount}"
    record.status == NestingStatus.NOT_HATCHED -> "❌ Не вылупился"
    else -> "⏳ Ожидание"
}

private fun statusColor(record: NestingRecord): Color = when {
    record.hatchedCount > 0 -> FeedingFed
    record.status == NestingStatus.NOT_HATCHED -> FeedingHungry
    else -> BrownMedium
}

private fun motherName(record: NestingRecord, birds: List<Bird>): String =
    birds.find { it.id == record.motherId }?.name ?: record.motherManual.ifBlank { "не указана" }

private fun fatherName(record: NestingRecord, birds: List<Bird>): String =
    birds.find { it.id == record.fatherId }?.name ?: record.fatherManual.ifBlank { "не указан" }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddNestingDialog(
    birds: List<Bird>,
    onSave: (
        motherId: Long?,
        fatherId: Long?,
        motherManual: String,
        fatherManual: String,
        date: Long,
        eggsCount: Int,
        expectedHatchDate: Long?,
        notes: String
    ) -> Unit,
    onDismiss: () -> Unit
) {
    var motherId by remember { mutableStateOf<Long?>(null) }
    var fatherId by remember { mutableStateOf<Long?>(null) }
    var motherManual by remember { mutableStateOf("") }
    var fatherManual by remember { mutableStateOf("") }
    var dateMillis by remember { mutableStateOf(System.currentTimeMillis()) }
    var eggsText by remember { mutableStateOf("") }
    var hatchDateMillis by remember { mutableStateOf<Long?>(null) }
    var notes by remember { mutableStateOf("") }
    var pickerRole by remember { mutableStateOf<String?>(null) }
    var showDatePicker by remember { mutableStateOf(false) }
    var showHatchPicker by remember { mutableStateOf(false) }

    val mother = birds.find { it.id == motherId }
    val father = birds.find { it.id == fatherId }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = BeigeLight,
        title = {
            Text(
                text = "Новое гнездование",
                color = BrownDark,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 480.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ParentSelectorButton(
                    label = "Мать",
                    displayValue = mother?.name ?: motherManual.ifBlank { "не указана" },
                    onClick = { pickerRole = "mother" },
                    modifier = Modifier.fillMaxWidth()
                )
                ParentSelectorButton(
                    label = "Отец",
                    displayValue = father?.name ?: fatherManual.ifBlank { "не указан" },
                    onClick = { pickerRole = "father" },
                    modifier = Modifier.fillMaxWidth()
                )

                if (mother != null && father != null) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = BeigeMedium)
                    ) {
                        OffspringForecast(
                            mother = mother,
                            father = father,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }

                OutlinedButton(
                    onClick = { showDatePicker = true },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = BrownDark)
                ) {
                    Text(text = "Дата гнездования: ${formatDate(dateMillis)}")
                }

                OutlinedTextField(
                    value = eggsText,
                    onValueChange = { value ->
                        val filtered = value.filter { it.isDigit() }.take(3)
                        eggsText = filtered
                        if ((filtered.toIntOrNull() ?: 0) == 0) {
                            hatchDateMillis = null
                        }
                    },
                    label = { Text("Количество яиц") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = BrownGold,
                        unfocusedBorderColor = BrownMedium,
                        focusedTextColor = BrownDark,
                        unfocusedTextColor = BrownDark,
                        cursorColor = BrownGold
                    )
                )

                val eggsCount = eggsText.toIntOrNull() ?: 0
                if (eggsCount > 0) {
                    OutlinedButton(
                        onClick = { showHatchPicker = true },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = BrownDark)
                    ) {
                        Text(
                            text = hatchDateMillis?.let {
                                "Примерное вылупление: ${formatDate(it)}"
                            } ?: "Выбрать дату вылупления"
                        )
                    }
                }

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Заметки") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = BrownGold,
                        unfocusedBorderColor = BrownMedium,
                        focusedTextColor = BrownDark,
                        unfocusedTextColor = BrownDark,
                        cursorColor = BrownGold
                    )
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        motherId,
                        fatherId,
                        if (motherId == null) motherManual.trim() else "",
                        if (fatherId == null) fatherManual.trim() else "",
                        dateMillis,
                        eggsText.toIntOrNull() ?: 0,
                        if ((eggsText.toIntOrNull() ?: 0) > 0) hatchDateMillis else null,
                        notes.trim()
                    )
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = BrownGold,
                    contentColor = Color.White
                )
            ) {
                Text("Сохранить")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = "Отмена", color = BrownMedium)
            }
        }
    )

    pickerRole?.let { role ->
        val isMother = role == "mother"
        ParentPickerDialog(
            title = if (isMother) "Выберите мать" else "Выберите отца",
            birds = birds.filter { it.id != (if (isMother) fatherId else motherId) },
            selectedId = if (isMother) motherId else fatherId,
            manualText = if (isMother) motherManual else fatherManual,
            onSelectBird = { id ->
                if (isMother) {
                    motherId = id
                    motherManual = ""
                } else {
                    fatherId = id
                    fatherManual = ""
                }
                pickerRole = null
            },
            onSaveManual = { text ->
                if (isMother) {
                    motherId = null
                    motherManual = text
                } else {
                    fatherId = null
                    fatherManual = text
                }
                pickerRole = null
            },
            onDismiss = { pickerRole = null }
        )
    }

    if (showDatePicker) {
        val dateState = rememberDatePickerState(initialSelectedDateMillis = dateMillis)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        dateMillis = dateState.selectedDateMillis ?: dateMillis
                        showDatePicker = false
                    }
                ) {
                    Text(text = "Выбрать", color = BrownGold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text(text = "Отмена", color = BrownMedium)
                }
            }
        ) {
            DatePicker(state = dateState)
        }
    }

    if (showHatchPicker) {
        val hatchState = rememberDatePickerState(
            initialSelectedDateMillis = hatchDateMillis ?: System.currentTimeMillis()
        )
        DatePickerDialog(
            onDismissRequest = { showHatchPicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        hatchDateMillis = hatchState.selectedDateMillis ?: hatchDateMillis
                        showHatchPicker = false
                    }
                ) {
                    Text(text = "Выбрать", color = BrownGold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showHatchPicker = false }) {
                    Text(text = "Отмена", color = BrownMedium)
                }
            }
        ) {
            DatePicker(state = hatchState)
        }
    }
}

private fun formatDate(millis: Long): String {
    return SimpleDateFormat("dd.MM.yyyy", Locale.getDefault())
        .apply { timeZone = TimeZone.getTimeZone("UTC") }
        .format(Date(millis))
}