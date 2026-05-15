package com.gramaUrja.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.gramaUrja.data.CROP_PUMP_TIMES
import com.gramaUrja.data.CropPumpTime
import com.gramaUrja.data.PowerStatus
import com.gramaUrja.data.Zone
import com.gramaUrja.data.ZoneRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class UiState(
    val isLoading: Boolean = true,
    val zones: List<Zone> = emptyList(),
    val selectedZoneId: String? = null,
    val isUpdating: Boolean = false,
    val error: String? = null,
    val selectedCrop: CropPumpTime = CROP_PUMP_TIMES.first(),
    val acres: Int = 1,
    val currentUser: FirebaseUser? = null
) {
    val selectedZone: Zone? get() = zones.find { it.id == selectedZoneId }
    val pumpHours: Double get() = selectedCrop.hoursPerAcre * acres
}

@HiltViewModel
class MainViewModel @Inject constructor(
    private val repository: ZoneRepository,
    private val auth: FirebaseAuth
) : ViewModel() {

    private val _uiState = MutableStateFlow(UiState())
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    init {
        // Observe auth state changes
        auth.addAuthStateListener { firebaseAuth ->
            val user = firebaseAuth.currentUser
            _uiState.value = _uiState.value.copy(currentUser = user)
            if (user != null) {
                startZoneListener()
            } else {
                _uiState.value = _uiState.value.copy(
                    zones = emptyList(),
                    isLoading = false
                )
            }
        }
    }

    private fun startZoneListener() {
        viewModelScope.launch {
            try {
                repository.seedZonesIfEmpty()
                repository.zonesFlow().collect { zones ->
                    val currentSelected = _uiState.value.selectedZoneId
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        zones = zones,
                        selectedZoneId = currentSelected ?: zones.firstOrNull()?.id
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = e.message
                )
            }
        }
    }

    fun selectZone(zoneId: String) {
        _uiState.value = _uiState.value.copy(selectedZoneId = zoneId)
    }

    fun togglePower(newStatus: PowerStatus) {
        val zoneId = _uiState.value.selectedZoneId ?: return
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isUpdating = true, error = null)
            try {
                repository.updateZoneStatus(zoneId, newStatus)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(error = e.message)
            } finally {
                _uiState.value = _uiState.value.copy(isUpdating = false)
            }
        }
    }

    fun selectCrop(crop: CropPumpTime) {
        _uiState.value = _uiState.value.copy(selectedCrop = crop)
    }

    fun setAcres(acres: Int) {
        _uiState.value = _uiState.value.copy(acres = acres.coerceIn(1, 50))
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }

    fun signOut() {
        auth.signOut()
    }
}
