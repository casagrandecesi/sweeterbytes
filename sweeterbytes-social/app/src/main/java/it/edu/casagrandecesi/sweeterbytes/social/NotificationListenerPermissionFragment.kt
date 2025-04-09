package it.edu.casagrandecesi.sweeterbytes.social

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import androidx.fragment.app.Fragment
import it.edu.casagrandecesi.sweeterbytes.social.R

class NotificationListenerPermissionFragment : Fragment() {
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_notification_listener_permission, container, false)

        val btnNext = view.findViewById<Button>(R.id.btn_next)
        btnNext.setOnClickListener {
            openNotificationAccessSettings()
        }

        return view
    }

    private fun openNotificationAccessSettings() {
        val intent = Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)
        startActivity(intent)
        moveToNextScreen()
    }

    private fun moveToNextScreen() {
        (activity as MainActivity).moveToNextScreen()
    }
}
