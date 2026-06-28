package com.example.dejeku.ml

import android.content.Context
import android.graphics.Bitmap
import com.example.dejeku.Result.PredictionResult
import com.example.dejeku.utils.assetFilePath
import org.pytorch.IValue
import org.pytorch.Module
import org.pytorch.torchvision.TensorImageUtils

class ImageClassifier(context: Context) {

    private val module: Module =
        Module.load(assetFilePath(context, "skin_detector.pt"))

    companion object {

        private const val IMAGE_SIZE = 224

        private val NORM_MEAN = floatArrayOf(
            0.485f,
            0.456f,
            0.406f
        )

        private val NORM_STD = floatArrayOf(
            0.229f,
            0.224f,
            0.225f
        )
    }

    // Label hasil klasifikasi
    private val labels = listOf(
        "Dry Skin",
        "Normal Skin",
        "Oily Skin"
    )

    // Rekomendasi berdasarkan label
    private val recommendations = listOf(
        "Hindari sabun wajah yang mengandung alkohol, parfum, atau bahan yang terlalu keras karena dapat membuat kulit makin kering. Pilih pembersih yang hydrating dan bebas sulfat.",

        "Jaga keseimbangan kulit dengan rutinitas perawatan ringan (cleansing, moisturizing, sunscreen), eksfoliasi teratur, dan hidrasi cukup agar tetap sehat dan bercahaya.",

        "Gunakan pembersih yang mengontrol minyak, pelembap ringan berbahan dasar air, serta sunscreen non-komedogenik agar kulit tetap segar dan bebas kilap tanpa menyumbat pori."
    )

    fun predict(bitmap: Bitmap): PredictionResult {

        // Resize menjadi 224x224
        val resizedBitmap = Bitmap.createScaledBitmap(
            bitmap,
            IMAGE_SIZE,
            IMAGE_SIZE,
            true
        )

        // Konversi menjadi Software Bitmap
        val inputBitmap = resizedBitmap.copy(Bitmap.Config.ARGB_8888, true)

        // Bitmap -> Tensor
        val inputTensor = TensorImageUtils.bitmapToFloat32Tensor(
            inputBitmap,
            NORM_MEAN,
            NORM_STD
        )

        // Inferensi model
        val outputTensor = module.forward(
            IValue.from(inputTensor)
        ).toTensor()

        val scores = outputTensor.dataAsFloatArray

        // Cari index dengan skor tertinggi
        var maxIndex = 0

        for (i in scores.indices) {
            if (scores[i] > scores[maxIndex]) {
                maxIndex = i
            }
        }

        // Softmax agar menjadi probabilitas
        val expScores = FloatArray(scores.size)
        var sum = 0.0

        for (i in scores.indices) {
            expScores[i] = kotlin.math.exp(scores[i].toDouble()).toFloat()
            sum += expScores[i]
        }

        val confidence = expScores[maxIndex] / sum.toFloat()

        // Kembalikan hasil
        return PredictionResult(
            label = labels[maxIndex],
            confidence = confidence,
            recommendation = recommendations[maxIndex],
            index = maxIndex
        )
    }
}