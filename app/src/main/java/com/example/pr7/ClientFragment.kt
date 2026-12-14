package com.example.pr7

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.pr7.data.AppDatabase
import com.example.pr7.data.Client
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class ClientFragment : Fragment() {
    private lateinit var db: AppDatabase
    private lateinit var adapter: ClientAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        val v = inflater.inflate(R.layout.fragment_client, container, false)
        val rv = v.findViewById<RecyclerView>(R.id.rvClients)
        rv.layoutManager = LinearLayoutManager(context)
        adapter = ClientAdapter()
        rv.adapter = adapter
        db = AppDatabase.getInstance(requireContext())

        viewLifecycleOwner.lifecycleScope.launch(Dispatchers.IO) {
            if (db.appDao().getAllClients().value.isNullOrEmpty()) {
                db.appDao().insertClient(Client(name = "Иван Иванов", discount = 10))
                db.appDao().insertClient(Client(name = "Петр Петров", discount = 5))
            }
        }

        db.appDao().getAllClients().observe(viewLifecycleOwner) { adapter.setItems(it) }
        return v
    }

    inner class ClientAdapter : RecyclerView.Adapter<ClientAdapter.VH>() {
        private var items: List<Client> = emptyList()
        fun setItems(newItems: List<Client>) { items = newItems; notifyDataSetChanged() }
        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
            return VH(LayoutInflater.from(parent.context).inflate(R.layout.item_client, parent, false))
        }
        override fun onBindViewHolder(holder: VH, position: Int) {
            val item = items[position]
            holder.tvName.text = item.name
            holder.tvDiscount.text = "Скидка: ${item.discount}%"
        }
        override fun getItemCount() = items.size
        inner class VH(itemView: View) : RecyclerView.ViewHolder(itemView) {
            val tvName: TextView = itemView.findViewById(R.id.tvClientName)
            val tvDiscount: TextView = itemView.findViewById(R.id.tvClientDiscount)
        }
    }
}