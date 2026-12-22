package com.example.birdnursery.ui.screens.home

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.birdnursery.data.model.Bird
import com.example.birdnursery.data.model.allRings
import com.example.birdnursery.data.model.calculateAgeFromBirthDate
import com.example.birdnursery.theme.*
import com.example.birdnursery.ui.components.AppBottomBar
import com.example.birdnursery.ui.components.GouldianBirdImage
import com.example.birdnursery.ui.components.ringColorFor

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onAddBird: () -> Unit,
    onBirdClick: (Long) -> Unit,
    onOpenNesting: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    var birdToDelete by remember { mutableStateOf<Bird?>(null) }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            "Все птицы",
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            color = BrownDark
                        )
                        Text(
                            "Птиц в клетке: ${uiState.aliveCount}",
                            fontSize = 13.sp,
                            color = BrownMedium
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = BeigeMedium)
            )
        },
        bottomBar = {
            AppBottomBar(
                selected = "birds",
                onBirds = {},
                onNesting = onOpenNesting,
                onAddBird = onAddBird
            )
        },
        containerColor = BeigeLight
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                HomeFilterChip(
                    label = "Все",
                    value = "all",
                    selectedFilter = uiState.filter,
                    onSelect = { viewModel.setFilter("all") }
                )
                HomeFilterChip(
                    label = "Самцы",
                    value = "male",
                    selectedFilter = uiState.filter,
                    onSelect = { viewModel.setFilter("male") }
                )
                HomeFilterChip(
                    label = "Самки",
                    value = "female",
                    selectedFilter = uiState.filter,
                    onSelect = { viewModel.setFilter("female") }
                )

                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { viewModel.setShowDead(!uiState.showDead) }
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        modifier = Modifier.size(24.dp),
                        checked = uiState.showDead,
                        onCheckedChange = { viewModel.setShowDead(it) },
                        colors = CheckboxDefaults.colors(
                            checkedColor = BrownGold,
                            uncheckedColor = BrownMedium,
                            checkmarkColor = Color.White
                        )
                    )
                    Text(
                        text = "Показывать мёртвых",
                        color = BrownDark,
                        fontSize = 12.sp,
                        maxLines = 1
                    )
                }
            }

            when {
                uiState.totalCount == 0 -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("🐦", fontSize = 64.sp)
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                "Пока нет птиц",
                                style = MaterialTheme.typography.titleLarge,
                                color = BrownDark
                            )
                            Text(
                                "Нажмите «Добавить» внизу, чтобы добавить птицу",
                                style = MaterialTheme.typography.bodyMedium,
                                color = BrownMedium
                            )
                        }
                    }
                }

                uiState.birds.isEmpty() -> {
                    val emptyTitle = if (uiState.filter != "all") "Нет птиц в этой категории"
                        else if (!uiState.showDead) "Нет живых птиц" else "Нет птиц"
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("🔍", fontSize = 48.sp)
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                emptyTitle,
                                style = MaterialTheme.typography.titleMedium,
                                color = BrownDark
                            )
                            if (uiState.filter == "all" && !uiState.showDead) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    "Включите «Показывать мёртвых», чтобы увидеть всех",
                                    color = BrownMedium,
                                    fontSize = 13.sp
                                )
                            }
                        }
                    }
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(
                            start = 16.dp,
                            end = 16.dp,
                            top = 4.dp,
                            bottom = 16.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(uiState.birds, key = { it.id }) { bird ->
                            BirdCardItem(
                                bird = bird,
                                onClick = { onBirdClick(bird.id) },
                                onLongClick = { birdToDelete = bird }
                            )
                        }
                    }
                }
            }
        }
    }

    birdToDelete?.let { bird ->
        AlertDialog(
            onDismissRequest = { birdToDelete = null },
            containerColor = BeigeLight,
            title = { Text(bird.name.ifEmpty { "Без имени" }, color = BrownDark) },
            text = {
                Column {
                    Text(
                        "Что сделать с птицей?",
                        color = BrownMedium,
                        fontSize = 13.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    TextButton(onClick = {
                        viewModel.toggleDead(bird)
                        birdToDelete = null
                    }) {
                        Text(
                            text = if (bird.isDead) "Вернуть в живые" else "Отметить, что птица погибла",
                            color = BrownGold
                        )
                    }
                    TextButton(onClick = {
                        viewModel.deleteBird(bird)
                        birdToDelete = null
                    }) {
                        Icon(
                            Icons.Default.Delete,
                            contentDescription = null,
                            tint = FeedingHungry
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Удалить птицу", color = FeedingHungry)
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { birdToDelete = null }) {
                    Text("Закрыть", color = BrownGold)
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HomeFilterChip(
    label: String,
    value: String,
    selectedFilter: String,
    onSelect: () -> Unit
) {
    FilterChip(
        selected = selectedFilter == value,
        onClick = onSelect,
        label = {
            Text(
                text = label,
                fontSize = 13.sp
            )
        },
        colors = FilterChipDefaults.filterChipColors(
            containerColor = BeigeMedium,
            labelColor = BrownDark,
            selectedContainerColor = BrownGold,
            selectedLabelColor = Color.White
        )
    )
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun BirdCardItem(
    bird: Bird,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick
            ),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = BeigeMedium),
        border = CardDefaults.outlinedCardBorder().copy(brush = SolidColor(BeigeDark))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            GouldianBirdImage(
                bird = bird,
                modifier = Modifier
                    .size(68.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .alpha(if (bird.isDead) 0.55f else 1f)
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = bird.name.ifEmpty { "Без имени" },
                        modifier = Modifier.weight(1f, fill = false),
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = BrownDark,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (bird.isDead) {
                        Spacer(modifier = Modifier.width(4.dp))
                        Box(
                            modifier = Modifier
                                .background(
                                    color = FeedingHungry.copy(alpha = 0.15f),
                                    shape = RoundedCornerShape(6.dp)
                                )
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "Погибла",
                                color = FeedingHungry,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                if (bird.species.isNotEmpty()) {
                    Text(
                        text = bird.species,
                        fontSize = 13.sp,
                        color = BrownMedium,
                        maxLines = 1
                    )
                }

                Row {
                    if (bird.sex.isNotEmpty()) {
                        Text(text = bird.sex, fontSize = 12.sp, color = BrownMedium)
                    }
                    if (bird.birthDate.isNotEmpty()) {
                        val age = calculateAgeFromBirthDate(bird.birthDate)
                        if (age.isNotEmpty()) {
                            if (bird.sex.isNotEmpty()) Text(" · ", fontSize = 12.sp, color = BrownMedium)
                            Text(text = age, fontSize = 12.sp, color = BrownMedium)
                        }
                    }
                }

                val rings = bird.allRings()
                if (rings.isNotEmpty()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        rings.forEach { ring ->
                            val color = ringColorFor(ring.color)
                            val bg = color ?: BeigeDark
                            val textColor = if (color != null && color.luminance() < 0.5f) Color.White else BrownDark
                            val ringSize = when {
                                ring.number.length <= 2 -> 24.dp
                                ring.number.length <= 4 -> 32.dp
                                else -> 40.dp
                            }
                            val ringFont = when {
                                ring.number.length <= 2 -> 12.sp
                                ring.number.length <= 4 -> 10.sp
                                else -> 8.sp
                            }
                            Box(
                                modifier = Modifier
                                    .size(ringSize)
                                    .clip(CircleShape)
                                    .background(bg)
                                    .border(1.dp, BrownDark.copy(alpha = 0.4f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                if (ring.number.isNotBlank()) {
                                    Text(
                                        text = ring.number,
                                        color = textColor,
                                        fontSize = ringFont,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Clip
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}