package com.example.birdnursery.ui.screens.home

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.birdnursery.BirdNurseryApp
import com.example.birdnursery.data.model.Bird
import com.example.birdnursery.data.repository.BirdRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class HomeUiState(
    val birds: List<Bird> = emptyList(),
    val aliveCount: Int = 0,
    val filter: String = "all",
    val showDead: Boolean = false,
    val totalCount: Int = 0
)

class HomeViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: BirdRepository = (application as BirdNurseryApp).repository

    private val filterFlow = MutableStateFlow("all")
    private val showDeadFlow = MutableStateFlow(false)

    val uiState: StateFlow<HomeUiState> = combine(
        repository.getAllBirds(),
        filterFlow,
        showDeadFlow
    ) { birds, filter, showDead ->
        val visible = if (showDead) birds else birds.filter { !it.isDead }
        val filtered = when (filter) {
            "male" -> visible.filter { it.sex == "Самец" }
            "female" -> visible.filter { it.sex == "Самка" }
            else -> visible
        }
        HomeUiState(
            birds = filtered,
            aliveCount = birds.count { !it.isDead },
            filter = filter,
            showDead = showDead,
            totalCount = birds.size
        )
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        HomeUiState()
    )

    fun setFilter(value: String) {
        filterFlow.value = value
    }

    fun setShowDead(value: Boolean) {
        showDeadFlow.value = value
    }

    fun deleteBird(bird: Bird) {
        viewModelScope.launch {
            repository.deleteBird(bird)
        }
    }

    fun toggleDead(bird: Bird) {
        viewModelScope.launch {
            repository.updateBird(bird.copy(isDead = !bird.isDead))
        }
    }
}