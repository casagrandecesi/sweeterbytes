package it.edu.casagrandecesi.sweeterbytes.social

import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.os.PowerManager
import android.provider.Settings
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import androidx.fragment.app.Fragment
import it.edu.casagrandecesi.sweeterbytes.social.R

class BatteryOptimizationPermissionFragment : Fragment() {
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_battery_optimization_permission, container, false)

        val btnNext = view.findViewById<Button>(R.id.btn_next)
        btnNext.setOnClickListener {
            requestBatteryOptimizationPermission()
        }

        return view
    }

    private fun requestBatteryOptimizationPermission() {
        val powerManager = requireContext().getSystemService(Context.POWER_SERVICE) as PowerManager
        val packageName = requireContext().packageName

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (!powerManager.isIgnoringBatteryOptimizations(packageName)) {
                val intent = Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)
                startActivity(intent)
            }
        }

        moveToNextScreen()
    }

    private fun moveToNextScreen() {
        (activity as MainActivity).moveToNextScreen()
    }
}
