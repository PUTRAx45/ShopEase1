package com.kampus.ecommerce.ui.login

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.animation.AnimationUtils
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.facebook.CallbackManager
import com.facebook.FacebookCallback
import com.facebook.FacebookException
import com.facebook.login.LoginManager
import com.facebook.login.LoginResult
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.kampus.ecommerce.R
import com.kampus.ecommerce.data.api.RetrofitClient
import com.kampus.ecommerce.databinding.ActivityLoginBinding
import com.kampus.ecommerce.repository.ProductRepository
import com.kampus.ecommerce.repository.Result
import com.kampus.ecommerce.ui.product.ProductListActivity

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private lateinit var viewModel: LoginViewModel

    // --- Google ---
    private lateinit var googleSignInClient: GoogleSignInClient
    private val googleLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
        try {
            val account = task.getResult(ApiException::class.java)
            onThirdPartyLoginSuccess("Google", account.displayName ?: "Pengguna Google")
        } catch (e: ApiException) {
            Toast.makeText(this, "Login Google gagal: ${e.statusCode}", Toast.LENGTH_SHORT).show()
        }
    }

    // --- Facebook ---
    private lateinit var facebookCallbackManager: CallbackManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        if (RetrofitClient.isLoggedIn(this)) {
            navigateToProductList()
            return
        }

        setupViewModel()
        setupGoogleSignIn()
        setupFacebookLogin()
        setupViews()
        setupObservers()
        startAnimations()
    }

    private fun setupViewModel() {
        val repository = ProductRepository(RetrofitClient.apiService)
        val factory = LoginViewModelFactory(repository)
        viewModel = ViewModelProvider(this, factory)[LoginViewModel::class.java]
    }

    private fun setupGoogleSignIn() {
        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken(getString(R.string.default_web_client_id))
            .requestEmail()
            .build()
        googleSignInClient = GoogleSignIn.getClient(this, gso)
    }

    private fun setupFacebookLogin() {
        facebookCallbackManager = CallbackManager.Factory.create()
        LoginManager.getInstance().registerCallback(
            facebookCallbackManager,
            object : FacebookCallback<LoginResult> {
                override fun onSuccess(result: LoginResult) {
                    val name = result.accessToken.userId
                    onThirdPartyLoginSuccess("Facebook", "Pengguna Facebook")
                }
                override fun onCancel() {
                    Toast.makeText(this@LoginActivity, "Login Facebook dibatalkan", Toast.LENGTH_SHORT).show()
                }
                override fun onError(error: FacebookException) {
                    Toast.makeText(this@LoginActivity, "Login Facebook gagal: ${error.message}", Toast.LENGTH_SHORT).show()
                }
            }
        )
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

        binding.btnGoogleLogin.setOnClickListener {
            googleLauncher.launch(googleSignInClient.signInIntent)
        }

        binding.btnFacebookLogin.setOnClickListener {
            LoginManager.getInstance().logInWithReadPermissions(
                this, listOf("email", "public_profile")
            )
        }
    }

    /**
     * DummyJSON tidak punya endpoint verifikasi token Google/Facebook,
     * jadi setelah dapat identitas dari provider, kita tetap login ke
     * DummyJSON pakai akun demo supaya alur (token, produk, cart) tetap jalan.
     */
    private fun onThirdPartyLoginSuccess(provider: String, displayName: String) {
        Toast.makeText(this, "Berhasil masuk dengan $provider sebagai $displayName", Toast.LENGTH_SHORT).show()
        viewModel.login("emilys", "emilyspass")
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

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        facebookCallbackManager.onActivityResult(requestCode, resultCode, data)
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