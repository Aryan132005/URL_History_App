package com.orufy.urlhistoryapp.ui.theme.ui

class HomeFragment {
}package com.orufy.urlhistoryapp.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.tabs.TabLayoutMediator
import com.orufy.urlhistoryapp.R
import com.orufy.urlhistoryapp.databinding.FragmentHomeBinding
import com.orufy.urlhistoryapp.ui.adapter.CarouselAdapter
import com.orufy.urlhistoryapp.utils.UrlValidator
import com.orufy.urlhistoryapp.viewmodel.UrlViewModel

class HomeFragment : Fragment() {
    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    private val viewModel: UrlViewModel by activityViewModels()
    private lateinit var carouselAdapter: CarouselAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupCarousel()
        setupClickListeners()
        observeNavigationResults()
    }

    private fun setupCarousel() {
        val carouselImages = listOf(R.drawable.carousel_1, R.drawable.carousel_2, R.drawable.carousel_3)
        carouselAdapter = CarouselAdapter(carouselImages)
        binding.viewPager.adapter = carouselAdapter
        TabLayoutMediator(binding.tabDots, binding.viewPager) { _, _ -> }.attach()
    }

    private fun setupClickListeners() {
        binding.openButton.setOnClickListener {
            val input = binding.urlEditText.text.toString()
            validateAndOpenUrl(input)
        }

        binding.toolbar.setOnMenuItemClickListener { menuItem ->
            when (menuItem.itemId) {
                R.id.action_history -> {
                    findNavController().navigate(R.id.action_home_to_history)
                    true
                }
                else -> false
            }
        }
    }

    private fun validateAndOpenUrl(input: String) {
        binding.urlInputLayout.error = null
        val result = UrlValidator.validateAndFormatUrl(input)
        result.fold(
            onSuccess = { validUrl ->
                viewModel.insertUrl(validUrl)
                val action = HomeFragmentDirections.actionHomeToWebview(validUrl, false)
                findNavController().navigate(action)
            },
            onFailure = { exception ->
                binding.urlInputLayout.error = exception.message
                Snackbar.make(binding.root, exception.message ?: "Invalid URL", Snackbar.LENGTH_SHORT).show()
            }
        )
    }

    private fun observeNavigationResults() {
        findNavController().currentBackStackEntry?.savedStateHandle?.apply {
            getLiveData<String>("retain_url").observe(viewLifecycleOwner) { url ->
                binding.urlEditText.setText(url)
                remove<String>("retain_url")
            }
            getLiveData<Boolean>("clear_url").observe(viewLifecycleOwner) { shouldClear ->
                if (shouldClear) {
                    binding.urlEditText.setText("")
                    remove<Boolean>("clear_url")
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}