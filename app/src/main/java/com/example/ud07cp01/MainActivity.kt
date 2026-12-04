package com.example.ud07cp01

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.ud07cp01.adapter.PeliculaAdapter
import com.example.ud07cp01.databinding.ActivityMainBinding
import com.example.ud07cp01.model.Pelicula
import com.example.ud07cp01.provider.PeliculaProvider
import com.google.android.material.snackbar.Snackbar

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private lateinit var adapter: PeliculaAdapter

    private val peliculas = mutableListOf<Pelicula>()

    private val editarLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { resultado ->
            if (resultado.resultCode == RESULT_OK) {
                val datos = resultado.data ?: return@registerForActivityResult
                val id = datos.getIntExtra(EditarActivity.EXTRA_ID, -1)
                val nuevoTitulo = datos.getStringExtra(EditarActivity.EXTRA_TITULO) ?: return@registerForActivityResult

                val posicion = peliculas.indexOfFirst { it.id == id }
                if (posicion != -1) {
                    peliculas[posicion].titulo = nuevoTitulo
                    adapter.notifyItemChanged(posicion)
                }
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        setSupportActionBar(binding.toolbar)

        adapter = PeliculaAdapter(peliculas) { pelicula -> abrirDetalle(pelicula) }
        binding.rvPeliculas.layoutManager = LinearLayoutManager(this)
        binding.rvPeliculas.adapter = adapter

        binding.swipeRefresh.setOnRefreshListener {
            recargar()
            binding.swipeRefresh.isRefreshing = false
        }

        recargar()
    }

    @SuppressLint("NotifyDataSetChanged")
    private fun recargar() {
        peliculas.clear()
        peliculas.addAll(PeliculaProvider.listaCarga.map { it.copy() })
        adapter.notifyDataSetChanged()
    }

    private fun limpiar() {
        AlertDialog.Builder(this)
            .setTitle(R.string.limpiar_titulo)
            .setMessage(R.string.limpiar_mensaje)
            .setNegativeButton(R.string.cerrar, null)
            .setPositiveButton(R.string.aceptar) { _, _ ->
                val cuantas = peliculas.size
                peliculas.clear()
                adapter.notifyItemRangeRemoved(0, cuantas)
                Snackbar.make(binding.root, R.string.lista_eliminada, Snackbar.LENGTH_SHORT).show()
            }
            .show()
    }

    private fun eliminar(posicion: Int) {
        val titulo = peliculas[posicion].titulo
        AlertDialog.Builder(this)
            .setTitle(getString(R.string.eliminar_titulo, titulo))
            .setMessage(getString(R.string.eliminar_mensaje, titulo))
            .setNegativeButton(R.string.cerrar, null)
            .setPositiveButton(R.string.aceptar) { _, _ ->
                peliculas.removeAt(posicion)
                adapter.notifyItemRemoved(posicion)
            }
            .show()
    }

    private fun abrirDetalle(p: Pelicula) {
        val intent = Intent(this, DetalleActivity::class.java)
        intent.putExtra(DetalleActivity.EXTRA_TITULO, p.titulo)
        intent.putExtra(DetalleActivity.EXTRA_DESCRIPCION, p.descripcion)
        intent.putExtra(DetalleActivity.EXTRA_IMAGEN, p.imagen)
        intent.putExtra(DetalleActivity.EXTRA_ANIO, p.anio)
        intent.putExtra(DetalleActivity.EXTRA_DURACION, p.duracion)
        intent.putExtra(DetalleActivity.EXTRA_NACIONALIDAD, p.nacionalidad)
        startActivity(intent)
    }

    private fun editar(posicion: Int) {
        val p = peliculas[posicion]
        val intent = Intent(this, EditarActivity::class.java)
        intent.putExtra(EditarActivity.EXTRA_ID, p.id)
        intent.putExtra(EditarActivity.EXTRA_TITULO, p.titulo)
        intent.putExtra(EditarActivity.EXTRA_IMAGEN, p.imagen)
        editarLauncher.launch(intent)
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_main, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            R.id.action_limpiar -> limpiar()
            R.id.action_recargar -> recargar()
            else -> return super.onOptionsItemSelected(item)
        }
        return true
    }

    override fun onContextItemSelected(item: MenuItem): Boolean {
        val posicion = item.groupId
        if (posicion !in peliculas.indices) return super.onContextItemSelected(item)

        when (item.itemId) {
            PeliculaAdapter.MENU_ELIMINAR -> eliminar(posicion)
            PeliculaAdapter.MENU_EDITAR -> editar(posicion)
            else -> return super.onContextItemSelected(item)
        }
        return true
    }
}
