package com.example.ud07cp01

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

    // Lista inmutable: cada cambio crea una lista nueva y se envía al adapter con submitList
    private var peliculas: List<Pelicula> = emptyList()

    private val editarLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { resultado ->
            if (resultado.resultCode == RESULT_OK) {
                val datos = resultado.data ?: return@registerForActivityResult
                val id = datos.getIntExtra(EditarActivity.EXTRA_ID, EditarActivity.ID_INVALIDO)
                val nuevoTitulo = datos.getStringExtra(EditarActivity.EXTRA_TITULO) ?: return@registerForActivityResult
                if (id == EditarActivity.ID_INVALIDO) return@registerForActivityResult

                actualizarLista(peliculas.map { if (it.id == id) it.copy(titulo = nuevoTitulo) else it })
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

        adapter = PeliculaAdapter { pelicula -> abrirDetalle(pelicula) }
        binding.rvPeliculas.layoutManager = LinearLayoutManager(this)
        binding.rvPeliculas.adapter = adapter

        binding.swipeRefresh.setOnRefreshListener {
            recargar()
            binding.swipeRefresh.isRefreshing = false
        }

        cargarPeliculas()
    }

    private fun actualizarLista(nuevaLista: List<Pelicula>) {
        peliculas = nuevaLista
        adapter.submitList(nuevaLista)
    }

    private fun cargarPeliculas() {
        actualizarLista(PeliculaProvider.listaCarga.toList())
    }

    private fun recargar() {
        cargarPeliculas()
        Snackbar.make(binding.root, R.string.lista_recargada, Snackbar.LENGTH_SHORT).show()
    }

    private fun limpiar() {
        AlertDialog.Builder(this)
            .setTitle(R.string.limpiar_titulo)
            .setMessage(R.string.limpiar_mensaje)
            .setNegativeButton(R.string.cerrar, null)
            .setPositiveButton(R.string.aceptar) { _, _ ->
                actualizarLista(emptyList())
                Snackbar.make(binding.root, R.string.lista_eliminada, Snackbar.LENGTH_SHORT).show()
            }
            .show()
    }

    private fun eliminar(pelicula: Pelicula) {
        AlertDialog.Builder(this)
            .setTitle(getString(R.string.eliminar_titulo, pelicula.titulo))
            .setMessage(getString(R.string.eliminar_mensaje, pelicula.titulo))
            .setNegativeButton(R.string.cerrar, null)
            .setPositiveButton(R.string.aceptar) { _, _ ->
                actualizarLista(peliculas.filterNot { it.id == pelicula.id })
                Snackbar.make(
                    binding.root,
                    getString(R.string.pelicula_eliminada, pelicula.titulo),
                    Snackbar.LENGTH_SHORT
                ).show()
            }
            .show()
    }

    private fun abrirDetalle(p: Pelicula) {
        val intent = Intent(this, DetalleActivity::class.java)
        intent.putExtra(DetalleActivity.EXTRA_PELICULA, p)
        startActivity(intent)
    }

    private fun editar(p: Pelicula) {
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
        val pelicula = adapter.currentList.getOrNull(item.groupId)
            ?: return super.onContextItemSelected(item)

        when (item.itemId) {
            PeliculaAdapter.MENU_ELIMINAR -> eliminar(pelicula)
            PeliculaAdapter.MENU_EDITAR -> editar(pelicula)
            else -> return super.onContextItemSelected(item)
        }
        return true
    }
}
