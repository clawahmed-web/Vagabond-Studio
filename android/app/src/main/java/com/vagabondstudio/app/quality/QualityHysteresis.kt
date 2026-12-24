package com.vagabondstudio.app.quality

/**
 * Prevents automatic quality from oscillating on noisy short-term samples.
 * Downshifts require repeated confirmation; upgrades require more evidence.
 * Emergency memory/thermal protection bypasses the delay.
 */
class QualityHysteresis(
    initialProfile: QualityProfile = QualityProfile.BALANCED,
    private val downshiftConfirmations: Int = 2,
    private val upshiftConfirmations: Int = 3
) {
    init {
        require(downshiftConfirmations >= 1)
        require(upshiftConfirmations >= 1)
    }

    private var current = initialProfile
    private var pending: QualityProfile? = null
    private var confirmations = 0

    fun update(candidate: QualityProfile, emergency: Boolean = false): QualityProfile {
        if (emergency) {
            current = candidate
            clearPending()
            return current
        }
        if (candidate == current) {
            clearPending()
            return current
        }
        if (pending != candidate) {
            pending = candidate
            confirmations = 1
        } else {
            confirmations += 1
        }
        val threshold = if (candidate.rank < current.rank) {
            downshiftConfirmations
        } else {
            upshiftConfirmations
        }
        if (confirmations >= threshold) {
            current = candidate
            clearPending()
        }
        return current
    }

    fun force(profile: QualityProfile): QualityProfile {
        current = profile
        clearPending()
        return current
    }

    private fun clearPending() {
        pending = null
        confirmations = 0
    }
}
