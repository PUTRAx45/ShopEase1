package com.kampus.ecommerce.ui.product

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import com.kampus.ecommerce.R
import com.kampus.ecommerce.data.model.Product
import com.kampus.ecommerce.databinding.ActivityProductListBinding
import com.kampus.ecommerce.ui.cart.CartActivity
import com.kampus.ecommerce.ui.detail.DetailActivity

class ProductListActivity : AppCompatActivity(), ProductContract.View {

    private lateinit var binding: ActivityProductListBinding
    private lateinit var presenter: ProductPresenter
    private lateinit var adapter: ProductAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProductListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupRecyclerView()
        setupBottomNav()

        binding.btnCart.setOnClickListener {
            startActivity(Intent(this, CartActivity::class.java))
        }

        presenter = ProductPresenter(this)
        presenter.loadProducts()
    }

    private fun setupRecyclerView() {
        adapter = ProductAdapter { product ->
            val intent = Intent(this, DetailActivity::class.java).apply {
                putExtra(DetailActivity.EXTRA_PRODUCT_ID, product.id)
            }
            startActivity(intent)
        }
        binding.rvProducts.apply {
            layoutManager = GridLayoutManager(this@ProductListActivity, 2)
            adapter = this@ProductListActivity.adapter
            setHasFixedSize(true)
        }
    }

    private fun setupBottomNav() {
        val bubbles = listOf(
            binding.navBeranda to binding.bubbleBeranda,
            binding.navDeals to binding.bubbleDeals,
            binding.navVideo to binding.bubbleVideo,
            binding.navNotifikasi to binding.bubbleNotifikasi,
            binding.navSaya to binding.bubbleSaya
        )

        fun selectTab(selectedBubble: LinearLayout) {
            bubbles.forEach { (_, bubble) ->
                bubble.setBackgroundResource(
                    if (bubble == selectedBubble) R.drawable.bg_nav_bubble else 0
                )
            }
        }

        binding.navBeranda.setOnClickListener {
            selectTab(binding.bubbleBeranda)
            // sudah di halaman ini, tidak perlu pindah activity
        }

        binding.navNotifikasi.setOnClickListener {
            selectTab(binding.bubbleNotifikasi)
            // TODO: aktifkan setelah NotificationActivity dibuat
            // startActivity(Intent(this, NotificationActivity::class.java))
            Toast.makeText(this, "Notifikasi segera hadir", Toast.LENGTH_SHORT).show()
        }

        binding.navDeals.setOnClickListener {
            selectTab(binding.bubbleDeals)
            Toast.makeText(this, "Segera hadir", Toast.LENGTH_SHORT).show()
        }

        binding.navVideo.setOnClickListener {
            selectTab(binding.bubbleVideo)
            Toast.makeText(this, "Segera hadir", Toast.LENGTH_SHORT).show()
        }

        binding.navSaya.setOnClickListener {
            selectTab(binding.bubbleSaya)
            Toast.makeText(this, "Segera hadir", Toast.LENGTH_SHORT).show()
        }
    }

    override fun showLoading() {
        binding.progressBar.visibility = View.VISIBLE
        binding.layoutEmpty.visibility = View.GONE
    }

    override fun hideLoading() {
        binding.progressBar.visibility = View.GONE
    }

    override fun onProductsLoaded(products: List<Product>) {
        adapter.submitList(products)
        binding.layoutEmpty.visibility = if (products.isEmpty()) View.VISIBLE else View.GONE
    }

    override fun onError(message: String) {
        binding.progressBar.visibility = View.GONE
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    }

    override fun onDestroy() {
        super.onDestroy()
        presenter.onDestroy()
    }
}