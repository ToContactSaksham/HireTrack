package com.hiretrack.app.ui

import android.content.Intent
import android.os.Bundle
import androidx.core.os.bundleOf
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.navigateUp
import androidx.navigation.ui.setupActionBarWithNavController
import androidx.navigation.ui.setupWithNavController
import com.hiretrack.app.HireTrackApp
import com.hiretrack.app.R
import com.hiretrack.app.ui.auth.AuthActivity
import com.hiretrack.app.databinding.ActivityMainBinding
import com.hiretrack.app.ui.detail.DetailViewModel
import com.hiretrack.app.ui.edit.EditApplicationActivity

class MainActivity : AppCompatActivity() {
    private lateinit var navController: NavController
    private val appBarConfig = AppBarConfiguration(
        setOf(R.id.dashboardFragment, R.id.applicationsFragment, R.id.jobsFragment, R.id.prepFragment, R.id.profileFragment)
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        if ((application as HireTrackApp).auth.session.value == null) {
            startActivity(Intent(this, AuthActivity::class.java))
            finish()
            return
        }
        val binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.root.applySystemBarPadding()
        setSupportActionBar(binding.toolbar)

        val host = supportFragmentManager.findFragmentById(R.id.navHost) as NavHostFragment
        navController = host.navController
        setupActionBarWithNavController(navController, appBarConfig)
        binding.bottomNav.setupWithNavController(navController)
        if (savedInstanceState == null) {
            openFromNotification(intent)
            openFromShortcut(intent)
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        if (isFinishing) return
        openFromNotification(intent)
        openFromShortcut(intent)
    }

    private fun openFromShortcut(intent: Intent) {
        if (intent.action == ACTION_ADD) {
            startActivity(Intent(this, EditApplicationActivity::class.java))
        }
    }

    private fun openFromNotification(intent: Intent) {
        val id = intent.getLongExtra(EXTRA_OPEN_ID, 0L)
        if (id != 0L) {
            navController.navigate(R.id.action_global_detail, bundleOf(DetailViewModel.ARG_ID to id))
        }
    }

    override fun onSupportNavigateUp(): Boolean =
        navController.navigateUp(appBarConfig) || super.onSupportNavigateUp()

    companion object {
        private const val ACTION_ADD = "com.hiretrack.app.action.ADD"
        const val EXTRA_OPEN_ID = "com.hiretrack.app.extra.OPEN_ID"
    }
}
