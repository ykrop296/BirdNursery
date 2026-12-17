package com.example.birdnursery.ui.screens.nesting

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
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
    onAddBird: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: NestingViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    var showAddDialog by remember { mutableStateOf(false) }
    var recordToDelete by remember { mutableStateOf<NestingRecord?>(null) }

    Scaffold(
        modifier = modifier,
        containerColor = BeigeLight,
        topBar = {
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
        },
        bottomBar = {
            AppBottomBar(
                selected = "nesting",
                onBirds = onNavigateBack,
                onNesting = {},
                onAddBird = onAddBird
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = BrownGold,
                contentColor = Color.White
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Новое гнездование"
                )
            }
        }
    ) { innerPadding ->
        if (uiState.records.isEmpty()) {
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
                    text = "Нажмите + чтобы добавить",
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
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(uiState.records, key = { it.id }) { record ->
                    NestingRecordCard(
                        record = record,
                        birds = uiState.birds,
                        onStatusChange = { status -> viewModel.updateStatus(record.id, status) },
                        onDelete = { recordToDelete = record }
                    )
                }
            }
        }
    }

    if (showAddDialog) {
        AddNestingDialog(
            birds = uiState.birds,
            onSave = { motherId, fatherId, motherManual, fatherManual, date, eggInNest, expectedHatchDate, notes ->
                viewModel.addRecord(
                    motherId = motherId,
                    fatherId = fatherId,
                    motherManual = motherManual,
                    fatherManual = fatherManual,
                    date = date,
                    eggInNest = eggInNest,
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
    onStatusChange: (String) -> Unit,
    onDelete: () -> Unit
) {
    val now by produceState(initialValue = System.currentTimeMillis()) {
        while (true) {
            delay(60_000L)
            value = System.currentTimeMillis()
        }
    }

    val mother = birds.find { it.id == record.motherId }
    val father = birds.find { it.id == record.fatherId }
    val motherLabel = mother?.name ?: record.motherManual.ifBlank { "не указана" }
    val fatherLabel = father?.name ?: record.fatherManual.ifBlank { "не указан" }
    val expected = record.expectedHatchDate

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
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = formatDate(record.date),
                    color = BrownDark,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
                Spacer(modifier = Modifier.weight(1f))
                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Удалить",
                        tint = FeedingHungry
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

            if (record.eggInNest) {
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
                            text = "🥚 Яйцо в гнезде",
                            color = BrownDark,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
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

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = record.status == NestingStatus.PENDING,
                        onClick = { onStatusChange(NestingStatus.PENDING) },
                        label = { Text("⏳ Ожидание", fontSize = 13.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = BrownGold,
                            selectedLabelColor = Color.White,
                            containerColor = BeigeLight,
                            labelColor = BrownDark
                        )
                    )
                    FilterChip(
                        selected = record.status == NestingStatus.HATCHED,
                        onClick = { onStatusChange(NestingStatus.HATCHED) },
                        label = { Text("✅ Вылупился", fontSize = 13.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = BrownGold,
                            selectedLabelColor = Color.White,
                            containerColor = BeigeLight,
                            labelColor = BrownDark
                        )
                    )
                }
                FilterChip(
                    selected = record.status == NestingStatus.NOT_HATCHED,
                    onClick = { onStatusChange(NestingStatus.NOT_HATCHED) },
                    label = { Text("❌ Не вылупился", fontSize = 13.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = BrownGold,
                        selectedLabelColor = Color.White,
                        containerColor = BeigeLight,
                        labelColor = BrownDark
                    )
                )
            }

            if (mother != null && father != null) {
                HorizontalDivider(color = BeigeDark)
                OffspringForecast(mother = mother, father = father)
            }
        }
    }
}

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
        eggInNest: Boolean,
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
    var eggInNest by remember { mutableStateOf(false) }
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

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Яйцо в гнезде",
                        color = BrownDark,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.weight(1f)
                    )
                    Switch(
                        checked = eggInNest,
                        onCheckedChange = { checked ->
                            eggInNest = checked
                            if (!checked) hatchDateMillis = null
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = BrownGold
                        )
                    )
                }

                if (eggInNest) {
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
                        eggInNest,
                        if (eggInNest) hatchDateMillis else null,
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
