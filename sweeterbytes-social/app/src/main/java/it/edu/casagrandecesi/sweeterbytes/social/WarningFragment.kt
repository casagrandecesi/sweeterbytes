package it.edu.casagrandecesi.sweeterbytes.social

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.fragment.app.Fragment

class WarningFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_warning, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val btnDismiss = view.findViewById<Button>(R.id.btnDismiss)
        val textWarning = view.findViewById<TextView>(R.id.text_warning)
        val textTitle = view.findViewById<TextView>(R.id.text_title)
        val textMessage = view.findViewById<TextView>(R.id.text_message)
        val textTips = view.findViewById<TextView>(R.id.text_tips)

        // Recupera l'Intent da requireActivity() e leggi gli extra
        val intent = requireActivity().intent
        val notificationTitle = intent.getStringExtra("NOTIFICATION_TITLE") ?: "N/A"
        val notificationText = intent.getStringExtra("NOTIFICATION_TEXT") ?: "N/A"
        val warningText = intent.getStringExtra("WARNING_TEXT") ?: "N/A"
        val tips = intent.getStringExtra("TIPS") ?: "N/A"

        // Imposta i valori nelle TextView
        // text_warning può essere un avviso generale, se lo desideri
        textWarning.text = warningText
        textTitle.text = notificationTitle
        textMessage.text = notificationText
        textTips.text = tips

        // Pulsante “Ho capito”
        btnDismiss.setOnClickListener {
            parentFragmentManager.popBackStack() // Torna indietro alla schermata precedente
        }
    }
}
