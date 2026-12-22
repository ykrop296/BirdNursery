package com.example.birdnursery.ui.screens.addbird

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.birdnursery.theme.*
import com.example.birdnursery.data.model.Bird
import com.example.birdnursery.data.model.GouldianGenetics
import com.example.birdnursery.ui.components.BirdPhotoImage
import com.example.birdnursery.ui.components.GouldianBirdImage
import com.example.birdnursery.ui.components.OffspringForecast
import com.example.birdnursery.ui.components.ParentPickerDialog
import com.example.birdnursery.ui.components.ParentSelectorButton
import com.example.birdnursery.ui.components.ringColorFor
import com.example.birdnursery.ui.components.ringColorLabel
import com.example.birdnursery.ui.components.ringColorOptions
import com.example.birdnursery.ui.components.ringColorToHex
import com.example.birdnursery.ui.components.ringPaletteColors


@Composable
private fun RingColorPicker(
    selectedColor: String,
    onSelect: (String) -> Unit
) {
    var showPalette by remember { mutableStateOf(false) }
    val isCustom = selectedColor.startsWith("#")
    val customColor = if (isCustom) ringColorFor(selectedColor) else null

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        ringColorOptions.forEach { (name, color) ->
            val selected = selectedColor == name
            FilterChip(
                selected = selected,
                onClick = { onSelect(name) },
                label = { Text(name) },
                leadingIcon = {
                    Box(
                        modifier = Modifier
                            .size(14.dp)
                            .clip(RoundedCornerShape(7.dp))
                            .background(color)
                            .border(1.dp, BrownDark.copy(alpha = 0.4f), RoundedCornerShape(7.dp))
                    )
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = BrownGold,
                    selectedLabelColor = Color.White,
                    containerColor = BeigeLight,
                    labelColor = BrownDark
                )
            )
        }
        FilterChip(
            selected = isCustom,
            onClick = { showPalette = true },
            label = { Text("Свой цвет") },
            leadingIcon = {
                Box(
                    modifier = Modifier
                        .size(14.dp)
                        .clip(RoundedCornerShape(7.dp))
                        .background(customColor ?: BrownMedium)
                        .border(1.dp, BrownDark.copy(alpha = 0.4f), RoundedCornerShape(7.dp))
                )
            },
            colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = BrownGold,
                selectedLabelColor = Color.White,
                containerColor = BeigeLight,
                labelColor = BrownDark
            )
        )
    }

    if (showPalette) {
        AlertDialog(
            onDismissRequest = { showPalette = false },
            containerColor = BeigeLight,
            title = {
                Text(
                    text = "Выберите цвет кольца",
                    color = BrownDark,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    ringPaletteColors.chunked(5).forEach { rowColors ->
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            rowColors.forEach { color ->
                                val hex = ringColorToHex(color)
                                val selected = selectedColor.equals(hex, ignoreCase = true)
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(color)
                                        .border(
                                            width = if (selected) 3.dp else 1.dp,
                                            color = if (selected) BrownGold else BrownDark.copy(alpha = 0.35f),
                                            shape = CircleShape
                                        )
                                        .clickable {
                                            onSelect(hex)
                                            showPalette = false
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (selected) {
                                        Text(
                                            text = "✓",
                                            color = if (color.luminance() < 0.5f) Color.White else BrownDark,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showPalette = false }) {
                    Text("Закрыть", color = BrownGold)
                }
            }
        )
    }
}

private val MONTH_OPTIONS = listOf(
    "Январь", "Февраль", "Март", "Апрель", "Май", "Июнь",
    "Июль", "Август", "Сентябрь", "Октябрь", "Ноябрь", "Декабрь"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddBirdScreen(
    birdId: Long? = null,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AddBirdViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    var showParentPicker by remember { mutableStateOf<String?>(null) }
    var showChildrenPicker by remember { mutableStateOf(false) }

    LaunchedEffect(birdId) {
        viewModel.initOrReset(birdId)
    }

    val photoLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let { viewModel.updatePhotoFromUri(it) }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        if (uiState.isEditing) "Редактирование птицы" else "Новая птица",
                        color = BrownDark,
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Назад", tint = BrownDark)
                    }
                },
                actions = {
                    TextButton(
                        onClick = { viewModel.saveBird { onNavigateBack() } },
                        enabled = uiState.name.isNotBlank() && !uiState.isSaving
                    ) {
                        Text(
                            "Готово",
                            color = if (uiState.name.isNotBlank()) BrownGold else BrownMedium,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = BeigeMedium)
            )
        },
        containerColor = BeigeLight
    ) { paddingValues ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Genotype coloring card
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = BeigeMedium),
                elevation = CardDefaults.cardElevation(2.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        "🎨 Окрас птицы",
                        fontWeight = FontWeight.Bold,
                        color = BrownDark,
                        fontSize = 17.sp
                    )

                    GouldianBirdImage(
                        headGenotype = uiState.headGenotype,
                        breastGenotype = uiState.breastGenotype,
                        bodyGenotype = uiState.bodyGenotype,
                        sexLabel = uiState.sex,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp)
                    )

                    GenotypeDropdown(
                        label = "Голова",
                        options = GouldianGenetics.headOptions(uiState.sex),
                        selected = uiState.headGenotype,
                        onSelect = { viewModel.updateHeadGenotype(it) }
                    )
                    GenotypeDropdown(
                        label = "Грудь",
                        options = GouldianGenetics.breastOptions,
                        selected = uiState.breastGenotype,
                        onSelect = { viewModel.updateBreastGenotype(it) }
                    )
                    GenotypeDropdown(
                        label = "Тело",
                        options = GouldianGenetics.bodyOptions(uiState.sex),
                        selected = uiState.bodyGenotype,
                        onSelect = { viewModel.updateBodyGenotype(it) }
                    )
                }
            }

            // Photo section
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = BeigeMedium)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("📷 Фото птицы (по желанию)", fontWeight = FontWeight.Bold, color = BrownDark)
                    Spacer(modifier = Modifier.height(8.dp))

                    if (uiState.photoUri != null) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Box(
                                modifier = Modifier
                                    .size(140.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .border(2.dp, BrownGold, RoundedCornerShape(12.dp))
                                    .clickable { photoLauncher.launch("image/*") }
                            ) {
                                BirdPhotoImage(
                                    photoUri = uiState.photoUri,
                                    contentDescription = "Фото птицы",
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text("Нажмите на фото для замены", fontSize = 11.sp, color = BrownMedium)
                        }
                    } else {
                        OutlinedButton(
                            onClick = { photoLauncher.launch("image/*") },
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = BrownGold)
                        ) {
                            Icon(Icons.Default.PhotoCamera, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Выбрать фото из галереи")
                        }
                    }
                }
            }

            // Bird info form
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = BeigeMedium)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("📋 Основные данные", fontWeight = FontWeight.Bold, color = BrownDark, fontSize = 17.sp)

                    OutlinedTextField(
                        value = uiState.name,
                        onValueChange = { viewModel.updateName(it) },
                        label = { Text("Имя / Кличка птицы *") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        colors = formTextFieldColors()
                    )

                    OutlinedTextField(
                        value = uiState.species,
                        onValueChange = { viewModel.updateSpecies(it) },
                        label = { Text("Вид / Порода (например: Волнистый попугай)") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        colors = formTextFieldColors()
                    )

                    Text("Пол:", color = BrownDark, fontWeight = FontWeight.Medium, fontSize = 14.sp)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("Самец", "Самка", "Не определён").forEach { sexOption ->
                            FilterChip(
                                selected = uiState.sex == sexOption,
                                onClick = { viewModel.updateSex(sexOption) },
                                label = { Text(sexOption) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = BrownGold,
                                    selectedLabelColor = Color.White,
                                    containerColor = BeigeLight,
                                    labelColor = BrownDark
                                )
                            )
                        }
                    }

                    // Ring number
                    OutlinedTextField(
                        value = uiState.ringNumber,
                        onValueChange = { viewModel.updateRingNumber(it) },
                        label = { Text("Номер кольца") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        colors = formTextFieldColors()
                    )

                    // Ring color
                    Text("Цвет кольца:", color = BrownDark, fontWeight = FontWeight.Medium, fontSize = 14.sp)
                    RingColorPicker(
                        selectedColor = uiState.ringColor,
                        onSelect = { viewModel.updateRingColor(it) }
                    )

                    OutlinedTextField(
                        value = uiState.ringNote,
                        onValueChange = { viewModel.updateRingNote(it) },
                        label = { Text("Заметка к кольцу") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = formTextFieldColors()
                    )

                    if (uiState.extraRings.isNotEmpty()) {
                        Text(
                            "Дополнительные кольца:",
                            color = BrownDark,
                            fontWeight = FontWeight.Medium,
                            fontSize = 14.sp
                        )
                        uiState.extraRings.forEachIndexed { index, ring ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                val color = ringColorFor(ring.color)
                                if (color != null) {
                                    Box(
                                        modifier = Modifier
                                            .size(16.dp)
                                            .clip(CircleShape)
                                            .background(color)
                                            .border(1.dp, BrownDark.copy(alpha = 0.4f), CircleShape)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = listOf(
                                            ringColorLabel(ring.color),
                                            ring.number.ifBlank { "без номера" }
                                        ).joinToString(" · "),
                                        color = BrownDark,
                                        fontSize = 14.sp
                                    )
                                    if (ring.note.isNotBlank()) {
                                        Text(
                                            text = "Заметка: ${ring.note}",
                                            color = BrownMedium,
                                            fontSize = 12.sp
                                        )
                                    }
                                }
                                IconButton(onClick = { viewModel.removeExtraRing(index) }) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = "Удалить кольцо",
                                        tint = FeedingHungry
                                    )
                                }
                            }
                        }
                    }

                    Text(
                        "Новое дополнительное кольцо:",
                        color = BrownDark,
                        fontWeight = FontWeight.Medium,
                        fontSize = 14.sp
                    )
                    OutlinedTextField(
                        value = uiState.newRingNumber,
                        onValueChange = { viewModel.updateNewRingNumber(it) },
                        label = { Text("Номер дополнительного кольца") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        colors = formTextFieldColors()
                    )
                    RingColorPicker(
                        selectedColor = uiState.newRingColor,
                        onSelect = { viewModel.updateNewRingColor(it) }
                    )
                    OutlinedTextField(
                        value = uiState.newRingNote,
                        onValueChange = { viewModel.updateNewRingNote(it) },
                        label = { Text("Заметка к дополнительному кольцу") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = formTextFieldColors()
                    )
                    OutlinedButton(
                        onClick = { viewModel.addExtraRing() },
                        enabled = uiState.newRingColor.isNotBlank() || uiState.newRingNumber.isNotBlank() || uiState.newRingNote.isNotBlank(),
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = BrownGold)
                    ) {
                        Text("➕ Добавить кольцо")
                    }

                    // Birth date: month + year only
                    Text("Дата рождения (месяц и год):", color = BrownDark, fontWeight = FontWeight.Medium, fontSize = 14.sp)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        MonthDropdown(
                            selectedMonth = uiState.birthMonth,
                            onSelect = { viewModel.updateBirthMonth(it) },
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = uiState.birthYear,
                            onValueChange = { viewModel.updateBirthYear(it) },
                            label = { Text("Год") },
                            modifier = Modifier.width(110.dp),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            colors = formTextFieldColors()
                        )
                    }

                    OutlinedTextField(
                        value = uiState.arrivalDate,
                        onValueChange = { viewModel.updateArrivalDate(it) },
                        label = { Text("Дата привоза в питомник (ДД.ММ.ГГГГ)") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        colors = formTextFieldColors()
                    )

                    OutlinedTextField(
                        value = uiState.notes,
                        onValueChange = { viewModel.updateNotes(it) },
                        label = { Text("Дополнительные заметки") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 2,
                        colors = formTextFieldColors()
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Птица погибла",
                            color = BrownDark,
                            fontWeight = FontWeight.Medium,
                            fontSize = 14.sp,
                            modifier = Modifier.weight(1f)
                        )
                        Switch(
                            checked = uiState.isDead,
                            onCheckedChange = { viewModel.updateIsDead(it) },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = FeedingHungry
                            )
                        )
                    }

                    if (uiState.isDead) {
                        OutlinedTextField(
                            value = uiState.deathDate,
                            onValueChange = { viewModel.updateDeathDate(it) },
                            label = { Text("Дата смерти (ДД.ММ.ГГГГ)") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            colors = formTextFieldColors()
                        )
                    }
                }
            }

            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = BeigeMedium)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("Семейное дерево", fontWeight = FontWeight.Bold, color = BrownDark, fontSize = 17.sp)
                    Text(
                        "Свяжите птицу с родителями и уже добавленными детьми",
                        color = BrownMedium,
                        fontSize = 13.sp
                    )
                    ParentSelectorButton(
                        label = "Мать",
                        displayValue = uiState.birds.find { it.id == uiState.motherId }?.name
                            ?: uiState.motherManual.ifBlank { "не указана" },
                        onClick = { showParentPicker = "mother" }
                    )
                    ParentSelectorButton(
                        label = "Отец",
                        displayValue = uiState.birds.find { it.id == uiState.fatherId }?.name
                            ?: uiState.fatherManual.ifBlank { "не указан" },
                        onClick = { showParentPicker = "father" }
                    )

                    val mother = uiState.birds.find { it.id == uiState.motherId }
                    val father = uiState.birds.find { it.id == uiState.fatherId }
                    if (mother != null && father != null) {
                        OffspringForecast(mother = mother, father = father)
                    }
                    OutlinedButton(
                        onClick = { showChildrenPicker = true },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = BrownGold)
                    ) {
                        Text(if (uiState.childIds.isEmpty()) "Выбрать детей" else "Дети: ${uiState.childIds.size}")
                    }
                    if (uiState.childIds.isNotEmpty()) {
                        Text(
                            uiState.birds.filter { it.id in uiState.childIds }.joinToString { it.name },
                            color = BrownDark,
                            fontSize = 14.sp
                        )
                        if (uiState.sex !in listOf("Самец", "Самка")) {
                            Text(
                                "Для сохранения связи с детьми укажите пол птицы выше",
                                color = FeedingHungry,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }

            uiState.errorMessage?.let { error ->
                Text(error, color = FeedingHungry, fontSize = 14.sp)
            }

            Button(
                onClick = { viewModel.saveBird { onNavigateBack() } },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                enabled = uiState.name.isNotBlank() && !uiState.isSaving,
                colors = ButtonDefaults.buttonColors(
                    containerColor = BrownGold,
                    contentColor = Color.White,
                    disabledContainerColor = BeigeDark
                ),
                shape = RoundedCornerShape(14.dp)
            ) {
                if (uiState.isSaving) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp), color = Color.White)
                } else {
                    Text(
                        if (uiState.isEditing) "💾 Сохранить изменения" else "➕ Добавить птицу",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }

    showParentPicker?.let { role ->
        val isMother = role == "mother"
        val selectedId = if (isMother) uiState.motherId else uiState.fatherId
        val manualText = if (isMother) uiState.motherManual else uiState.fatherManual
        val otherParentId = if (isMother) uiState.fatherId else uiState.motherId
        ParentPickerDialog(
            title = if (isMother) "Выберите мать" else "Выберите отца",
            birds = uiState.birds.filter {
                it.id != uiState.editBirdId && it.id != otherParentId && it.id !in uiState.childIds
            },
            selectedId = selectedId,
            manualText = manualText,
            onSelectBird = { id ->
                if (isMother) {
                    viewModel.updateMotherId(id)
                    if (id == null) viewModel.updateMotherManual("")
                } else {
                    viewModel.updateFatherId(id)
                    if (id == null) viewModel.updateFatherManual("")
                }
                showParentPicker = null
            },
            onSaveManual = { text ->
                if (isMother) viewModel.updateMotherManual(text) else viewModel.updateFatherManual(text)
                showParentPicker = null
            },
            onDismiss = { showParentPicker = null }
        )
    }

    if (showChildrenPicker) {
        ChildrenPickerDialog(
            birds = uiState.birds.filter {
                it.id != uiState.editBirdId && it.id != uiState.motherId && it.id != uiState.fatherId
            },
            selectedIds = uiState.childIds,
            onToggle = viewModel::toggleChild,
            onDismiss = { showChildrenPicker = false }
        )
    }
}

@Composable
private fun MonthDropdown(
    selectedMonth: Int?,
    onSelect: (Int?) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    val label = selectedMonth?.takeIf { it in 1..12 }?.let { MONTH_OPTIONS[it - 1] } ?: "Месяц"
    Box(modifier = modifier) {
        OutlinedButton(
            onClick = { expanded = true },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = BrownDark),
            shape = RoundedCornerShape(4.dp),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
        ) {
            Text(
                label,
                color = if (selectedMonth != null) BrownDark else BrownMedium,
                modifier = Modifier.weight(1f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Icon(Icons.Default.ArrowDropDown, contentDescription = null, tint = BrownGold)
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            containerColor = BeigeLight
        ) {
            MONTH_OPTIONS.forEachIndexed { index, name ->
                DropdownMenuItem(
                    text = { Text(name, color = BrownDark) },
                    onClick = {
                        onSelect(index + 1)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
private fun ChildrenPickerDialog(
    birds: List<Bird>,
    selectedIds: Set<Long>,
    onToggle: (Long) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = BeigeLight,
        title = { Text("Дети птицы", color = BrownDark) },
        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 360.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                if (birds.isEmpty()) {
                    Text("Сначала добавьте других птиц", color = BrownMedium)
                }
                birds.forEach { bird ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onToggle(bird.id) },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = bird.id in selectedIds,
                            onCheckedChange = { onToggle(bird.id) }
                        )
                        Column {
                            Text(bird.name, color = BrownDark)
                            if (bird.species.isNotBlank()) {
                                Text(bird.species, color = BrownMedium, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Готово", color = BrownGold) }
        }
    )
}

@Composable
private fun GenotypeDropdown(
    label: String,
    options: List<GouldianGenetics.GenotypeOption>,
    selected: String,
    onSelect: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val currentLabel = options.find { it.code == selected }?.label ?: selected

    Box(modifier = Modifier.fillMaxWidth()) {
        OutlinedButton(
            onClick = { expanded = true },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = BrownDark),
            shape = RoundedCornerShape(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("$label: ", fontWeight = FontWeight.Medium)
                Text(
                    currentLabel,
                    color = BrownMedium,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Icon(Icons.Default.ArrowDropDown, contentDescription = null, tint = BrownGold)
            }
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            containerColor = BeigeLight
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option.label, color = BrownDark) },
                    onClick = {
                        onSelect(option.code)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
private fun formTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = BrownGold,
    unfocusedBorderColor = BeigeDark,
    focusedLabelColor = BrownGold,
    unfocusedLabelColor = BrownMedium,
    cursorColor = BrownGold,
    focusedTextColor = BrownDark,
    unfocusedTextColor = BrownDark
)