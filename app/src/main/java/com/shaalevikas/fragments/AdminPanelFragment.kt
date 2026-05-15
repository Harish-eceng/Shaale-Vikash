package com.shaalevikas.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.shaalevikas.R
import com.shaalevikas.adapters.NeedAdapter
import com.shaalevikas.databinding.FragmentAdminPanelBinding
import com.shaalevikas.models.Need
import com.shaalevikas.models.UiState
import com.shaalevikas.utils.showSnack
import com.shaalevikas.viewmodels.NeedsViewModel

class AdminPanelFragment : Fragment() {
    private var _binding: FragmentAdminPanelBinding? = null
    private val binding get() = _binding!!
    private val viewModel: NeedsViewModel by viewModels()
    private lateinit var adapter: NeedAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentAdminPanelBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        with(binding) {
            adapter = NeedAdapter(
                adminMode = true,
                onOpen = { openEditor(it) },
                onPledge = {},
                onEdit = { openEditor(it) },
                onDelete = { confirmDelete(it) },
                onComplete = { viewModel.markCompleted(it) }
            )
            adminRecycler.layoutManager = LinearLayoutManager(requireContext())
            adminRecycler.adapter = adapter
            addNeedFab.setOnClickListener { findNavController().navigate(R.id.action_admin_to_addEdit) }

            viewModel.needsState.observe(viewLifecycleOwner) { state ->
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

    private fun openEditor(need: Need) {
        findNavController().navigate(R.id.action_admin_to_addEdit, Bundle().apply { putString("needId", need.id) })
    }

    private fun confirmDelete(need: Need) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Delete need?")
            .setMessage("This removes ${need.title} from Firestore.")
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Delete") { _, _ -> viewModel.deleteNeed(need.id) }
            .show()
    }

    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }
}
