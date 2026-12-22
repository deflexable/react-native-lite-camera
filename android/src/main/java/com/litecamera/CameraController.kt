package com.litecamera

import android.content.Context
import android.view.Surface
import android.view.View

import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.core.content.ContextCompat
import androidx.lifecycle.LifecycleOwner

import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class CameraController(
    private val context: Context,
    private val previewView: PreviewView,
    private val lifecycleOwnerProvider: () -> LifecycleOwner?
) {

    private var cameraProvider: ProcessCameraProvider? = null

    private var camera: Camera? = null

    private var preview: Preview? = null

    private var imageCapture: ImageCapture? = null

    private var selector = CameraSelector.DEFAULT_BACK_CAMERA

    private var flashMode = ImageCapture.FLASH_MODE_OFF

    private var captureMode = ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY

    private var jpegQuality = 95

    private var isActive = true

    private var isInitializing = false

    private var isReady = false

    private var isCapturing = false

    private var isDisposed = false

    private var generation = 0

    private val mainExecutor =
        ContextCompat.getMainExecutor(context)

    var onReady: (() -> Unit)? = null

    var onPhotoCaptured: ((PhotoResult) -> Unit)? = null

    var onError: ((String, String) -> Unit)? = null

    data class PhotoResult(
        val uri: String,
        val path: String,
        val fileName: String,
        val size: Long
    )

    fun start() {

        if (isDisposed || !isActive || isReady || isInitializing) return

        val lifecycleOwner = lifecycleOwnerProvider()

        if (lifecycleOwner == null) {

            emitError(
                "LIFECYCLE_UNAVAILABLE",
                "Unable to obtain the host Activity lifecycle."
            )

            return
        }

        isInitializing = true

        val currentGeneration = ++generation

        try {

            val future =
                ProcessCameraProvider.getInstance(context)

            future.addListener({

                if (
                    isDisposed ||
                    currentGeneration != generation
                ) {
                    return@addListener
                }

                try {

                    val provider = future.get()

                    cameraProvider = provider

                    bindCamera(
                        provider,
                        lifecycleOwner
                    )

                } catch (exception: Exception) {

                    isInitializing = false

                    emitError(
                        "CAMERA_INITIALIZATION_FAILED",
                        exception.message ?: "Camera initialization failed."
                    )

                }

            }, mainExecutor)

        } catch (exception: Exception) {

            isInitializing = false

            emitError(
                "CAMERA_INITIALIZATION_FAILED",
                exception.message ?: "Unable to initialize CameraX."
            )
        }
    }

    private fun bindCamera(
        provider: ProcessCameraProvider,
        lifecycleOwner: LifecycleOwner
    ) {

        if (isDisposed || !isActive) return

        try {

            val newPreview = Preview.Builder()
                .build()
                .also {
                    it.surfaceProvider = previewView.surfaceProvider
                }

            val newCapture = createImageCapture()

            val oldPreview = preview

            val oldCapture = imageCapture

            // Release only our own use cases.
            if (oldPreview != null) {
                provider.unbind(oldPreview)
            }

            if (oldCapture != null) {
                provider.unbind(oldCapture)
            }

            val newCamera = provider.bindToLifecycle(
                lifecycleOwner,
                selector,
                newPreview,
                newCapture
            )

            preview = newPreview

            imageCapture = newCapture

            camera = newCamera

            isReady = true

            isInitializing = false

            onReady?.invoke()

        } catch (exception: Exception) {

            isReady = false

            isInitializing = false

            emitError(
                "CAMERA_BIND_FAILED",
                exception.message ?: "Unable to bind camera."
            )
        }
    }

    @androidx.annotation.OptIn(androidx.camera.core.ExperimentalZeroShutterLag::class)
    private fun createImageCapture(): ImageCapture {

        return ImageCapture.Builder()
            .setCaptureMode(captureMode)
            .setJpegQuality(jpegQuality)
            .setFlashMode(flashMode)
            .setTargetRotation(
                previewView.display?.rotation
                    ?: Surface.ROTATION_0
            )
            .build()
    }

    @androidx.annotation.OptIn(androidx.camera.core.ExperimentalZeroShutterLag::class)
    fun setCaptureMode(mode: String) {
        val newMode = when (mode) {
            "quality" -> ImageCapture.CAPTURE_MODE_MAXIMIZE_QUALITY
            "zero-lag" -> ImageCapture.CAPTURE_MODE_ZERO_SHUTTER_LAG
            else -> ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY
        }

        if (captureMode == newMode) return

        captureMode = newMode
        rebind()
    }

    fun setActive(active: Boolean) {

        if (isDisposed || isActive == active) return

        isActive = active

        if (active) {
            start()
        } else {
            stop()
        }
    }

    fun setFacing(facing: String) {

        val newSelector = when (facing) {

            "front" ->
                CameraSelector.DEFAULT_FRONT_CAMERA

            else ->
                CameraSelector.DEFAULT_BACK_CAMERA
        }

        if (selector == newSelector) return

        selector = newSelector

        rebind()
    }

    fun setFlash(mode: String) {

        flashMode = when (mode) {
            "on" ->
                ImageCapture.FLASH_MODE_ON
            "auto" ->
                ImageCapture.FLASH_MODE_AUTO
            else ->
                ImageCapture.FLASH_MODE_OFF
        }

        imageCapture?.flashMode = flashMode
    }

    fun setJpegQuality(quality: Int) {

        val newQuality = quality.coerceIn(1, 100)

        if (jpegQuality == newQuality) return

        jpegQuality = newQuality

        rebind()
    }

    private fun rebind() {

        if (!isReady || isDisposed) return

        val provider = cameraProvider ?: return

        val lifecycleOwner = lifecycleOwnerProvider() ?: return

        isReady = false

        bindCamera(
            provider,
            lifecycleOwner
        )
    }

    fun takePicture() {

        if (isDisposed) return

        if (!isReady) {

            emitError(
                "CAMERA_NOT_READY",
                "Camera is not ready."
            )

            return
        }

        if (isCapturing) {

            emitError(
                "CAPTURE_IN_PROGRESS",
                "Another photograph is currently being captured."
            )

            return
        }

        val capture = imageCapture ?: return

        isCapturing = true

        val directory = File(
            context.cacheDir,
            "lite-camera"
        )

        if (!directory.exists() && !directory.mkdirs()) {

            isCapturing = false

            emitError(
                "STORAGE_ERROR",
                "Unable to create image cache directory."
            )

            return
        }

        val timestamp = SimpleDateFormat(
            "yyyyMMdd_HHmmss_SSS",
            Locale.US
        ).format(Date())

        val photoFile = File(
            directory,
            "IMG_$timestamp.jpg"
        )

        val options =
            ImageCapture.OutputFileOptions.Builder(
                photoFile
            ).build()

        try {

            capture.takePicture(
                options,
                mainExecutor,

                object : ImageCapture.OnImageSavedCallback {

                    override fun onImageSaved(
                        output: ImageCapture.OutputFileResults
                    ) {

                        isCapturing = false

                        if (isDisposed) {
                            photoFile.delete()
                            return
                        }
                        
                        onPhotoCaptured?.invoke(
                            PhotoResult(
                                uri = photoFile.toURI().toString(),
                                path = photoFile.absolutePath,
                                fileName = photoFile.name,
                                size = photoFile.length()
                            )
                        )
                    }

                    override fun onError(
                        exception: ImageCaptureException
                    ) {

                        isCapturing = false

                        emitError(
                            "CAPTURE_FAILED",
                            exception.message ?: "Unable to capture photograph."
                        )
                    }
                }
            )

        } catch (exception: Exception) {

            isCapturing = false

            emitError(
                "CAPTURE_FAILED",
                exception.message ?: "Unable to start capture."
            )
        }
    }

    fun stop() {

        generation++

        isReady = false

        isInitializing = false

        isCapturing = false

        val provider = cameraProvider

        if (provider != null) {

            val ownedUseCases = listOfNotNull(
                preview,
                imageCapture
            )

            if (ownedUseCases.isNotEmpty()) {
                provider.unbind(*ownedUseCases.toTypedArray())
            }
        }

        preview = null

        imageCapture = null

        camera = null
    }

    fun dispose() {

        stop()

        isDisposed = true

        cameraProvider = null

        onReady = null

        onPhotoCaptured = null

        onError = null
    }

    private fun emitError(
        code: String,
        message: String
    ) {

        onError?.invoke(code, message)
    }
}