package com.kampus.ecommerce.ui.cart

import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.kampus.ecommerce.databinding.ActivityCartBinding

class CartActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCartBinding
    private val viewModel: CartViewModel by viewModels {
        CartViewModelFactory(application)
    }
    private lateinit var adapter: CartAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCartBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.toolbar.setNavigationOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        setupRecyclerView()
        observeViewModel()

        binding.btnCheckout.setOnClickListener {
            viewModel.clearCart()
        }
    }

    private fun setupRecyclerView() {
        adapter = CartAdapter(
            onIncreaseClick = { cartItem -> viewModel.increaseQuantity(cartItem) },
            onDecreaseClick = { cartItem -> viewModel.decreaseQuantity(cartItem) },
            onDeleteClick   = { cartItem -> viewModel.removeFromCart(cartItem) }
        )
        binding.rvCart.layoutManager = LinearLayoutManager(this)
        binding.rvCart.adapter = adapter
    }

    private fun observeViewModel() {
        viewModel.cartItems.observe(this) { items ->
            adapter.submitList(items)

            if (items.isNullOrEmpty()) {
                binding.layoutEmpty.visibility = View.VISIBLE
                binding.rvCart.visibility = View.GONE
                binding.btnCheckout.isEnabled = false
                binding.tvSubtotal.text = "Rp 0"
                binding.tvTotal.text = "Rp 0"
            } else {
                binding.layoutEmpty.visibility = View.GONE
                binding.rvCart.visibility = View.VISIBLE
                binding.btnCheckout.isEnabled = true

                val total = items.sumOf { it.price * it.quantity }
                val formatted = "Rp ${"%.2f".format(total)}"
                binding.tvSubtotal.text = formatted
                binding.tvTotal.text = formatted
            }
        }
    }
}