package com.example.projekuas

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.projekuas.adapter.VocabularyAdapter
import com.example.projekuas.databinding.ActivityNotebookBinding
import com.example.projekuas.viewmodel.VocabularyViewModel

class NotebookActivity : AppCompatActivity() {

    private lateinit var binding: ActivityNotebookBinding
    private val viewModel: VocabularyViewModel by viewModels()
    private lateinit var adapter: VocabularyAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityNotebookBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val categoryFilter = intent.getStringExtra("CATEGORY_FILTER") ?: "Umum"
        
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Catatan: $categoryFilter"
        binding.toolbar.setNavigationOnClickListener { finish() }

        setupRecyclerView()

        viewModel.allVocabulary.observe(this) { list ->
            val filteredList = if (categoryFilter == "Umum") {
                list.filter { it.category == "Umum" }
            } else {
                list.filter { it.category == categoryFilter }
            }
            adapter.submitList(filteredList)
        }

        binding.fabAdd.setOnClickListener {
            val intent = Intent(this, AddEditNotebookActivity::class.java)
            intent.putExtra("EXTRA_CATEGORY", categoryFilter)
            startActivity(intent)
        }

        binding.etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                viewModel.searchVocabulary(s.toString()).observe(this@NotebookActivity) { list ->
                    adapter.submitList(list)
                }
            }
            override fun afterTextChanged(s: Editable?) {}
        })
    }

    private fun setupRecyclerView() {
        adapter = VocabularyAdapter(
            onEditClick = { vocabulary ->
                val intent = Intent(this, AddEditNotebookActivity::class.java).apply {
                    putExtra("EXTRA_ID", vocabulary.id)
                    putExtra("EXTRA_KANJI", vocabulary.kanji_word)
                    putExtra("EXTRA_ROMAJI", vocabulary.romaji_word)
                    putExtra("EXTRA_MEANING", vocabulary.meaning)
                    putExtra("EXTRA_CATEGORY", vocabulary.category)
                }
                startActivity(intent)
            },
            onDeleteClick = { vocabulary ->
                AlertDialog.Builder(this)
                    .setTitle(getString(R.string.delete_title))
                    .setMessage(getString(R.string.delete_confirm, vocabulary.kanji_word))
                    .setPositiveButton(getString(R.string.delete_action)) { _, _ ->
                        viewModel.delete(vocabulary)
                    }
                    .setNegativeButton(getString(R.string.cancel_action), null)
                    .show()
            },
            onMemorizedChange = { vocabulary, isChecked ->
                val updatedVocab = vocabulary.copy(is_memorized = if (isChecked) 1 else 0)
                viewModel.update(updatedVocab)
            }
        )
        binding.rvVocabulary.layoutManager = LinearLayoutManager(this)
        binding.rvVocabulary.adapter = adapter
    }
}
