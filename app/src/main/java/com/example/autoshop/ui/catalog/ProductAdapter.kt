package com.example.autoshop.ui.catalog

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.example.autoshop.R
import com.example.autoshop.data.api.dto.ProductDto
import com.example.autoshop.databinding.ItemProductBinding
import com.example.autoshop.utils.toPriceString

class ProductAdapter(
    private val onItemClick: (ProductDto) -> Unit
) : ListAdapter<ProductDto, ProductAdapter.ViewHolder>(DiffCallback()) {

    inner class ViewHolder(private val binding: ItemProductBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(item: ProductDto) {
            binding.tvProductName.text = item.name
            binding.tvProductPrice.text = item.price.toPriceString()
            binding.tvProductBrand.text = item.brand ?: ""
            binding.ivProductImage.load(item.imageUrl) {
                placeholder(R.drawable.ic_product_placeholder)
                error(R.drawable.ic_product_placeholder)
            }
            binding.root.setOnClickListener { onItemClick(item) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemProductBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class DiffCallback : DiffUtil.ItemCallback<ProductDto>() {
        override fun areItemsTheSame(oldItem: ProductDto, newItem: ProductDto) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: ProductDto, newItem: ProductDto) = oldItem == newItem
    }
}
