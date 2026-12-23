package com.vagabondstudio.app.graphics

import android.content.Context
import android.opengl.GLES20
import android.opengl.GLSurfaceView
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.Choreographer
import com.vagabondstudio.app.model.SceneDocument
import com.vagabondstudio.app.model.SceneBlendMode
import com.vagabondstudio.app.model.SceneNode
import com.vagabondstudio.app.model.SceneNodeType
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10
import kotlin.math.cos
import kotlin.math.sin
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.math.roundToInt

/**
 * Minimal real OpenGL ES 2.0 preview renderer.
 *
 * The GLSurfaceView owns a dedicated GL thread and recreates resources after context loss.
 * No project files or user content are touched by this preview.
 */
class StudioGlSurfaceView(
    context: Context,
    private val onStatusChanged: (String) -> Unit = {},
    private val onPerformanceSample: (Double?) -> Unit = {},
    private val onCapabilitiesChanged: (GlRuntimeCapabilities?) -> Unit = {}
) : GLSurfaceView(context), PreviewBackendController {

    private val renderer = FlowerPreviewRenderer(
        onStatusChanged,
        onPerformanceSample,
        onCapabilitiesChanged
    )
    private val previewReleased = AtomicBoolean(false)
    private val framePacingPolicy = FramePacingPolicy()
    @Volatile private var targetFramesPerSecond = 60
    @Volatile private var frameSchedulerActive = false
    private val frameCallback = object : Choreographer.FrameCallback {
        override fun doFrame(frameTimeNanos: Long) {
            if (!frameSchedulerActive) return
            val refreshRate = display?.refreshRate?.roundToInt()?.coerceIn(1, 240) ?: 60
            if (framePacingPolicy.shouldRequestRender(frameTimeNanos, targetFramesPerSecond, refreshRate)) requestRender()
            if (frameSchedulerActive) Choreographer.getInstance().postFrameCallback(this)
        }
    }

    override fun updateScene(scene: SceneDocument) {
        if (previewReleased.get()) return
        queueEvent {
            if (!previewReleased.get()) renderer.updateScene(scene)
        }
    }

    override fun updateQualityBudget(maxParticles: Int, simulationUpdatesPerSecond: Int, renderScale: Float, targetFps: Int) {
        if (previewReleased.get()) return
        targetFramesPerSecond = targetFps.coerceIn(1, 60)
        queueEvent {
            if (!previewReleased.get()) renderer.updateQualityBudget(maxParticles, simulationUpdatesPerSecond, renderScale)
        }
    }

    override fun resumeRendering() = onResume()

    override fun pauseRendering() = onPause()

    override fun onResume() {
        super.onResume()
        startFrameScheduler()
    }

    override fun onPause() {
        stopFrameScheduler()
        super.onPause()
    }

    private fun startFrameScheduler() {
        if (frameSchedulerActive || previewReleased.get()) return
        frameSchedulerActive = true
        framePacingPolicy.reset()
        Choreographer.getInstance().postFrameCallback(frameCallback)
    }

    private fun stopFrameScheduler() {
        frameSchedulerActive = false
        Choreographer.getInstance().removeFrameCallback(frameCallback)
        framePacingPolicy.reset()
    }


    /**
     * Enqueues native simulation cleanup on the GL thread.
     * Call before onPause() when the view is permanently removed.
     */
    override fun releasePreview() {
        if (!previewReleased.compareAndSet(false, true)) return
        queueEvent { renderer.release() }
    }

    override fun onDetachedFromWindow() {
        stopFrameScheduler()
        releasePreview()
        super.onDetachedFromWindow()
    }

    init {
        setEGLContextClientVersion(2)
        preserveEGLContextOnPause = true
        setRenderer(renderer)
        renderMode = RENDERMODE_WHEN_DIRTY
    }
}

private class FlowerPreviewRenderer(
    private val onStatusChanged: (String) -> Unit,
    private val onPerformanceSample: (Double?) -> Unit,
    private val onCapabilitiesChanged: (GlRuntimeCapabilities?) -> Unit
) : GLSurfaceView.Renderer {

    private var program = 0
    private var scene: SceneDocument? = null
    private var positionHandle = -1
    private var colorHandle = -1
    private var timeHandle = -1
    private var roundPointsHandle = -1
    private var transformHandle = -1
    private var opacityHandle = -1
    private var tintHandle = -1
    private var effectTypeHandle = -1
    private var effectIntensityHandle = -1
    private var effectSpeedHandle = -1
    private var petalBuffer: FloatBuffer? = null
    private var particleBuffer: FloatBuffer? = null
    private var waterBuffer: FloatBuffer? = null
    private var iceBuffer: FloatBuffer? = null
    private var iceBuffers: Map<Int, FloatBuffer> = emptyMap()
    private var glyphBuffer: FloatBuffer? = null
    private var pointCloudBuffer: FloatBuffer? = null
    private var pointCloudBuffers: Map<Int, FloatBuffer> = emptyMap()
    private var particleData = FloatArray(MAX_RENDERED_PARTICLES * FLOATS_PER_VERTEX)
    private var particleSnapshotBuffer: FloatBuffer? = null
    private var activeParticleBudget = SceneGeometry.PARTICLE_COUNT.coerceIn(1, MAX_RENDERED_PARTICLES)
    private var simulationUpdatesPerSecond = 60
    private var simulationAccumulatorSeconds = 1.0f / simulationUpdatesPerSecond
    private var startNanos = 0L
    private var lastFrameNanos = 0L
    private var lastPerformancePublishNanos = 0L
    private val frameTimeWindow = com.vagabondstudio.app.quality.FrameTimeWindow(60)
    private val nativeParticleBridge = NativeParticleBridge()
    private var nativeParticleHandle = 0L
    private var nativeParticleAvailable = false
    private var activeParticleCount = 0
    private var activeEmitterNodeId: String? = null
    private var configuredEmitterSignature: EmitterSignature? = null
    private var released = false
    private var surfaceWidth = 1
    private var surfaceHeight = 1
    private var renderScale = 1f
    private var maxTextureSize = 2_048
    private var renderFramebuffer = 0
    private var renderTexture = 0
    private var renderTargetWidth = 1
    private var renderTargetHeight = 1
    private var blitProgram = 0
    private var blitPositionHandle = -1
    private var blitSamplerHandle = -1
    private var renderTargetAvailable = false
    private val blitQuadBuffer = ByteBuffer.allocateDirect(8 * Float.SIZE_BYTES).order(ByteOrder.nativeOrder()).asFloatBuffer().apply {
        put(floatArrayOf(-1f, -1f, 1f, -1f, -1f, 1f, 1f, 1f)); position(0)
    }

    private data class EmitterSignature(
        val nodeId: String?,
        val emissionRate: Float,
        val lifetimeMin: Float,
        val lifetimeMax: Float,
        val speedMin: Float,
        val speedMax: Float,
        val directionRadians: Float,
        val spreadRadians: Float,
        val particleSize: Float
    )

    fun updateScene(value: SceneDocument) {
        if (released) return
        scene = value
        configureNativeEmitter(value)
    }

    fun updateQualityBudget(maxParticles: Int, updatesPerSecond: Int, requestedRenderScale: Float) {
        if (released) return
        val boundedParticles = maxParticles.coerceIn(1, MAX_RENDERED_PARTICLES)
        val boundedUpdates = updatesPerSecond.coerceIn(1, 60)
        val boundedScale = if (requestedRenderScale.isFinite()) requestedRenderScale.coerceIn(0.5f, 1f) else 1f
        if (boundedParticles == activeParticleBudget && boundedUpdates == simulationUpdatesPerSecond && boundedScale == renderScale) return
        activeParticleBudget = boundedParticles
        simulationUpdatesPerSecond = boundedUpdates
        renderScale = boundedScale
        simulationAccumulatorSeconds = 1.0f / simulationUpdatesPerSecond
        if (nativeParticleHandle != 0L && nativeParticleAvailable) nativeParticleBridge.setMaxParticles(nativeParticleHandle, activeParticleBudget)
        if (surfaceWidth > 1 && surfaceHeight > 1) configureRenderTarget(surfaceWidth, surfaceHeight)
        postStatus("Quality budget active · $activeParticleBudget particles · $simulationUpdatesPerSecond simulation updates/sec · ${(renderScale * 100).roundToInt()}% render scale")
    }

    fun release() {
        if (released) return
        released = true
        if (nativeParticleHandle != 0L) {
            nativeParticleBridge.destroy(nativeParticleHandle)
            nativeParticleHandle = 0L
        }
        releaseRenderTarget()
        if (blitProgram != 0) { GLES20.glDeleteProgram(blitProgram); blitProgram = 0 }
        nativeParticleAvailable = false
        activeParticleCount = 0
        activeEmitterNodeId = null
        configuredEmitterSignature = null
    }

    override fun onSurfaceCreated(gl: GL10?, config: EGLConfig?) {
        GLES20.glClearColor(0.025f, 0.035f, 0.085f, 1f)
        GLES20.glDisable(GLES20.GL_DEPTH_TEST)
        GLES20.glEnable(GLES20.GL_BLEND)
        GLES20.glBlendFunc(GLES20.GL_SRC_ALPHA, GLES20.GL_ONE_MINUS_SRC_ALPHA)

        val capabilities = runCatching { GlRuntimeProbe.capture() }.getOrNull()
        Handler(Looper.getMainLooper()).post { onCapabilitiesChanged(capabilities) }
        val vulkanCapabilities = if (nativeParticleBridge.isAvailable) {
            runCatching {
                VulkanRuntimeCapabilities.fromNativeSnapshot(nativeParticleBridge.probeVulkanCapabilities())
            }.getOrNull()
        } else null
        val vulkanSummary = vulkanCapabilities?.diagnosticSummary() ?: "Vulkan native probe unavailable"
        val rendererSelection = RendererBackendSelector.select(capabilities)
        maxTextureSize = capabilities?.maxTextureSize?.coerceAtLeast(1) ?: 2_048
        renderFramebuffer = 0; renderTexture = 0; renderTargetAvailable = false; blitProgram = 0
        if (rendererSelection.backend == ActiveRendererBackend.NONE) {
            postStatus(rendererSelection.explanation)
            return
        }

        program = 0 // A recreated EGL context no longer owns the previous program.
        program = createProgram(VERTEX_SHADER, FRAGMENT_SHADER)
        if (program == 0) {
            postStatus("OpenGL ES available; preview shader setup failed")
            return
        }
        blitProgram = createProgram(BLIT_VERTEX_SHADER, BLIT_FRAGMENT_SHADER)
        blitPositionHandle = if (blitProgram != 0) GLES20.glGetAttribLocation(blitProgram, "aPosition") else -1
        blitSamplerHandle = if (blitProgram != 0) GLES20.glGetUniformLocation(blitProgram, "uTexture") else -1

        positionHandle = GLES20.glGetAttribLocation(program, "aPosition")
        colorHandle = GLES20.glGetAttribLocation(program, "aColor")
        timeHandle = GLES20.glGetUniformLocation(program, "uTime")
        roundPointsHandle = GLES20.glGetUniformLocation(program, "uRoundPoints")
        transformHandle = GLES20.glGetUniformLocation(program, "uTransform")
        opacityHandle = GLES20.glGetUniformLocation(program, "uOpacity")
        tintHandle = GLES20.glGetUniformLocation(program, "uTint")
        effectTypeHandle = GLES20.glGetUniformLocation(program, "uEffectType")
        effectIntensityHandle = GLES20.glGetUniformLocation(program, "uEffectIntensity")
        effectSpeedHandle = GLES20.glGetUniformLocation(program, "uEffectSpeed")
        if (positionHandle < 0 || colorHandle < 0 || timeHandle < 0 || roundPointsHandle < 0 ||
            transformHandle < 0 || opacityHandle < 0 || tintHandle < 0 || effectTypeHandle < 0 ||
            effectIntensityHandle < 0 || effectSpeedHandle < 0
        ) {
            GLES20.glDeleteProgram(program)
            program = 0
            postStatus("OpenGL ES active; required shader inputs unavailable")
            return
        }

        petalBuffer = directFloatBuffer(createPetalGeometry())
        particleData = FloatArray(MAX_RENDERED_PARTICLES * FLOATS_PER_VERTEX)
        particleBuffer = directFloatBuffer(particleData)
        particleSnapshotBuffer = directFloatBuffer(FloatArray(MAX_RENDERED_PARTICLES * PARTICLE_SNAPSHOT_STRIDE))
        waterBuffer = directFloatBuffer(createWaterGeometry())
        iceBuffer = directFloatBuffer(createIceGeometry())
        iceBuffers = (4..16).associateWith { facets -> directFloatBuffer(SceneGeometry.ice(facets)) }
        glyphBuffer = directFloatBuffer(createGlyphGeometry())
        pointCloudBuffer = directFloatBuffer(createPointCloudGeometry())
        pointCloudBuffers = (16..POINT_CLOUD_COUNT step 16).associateWith { count -> directFloatBuffer(SceneGeometry.pointCloud(count)) }
        if (!released) configureNativeEmitter(scene)
        startNanos = System.nanoTime()
        lastFrameNanos = startNanos
        lastPerformancePublishNanos = startNanos

        val observedCapabilities = capabilities
        if (observedCapabilities == null) {
            postStatus("OpenGL ES 2.0 active · capability query unavailable")
        } else {
            postStatus(
                "${rendererSelection.explanation} " +
                    "${observedCapabilities.diagnosticSummary()} · " +
                    "${observedCapabilities.maxVertexAttributes} vertex attributes · " +
                    "${observedCapabilities.maxCombinedTextureUnits} texture units · $vulkanSummary"
            )
        }
    }


    /**
     * One bounded native simulation is currently shared by the preview.
     * The first visible emitter owns its configuration; later emitters are not
     * rendered as duplicate copies of the same particle snapshot.
     */
    private fun configureNativeEmitter(value: SceneDocument?) {
        val emitter = value?.nodes?.firstOrNull {
            it.type == SceneNodeType.PARTICLE_EMITTER && it.visible
        }
        val signature = EmitterSignature(
            nodeId = emitter?.id,
            emissionRate = emitter?.emissionRate ?: 90f,
            lifetimeMin = emitter?.lifetimeMin ?: 0.8f,
            lifetimeMax = emitter?.lifetimeMax ?: 2.4f,
            speedMin = emitter?.speedMin ?: 0.12f,
            speedMax = emitter?.speedMax ?: 0.48f,
            directionRadians = emitter?.directionRadians ?: -1.5707964f,
            spreadRadians = emitter?.spreadRadians ?: 6.2831855f,
            particleSize = emitter?.let { 3f + it.effectIntensity * 8f } ?: 5f
        )
        if (signature == configuredEmitterSignature && nativeParticleHandle != 0L) return
        if (nativeParticleHandle != 0L) {
            nativeParticleBridge.destroy(nativeParticleHandle)
            nativeParticleHandle = 0L
        }
        activeEmitterNodeId = signature.nodeId
        configuredEmitterSignature = signature
        if (!nativeParticleBridge.isAvailable) {
            nativeParticleAvailable = false
            return
        }
        nativeParticleHandle = nativeParticleBridge.create(
            maxParticles = activeParticleBudget,
            emissionRate = signature.emissionRate,
            lifetimeMin = signature.lifetimeMin,
            lifetimeMax = signature.lifetimeMax,
            speedMin = signature.speedMin,
            speedMax = signature.speedMax,
            particleSize = signature.particleSize,
            randomSeed = 0x51A7E123,
            directionRadians = signature.directionRadians,
            spreadRadians = signature.spreadRadians
        )
        nativeParticleAvailable = nativeParticleHandle != 0L
    }

    override fun onSurfaceChanged(gl: GL10?, width: Int, height: Int) {
        surfaceWidth = width.coerceAtLeast(1); surfaceHeight = height.coerceAtLeast(1)
        GLES20.glBindFramebuffer(GLES20.GL_FRAMEBUFFER, 0)
        GLES20.glViewport(0, 0, surfaceWidth, surfaceHeight)
        configureRenderTarget(surfaceWidth, surfaceHeight)
    }

    override fun onDrawFrame(gl: GL10?) {
        if (released || program == 0) return
        val offscreenActive = beginRenderTarget()
        if (!offscreenActive) {
            GLES20.glBindFramebuffer(GLES20.GL_FRAMEBUFFER, 0)
            GLES20.glViewport(0, 0, surfaceWidth, surfaceHeight)
            GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT)
        }

        val frameNanos = System.nanoTime()
        val frameDurationNanos = (frameNanos - lastFrameNanos).coerceAtLeast(0L)
        val elapsed = (frameNanos - startNanos) / 1_000_000_000f
        val deltaSeconds = (frameDurationNanos / 1_000_000_000f)
            .coerceAtMost(PARTICLE_MAX_DELTA_SECONDS)
        lastFrameNanos = frameNanos
        val averageFrameTimeMs = frameTimeWindow.addFrameDurationNanos(frameDurationNanos)
        if (frameNanos - lastPerformancePublishNanos >= PERFORMANCE_PUBLISH_INTERVAL_NANOS) {
            lastPerformancePublishNanos = frameNanos
            Handler(Looper.getMainLooper()).post { onPerformanceSample(averageFrameTimeMs) }
        }
        simulationAccumulatorSeconds = (simulationAccumulatorSeconds + deltaSeconds)
            .coerceAtMost(PARTICLE_MAX_DELTA_SECONDS * 2f)
        val simulationStep = 1.0f / simulationUpdatesPerSecond
        if (simulationAccumulatorSeconds >= simulationStep) {
            val simulationDelta = simulationAccumulatorSeconds.coerceAtMost(PARTICLE_MAX_DELTA_SECONDS)
            simulationAccumulatorSeconds = (simulationAccumulatorSeconds - simulationDelta).coerceAtLeast(0f)
            updateParticles(simulationDelta, elapsed)
        }
        GLES20.glUseProgram(program)
        GLES20.glUniform1f(timeHandle, elapsed)

        val activeScene = scene
        if (activeScene == null || activeScene.nodes.isEmpty()) {
            drawGeometry(
                buffer = petalBuffer ?: return,
                vertexCount = PETAL_VERTEX_COUNT,
                mode = GLES20.GL_TRIANGLES,
                roundPoints = false
            )
            drawGeometry(
                buffer = particleBuffer ?: return,
                vertexCount = activeParticleCount,
                mode = GLES20.GL_POINTS,
                roundPoints = true
            )
        } else {
            val worldMatrices = SceneTransform.resolveWorldMatrices(activeScene)
            activeScene.nodes.forEach { node ->
                val transform = worldMatrices[node.id] ?: return@forEach
                applyBlendMode(node.blendMode)
                when (node.type) {
                    SceneNodeType.FLOWER -> drawGeometry(
                        buffer = petalBuffer ?: return,
                        vertexCount = PETAL_VERTEX_COUNT,
                        mode = GLES20.GL_TRIANGLES,
                        roundPoints = false,
                        transform = transform,
                        opacity = node.opacity,
                        tintRed = node.tintRed,
                        tintGreen = node.tintGreen,
                        tintBlue = node.tintBlue
                    )
                    SceneNodeType.PARTICLE_EMITTER -> {
                        if (node.id == activeEmitterNodeId) {
                            drawGeometry(
                                buffer = particleBuffer ?: return,
                                vertexCount = activeParticleCount,
                                mode = GLES20.GL_POINTS,
                                roundPoints = true,
                                transform = transform,
                                opacity = node.opacity,
                                tintRed = node.tintRed,
                                tintGreen = node.tintGreen,
                                tintBlue = node.tintBlue,
                                effectType = 2f,
                                effectIntensity = node.effectIntensity,
                                effectSpeed = node.effectSpeed
                            )
                        }
                    }
                    SceneNodeType.WATER_SURFACE -> drawGeometry(
                        buffer = waterBuffer ?: return,
                        vertexCount = WATER_VERTEX_COUNT,
                        mode = GLES20.GL_TRIANGLES,
                        roundPoints = false,
                        transform = transform,
                        opacity = node.opacity,
                        tintRed = node.tintRed,
                        tintGreen = node.tintGreen,
                        tintBlue = node.tintBlue,
                        effectType = 1f,
                        effectIntensity = node.effectIntensity,
                        effectSpeed = node.effectSpeed
                    )
                    SceneNodeType.ICE_CRYSTAL -> {
                        val facets = (4f + node.effectIntensity * 12f).roundToInt().coerceIn(4, 16)
                        drawGeometry(
                        buffer = iceBuffers[facets] ?: iceBuffer ?: return,
                        vertexCount = facets * 3,
                        mode = GLES20.GL_TRIANGLES,
                        roundPoints = false,
                        transform = transform,
                        opacity = node.opacity,
                        tintRed = node.tintRed,
                        tintGreen = node.tintGreen,
                        tintBlue = node.tintBlue
                    )
                    }
                    SceneNodeType.IMAGE_GLYPH_FIELD -> drawGeometry(
                        buffer = glyphBuffer ?: return,
                        vertexCount = GLYPH_VERTEX_COUNT,
                        mode = GLES20.GL_TRIANGLES,
                        roundPoints = false,
                        transform = transform,
                        opacity = node.opacity,
                        tintRed = node.tintRed,
                        tintGreen = node.tintGreen,
                        tintBlue = node.tintBlue
                    )
                    SceneNodeType.POINT_CLOUD -> {
                        val density = ((16f + node.effectIntensity * (POINT_CLOUD_COUNT - 16)) / 16f)
                            .roundToInt().times(16).coerceIn(16, POINT_CLOUD_COUNT)
                        drawGeometry(
                        buffer = pointCloudBuffers[density] ?: pointCloudBuffer ?: return,
                        vertexCount = density,
                        mode = GLES20.GL_POINTS,
                        roundPoints = true,
                        transform = transform,
                        opacity = node.opacity,
                        tintRed = node.tintRed,
                        tintGreen = node.tintGreen,
                        tintBlue = node.tintBlue
                    )
                    }
                }
            }
        }

        GLES20.glUseProgram(0)
        if (offscreenActive) presentRenderTarget()
    }

    private fun configureRenderTarget(width: Int, height: Int) {
        releaseRenderTarget()
        if (renderScale >= 0.999f || blitProgram == 0 || blitPositionHandle < 0 || blitSamplerHandle < 0) return
        val dimensions = RenderTargetSizing.calculate(width, height, renderScale, maxTextureSize)
        val textures = IntArray(1); val framebuffers = IntArray(1)
        GLES20.glGenTextures(1, textures, 0); GLES20.glGenFramebuffers(1, framebuffers, 0)
        if (textures[0] == 0 || framebuffers[0] == 0) {
            if (textures[0] != 0) GLES20.glDeleteTextures(1, textures, 0)
            if (framebuffers[0] != 0) GLES20.glDeleteFramebuffers(1, framebuffers, 0)
            postStatus("Scaled render target unavailable; using full-resolution preview"); return
        }
        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, textures[0])
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MIN_FILTER, GLES20.GL_LINEAR)
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MAG_FILTER, GLES20.GL_LINEAR)
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_S, GLES20.GL_CLAMP_TO_EDGE)
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_T, GLES20.GL_CLAMP_TO_EDGE)
        GLES20.glTexImage2D(GLES20.GL_TEXTURE_2D, 0, GLES20.GL_RGBA, dimensions.width, dimensions.height, 0, GLES20.GL_RGBA, GLES20.GL_UNSIGNED_BYTE, null)
        GLES20.glBindFramebuffer(GLES20.GL_FRAMEBUFFER, framebuffers[0])
        GLES20.glFramebufferTexture2D(GLES20.GL_FRAMEBUFFER, GLES20.GL_COLOR_ATTACHMENT0, GLES20.GL_TEXTURE_2D, textures[0], 0)
        val complete = GLES20.glCheckFramebufferStatus(GLES20.GL_FRAMEBUFFER) == GLES20.GL_FRAMEBUFFER_COMPLETE
        GLES20.glBindFramebuffer(GLES20.GL_FRAMEBUFFER, 0); GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, 0)
        if (!complete) {
            GLES20.glDeleteTextures(1, textures, 0); GLES20.glDeleteFramebuffers(1, framebuffers, 0)
            postStatus("Scaled framebuffer incomplete; using full-resolution preview"); return
        }
        renderTexture = textures[0]; renderFramebuffer = framebuffers[0]
        renderTargetWidth = dimensions.width; renderTargetHeight = dimensions.height
        renderTargetAvailable = true
        postStatus("Scaled render target active · ${dimensions.width}×${dimensions.height}")
    }

    private fun beginRenderTarget(): Boolean {
        if (!renderTargetAvailable || renderFramebuffer == 0) return false
        GLES20.glBindFramebuffer(GLES20.GL_FRAMEBUFFER, renderFramebuffer)
        GLES20.glViewport(0, 0, renderTargetWidth, renderTargetHeight)
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT)
        return true
    }

    private fun presentRenderTarget() {
        GLES20.glBindFramebuffer(GLES20.GL_FRAMEBUFFER, 0)
        GLES20.glViewport(0, 0, surfaceWidth, surfaceHeight)
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT)
        GLES20.glDisable(GLES20.GL_BLEND)
        GLES20.glUseProgram(blitProgram)
        GLES20.glActiveTexture(GLES20.GL_TEXTURE0); GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, renderTexture)
        GLES20.glUniform1i(blitSamplerHandle, 0)
        blitQuadBuffer.position(0)
        GLES20.glEnableVertexAttribArray(blitPositionHandle)
        GLES20.glVertexAttribPointer(blitPositionHandle, 2, GLES20.GL_FLOAT, false, 0, blitQuadBuffer)
        GLES20.glDrawArrays(GLES20.GL_TRIANGLE_STRIP, 0, 4)
        GLES20.glDisableVertexAttribArray(blitPositionHandle)
        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, 0); GLES20.glUseProgram(0)
        GLES20.glEnable(GLES20.GL_BLEND)
    }

    private fun releaseRenderTarget() {
        if (renderTexture != 0) GLES20.glDeleteTextures(1, intArrayOf(renderTexture), 0)
        if (renderFramebuffer != 0) GLES20.glDeleteFramebuffers(1, intArrayOf(renderFramebuffer), 0)
        renderTexture = 0; renderFramebuffer = 0; renderTargetAvailable = false
    }

    /** Selects an ES 2.0 fixed-function blend equation for the current layer. */
    private fun applyBlendMode(blendMode: SceneBlendMode) {
        when (blendMode) {
            SceneBlendMode.NORMAL -> GLES20.glBlendFuncSeparate(
                GLES20.GL_SRC_ALPHA, GLES20.GL_ONE_MINUS_SRC_ALPHA,
                GLES20.GL_ONE, GLES20.GL_ONE_MINUS_SRC_ALPHA
            )
            SceneBlendMode.MULTIPLY -> GLES20.glBlendFuncSeparate(
                GLES20.GL_DST_COLOR, GLES20.GL_ONE_MINUS_SRC_ALPHA,
                GLES20.GL_ONE, GLES20.GL_ONE_MINUS_SRC_ALPHA
            )
            SceneBlendMode.ADDITIVE -> GLES20.glBlendFuncSeparate(
                GLES20.GL_SRC_ALPHA, GLES20.GL_ONE,
                GLES20.GL_ONE, GLES20.GL_ONE_MINUS_SRC_ALPHA
            )
        }
    }

    private fun drawGeometry(
        buffer: FloatBuffer,
        vertexCount: Int,
        mode: Int,
        roundPoints: Boolean,
        transform: FloatArray = IDENTITY_TRANSFORM,
        opacity: Float = 1f,
        tintRed: Float = 1f,
        tintGreen: Float = 1f,
        tintBlue: Float = 1f,
        effectType: Float = 0f,
        effectIntensity: Float = 0.5f,
        effectSpeed: Float = 1f
    ) {
        buffer.position(0)
        GLES20.glUniform1f(roundPointsHandle, if (roundPoints) 1f else 0f)
        GLES20.glUniformMatrix4fv(transformHandle, 1, false, transform, 0)
        GLES20.glUniform1f(opacityHandle, opacity.coerceIn(0f, 1f))
        GLES20.glUniform1f(effectTypeHandle, effectType)
        GLES20.glUniform1f(effectIntensityHandle, effectIntensity.coerceIn(0f, 1f))
        GLES20.glUniform1f(effectSpeedHandle, effectSpeed.coerceIn(0f, 4f))
        GLES20.glUniform3f(
            tintHandle,
            tintRed.coerceIn(0f, 1f),
            tintGreen.coerceIn(0f, 1f),
            tintBlue.coerceIn(0f, 1f)
        )

        val positions = buffer.duplicate().apply { position(0) }
        val colors = buffer.duplicate().apply { position(2) }

        GLES20.glEnableVertexAttribArray(positionHandle)
        GLES20.glEnableVertexAttribArray(colorHandle)
        GLES20.glVertexAttribPointer(
            positionHandle, 2, GLES20.GL_FLOAT, false, STRIDE_BYTES, positions
        )
        GLES20.glVertexAttribPointer(
            colorHandle, 4, GLES20.GL_FLOAT, false, STRIDE_BYTES, colors
        )
        GLES20.glDrawArrays(mode, 0, vertexCount)
        GLES20.glDisableVertexAttribArray(positionHandle)
        GLES20.glDisableVertexAttribArray(colorHandle)
    }


    /**
     * Advances the bounded native simulation on the GL thread and packs its
     * snapshot into the renderer's interleaved position/RGBA buffer.
     */
    /**
     * Advances the bounded native simulation and writes directly into a reusable
     * direct FloatBuffer. The native side emits x/y/opacity triples.
     */
    private fun updateParticles(deltaSeconds: Float, elapsed: Float) {
        if (nativeParticleAvailable) {
            val snapshot = particleSnapshotBuffer
            if (snapshot != null) {
                snapshot.position(0)
                activeParticleCount = nativeParticleBridge.updateInto(
                    nativeParticleHandle,
                    deltaSeconds,
                    snapshot
                ).coerceIn(0, activeParticleBudget)
                for (index in 0 until activeParticleCount) {
                    val source = index * PARTICLE_SNAPSHOT_STRIDE
                    val target = index * FLOATS_PER_VERTEX
                    particleData[target] = snapshot.get(source)
                    particleData[target + 1] = snapshot.get(source + 1)
                    particleData[target + 2] = 0.8f
                    particleData[target + 3] = 0.8f
                    particleData[target + 4] = 1f
                    particleData[target + 5] = snapshot.get(source + 2).coerceIn(0f, 1f)
                }
            } else {
                activeParticleCount = 0
            }
        } else {
            activeParticleCount = activeParticleBudget
            for (index in 0 until activeParticleBudget) {
                val offset = index * FLOATS_PER_VERTEX
                val seed = index.toFloat()
                val angle = seed * 2.3999632f + elapsed * (0.12f + (index % 5) * 0.025f)
                val radius = 0.48f + 0.10f * sin(seed * 1.71f)
                particleData[offset] = cos(angle) * radius
                particleData[offset + 1] = sin(angle) * radius
                particleData[offset + 2] = 0.8f
                particleData[offset + 3] = 0.8f
                particleData[offset + 4] = 1f
                particleData[offset + 5] = 0.8f
            }
        }
        particleBuffer?.apply {
            position(0)
            put(particleData, 0, activeParticleBudget * FLOATS_PER_VERTEX)
            position(0)
        }
    }

    private fun createPetalGeometry(): FloatArray = SceneGeometry.flower()

    /**
     * A gently undulating filled water band. Each segment is two triangles;
     * vertex colors provide a simple depth gradient without texture dependencies.
     */
    private fun createWaterGeometry(): FloatArray = SceneGeometry.water()

    /** Eight-facet crystalline shard rendered as a fan of tinted triangular faces. */
    private fun createIceGeometry(): FloatArray = SceneGeometry.ice()

    /**
     * A compact field of abstract glyph marks. Marks are built from tiny
     * triangles so they work on the ES 2.0 baseline without line-width assumptions.
     */
    private fun createGlyphGeometry(): FloatArray = SceneGeometry.glyphs()

    private fun appendQuad(
        target: MutableList<Float>,
        centerX: Float,
        centerY: Float,
        halfWidth: Float,
        halfHeight: Float,
        red: Float,
        green: Float,
        blue: Float,
        alpha: Float
    ) {
        val left = centerX - halfWidth
        val right = centerX + halfWidth
        val bottom = centerY - halfHeight
        val top = centerY + halfHeight
        appendVertex(target, left, bottom, red, green, blue, alpha)
        appendVertex(target, right, bottom, red, green, blue, alpha)
        appendVertex(target, right, top, red, green, blue, alpha)
        appendVertex(target, left, bottom, red, green, blue, alpha)
        appendVertex(target, right, top, red, green, blue, alpha)
        appendVertex(target, left, top, red, green, blue, alpha)
    }

    /** Deterministic spiral cloud; positions are stable between frames. */
    private fun createPointCloudGeometry(): FloatArray = SceneGeometry.pointCloud()

    private fun createParticleGeometry(): FloatArray = SceneGeometry.particles()

    private fun appendVertex(
        target: MutableList<Float>,
        x: Float,
        y: Float,
        red: Float,
        green: Float,
        blue: Float,
        alpha: Float
    ) {
        target.add(x)
        target.add(y)
        target.add(red)
        target.add(green)
        target.add(blue)
        target.add(alpha)
    }

    private fun directFloatBuffer(values: FloatArray): FloatBuffer =
        ByteBuffer.allocateDirect(values.size * Float.SIZE_BYTES)
            .order(ByteOrder.nativeOrder())
            .asFloatBuffer()
            .apply { put(values); position(0) }

    private fun createProgram(vertexSource: String, fragmentSource: String): Int {
        val vertex = compileShader(GLES20.GL_VERTEX_SHADER, vertexSource)
        if (vertex == 0) return 0
        val fragment = compileShader(GLES20.GL_FRAGMENT_SHADER, fragmentSource)
        if (fragment == 0) {
            GLES20.glDeleteShader(vertex)
            return 0
        }

        val linked = GLES20.glCreateProgram()
        if (linked == 0) {
            GLES20.glDeleteShader(vertex)
            GLES20.glDeleteShader(fragment)
            return 0
        }

        GLES20.glAttachShader(linked, vertex)
        GLES20.glAttachShader(linked, fragment)
        GLES20.glLinkProgram(linked)
        val status = IntArray(1)
        GLES20.glGetProgramiv(linked, GLES20.GL_LINK_STATUS, status, 0)
        GLES20.glDeleteShader(vertex)
        GLES20.glDeleteShader(fragment)

        if (status[0] == 0) {
            Log.e(TAG, "Program link failed: ${GLES20.glGetProgramInfoLog(linked)}")
            GLES20.glDeleteProgram(linked)
            return 0
        }
        return linked
    }

    private fun compileShader(type: Int, source: String): Int {
        val shader = GLES20.glCreateShader(type)
        if (shader == 0) return 0
        GLES20.glShaderSource(shader, source)
        GLES20.glCompileShader(shader)
        val status = IntArray(1)
        GLES20.glGetShaderiv(shader, GLES20.GL_COMPILE_STATUS, status, 0)
        if (status[0] == 0) {
            Log.e(TAG, "Shader compile failed: ${GLES20.glGetShaderInfoLog(shader)}")
            GLES20.glDeleteShader(shader)
            return 0
        }
        return shader
    }

    private fun postStatus(message: String) {
        Handler(Looper.getMainLooper()).post { onStatusChanged(message) }
    }

    companion object {
        private const val TAG = "VagabondGL"
        private const val PETAL_COUNT = SceneGeometry.PETAL_COUNT
        private const val WATER_SEGMENTS = SceneGeometry.WATER_SEGMENTS
        private const val WATER_VERTEX_COUNT = SceneGeometry.WATER_VERTEX_COUNT
        private const val ICE_FACETS = SceneGeometry.ICE_FACETS
        private const val ICE_VERTEX_COUNT = SceneGeometry.ICE_VERTEX_COUNT
        private const val GLYPH_MARKS = SceneGeometry.GLYPH_MARKS
        private const val GLYPH_VERTEX_COUNT = SceneGeometry.GLYPH_VERTEX_COUNT
        private const val POINT_CLOUD_COUNT = SceneGeometry.POINT_CLOUD_COUNT
        private const val PETAL_VERTEX_COUNT = SceneGeometry.PETAL_VERTEX_COUNT
        private const val MAX_RENDERED_PARTICLES = 2_000
        private const val PARTICLE_SNAPSHOT_STRIDE = 3
        private const val PARTICLE_MAX_DELTA_SECONDS = 0.05f
        private const val BLIT_VERTEX_SHADER = """
            attribute vec2 aPosition;
            varying vec2 vTexCoord;
            void main() { vTexCoord = (aPosition + 1.0) * 0.5; gl_Position = vec4(aPosition, 0.0, 1.0); }
        """
        private const val BLIT_FRAGMENT_SHADER = """
            precision mediump float;
            uniform sampler2D uTexture;
            varying vec2 vTexCoord;
            void main() { gl_FragColor = texture2D(uTexture, vTexCoord); }
        """
        private const val PERFORMANCE_PUBLISH_INTERVAL_NANOS = 2_000_000_000L
        private const val FLOATS_PER_VERTEX = SceneGeometry.FLOATS_PER_VERTEX
        private const val STRIDE_BYTES = FLOATS_PER_VERTEX * Float.SIZE_BYTES
        private const val PI_F = 3.14159265f
        private val IDENTITY_TRANSFORM = floatArrayOf(
            1f, 0f, 0f, 0f,
            0f, 1f, 0f, 0f,
            0f, 0f, 1f, 0f,
            0f, 0f, 0f, 1f
        )

        private const val VERTEX_SHADER = """
            attribute vec2 aPosition;
            attribute vec4 aColor;
            uniform float uTime;
            uniform mat4 uTransform;
            uniform float uOpacity;
            uniform vec3 uTint;
            uniform float uEffectType;
            uniform float uEffectIntensity;
            uniform float uEffectSpeed;
            varying vec4 vColor;
            void main() {
                vec2 p = aPosition;
                if (uEffectType > 0.5 && uEffectType < 1.5) {
                    p.y += sin(uTime * uEffectSpeed + aPosition.x * 8.0) * uEffectIntensity * 0.08;
                }
                gl_Position = uTransform * vec4(p, 0.0, 1.0);
                float pulse = 0.5 + 0.5 * sin(uTime * max(uEffectSpeed, 0.1) + aPosition.x * 9.0);
                gl_PointSize = uEffectType > 1.5 ? 3.0 + uEffectIntensity * 8.0 + pulse * 2.0 : 5.0 + 2.0 * pulse;
                vColor = vec4(aColor.rgb * uTint, aColor.a * uOpacity);
            }
        """

        private const val FRAGMENT_SHADER = """
            precision mediump float;
            varying vec4 vColor;
            uniform float uRoundPoints;
            void main() {
                if (uRoundPoints > 0.5) {
                    vec2 centered = gl_PointCoord - vec2(0.5);
                    if (dot(centered, centered) > 0.25) discard;
                }
                gl_FragColor = vColor;
            }
        """
    }
}
