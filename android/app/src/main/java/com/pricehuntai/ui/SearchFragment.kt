package com.pricehuntai.ui

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.speech.RecognizerIntent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.pricehuntai.MainActivity
import com.pricehuntai.data.remote.ProductDto
import com.pricehuntai.data.repository.UiState
import com.pricehuntai.databinding.FragmentSearchBinding
import com.pricehuntai.ui.adapters.ProductAdapter
import com.pricehuntai.utils.BrowserUtils
import com.pricehuntai.utils.ShareUtils
import java.util.Locale

class SearchFragment : Fragment() {
    private var _binding: FragmentSearchBinding? = null
    private val binding get() = _binding!!
    private val viewModel: MainViewModel by activityViewModels()
    private lateinit var adapter: ProductAdapter

    private val voiceLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val spoken = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull().orEmpty()
            if (spoken.isNotBlank()) search(spoken)
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentSearchBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        adapter = ProductAdapter(
            onBuy = { BrowserUtils.open(requireContext(), it.link) },
            onWish = { viewModel.toggleWishlist(it); Toast.makeText(requireContext(), "Wishlist updated", Toast.LENGTH_SHORT).show() },
            onShare = { ShareUtils.share(requireContext(), it) },
            onCopy = { ShareUtils.copyLink(requireContext(), it.link) }
        )
        binding.resultsRecycler.layoutManager = LinearLayoutManager(requireContext())
        binding.resultsRecycler.adapter = adapter
        binding.searchButton.setOnClickListener { search(binding.searchInput.text.toString()) }
        binding.voiceButton.setOnClickListener { startVoiceSearch() }
        binding.swipeRefresh.setOnRefreshListener { viewModel.refresh() }
        binding.searchInput.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                search(binding.searchInput.text.toString())
                true
            } else false
        }
        viewModel.searchState.observe(viewLifecycleOwner, ::render)
    }

    fun search(query: String) {
        binding.searchInput.setText(query)
        viewModel.search(query)
    }

    private fun render(state: UiState<List<ProductDto>>) = with(binding) {
        swipeRefresh.isRefreshing = false
        shimmer.visibility = if (state is UiState.Loading) View.VISIBLE else View.GONE
        if (state is UiState.Loading) shimmer.startShimmer() else shimmer.stopShimmer()
        errorText.visibility = if (state is UiState.Error) View.VISIBLE else View.GONE
        resultsRecycler.visibility = if (state is UiState.Success) View.VISIBLE else View.GONE
        chart.visibility = if (state is UiState.Success) View.VISIBLE else View.GONE
        when (state) {
            is UiState.Success -> { adapter.submitList(state.data); chart.submitProducts(state.data) }
            is UiState.Error -> errorText.text = state.message
            else -> Unit
        }
    }

    private fun startVoiceSearch() {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault())
            putExtra(RecognizerIntent.EXTRA_PROMPT, "Say a product name")
        }
        voiceLauncher.launch(intent)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
