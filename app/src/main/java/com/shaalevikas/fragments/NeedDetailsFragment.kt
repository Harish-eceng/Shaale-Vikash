package com.shaalevikas.fragments

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import androidx.appcompat.app.AlertDialog
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.shaalevikas.adapters.PledgeAdapter
import com.shaalevikas.adapters.TimelineAdapter
import com.shaalevikas.databinding.DialogPledgeBinding
import com.shaalevikas.databinding.FragmentNeedDetailsBinding
import com.shaalevikas.models.Need
import com.shaalevikas.models.UiState
import com.shaalevikas.utils.Constants
import com.shaalevikas.utils.DateUtils
import com.shaalevikas.utils.DummyData
import com.shaalevikas.utils.loadSchoolImage
import com.shaalevikas.utils.showSnack
import com.shaalevikas.viewmodels.NeedsViewModel
import java.text.NumberFormat
import java.util.Locale

class NeedDetailsFragment : Fragment() {
    private var _binding: FragmentNeedDetailsBinding? = null
    private val binding get() = _binding!!
    private val viewModel: NeedsViewModel by viewModels()
    private val timelineAdapter = TimelineAdapter()
    private val pledgeAdapter = PledgeAdapter()
    private var currentNeed: Need? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentNeedDetailsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        with(binding) {
            timelineRecycler.layoutManager = LinearLayoutManager(requireContext())
            timelineRecycler.adapter = timelineAdapter
            supportersRecycler.layoutManager = LinearLayoutManager(requireContext())
            supportersRecycler.adapter = pledgeAdapter
            backButton.setOnClickListener { requireActivity().onBackPressedDispatcher.onBackPressed() }
            pledgeButton.setOnClickListener { currentNeed?.let { showPledgeDialog(it) } }
            shareButton.setOnClickListener { shareNeed() }

            viewModel.selectedNeed.observe(viewLifecycleOwner) { state ->
                loadingIndicator.isVisible = state is UiState.Loading
                if (state is UiState.Success) bindNeed(state.data)
                if (state is UiState.Error) root.showSnack(state.message)
            }
            viewModel.pledges.observe(viewLifecycleOwner) { pledgeAdapter.submitList(it) }
            viewModel.actionState.observe(viewLifecycleOwner) { state ->
                if (state is UiState.Success) root.showSnack(state.data)
                if (state is UiState.Error) root.showSnack(state.message)
            }
            viewModel.loadNeed(arguments?.getString("needId").orEmpty())
        }
    }

    private fun bindNeed(need: Need) = with(binding) {
        currentNeed = need
        val heroUrl = if (need.status == Need.STATUS_COMPLETED && need.afterImageUrl.isNotBlank()) need.afterImageUrl else need.imageUrl.ifBlank { need.beforeImageUrl }
        heroImage.loadSchoolImage(heroUrl)
        titleText.text = need.title
        categoryText.text = need.category
        descriptionText.text = need.description
        costText.text = NumberFormat.getCurrencyInstance(Locale("en", "IN")).format(need.estimatedCost)
        deadlineText.text = DateUtils.format(need.deadline)
        progressBar.progress = need.pledgedPercentage
        progressText.text = "${need.pledgedPercentage}% pledged • ${need.pledgeCount} supporters"
        beforeImage.loadSchoolImage(need.beforeImageUrl.ifBlank { need.imageUrl })
        afterImage.loadSchoolImage(need.afterImageUrl)
        timelineAdapter.submitList(DummyData.timelineFor(need))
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
            }
        }
        dialog.show()
    }

    private fun shareNeed() {
        val need = currentNeed ?: return
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, "Support ${need.title} on Shaale-Vikas. Estimated need: ${need.estimatedCost}.")
        }
        startActivity(Intent.createChooser(intent, "Share need"))
    }

    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }
}
