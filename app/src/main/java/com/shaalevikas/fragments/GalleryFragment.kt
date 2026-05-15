package com.shaalevikas.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.GridLayoutManager
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.shaalevikas.adapters.GalleryAdapter
import com.shaalevikas.databinding.DialogGalleryPreviewBinding
import com.shaalevikas.databinding.FragmentGalleryBinding
import com.shaalevikas.models.GalleryItem
import com.shaalevikas.utils.loadSchoolImage
import com.shaalevikas.viewmodels.ProfileViewModel

class GalleryFragment : Fragment() {
    private var _binding: FragmentGalleryBinding? = null
    private val binding get() = _binding!!
    private val viewModel: ProfileViewModel by viewModels()
    private lateinit var adapter: GalleryAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentGalleryBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        with(binding) {
            adapter = GalleryAdapter { showPreview(it) }
            galleryRecycler.layoutManager = GridLayoutManager(requireContext(), 2)
            galleryRecycler.adapter = adapter
            viewModel.gallery.observe(viewLifecycleOwner) { adapter.submitList(it) }
            viewModel.loadProfileData()
        }
    }

    private fun showPreview(item: GalleryItem) {
        val dialogBinding = DialogGalleryPreviewBinding.inflate(layoutInflater)
        dialogBinding.beforeImage.loadSchoolImage(item.beforeImage)
        dialogBinding.afterImage.loadSchoolImage(item.afterImage)
        dialogBinding.descriptionText.text = item.description
        MaterialAlertDialogBuilder(requireContext())
            .setView(dialogBinding.root)
            .setPositiveButton("Close", null)
            .show()
    }

    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }
}
