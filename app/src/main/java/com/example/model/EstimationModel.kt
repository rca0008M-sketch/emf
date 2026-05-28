package com.example.model

import com.example.data.EmfSource
import com.example.data.SourceCategory
import com.example.data.UsageState
import kotlin.math.sqrt
import kotlin.math.pow
import kotlin.math.max

data class EmfEstimate(
    val rfPowerDensityWm2: Double, // W/m^2
    val rfElectricFieldVm: Double, // V/m
    val lfMagneticFieldUt: Double, // uT
    val dailyExposureIndex: Double
)

object EstimationModel {
    private const val IMPEDANCE_FREE_SPACE = 377.0

    fun estimate(source: EmfSource): EmfEstimate {
        if (source.usageState == UsageState.OFF) {
            return EmfEstimate(0.0, 0.0, 0.0, 0.0)
        }

        var eirp = 0.0 // Effective Isotropic Radiated Power in Watts
        var baseMagneticUt = 0.0 // Magnetic field at 0.3 meters (30cm)

        val multiplier = when (source.usageState) {
            UsageState.IDLE -> 0.1
            UsageState.ACTIVE -> 0.5
            UsageState.HEAVY -> 1.0
            UsageState.OFF -> 0.0
        }

        when (source.category) {
            SourceCategory.PHONE -> eirp = 0.25 * multiplier
            SourceCategory.ROUTER -> eirp = 0.1 * multiplier
            SourceCategory.LAPTOP -> eirp = 0.05 * multiplier
            SourceCategory.BLUETOOTH -> eirp = 0.01 * multiplier
            SourceCategory.SMARTWATCH -> eirp = 0.005 * multiplier
            SourceCategory.CELL_TOWER -> eirp = 100.0 // Constant high power
            SourceCategory.GAMING_CONSOLE -> eirp = 0.05 * multiplier
            SourceCategory.TV -> eirp = 0.02 * multiplier
            SourceCategory.MICROWAVE -> {
                baseMagneticUt = 8.0 * multiplier // high LF
                eirp = 0.1 * multiplier // some RF leakage
            }
            SourceCategory.POWER_OUTLET -> baseMagneticUt = 0.5 * multiplier
            SourceCategory.BREAKER -> baseMagneticUt = 2.0 * multiplier
            SourceCategory.CHARGER -> baseMagneticUt = 1.0 * multiplier
            SourceCategory.POWER_LINE -> baseMagneticUt = 1.0 // typically measured at further distances, assuming 1 uT at 10m
            SourceCategory.OTHER -> {
                eirp = 0.05 * multiplier
                baseMagneticUt = 0.5 * multiplier
            }
        }

        // Distance Decay
        // Prevent div by zero, assume minimum distance of 0.01m (1 cm) for singularity safety
        val safeDistance = max(0.01, source.distanceMeters)

        // Inverse-square law for RF: S = EIRP / (4 * PI * r^2)
        var powerDensity = 0.0
        if (eirp > 0) {
            powerDensity = eirp / (4.0 * Math.PI * safeDistance.pow(2))
        }

        // Convert S to E: E = sqrt(S * 377)
        val electricField = sqrt(powerDensity * IMPEDANCE_FREE_SPACE)

        // For Magnetic fields, approximate cubic decay for dipoles or linear for long wires
        // Let's use simple inverse square for appliances as a broad approximation, but power lines are different.
        var magneticField = 0.0
        if (baseMagneticUt > 0) {
            if (source.category == SourceCategory.POWER_LINE) {
                // assume base relates to 10 meters, linear decay
                magneticField = baseMagneticUt * (10.0 / safeDistance)
            } else {
                // assume base relates to 0.3 meters (30cm), inverse cube for small transformers/motors
                magneticField = baseMagneticUt * (0.3 / safeDistance).pow(3)
            }
        }

        // Apply barrier mitigation
        when(source.barrier.lowercase()) {
            "wall" -> {
                powerDensity *= 0.1 // 10dB loss
                magneticField *= 0.9 // barriers don't block LF magnetic fields much
            }
            "metal object" -> {
                powerDensity *= 0.01
                magneticField *= 0.5
            }
            "pocket" -> {
                powerDensity *= 0.9
            }
        }

        // Compute Unitless Daily Exposure Index
        // Weight factors:
        val rfWeight = powerDensity * 1000 // scale to make index usable
        val lfWeight = magneticField * 10 // scale
        
        var rawIndex = (rfWeight + lfWeight) * source.durationHours
        
        if (safeDistance < 0.1) {
            rawIndex *= 1.5 // Extra weight for near-body contact
        }

        return EmfEstimate(
            rfPowerDensityWm2 = powerDensity,
            rfElectricFieldVm = electricField,
            lfMagneticFieldUt = magneticField,
            dailyExposureIndex = rawIndex
        )
    }
}
