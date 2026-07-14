package com.kampus.ecommerce.ui.cart

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.kampus.ecommerce.data.local.CartEntity
import com.kampus.ecommerce.databinding.ItemCartBinding

class CartAdapter(
    private val onIncreaseClick: (CartEntity) -> Unit,
    private val onDecreaseClick: (CartEntity) -> Unit,
    private val onDeleteClick:   (CartEntity) -> Unit
) : ListAdapter<CartEntity, CartAdapter.CartViewHolder>(DIFF_CALLBACK) {

    inner class CartViewHolder(
        private val binding: ItemCartBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: CartEntity) {
            binding.tvCartProductName.text  = item.productName
            binding.tvCartProductPrice.text = "$${"%.2f".format(item.price)}"
            binding.tvQuantity.text         = item.quantity.toString()

            Glide.with(binding.ivCartProduct.context)
                .load(item.productImage)
                .placeholder(android.R.drawable.ic_menu_gallery)
                .error(android.R.drawable.ic_menu_gallery)
                .into(binding.ivCartProduct)

            binding.btnIncrease.setOnClickListener { onIncreaseClick(item) }
            binding.btnDecrease.setOnClickListener { onDecreaseClick(item) }
            binding.btnDelete.setOnClickListener   { onDeleteClick(item) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CartViewHolder {
        val binding = ItemCartBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return CartViewHolder(binding)
    }

    override fun onBindViewHolder(holder: CartViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    companion object {
        private val DIFF_CALLBACK = object : DiffUtil.ItemCallback<CartEntity>() {
            override fun areItemsTheSame(oldItem: CartEntity, newItem: CartEntity) =
                oldItem.productId == newItem.productId
            override fun areContentsTheSame(oldItem: CartEntity, newItem: CartEntity) =
                oldItem == newItem
        }
    }
}