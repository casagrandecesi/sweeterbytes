package it.edu.casagrandecesi.sweeterbytes.social

import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.viewpager2.widget.ViewPager2
import com.google.android.material.bottomnavigation.BottomNavigationView

class MainActivity : AppCompatActivity() {

    private lateinit var viewPager: ViewPager2

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d("LOCALE ACTIVITY", "Current locale: ${resources.configuration.locales.get(0).language}")
        Log.d("LOCALE TEST", "service_is => " + getString(R.string.service_is))

        val prefs: SharedPreferences = android.preference.PreferenceManager.getDefaultSharedPreferences(this)
        LocaleHelper.updateLocale(this, prefs.getString("app_language", "it") ?: "it")

        if (prefs.getBoolean("OnboardingCompleted", false)) {
            showMainScreen()
        } else {
            showOnboarding()
        }

        // Gestisci l'intent iniziale (se l'activity è stata aperta da una notifica)
        Log.d("WARNING INTENT", intent.getStringExtra("WARNING_TYPE") ?: "none")
        handleWarningIntent(intent)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)  // Importante per aggiornare l'intent attuale
        handleWarningIntent(intent)
    }

    private fun handleWarningIntent(intent: Intent?) {
        val warningType = intent?.getStringExtra("WARNING_TYPE")
        Log.d("INTENT", "Ricevuto WARNING_TYPE: $warningType")
        if (warningType != null) {
            replaceFragment(WarningFragment())
        }
    }

    fun moveToNextScreen() {
        Log.d("Onboarding", "viewPager.currentItem = ${viewPager.currentItem}")
        if (viewPager.currentItem < 2) { // Adjust based on the number of onboarding screens
            Log.d("Onboarding", "viewPager.currentItem INCREMENT")
            viewPager.currentItem += 1
        } else {
            Log.d("Onboarding", "completeOnboarding()")
            completeOnboarding()
        }
    }

    private fun completeOnboarding() {
        // Save in SharedPreferences that onboarding is completed
        val prefs: SharedPreferences = android.preference.PreferenceManager.getDefaultSharedPreferences(this)
        val editor = prefs.edit()
        editor.putBoolean("OnboardingCompleted", true)
        editor.apply()

        showMainScreen()
    }

    private fun showOnboarding() {
        setContentView(R.layout.activity_onboarding)

        viewPager = findViewById(R.id.viewPager)
        viewPager.adapter = OnboardingPagerAdapter(this)
        viewPager.isUserInputEnabled = false  // Disables manual swiping
    }


    private fun showMainScreen() {
        setContentView(R.layout.activity_main)

        val bottomNav = findViewById<BottomNavigationView>(R.id.bottom_navigation)
        bottomNav.setOnItemSelectedListener { item ->
            Log.d("LOCALE SETTING", "Inside the listener ${item.itemId} ${R.id.navigation_home} VS ${R.id.nav_settings}")
            when (item.itemId) {
                R.id.navigation_home -> replaceFragment(HomeFragment())
                R.id.nav_settings -> replaceFragment(SettingsFragment())
                R.id.nav_about -> replaceFragment(AboutFragment())
            }
            true
        }

        val prefs: SharedPreferences = android.preference.PreferenceManager.getDefaultSharedPreferences(this)
        val shouldSelectHome = prefs.getBoolean("select_home_nav", false)
        Log.d("LOCALE TOOLBAR", "shouldSelectHome = $shouldSelectHome")
        bottomNav.selectedItemId = R.id.navigation_home
        prefs.edit().putBoolean("select_home_nav", false).apply()

        replaceFragment(HomeFragment()) // Mostra la schermata Home all'avvio
    }

    private fun replaceFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment)
            .addToBackStack(null)   // L'utente può fare "back"
            .commit()
    }
}
