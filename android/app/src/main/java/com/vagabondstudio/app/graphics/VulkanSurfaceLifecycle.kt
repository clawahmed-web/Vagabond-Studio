package com.vagabondstudio.app.graphics

/** Small deterministic state machine for the lifetime of a diagnostic Android Surface. */
internal class VulkanSurfaceLifecycle {
    enum class State { DETACHED, AVAILABLE, PROBING, RESULT_READY, DESTROYED }

    var state: State = State.DETACHED
        private set
    var generation: Long = 0
        private set

    @Synchronized fun onCreated(): Long {
        generation += 1
        state = State.AVAILABLE
        return generation
    }

    @Synchronized fun beginProbe(expectedGeneration: Long): Boolean {
        if (expectedGeneration != generation || state != State.AVAILABLE) return false
        state = State.PROBING
        return true
    }

    @Synchronized fun isProbeActive(expectedGeneration: Long): Boolean =
        expectedGeneration == generation && state == State.PROBING

    @Synchronized fun isResultCurrent(expectedGeneration: Long): Boolean =
        expectedGeneration == generation && state == State.RESULT_READY

    @Synchronized fun completeProbe(expectedGeneration: Long): Boolean {
        if (expectedGeneration != generation || state != State.PROBING) return false
        state = State.RESULT_READY
        return true
    }

    @Synchronized fun onDestroyed() {
        generation += 1
        state = State.DESTROYED
    }

    @Synchronized fun detach() {
        generation += 1
        state = State.DETACHED
    }
}
