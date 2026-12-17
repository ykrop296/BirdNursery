package com.example.birdnursery.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountTree
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.example.birdnursery.theme.BeigeLight
import com.example.birdnursery.theme.BeigeMedium
import com.example.birdnursery.theme.BrownGold
import com.example.birdnursery.theme.BrownMedium

@Composable
fun AppBottomBar(
    selected: String,
    onBirds: () -> Unit,
    onNesting: () -> Unit,
    onAddBird: () -> Unit
) {
    NavigationBar(containerColor = BeigeMedium) {
        NavigationBarItem(
            selected = selected == "birds",
            onClick = onBirds,
            icon = { Icon(Icons.Default.Home, contentDescription = "Птицы") },
            label = { Text("Птицы") },
            colors = bottomBarColors()
        )
        NavigationBarItem(
            selected = selected == "nesting",
            onClick = onNesting,
            icon = { Icon(Icons.Default.AccountTree, contentDescription = "Гнездование") },
            label = { Text("Гнездование") },
            colors = bottomBarColors()
        )
        NavigationBarItem(
            selected = selected == "add",
            onClick = onAddBird,
            icon = { Icon(Icons.Default.Add, contentDescription = "Добавить") },
            label = { Text("Добавить") },
            colors = bottomBarColors()
        )
    }
}

@Composable
private fun bottomBarColors() = NavigationBarItemDefaults.colors(
    selectedIconColor = BrownGold,
    selectedTextColor = BrownGold,
    indicatorColor = BeigeLight,
    unselectedIconColor = BrownMedium,
    unselectedTextColor = BrownMedium
)
