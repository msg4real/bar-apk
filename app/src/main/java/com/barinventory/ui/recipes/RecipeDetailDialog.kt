package com.barinventory.ui.recipes

import android.os.Bundle
import android.view.*
import androidx.fragment.app.DialogFragment
import com.barinventory.data.models.Recipe
import com.barinventory.databinding.DialogRecipeDetailBinding

class RecipeDetailDialog(private val recipe: Recipe) : DialogFragment() {
    private var _binding: DialogRecipeDetailBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = DialogRecipeDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        dialog?.window?.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)

        binding.tvName.text         = recipe.name
        binding.tvCategory.text     = recipe.category
        binding.tvGlass.text        = "Glass: ${recipe.glass.ifEmpty { "—" }}"
        binding.tvGarnish.text      = "Garnish: ${recipe.garnish.ifEmpty { "—" }}"
        binding.tvDescription.text  = recipe.description
        binding.tvInstructions.text = recipe.instructions

        val ingsText = recipe.ingredients.joinToString("\n") { ing ->
            val stock = if (!ing.inStock) " ⚠️" else ""
            "• ${ing.amount} ${ing.unit} ${ing.name}$stock".trim()
        }
        binding.tvIngredients.text = ingsText.ifEmpty { "No ingredients listed" }
        binding.btnClose.setOnClickListener { dismiss() }
    }

    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}
