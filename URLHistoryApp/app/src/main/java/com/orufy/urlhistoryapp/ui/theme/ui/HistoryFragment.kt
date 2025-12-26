package com.orufy.urlhistoryapp.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import com.orufy.urlhistoryapp.databinding.FragmentHistoryBinding
import com.orufy.urlhistoryapp.ui.adapter.HistoryAdapter
import com.orufy.urlhistoryapp.viewmodel.UrlViewModel

class HistoryFragment : Fragment() {
    private var _binding: FragmentHistoryBinding? = null
    private val binding get() = _binding!!
    private val viewModel: UrlViewModel by activityViewModels()
    private lateinit var historyAdapter: HistoryAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentHistoryBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupToolbar()
        setupRecyclerView()
        setupClickListeners()
        observeViewModel()
    }

    private fun setupToolbar() {
        binding.toolbar.setNavigationOnClickListener {
            findNavController().navigateUp()
        }
    }

    private fun setupRecyclerView() {
        historyAdapter = HistoryAdapter()
        binding.historyRecyclerView.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = historyAdapter
        }
    }

    private fun setupClickListeners() {
        binding.clearButton.setOnClickListener {
            showClearConfirmationDialog()
        }
        binding.uploadButton.setOnClickListener {
            viewModel.uploadUrls()
        }
    }

    private fun observeViewModel() {
        viewModel.allUrls.observe(viewLifecycleOwner) { urls ->
            if (urls.isEmpty()) {
                binding.historyRecyclerView.visibility = View.GONE
                binding.emptyTextView.visibility = View.VISIBLE
            } else {
                binding.historyRecyclerView.visibility = View.VISIBLE
                binding.emptyTextView.visibility = View.GONE
                historyAdapter.submitList(urls)
            }
        }

        viewModel.uploadStatus.observe(viewLifecycleOwner) { status ->
            when (status) {
                is UrlViewModel.UploadStatus.Loading -> {
                    binding.uploadButton.isEnabled = false
                    binding.uploadButton.text = "Uploading..."
                }
                is UrlViewModel.UploadStatus.Success -> {
                    binding.uploadButton.isEnabled = true
                    binding.uploadButton.text = "Upload"
                    Snackbar.make(binding.root, status.message, Snackbar.LENGTH_LONG).show()
                    viewModel.resetUploadStatus()
                }
                is UrlViewModel.UploadStatus.Error -> {
                    binding.uploadButton.isEnabled = true
                    binding.uploadButton.text = "Upload"
                    Snackbar.make(binding.root, status.message, Snackbar.LENGTH_LONG).show()
                    viewModel.resetUploadStatus()
                }
                is UrlViewModel.UploadStatus.Idle -> {
                    binding.uploadButton.isEnabled = true
                    binding.uploadButton.text = "Upload"
                }
            }
        }
    }

    private fun showClearConfirmationDialog() {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Clear History")
            .setMessage("Are you sure you want to delete all history?")
            .setPositiveButton("Clear") { _, _ ->
                viewModel.deleteAllUrls()
                Snackbar.make(binding.root, "History cleared", Snackbar.LENGTH_SHORT).show()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}