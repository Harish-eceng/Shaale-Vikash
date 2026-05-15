package com.shaalevikas.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.widget.SearchView
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.shaalevikas.R
import com.shaalevikas.adapters.NeedAdapter
import com.shaalevikas.databinding.DialogPledgeBinding
import com.shaalevikas.databinding.FragmentNeedsBinding
import com.shaalevikas.models.Need
import com.shaalevikas.models.UiState
import com.shaalevikas.utils.Constants
import com.shaalevikas.utils.showSnack
import com.shaalevikas.viewmodels.NeedsViewModel

class NeedsFragment : Fragment() {
    private var _binding: FragmentNeedsBinding? = null
    private val binding get() = _binding!!
    private val viewModel: NeedsViewModel by viewModels()
    private lateinit var adapter: NeedAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentNeedsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        with(binding) {
            adapter = NeedAdapter(
                onOpen = { openDetails(it) },
                onPledge = { showPledgeDialog(it) }
            )
            needsRecycler.layoutManager = LinearLayoutManager(requireContext())
            needsRecycler.adapter = adapter

            categorySpinner.adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_dropdown_item, Constants.categories)
            categorySpinner.setSelection(0)
            categorySpinner.onItemSelectedListener = SimpleItemSelectedListener { viewModel.setCategory(Constants.categories[it]) }

            sortSwitch.setOnCheckedChangeListener { _, checked -> viewModel.setUrgencySort(checked) }
            searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
                override fun onQueryTextSubmit(query: String?) = true.also { viewModel.setSearch(query.orEmpty()) }
                override fun onQueryTextChange(newText: String?) = true.also { viewModel.setSearch(newText.orEmpty()) }
            })
            swipeRefresh.setOnRefreshListener { viewModel.refresh() }

            viewModel.needsState.observe(viewLifecycleOwner) { state ->
                swipeRefresh.isRefreshing = state is UiState.Loading
                emptyState.isVisible = state is UiState.Success && state.data.isEmpty()
                if (state is UiState.Success) adapter.submitList(state.data)
                if (state is UiState.Error) root.showSnack(state.message)
            }
            viewModel.actionState.observe(viewLifecycleOwner) { state ->
                if (state is UiState.Success) root.showSnack(state.data)
                if (state is UiState.Error) root.showSnack(state.message)
            }
            viewModel.observeNeeds()
        }
    }

    private fun openDetails(need: Need) {
        findNavController().navigate(R.id.action_needs_to_detail, Bundle().apply { putString("needId", need.id) })
    }

    private fun showPledgeDialog(need: Need) {
        val dialogBinding = DialogPledgeBinding.inflate(layoutInflater)
        dialogBinding.supportTypeSpinner.adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_dropdown_item, Constants.supportTypes)
        val dialog = MaterialAlertDialogBuilder(requireContext())
            .setTitle("Pledge support")
            .setView(dialogBinding.root)
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Pledge", null)
            .create()
        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                val amount = dialogBinding.amountInput.text.toString().toDoubleOrNull() ?: 0.0
                val quantity = dialogBinding.quantityInput.text.toString().toIntOrNull() ?: 0
                val supportType = Constants.supportTypes[dialogBinding.supportTypeSpinner.selectedItemPosition]
                viewModel.pledge(need.id, dialogBinding.nameInput.text.toString(), supportType, amount, quantity)
                dialog.dismiss()
                MaterialAlertDialogBuilder(requireContext())
                    .setTitle("Thank you")
                    .setMessage("Your simulated pledge has been recorded for ${need.title}.")
                    .setPositiveButton("Done", null)
                    .show()
            }
        }
        dialog.show()
    }

    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }
}
