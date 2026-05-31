package com.barinventory.ui.bottles

import android.os.Bundle
import android.view.*
import androidx.fragment.app.DialogFragment
import com.barinventory.data.models.Bottle
import com.barinventory.databinding.DialogBottleEditBinding

class BottleEditDialog(
    private val bottle: Bottle?,
    private val onSave: (Bottle) -> Unit
) : DialogFragment() {

    private var _binding: DialogBottleEditBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = DialogBottleEditBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        dialog?.window?.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)

        binding.tvTitle.text = if (bottle == null) "Add Bottle" else "Edit Bottle"

        bottle?.let {
            binding.etName.setText(it.name)
            binding.etBrand.setText(it.brand)
            binding.etCategory.setText(it.category)
            binding.etVintage.setText(it.vintage)
            binding.etAbv.setText(it.abv?.toString() ?: "")
            binding.etCountry.setText(it.country)
            binding.sliderFill.value = it.fill.toFloat()
            binding.etBarcode.setText(it.barcode)
            binding.etNotes.setText(it.notes)
        }

        binding.sliderFill.addOnChangeListener { _, value, _ ->
            binding.tvFillValue.text = "${value.toInt()}%"
        }
        binding.tvFillValue.text = "${(bottle?.fill ?: 100)}%"

        binding.btnSave.setOnClickListener {
            val name = binding.etName.text.toString().trim()
            if (name.isEmpty()) {
                binding.tilName.error = "Name is required"
                return@setOnClickListener
            }
            val saved = Bottle(
                id       = bottle?.id ?: 0,
                name     = name,
                brand    = binding.etBrand.text.toString().trim(),
                category = binding.etCategory.text.toString().trim(),
                vintage  = binding.etVintage.text.toString().trim(),
                abv      = binding.etAbv.text.toString().toDoubleOrNull(),
                country  = binding.etCountry.text.toString().trim(),
                fill     = binding.sliderFill.value.toInt(),
                barcode  = binding.etBarcode.text.toString().trim(),
                notes    = binding.etNotes.text.toString().trim()
            )
            onSave(saved)
            dismiss()
        }

        binding.btnCancel.setOnClickListener { dismiss() }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
