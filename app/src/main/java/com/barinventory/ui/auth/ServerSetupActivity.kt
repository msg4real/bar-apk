package com.barinventory.ui.auth

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.barinventory.data.repository.BarRepository
import com.barinventory.data.repository.Result
import com.barinventory.databinding.ActivityServerSetupBinding
import com.barinventory.utils.SessionManager
import kotlinx.coroutines.launch

class ServerSetupActivity : AppCompatActivity() {

    private lateinit var binding: ActivityServerSetupBinding
    private lateinit var session: SessionManager
    private lateinit var repo: BarRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityServerSetupBinding.inflate(layoutInflater)
        setContentView(binding.root)
        session = SessionManager.getInstance(this)
        repo    = BarRepository(this)

        binding.etServerUrl.setText(session.serverUrl)

        binding.btnConnect.setOnClickListener {
            val url = binding.etServerUrl.text.toString().trim()
            if (url.isEmpty()) {
                binding.tilServerUrl.error = "Enter server URL"
                return@setOnClickListener
            }
            session.serverUrl = url
            checkServer()
        }
    }

    private fun checkServer() {
        binding.progressBar.visibility = View.VISIBLE
        binding.btnConnect.isEnabled   = false
        binding.tvStatus.text          = "Connecting…"

        lifecycleScope.launch {
            when (val result = repo.checkHealth()) {
                is Result.Success -> {
                    val health = result.data
                    session.appName       = health.appName
                    session.requireLogin  = health.requireLogin
                    session.guestRole     = health.guestRole

                    binding.progressBar.visibility = View.GONE

                    if (!health.requireLogin) {
                        // Set guest role and go straight to main
                        session.userRole = health.guestRole
                        session.username = "Guest"
                        startMain()
                    } else {
                        startActivity(Intent(this@ServerSetupActivity, LoginActivity::class.java))
                        finish()
                    }
                }
                is Result.Error -> {
                    binding.progressBar.visibility = View.GONE
                    binding.btnConnect.isEnabled   = true
                    binding.tvStatus.text          = "❌ ${result.message}"
                }
            }
        }
    }

    private fun startMain() {
        startActivity(Intent(this, com.barinventory.ui.MainActivity::class.java))
        finishAffinity()
    }
}
