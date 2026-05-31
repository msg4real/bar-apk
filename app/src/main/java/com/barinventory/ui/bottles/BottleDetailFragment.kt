package com.barinventory.ui.bottles

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.barinventory.data.models.Bottle
import com.barinventory.databinding.FragmentBottleDetailBinding
import com.barinventory.utils.SessionManager

class BottleDetailFragment : Fragment() {

    private var _binding: FragmentBottleDetailBinding? = null
    private val binding get() = _binding!!
    private val args: BottleDetailFragmentArgs by navArgs()
    private val viewModel: BottlesViewModel by viewModels { BottlesViewModelFactory(requireContext()) }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentBottleDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val session = SessionManager.getInstance(requireContext())
        val bottle  = args.bottle

        bind(bottle)

        binding.btnEdit.visibility = if (session.canEdit) View.VISIBLE else View.GONE
        binding.btnEdit.setOnClickListener {
            BottleEditDialog(bottle) { saved ->
                viewModel.updateBottle(saved) { success, _ ->
                    if (success) findNavController().navigateUp()
                }
            }.show(parentFragmentManager, "detail_edit")
        }
    }

    private fun bind(bottle: Bottle) {
        binding.tvName.text  = bottle.name
        binding.tvBrand.text = bottle.brand.ifEmpty { bottle.category }
        binding.tvFill.text  = "${bottle.fill}%"
        binding.fillBar.progress = bottle.fill

        val fillColor = when {
            bottle.fill >= 75 -> 0xFF4CAF82.toInt()
            bottle.fill >= 40 -> 0xFFE8A84A.toInt()
            else              -> 0xFFE05252.toInt()
        }
        binding.fillBar.setIndicatorColor(fillColor)

        // Build details grid
        val details = listOfNotNull(
            if (bottle.category.isNotEmpty())  "Category"  to bottle.category  else null,
            if (bottle.abv != null)             "ABV"       to "${bottle.abv}%" else null,
            if (bottle.vintage.isNotEmpty())    "Vintage"   to bottle.vintage   else null,
            if (bottle.country.isNotEmpty())    "Country"   to bottle.country   else null,
            if (bottle.barcode.isNotEmpty())    "Barcode"   to bottle.barcode   else null,
        )

        details.forEach { (label, value) ->
            val row = LinearLayout(requireContext()).apply {
                orientation = LinearLayout.HORIZONTAL
                setPadding(0, 4, 0, 4)
            }
            row.addView(TextView(requireContext()).apply {
                text      = label
                textSize  = 13f
                setTextColor(0xFF9a8f78.toInt())
                minWidth  = 300
            })
            row.addView(TextView(requireContext()).apply {
                text     = value
                textSize = 13f
                setTextColor(0xFFf0e8d4.toInt())
            })
            binding.detailsGrid.addView(row)
        }

        binding.tvNotes.text = bottle.notes
        binding.tvNotes.visibility = if (bottle.notes.isNotEmpty()) View.VISIBLE else View.GONE
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
