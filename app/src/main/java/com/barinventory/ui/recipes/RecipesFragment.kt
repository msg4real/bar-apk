package com.barinventory.ui.recipes

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.*
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.barinventory.data.models.Recipe
import com.barinventory.data.repository.Result
import com.barinventory.databinding.FragmentRecipesBinding
import com.barinventory.utils.SessionManager
import com.google.android.material.snackbar.Snackbar

class RecipesFragment : Fragment() {

    private var _binding: FragmentRecipesBinding? = null
    private val binding get() = _binding!!
    private val viewModel: RecipesViewModel by viewModels { RecipesViewModelFactory(requireContext()) }
    private lateinit var adapter: RecipesAdapter
    private lateinit var session: SessionManager

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentRecipesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        session = SessionManager.getInstance(requireContext())

        adapter = RecipesAdapter(
            canEdit   = session.canEdit,
            onClick   = { recipe -> showDetail(recipe) },
            onEdit    = { recipe -> showEditDialog(recipe) },
            onDelete  = { recipe -> confirmDelete(recipe) }
        )

        binding.recyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerView.adapter = adapter
        binding.fabAdd.visibility = if (session.canEdit) View.VISIBLE else View.GONE
        binding.fabAdd.setOnClickListener { showEditDialog(null) }
        binding.swipeRefresh.setOnRefreshListener { viewModel.loadRecipes() }

        binding.etSearch.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) { adapter.filter(s.toString()) }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })

        viewModel.recipes.observe(viewLifecycleOwner) { result ->
            binding.swipeRefresh.isRefreshing = false
            when (result) {
                is Result.Success -> {
                    adapter.submitList(result.data)
                    binding.tvEmpty.visibility = if (result.data.isEmpty()) View.VISIBLE else View.GONE
                }
                is Result.Error -> Snackbar.make(binding.root, result.message, Snackbar.LENGTH_LONG).show()
            }
        }

        viewModel.loadRecipes()
    }

    private fun showDetail(recipe: Recipe) {
        RecipeDetailDialog(recipe).show(parentFragmentManager, "recipe_detail")
    }

    private fun showEditDialog(recipe: Recipe?) {
        RecipeEditDialog(recipe) { saved ->
            if (saved.id == 0) {
                viewModel.createRecipe(saved) { success, msg ->
                    if (success) viewModel.loadRecipes()
                    else Snackbar.make(binding.root, msg, Snackbar.LENGTH_LONG).show()
                }
            } else {
                viewModel.updateRecipe(saved) { success, msg ->
                    if (success) viewModel.loadRecipes()
                    else Snackbar.make(binding.root, msg, Snackbar.LENGTH_LONG).show()
                }
            }
        }.show(parentFragmentManager, "recipe_edit")
    }

    private fun confirmDelete(recipe: Recipe) {
        AlertDialog.Builder(requireContext())
            .setTitle("Delete ${recipe.name}?")
            .setPositiveButton("Delete") { _, _ ->
                viewModel.deleteRecipe(recipe.id) { success, msg ->
                    if (success) viewModel.loadRecipes()
                    else Snackbar.make(binding.root, msg, Snackbar.LENGTH_LONG).show()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
