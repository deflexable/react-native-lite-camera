package com.litecamera

import android.Manifest
import android.content.pm.PackageManager
import android.widget.FrameLayout

import androidx.camera.view.PreviewView
import androidx.core.content.ContextCompat
import androidx.lifecycle.LifecycleOwner

import com.facebook.react.bridge.ReactContext
import com.facebook.react.uimanager.ThemedReactContext

class LiteCameraView(reactContext: ThemedReactContext) : FrameLayout(reactContext) {

    private val reactContext = context as ReactContext

    private val previewView = PreviewView(context)

    private val controller: CameraController

    private var isActive = true

    private var facing = "back"

    private var flash = "off"

    private var jpegQuality = 95

    init {

        previewView.implementationMode =
            PreviewView.ImplementationMode.COMPATIBLE

        previewView.scaleType =
            PreviewView.ScaleType.FILL_CENTER

        addView(
            previewView,
            LayoutParams(
                LayoutParams.MATCH_PARENT,
                LayoutParams.MATCH_PARENT
            )
        )

        controller = CameraController(
            context,
            previewView,
            ::getLifecycleOwner
        )

        controller.onReady = {
            onCameraReady?.invoke()
        }

        controller.onPhotoCaptured = { photo ->
            onPhotoCaptured?.invoke(photo)
        }

        controller.onError = { code, message ->
            onError?.invoke(code, message)
        }
    }

    var onCameraReady: (() -> Unit)? = null

    var onPhotoCaptured:
        ((CameraController.PhotoResult) -> Unit)? = null

    var onError: ((String, String) -> Unit)? = null

    private fun getLifecycleOwner(): LifecycleOwner? {

        return reactContext.currentActivity as? LifecycleOwner
    }

    fun startCamera() {
        if (!isActive) return

        if (
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.CAMERA
            ) != PackageManager.PERMISSION_GRANTED
        ) {

            onError?.invoke(
                "CAMERA_PERMISSION_DENIED",
                "Camera permission has not been granted."
            )

            return
        }

        controller.start()
    }
    
    fun setActive(value: Boolean) {

        if (isActive == value) return

        isActive = value

        controller.setActive(value)
    }

    fun setFacing(value: String) {

        facing = value

        controller.setFacing(value)
    }

    fun setFlash(value: String) {

        flash = value

        controller.setFlash(value)
    }

    fun setJpegQuality(value: Int) {

        jpegQuality = value

        controller.setJpegQuality(value)
    }

    fun takePicture() {

        controller.takePicture()
    }

    override fun onAttachedToWindow() {

        super.onAttachedToWindow()

        startCamera()
    }

    override fun onDetachedFromWindow() {

        super.onDetachedFromWindow()

        controller.stop()
    }

    fun dispose() {

        controller.dispose()

        onCameraReady = null

        onPhotoCaptured = null

        onError = null
    }
}
