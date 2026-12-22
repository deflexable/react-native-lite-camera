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
    private var isAttached = false

    var onCameraReady: (() -> Unit)? = null
    var onPhotoCaptured: ((CameraController.PhotoResult) -> Unit)? = null
    var onError: ((String, String) -> Unit)? = null

    init {
        previewView.implementationMode = PreviewView.ImplementationMode.COMPATIBLE
        previewView.scaleType = PreviewView.ScaleType.FILL_CENTER

        addView(
            previewView,
            LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT)
        )

        controller = CameraController(
            context,
            previewView,
            ::getLifecycleOwner
        )

        controller.onReady = { onCameraReady?.invoke() }
        controller.onPhotoCaptured = { photo -> onPhotoCaptured?.invoke(photo) }
        controller.onError = { code, message -> onError?.invoke(code, message) }
    }

    // Crucial for React Native: ensures PreviewView's internal TextureView gets measured and laid out
    override fun requestLayout() {
        super.requestLayout()
        post(measureAndLayout)
    }

    private val measureAndLayout = Runnable {
        measure(
            MeasureSpec.makeMeasureSpec(width, MeasureSpec.EXACTLY),
            MeasureSpec.makeMeasureSpec(height, MeasureSpec.EXACTLY)
        )
        layout(left, top, right, bottom)
    }

    private fun getLifecycleOwner(): LifecycleOwner? {
        return reactContext.currentActivity as? LifecycleOwner
    }

    fun startCamera() {
        if (!isActive || !isAttached) return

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

        controller.setActive(true)
        controller.start()
    }

    fun setActive(value: Boolean) {
        isActive = value
        if (value) {
            startCamera()
        } else {
            controller.setActive(false)
        }
    }

    fun setResizeMode(mode: String) {
        previewView.scaleType = when (mode) {
            "contain" -> PreviewView.ScaleType.FIT_CENTER
            else -> PreviewView.ScaleType.FILL_CENTER
        }
    }

    fun setCaptureMode(value: String) = controller.setCaptureMode(value)
    fun setFacing(value: String) = controller.setFacing(value)
    fun setFlash(value: String) = controller.setFlash(value)
    fun setJpegQuality(value: Int) = controller.setJpegQuality(value)
    fun takePicture() = controller.takePicture()

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        isAttached = true
        startCamera()
    }

    override fun onDetachedFromWindow() {
        isAttached = false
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
