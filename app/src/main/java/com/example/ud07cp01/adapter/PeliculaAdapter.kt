package com.example.ud07cp01.adapter

import android.view.ContextMenu
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.ud07cp01.R
import com.example.ud07cp01.databinding.ItemPeliculaBinding
import com.example.ud07cp01.model.Pelicula

class PeliculaAdapter(
    private val alPulsar: (Pelicula) -> Unit
) : ListAdapter<Pelicula, PeliculaAdapter.PeliculaViewHolder>(PeliculaDiffCallback()) {
    class PeliculaViewHolder(private val binding: ItemPeliculaBinding) :
        RecyclerView.ViewHolder(binding.root), View.OnCreateContextMenuListener {
        init {
            itemView.setOnCreateContextMenuListener(this)
        }

        fun render(p: Pelicula) {
            binding.ivPoster.setImageResource(p.imagen)
            binding.tvTitulo.text = p.titulo
        }

        override fun onCreateContextMenu(menu: ContextMenu?, v: View?, menuInfo: ContextMenu.ContextMenuInfo?) {
            if (menu == null) return
            menu.setHeaderTitle(binding.tvTitulo.text)
            menu.add(bindingAdapterPosition, MENU_ELIMINAR, 0, R.string.eliminar)
            menu.add(bindingAdapterPosition, MENU_EDITAR, 1, R.string.editar)
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PeliculaViewHolder {
        val binding = ItemPeliculaBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return PeliculaViewHolder(binding)
    }

    override fun onBindViewHolder(holder: PeliculaViewHolder, position: Int) {
        val pelicula = getItem(position)
        holder.render(pelicula)
        holder.itemView.setOnClickListener { alPulsar(pelicula) }
    }

    companion object {
        const val MENU_ELIMINAR = 1
        const val MENU_EDITAR = 2
    }
}

class PeliculaDiffCallback : DiffUtil.ItemCallback<Pelicula>() {
    override fun areItemsTheSame(oldItem: Pelicula, newItem: Pelicula): Boolean =
        oldItem.id == newItem.id

    override fun areContentsTheSame(oldItem: Pelicula, newItem: Pelicula): Boolean =
        oldItem == newItem
}
