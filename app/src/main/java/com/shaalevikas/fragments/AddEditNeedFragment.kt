package com.shaalevikas.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.shaalevikas.databinding.FragmentAddEditNeedBinding
import com.shaalevikas.models.Need
import com.shaalevikas.models.UiState
import com.shaalevikas.utils.Constants
import com.shaalevikas.utils.showSnack
import com.shaalevikas.viewmodels.NeedsViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class AddEditNeedFragment : Fragment() {
    private var _binding: FragmentAddEditNeedBinding? = null
    private val binding get() = _binding!!
    private val viewModel: NeedsViewModel by viewModels()
    private var editingNeed: Need? = null
    private val formatter = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentAddEditNeedBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        with(binding) {
            categorySpinner.adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_dropdown_item, Constants.categories.drop(1))
            backButton.setOnClickListener { findNavController().popBackStack() }
            saveButton.setOnClickListener { saveNeed() }
            uploadBeforeButton.setOnClickListener { root.showSnack("Connect Firebase Storage picker here. URL fields are available for demo data.") }
            uploadAfterButton.setOnClickListener { root.showSnack("After image upload is simulated in this showcase build.") }

            viewModel.selectedNeed.observe(viewLifecycleOwner) { state ->
                progressIndicator.isVisible = state is UiState.Loading
                if (state is UiState.Success) bindNeed(state.data)
            }
            viewModel.actionState.observe(viewLifecycleOwner) { state ->
                progressIndicator.isVisible = state is UiState.Loading
                when (state) {
                    is UiState.Success -> {
                        root.showSnack(state.data)
                        findNavController().popBackStack()
                    }
                    is UiState.Error -> root.showSnack(state.message)
                    else -> Unit
                }
            }

            arguments?.getString("needId")?.takeIf { it.isNotBlank() }?.let { viewModel.loadNeed(it) }
        }
    }

    private fun bindNeed(need: Need) = with(binding) {
        editingNeed = need
        screenTitle.text = "Edit need"
        titleInput.setText(need.title)
        descriptionInput.setText(need.description)
        costInput.setText(need.estimatedCost.toInt().toString())
        progressInput.setText(need.progress.toString())
        beforeUrlInput.setText(need.beforeImageUrl.ifBlank { need.imageUrl })
        afterUrlInput.setText(need.afterImageUrl)
        deadlineInput.setText(formatter.format(need.deadline))
        categorySpinner.setSelection(Constants.categories.drop(1).indexOf(need.category).coerceAtLeast(0))
    }

    private fun saveNeed() = with(binding) {
        val title = titleInput.text.toString().trim()
        val description = descriptionInput.text.toString().trim()
        val estimatedCost = costInput.text.toString().toDoubleOrNull() ?: 0.0
        val progress = progressInput.text.toString().toIntOrNull()?.coerceIn(0, 100) ?: 0
        if (title.length < 4 || description.length < 12 || estimatedCost <= 0.0) {
            root.showSnack("Enter a clear title, description, and estimated cost.")
            return
        }
        val calendar = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, 30) }
        val deadline = runCatching { formatter.parse(deadlineInput.text.toString())?.time }.getOrNull() ?: calendar.timeInMillis
        val need = (editingNeed ?: Need()).copy(
            title = title,
            description = description,
            estimatedCost = estimatedCost,
            progress = progress,
            imageUrl = beforeUrlInput.text.toString(),
            beforeImageUrl = beforeUrlInput.text.toString(),
            afterImageUrl = afterUrlInput.text.toString(),
            category = Constants.categories.drop(1)[categorySpinner.selectedItemPosition],
            deadline = deadline,
            status = if (progress >= 100) Need.STATUS_COMPLETED else Need.STATUS_ACTIVE
        )
        if (need.id.isBlank()) viewModel.addNeed(need) else viewModel.updateNeed(need)
    }

    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }
}
