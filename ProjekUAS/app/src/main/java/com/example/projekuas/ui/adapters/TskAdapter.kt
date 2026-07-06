package com.example.projekuas.ui.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.projekuas.data.model.TskItem
import com.example.projekuas.databinding.ItemFavoriteTskBinding

class TskAdapter : ListAdapter<TskItem, TskAdapter.TskViewHolder>(TskDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TskViewHolder {
        val binding = ItemFavoriteTskBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return TskViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TskViewHolder, position: Int) {
        holder.bind(getItem(position), position + 1)
    }

    class TskViewHolder(private val binding: ItemFavoriteTskBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: TskItem, rank: Int) {
            binding.tvRank.text = "#$rank"
            binding.tvName.text = item.name
            binding.tvAddress.text = item.address
            binding.tvLikes.text = (1000 - layoutPosition * 2).coerceAtLeast(0).toString()
        }
    }

    class TskDiffCallback : DiffUtil.ItemCallback<TskItem>() {
        override fun areItemsTheSame(oldItem: TskItem, newItem: TskItem): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: TskItem, newItem: TskItem): Boolean {
            return oldItem == newItem
        }
    }
}
