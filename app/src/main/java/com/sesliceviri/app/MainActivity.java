package com.sesliceviri.app;

import android.Manifest;
import android.animation.ObjectAnimator;
import android.animation.PropertyValuesHolder;
import android.animation.ValueAnimator;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Insets;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.speech.RecognitionListener;
import android.speech.RecognizerIntent;
import android.speech.SpeechRecognizer;
import android.speech.tts.TextToSpeech;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.view.WindowManager;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONArray;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends Activity {

    private static final int RED = 0;
    private static final int BLUE = 1;
    private static final int REQ_MIC = 1;

    private static final int COLOR_RED = 0xFFE5484D;
    private static final int COLOR_BLUE = 0xFF3B82F6;
    private static final int COLOR_TEXT = 0xFFF2F4F7;
    private static final int COLOR_MUTED = 0xFF8A93A3;

    /**
     * Her dil: Türkçe adı, Google Translate kodu, ses tanıma/seslendirme dili,
     * kendi dilindeki adı, "basılı tut", "konuşuyor", "bırakınca çevirir",
     * "dinleniyor" ve ortadaki bilgi mesajı.
     */
    private static final int L_TR = 0, L_CODE = 1, L_LOCALE = 2, L_NATIVE = 3,
            L_HOLD = 4, L_SPEAKING = 5, L_RELEASE = 6, L_LISTENING = 7, L_INFO = 8;

    private static final String[][] LANGS = {
            {"Türkçe", "tr", "tr-TR", "Türkçe", "Basılı tut, konuş", "Konuşuyor", "Bırakınca çevirir", "DİNLENİYOR…", "Mikrofona basılı tutun ve konuşun.\nKonuşmanız yazıya dönüşür, hemen altında çevirisi görünür.\n\nSohbeti temizlemek için ekrana uzun basın."},
            {"İngilizce", "en", "en-US", "English", "Hold to speak", "Speaking", "Release to translate", "LISTENING…", "Hold the microphone and speak.\nYour words appear as text, with the translation right below.\n\nLong-press the screen to clear the conversation."},
            {"Almanca", "de", "de-DE", "Deutsch", "Gedrückt halten", "Spricht", "Loslassen zum Übersetzen", "HÖRT ZU…", "Halten Sie das Mikrofon gedrückt und sprechen Sie.\nIhre Worte erscheinen als Text, die Übersetzung direkt darunter.\n\nLange auf den Bildschirm drücken, um das Gespräch zu löschen."},
            {"Arapça", "ar", "ar-SA", "العربية", "اضغط مع الاستمرار وتحدث", "يتحدث", "اترك للترجمة", "يستمع…", "اضغط مع الاستمرار على الميكروفون وتحدث.\nيظهر كلامك كنص، وتظهر الترجمة أسفله مباشرة.\n\nاضغط مطولاً على الشاشة لمسح المحادثة."},
            {"Rusça", "ru", "ru-RU", "Русский", "Удерживайте и говорите", "Говорит", "Отпустите для перевода", "СЛУШАЮ…", "Удерживайте микрофон и говорите.\nВаша речь появится текстом, а перевод — сразу под ним.\n\nДолгое нажатие на экран очищает разговор."},
            {"Fransızca", "fr", "fr-FR", "Français", "Maintenez pour parler", "Parle", "Relâchez pour traduire", "ÉCOUTE…", "Maintenez le micro et parlez.\nVos paroles s'affichent en texte, avec la traduction juste en dessous.\n\nAppui long sur l'écran pour effacer la conversation."},
            {"İspanyolca", "es", "es-ES", "Español", "Mantén pulsado y habla", "Hablando", "Suelta para traducir", "ESCUCHANDO…", "Mantén pulsado el micrófono y habla.\nTus palabras aparecen como texto, con la traducción justo debajo.\n\nMantén pulsada la pantalla para borrar la conversación."},
            {"İtalyanca", "it", "it-IT", "Italiano", "Tieni premuto e parla", "Sta parlando", "Rilascia per tradurre", "IN ASCOLTO…", "Tieni premuto il microfono e parla.\nLe tue parole appaiono come testo, con la traduzione subito sotto.\n\nTieni premuto lo schermo per cancellare la conversazione."},
            {"Farsça", "fa", "fa-IR", "فارسی", "نگه دارید و صحبت کنید", "در حال صحبت", "برای ترجمه رها کنید", "در حال شنیدن…", "میکروفون را نگه دارید و صحبت کنید.\nسخنان شما به متن تبدیل می‌شود و ترجمه درست زیر آن می‌آید.\n\nبرای پاک کردن گفتگو، صفحه را طولانی لمس کنید."},
            {"Azerbaycanca", "az", "az-AZ", "Azərbaycanca", "Basıb saxla, danış", "Danışır", "Tərcümə üçün burax", "DİNLƏYİR…", "Mikrofonu basıb saxlayın və danışın.\nSözləriniz mətnə çevrilir, tərcüməsi isə dərhal altında görünür.\n\nSöhbəti silmək üçün ekrana uzun basın."},
            {"Ukraynaca", "uk", "uk-UA", "Українська", "Утримуйте й говоріть", "Говорить", "Відпустіть для перекладу", "СЛУХАЮ…", "Утримуйте мікрофон і говоріть.\nВаші слова з'являться текстом, а переклад — одразу під ним.\n\nДовге натискання на екран очищає розмову."},
            {"Gürcüce", "ka", "ka-GE", "ქართული", "დააჭირეთ და ილაპარაკეთ", "ლაპარაკობს", "გაუშვით თარგმნისთვის", "უსმენს…", "დააჭირეთ მიკროფონს და ილაპარაკეთ.\nთქვენი სიტყვები ტექსტად გამოჩნდება, თარგმანი კი მის ქვეშ.\n\nსაუბრის გასასუფთავებლად ხანგრძლივად დააჭირეთ ეკრანს."},
            {"Bulgarca", "bg", "bg-BG", "Български", "Задръжте и говорете", "Говори", "Пуснете за превод", "СЛУША…", "Задръжте микрофона и говорете.\nДумите ви се появяват като текст, а преводът – точно под тях.\n\nЗадръжте върху екрана, за да изчистите разговора."},
            {"Yunanca", "el", "el-GR", "Ελληνικά", "Κρατήστε πατημένο και μιλήστε", "Μιλάει", "Αφήστε για μετάφραση", "ΑΚΟΥΕΙ…", "Κρατήστε πατημένο το μικρόφωνο και μιλήστε.\nΤα λόγια σας εμφανίζονται ως κείμενο, με τη μετάφραση ακριβώς από κάτω.\n\nΠατήστε παρατεταμένα την οθόνη για να διαγράψετε τη συνομιλία."},
            {"Romence", "ro", "ro-RO", "Română", "Ține apăsat și vorbește", "Vorbește", "Eliberează pentru traducere", "ASCULTĂ…", "Ține apăsat microfonul și vorbește.\nCuvintele tale apar ca text, cu traducerea chiar dedesubt.\n\nApasă lung pe ecran pentru a șterge conversația."},
            {"Lehçe", "pl", "pl-PL", "Polski", "Przytrzymaj i mów", "Mówi", "Puść, aby przetłumaczyć", "SŁUCHAM…", "Przytrzymaj mikrofon i mów.\nTwoje słowa pojawią się jako tekst, a tłumaczenie tuż pod nimi.\n\nPrzytrzymaj ekran, aby wyczyścić rozmowę."},
            {"Hollandaca", "nl", "nl-NL", "Nederlands", "Ingedrukt houden en spreken", "Spreekt", "Loslaten om te vertalen", "LUISTERT…", "Houd de microfoon ingedrukt en spreek.\nJe woorden verschijnen als tekst, met de vertaling er direct onder.\n\nDruk lang op het scherm om het gesprek te wissen."},
            {"Portekizce", "pt", "pt-PT", "Português", "Mantenha premido e fale", "A falar", "Solte para traduzir", "A OUVIR…", "Mantenha o microfone premido e fale.\nAs suas palavras aparecem como texto, com a tradução logo abaixo.\n\nPrima longamente o ecrã para limpar a conversa."},
            {"Çince", "zh-CN", "zh-CN", "中文", "按住说话", "正在说话", "松开即翻译", "正在聆听…", "按住麦克风并说话。\n您的话会显示为文字，翻译紧随其下。\n\n长按屏幕可清除对话。"},
            {"Japonca", "ja", "ja-JP", "日本語", "押しながら話す", "話しています", "離すと翻訳", "聞き取り中…", "マイクを押したまま話してください。\n話した内容が文字で表示され、すぐ下に翻訳が出ます。\n\n画面を長押しすると会話を消去できます。"},
            {"Korece", "ko", "ko-KR", "한국어", "누른 채 말하기", "말하는 중", "놓으면 번역", "듣는 중…", "마이크를 누른 채 말하세요.\n말한 내용이 글자로 표시되고 바로 아래에 번역이 나타납니다.\n\n화면을 길게 누르면 대화가 지워집니다."},
            {"Hintçe", "hi", "hi-IN", "हिन्दी", "दबाकर रखें और बोलें", "बोल रहे हैं", "अनुवाद के लिए छोड़ें", "सुन रहा है…", "माइक्रोफ़ोन दबाकर रखें और बोलें।\nआपके शब्द टेक्स्ट में दिखेंगे, ठीक नीचे अनुवाद के साथ।\n\nबातचीत मिटाने के लिए स्क्रीन को देर तक दबाएँ।"},
            {"Urduca", "ur", "ur-PK", "اردو", "دبائے رکھیں اور بولیں", "بول رہے ہیں", "ترجمے کے لیے چھوڑیں", "سن رہا ہے…", "مائیکروفون دبائے رکھیں اور بولیں۔\nآپ کے الفاظ متن میں ظاہر ہوں گے، اور ترجمہ بالکل نیچے۔\n\nگفتگو صاف کرنے کے لیے اسکرین کو دیر تک دبائیں۔"},
            {"Kazakça", "kk", "kk-KZ", "Қазақша", "Басып тұрып сөйлеңіз", "Сөйлеп тұр", "Аудару үшін жіберіңіз", "ТЫҢДАП ТҰР…", "Микрофонды басып тұрып сөйлеңіз.\nСөздеріңіз мәтін болып шығады, аудармасы дәл астында.\n\nӘңгімені тазалау үшін экранды ұзақ басыңыз."},
            {"Özbekçe", "uz", "uz-UZ", "Oʻzbekcha", "Bosib turing va gapiring", "Gapirmoqda", "Tarjima uchun qoʻyib yuboring", "TINGLAMOQDA…", "Mikrofonni bosib turing va gapiring.\nSoʻzlaringiz matn boʻlib chiqadi, tarjimasi esa darhol ostida.\n\nSuhbatni tozalash uchun ekranni uzoq bosing."},
    };

    private final int[] langIdx = {0, 1};

    private SharedPreferences prefs;
    private LinearLayout messages;
    private ScrollView scroll;
    private TextView emptyHint;
    private TextView langRedText, langBlueText, micRedLabel, micBlueLabel, micRedHint, micBlueHint;
    private View micRed, micBlue, haloRed, haloBlue;
    private ImageButton btnSpeak;

    private SpeechRecognizer recognizer;
    private TextToSpeech tts;
    private boolean ttsReady = false;
    private boolean speakOn = true;

    private final ExecutorService net = Executors.newSingleThreadExecutor();
    private final Handler main = new Handler(Looper.getMainLooper());

    // Aktif konuşma durumu
    private int activeSide = -1;
    private boolean holding = false;
    private boolean listening = false;
    private Bubble live;
    private final StringBuilder acc = new StringBuilder();
    private String partial = "";
    private int badErrors = 0;
    private ObjectAnimator pulse;

    private final Runnable finishTimeout = () -> finishUtterance();
    private final Runnable restartRunnable = () -> beginRecognition();

    private static class Bubble {
        LinearLayout root;
        TextView status, original, translated;
        View divider;
        GradientDrawable bg;
        int side;
        String translation;
        int targetLang;
    }

    // ------------------------------------------------------------------ yaşam döngüsü

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        setContentView(R.layout.activity_main);
        goFullscreen();
        applyInsets();

        prefs = getSharedPreferences("ayarlar", MODE_PRIVATE);
        langIdx[RED] = clampLang(prefs.getInt("red", 0));
        langIdx[BLUE] = clampLang(prefs.getInt("blue", 1));
        speakOn = prefs.getBoolean("speak", true);

        messages = findViewById(R.id.messages);
        scroll = findViewById(R.id.scroll);
        emptyHint = findViewById(R.id.emptyHint);
        langRedText = findViewById(R.id.langRedText);
        langBlueText = findViewById(R.id.langBlueText);
        micRedLabel = findViewById(R.id.micRedLabel);
        micBlueLabel = findViewById(R.id.micBlueLabel);
        micRedHint = findViewById(R.id.micRedHint);
        micBlueHint = findViewById(R.id.micBlueHint);
        micRed = findViewById(R.id.micRed);
        micBlue = findViewById(R.id.micBlue);
        haloRed = findViewById(R.id.haloRed);
        haloBlue = findViewById(R.id.haloBlue);
        btnSpeak = findViewById(R.id.btnSpeak);

        findViewById(R.id.langRed).setOnClickListener(v -> pickLang(RED));
        findViewById(R.id.langBlue).setOnClickListener(v -> pickLang(BLUE));
        findViewById(R.id.btnSwap).setOnClickListener(v -> {
            if (activeSide != -1) return;
            int t = langIdx[RED];
            langIdx[RED] = langIdx[BLUE];
            langIdx[BLUE] = t;
            saveLangs();
            updateLabels();
        });
        btnSpeak.setOnClickListener(v -> {
            speakOn = !speakOn;
            prefs.edit().putBoolean("speak", speakOn).apply();
            if (!speakOn && tts != null) tts.stop();
            updateSpeakButton();
            toast(speakOn ? "Çeviriler sesli okunacak" : "Sesli okuma kapalı");
        });
        messages.setOnLongClickListener(v -> {
            confirmClear();
            return true;
        });

        TextView credit = findViewById(R.id.credit);
        credit.setText(android.text.Html.fromHtml(
                "Created by <font color='#C9CFD8'><b>Eren Alver</b></font>",
                android.text.Html.FROM_HTML_MODE_LEGACY));

        setupMic(micRed, RED);
        setupMic(micBlue, BLUE);
        updateLabels();
        updateSpeakButton();

        tts = new TextToSpeech(this, status -> ttsReady = (status == TextToSpeech.SUCCESS));

        if (!hasMicPermission()) {
            requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO}, REQ_MIC);
        }
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) goFullscreen();
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (activeSide != -1) {
            holding = false;
            finishUtterance();
        }
        if (tts != null) tts.stop();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        main.removeCallbacksAndMessages(null);
        if (recognizer != null) {
            recognizer.destroy();
            recognizer = null;
        }
        if (tts != null) {
            tts.shutdown();
            tts = null;
        }
        net.shutdownNow();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQ_MIC) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                toast("Hazır. Mikrofona basılı tutup konuşun.");
            } else {
                toast("Uygulamanın çalışması için mikrofon izni gerekli.");
            }
        }
    }

    // ------------------------------------------------------------------ tam ekran

    /**
     * Üstteki durum çubuğu gizlenir; Android'in alt gezinme tuşları
     * (geri, ana ekran) her zaman görünür kalır.
     */
    @SuppressWarnings("deprecation")
    private void goFullscreen() {
        if (Build.VERSION.SDK_INT >= 30) {
            getWindow().setDecorFitsSystemWindows(false);
            WindowInsetsController c = getWindow().getInsetsController();
            if (c != null) {
                c.hide(WindowInsets.Type.statusBars());
                c.show(WindowInsets.Type.navigationBars());
                c.setSystemBarsBehavior(WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
            }
        } else {
            getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_FULLSCREEN);
        }
    }

    /** İçeriğin gezinme tuşlarının ve kameranın altında kalmasını önler. */
    private void applyInsets() {
        if (Build.VERSION.SDK_INT < 30) return;
        View root = findViewById(R.id.root);
        root.setOnApplyWindowInsetsListener((v, insets) -> {
            Insets bars = insets.getInsets(WindowInsets.Type.systemBars()
                    | WindowInsets.Type.displayCutout());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return WindowInsets.CONSUMED;
        });
        root.requestApplyInsets();
    }

    // ------------------------------------------------------------------ dil seçimi

    private int clampLang(int i) {
        return (i >= 0 && i < LANGS.length) ? i : 0;
    }

    private void saveLangs() {
        prefs.edit().putInt("red", langIdx[RED]).putInt("blue", langIdx[BLUE]).apply();
    }

    private void updateLabels() {
        langRedText.setText(LANGS[langIdx[RED]][L_NATIVE]);
        langBlueText.setText(LANGS[langIdx[BLUE]][L_NATIVE]);
        if (activeSide != RED) {
            micRedLabel.setText(LANGS[langIdx[RED]][L_NATIVE]);
            micRedHint.setText(LANGS[langIdx[RED]][L_HOLD]);
        }
        if (activeSide != BLUE) {
            micBlueLabel.setText(LANGS[langIdx[BLUE]][L_NATIVE]);
            micBlueHint.setText(LANGS[langIdx[BLUE]][L_HOLD]);
        }
        // Ortadaki bilgi mesajı kırmızı mikrofonun dilinde
        emptyHint.setText(LANGS[langIdx[RED]][L_INFO]);
    }

    private void updateSpeakButton() {
        btnSpeak.setImageResource(speakOn ? R.drawable.ic_volume_on : R.drawable.ic_volume_off);
    }

    private void pickLang(int side) {
        if (activeSide != -1) return;
        String[] names = new String[LANGS.length];
        for (int i = 0; i < LANGS.length; i++) names[i] = LANGS[i][L_NATIVE] + "  (" + LANGS[i][L_TR] + ")";
        new AlertDialog.Builder(this, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle(side == RED ? "Kırmızı mikrofonun dili" : "Mavi mikrofonun dili")
                .setSingleChoiceItems(names, langIdx[side], (d, which) -> {
                    langIdx[side] = which;
                    saveLangs();
                    updateLabels();
                    d.dismiss();
                })
                .setNegativeButton("Vazgeç", null)
                .setOnDismissListener(d -> goFullscreen())
                .show();
    }

    private void confirmClear() {
        if (activeSide != -1 || messages.getChildCount() <= 1) return;
        new AlertDialog.Builder(this, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setMessage("Sohbet temizlensin mi?")
                .setPositiveButton("Temizle", (d, w) -> {
                    messages.removeAllViews();
                    messages.addView(emptyHint);
                    emptyHint.setVisibility(View.VISIBLE);
                })
                .setNegativeButton("Vazgeç", null)
                .setOnDismissListener(d -> goFullscreen())
                .show();
    }

    // ------------------------------------------------------------------ mikrofon

    @SuppressLint("ClickableViewAccessibility")
    private void setupMic(View mic, int side) {
        mic.setOnTouchListener((v, e) -> {
            switch (e.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    startTalking(side);
                    return true;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    stopTalking(side);
                    return true;
                default:
                    return true;
            }
        });
    }

    private boolean hasMicPermission() {
        return checkSelfPermission(Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED;
    }

    private void startTalking(int side) {
        if (activeSide != -1) return;
        if (!hasMicPermission()) {
            requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO}, REQ_MIC);
            return;
        }
        if (!SpeechRecognizer.isRecognitionAvailable(this)) {
            toast("Bu cihazda ses tanıma bulunamadı. Google uygulamasını yükleyip güncelleyin.");
            return;
        }
        if (tts != null) tts.stop();
        main.removeCallbacks(finishTimeout);
        main.removeCallbacks(restartRunnable);

        activeSide = side;
        holding = true;
        acc.setLength(0);
        partial = "";
        badErrors = 0;
        setMicActive(side, true);

        live = addBubble(side);
        setBubbleListening(live, true);
        live.original.setText("…");
        scrollToBottom();

        if (recognizer == null) {
            recognizer = SpeechRecognizer.createSpeechRecognizer(this);
            recognizer.setRecognitionListener(listener);
        }
        beginRecognition();
    }

    private void stopTalking(int side) {
        if (activeSide != side || !holding) return;
        holding = false;
        main.removeCallbacks(restartRunnable);
        if (!listening) {
            // Tanıyıcı yeniden başlatılmayı bekliyordu: hemen bitir.
            finishUtterance();
            return;
        }
        try {
            if (recognizer != null) recognizer.stopListening();
        } catch (Exception ignored) {
        }
        // Bazı cihazlarda sonuç gelmeyebilir; en geç 3 sn sonra bitir.
        main.postDelayed(finishTimeout, 3000);
    }

    private void beginRecognition() {
        if (activeSide == -1 || recognizer == null) return;
        String locale = LANGS[langIdx[activeSide]][L_LOCALE];
        Intent i = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        i.putExtra(RecognizerIntent.EXTRA_LANGUAGE, locale);
        i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, locale);
        i.putExtra(RecognizerIntent.EXTRA_ONLY_RETURN_LANGUAGE_PREFERENCE, true);
        i.putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true);
        i.putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1);
        i.putExtra(RecognizerIntent.EXTRA_CALLING_PACKAGE, getPackageName());
        i.putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_COMPLETE_SILENCE_LENGTH_MILLIS, 5000L);
        i.putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_POSSIBLY_COMPLETE_SILENCE_LENGTH_MILLIS, 5000L);
        try {
            recognizer.startListening(i);
            listening = true;
        } catch (Exception e) {
            listening = false;
            holding = false;
            finishUtterance();
        }
    }

    private final RecognitionListener listener = new RecognitionListener() {
        @Override public void onReadyForSpeech(Bundle params) { }
        @Override public void onBeginningOfSpeech() { }
        @Override public void onRmsChanged(float rmsdB) { }
        @Override public void onBufferReceived(byte[] buffer) { }
        @Override public void onEndOfSpeech() { }
        @Override public void onEvent(int eventType, Bundle params) { }

        @Override
        public void onPartialResults(Bundle b) {
            if (activeSide == -1) return;
            partial = first(b);
            showLive();
        }

        @Override
        public void onResults(Bundle b) {
            listening = false;
            if (activeSide == -1) return;
            appendText(first(b));
            partial = "";
            badErrors = 0;
            if (holding) {
                showLive();
                // Kullanıcı hâlâ basılı tutuyor: dinlemeye devam et.
                main.post(restartRunnable);
            } else {
                finishUtterance();
            }
        }

        @Override
        public void onError(int error) {
            listening = false;
            if (activeSide == -1) return;
            if (!partial.isEmpty()) {
                appendText(partial);
                partial = "";
            }
            if (error == SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS) {
                holding = false;
                finishUtterance();
                requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO}, REQ_MIC);
                return;
            }
            if (holding) {
                boolean silence = error == SpeechRecognizer.ERROR_NO_MATCH
                        || error == SpeechRecognizer.ERROR_SPEECH_TIMEOUT;
                if (!silence) badErrors++;
                if (badErrors > 3) {
                    holding = false;
                    toast(errorText(error));
                    finishUtterance();
                } else {
                    main.removeCallbacks(restartRunnable);
                    main.postDelayed(restartRunnable, silence ? 50 : 300);
                }
            } else {
                if (acc.length() == 0 && error != SpeechRecognizer.ERROR_NO_MATCH
                        && error != SpeechRecognizer.ERROR_SPEECH_TIMEOUT
                        && error != SpeechRecognizer.ERROR_CLIENT) {
                    toast(errorText(error));
                }
                finishUtterance();
            }
        }
    };

    private static String first(Bundle b) {
        if (b == null) return "";
        ArrayList<String> list = b.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
        if (list == null || list.isEmpty() || list.get(0) == null) return "";
        return list.get(0).trim();
    }

    private void appendText(String t) {
        if (t == null || t.isEmpty()) return;
        if (acc.length() > 0) acc.append(' ');
        acc.append(t);
    }

    private void showLive() {
        if (live == null) return;
        String s = acc.toString();
        if (!partial.isEmpty()) s = s.isEmpty() ? partial : s + " " + partial;
        live.original.setText(s.isEmpty() ? "…" : s);
        scrollToBottom();
    }

    private void finishUtterance() {
        if (activeSide == -1) return;
        int side = activeSide;
        Bubble b = live;
        if (!partial.isEmpty()) appendText(partial);
        String text = acc.toString().trim();

        activeSide = -1;
        holding = false;
        listening = false;
        live = null;
        partial = "";
        main.removeCallbacks(finishTimeout);
        main.removeCallbacks(restartRunnable);
        try {
            if (recognizer != null) recognizer.cancel();
        } catch (Exception ignored) {
        }
        setMicActive(side, false);

        if (b == null) return;
        if (text.isEmpty()) {
            messages.removeView(b.root);
            if (messages.getChildCount() <= 1) emptyHint.setVisibility(View.VISIBLE);
            toast("Ses anlaşılamadı, tekrar deneyin.");
            return;
        }
        setBubbleListening(b, false);
        b.original.setText(text);
        b.translated.setText("…");
        int from = langIdx[side];
        int to = langIdx[1 - side];
        b.targetLang = to;
        translate(text, LANGS[from][L_CODE], LANGS[to][L_CODE], b);
        scrollToBottom();
    }

    private void setMicActive(int side, boolean active) {
        View mic = side == RED ? micRed : micBlue;
        View other = side == RED ? micBlue : micRed;
        View halo = side == RED ? haloRed : haloBlue;
        TextView label = side == RED ? micRedLabel : micBlueLabel;
        TextView hint = side == RED ? micRedHint : micBlueHint;
        float d = getResources().getDisplayMetrics().density;

        if (pulse != null) {
            pulse.cancel();
            pulse = null;
        }
        if (active) {
            GradientDrawable g = new GradientDrawable();
            g.setShape(GradientDrawable.OVAL);
            g.setColor(side == RED ? COLOR_RED : COLOR_BLUE);
            g.setStroke((int) (3 * d), 0xFFFFFFFF);
            mic.setBackground(g);
            mic.animate().scaleX(1.08f).scaleY(1.08f).setDuration(120).start();
            other.animate().alpha(0.35f).setDuration(120).start();
            halo.setAlpha(1f);
            pulse = ObjectAnimator.ofPropertyValuesHolder(halo,
                    PropertyValuesHolder.ofFloat(View.SCALE_X, 0.85f, 1.05f),
                    PropertyValuesHolder.ofFloat(View.SCALE_Y, 0.85f, 1.05f));
            pulse.setDuration(650);
            pulse.setRepeatCount(ValueAnimator.INFINITE);
            pulse.setRepeatMode(ValueAnimator.REVERSE);
            pulse.start();
            label.setText(LANGS[langIdx[side]][L_SPEAKING]);
            label.setTextColor(0xFFFFFFFF);
            hint.setText(LANGS[langIdx[side]][L_RELEASE]);
        } else {
            mic.setBackgroundResource(side == RED ? R.drawable.mic_red : R.drawable.mic_blue);
            mic.animate().scaleX(1f).scaleY(1f).setDuration(120).start();
            other.animate().alpha(1f).setDuration(120).start();
            halo.setAlpha(0f);
            halo.setScaleX(1f);
            halo.setScaleY(1f);
            label.setText(LANGS[langIdx[side]][L_NATIVE]);
            label.setTextColor(0xFFC9CFD8);
            hint.setText(LANGS[langIdx[side]][L_HOLD]);
        }
    }

    private String errorText(int error) {
        switch (error) {
            case SpeechRecognizer.ERROR_NETWORK:
            case SpeechRecognizer.ERROR_NETWORK_TIMEOUT:
                return "İnternet bağlantısı yok veya zayıf.";
            case SpeechRecognizer.ERROR_AUDIO:
                return "Mikrofon kullanılamıyor.";
            case SpeechRecognizer.ERROR_RECOGNIZER_BUSY:
                return "Ses tanıma meşgul, tekrar deneyin.";
            case SpeechRecognizer.ERROR_LANGUAGE_NOT_SUPPORTED:
            case SpeechRecognizer.ERROR_LANGUAGE_UNAVAILABLE:
                return "Bu dil için ses tanıma desteklenmiyor.";
            case SpeechRecognizer.ERROR_SERVER:
                return "Ses tanıma sunucusunda hata.";
            default:
                return "Ses tanınamadı, tekrar deneyin.";
        }
    }

    // ------------------------------------------------------------------ baloncuklar

    private int dp(float v) {
        return (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v, getResources().getDisplayMetrics());
    }

    private Bubble addBubble(int side) {
        emptyHint.setVisibility(View.GONE);
        boolean red = side == RED;
        Bubble b = new Bubble();
        b.side = side;

        b.root = new LinearLayout(this);
        b.root.setOrientation(LinearLayout.VERTICAL);
        b.root.setPadding(dp(14), dp(12), dp(14), dp(12));

        b.bg = new GradientDrawable();
        b.bg.setColor(red ? 0xFF1A1214 : 0xFF111826);
        float r = dp(18), s = dp(6);
        b.bg.setCornerRadii(red
                ? new float[]{r, r, r, r, r, r, s, s}
                : new float[]{r, r, r, r, s, s, r, r});
        b.root.setBackground(b.bg);

        int maxW = (int) (getResources().getDisplayMetrics().widthPixels * 0.82f) - dp(28);

        b.status = new TextView(this);
        b.status.setText("● " + LANGS[langIdx[side]][L_LISTENING]);
        b.status.setTextSize(12);
        b.status.setTypeface(Typeface.DEFAULT_BOLD);
        b.status.setLetterSpacing(0.04f);
        b.status.setTextColor(red ? 0xFFFF8A8E : 0xFF8DB6FF);
        b.status.setPadding(0, 0, 0, dp(6));
        b.root.addView(b.status);

        b.original = new TextView(this);
        b.original.setTextColor(COLOR_TEXT);
        b.original.setTextSize(16);
        b.original.setLineSpacing(0, 1.15f);
        b.original.setMaxWidth(maxW);
        b.root.addView(b.original);

        b.divider = new View(this);
        b.divider.setBackgroundColor(red ? 0xFF3A1F22 : 0xFF1C2A44);
        LinearLayout.LayoutParams dl = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(1));
        dl.topMargin = dp(10);
        dl.bottomMargin = dp(10);
        b.root.addView(b.divider, dl);

        b.translated = new TextView(this);
        b.translated.setTextColor(red ? 0xFFFF8A8E : 0xFF8DB6FF);
        b.translated.setTextSize(19);
        b.translated.setTypeface(Typeface.DEFAULT_BOLD);
        b.translated.setLineSpacing(0, 1.15f);
        b.translated.setMaxWidth(maxW);
        b.root.addView(b.translated);

        // Baloncuğa dokununca çeviri tekrar okunur.
        b.root.setOnClickListener(v -> {
            if (b.translation != null) speak(b.translation, b.targetLang, true);
        });

        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(14);
        lp.gravity = red ? Gravity.START : Gravity.END;
        messages.addView(b.root, lp);
        return b;
    }

    private void setBubbleListening(Bubble b, boolean listening) {
        int accent = b.side == RED ? COLOR_RED : COLOR_BLUE;
        int border = b.side == RED ? 0xFF3A1F22 : 0xFF1C2A44;
        b.bg.setStroke(dp(listening ? 2 : 1), listening ? accent : border);
        b.status.setVisibility(listening ? View.VISIBLE : View.GONE);
        b.divider.setVisibility(listening ? View.GONE : View.VISIBLE);
        b.translated.setVisibility(listening ? View.GONE : View.VISIBLE);
        b.original.setTextSize(listening ? 20 : 16);
    }

    private void scrollToBottom() {
        scroll.post(() -> scroll.fullScroll(View.FOCUS_DOWN));
    }

    // ------------------------------------------------------------------ çeviri (Google Translate)

    private void translate(String text, String sl, String tl, Bubble b) {
        net.execute(() -> {
            String result = null;
            try {
                result = googleTranslate(text, sl, tl);
            } catch (Exception ignored) {
            }
            final String out = result;
            main.post(() -> {
                if (out != null && !out.isEmpty()) {
                    b.translation = out;
                    b.translated.setText(out);
                    speak(out, b.targetLang, false);
                } else {
                    b.translated.setText("Çeviri yapılamadı. İnternet bağlantınızı kontrol edin.");
                    b.translated.setTextColor(COLOR_MUTED);
                }
                scrollToBottom();
            });
        });
    }

    private static String googleTranslate(String text, String sl, String tl) throws Exception {
        String url = "https://translate.googleapis.com/translate_a/single?client=gtx&dt=t"
                + "&sl=" + URLEncoder.encode(sl, "UTF-8")
                + "&tl=" + URLEncoder.encode(tl, "UTF-8")
                + "&q=" + URLEncoder.encode(text, "UTF-8");
        HttpURLConnection c = (HttpURLConnection) new URL(url).openConnection();
        try {
            c.setConnectTimeout(10000);
            c.setReadTimeout(10000);
            c.setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android) SesliCeviri/1.0");
            int code = c.getResponseCode();
            if (code != 200) throw new IOException("HTTP " + code);
            StringBuilder body = new StringBuilder();
            try (BufferedReader r = new BufferedReader(
                    new InputStreamReader(c.getInputStream(), StandardCharsets.UTF_8))) {
                String line;
                while ((line = r.readLine()) != null) body.append(line);
            }
            JSONArray root = new JSONArray(body.toString());
            JSONArray segs = root.getJSONArray(0);
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < segs.length(); i++) {
                JSONArray seg = segs.optJSONArray(i);
                if (seg != null && !seg.isNull(0)) sb.append(seg.getString(0));
            }
            return sb.toString().trim();
        } finally {
            c.disconnect();
        }
    }

    // ------------------------------------------------------------------ seslendirme

    private void speak(String text, int langIndex, boolean force) {
        if (tts == null || !ttsReady) return;
        if (!speakOn && !force) return;
        Locale loc = Locale.forLanguageTag(LANGS[langIndex][L_LOCALE]);
        int r = tts.setLanguage(loc);
        if (r == TextToSpeech.LANG_MISSING_DATA || r == TextToSpeech.LANG_NOT_SUPPORTED) {
            if (force) toast("Bu dil için sesli okuma telefonda yüklü değil.");
            return;
        }
        tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "u" + System.nanoTime());
    }

    private void toast(String s) {
        Toast.makeText(this, s, Toast.LENGTH_SHORT).show();
    }
}
