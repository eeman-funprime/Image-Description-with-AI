package com.example.imagedescription

import android.annotation.SuppressLint
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

/**
 * The Summarization, Proofreading, Rewriting, and Image Description APIs are available on the following devices, with plans to expand support to additional devices:
 * https://developers.google.com/ml-kit/genai#feature-device
 */

class MainActivity : AppCompatActivity() {

    private val viewModel: ImageDescriptionVM by viewModels()

    private val pickMedia =
        registerForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
            if (uri != null) {
                viewModel.onImageSelected(uri)
                viewModel.describe(this)
            }
        }

    @SuppressLint("SetTextI18n")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val imageView = findViewById<ImageView>(R.id.img)
        val txtDescription = findViewById<TextView>(R.id.txtDescription)
        val progressBar = findViewById<ProgressBar>(R.id.progressBar)

        lifecycleScope.launch {
            viewModel.uiEvent.collectLatest {
                when (it) {
                    is ImageDescUiEvent.Error -> {
                        if (it.message.isNotBlank()) {
                            txtDescription.text = "Error: ${it.message}"
                        }
                    }
                }
            }
        }

        lifecycleScope.launch {
            viewModel.uiState.collectLatest { state ->

                if (state.imageUri == null) {

                } else {
                    imageView.setImageURI(state.imageUri)
                }

                // Loading
                progressBar.visibility =
                    if (state.isLoading) View.VISIBLE else View.GONE

                // Description
                if (!state.description.isNullOrEmpty()) {
                    txtDescription.visibility = View.VISIBLE
                    txtDescription.text = "Image Description: ${state.description}"
                } else {
                    txtDescription.visibility = View.GONE
                }
            }
        }

        imageView.setOnClickListener {
            pickMedia.launch(
                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
            )
        }
    }
}