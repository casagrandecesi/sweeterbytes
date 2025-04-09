package it.edu.casagrandecesi.sweeterbytes.social

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.preference.PreferenceFragmentCompat
import androidx.preference.PreferenceManager
import it.edu.casagrandecesi.sweeterbytes.social.R

class SettingsFragment : PreferenceFragmentCompat() {

    override fun onCreatePreferences(savedInstanceState: Bundle?, rootKey: String?) {
        setPreferencesFromResource(R.xml.preferences, rootKey)

        val prefs = PreferenceManager.getDefaultSharedPreferences(requireContext())
        prefs.registerOnSharedPreferenceChangeListener { sharedPreferences, key ->
            if (key == "app_language") {
                val newLang = sharedPreferences.getString("app_language", "it") ?: "it"
                // Applichi la nuova lingua PRIMA di riavviare
                prefs.edit()
                    .putString("app_language", newLang)
                    .putBoolean("select_home_nav", true) // SALVA FLAG
                    .commit() // usa commit, NON apply
                Log.d("LOCALE SETTING", "Selected language: $newLang")
                // Usa activity?.applicationContext per evitare il crash
                activity?.let { act ->
                    LocaleHelper.updateLocale(act, newLang)
                    Log.d("LOCALE SETTING", "We have an activity")
                    LocaleHelper.updateLocale(act.applicationContext, newLang)
                    // Ricrea l'Activity per aggiornare la lingua
                    Log.d("LOCALE SETTINGS", "Recreating activity")
                    requireActivity().intent = Intent()
                    act.recreate()
                }
            }
        }
    }
}
