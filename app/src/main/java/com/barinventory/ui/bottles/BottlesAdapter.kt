package com.barinventory.ui.bottles

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.barinventory.data.models.Bottle
import com.barinventory.databinding.ItemBottleBinding

class BottlesAdapter(
    private val canEdit: Boolean,
    private val onClick: (Bottle) -> Unit,
    private val onEdit:  (Bottle) -> Unit,
    private val onDelete:(Bottle) -> Unit,
) : ListAdapter<Bottle, BottlesAdapter.ViewHolder>(DIFF) {

    private var fullList: List<Bottle> = emptyList()

    override fun submitList(list: List<Bottle>?) {
        fullList = list ?: emptyList()
        super.submitList(list)
    }

    fun filter(query: String) {
        val filtered = if (query.isEmpty()) fullList
        else fullList.filter {
            it.name.contains(query, true) ||
            it.brand.contains(query, true) ||
            it.category.contains(query, true) ||
            it.barcode.contains(query, true)
        }
        super.submitList(filtered)
    }

    inner class ViewHolder(private val b: ItemBottleBinding) : RecyclerView.ViewHolder(b.root) {
        fun bind(bottle: Bottle) {
            b.tvName.text     = bottle.name
            b.tvBrand.text    = bottle.brand.ifEmpty { bottle.category }
            b.tvCategory.text = bottle.category
            b.tvAbv.text      = if (bottle.abv != null) "${bottle.abv}%" else ""
            b.tvFill.text     = "${bottle.fill}%"
            b.fillBar.progress = bottle.fill

            // Fill bar colour
            val color = when {
                bottle.fill >= 75 -> 0xFF4CAF82.toInt()
                bottle.fill >= 40 -> 0xFFE8A84A.toInt()
                else              -> 0xFFE05252.toInt()
            }
            b.fillBar.setIndicatorColor(color)

            b.root.setOnClickListener { onClick(bottle) }
            b.btnEdit.visibility   = if (canEdit) View.VISIBLE else View.GONE
            b.btnDelete.visibility = if (canEdit) View.VISIBLE else View.GONE
            b.btnEdit.setOnClickListener   { onEdit(bottle) }
            b.btnDelete.setOnClickListener { onDelete(bottle) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        ViewHolder(ItemBottleBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: ViewHolder, position: Int) = holder.bind(getItem(position))

    companion object {
        val DIFF = object : DiffUtil.ItemCallback<Bottle>() {
            override fun areItemsTheSame(a: Bottle, b: Bottle) = a.id == b.id
            override fun areContentsTheSame(a: Bottle, b: Bottle) = a == b
        }
    }
}
