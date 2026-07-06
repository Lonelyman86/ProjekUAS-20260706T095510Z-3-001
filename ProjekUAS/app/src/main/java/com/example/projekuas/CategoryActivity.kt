package com.example.projekuas

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.example.projekuas.databinding.ActivityCategoryBinding
import com.example.projekuas.viewmodel.VocabularyViewModel
import com.google.android.material.card.MaterialCardView

class CategoryActivity : AppCompatActivity() {
    private lateinit var binding: ActivityCategoryBinding
    private val viewModel: VocabularyViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCategoryBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Pilih Kategori"
        binding.toolbar.setNavigationOnClickListener { finish() }

        setupObservers()
        checkLockStatus()
    }

    override fun onResume() {
        super.onResume()
        checkLockStatus()
    }

    private fun setupObservers() {
        viewModel.allVocabulary.observe(this) { list ->
            // Update Basic
            val basicList = list.filter { it.category == "Umum" }
            val basicMemorized = basicList.count { it.is_memorized == 1 }
            binding.tvProgressBasic.text = "$basicMemorized/${basicList.size}"

            // Update Food
            val foodList = list.filter { it.category == "Pengolahan Makanan" }
            val foodMemorized = foodList.count { it.is_memorized == 1 }
            binding.tvProgressFood.text = "$foodMemorized/${foodList.size}"

            // Update Resto
            val restoList = list.filter { it.category == "Restoran" }
            val restoMemorized = restoList.count { it.is_memorized == 1 }
            binding.tvProgressResto.text = "$restoMemorized/${restoList.size}"
        }
    }

    private fun checkLockStatus() {
        val sharedPref = getSharedPreferences("DokugakuPrefs", Context.MODE_PRIVATE)
        val basicPassed = sharedPref.getBoolean("passed_Umum", false)

        // Basic is always unlocked
        binding.cvBasic.setOnClickListener {
            openNotebook("Umum")
        }

        // Both Food and Restaurant only require Basic Japanese to be passed
        if (basicPassed) {
            unlockCategory(binding.cvFood, binding.tvTitleFood, binding.tvStatusFood, binding.ivLockFood, binding.layoutProgressFood, "Pengolahan Makanan")
            unlockCategory(binding.cvRestaurant, binding.tvTitleResto, binding.tvStatusResto, binding.ivLockResto, binding.layoutProgressResto, "Restoran")
        } else {
            lockCategory(binding.cvFood, binding.ivLockFood, binding.layoutProgressFood)
            lockCategory(binding.cvRestaurant, binding.ivLockResto, binding.layoutProgressResto)
        }
    }

    private fun unlockCategory(card: MaterialCardView, title: TextView, status: TextView, icon: ImageView, progressLayout: LinearLayout, category: String) {
        card.setCardBackgroundColor(Color.parseColor("#F5F5DC")) // Soft Beige
        card.strokeColor = Color.parseColor("#FFBF00") // Golden Amber
        card.isEnabled = true
        card.alpha = 1.0f
        
        title.setTextColor(Color.parseColor("#954535")) // Chestnut Brown
        status.text = "Terbuka"
        status.setTextColor(Color.parseColor("#757575"))
        
        icon.visibility = View.GONE
        progressLayout.visibility = View.VISIBLE
        
        card.setOnClickListener {
            openNotebook(category)
        }
    }

    private fun lockCategory(card: MaterialCardView, icon: ImageView, progressLayout: LinearLayout) {
        card.setCardBackgroundColor(Color.parseColor("#F5F5F5"))
        card.isEnabled = true
        card.alpha = 0.6f
        
        icon.visibility = View.VISIBLE
        progressLayout.visibility = View.GONE

        card.setOnClickListener {
            android.widget.Toast.makeText(this, "Selesaikan ujian kategori sebelumnya untuk membuka!", android.widget.Toast.LENGTH_SHORT).show()
        }
    }

    private fun openNotebook(category: String) {
        val intent = Intent(this, NotebookActivity::class.java)
        intent.putExtra("CATEGORY_FILTER", category)
        startActivity(intent)
    }
}
