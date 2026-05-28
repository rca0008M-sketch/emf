package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.EmfSource
import com.example.data.SourceCategory
import com.example.data.SourceRepository
import com.example.data.UsageState
import com.example.model.EstimationModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class EmfUiState(
    val sources: List<EmfSource> = emptyList(),
    val totalRfVm: Double = 0.0,
    val totalLfUt: Double = 0.0,
    val dailyExposureIndex: Double = 0.0,
    val highestContributor: EmfSource? = null
)

class EmfViewModel(private val repository: SourceRepository) : ViewModel() {
    
    val uiState: StateFlow<EmfUiState> = repository.allSources.map { sources ->
        var totalRfDensity = 0.0
        var totalLf = 0.0
        var totalIndex = 0.0
        var maxIndex = -1.0
        var maxSource: EmfSource? = null

        sources.forEach { source ->
            val est = EstimationModel.estimate(source)
            totalRfDensity += est.rfPowerDensityWm2 // can be added linearly
            totalLf += est.lfMagneticFieldUt
            totalIndex += est.dailyExposureIndex
            if (est.dailyExposureIndex > maxIndex) {
                maxIndex = est.dailyExposureIndex
                maxSource = source
            }
        }
        
        // E = sqrt(S * 377)
        val totalRfVm = kotlin.math.sqrt(totalRfDensity * 377.0)

        EmfUiState(
            sources = sources,
            totalRfVm = totalRfVm,
            totalLfUt = totalLf,
            dailyExposureIndex = totalIndex,
            highestContributor = maxSource
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = EmfUiState()
    )

    fun addSource(source: EmfSource) {
        viewModelScope.launch {
            repository.insert(source)
        }
    }

    fun removeSource(id: String) {
        viewModelScope.launch {
            repository.deleteById(id)
        }
    }

    fun addPreset() {
        val preset = EmfSource(
            category = SourceCategory.PHONE,
            name = "iPhone 12",
            distanceMeters = 0.20,
            usageState = UsageState.HEAVY,
            durationHours = 7.0,
            barrier = "None",
            confidence = "High"
        )
        val presetRouter = EmfSource(
            category = SourceCategory.ROUTER,
            name = "Home Wi-Fi 5GHz",
            distanceMeters = 5.0,
            usageState = UsageState.ACTIVE,
            durationHours = 24.0,
            barrier = "Wall",
            confidence = "High"
        )
        val presetTower = EmfSource(
            category = SourceCategory.CELL_TOWER,
            name = "Nearest 5G Tower",
            distanceMeters = 300.0,
            usageState = UsageState.ACTIVE,
            durationHours = 24.0,
            barrier = "Wall",
            confidence = "Estimated"
        )
        addSource(preset)
        addSource(presetRouter)
        addSource(presetTower)
    }
}
