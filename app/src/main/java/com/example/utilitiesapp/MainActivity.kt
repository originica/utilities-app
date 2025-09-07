package com.example.utilitiesapp

import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.util.Log
import android.view.Gravity
import android.widget.FrameLayout
import android.widget.RelativeLayout
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia
import androidx.appcompat.app.AppCompatActivity
import androidx.core.graphics.toColorInt
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.utilitiesapp.databinding.ActivityMainBinding
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.Text
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions


class MainActivity : AppCompatActivity() {

    companion object {

    }

    private lateinit var binding: ActivityMainBinding


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val pickMedia = registerForActivityResult(PickVisualMedia()) { uri ->
            if (uri != null) {
                Log.d("PhotoPicker", "Selected URI: $uri")
                processMedia(uri)
            } else {
                Log.d("PhotoPicker", "No media selected")
            }
        }

        binding.btnUploadImage.setOnClickListener { view ->
            pickMedia.launch(
                PickVisualMediaRequest(
                    PickVisualMedia.ImageOnly
                )
            )
        }
    }

    fun processMedia(uri: Uri) {
        val image = InputImage.fromFilePath(this, uri)
        val imageBitmap = MediaStore.Images.Media.getBitmap(contentResolver, uri)
        binding.imageView.setImageBitmap(imageBitmap)


        val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
        val result = recognizer.process(image).addOnSuccessListener { visionText ->


            visionText.textBlocks.forEach { textBlock ->
                val textViewHeight = textBlock.boundingBox?.height() ?: 1
                val textViewWidth = textBlock.boundingBox?.width() ?: 1

                val textView = TextView(this).apply {
                    text = textBlock.text
                    setTextColor(Color.BLACK)
                    setBackgroundColor("#80f0f0f0".toColorInt())
//                    setBackgroundColor("#30000000".toColorInt())
                    val estimatedSizeSp = findSmallestTextSize(textBlock)
                    Log.d("SIZES", estimatedSizeSp.toString())
                    textSize = estimatedSizeSp
                }

                val params = FrameLayout.LayoutParams(
                    textBlock.boundingBox?.width() ?: 0,
                    textBlock.boundingBox?.height() ?: 0
                )
                params.leftMargin = textBlock.boundingBox?.left ?: 0
                params.topMargin = textBlock.boundingBox?.top ?: 0
                textView.layoutParams = params
                textView.includeFontPadding = false


                binding.imageFrame.addView(textView)
            }

        }
    }

    fun findSmallestTextSize(textBlock: Text.TextBlock): Float {
        val textViewHeight = textBlock.boundingBox?.height() ?: 1
        val textViewWidth = textBlock.boundingBox?.width() ?: 1

        val lineHeights = if (textBlock.lines.size == 1) 1.0 else 1.2
        val textSizeByHeight = (textViewHeight / (textBlock.lines.size * lineHeights) ) / resources.displayMetrics.density

        val mostChar = textBlock.lines.maxBy { line -> line.text.length }.text.length

        val textSizeByWidth = (textViewWidth/ 1.1) / resources.displayMetrics.density

        return minOf(textSizeByWidth, textSizeByHeight).toFloat()
    }
}