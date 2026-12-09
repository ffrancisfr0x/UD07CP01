package com.example.ud07cp01

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.IntentCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.ud07cp01.databinding.ActivityDetalleBinding
import com.example.ud07cp01.model.Pelicula

class DetalleActivity : AppCompatActivity() {
    private lateinit var binding: ActivityDetalleBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val pelicula = IntentCompat.getSerializableExtra(intent, EXTRA_PELICULA, Pelicula::class.java)
        if (pelicula == null) {
            finish()
            return
        }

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

        binding.tvTitulo.text = pelicula.titulo
        binding.ivPoster.setImageResource(pelicula.imagen)
        binding.tvDescripcion.text = getString(R.string.detalle_descripcion, pelicula.descripcion)
        binding.tvAnio.text = getString(R.string.detalle_anio, pelicula.anio)
        binding.tvDuracion.text = getString(R.string.detalle_duracion, pelicula.duracion)
        binding.tvNacionalidad.text = getString(R.string.detalle_nacionalidad, pelicula.nacionalidad)
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }

    companion object {
        const val EXTRA_PELICULA = "PELICULA"
    }
}
