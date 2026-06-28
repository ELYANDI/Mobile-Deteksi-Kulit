package com.example.dejeku.Result

import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.dejeku.databinding.ActivityHasilBinding

class HasilActivity : AppCompatActivity() {

    private lateinit var binding: ActivityHasilBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        binding = ActivityHasilBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->

            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())

            v.setPadding(
                bars.left,
                bars.top,
                bars.right,
                bars.bottom
            )

            insets
        }

        loadPrediction()
    }

    private fun loadPrediction() {

        val imageUri = intent.getStringExtra("image_uri")
        val label = intent.getStringExtra("label")
        val confidence = intent.getFloatExtra("confidence", 0f)
        val recommendation = intent.getStringExtra("recommendation")
        val index = intent.getIntExtra("index", 0)

        if (imageUri == null) {

            Toast.makeText(
                this,
                "Data tidak ditemukan.",
                Toast.LENGTH_SHORT
            ).show()

            finish()
            return
        }

        // Tampilkan gambar
        binding.ImgViewUrl.setImageURI(Uri.parse(imageUri))

        // Tampilkan hasil prediksi
        binding.tvPrediction.text = label

        binding.tvConfidence.text =
            String.format("%.2f %%", confidence * 100)

        binding.tvRecommendation.text = recommendation

    }
}