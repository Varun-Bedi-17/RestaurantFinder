package com.example.restrauntfinder.presentation

import android.os.Build
import android.os.Bundle
import android.view.View
import android.view.ViewGroup.MarginLayoutParams
import android.view.WindowInsets
import androidx.activity.enableEdgeToEdge
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import com.example.restrauntfinder.R
import com.example.restrauntfinder.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private lateinit var navController: NavController

    @RequiresApi(Build.VERSION_CODES.R)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v: View, windowInsets: WindowInsetsCompat ->
            val windowInsets1 = windowInsets.toWindowInsets()
            val insets = windowInsets1?.getInsets(WindowInsets.Type.systemBars())
            // Apply the insets as a margin to the view. Here the system is setting
            // only the bottom, left, and right dimensions, but apply whichever insets are
            // appropriate to your layout. You can also update the view padding
            // if that's more appropriate.
            val mlp = v.layoutParams as MarginLayoutParams
            mlp.bottomMargin = insets?.bottom ?: 0
            mlp.topMargin = insets?.top ?: 0
            v.layoutParams = mlp
            windowInsets1?.inset(
                0,
                insets?.top ?: 0,
                0,
                insets?.bottom ?: 0
            )?.let {
                WindowInsetsCompat.toWindowInsetsCompat(
                    it
                )
            }
        }

        setupNavigation()
    }

    /**
     * Setup navigation controller
     */
    private fun setupNavigation() {
        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        navController = navHostFragment.navController
    }

}