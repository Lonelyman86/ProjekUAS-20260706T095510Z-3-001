package com.example.projekuas.ui.fragments

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.projekuas.QuizActivity
import com.example.projekuas.R
import com.example.projekuas.databinding.FragmentCbtExamBinding

class CbtExamFragment : Fragment() {
    private var _binding: FragmentCbtExamBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentCbtExamBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        checkLockStatus()

        binding.btnStartQuiz.setOnClickListener {
            val selectedCategory = when (binding.rgQuizCategory.checkedRadioButtonId) {
                R.id.rbFood -> "Pengolahan Makanan"
                R.id.rbRestaurant -> "Restoran"
                else -> "Umum"
            }
            
            val intent = Intent(requireContext(), QuizActivity::class.java)
            intent.putExtra("QUIZ_CATEGORY", selectedCategory)
            startActivity(intent)
        }
    }

    private fun checkLockStatus() {
        val sharedPref = requireContext().getSharedPreferences("DokugakuPrefs", android.content.Context.MODE_PRIVATE)
        val basicPassed = sharedPref.getBoolean("passed_Umum", false)

        // Basic is always unlocked
        binding.rbBasic.isEnabled = true

        // Food Processing and Restaurant both only require Basic to be passed
        if (basicPassed) {
            binding.rbFood.isEnabled = true
            binding.rbFood.text = "Pengolahan Makanan"
            
            binding.rbRestaurant.isEnabled = true
            binding.rbRestaurant.text = "Restoran"
        } else {
            binding.rbFood.isEnabled = false
            binding.rbFood.text = "Pengolahan Makanan (Terkunci)"
            
            binding.rbRestaurant.isEnabled = false
            binding.rbRestaurant.text = "Restoran (Terkunci)"
        }
        
        // Ensure valid selection if current is disabled
        if ((binding.rgQuizCategory.checkedRadioButtonId == R.id.rbFood || 
             binding.rgQuizCategory.checkedRadioButtonId == R.id.rbRestaurant) && !basicPassed) {
            binding.rbBasic.isChecked = true
        }
    }

    override fun onResume() {
        super.onResume()
        checkLockStatus()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
