package it.edu.casagrandecesi.sweeterbytes.social

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.fragment.app.Fragment
import it.edu.casagrandecesi.sweeterbytes.social.R

class HomeFragment : Fragment() {

    private lateinit var serviceStatusText: TextView
    private lateinit var enableServiceButton: Button
    private lateinit var tvScam: TextView
    private lateinit var tvCyberbullying: TextView
    private lateinit var tvHateSpeech: TextView
    private lateinit var tvBestPractices: TextView

    private val channelId = "sweeterbytes_channel_id"

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val view = inflater.inflate(R.layout.fragment_home, container, false)

        serviceStatusText = view.findViewById(R.id.tv_service_status)
        enableServiceButton = view.findViewById(R.id.btn_enable_service)

        tvScam = view.findViewById(R.id.tv_scam_count)
        tvCyberbullying = view.findViewById(R.id.tv_cyberbullying_count)
        tvHateSpeech = view.findViewById(R.id.tv_hate_speech_count)
        tvBestPractices = view.findViewById(R.id.tv_best_practices_count)

        checkServiceStatus()

        enableServiceButton.setOnClickListener {
            openNotificationAccessSettings()
        }

        tvScam.setOnClickListener {
            showNotification("SCAM test", "Grande bonus per te!")
        }
        tvCyberbullying.setOnClickListener {
            showNotification("CYBERBULLYING test", "Fai schifo ovvero you suck")
        }
        tvHateSpeech.setOnClickListener {
            showNotification("HATE SPEECH test", "Razza pura pure race")
        }
        tvBestPractices.setOnClickListener {
            showNotification("BEST PRACTICE test", "If you say so se lo dici tu")
        }

        return view
    }

    private fun showNotification(title: String, message: String) {
        ensureNotificationChannel()

        val builder = NotificationCompat.Builder(requireContext(), channelId)
            .setSmallIcon(R.drawable.icon_app) // Usa un'icona disponibile nel tuo progetto
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)

        with(NotificationManagerCompat.from(requireContext())) {
            // Usa un ID univoco per ogni notifica, ad esempio l'epoch time
            if (ActivityCompat.checkSelfPermission(
                    requireContext(),
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                return
            }
            notify(System.currentTimeMillis().toInt(), builder.build())
        }
    }

    /**
     * Crea il NotificationChannel se necessario (solo su Android 8.0+).
     */
    private fun ensureNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channelName = "Sweeterbytes Channel"
            val channelDescription = "Notifiche di avviso per la sicurezza"
            val importance = NotificationManager.IMPORTANCE_DEFAULT

            val channel = NotificationChannel(channelId, channelName, importance).apply {
                description = channelDescription
            }

            val notificationManager =
                requireContext().getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    private fun checkServiceStatus() {
        if (isNotificationListenerEnabled(requireContext())) {
            serviceStatusText.text = getString(R.string.active)
            enableServiceButton.visibility = View.GONE
        } else {
            serviceStatusText.text = getString(R.string.stopped)
            enableServiceButton.visibility = View.VISIBLE
        }
    }

    private fun isNotificationListenerEnabled(context: Context): Boolean {
        val enabledListeners =
            Settings.Secure.getString(context.contentResolver, "enabled_notification_listeners")
        val componentName = ComponentName(context, SweeterbytesNotificationListener::class.java)
        return enabledListeners?.contains(componentName.flattenToString()) == true
    }

    private fun openNotificationAccessSettings() {
        val intent = Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)
        startActivity(intent)
    }
}
