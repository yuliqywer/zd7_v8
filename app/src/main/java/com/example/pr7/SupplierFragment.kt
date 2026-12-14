package com.example.pr7

import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.SearchView
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.pr7.data.AppDatabase
import com.example.pr7.data.Supplier
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class SupplierFragment : Fragment() {
    private lateinit var db: AppDatabase
    private lateinit var adapter: SupplierAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        val v = inflater.inflate(R.layout.fragment_supplier, container, false)
        val rv = v.findViewById<RecyclerView>(R.id.rvSuppliers)
        val searchView = v.findViewById<SearchView>(R.id.searchView)

        rv.layoutManager = LinearLayoutManager(context)
        adapter = SupplierAdapter()
        rv.adapter = adapter
        db = AppDatabase.getInstance(requireContext())

        // Тестовые данные при первом запуске
        viewLifecycleOwner.lifecycleScope.launch(Dispatchers.IO) {
            if (db.appDao().getAllSuppliers().value.isNullOrEmpty()) {
                db.appDao().insertSupplier(Supplier(name = "ООО Болты", contactInfo = "+7 999 111-22-33"))
            }
        }

        db.appDao().searchSuppliers("%%").observe(viewLifecycleOwner) { adapter.setItems(it) }

        searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?) = false
            override fun onQueryTextChange(newText: String?): Boolean {
                db.appDao().searchSuppliers("%${newText ?: ""}%").observe(viewLifecycleOwner) { adapter.setItems(it) }
                return true
            }
        })

        return v
    }

    inner class SupplierAdapter : RecyclerView.Adapter<SupplierAdapter.VH>() {
        private var items: List<Supplier> = emptyList()
        fun setItems(newItems: List<Supplier>) { items = newItems; notifyDataSetChanged() }
        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
            return VH(LayoutInflater.from(parent.context).inflate(R.layout.item_supplier, parent, false))
        }
        override fun onBindViewHolder(holder: VH, position: Int) {
            val item = items[position]
            holder.tvName.text = item.name
            holder.tvInfo.text = item.contactInfo

            // Удаление
            holder.ivDelete.setOnClickListener {
                viewLifecycleOwner.lifecycleScope.launch(Dispatchers.IO) { db.appDao().deleteSupplier(item) }
            }
        }
        override fun getItemCount() = items.size
        inner class VH(itemView: View) : RecyclerView.ViewHolder(itemView) {
            val tvName: TextView = itemView.findViewById(R.id.tvSupplierName)
            val tvInfo: TextView = itemView.findViewById(R.id.tvSupplierInfo)
            val ivDelete: ImageView = itemView.findViewById(R.id.ivDelete)
        }
    }
}