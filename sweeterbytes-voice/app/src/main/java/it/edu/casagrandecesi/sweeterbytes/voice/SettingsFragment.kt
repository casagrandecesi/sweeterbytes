package it.edu.casagrandecesi.sweeterbytes.voice

import android.content.Intent
import android.os.Bundle
import androidx.preference.PreferenceFragmentCompat
import androidx.preference.PreferenceManager

class SettingsFragment : PreferenceFragmentCompat() {
    override fun onCreatePreferences(savedInstanceState: Bundle?, rootKey: String?) {
        setPreferencesFromResource(R.xml.preferences, rootKey)

        val prefs = PreferenceManager.getDefaultSharedPreferences(requireContext())
        prefs.registerOnSharedPreferenceChangeListener { sharedPreferences, key ->
            if (key == "app_language") {
                val newLang = sharedPreferences.getString("app_language", "en") ?: "en"

                // Debug log
                android.util.Log.d("SettingsFragment", "New language selected: $newLang")

                // Applichi la nuova lingua PRIMA di riavviare
                prefs.edit()
                    .putString("app_language", newLang)
                    .commit() // usa commit, NON apply
                LocaleHelper.setLocale(requireContext(), newLang)

                // Riavvii l'app
                val intent = requireActivity().packageManager
                    .getLaunchIntentForPackage(requireActivity().packageName)
                intent?.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK)
                startActivity(intent)
                requireActivity().finish()
                Runtime.getRuntime().exit(0)
            }
        }
    }

}