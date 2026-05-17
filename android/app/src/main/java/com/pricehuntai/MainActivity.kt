package com.pricehuntai

import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.pricehuntai.databinding.ActivityMainBinding
import com.pricehuntai.ui.HistoryFragment
import com.pricehuntai.ui.MainViewModel
import com.pricehuntai.ui.SearchFragment
import com.pricehuntai.ui.WishlistFragment

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        if (savedInstanceState == null) showFragment(SearchFragment())
        binding.bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_search -> showFragment(SearchFragment())
                R.id.nav_history -> showFragment(HistoryFragment())
                R.id.nav_wishlist -> showFragment(WishlistFragment())
            }
            true
        }
    }

    fun openSearchWithQuery(query: String) {
        binding.bottomNavigation.selectedItemId = R.id.nav_search
        supportFragmentManager.executePendingTransactions()
        (supportFragmentManager.findFragmentById(R.id.fragmentContainer) as? SearchFragment)?.search(query)
    }

    private fun showFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, fragment)
            .commit()
    }
}
