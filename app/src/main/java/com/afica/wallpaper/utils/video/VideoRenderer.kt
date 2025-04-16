package com.afica.wallpaper.utils.video

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.net.Uri
import android.opengl.GLES20
import android.opengl.Matrix
import android.view.TextureView
import android.view.View
import com.arthenica.ffmpegkit.FFmpegKit
import java.io.File
import java.io.FileOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import kotlin.math.roundToInt

class VideoRenderer(context: Context, private val outputWidth: Int, private val outputHeight: Int) {
    // Transformation variables
    private var scale = 1.0f
    private var translateY = 0.0f

    // Matrix variables
    private val projectionMatrix = FloatArray(16)
    private val modelMatrix = FloatArray(16)
    private val mvpMatrix = FloatArray(16)

    // Shader variables
    private val vertexShaderCode =
        "uniform mat4 uMVPMatrix;" +
                "attribute vec4 aPosition;" +
                "attribute vec2 aTexCoord;" +
                "varying vec2 vTexCoord;" +
                "void main() {" +
                "  gl_Position = uMVPMatrix * aPosition;" +
                "  vTexCoord = aTexCoord;" +
                "}"

    private val fragmentShaderCode =
        "#extension GL_OES_EGL_image_external : require\n" +
                "precision mediump float;" +
                "varying vec2 vTexCoord;" +
                "uniform samplerExternalOES sTexture;" +
                "void main() {" +
                "  gl_FragColor = texture2D(sTexture, vTexCoord);" +
                "}"

    // Vertex coordinates
    private val vertices = floatArrayOf(
        -1.0f, -1.0f, 0.0f,  // bottom left
        1.0f, -1.0f, 0.0f,   // bottom right
        -1.0f, 1.0f, 0.0f,    // top left
        1.0f, 1.0f, 0.0f      // top right
    )

    // Texture coordinates
    private val texCoords = floatArrayOf(
        0.0f, 1.0f,  // bottom left
        1.0f, 1.0f,  // bottom right
        0.0f, 0.0f,  // top left
        1.0f, 0.0f   // top right
    )

    private val vertexBuffer: FloatBuffer
    private val texCoordBuffer: FloatBuffer
    private val program: Int
    private val positionHandle: Int
    private val texCoordHandle: Int
    private val textureHandle: Int
    private val mvpMatrixHandle: Int

    init {
        // Initialize vertex byte buffer
        vertexBuffer = ByteBuffer.allocateDirect(vertices.size * 4)
            .order(ByteOrder.nativeOrder())
            .asFloatBuffer()
            .put(vertices)
        vertexBuffer.position(0)

        // Initialize texture coordinate buffer
        texCoordBuffer = ByteBuffer.allocateDirect(texCoords.size * 4)
            .order(ByteOrder.nativeOrder())
            .asFloatBuffer()
            .put(texCoords)
        texCoordBuffer.position(0)

        // Prepare shaders
        val vertexShader = loadShader(GLES20.GL_VERTEX_SHADER, vertexShaderCode)
        val fragmentShader = loadShader(GLES20.GL_FRAGMENT_SHADER, fragmentShaderCode)

        // Create OpenGL ES program
        program = GLES20.glCreateProgram()
        GLES20.glAttachShader(program, vertexShader)
        GLES20.glAttachShader(program, fragmentShader)
        GLES20.glLinkProgram(program)

        // Get handles
        positionHandle = GLES20.glGetAttribLocation(program, "aPosition")
        texCoordHandle = GLES20.glGetAttribLocation(program, "aTexCoord")
        textureHandle = GLES20.glGetUniformLocation(program, "sTexture")
        mvpMatrixHandle = GLES20.glGetUniformLocation(program, "uMVPMatrix")

        // Initialize projection matrix (orthographic projection)
        Matrix.orthoM(projectionMatrix, 0, -1f, 1f, -1f, 1f, -1f, 1f)
    }

    fun setTransformations(scale: Float, translateY: Float) {
        this.scale = scale
        this.translateY = translateY
    }

    fun draw(videoWidth: Int, videoHeight: Int) {
        // Add program to OpenGL ES environment
        GLES20.glUseProgram(program)

        // Enable a handle to the vertices
        GLES20.glEnableVertexAttribArray(positionHandle)
        GLES20.glEnableVertexAttribArray(texCoordHandle)

        // Prepare the coordinate data
        GLES20.glVertexAttribPointer(
            positionHandle, 3,
            GLES20.GL_FLOAT, false,
            12, vertexBuffer
        )

        GLES20.glVertexAttribPointer(
            texCoordHandle, 2,
            GLES20.GL_FLOAT, false,
            8, texCoordBuffer
        )

        // Calculate aspect ratios
        val videoAspect = videoWidth.toFloat() / videoHeight.toFloat()
        val outputAspect = outputWidth.toFloat() / outputHeight.toFloat()

        // Apply transformations
        Matrix.setIdentityM(modelMatrix, 0)
        Matrix.scaleM(modelMatrix, 0, scale, scale, 1f)
        Matrix.translateM(modelMatrix, 0, 0f, translateY / outputHeight, 0f)

        // Calculate scale to maintain aspect ratio
        val scaleX: Float
        val scaleY: Float

        if (videoAspect > outputAspect) {
            // Video is wider than output - scale based on width
            scaleX = 1f
            scaleY = videoAspect / outputAspect
        } else {
            // Video is taller than output - scale based on height
            scaleX = outputAspect / videoAspect
            scaleY = 1f
        }

        Matrix.scaleM(modelMatrix, 0, scaleX, scaleY, 1f)

        // Combine matrices
        Matrix.multiplyMM(mvpMatrix, 0, projectionMatrix, 0, modelMatrix, 0)

        // Apply the combined matrix
        GLES20.glUniformMatrix4fv(mvpMatrixHandle, 1, false, mvpMatrix, 0)

        // Set the texture
        GLES20.glActiveTexture(GLES20.GL_TEXTURE0)
        GLES20.glUniform1i(textureHandle, 0)

        // Draw
        GLES20.glDrawArrays(GLES20.GL_TRIANGLE_STRIP, 0, 4)

        // Disable vertex array
        GLES20.glDisableVertexAttribArray(positionHandle)
        GLES20.glDisableVertexAttribArray(texCoordHandle)
    }

    fun release() {
        GLES20.glDeleteProgram(program)
    }

    private fun loadShader(type: Int, shaderCode: String): Int {
        val shader = GLES20.glCreateShader(type)
        GLES20.glShaderSource(shader, shaderCode)
        GLES20.glCompileShader(shader)
        return shader
    }
}