package com.example.birdnursery.ui.screens.home

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.birdnursery.data.model.Bird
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
                    Text(
                        "Все птицы",
                        fontWeight = FontWeight.Bold,
                        color = BrownDark
                    )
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
        if (uiState.birds.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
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
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentPadding = PaddingValues(16.dp),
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

    birdToDelete?.let { bird ->
        AlertDialog(
            onDismissRequest = { birdToDelete = null },
            containerColor = BeigeLight,
            title = { Text(bird.name.ifEmpty { "Без имени" }, color = BrownDark) },
            text = {
                Column {
                    Text("Удалить птицу из питомника?", color = BrownDark)
                    Spacer(modifier = Modifier.height(8.dp))
                    TextButton(onClick = {
                        viewModel.deleteBird(bird)
                        birdToDelete = null
                    }) {
                        Icon(Icons.Default.Delete, contentDescription = null, tint = FeedingHungry)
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
        border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(BeigeDark))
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
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = bird.name.ifEmpty { "Без имени" },
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = BrownDark,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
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
                if (bird.ringNumber.isNotBlank() || bird.ringColor.isNotBlank()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (bird.ringNumber.isNotBlank()) {
                            Text("Кольцо № ${bird.ringNumber}", fontSize = 12.sp, color = BrownMedium)
                        }
                        if (bird.ringColor.isNotBlank()) {
                            if (bird.ringNumber.isNotBlank()) Text(" · ", fontSize = 12.sp, color = BrownMedium)
                            val color = ringColorFor(bird.ringColor)
                            if (color != null) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(RoundedCornerShape(5.dp))
                                        .background(color)
                                        .border(1.dp, BrownDark.copy(alpha = 0.4f), RoundedCornerShape(5.dp))
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                            }
                            Text(bird.ringColor, fontSize = 12.sp, color = BrownMedium)
                        }
                    }
                }
            }
        }
    }
}
