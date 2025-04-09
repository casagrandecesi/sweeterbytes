package it.edu.casagrandecesi.sweeterbytes.voice;

import android.Manifest;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.media.AudioManager;
import android.media.ToneGenerator;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.os.VibratorManager;
import android.speech.tts.TextToSpeech;
import android.speech.tts.UtteranceProgressListener;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.preference.PreferenceManager;

import org.json.JSONObject;
import org.vosk.LibVosk;
import org.vosk.LogLevel;
import org.vosk.Model;
import org.vosk.Recognizer;
import org.vosk.android.RecognitionListener;
import org.vosk.android.SpeechService;
import org.vosk.android.SpeechStreamService;
import org.vosk.android.StorageService;

import java.io.IOException;
import java.util.Locale;

import eu.sweeterbytes.core.KeywordMonitor;
import eu.sweeterbytes.core.MonitorResult;
import eu.sweeterbytes.core.Category;

public class HomeFragment extends Fragment implements RecognitionListener {

    static private final int STATE_START = 0;
    static private final int STATE_READY = 1;
    static private final int STATE_DONE = 2;
    static private final int STATE_MIC = 3;

    private static final int PERMISSIONS_REQUEST_RECORD_AUDIO = 1;
    private static final long WARNING_INTERVAL_MS = 30_000;
    private static final long BLINK_INTERVAL_MS = 500;

    private Model model;
    private SpeechService speechService;
    private SpeechStreamService speechStreamService;
    private TextToSpeech tts;
    private boolean isTtsReady = false;
    private boolean isSpeaking = false;

    private long scamLastTimeMillis = 0;
    private long provocationLastTimeMillis = 0;
    private long hateLastTimeMillis = 0;
    private long bestLastTimeMillis = 0;

    private View view;
    private ImageView robotImage;
    private TextView statusText;

    private SharedPreferences prefs;

    // Blinking handler
    private final Handler blinkHandler = new Handler(Looper.getMainLooper());
    private boolean isBlinking = false;
    private boolean blinkFlag = false;
    private Runnable blinkRunnable;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        view = inflater.inflate(R.layout.fragment_home, container, false);
        prefs = PreferenceManager.getDefaultSharedPreferences(requireActivity().getApplicationContext());

        robotImage = view.findViewById(R.id.robot_image);
        statusText = view.findViewById(R.id.status_text);
        setUiState(STATE_START);

        view.findViewById(R.id.recognize_mic).setOnClickListener(v -> recognizeMicrophone());

        LibVosk.setLogLevel(LogLevel.INFO);

        int permissionCheck = ContextCompat.checkSelfPermission(
                requireActivity().getApplicationContext(),
                Manifest.permission.RECORD_AUDIO
        );
        if (permissionCheck != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(
                    requireActivity(),
                    new String[]{Manifest.permission.RECORD_AUDIO},
                    PERMISSIONS_REQUEST_RECORD_AUDIO
            );
        } else {
            initModel();
        }

        tts = new TextToSpeech(getActivity(), status -> {
            if (status == TextToSpeech.SUCCESS) {
                String language = prefs.getString("app_language", "it");
                if (language.equals("en")) {
                    tts.setLanguage(Locale.ENGLISH);
                } else {
                    tts.setLanguage(Locale.ITALIAN);
                }
                isTtsReady = true;

                tts.setOnUtteranceProgressListener(new UtteranceProgressListener() {
                    @Override
                    public void onStart(String utteranceId) {
                        isSpeaking = true;
                        stopBlinking(); // Stop blinking during TTS
                    }

                    @Override
                    public void onDone(String utteranceId) {
                        isSpeaking = false;
                        robotImage.setImageResource(R.drawable.robot_listening2);
                        statusText.setText(R.string.im_listening);
                        startBlinking(); // Resume blinking after speaking
                    }

                    @Override
                    public void onError(String utteranceId) {
                        isSpeaking = false;
                    }
                });
            }
        });

        setupBlinkRunnable();

        robotImage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                //speak("Usa un tono più professionale e deciso, altrimenti rischi di perdere l’attenzione del pubblico");
            }
        });

        return view;
    }

    private void setupBlinkRunnable() {
        blinkRunnable = new Runnable() {
            @Override
            public void run() {
                if (isBlinking) {
                    robotImage.setImageResource(blinkFlag ? R.drawable.robot_listening1 : R.drawable.robot_listening2);
                    blinkFlag = !blinkFlag;
                    blinkHandler.postDelayed(this, BLINK_INTERVAL_MS);
                }
            }
        };
    }

    private void startBlinking() {
        if (!isBlinking) {
            isBlinking = true;
            blinkHandler.post(blinkRunnable);
        }
    }

    private void stopBlinking() {
        isBlinking = false;
        blinkHandler.removeCallbacks(blinkRunnable);
    }

    private void initModel() {
        String language = prefs.getString("app_language", "it");
        Log.d("HomeFragment", "Loading Vosk model for language " + language);
        StorageService.unpack(getActivity(), "model-" + language, "model",
                model -> {
                    this.model = model;
                    setUiState(STATE_READY);
                },
                exception -> setErrorState(R.string.failed_model_unpack + ": " + exception.getMessage()));
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (speechService != null) {
            speechService.stop();
            speechService.shutdown();
        }
        if (speechStreamService != null) {
            speechStreamService.stop();
        }
        if (tts != null) {
            tts.stop();
            tts.shutdown();
        }
        stopBlinking();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == PERMISSIONS_REQUEST_RECORD_AUDIO) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                initModel();
            } else {
                requireActivity().finish();
            }
        }
    }

    private void setUiState(int state) {
        switch (state) {
            case STATE_START:
                view.findViewById(R.id.recognize_mic).setEnabled(false);
                break;
            case STATE_READY:
            case STATE_DONE:
                ((Button) view.findViewById(R.id.recognize_mic)).setText(R.string.recognize_microphone);
                statusText.setText(R.string.im_ready);
                robotImage.setImageResource(R.drawable.robot_listening1);
                stopBlinking();
                view.findViewById(R.id.recognize_mic).setEnabled(true);
                break;
            case STATE_MIC:
                ((Button) view.findViewById(R.id.recognize_mic)).setText(R.string.stop_microphone);
                statusText.setText(R.string.im_listening);
                startBlinking();
                view.findViewById(R.id.recognize_mic).setEnabled(true);
                scamLastTimeMillis = 0;
                provocationLastTimeMillis = 0;
                hateLastTimeMillis = 0;
                bestLastTimeMillis = 0;
                break;
        }
    }

    private void setErrorState(String message) {
        Log.d("HomeFragment ERROR", message);
        ((Button) view.findViewById(R.id.recognize_mic)).setText(R.string.recognize_microphone);
        view.findViewById(R.id.recognize_mic).setEnabled(false);
        stopBlinking();
    }

    private void startVoiceRecognition() {
        if (speechService != null) {
            stopVoiceRecognition();
        }
        setUiState(STATE_MIC);
        try {
            Recognizer rec = new Recognizer(model, 16000.0f);
            speechService = new SpeechService(rec, 16000.0f);
            speechService.startListening(this);
        } catch (IOException e) {
            setErrorState(e.getMessage());
        }
    }

    private void stopVoiceRecognition() {
        if (speechService != null) {
            setUiState(STATE_DONE);
            speechService.stop();
            speechService = null;
        }
    }

    private void recognizeMicrophone() {
        if (speechService != null) {
            stopVoiceRecognition();
        } else {
            startVoiceRecognition();
        }
    }

    @Override
    public void onResult(String hypothesis) {
        handleHypothesis(hypothesis);
    }

    @Override
    public void onPartialResult(String hypothesis) {
        handleHypothesis(hypothesis);
    }

    @Override
    public void onFinalResult(String hypothesis) {
        handleHypothesis(hypothesis);
        setUiState(STATE_DONE);
        if (speechStreamService != null) {
            speechStreamService = null;
        }
    }

    @Override
    public void onError(Exception e) {
        setErrorState(e.getMessage());
    }

    @Override
    public void onTimeout() {
        setUiState(STATE_DONE);
    }

    private void handleHypothesis(String hypothesis) {
        try {
            JSONObject json = new JSONObject(hypothesis);
            String recognizedText = json.optString("text", "");
            if (recognizedText.isEmpty()) {
                recognizedText = json.optString("partial", "");
            }
            if (!recognizedText.isEmpty()) {
                checkKeywords(recognizedText);
            }
        } catch (Exception e) {
            Log.e("HANDLE HYPOTHESIS", e.getMessage());
        }
    }

    private void vibrateDanger() {
        vibratePattern(new long[]{0, 200, 100, 200, 100, 200}); // ⚠️ Multiple short vibrations
    }

    private void vibrateWarning() {
        vibratePattern(new long[]{0, 1000}); // ⚠️ Long single vibration
    }

    private void checkKeywords(String message) {
        long now = System.currentTimeMillis();

        KeywordMonitor monitor = new KeywordMonitor();

        // Set preferences if needed
        monitor.setMonitorScam(prefs.getBoolean("monitor_scam", false));
        monitor.setMonitorCyberbullying(prefs.getBoolean("monitor_cyberbullying", false));
        monitor.setMonitorHateSpeech(prefs.getBoolean("monitor_hate_speech", false));
        monitor.setMonitorBestPractices(prefs.getBoolean("monitor_best_practices", false));

        // Check the message
        String language = prefs.getString("app_language", "it");
        Log.d("CHECK KEYWORDS", "Language: " + language);
        MonitorResult result = monitor.checkMessage(message, language);

        // Handle result
        if (result == null)
            return;

        if (result.getCategory() == Category.SCAM) {
            if (scamLastTimeMillis == 0 || (now - scamLastTimeMillis >= WARNING_INTERVAL_MS)) {
                robotImage.setImageResource(R.drawable.robot_angry);
                statusText.setText(result.getTips());
                speak(result.getTips());
                scamLastTimeMillis = now;
                vibrateDanger();
            }
        }
        if (result.getCategory() == Category.CYBERBULLYING) {
            if (provocationLastTimeMillis == 0 || (now - provocationLastTimeMillis >= WARNING_INTERVAL_MS)) {
                robotImage.setImageResource(R.drawable.robot_keepcalm);
                statusText.setText(result.getTips());
                speak(result.getTips());
                provocationLastTimeMillis = now;
                vibrateWarning();
            }
        }
        if (result.getCategory() == Category.HATE_SPEECH) {
            if (hateLastTimeMillis == 0 || (now - hateLastTimeMillis >= WARNING_INTERVAL_MS)) {
                robotImage.setImageResource(R.drawable.robot_keepcalm);
                statusText.setText(result.getTips());
                speak(result.getTips());
                hateLastTimeMillis = now;
                vibrateWarning();
            }
        }
        if (result.getCategory() == Category.BEST_PRACTICES) {
            if (bestLastTimeMillis == 0 || (now - bestLastTimeMillis >= WARNING_INTERVAL_MS)) {
                robotImage.setImageResource(R.drawable.robot_idea);
                statusText.setText(result.getTips());
                speak(result.getTips());
                bestLastTimeMillis = now;
                vibrateWarning();
            }
        }
    }

    private void speak(String message) {
        if (prefs.getBoolean("voice_alert", true)) {
            if (isTtsReady && !isSpeaking) {
                ToneGenerator toneGen = new ToneGenerator(AudioManager.STREAM_MUSIC, 100); // 100 = max volume
                toneGen.startTone(ToneGenerator.TONE_PROP_BEEP, 200); // 150ms duration
// Schedule the second beep after a short delay (e.g., 200ms gap)
                new Handler().postDelayed(() -> {
                    toneGen.startTone(ToneGenerator.TONE_PROP_BEEP, 200);
                    new Handler().postDelayed(() -> {
                        tts.speak(message, TextToSpeech.QUEUE_FLUSH, null, "VoskDemoTTS");
                    }, 300);
                }, 300); // 150ms + 150ms delay gives a nice double-beep rhythm
            }
        } else {
            stopBlinking();
            new Handler().postDelayed(new Runnable() {
                @Override
                public void run() {
                    robotImage.setImageResource(R.drawable.robot_listening2);
                    statusText.setText(R.string.im_listening);
                    startBlinking();
                }
            }, 2000);
        }
    }

    private void vibratePattern(long[] pattern) {
        Vibrator vibrator;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            VibratorManager vibratorManager = (VibratorManager) requireContext().getSystemService(Context.VIBRATOR_MANAGER_SERVICE);
            vibrator = vibratorManager.getDefaultVibrator();
        } else {
            vibrator = (Vibrator) requireContext().getSystemService(Context.VIBRATOR_SERVICE);
        }

        if (vibrator != null && vibrator.hasVibrator()) {
            vibrator.vibrate(VibrationEffect.createWaveform(pattern, -1));
        }
    }

    @Override
    public void onStop() {
        super.onStop();
        stopVoiceRecognition();
    }

    private final BroadcastReceiver bleCommandReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            String cmd = intent.getStringExtra("command");
            if (cmd == null) return;
            String msg;
            switch (cmd) {
                case "CMD_ALERT_1":
                    msg = "Attenzione, potrebbe essere un tentativo di truffa. Il messaggio contiene manipolazione e richiesta di dati sensibili. Non rispondere.";
                    robotImage.setImageResource(R.drawable.robot_angry);
                    statusText.setText(msg);
                    speak(msg);
                    vibrateDanger();
                    break;
                case "CMD_ALERT_2":
                    msg = "Attenzione, potrebbe essere un tentativo di manipolazione. Proposte vaghe e promesse di guadagno rapido sono segnali tipici delle truffe finanziarie.";
                    robotImage.setImageResource(R.drawable.robot_angry);
                    statusText.setText(msg);
                    speak(msg);
                    vibrateDanger();
                    break;
                case "CMD_ALERT_3":
                    msg = "Attenzione: rilevato tentativo di phishing. Non affidare mai il proprio dispositivo a estranei o fornire informazioni sensibili senza le opportune verifiche.";
                    robotImage.setImageResource(R.drawable.robot_angry);
                    statusText.setText(msg);
                    speak(msg);
                    vibrateDanger();
                    break;
            }
        }
    };

    @Override
    public void onResume() {
        super.onResume();
        ContextCompat.registerReceiver(requireActivity(), bleCommandReceiver, new IntentFilter("it.edu.casagrandecesi.sweeterbytes.voice_COMMAND"), ContextCompat.RECEIVER_EXPORTED);
    }

    @Override
    public void onPause() {
        super.onPause();
        requireActivity().unregisterReceiver(bleCommandReceiver);
    }
}
