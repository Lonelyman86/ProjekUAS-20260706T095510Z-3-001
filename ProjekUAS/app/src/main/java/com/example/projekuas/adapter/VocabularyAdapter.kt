package com.example.projekuas.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.projekuas.data.local.Vocabulary
import com.example.projekuas.databinding.ItemVocabularyBinding

class VocabularyAdapter(
    private val onEditClick: (Vocabulary) -> Unit,
    private val onDeleteClick: (Vocabulary) -> Unit,
    private val onMemorizedChange: (Vocabulary, Boolean) -> Unit
) : ListAdapter<Vocabulary, VocabularyAdapter.VocabularyViewHolder>(DiffCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VocabularyViewHolder {
        val binding = ItemVocabularyBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VocabularyViewHolder(binding)
    }

    override fun onBindViewHolder(holder: VocabularyViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class VocabularyViewHolder(private val binding: ItemVocabularyBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(vocabulary: Vocabulary) {
            binding.apply {
                tvKanji.text = vocabulary.kanji_word
                tvRomaji.text = "(${vocabulary.romaji_word})"
                tvMeaning.text = vocabulary.meaning
                tvCategory.text = vocabulary.category
                cbMemorized.isChecked = vocabulary.is_memorized == 1
                
                btnEdit.setOnClickListener { onEditClick(vocabulary) }
                btnDelete.setOnClickListener { onDeleteClick(vocabulary) }
                cbMemorized.setOnCheckedChangeListener { _, isChecked ->
                    onMemorizedChange(vocabulary, isChecked)
                }
            }
        }
    }

    companion object DiffCallback : DiffUtil.ItemCallback<Vocabulary>() {
        override fun areItemsTheSame(oldItem: Vocabulary, newItem: Vocabulary): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Vocabulary, newItem: Vocabulary): Boolean {
            return oldItem == newItem
        }
    }
}
