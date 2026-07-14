package com.kampus.ecommerce.ui.detail

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.kampus.ecommerce.databinding.ActivityDetailBinding
import com.kampus.ecommerce.ui.cart.CartActivity

class DetailActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_PRODUCT_ID = "extra_product_id"
    }

    private lateinit var binding: ActivityDetailBinding
    private val viewModel: DetailViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.toolbar.setNavigationOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        binding.btnCart.setOnClickListener {
            startActivity(Intent(this, CartActivity::class.java))
        }

        val productId = intent.getIntExtra(EXTRA_PRODUCT_ID, -1)
        if (productId == -1) {
            Toast.makeText(this, "Produk tidak ditemukan.", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        observeViewModel()
        viewModel.loadProduct(productId)
    }

    private fun observeViewModel() {
        viewModel.isLoading.observe(this) { isLoading ->
            binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
        }

        viewModel.product.observe(this) { product ->
            product?.let {
                binding.tvDetailTitle.text = it.title
                binding.tvDetailDescription.text = it.description
                binding.tvDetailPrice.text = it.getFormattedPrice()
                binding.tvDetailCategory.text = it.category
                binding.tvDetailRating.text = "★ ${it.rating}"
                binding.tvDetailStock.text = "Stok: ${it.stock}"

                if (it.hasDiscount()) {
                    binding.tvOriginalPrice.visibility = View.VISIBLE
                    binding.tvOriginalPrice.text = it.getFormattedOriginalPrice()
                    binding.tvOriginalPrice.paintFlags =
                        binding.tvOriginalPrice.paintFlags or android.graphics.Paint.STRIKE_THRU_TEXT_FLAG
                } else {
                    binding.tvOriginalPrice.visibility = View.GONE
                }

                Glide.with(this)
                    .load(it.thumbnail)
                    .placeholder(android.R.drawable.ic_menu_gallery)
                    .into(binding.ivDetailImage)

                binding.btnAddToCart.setOnClickListener { _ ->
                    viewModel.addToCart(it)
                }

                binding.btnBuyNow.setOnClickListener { _ ->
                    viewModel.addToCart(it)
                    startActivity(Intent(this, CartActivity::class.java))
                }
            }
        }

        viewModel.errorMessage.observe(this) { message ->
            message?.let {
                Toast.makeText(this, it, Toast.LENGTH_LONG).show()
            }
        }

        viewModel.addToCartResult.observe(this) { success ->
            if (success) {
                Toast.makeText(this, "Produk berhasil ditambahkan ke keranjang!", Toast.LENGTH_SHORT).show()
            }
        }
    }
}