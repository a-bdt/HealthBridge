// SPDX-FileCopyrightText: 2026 Andreas Behrendt (abdt)
// SPDX-License-Identifier: AGPL-3.0-or-later

package de.opennutrition.bridge

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.core.content.ContextCompat
import com.google.zxing.BarcodeFormat
import com.google.zxing.BinaryBitmap
import com.google.zxing.DecodeHintType
import com.google.zxing.MultiFormatReader
import com.google.zxing.PlanarYUVLuminanceSource
import com.google.zxing.ReaderException
import com.google.zxing.common.HybridBinarizer
import com.google.zxing.oned.UPCEReader
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean

internal class BarcodeScannerActivity : ComponentActivity() {
    private val worker = Executors.newSingleThreadExecutor()
    private val delivered = AtomicBoolean()
    private val reader = MultiFormatReader().apply {
        setHints(mapOf(
            // UPC-A is represented as EAN-13 with a leading zero to preserve the GTIN.
            DecodeHintType.POSSIBLE_FORMATS to listOf(
                BarcodeFormat.EAN_13, BarcodeFormat.EAN_8,
                BarcodeFormat.UPC_E, BarcodeFormat.ITF
            ),
            DecodeHintType.ALLOWED_LENGTHS to intArrayOf(14)
        ))
    }
    private lateinit var torch: Button
    private lateinit var previewView: PreviewView
    private var provider: ProcessCameraProvider? = null
    private var preview: Preview? = null
    private var analysis: ImageAnalysis? = null

    private val permission = registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) startCamera() else unavailable()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        previewView = PreviewView(this).apply {
            implementationMode = PreviewView.ImplementationMode.COMPATIBLE
            scaleType = PreviewView.ScaleType.FIT_CENTER
        }
        val spacing = (16 * resources.displayMetrics.density).toInt()
        setContentView(LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(spacing, spacing, spacing, spacing)
            addView(TextView(context).apply {
                setText(R.string.product_scanner_title)
                textSize = 22f
                setTextColor(Color.rgb(23, 86, 89))
                setAccessibilityHeading(true)
            })
            addView(TextView(context).apply { setText(R.string.product_scanner_hint) })
            addView(previewView, LinearLayout.LayoutParams(-1, 0, 1f))
            addView(LinearLayout(context).apply {
                gravity = Gravity.END
                torch = Button(context).apply {
                    setText(R.string.product_scanner_light)
                    visibility = android.view.View.GONE
                }
                addView(torch)
                addView(Button(context).apply {
                    setText(android.R.string.cancel)
                    setOnClickListener { finish() }
                })
            })
        })
        if (checkSelfPermission(Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
            startCamera()
        } else if (savedInstanceState == null) {
            permission.launch(Manifest.permission.CAMERA)
        }
    }

    private fun startCamera() {
        previewView.post {
            if (isFinishing || isDestroyed) return@post
            val future = ProcessCameraProvider.getInstance(this)
            future.addListener({
                if (!isFinishing && !isDestroyed) {
                    try {
                        bindCamera(future.get())
                    } catch (_: Exception) {
                        unavailable()
                    }
                }
            }, ContextCompat.getMainExecutor(this))
        }
    }

    private fun bindCamera(cameraProvider: ProcessCameraProvider) {
        provider = cameraProvider
        val rotation = previewView.display?.rotation ?: android.view.Surface.ROTATION_0
        val cameraPreview = Preview.Builder().setTargetRotation(rotation).build()
        preview = cameraPreview
        val imageAnalysis = ImageAnalysis.Builder()
            .setTargetRotation(rotation)
            .setOutputImageRotationEnabled(true)
            .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
            .build()
        analysis = imageAnalysis
        cameraPreview.surfaceProvider = previewView.surfaceProvider
        val camera = cameraProvider.bindToLifecycle(
            this, CameraSelector.DEFAULT_BACK_CAMERA, cameraPreview, imageAnalysis
        )
        imageAnalysis.setAnalyzer(worker, ::decode)
        if (camera.cameraInfo.hasFlashUnit()) {
            torch.visibility = android.view.View.VISIBLE
            torch.setOnClickListener {
                camera.cameraControl.enableTorch(camera.cameraInfo.torchState.value != androidx.camera.core.TorchState.ON)
            }
        }
    }

    private fun decode(image: ImageProxy) {
        try {
            if (delivered.get()) return
            val width = image.width
            val height = image.height
            val plane = image.planes.first()
            val buffer = plane.buffer
            val start = buffer.position()
            val pixels = ByteArray(width * height)
            for (row in 0 until height) {
                val rowStart = start + row * plane.rowStride
                if (plane.pixelStride == 1) {
                    buffer.position(rowStart)
                    buffer.get(pixels, row * width, width)
                } else {
                    for (column in 0 until width) {
                        pixels[row * width + column] = buffer.get(rowStart + column * plane.pixelStride)
                    }
                }
            }
            val source = PlanarYUVLuminanceSource(pixels, width, height, 0, 0, width, height, false)
            val result = reader.decodeWithState(BinaryBitmap(HybridBinarizer(source)))
            val value = if (result.barcodeFormat == BarcodeFormat.UPC_E) {
                UPCEReader.convertUPCEtoUPCA(result.text)
            } else {
                result.text
            }
            if (OpenFoodFacts.isBarcode(value) && delivered.compareAndSet(false, true)) {
                runOnUiThread {
                    if (!isFinishing && !isDestroyed) {
                        setResult(RESULT_OK, Intent().putExtra(BARCODE, value))
                        finish()
                    }
                }
            }
        } catch (_: ReaderException) {
            // The next frame may contain a readable barcode.
        } finally {
            reader.reset()
            image.close()
        }
    }

    private fun unavailable() {
        Toast.makeText(this, R.string.product_scanner_unavailable, Toast.LENGTH_LONG).show()
        finish()
    }

    override fun onDestroy() {
        analysis?.clearAnalyzer()
        preview?.let { provider?.unbind(it) }
        analysis?.let { provider?.unbind(it) }
        worker.shutdown()
        super.onDestroy()
    }

    companion object {
        const val BARCODE = "de.opennutrition.bridge.PRODUCT_BARCODE"
    }
}
