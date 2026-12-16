package com.example.dogapp

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updateLayoutParams
import androidx.core.view.updatePadding
import androidx.navigation.fragment.NavHostFragment
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    @Suppress("DEPRECATION")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        window.statusBarColor = ContextCompat.getColor(this, R.color.dog_dark_gray)
        WindowCompat.getInsetsController(window, window.decorView).isAppearanceLightStatusBars = false

        val statusBarBackground = findViewById<android.view.View>(R.id.statusBarBackground)

        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        navHostFragment.navController.addOnDestinationChangedListener { _, destination, _ ->
            val statusBarColorRes = if (destination.id == R.id.splashFragment) {
                R.color.dog_splash_dark_blue
            } else {
                R.color.dog_dark_gray
            }
            val statusBarColor = ContextCompat.getColor(this, statusBarColorRes)
            window.statusBarColor = statusBarColor
            statusBarBackground.setBackgroundColor(statusBarColor)
        }

        val navHost = findViewById<android.view.View>(R.id.nav_host_fragment)
        ViewCompat.setOnApplyWindowInsetsListener(navHost) { view, windowInsets ->
            val insets = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.updatePadding(
                left = insets.left,
                top = insets.top,
                right = insets.right,
                bottom = insets.bottom
            )
            statusBarBackground.updateLayoutParams { height = insets.top }
            windowInsets
        }
    }
}
