package com.vagabondstudio.app.quality

enum class QualityProfile(val rank: Int) {
    LOW(0),
    BALANCED(1),
    HIGH(2),
    ULTRA(3);

    fun lower(): QualityProfile = entries.first { it.rank == (rank - 1).coerceAtLeast(0) }
    fun higher(): QualityProfile = entries.first { it.rank == (rank + 1).coerceAtMost(3) }
}

enum class GraphicsTier { ENTRY, MID, HIGH }
enum class ThermalPressure { NONE, LIGHT, MODERATE, SEVERE, UNKNOWN }

data class RuntimeSnapshot(
    val graphicsTier: GraphicsTier,
    val availableMemoryMb: Int,
    val averageFrameTimeMs: Double?,
    val thermalPressure: ThermalPressure
)

sealed interface QualityRequest {
    data object Automatic : QualityRequest
    data class Manual(val profile: QualityProfile) : QualityRequest
}

/**
 * Pure policy layer. Platform telemetry collection and smoothing belong to the Android runtime.
 * Severe thermal or memory pressure may cap a manual request to protect stability.
 */
object QualityManager {
    fun recommend(request: QualityRequest, runtime: RuntimeSnapshot): QualityProfile {
        val baseline = when (request) {
            QualityRequest.Automatic -> when (runtime.graphicsTier) {
                GraphicsTier.ENTRY -> QualityProfile.LOW
                GraphicsTier.MID -> QualityProfile.BALANCED
                GraphicsTier.HIGH -> QualityProfile.HIGH
            }
            is QualityRequest.Manual -> request.profile
        }

        if (runtime.thermalPressure == ThermalPressure.SEVERE || runtime.availableMemoryMb < 180) {
            return QualityProfile.LOW
        }

        val thermallyCapped = when (runtime.thermalPressure) {
            ThermalPressure.MODERATE -> if (baseline.rank > QualityProfile.BALANCED.rank) {
                QualityProfile.BALANCED
            } else baseline
            ThermalPressure.LIGHT -> if (baseline == QualityProfile.ULTRA) QualityProfile.HIGH else baseline
            ThermalPressure.NONE, ThermalPressure.UNKNOWN, ThermalPressure.SEVERE -> baseline
        }

        if (runtime.availableMemoryMb < 350) {
            return if (thermallyCapped.rank > QualityProfile.LOW.rank) QualityProfile.LOW else thermallyCapped
        }

        val frameTime = runtime.averageFrameTimeMs
        return when {
            frameTime != null && frameTime.isFinite() && frameTime > 40.0 -> thermallyCapped.lower()
            frameTime != null && frameTime.isFinite() && frameTime > 0.0 && frameTime < 18.0 &&
                runtime.availableMemoryMb >= 1_500 &&
                runtime.thermalPressure == ThermalPressure.NONE &&
                thermallyCapped.rank < QualityProfile.ULTRA.rank -> thermallyCapped.higher()
            else -> thermallyCapped
        }
    }
}


data class QualityBudget(
    val maxParticles: Int,
    val renderScale: Float,
    val targetFramesPerSecond: Int,
    val simulationUpdatesPerSecond: Int
)

/**
 * Conservative starting budgets. These values are configuration defaults, not benchmark claims.
 * Device-specific tuning must be based on sustained physical-device measurements.
 */
fun QualityProfile.budget(): QualityBudget = when (this) {
    QualityProfile.LOW -> QualityBudget(
        maxParticles = 2_000,
        renderScale = 0.65f,
        targetFramesPerSecond = 30,
        simulationUpdatesPerSecond = 30
    )
    QualityProfile.BALANCED -> QualityBudget(
        maxParticles = 8_000,
        renderScale = 0.80f,
        targetFramesPerSecond = 45,
        simulationUpdatesPerSecond = 45
    )
    QualityProfile.HIGH -> QualityBudget(
        maxParticles = 20_000,
        renderScale = 1.0f,
        targetFramesPerSecond = 60,
        simulationUpdatesPerSecond = 60
    )
    QualityProfile.ULTRA -> QualityBudget(
        maxParticles = 40_000,
        renderScale = 1.0f,
        targetFramesPerSecond = 60,
        simulationUpdatesPerSecond = 60
    )
}
