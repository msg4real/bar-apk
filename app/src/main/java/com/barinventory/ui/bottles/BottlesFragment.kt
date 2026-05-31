package com.barinventory.ui.bottles

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.*
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.barinventory.R
import com.barinventory.data.models.Bottle
import com.barinventory.data.repository.Result
import com.barinventory.databinding.FragmentBottlesBinding
import com.barinventory.utils.SessionManager
import com.google.android.material.snackbar.Snackbar

class BottlesFragment : Fragment() {

    private var _binding: FragmentBottlesBinding? = null
    private val binding get() = _binding!!
    private val viewModel: BottlesViewModel by viewModels { BottlesViewModelFactory(requireContext()) }
    private lateinit var adapter: BottlesAdapter
    private lateinit var session: SessionManager

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentBottlesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        session = SessionManager.getInstance(requireContext())

        adapter = BottlesAdapter(
            canEdit = session.canEdit,
            onEdit  = { bottle -> showEditDialog(bottle) },
            onDelete = { bottle -> confirmDelete(bottle) },
            onClick = { bottle -> showDetail(bottle) }
        )

        binding.recyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerView.adapter = adapter

        binding.fabAdd.visibility = if (session.canEdit) View.VISIBLE else View.GONE
        binding.fabAdd.setOnClickListener { showEditDialog(null) }

        binding.swipeRefresh.setOnRefreshListener { viewModel.loadBottles() }

        binding.etSearch.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) { adapter.filter(s.toString()) }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })

        viewModel.bottles.observe(viewLifecycleOwner) { result ->
            binding.swipeRefresh.isRefreshing = false
            when (result) {
                is Result.Success -> {
                    adapter.submitList(result.data)
                    binding.tvEmpty.visibility = if (result.data.isEmpty()) View.VISIBLE else View.GONE
                    binding.tvCount.text = "${result.data.size} bottle${if (result.data.size != 1) "s" else ""}"
                }
                is Result.Error -> {
                    Snackbar.make(binding.root, result.message, Snackbar.LENGTH_LONG).show()
                }
            }
        }

        viewModel.loadBottles()
    }

    private fun showEditDialog(bottle: Bottle?) {
        val dialog = BottleEditDialog(bottle) { saved ->
            if (saved.id == 0) {
                viewModel.createBottle(saved) { success, msg ->
                    if (success) viewModel.loadBottles()
                    else Snackbar.make(binding.root, msg, Snackbar.LENGTH_LONG).show()
                }
            } else {
                viewModel.updateBottle(saved) { success, msg ->
                    if (success) viewModel.loadBottles()
                    else Snackbar.make(binding.root, msg, Snackbar.LENGTH_LONG).show()
                }
            }
        }
        dialog.show(parentFragmentManager, "bottle_edit")
    }

    private fun confirmDelete(bottle: Bottle) {
        AlertDialog.Builder(requireContext())
            .setTitle("Delete ${bottle.name}?")
            .setMessage("This cannot be undone.")
            .setPositiveButton("Delete") { _, _ ->
                viewModel.deleteBottle(bottle.id) { success, msg ->
                    if (success) viewModel.loadBottles()
                    else Snackbar.make(binding.root, msg, Snackbar.LENGTH_LONG).show()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showDetail(bottle: Bottle) {
        val action = BottlesFragmentDirections.actionBottlesToDetail(bottle)
        findNavController().navigate(action)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
