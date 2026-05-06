package com.example.autoshop.ui.cart

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.example.autoshop.R
import com.example.autoshop.data.db.entity.CartItemEntity
import com.example.autoshop.databinding.ItemCartBinding
import com.example.autoshop.utils.toPriceString

class CartAdapter(
    private val onIncrease: (CartItemEntity) -> Unit,
    private val onDecrease: (CartItemEntity) -> Unit,
    private val onRemove: (CartItemEntity) -> Unit
) : ListAdapter<CartItemEntity, CartAdapter.ViewHolder>(DiffCallback()) {

    inner class ViewHolder(private val binding: ItemCartBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(item: CartItemEntity) {
            binding.tvProductName.text = item.productName
            binding.tvProductPrice.text = item.price.toPriceString()
            binding.tvQuantity.text = item.quantity.toString()
            binding.tvSubtotal.text = (item.price * item.quantity).toPriceString()
            binding.ivProductImage.load(item.imageUrl) {
                placeholder(R.drawable.ic_product_placeholder)
            }
            binding.btnIncrease.setOnClickListener { onIncrease(item) }
            binding.btnDecrease.setOnClickListener { onDecrease(item) }
            binding.btnRemove.setOnClickListener { onRemove(item) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemCartBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class DiffCallback : DiffUtil.ItemCallback<CartItemEntity>() {
        override fun areItemsTheSame(oldItem: CartItemEntity, newItem: CartItemEntity) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: CartItemEntity, newItem: CartItemEntity) = oldItem == newItem
    }
}
