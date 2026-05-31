package com.barinventory.ui.auth

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.barinventory.data.repository.BarRepository
import com.barinventory.data.repository.Result
import com.barinventory.databinding.ActivityLoginBinding
import com.barinventory.utils.SessionManager
import kotlinx.coroutines.launch

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private lateinit var session: SessionManager
    private lateinit var repo: BarRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)
        session = SessionManager.getInstance(this)
        repo    = BarRepository(this)

        binding.tvServerUrl.text = session.serverUrl
        binding.tvAppName.text   = session.appName

        binding.btnLogin.setOnClickListener { doLogin() }

        binding.tvChangeServer.setOnClickListener {
            session.clearAll()
            startActivity(Intent(this, ServerSetupActivity::class.java))
            finish()
        }

        // Skip login button shown when server has login disabled but we arrived here anyway
        if (!session.requireLogin) {
            binding.btnSkipLogin.visibility = View.VISIBLE
            binding.btnSkipLogin.setOnClickListener {
                session.userRole = session.guestRole
                session.username = "Guest"
                startMain()
            }
        }
    }

    private fun doLogin() {
        val username = binding.etUsername.text.toString().trim()
        val password = binding.etPassword.text.toString()

        if (username.isEmpty()) { binding.tilUsername.error = "Required"; return }
        if (password.isEmpty()) { binding.tilPassword.error = "Required"; return }

        binding.progressBar.visibility = View.VISIBLE
        binding.btnLogin.isEnabled     = false
        binding.tvError.visibility     = View.GONE

        lifecycleScope.launch {
            when (val result = repo.login(username, password)) {
                is Result.Success -> {
                    val resp = result.data
                    if (resp.ok) {
                        startMain()
                    } else {
                        showError(resp.error.ifEmpty { "Invalid credentials" })
                    }
                }
                is Result.Error -> showError(result.message)
            }
        }
    }

    private fun showError(msg: String) {
        binding.progressBar.visibility = View.GONE
        binding.btnLogin.isEnabled     = true
        binding.tvError.text           = msg
        binding.tvError.visibility     = View.VISIBLE
    }

    private fun startMain() {
        startActivity(Intent(this, com.barinventory.ui.MainActivity::class.java))
        finishAffinity()
    }
}
