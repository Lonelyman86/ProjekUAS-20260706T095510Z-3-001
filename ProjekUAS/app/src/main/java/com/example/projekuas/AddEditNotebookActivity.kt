package com.example.projekuas

import android.os.Bundle
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.example.projekuas.data.local.Vocabulary
import com.example.projekuas.databinding.ActivityAddEditNotebookBinding
import com.example.projekuas.viewmodel.VocabularyViewModel

class AddEditNotebookActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddEditNotebookBinding
    private val viewModel: VocabularyViewModel by viewModels()
    private var vocabularyId: Int = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddEditNotebookBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener { finish() }

        if (intent.hasExtra("EXTRA_ID")) {
            vocabularyId = intent.getIntExtra("EXTRA_ID", 0)
            binding.etKanji.setText(intent.getStringExtra("EXTRA_KANJI"))
            binding.etRomaji.setText(intent.getStringExtra("EXTRA_ROMAJI"))
            binding.etMeaning.setText(intent.getStringExtra("EXTRA_MEANING"))
            val category = intent.getStringExtra("EXTRA_CATEGORY")
            if (category == getString(R.string.category_restaurant)) {
                binding.rbRestaurant.isChecked = true
            } else {
                binding.rbFood.isChecked = true
            }
            binding.tvTitle.text = getString(R.string.edit_vocab)
            binding.btnSave.text = getString(R.string.update_vocab)
        }

        binding.btnSave.setOnClickListener {
            saveVocabulary()
        }
    }

    private fun saveVocabulary() {
        val kanji = binding.etKanji.text.toString().trim()
        val romaji = binding.etRomaji.text.toString().trim()
        val meaning = binding.etMeaning.text.toString().trim()
        val category = if (binding.rbRestaurant.isChecked) {
            getString(R.string.category_restaurant)
        } else {
            getString(R.string.category_food)
        }

        if (kanji.isEmpty() || romaji.isEmpty() || meaning.isEmpty()) {
            Toast.makeText(this, getString(R.string.empty_fields), Toast.LENGTH_SHORT).show()
            return
        }

        val vocabulary = Vocabulary(
            id = vocabularyId,
            kanji_word = kanji,
            romaji_word = romaji,
            meaning = meaning,
            category = category
        )

        if (vocabularyId == 0) {
            viewModel.insert(vocabulary)
            Toast.makeText(this, getString(R.string.success_added), Toast.LENGTH_SHORT).show()
        } else {
            viewModel.update(vocabulary)
            Toast.makeText(this, getString(R.string.success_updated), Toast.LENGTH_SHORT).show()
        }
        finish()
    }
}
