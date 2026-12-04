package com.example.ud07cp01

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.ud07cp01.databinding.ActivityDetalleBinding

class DetalleActivity : AppCompatActivity() {
    private lateinit var binding: ActivityDetalleBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityDetalleBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        binding.tvTitulo.text = intent.getStringExtra(EXTRA_TITULO) ?: ""
        binding.ivPoster.setImageResource(intent.getIntExtra(EXTRA_IMAGEN, 0))
        binding.tvDescripcion.text = getString(R.string.detalle_descripcion, intent.getStringExtra(EXTRA_DESCRIPCION) ?: "")
        binding.tvAnio.text = getString(R.string.detalle_anio, intent.getIntExtra(EXTRA_ANIO, 0))
        binding.tvDuracion.text = getString(R.string.detalle_duracion, intent.getIntExtra(EXTRA_DURACION, 0))
        binding.tvNacionalidad.text = getString(R.string.detalle_nacionalidad, intent.getStringExtra(EXTRA_NACIONALIDAD) ?: "")
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }

    companion object {
        const val EXTRA_TITULO = "TITULO"
        const val EXTRA_DESCRIPCION = "DESCRIPCION"
        const val EXTRA_IMAGEN = "IMAGEN"
        const val EXTRA_ANIO = "ANIO"
        const val EXTRA_DURACION = "DURACION"
        const val EXTRA_NACIONALIDAD = "NACIONALIDAD"
    }
}
