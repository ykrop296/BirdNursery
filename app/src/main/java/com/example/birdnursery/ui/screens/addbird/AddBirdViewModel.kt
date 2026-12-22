package com.example.birdnursery.ui.screens.addbird

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.birdnursery.BirdNurseryApp
import com.example.birdnursery.data.model.Bird
import com.example.birdnursery.data.model.BirdRing
import com.example.birdnursery.data.model.GouldianGenetics
import com.example.birdnursery.data.model.decodeRings
import com.example.birdnursery.data.model.encodeRings
import com.example.birdnursery.data.model.formatBirthDateStorage
import com.example.birdnursery.data.model.parseBirthMonthYear
import com.example.birdnursery.data.repository.BirdRepository
import com.example.birdnursery.ui.components.BirdPhotoStore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AddBirdUiState(
    val name: String = "",
    val species: String = "",
    val birthDate: String = "",
    val birthMonth: Int? = null,
    val birthYear: String = "",
    val arrivalDate: String = "",
    val sex: String = "",
    val notes: String = "",
    val isDead: Boolean = false,
    val deathDate: String = "",
    val photoUri: String? = null,
    val ringNumber: String = "",
    val ringColor: String = "",
    val ringNote: String = "",
    val extraRings: List<BirdRing> = emptyList(),
    val newRingColor: String = "",
    val newRingNumber: String = "",
    val newRingNote: String = "",
    val motherId: Long? = null,
    val fatherId: Long? = null,
    val motherManual: String = "",
    val fatherManual: String = "",
    val childIds: Set<Long> = emptySet(),
    val previousChildIds: Set<Long> = emptySet(),
    val headGenotype: String = Bird().headGenotype,
    val breastGenotype: String = Bird().breastGenotype,
    val bodyGenotype: String = Bird().bodyGenotype,
    val birds: List<Bird> = emptyList(),
    val isEditing: Boolean = false,
    val editBirdId: Long = 0,
    val isSaving: Boolean = false,
    val errorMessage: String? = null,
    // Скрытые поля старой схемы — сохраняем при редактировании, чтобы не терять данные.
    val weight: String = "",
    val diseases: String = "",
    val feedingIntervalHours: Int = 4,
    val cageId: Long? = null,
    val expectedHatchDate: Long? = null
)

class AddBirdViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: BirdRepository = (application as BirdNurseryApp).repository

    private val _uiState = MutableStateFlow(AddBirdUiState())
    val uiState: StateFlow<AddBirdUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.getAllBirds().collect { birds ->
                _uiState.update { it.copy(birds = birds) }
            }
        }
    }

    fun initOrReset(birdId: Long?) {
        val currentBirds = _uiState.value.birds
        if (birdId != null && birdId > 0) {
            viewModelScope.launch {
                val bird = repository.getBirdById(birdId) ?: return@launch
                val children = repository.getChildrenOf(birdId).map { it.id }.toSet()
                val (month, year) = parseBirthMonthYear(bird.birthDate)
                _uiState.update {
                    it.copy(
                        name = bird.name,
                        species = bird.species,
                        birthDate = bird.birthDate,
                        birthMonth = month,
                        birthYear = year,
                        arrivalDate = bird.arrivalDate,
                        sex = bird.sex,
                        notes = bird.notes,
                        isDead = bird.isDead,
                        deathDate = bird.deathDate,
                        photoUri = bird.photoUri,
                        ringNumber = bird.ringNumber,
                        ringColor = bird.ringColor,
                        ringNote = bird.ringNote,
                        extraRings = decodeRings(bird.extraRings),
                        newRingColor = "",
                        newRingNumber = "",
                        newRingNote = "",
                        motherId = bird.motherId,
                        fatherId = bird.fatherId,
                        motherManual = bird.motherManual,
                        fatherManual = bird.fatherManual,
                        childIds = children,
                        previousChildIds = children,
                        headGenotype = bird.headGenotype,
                        breastGenotype = bird.breastGenotype,
                        bodyGenotype = bird.bodyGenotype,
                        isEditing = true,
                        editBirdId = bird.id,
                        isSaving = false,
                        errorMessage = null,
                        weight = bird.weight,
                        diseases = bird.diseases,
                        feedingIntervalHours = bird.feedingIntervalHours,
                        cageId = bird.cageId,
                        expectedHatchDate = bird.expectedHatchDate
                    )
                }
            }
        } else {
            _uiState.value = AddBirdUiState(birds = currentBirds)
        }
    }

    fun updateName(value: String) = _uiState.update { it.copy(name = value, errorMessage = null) }
    fun updateSpecies(value: String) = _uiState.update { it.copy(species = value) }
    fun updateArrivalDate(value: String) = _uiState.update { it.copy(arrivalDate = value) }
    fun updateNotes(value: String) = _uiState.update { it.copy(notes = value) }
    fun updateIsDead(value: Boolean) = _uiState.update {
        it.copy(isDead = value, deathDate = if (value) it.deathDate else "")
    }
    fun updateDeathDate(value: String) = _uiState.update { it.copy(deathDate = value) }
    fun updateRingNumber(value: String) = _uiState.update { it.copy(ringNumber = value) }
    fun updateRingColor(value: String) = _uiState.update {
        it.copy(ringColor = if (it.ringColor == value) "" else value)
    }
    fun updateNewRingColor(value: String) = _uiState.update {
        it.copy(newRingColor = if (it.newRingColor == value) "" else value)
    }
    fun updateRingNote(value: String) = _uiState.update { it.copy(ringNote = value) }
    fun updateNewRingNumber(value: String) = _uiState.update {
        it.copy(newRingNumber = value.filter { ch -> ch != ';' && ch != '|' })
    }
    fun updateNewRingNote(value: String) = _uiState.update {
        it.copy(newRingNote = value.filter { ch -> ch != ';' && ch != '|' })
    }
    fun addExtraRing() {
        _uiState.update { state ->
            if (state.newRingColor.isBlank() && state.newRingNumber.isBlank() && state.newRingNote.isBlank()) return@update state
            state.copy(
                extraRings = state.extraRings + BirdRing(
                    color = state.newRingColor,
                    number = state.newRingNumber.trim(),
                    note = state.newRingNote.trim()
                ),
                newRingColor = "",
                newRingNumber = "",
                newRingNote = ""
            )
        }
    }
    fun removeExtraRing(index: Int) = _uiState.update { state ->
        if (index !in state.extraRings.indices) state
        else state.copy(extraRings = state.extraRings.filterIndexed { i, _ -> i != index })
    }

    fun updateBirthMonth(month: Int?) = _uiState.update {
        it.copy(birthMonth = month, birthDate = formatBirthDateStorage(month, it.birthYear))
    }

    fun updateBirthYear(year: String) = _uiState.update {
        val filtered = year.filter { ch -> ch.isDigit() }.take(4)
        it.copy(birthYear = filtered, birthDate = formatBirthDateStorage(it.birthMonth, filtered))
    }

    fun updateSex(value: String) = _uiState.update {
        val toFemale = GouldianGenetics.sexOf(value) == GouldianGenetics.Sex.FEMALE
        val fromFemale = GouldianGenetics.sexOf(it.sex) == GouldianGenetics.Sex.FEMALE
        if (toFemale == fromFemale) {
            it.copy(sex = value, errorMessage = null)
        } else {
            it.copy(
                sex = value,
                headGenotype = GouldianGenetics.convertHeadForSex(it.headGenotype, toFemale),
                bodyGenotype = GouldianGenetics.convertBodyForSex(it.bodyGenotype, toFemale),
                errorMessage = null
            )
        }
    }

    fun updateMotherId(value: Long?) = _uiState.update {
        it.copy(motherId = value, motherManual = if (value != null) "" else it.motherManual)
    }

    fun updateFatherId(value: Long?) = _uiState.update {
        it.copy(fatherId = value, fatherManual = if (value != null) "" else it.fatherManual)
    }

    fun updateMotherManual(value: String) = _uiState.update {
        it.copy(motherManual = value, motherId = if (value.isNotBlank()) null else it.motherId)
    }

    fun updateFatherManual(value: String) = _uiState.update {
        it.copy(fatherManual = value, fatherId = if (value.isNotBlank()) null else it.fatherId)
    }

    fun updatePhotoFromUri(uri: Uri) {
        viewModelScope.launch {
            val saved = BirdPhotoStore.saveFromUri(getApplication(), uri)
            if (saved != null) {
                _uiState.update { it.copy(photoUri = saved) }
            }
        }
    }

    fun toggleChild(birdId: Long) {
        _uiState.update { state ->
            val children = state.childIds.toMutableSet().apply {
                if (!add(birdId)) remove(birdId)
            }
            state.copy(childIds = children, errorMessage = null)
        }
    }

    fun updateHeadGenotype(value: String) = _uiState.update { it.copy(headGenotype = value) }
    fun updateBreastGenotype(value: String) = _uiState.update { it.copy(breastGenotype = value) }
    fun updateBodyGenotype(value: String) = _uiState.update { it.copy(bodyGenotype = value) }

    fun saveBird(onSuccess: () -> Unit) {
        val state = _uiState.value
        if (state.isSaving || state.name.isBlank()) return
        if (state.childIds.isNotEmpty() && state.sex !in listOf("Самка", "Самец")) {
            _uiState.update { it.copy(errorMessage = "Чтобы сохранить связь с детьми, укажите пол птицы (Самец или Самка)") }
            return
        }
        _uiState.update { it.copy(isSaving = true, errorMessage = null) }

        viewModelScope.launch {
            val bird = Bird(
                id = if (state.isEditing) state.editBirdId else 0,
                name = state.name.trim(),
                species = state.species.trim(),
                birthDate = formatBirthDateStorage(state.birthMonth, state.birthYear),
                arrivalDate = state.arrivalDate.trim(),
                weight = state.weight.trim(),
                sex = state.sex,
                diseases = state.diseases.trim(),
                notes = state.notes.trim(),
                isDead = state.isDead,
                deathDate = if (state.isDead) state.deathDate.trim() else "",
                feedingIntervalHours = state.feedingIntervalHours,
                cageId = state.cageId,
                photoUri = state.photoUri,
                motherId = state.motherId,
                fatherId = state.fatherId,
                expectedHatchDate = state.expectedHatchDate,
                headGenotype = state.headGenotype,
                breastGenotype = state.breastGenotype,
                bodyGenotype = state.bodyGenotype,
                ringNumber = state.ringNumber.trim(),
                ringColor = state.ringColor,
                ringNote = state.ringNote.trim(),
                extraRings = encodeRings(state.extraRings),
                motherManual = if (state.motherId == null) state.motherManual.trim() else "",
                fatherManual = if (state.fatherId == null) state.fatherManual.trim() else ""
            )
            repository.saveWithChildren(
                bird = bird,
                childIds = state.childIds,
                previousChildIds = state.previousChildIds,
                asFather = state.sex == "Самец"
            )
            _uiState.update { it.copy(isSaving = false) }
            onSuccess()
        }
    }
}