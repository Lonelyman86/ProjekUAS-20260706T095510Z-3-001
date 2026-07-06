package com.example.projekuas.ui.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.projekuas.R
import com.example.projekuas.databinding.FragmentRoadmapBinding

class RoadmapFragment : Fragment() {
    private var _binding: FragmentRoadmapBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentRoadmapBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.btnViewTsk.setOnClickListener {
            findNavController().navigate(R.id.action_roadmap_to_tsk)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
