package com.example.projekuas.ui.fragments

import android.os.Bundle
import android.util.TypedValue
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.TableRow
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.example.projekuas.R
import com.example.projekuas.data.model.TskItem
import com.example.projekuas.databinding.FragmentTskBinding
import com.example.projekuas.ui.adapters.TskAdapter
import com.example.projekuas.ui.viewmodels.TskViewModel
import java.text.NumberFormat
import java.util.Locale

class TskFragment : Fragment() {
    private var _binding: FragmentTskBinding? = null
    private val binding get() = _binding!!
    
    private val viewModel: TskViewModel by viewModels()
    private val tskAdapter = TskAdapter()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentTskBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        setupRecyclerView()
        setupTabs()
        observeViewModel()
        
        binding.btnSearch.setOnClickListener {
            viewModel.search(binding.etSearch.text.toString())
        }

        binding.btnApplyFilter.setOnClickListener {
            val location = binding.spinnerLocation.text.toString()
            val language = binding.spinnerLanguage.text.toString()
            val isNewest = binding.toggleSort.checkedButtonId == R.id.btnSortNewest
            val isMandatory = binding.toggleSupportType.checkedButtonId == R.id.btnSupportMandatory
            
            viewModel.applyFilters(location, language, isNewest, isMandatory)
        }
    }

    private fun setupRecyclerView() {
        binding.rvTsks.adapter = tskAdapter
    }

    private fun setupTabs() {
        binding.toggleGroup.addOnButtonCheckedListener { _, checkedId, isChecked ->
            if (isChecked) {
                if (checkedId == R.id.btnTabSearch) {
                    binding.layoutSearch.visibility = View.VISIBLE
                    binding.layoutFilter.visibility = View.GONE
                } else {
                    binding.layoutSearch.visibility = View.GONE
                    binding.layoutFilter.visibility = View.VISIBLE
                }
            }
        }
    }

    private fun observeViewModel() {
        viewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
        }

        viewModel.tskData.observe(viewLifecycleOwner) { data ->
            if (data != null) {
                setupFilters(data.languages, data.regions.map { it.name })
                updateStats(data)
                updateRegionsTable(data.regions)
            }
        }

        viewModel.filteredTsks.observe(viewLifecycleOwner) { list ->
            tskAdapter.submitList(list)
        }
    }

    private fun setupFilters(languages: List<String>, locations: List<String>) {
        val locationList = mutableListOf("Semua Prefektur")
        locationList.addAll(locations)
        val locationAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, locationList)
        binding.spinnerLocation.setAdapter(locationAdapter)
        if (binding.spinnerLocation.text.isEmpty()) {
            binding.spinnerLocation.setText(locationList[0], false)
        }

        val languageList = mutableListOf("Semua Bahasa")
        languageList.addAll(languages)
        val languageAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, languageList)
        binding.spinnerLanguage.setAdapter(languageAdapter)
        if (binding.spinnerLanguage.text.isEmpty()) {
            binding.spinnerLanguage.setText(languageList[0], false)
        }
        
        if (binding.toggleSort.checkedButtonId == View.NO_ID) {
            binding.toggleSort.check(R.id.btnSortNewest)
        }
        if (binding.toggleSupportType.checkedButtonId == View.NO_ID) {
            binding.toggleSupportType.check(R.id.btnSupportMandatory)
        }
    }

    private fun updateStats(data: com.example.projekuas.data.model.TskDataResponse) {
        val numberFormat = NumberFormat.getNumberInstance(Locale.US)
        binding.tvTotalTsk.text = numberFormat.format(data.totalTsk)
        binding.tvAnalyzedAi.text = getString(R.string.analyzed_companies_format, data.analyzedAi)
        binding.tvDataCoverage.text = getString(R.string.coverage_format, data.dataCoverage)
    }

    private fun updateRegionsTable(regions: List<com.example.projekuas.data.model.RegionStats>) {
        val numberFormat = NumberFormat.getNumberInstance(Locale.US)
        binding.tableRegions.removeViews(1, binding.tableRegions.childCount - 1)
        regions.take(10).forEachIndexed { index, region ->
            val row = TableRow(requireContext())
            row.setPadding(0, 8, 0, 8)
            
            val tvName = TextView(requireContext()).apply { 
                text = getString(R.string.region_rank_format, index + 1, region.name)
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f)
            }
            val tvCount = TextView(requireContext()).apply { 
                text = numberFormat.format(region.count)
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f)
                textAlignment = View.TEXT_ALIGNMENT_CENTER
            }
            val tvAnalyzed = TextView(requireContext()).apply { 
                text = region.analyzed.toString()
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f)
                textAlignment = View.TEXT_ALIGNMENT_CENTER
            }

            row.addView(tvName)
            row.addView(tvCount)
            row.addView(tvAnalyzed)
            binding.tableRegions.addView(row)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
