package com.ac.a202305100129.personalfinancemanager.ui.main

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.setupActionBarWithNavController
import androidx.navigation.ui.setupWithNavController
import com.ac.a202305100129.personalfinancemanager.R
import com.ac.a202305100129.personalfinancemanager.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // ========================================================
        //  关键修正：设置我们自己的 Toolbar 作为 ActionBar
        // ========================================================
        setSupportActionBar(binding.toolbar)

        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        val navController = navHostFragment.navController

        // 将 ActionBar 与 NavController 关联，这样标题和返回按钮会自动更新
        val appBarConfiguration = AppBarConfiguration(
            setOf(
                R.id.navigation_home, R.id.navigation_budget, R.id.navigation_settings
            )
        )
        setupActionBarWithNavController(navController, appBarConfiguration)

        // 关联 BottomNavigationView
        binding.bottomNavView.setupWithNavController(navController)

        // 设置悬浮按钮
        binding.fabAddTransaction.setOnClickListener {
            // 注意：这里需要一个从 Home 到 Add 的 Action，确保 nav_graph 中有
            navController.navigate(R.id.addTransactionFragment)
        }
    }

    // 新增：重写此方法以支持 Toolbar 上的返回按钮
    override fun onSupportNavigateUp(): Boolean {
        val navController = (supportFragmentManager.findFragmentById(R.id.nav_host_fragment) as NavHostFragment).navController
        return navController.navigateUp() || super.onSupportNavigateUp()
    }
}
