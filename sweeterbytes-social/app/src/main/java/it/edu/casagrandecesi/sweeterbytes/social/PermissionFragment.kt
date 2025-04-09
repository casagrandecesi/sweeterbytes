package it.edu.casagrandecesi.sweeterbytes.social

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.Toast
import android.os.PowerManager
import androidx.core.app.NotificationManagerCompat
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import it.edu.casagrandecesi.sweeterbytes.social.R

class PermissionsFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_permissions, container, false)

        val btnGrantPermissions = view.findViewById<Button>(R.id.btn_grant_permissions)
        btnGrantPermissions.setOnClickListener {
            checkNotificationPermission()
            requestBatteryOptimizationPermission()
        }

        return view
    }

    private fun checkNotificationPermission() {
        val context = requireContext()

        // Check if the notification listener service is enabled
        val notificationListenerEnabled = NotificationManagerCompat.getEnabledListenerPackages(context)
            .contains(context.packageName)

        if (!notificationListenerEnabled) {
            Toast.makeText(context, "Attiva il permesso di accesso alle notifiche", Toast.LENGTH_LONG).show()
            val intent = Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)
            startActivity(intent)
        }

        // Request POST_NOTIFICATIONS permission (Android 13+)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (requireActivity().checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) !=
                PackageManager.PERMISSION_GRANTED) {
                requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 1)
            }
        }

        // Request FOREGROUND_SERVICE permission (Android 14+)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) { // API 34 (Android 14)
            if (requireActivity().checkSelfPermission(Manifest.permission.FOREGROUND_SERVICE) !=
                PackageManager.PERMISSION_GRANTED) {
                requestPermissions(arrayOf(Manifest.permission.FOREGROUND_SERVICE), 2)
            }
        }
    }

    private fun requestBatteryOptimizationPermission() {
        val context = requireContext()
        val powerManager = context.getSystemService(Context.POWER_SERVICE) as PowerManager
        val packageName = context.packageName

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (!powerManager.isIgnoringBatteryOptimizations(packageName)) {
                val intent = Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)
                startActivity(intent)
            }
        }
    }
}
