package com.example.ud07cp01

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.ud07cp01.databinding.ActivityEditarBinding

class EditarActivity : AppCompatActivity() {
    private lateinit var binding: ActivityEditarBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val id = intent.getIntExtra(EXTRA_ID, ID_INVALIDO)
        if (id == ID_INVALIDO) {
            setResult(RESULT_CANCELED)
            finish()
            return
        }

        enableEdgeToEdge()
        binding = ActivityEditarBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        setSupportActionBar(binding.toolbar)

        binding.ivPoster.setImageResource(intent.getIntExtra(EXTRA_IMAGEN, 0))
        binding.etTitulo.setText(intent.getStringExtra(EXTRA_TITULO) ?: "")
        binding.etTitulo.setSelection(binding.etTitulo.text.length)

        binding.btnCambiar.setOnClickListener {
            val nuevoTitulo = binding.etTitulo.text.toString().trim()
            if (nuevoTitulo.isEmpty()) {
                binding.etTitulo.error = getString(R.string.error_nombre_vacio)
            } else {
                val respuesta = Intent()
                respuesta.putExtra(EXTRA_ID, id)
                respuesta.putExtra(EXTRA_TITULO, nuevoTitulo)
                setResult(RESULT_OK, respuesta)
                finish()
            }
        }

        binding.btnCancelar.setOnClickListener {
            setResult(RESULT_CANCELED)
            finish()
        }
    }

    companion object {
        const val EXTRA_ID = "ID"
        const val EXTRA_TITULO = "TITULO"
        const val EXTRA_IMAGEN = "IMAGEN"
        const val ID_INVALIDO = -1
    }
}
