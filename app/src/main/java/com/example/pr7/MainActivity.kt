package com.example.pr7

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.bottomnavigation.BottomNavigationView

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val prefs = getSharedPreferences("auth", MODE_PRIVATE)
        if (!prefs.getBoolean("isLoggedIn", false)) {
            startActivity(Intent(this, AuthActivity::class.java))
            finish()
            return
        }

        setContentView(R.layout.activity_main)

        val toolbar = findViewById<com.google.android.material.appbar.MaterialToolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)

        val bottomNav = findViewById<BottomNavigationView>(R.id.bottom_nav)

        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_furniture -> {
                    supportFragmentManager.beginTransaction()
                        .replace(R.id.fragment_container, FurnitureFragment())
                        .commit()
                    true
                }
                R.id.nav_suppliers -> {
                    supportFragmentManager.beginTransaction()
                        .replace(R.id.fragment_container, SupplierFragment())
                        .commit()
                    true
                }
                R.id.nav_clients -> {
                    supportFragmentManager.beginTransaction()
                        .replace(R.id.fragment_container, ClientFragment())
                        .commit()
                    true
                }
                else -> false
            }
        }

        if (savedInstanceState == null) {
            bottomNav.selectedItemId = R.id.nav_furniture
        }
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.toolbar_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == R.id.action_logout) {
            getSharedPreferences("auth", MODE_PRIVATE).edit().clear().apply()
            startActivity(Intent(this, AuthActivity::class.java))
            finish()
            return true
        }
        return super.onOptionsItemSelected(item)
    }
}