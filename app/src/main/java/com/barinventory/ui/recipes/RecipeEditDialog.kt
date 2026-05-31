package com.barinventory.ui.recipes

import android.os.Bundle
import android.view.*
import androidx.fragment.app.DialogFragment
import com.barinventory.data.models.Recipe
import com.barinventory.databinding.DialogRecipeEditBinding

class RecipeEditDialog(private val recipe: Recipe?, private val onSave: (Recipe) -> Unit) : DialogFragment() {
    private var _binding: DialogRecipeEditBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = DialogRecipeEditBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        dialog?.window?.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        binding.tvTitle.text = if (recipe == null) "Add Recipe" else "Edit Recipe"

        recipe?.let {
            binding.etName.setText(it.name)
            binding.etCategory.setText(it.category)
            binding.etGlass.setText(it.glass)
            binding.etGarnish.setText(it.garnish)
            binding.etDescription.setText(it.description)
            binding.etInstructions.setText(it.instructions)
            val ingsStr = it.ingredients.joinToString("; ") { i -> "${i.amount} ${i.unit} ${i.name}".trim() }
            binding.etIngredients.setText(ingsStr)
        }

        binding.btnSave.setOnClickListener {
            val name = binding.etName.text.toString().trim()
            if (name.isEmpty()) { binding.tilName.error = "Required"; return@setOnClickListener }
            onSave(Recipe(
                id           = recipe?.id ?: 0,
                name         = name,
                category     = binding.etCategory.text.toString().trim(),
                glass        = binding.etGlass.text.toString().trim(),
                garnish      = binding.etGarnish.text.toString().trim(),
                description  = binding.etDescription.text.toString().trim(),
                instructions = binding.etInstructions.text.toString().trim()
            ))
            dismiss()
        }
        binding.btnCancel.setOnClickListener { dismiss() }
    }

    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}
