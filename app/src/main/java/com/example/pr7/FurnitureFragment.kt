package com.example.pr7

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.pr7.api.RetrofitClient
import com.example.pr7.data.AppDatabase
import com.example.pr7.data.FurnitureType
import com.squareup.picasso.Picasso
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class FurnitureFragment : Fragment() {
    private lateinit var db: AppDatabase
    private lateinit var adapter: FurnitureAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        val v = inflater.inflate(R.layout.fragment_furniture, container, false)
        val rv = v.findViewById<RecyclerView>(R.id.rvFurniture)
        rv.layoutManager = LinearLayoutManager(context)
        adapter = FurnitureAdapter()
        rv.adapter = adapter
        db = AppDatabase.getInstance(requireContext())

        db.appDao().getAllFurniture().observe(viewLifecycleOwner) { adapter.setItems(it) }
        loadFromApi()

        return v
    }

    private fun loadFromApi() {
        viewLifecycleOwner.lifecycleScope.launch {
            val count = withContext(Dispatchers.IO) { db.appDao().getFurnitureCount() }
            if (count == 0) {
                try {
                    val response = RetrofitClient.apiService.getFurnitureFromApi()
                    withContext(Dispatchers.IO) {
                        response.products.take(10).forEach { item ->
                            db.appDao().insertFurniture(FurnitureType(name = item.title, imageUrl = item.thumbnail))
                        }
                    }
                } catch (e: Exception) { e.printStackTrace() }
            }
        }
    }

    inner class FurnitureAdapter : RecyclerView.Adapter<FurnitureAdapter.VH>() {
        private var items: List<FurnitureType> = emptyList()
        fun setItems(newItems: List<FurnitureType>) { items = newItems; notifyDataSetChanged() }
        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
            return VH(LayoutInflater.from(parent.context).inflate(R.layout.item_furniture, parent, false))
        }
        override fun onBindViewHolder(holder: VH, position: Int) {
            val item = items[position]
            holder.tvName.text = item.name
            Picasso.get().load(item.imageUrl).into(holder.ivImage)

            // Удаление
            holder.ivDelete.setOnClickListener {
                viewLifecycleOwner.lifecycleScope.launch(Dispatchers.IO) { db.appDao().deleteFurniture(item) }
            }
        }
        override fun getItemCount() = items.size
        inner class VH(itemView: View) : RecyclerView.ViewHolder(itemView) {
            val ivImage: ImageView = itemView.findViewById(R.id.ivFurniture)
            val tvName: TextView = itemView.findViewById(R.id.tvName)
            val ivDelete: ImageView = itemView.findViewById(R.id.ivDelete)
        }
    }
}