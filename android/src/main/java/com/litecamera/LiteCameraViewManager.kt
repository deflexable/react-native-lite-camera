package com.litecamera

import com.facebook.react.module.annotations.ReactModule
import com.facebook.react.uimanager.SimpleViewManager
import com.facebook.react.uimanager.ThemedReactContext
import com.facebook.react.uimanager.ViewManagerDelegate

import com.facebook.react.uimanager.annotations.ReactProp
import com.facebook.react.viewmanagers.LiteCameraViewManagerInterface
import com.facebook.react.viewmanagers.LiteCameraViewManagerDelegate

@ReactModule(name = LiteCameraViewManager.NAME)
class LiteCameraViewManager : SimpleViewManager<LiteCameraView>(),
    LiteCameraViewManagerInterface<LiteCameraView> {
    private val mDelegate: ViewManagerDelegate<LiteCameraView>

    init {
      mDelegate = LiteCameraViewManagerDelegate(this)
    }

    override fun getDelegate(): ViewManagerDelegate<LiteCameraView>? {
      return mDelegate
    }

    override fun getName(): String {
      return NAME
    }

    public override fun createViewInstance(context: ThemedReactContext): LiteCameraView {
      return LiteCameraView(context)
    }

    @ReactProp(name = "active")
    override fun setActive(
        view: LiteCameraView,
        active: Boolean
    ) {

        view.setActive(active)
    }

    @ReactProp(name = "facing")
    override fun setFacing(
        view: LiteCameraView,
        facing: String?
    ) {

        view.setFacing(facing ?: "back")
    }

    @ReactProp(name = "flash")
    override fun setFlash(
        view: LiteCameraView,
        flash: String?
    ) {

        view.setFlash(flash ?: "off")
    }

    @ReactProp(name = "jpegQuality")
    override fun setJpegQuality(
        view: LiteCameraView,
        value: Float
    ) {

        view.setJpegQuality(value.toInt())
    }

    companion object {
      const val NAME = "LiteCameraView"
    }

    override fun takePicture(view: LiteCameraView) {

        view.takePicture()
    }

    override fun onDropViewInstance(view: LiteCameraView) {

        view.dispose()

        super.onDropViewInstance(view)
    }
}
