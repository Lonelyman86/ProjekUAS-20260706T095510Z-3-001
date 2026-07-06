package com.example.projekuas.ui.fragments

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.example.projekuas.NotebookActivity
import com.example.projekuas.R
import com.example.projekuas.databinding.FragmentHomeBinding
import com.example.projekuas.viewmodel.VocabularyViewModel

class HomeFragment : Fragment() {
    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    private val viewModel: VocabularyViewModel by viewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        binding.btnOpenNotebook.setOnClickListener {
            startActivity(Intent(requireContext(), com.example.projekuas.CategoryActivity::class.java))
        }

        viewModel.allVocabulary.observe(viewLifecycleOwner) { list ->
            val total = list.size
            val memorized = list.count { it.is_memorized == 1 }
            
            binding.tvTotalVocab.text = getString(R.string.total_vocab, total)
            binding.tvMemorizedCount.text = getString(R.string.memorized_count, memorized)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
