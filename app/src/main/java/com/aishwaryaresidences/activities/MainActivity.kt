package com.aishwaryaresidences.activities

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.NavigationUI
import com.aishwaryaresidences.R
import com.aishwaryaresidences.databinding.ActivityMainBinding
import com.aishwaryaresidences.network.AuthManager

/**
 * MainActivity - Primary container for all fragments.
 *
 * MAD Unit 2: Receives data from LoginActivity/RegisterActivity via Intent extras.
 * MAD Unit 4: Hosts NavHostFragment with Navigation Component,
 *             Options Menu (Logout, SDG Info).
 */
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var authManager: AuthManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        // Handle Edge-to-Edge display insets
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.updatePadding(top = systemBars.top, bottom = systemBars.bottom)
            insets
        }

        authManager = AuthManager(this)

        // Set up Toolbar as ActionBar for Options Menu (Unit 4)
        setSupportActionBar(binding.toolbar)

        // Unit 2: Receiving data passed from LoginActivity
        val userName = intent.getStringExtra("user_name") ?: "Resident"
        val userEmail = intent.getStringExtra("user_email") ?: ""

        // Update toolbar title with user context
        supportActionBar?.title = getString(R.string.app_name)

        setupNavigation()
    }

    /**
     * Unit 4: Navigation Component setup.
     * Links BottomNavigationView with NavController from NavHostFragment.
     */
    private fun setupNavigation() {
        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        val navController = navHostFragment.navController

        // Connect BottomNavigationView with NavController
        NavigationUI.setupWithNavController(binding.bottomNav, navController)

        // Update toolbar title based on current destination
        navController.addOnDestinationChangedListener { _, destination, _ ->
            supportActionBar?.title = destination.label
        }
    }

    // ══════════════════════════════════════════════════════════════════
    // Unit 4: Options Menu
    // ══════════════════════════════════════════════════════════════════

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.menu_options, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.menu_sdg_info -> {
                // Navigate to SDG Info Fragment
                val navHostFragment = supportFragmentManager
                    .findFragmentById(R.id.nav_host_fragment) as NavHostFragment
                navHostFragment.navController.navigate(R.id.sdgInfoFragment)
                true
            }
            R.id.menu_logout -> {
                // Clear session and navigate to Login
                authManager.clearSession()
                Toast.makeText(this, "Logged out successfully", Toast.LENGTH_SHORT).show()

                // Unit 2: Explicit Intent to LoginActivity
                val intent = Intent(this, LoginActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
                finish()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
}
