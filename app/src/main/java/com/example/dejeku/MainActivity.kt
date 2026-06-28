package com.example.dejeku

import android.content.ContentValues
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.dejeku.Result.HasilActivity
import com.example.dejeku.databinding.ActivityMainBinding
import com.example.dejeku.ml.ImageClassifier
import com.example.dejeku.utils.uriToBitmap

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    private var selectedImageUri: Uri? = null

    private lateinit var classifier: ImageClassifier

    private val cameraLauncher =
        registerForActivityResult(ActivityResultContracts.TakePicture()) { success ->

            if (success && selectedImageUri != null) {

                binding.ImgViewUrl.setImageURI(selectedImageUri)

            } else {

                selectedImageUri = null

            }

        }
    private val galleryLauncher =
        registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->

            if (uri != null) {

                selectedImageUri = uri

                // Tampilkan preview gambar
                binding.ImgViewUrl.setImageURI(uri)

            }

        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Load model AI
        classifier = ImageClassifier(this)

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

        setupClickListener()
    }

    private fun createImageUri(): Uri {

        val values = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, "IMG_${System.currentTimeMillis()}.jpg")
            put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
        }

        return contentResolver.insert(
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
            values
        )!!

    }
    private val cameraPermissionLauncher =
        registerForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { granted ->

            if (granted) {

                selectedImageUri = createImageUri()

                cameraLauncher.launch(selectedImageUri!!)

            } else {

                Toast.makeText(
                    this,
                    "Izin kamera ditolak",
                    Toast.LENGTH_SHORT
                ).show()

            }

        }
    private fun setupClickListener() {

        // Tombol pilih gambar
        binding.btnGallery.setOnClickListener {

            val items = arrayOf(
                "Kamera",
                "Galeri"
            )

            AlertDialog.Builder(this)
                .setTitle("Pilih Sumber Gambar")
                .setItems(items) { _, which ->

                    when (which) {

                        0 -> {

                            if (androidx.core.content.ContextCompat.checkSelfPermission(
                                    this,
                                    android.Manifest.permission.CAMERA
                                ) == android.content.pm.PackageManager.PERMISSION_GRANTED
                            ) {

                                selectedImageUri = createImageUri()
                                cameraLauncher.launch(selectedImageUri!!)

                            } else {

                                cameraPermissionLauncher.launch(
                                    android.Manifest.permission.CAMERA
                                )

                            }

                        }

                        1 -> {

                            galleryLauncher.launch("image/*")

                        }

                    }

                }
                .show()

        }
        // Tombol prediksi
        binding.btnPredict.setOnClickListener {

            if (selectedImageUri == null) {

                Toast.makeText(
                    this,
                    "Silakan pilih gambar terlebih dahulu.",
                    Toast.LENGTH_SHORT
                ).show()

                return@setOnClickListener
            }

            try {

                // Ubah Uri menjadi Bitmap
                val bitmap = uriToBitmap(
                    this,
                    selectedImageUri!!
                )

                // Jalankan model AI
                val result = classifier.predict(bitmap)

                // Kirim ke halaman hasil
                val intent = Intent(
                    this,
                    HasilActivity::class.java
                )

                intent.putExtra(
                    "image_uri",
                    selectedImageUri.toString()
                )

                intent.putExtra(
                    "label",
                    result.label
                )

                intent.putExtra(
                    "confidence",
                    result.confidence
                )

                intent.putExtra(
                    "recommendation",
                    result.recommendation
                )

                intent.putExtra(
                    "index",
                    result.index
                )

                startActivity(intent)

            } catch (e: Exception) {

                e.printStackTrace()

                Toast.makeText(
                    this,
                    "Terjadi kesalahan saat memproses gambar.",
                    Toast.LENGTH_SHORT
                ).show()

            }

        }

    }
}