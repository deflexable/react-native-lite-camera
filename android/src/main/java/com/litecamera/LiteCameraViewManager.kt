package com.litecamera

import com.facebook.react.bridge.Arguments
import com.facebook.react.bridge.WritableMap
import com.facebook.react.module.annotations.ReactModule
import com.facebook.react.uimanager.SimpleViewManager
import com.facebook.react.uimanager.ThemedReactContext
import com.facebook.react.uimanager.UIManagerHelper
import com.facebook.react.uimanager.ViewManagerDelegate
import com.facebook.react.uimanager.annotations.ReactProp
import com.facebook.react.uimanager.events.Event
import com.facebook.react.viewmanagers.LiteCameraViewManagerInterface
import com.facebook.react.viewmanagers.LiteCameraViewManagerDelegate

@ReactModule(name = LiteCameraViewManager.NAME)
class LiteCameraViewManager : SimpleViewManager<LiteCameraView>(),
    LiteCameraViewManagerInterface<LiteCameraView> {

    private val mDelegate: ViewManagerDelegate<LiteCameraView> = LiteCameraViewManagerDelegate(this)

    override fun getDelegate(): ViewManagerDelegate<LiteCameraView> = mDelegate
    override fun getName(): String = NAME

    override fun createViewInstance(context: ThemedReactContext): LiteCameraView {
        val view = LiteCameraView(context)

        view.onCameraReady = {
            dispatchEvent(context, view, "topCameraReady", Arguments.createMap())
        }

        view.onPhotoCaptured = { photo ->
            val payload = Arguments.createMap().apply {
                putString("uri", photo.uri)
                putString("path", photo.path)
                putString("fileName", photo.fileName)
                putDouble("size", photo.size.toDouble())
            }
            dispatchEvent(context, view, "topPhotoCaptured", payload)
        }

        view.onError = { code, message ->
            val payload = Arguments.createMap().apply {
                putString("code", code)
                putString("message", message)
            }
            dispatchEvent(context, view, "topError", payload)
        }

        return view
    }

    private fun dispatchEvent(
        context: ThemedReactContext,
        view: LiteCameraView,
        eventName: String,
        payload: WritableMap
    ) {
        val surfaceId = UIManagerHelper.getSurfaceId(context)
        val dispatcher = UIManagerHelper.getEventDispatcherForReactTag(context, view.id)
        dispatcher?.dispatchEvent(LiteCameraEvent(surfaceId, view.id, eventName, payload))
    }

    override fun getExportedCustomDirectEventTypeConstants(): MutableMap<String, Any> {
        return mutableMapOf(
            "topCameraReady" to mapOf("registrationName" to "onCameraReady"),
            "topPhotoCaptured" to mapOf("registrationName" to "onPhotoCaptured"),
            "topError" to mapOf("registrationName" to "onError")
        )
    }

    @ReactProp(name = "captureMode")
    override fun setCaptureMode(view: LiteCameraView, captureMode: String?) {
        view.setCaptureMode(captureMode ?: "balance")
    }

    @ReactProp(name = "active")
    override fun setActive(view: LiteCameraView, active: Boolean) {
        view.setActive(active)
    }

    @ReactProp(name = "resizeMode")
    override fun setResizeMode(view: LiteCameraView, resizeMode: String?) {
        view.setResizeMode(resizeMode ?: "cover")
    }


    @ReactProp(name = "facing")
    override fun setFacing(view: LiteCameraView, facing: String?) {
        view.setFacing(facing ?: "back")
    }

    @ReactProp(name = "flash")
    override fun setFlash(view: LiteCameraView, flash: String?) {
        view.setFlash(flash ?: "off")
    }

    @ReactProp(name = "jpegQuality")
    override fun setJpegQuality(view: LiteCameraView, value: Float) {
        view.setJpegQuality(value.toInt())
    }

    override fun takePicture(view: LiteCameraView) {
        view.takePicture()
    }

    override fun onDropViewInstance(view: LiteCameraView) {
        view.dispose()
        super.onDropViewInstance(view)
    }

    private class LiteCameraEvent(
        surfaceId: Int,
        viewTag: Int,
        private val name: String,
        private val payload: WritableMap
    ) : Event<LiteCameraEvent>(surfaceId, viewTag) {
        override fun getEventName(): String = name
        override fun getEventData(): WritableMap = payload
    }

    companion object {
        const val NAME = "LiteCameraView"
    }
}
