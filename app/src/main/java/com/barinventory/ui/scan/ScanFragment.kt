package com.barinventory.ui.scan

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.barinventory.data.models.Bottle
import com.barinventory.data.repository.BarRepository
import com.barinventory.data.repository.Result
import com.barinventory.databinding.FragmentScanBinding
import com.barinventory.ui.bottles.BottleEditDialog
import com.google.android.material.snackbar.Snackbar
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import kotlinx.coroutines.launch
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

class ScanFragment : Fragment() {

    private var _binding: FragmentScanBinding? = null
    private val binding get() = _binding!!
    private val repo by lazy { BarRepository(requireContext()) }

    private var cameraExecutor: ExecutorService = Executors.newSingleThreadExecutor()
    private var isProcessing    = false
    private var lastScannedCode = ""

    private val requestPermission = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) startCamera()
        else binding.tvStatus.text = "Camera permission required"
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentScanBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.CAMERA)
            == PackageManager.PERMISSION_GRANTED) {
            startCamera()
        } else {
            requestPermission.launch(Manifest.permission.CAMERA)
        }

        binding.btnManualEntry.setOnClickListener { showAddDialog(Bottle()) }
    }

    private fun startCamera() {
        val future = ProcessCameraProvider.getInstance(requireContext())
        future.addListener({
            val provider = future.get()

            val preview = Preview.Builder().build().also {
                it.setSurfaceProvider(binding.previewView.surfaceProvider)
            }

            val analyser = ImageAnalysis.Builder()
                .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                .build()
                .also { it.setAnalyzer(cameraExecutor) { proxy -> analyseImage(proxy) } }

            try {
                provider.unbindAll()
                provider.bindToLifecycle(viewLifecycleOwner, CameraSelector.DEFAULT_BACK_CAMERA, preview, analyser)
                binding.tvStatus.text = "Point camera at barcode"
            } catch (e: Exception) {
                binding.tvStatus.text = "Camera error: ${e.message}"
            }
        }, ContextCompat.getMainExecutor(requireContext()))
    }

    @androidx.annotation.OptIn(androidx.camera.core.ExperimentalGetImage::class)
    private fun analyseImage(proxy: ImageProxy) {
        if (isProcessing) { proxy.close(); return }
        val media = proxy.image ?: run { proxy.close(); return }
        val image = InputImage.fromMediaImage(media, proxy.imageInfo.rotationDegrees)

        BarcodeScanning.getClient().process(image)
            .addOnSuccessListener { barcodes ->
                for (bc in barcodes) {
                    val code = bc.rawValue ?: continue
                    if (code == lastScannedCode) continue
                    val supported = listOf(
                        Barcode.FORMAT_EAN_13, Barcode.FORMAT_EAN_8,
                        Barcode.FORMAT_UPC_A, Barcode.FORMAT_UPC_E,
                        Barcode.FORMAT_CODE_128, Barcode.FORMAT_CODE_39
                    )
                    if (bc.format !in supported) continue
                    lastScannedCode = code
                    isProcessing    = true
                    onBarcodeDetected(code)
                    break
                }
            }
            .addOnCompleteListener { proxy.close() }
    }

    private fun onBarcodeDetected(code: String) {
        requireActivity().runOnUiThread {
            binding.tvStatus.text = "Looking up $code…"
        }
        lifecycleScope.launch {
            val bottle = when (val r = repo.lookupBarcode(code)) {
                is Result.Success -> Bottle(
                    name     = r.data.name,
                    brand    = r.data.brand,
                    category = r.data.category,
                    abv      = r.data.abv,
                    country  = r.data.country,
                    barcode  = code,
                    fill     = 100
                )
                is Result.Error -> Bottle(barcode = code)
            }
            requireActivity().runOnUiThread {
                binding.tvStatus.text = "Point camera at barcode"
                showAddDialog(bottle)
            }
        }
    }

    private fun showAddDialog(bottle: Bottle) {
        BottleEditDialog(if (bottle.name.isEmpty() && bottle.barcode.isEmpty()) null else bottle) { saved ->
            lifecycleScope.launch {
                when (val r = repo.createBottle(saved)) {
                    is Result.Success -> {
                        Snackbar.make(binding.root, "${saved.name} added!", Snackbar.LENGTH_SHORT).show()
                        lastScannedCode = ""
                        isProcessing    = false
                    }
                    is Result.Error -> {
                        Snackbar.make(binding.root, r.message, Snackbar.LENGTH_LONG).show()
                        lastScannedCode = ""
                        isProcessing    = false
                    }
                }
            }
        }.show(parentFragmentManager, "scan_add")
    }

    override fun onDestroyView() {
        super.onDestroyView()
        cameraExecutor.shutdown()
        _binding = null
    }
}
