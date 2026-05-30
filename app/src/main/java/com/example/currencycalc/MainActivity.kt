package com.example.currencycalc

import android.os.Bundle
import androidx.appcompat.app.ActionBarDrawerToggle
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.appcompat.widget.Toolbar
import androidx.core.view.GravityCompat
import androidx.drawerlayout.widget.DrawerLayout
import androidx.fragment.app.Fragment
import com.google.android.material.navigation.NavigationView
import com.example.currencycalc.fragments.CalculatorFragment
import com.example.currencycalc.fragments.RatesFragment
import com.example.currencycalc.fragments.SettingsFragment

class MainActivity : AppCompatActivity() {

    private lateinit var drawerLayout: DrawerLayout
    private lateinit var toolbar: Toolbar // Deklaracja Toolbar

    override fun onCreate(savedInstanceState: Bundle?) {
        // ... (Kod Preferencji Motywu pozostaje bez zmian) ...
        val prefs = getSharedPreferences("AppPrefs", MODE_PRIVATE)
        val isDarkMode = prefs.getBoolean("isDarkMode", false)
        if (isDarkMode) AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
        else AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)

        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Konfiguracja paska narzędzi i menu wysuwanego
        toolbar = findViewById(R.id.toolbar)
        setSupportActionBar(toolbar) // Ustaw Toolbar jako pasek akcji

        drawerLayout = findViewById(R.id.drawerLayout)
        val navView = findViewById<NavigationView>(R.id.navigationView)

        // Tworzenie i konfiguracja toggle, który automatycznie obsługuje ikonę menu
        val toggle = ActionBarDrawerToggle(
            this,
            drawerLayout,
            toolbar,
            R.string.navigation_drawer_open, // Teksty pomocnicze, musisz je dodać do strings.xml
            R.string.navigation_drawer_close // Teksty pomocnicze
        )
        drawerLayout.addDrawerListener(toggle) // Dodaj toggle jako słuchacza do drawer
        toggle.syncState() // Zsynchronizuj stan toggle z drawer

        // ... (Reszta kodu onCreate pozostaje bez zmian) ...
        if (savedInstanceState == null) {
            loadFragment(CalculatorFragment())
            navView.setCheckedItem(R.id.nav_calculator)
        }

        navView.setNavigationItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_calculator -> loadFragment(CalculatorFragment())
                R.id.nav_rates -> loadFragment(RatesFragment())
                R.id.nav_settings -> loadFragment(SettingsFragment())
            }
            drawerLayout.closeDrawer(GravityCompat.START)
            true
        }
    }

    // Dodaj tę metodę, aby obsłużyć kliknięcie ikony "hamburgera" w ActionBar
    override fun onOptionsItemSelected(item: android.view.MenuItem): Boolean {
        if (item.itemId == android.R.id.home) {
            drawerLayout.openDrawer(GravityCompat.START)
            return true
        }
        return super.onOptionsItemSelected(item)
    }

    private fun loadFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, fragment)
            .commit()
    }
}