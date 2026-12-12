package com.phoneguard.app

import android.content.Context
import android.graphics.ImageFormat
import android.hardware.camera2.*
import android.media.Image
import android.media.ImageReader
import android.os.Handler
import android.os.HandlerThread
import java.io.File
import java.io.FileOutputStream

object CameraHelper {

    fun captureSilentPhoto(context: Context, onDone: (File?) -> Unit) {
        val cameraManager = context.getSystemService(Context.CAMERA_SERVICE) as CameraManager
        val handlerThread = HandlerThread("CameraThread").apply { start() }
        val handler = Handler(handlerThread.looper)

        try {
            // अगाडिको क्यामेरा खोज्ने
            val frontCameraId = cameraManager.cameraIdList.firstOrNull {
                cameraManager.getCameraCharacteristics(it)
                    .get(CameraCharacteristics.LENS_FACING) == CameraCharacteristics.LENS_FACING_FRONT
            } ?: cameraManager.cameraIdList.firstOrNull()

            if (frontCameraId == null) {
                onDone(null)
                return
            }

            val imageReader = ImageReader.newInstance(640, 480, ImageFormat.JPEG, 1)

            cameraManager.openCamera(frontCameraId, object : CameraDevice.StateCallback() {
                override fun onOpened(camera: CameraDevice) {
                    val captureRequestBuilder =
                        camera.createCaptureRequest(CameraDevice.TEMPLATE_STILL_CAPTURE)
                    captureRequestBuilder.addTarget(imageReader.surface)

                    camera.createCaptureSession(
                        listOf(imageReader.surface),
                        object : CameraCaptureSession.StateCallback() {
                            override fun onConfigured(session: CameraCaptureSession) {
                                imageReader.setOnImageAvailableListener({ reader ->
                                    val image = reader.acquireLatestImage()
                                    val file = saveImageToFile(context, image)
                                    image.close()
                                    camera.close()
                                    handlerThread.quitSafely()
                                    onDone(file)
                                }, handler)

                                session.capture(captureRequestBuilder.build(), null, handler)
                            }

                            override fun onConfigureFailed(session: CameraCaptureSession) {
                                camera.close()
                                handlerThread.quitSafely()
                                onDone(null)
                            }
                        },
                        handler
                    )
                }

                override fun onDisconnected(camera: CameraDevice) {
                    camera.close()
                    handlerThread.quitSafely()
                }

                override fun onError(camera: CameraDevice, error: Int) {
                    camera.close()
                    handlerThread.quitSafely()
                    onDone(null)
                }
            }, handler)
        } catch (e: Exception) {
            e.printStackTrace()
            onDone(null)
        }
    }

    private fun saveImageToFile(context: Context, image: Image): File {
        val buffer = image.planes[0].buffer
        val bytes = ByteArray(buffer.remaining())
        buffer.get(bytes)

        val file = File(context.filesDir, "intruder_${System.currentTimeMillis()}.jpg")
        FileOutputStream(file).use { it.write(bytes) }
        return file
    }
}
