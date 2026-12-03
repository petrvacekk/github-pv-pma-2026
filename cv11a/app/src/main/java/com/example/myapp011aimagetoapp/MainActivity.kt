package com.example.myapp011aimagetoapp

import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import com.example.myapp011aimagetoapp.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private var selectedUri: Uri? = null

    private val getContent = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null && showImage(uri)) {
            binding.btnGrayscale.isChecked = false
            binding.btnMirror.isChecked = false
            updateEffects()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val padding = binding.root.paddingLeft
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { view, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.updatePadding(
                left = padding + systemBars.left,
                top = padding + systemBars.top,
                right = padding + systemBars.right,
                bottom = padding + systemBars.bottom,
            )
            insets
        }

        binding.btnTakeImage.setOnClickListener { getContent.launch("image/*") }
        binding.btnGrayscale.setOnCheckedChangeListener { _, _ -> updateEffects() }
        binding.btnMirror.setOnCheckedChangeListener { _, _ -> updateEffects() }

        savedInstanceState?.getString(SELECTED_URI)?.let { showImage(Uri.parse(it)) }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString(SELECTED_URI, selectedUri?.toString())
    }

    private fun showImage(uri: Uri): Boolean {
        val previousDrawable = binding.ivImage.drawable
        binding.ivImage.setImageURI(uri)
        if (binding.ivImage.drawable == null) {
            binding.ivImage.setImageDrawable(previousDrawable)
            Toast.makeText(this, R.string.image_load_error, Toast.LENGTH_SHORT).show()
            return false
        }

        selectedUri = uri
        binding.btnGrayscale.isEnabled = true
        binding.btnMirror.isEnabled = true
        return true
    }

    private fun updateEffects() {
        binding.ivImage.colorFilter = if (binding.btnGrayscale.isChecked) {
            ColorMatrixColorFilter(ColorMatrix().apply { setSaturation(0f) })
        } else {
            null
        }
        binding.ivImage.scaleX = if (binding.btnMirror.isChecked) -1f else 1f
    }

    private companion object {
        const val SELECTED_URI = "selected_uri"
    }
}
