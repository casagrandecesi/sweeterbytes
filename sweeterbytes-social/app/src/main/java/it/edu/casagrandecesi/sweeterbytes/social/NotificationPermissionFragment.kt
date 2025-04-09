package it.edu.casagrandecesi.sweeterbytes.social

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import it.edu.casagrandecesi.sweeterbytes.social.R

class NotificationPermissionFragment : Fragment() {
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_notification_permission, container, false)

        val btnNext = view.findViewById<Button>(R.id.btn_next)
        btnNext.setOnClickListener {
            requestNotificationPermission()
        }

        return view
    }

    private fun requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) { // Android 13+
            if (ContextCompat.checkSelfPermission(
                    requireContext(),
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 1)
            } else {
                moveToNextScreen()
            }
        } else {
            moveToNextScreen()
        }
    }

    @Deprecated("Deprecated in Java")
    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == 1) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                moveToNextScreen()
            } else {
                Toast.makeText(requireContext(), "Permission denied. You can enable it in settings.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun moveToNextScreen() {
        (activity as MainActivity).moveToNextScreen()
    }
}
