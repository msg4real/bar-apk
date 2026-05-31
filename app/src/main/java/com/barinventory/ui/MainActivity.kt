package com.barinventory.ui

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.setupActionBarWithNavController
import androidx.navigation.ui.setupWithNavController
import com.barinventory.R
import com.barinventory.databinding.ActivityMainBinding
import com.barinventory.ui.auth.ServerSetupActivity
import com.barinventory.utils.SessionManager

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var session: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        session = SessionManager.getInstance(this)

        // If no server configured, go to setup
        if (session.serverUrl.isEmpty()) {
            startActivity(Intent(this, ServerSetupActivity::class.java))
            finish()
            return
        }

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setSupportActionBar(binding.toolbar)

        val navHost = supportFragmentManager.findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        val navController = navHost.navController

        // Hide admin tab if not admin
        val bottomNav = binding.bottomNav
        bottomNav.menu.findItem(R.id.nav_admin)?.isVisible = session.isAdmin
        bottomNav.menu.findItem(R.id.nav_scan)?.isVisible  = session.canEdit

        val topDests = mutableSetOf(R.id.nav_bottles, R.id.nav_recipes)
        if (session.isAdmin)  topDests.add(R.id.nav_admin)
        if (session.canEdit)  topDests.add(R.id.nav_scan)

        val appBarConfig = AppBarConfiguration(topDests)
        setupActionBarWithNavController(navController, appBarConfig)
        bottomNav.setupWithNavController(navController)

        // Update title from session
        supportActionBar?.title = session.appName
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.main_menu, menu)
        menu.findItem(R.id.action_logout)?.isVisible = session.isLoggedIn
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_logout -> {
                session.clearSession()
                startActivity(Intent(this, ServerSetupActivity::class.java))
                finishAffinity()
                true
            }
            R.id.action_settings -> {
                startActivity(Intent(this, ServerSetupActivity::class.java))
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        val navHost = supportFragmentManager.findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        return navHost.navController.navigateUp() || super.onSupportNavigateUp()
    }
}
