package com.barinventory.ui.recipes

import android.view.*
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.barinventory.data.models.Recipe
import com.barinventory.databinding.ItemRecipeBinding

class RecipesAdapter(
    private val canEdit: Boolean,
    private val onClick: (Recipe) -> Unit,
    private val onEdit:  (Recipe) -> Unit,
    private val onDelete:(Recipe) -> Unit,
) : ListAdapter<Recipe, RecipesAdapter.ViewHolder>(DIFF) {

    private var fullList: List<Recipe> = emptyList()

    override fun submitList(list: List<Recipe>?) {
        fullList = list ?: emptyList()
        super.submitList(list)
    }

    fun filter(query: String) {
        val filtered = if (query.isEmpty()) fullList
        else fullList.filter { it.name.contains(query,true) || it.category.contains(query,true) }
        super.submitList(filtered)
    }

    inner class ViewHolder(private val b: ItemRecipeBinding) : RecyclerView.ViewHolder(b.root) {
        fun bind(recipe: Recipe) {
            b.tvName.text     = recipe.name
            b.tvCategory.text = recipe.category
            b.tvGlass.text    = recipe.glass.ifEmpty { "—" }
            b.tvIngCount.text = "${recipe.ingredients.size} ingredient${if (recipe.ingredients.size != 1) "s" else ""}"
            b.root.setOnClickListener  { onClick(recipe) }
            b.btnEdit.visibility   = if (canEdit) View.VISIBLE else View.GONE
            b.btnDelete.visibility = if (canEdit) View.VISIBLE else View.GONE
            b.btnEdit.setOnClickListener   { onEdit(recipe) }
            b.btnDelete.setOnClickListener { onDelete(recipe) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        ViewHolder(ItemRecipeBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    override fun onBindViewHolder(holder: ViewHolder, position: Int) = holder.bind(getItem(position))

    companion object {
        val DIFF = object : DiffUtil.ItemCallback<Recipe>() {
            override fun areItemsTheSame(a: Recipe, b: Recipe) = a.id == b.id
            override fun areContentsTheSame(a: Recipe, b: Recipe) = a == b
        }
    }
}
