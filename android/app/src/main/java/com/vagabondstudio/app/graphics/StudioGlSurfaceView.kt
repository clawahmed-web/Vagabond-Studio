package com.vagabondstudio.app.graphics

import android.content.Context
import android.opengl.GLES20
import android.opengl.GLSurfaceView
import android.os.Handler
import android.os.Looper
import android.util.Log
import com.vagabondstudio.app.model.SceneDocument
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10
import kotlin.math.cos
import kotlin.math.sin

/**
 * Minimal real OpenGL ES 2.0 preview renderer.
 *
 * The GLSurfaceView owns a dedicated GL thread and recreates resources after context loss.
 * No project files or user content are touched by this preview.
 */
class StudioGlSurfaceView(
    context: Context,
    private val onStatusChanged: (String) -> Unit = {}
) : GLSurfaceView(context) {

    private val renderer = FlowerPreviewRenderer(onStatusChanged)

    init {
        setEGLContextClientVersion(2)
        preserveEGLContextOnPause = true
        setRenderer(renderer)
        renderMode = RENDERMODE_CONTINUOUSLY
    }

    fun submitScene(scene: SceneDocument) {
        queueEvent { renderer.updateScene(scene) }
        requestRender()
    }
}

private class FlowerPreviewRenderer(
    private val onStatusChanged: (String) -> Unit
) : GLSurfaceView.Renderer {

    private var program = 0
    private var positionHandle = -1
    private var colorHandle = -1
    private var timeHandle = -1
    private var roundPointsHandle = -1
    private var petalBuffer: FloatBuffer? = null
    private var particleBuffer: FloatBuffer? = null
    private var sceneTrianglesBuffer: FloatBuffer? = null
    private var scenePointsBuffer: FloatBuffer? = null
    private var sceneTriangleCount = 0
    private var scenePointCount = 0
    private var currentScene = SceneDocument(id = "preview", name = "Preview", width = 1080, height = 1920)
    private var particleData = FloatArray(PARTICLE_COUNT * FLOATS_PER_VERTEX)
    private var startNanos = 0L

    override fun onSurfaceCreated(gl: GL10?, config: EGLConfig?) {
        GLES20.glClearColor(0.025f, 0.035f, 0.085f, 1f)
        GLES20.glDisable(GLES20.GL_DEPTH_TEST)
        GLES20.glEnable(GLES20.GL_BLEND)
        GLES20.glBlendFunc(GLES20.GL_SRC_ALPHA, GLES20.GL_ONE_MINUS_SRC_ALPHA)

        program = 0 // A recreated EGL context no longer owns the previous program.
        program = createProgram(VERTEX_SHADER, FRAGMENT_SHADER)
        if (program == 0) {
            postStatus("OpenGL ES available; preview shader setup failed")
            return
        }

        positionHandle = GLES20.glGetAttribLocation(program, "aPosition")
        colorHandle = GLES20.glGetAttribLocation(program, "aColor")
        timeHandle = GLES20.glGetUniformLocation(program, "uTime")
        roundPointsHandle = GLES20.glGetUniformLocation(program, "uRoundPoints")
        if (positionHandle < 0 || colorHandle < 0 || timeHandle < 0 || roundPointsHandle < 0) {
            GLES20.glDeleteProgram(program)
            program = 0
            postStatus("OpenGL ES active; required shader inputs unavailable")
            return
        }

        petalBuffer = directFloatBuffer(createPetalGeometry())
        particleData = createParticleGeometry()
        particleBuffer = directFloatBuffer(particleData)
        rebuildSceneGeometry()
        startNanos = System.nanoTime()

        val version = GLES20.glGetString(GLES20.GL_VERSION) ?: "OpenGL ES"
        val renderer = GLES20.glGetString(GLES20.GL_RENDERER) ?: "GPU"
        postStatus("$version · $renderer")
    }

    override fun onSurfaceChanged(gl: GL10?, width: Int, height: Int) {
        GLES20.glViewport(0, 0, width.coerceAtLeast(1), height.coerceAtLeast(1))
    }

    override fun onDrawFrame(gl: GL10?) {
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT)
        if (program == 0) return

        val elapsed = (System.nanoTime() - startNanos) / 1_000_000_000f
        GLES20.glUseProgram(program)
        GLES20.glUniform1f(timeHandle, elapsed)

        if (currentScene.nodes.isEmpty()) {
            drawGeometry(petalBuffer ?: return, PETAL_VERTEX_COUNT, GLES20.GL_TRIANGLES, false)
        } else {
            sceneTrianglesBuffer?.let { if (sceneTriangleCount > 0) drawGeometry(it, sceneTriangleCount, GLES20.GL_TRIANGLES, false) }
            scenePointsBuffer?.let { if (scenePointCount > 0) drawGeometry(it, scenePointCount, GLES20.GL_POINTS, true) }
        }

        if (currentScene.nodes.isEmpty()) {
            updateParticles(elapsed)
            drawGeometry(particleBuffer ?: return, PARTICLE_COUNT, GLES20.GL_POINTS, true)
        }

        GLES20.glUseProgram(0)
    }

    fun updateScene(scene: SceneDocument) {
        currentScene = scene
        rebuildSceneGeometry()
    }

    private fun rebuildSceneGeometry() {
        val geometry = runCatching { ScenePreviewGeometryBuilder.build(currentScene) }
            .getOrElse {
                Log.e(TAG, "Unable to build scene preview geometry", it)
                sceneTrianglesBuffer = null
                scenePointsBuffer = null
                sceneTriangleCount = 0
                scenePointCount = 0
                return
            }
        sceneTrianglesBuffer = geometry.triangles.takeIf { it.isNotEmpty() }?.let(::directFloatBuffer)
        scenePointsBuffer = geometry.points.takeIf { it.isNotEmpty() }?.let(::directFloatBuffer)
        sceneTriangleCount = geometry.triangles.size / FLOATS_PER_VERTEX
        scenePointCount = geometry.points.size / FLOATS_PER_VERTEX
    }

    private fun drawGeometry(
        buffer: FloatBuffer,
        vertexCount: Int,
        mode: Int,
        roundPoints: Boolean
    ) {
        buffer.position(0)
        GLES20.glUniform1f(roundPointsHandle, if (roundPoints) 1f else 0f)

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

    private fun updateParticles(elapsed: Float) {
        for (index in 0 until PARTICLE_COUNT) {
            val offset = index * FLOATS_PER_VERTEX
            val seed = index.toFloat()
            val angle = seed * 2.3999632f + elapsed * (0.12f + (index % 5) * 0.025f)
            val radius = 0.48f + 0.10f * sin(seed * 1.71f)
            particleData[offset] = cos(angle) * radius
            particleData[offset + 1] = sin(angle) * radius
            particleData[offset + 2] = 0.45f + 0.45f * ((index % 7) / 7f)
            particleData[offset + 3] = 0.65f + 0.30f * ((index % 5) / 5f)
            particleData[offset + 4] = 0.85f
            particleData[offset + 5] = 0.75f
        }
        particleBuffer?.apply {
            position(0)
            put(particleData)
            position(0)
        }
    }

    private fun createPetalGeometry(): FloatArray {
        val values = ArrayList<Float>(PETAL_VERTEX_COUNT * FLOATS_PER_VERTEX)
        val centerX = 0f
        val centerY = 0f
        for (petal in 0 until PETAL_COUNT) {
            val angle = petal * (2f * PI_F / PETAL_COUNT)
            val left = angle - 0.28f
            val right = angle + 0.28f
            appendVertex(values, centerX, centerY, 0.95f, 0.40f, 0.66f, 0.92f)
            appendVertex(values, cos(left) * 0.50f, sin(left) * 0.50f, 0.62f, 0.38f, 0.95f, 0.88f)
            appendVertex(values, cos(right) * 0.50f, sin(right) * 0.50f, 0.95f, 0.58f, 0.76f, 0.88f)
        }
        return values.toFloatArray()
    }

    private fun createParticleGeometry(): FloatArray {
        val values = FloatArray(PARTICLE_COUNT * FLOATS_PER_VERTEX)
        for (index in 0 until PARTICLE_COUNT) {
            val offset = index * FLOATS_PER_VERTEX
            val angle = index.toFloat() * 2.3999632f
            val radius = 0.48f + 0.10f * sin(index.toFloat() * 1.71f)
            values[offset] = cos(angle) * radius
            values[offset + 1] = sin(angle) * radius
            values[offset + 2] = 0.8f
            values[offset + 3] = 0.8f
            values[offset + 4] = 1f
            values[offset + 5] = 0.8f
        }
        return values
    }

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
        private const val PETAL_COUNT = 6
        private const val PETAL_VERTEX_COUNT = PETAL_COUNT * 3
        private const val PARTICLE_COUNT = 96
        private const val FLOATS_PER_VERTEX = 6
        private const val STRIDE_BYTES = FLOATS_PER_VERTEX * Float.SIZE_BYTES
        private const val PI_F = 3.14159265f

        private const val VERTEX_SHADER = """
            attribute vec2 aPosition;
            attribute vec4 aColor;
            uniform float uTime;
            varying vec4 vColor;
            void main() {
                vec2 p = aPosition;
                gl_Position = vec4(p, 0.0, 1.0);
                gl_PointSize = 5.0 + 2.0 * (0.5 + 0.5 * sin(uTime * 2.0 + aPosition.x * 9.0));
                vColor = aColor;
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
