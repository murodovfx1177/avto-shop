package com.example.autoshop.ui.home

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.example.autoshop.R
import com.example.autoshop.data.api.dto.CategoryDto
import com.example.autoshop.databinding.ItemCategoryBinding

class CategoryAdapter(
    private val onItemClick: (CategoryDto) -> Unit
) : ListAdapter<CategoryDto, CategoryAdapter.ViewHolder>(DiffCallback()) {

    inner class ViewHolder(private val binding: ItemCategoryBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(item: CategoryDto) {
            binding.tvCategoryName.text = item.name
            binding.ivCategoryIcon.load(item.iconUrl) {
                placeholder(R.drawable.ic_category)
                error(R.drawable.ic_category)
            }
            binding.root.setOnClickListener { onItemClick(item) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemCategoryBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class DiffCallback : DiffUtil.ItemCallback<CategoryDto>() {
        override fun areItemsTheSame(oldItem: CategoryDto, newItem: CategoryDto) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: CategoryDto, newItem: CategoryDto) = oldItem == newItem
    }
}
