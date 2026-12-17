package com.example.birdnursery.ui.screens.nesting

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.birdnursery.BirdNurseryApp
import com.example.birdnursery.data.model.Bird
import com.example.birdnursery.data.model.NestingRecord
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class NestingUiState(
    val birds: List<Bird> = emptyList(),
    val records: List<NestingRecord> = emptyList()
)

class NestingViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = (application as BirdNurseryApp).repository

    val uiState: StateFlow<NestingUiState> = combine(
        repository.getAllBirds(),
        repository.getAllNestingRecords()
    ) { birds, records ->
        NestingUiState(birds = birds, records = records)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = NestingUiState()
    )

    fun addRecord(
        motherId: Long?,
        fatherId: Long?,
        motherManual: String,
        fatherManual: String,
        date: Long,
        eggInNest: Boolean,
        expectedHatchDate: Long?,
        notes: String
    ) {
        viewModelScope.launch {
            repository.insertNestingRecord(
                NestingRecord(
                    motherId = motherId,
                    fatherId = fatherId,
                    motherManual = motherManual,
                    fatherManual = fatherManual,
                    date = date,
                    eggInNest = eggInNest,
                    expectedHatchDate = expectedHatchDate,
                    notes = notes
                )
            )
        }
    }

    fun updateStatus(id: Long, status: String) {
        viewModelScope.launch {
            repository.updateNestingStatus(id = id, status = status)
        }
    }

    fun deleteRecord(record: NestingRecord) {
        viewModelScope.launch {
            repository.deleteNestingRecord(record)
        }
    }
}
