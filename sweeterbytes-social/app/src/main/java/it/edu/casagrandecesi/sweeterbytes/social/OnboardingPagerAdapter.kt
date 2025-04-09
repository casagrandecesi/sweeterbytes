package it.edu.casagrandecesi.sweeterbytes.social

import androidx.fragment.app.Fragment
import androidx.viewpager2.adapter.FragmentStateAdapter

class OnboardingPagerAdapter(activity: MainActivity) : FragmentStateAdapter(activity) {
    override fun getItemCount(): Int = 3 // Numero di schermate
    override fun createFragment(position: Int): Fragment {
        return when (position) {
            0 -> NotificationPermissionFragment()
            1 -> NotificationListenerPermissionFragment()
            2 -> BatteryOptimizationPermissionFragment() // L'ultima schermata chiederà i permessi
            else -> NotificationPermissionFragment()
        }
    }
}
