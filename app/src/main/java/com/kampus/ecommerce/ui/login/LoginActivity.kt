package com.kampus.ecommerce.ui.login

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.animation.AnimationUtils
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.kampus.ecommerce.R
import com.kampus.ecommerce.data.api.RetrofitClient
import com.kampus.ecommerce.databinding.ActivityLoginBinding
import com.kampus.ecommerce.repository.ProductRepository
import com.kampus.ecommerce.repository.Result
import com.kampus.ecommerce.ui.product.ProductListActivity

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private lateinit var viewModel: LoginViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        if (RetrofitClient.isLoggedIn(this)) {
            navigateToProductList()
            return
        }

        setupViewModel()
        setupViews()
        setupObservers()
        startAnimations()
    }

    private fun setupViewModel() {
        val repository = ProductRepository(RetrofitClient.apiService)
        val factory = LoginViewModelFactory(repository)  // ← BENAR
        viewModel = ViewModelProvider(this, factory)[LoginViewModel::class.java]
    }

    private fun setupViews() {
        binding.btnLogin.setOnClickListener {
            val username = binding.etUsername.text.toString().trim()
            val password = binding.etPassword.text.toString().trim()

            if (username.isEmpty()) {
                binding.tilUsername.error = "Username tidak boleh kosong"
                return@setOnClickListener
            }
            if (password.isEmpty()) {
                binding.tilPassword.error = "Password tidak boleh kosong"
                return@setOnClickListener
            }

            binding.tilUsername.error = null
            binding.tilPassword.error = null
            viewModel.login(username, password)
        }

        binding.tvDemo.setOnClickListener {
            binding.etUsername.setText("emilys")
            binding.etPassword.setText("emilyspass")
        }
    }

    private fun setupObservers() {
        viewModel.loginResult.observe(this) { result ->
            when (result) {
                is Result.Loading -> {
                    binding.progressBar.visibility = View.VISIBLE
                    binding.btnLogin.isEnabled = false
                    binding.btnLogin.text = "Memuat..."
                }
                is Result.Success -> {
                    binding.progressBar.visibility = View.GONE
                    binding.btnLogin.isEnabled = true
                    binding.btnLogin.text = getString(R.string.btn_login)
                    RetrofitClient.saveToken(this, result.data.accessToken)
                    Toast.makeText(this, "Selamat datang, ${result.data.firstName}!", Toast.LENGTH_SHORT).show()
                    navigateToProductList()
                }
                is Result.Error -> {
                    binding.progressBar.visibility = View.GONE
                    binding.btnLogin.isEnabled = true
                    binding.btnLogin.text = getString(R.string.btn_login)
                    Toast.makeText(this, result.message, Toast.LENGTH_LONG).show()
                    val shake = AnimationUtils.loadAnimation(this, R.anim.shake)
                    binding.btnLogin.startAnimation(shake)
                }
            }
        }
    }

    private fun startAnimations() {
        binding.ivLogo.alpha = 0f
        binding.tvTitle.alpha = 0f
        binding.ivLogo.animate().alpha(1f).setDuration(600).start()
        binding.tvTitle.animate().alpha(1f).setDuration(800).setStartDelay(200).start()
    }

    private fun navigateToProductList() {
        startActivity(Intent(this, ProductListActivity::class.java))
        finish()
    }
}