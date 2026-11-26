package com.example.englishmate.ui.ai;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import java.io.ByteArrayOutputStream;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.example.englishmate.R;
import com.example.englishmate.ai.live.AiTranslateApi;
import com.example.englishmate.ai.live.GeminiLiveClient;
import com.example.englishmate.ai.live.LiveTokenProvider;
import com.example.englishmate.util.TtsHelper;
import com.example.englishmate.util.UiUtils;
import com.google.android.material.button.MaterialButtonToggleGroup;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import com.example.englishmate.util.Constants;

public class AiTutorActivity extends AppCompatActivity implements GeminiLiveClient.Listener {
    private static final String SPEAKER_USER = "Bạn";

    private TextView tvStatus, tvMicCaption;
    private View progress, inputRow;
    private LinearLayout chatList;
    private ScrollView chatScroll;
    private View tvEmpty;

    private TextView curUserText, curNovaEnglish, curNovaVi;
    private View curNovaViRow;
    private WaveformView waveform;
    private boolean novaSpeaking = false;
    private EditText etMessage;
    private FloatingActionButton btnMic;

    private GeminiLiveClient liveClient;
    private TtsHelper tts;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    private boolean uk = true;
    private boolean voiceOn = false;
    private TextView tvVoice;
    private boolean connecting = false;
    private boolean connected = false;
    private boolean pendingMicStart = false;
    private boolean microphoneActive = false;

    private String userText = "";
    private String novaText = "";
    private boolean userTurnOpen = false;
    private boolean novaTurnOpen = false;

    private final ActivityResultLauncher<Void> takePhoto =
            registerForActivityResult(new ActivityResultContracts.TakePicturePreview(), this::onPhotoTaken);

    private final ActivityResultLauncher<String> microphonePermission =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), granted -> {
                if (granted) connect();
                else toast("Cần quyền microphone để trò chuyện bằng giọng nói.");
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ai_tutor);
        UiUtils.applyInsets(findViewById(R.id.aiTutorRoot), true);

        tvStatus = findViewById(R.id.tvStatus);
        chatList = findViewById(R.id.chatList);
        chatScroll = findViewById(R.id.chatScroll);
        tvEmpty = findViewById(R.id.tvEmpty);
        tvMicCaption = findViewById(R.id.tvMicCaption);
        progress = findViewById(R.id.progress);
        waveform = findViewById(R.id.waveform);
        inputRow = findViewById(R.id.inputRow);
        etMessage = findViewById(R.id.etMessage);
        btnMic = findViewById(R.id.btnMic);
        tts = new TtsHelper(this);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        findViewById(R.id.btnExercise).setOnClickListener(v ->
                startActivity(new Intent(this, AiExerciseActivity.class)));

        ((MaterialButtonToggleGroup) findViewById(R.id.toggleAccent))
                .addOnButtonCheckedListener((group, checkedId, isChecked) -> {
                    if (!isChecked) return;
                    uk = checkedId == R.id.btnUk;
                    tts.setUk(uk);
                    if (connected && liveClient != null) {
                        liveClient.sendText("From now on, speak with a "
                                + (uk ? "British" : "American") + " English accent.");
                    }
                });

        tvVoice = findViewById(R.id.tvVoice);
        updateVoiceChip();
        tvVoice.setOnClickListener(v -> {
            voiceOn = !voiceOn;
            if (liveClient != null) liveClient.setVoiceEnabled(voiceOn);
            if (!voiceOn) {
                novaSpeaking = false;
                waveform.setActive(microphoneActive);
            }
            updateVoiceChip();
            toast(voiceOn ? "Đã bật giọng đọc của AI." : "Đã tắt giọng đọc. Bấm loa trên từng tin nhắn để nghe lại.");
        });

        btnMic.setOnClickListener(v -> onMicClicked());
        findViewById(R.id.btnKeyboard).setOnClickListener(v -> inputRow.setVisibility(
                inputRow.getVisibility() == View.VISIBLE ? View.GONE : View.VISIBLE));
        findViewById(R.id.btnCamera).setOnClickListener(v -> {
            if (!connected || liveClient == null) {
                toast("Hãy nhấn micro để kết nối với Nova trước, rồi chụp ảnh để hỏi.");
                return;
            }
            try {
                takePhoto.launch(null);
            } catch (Exception ex) {
                toast("Không mở được camera trên thiết bị này.");
            }
        });
        findViewById(R.id.btnSend).setOnClickListener(v -> sendTyped());
        etMessage.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEND) {
                sendTyped();
                return true;
            }
            return false;
        });
        findViewById(R.id.cardSug1).setOnClickListener(v ->
                sendPrompt("Suggest famous museums", "Suggest famous museums in London."));
        findViewById(R.id.cardSug2).setOnClickListener(v ->
                sendPrompt("How to ask for train tickets?", "How do I ask for train tickets at a station?"));
        findViewById(R.id.cardSug3).setOnClickListener(v ->
                sendPrompt("Correct my last sentence",
                        "Please correct my last sentence and briefly explain the mistakes in Vietnamese."));
        String aiContext = getIntent().getStringExtra(Constants.EXTRA_AI_CONTEXT);
        if (aiContext != null && !aiContext.isEmpty()) {
            inputRow.setVisibility(View.VISIBLE);
            etMessage.setText(aiContext);
            etMessage.setSelection(etMessage.length());
        }
    }

    private void onMicClicked() {
        if (connecting) {
            toast("Đang kết nối với Nova, vui lòng đợi...");
        } else if (!connected) {
            pendingMicStart = true;
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO)
                    == PackageManager.PERMISSION_GRANTED) connect();
            else microphonePermission.launch(Manifest.permission.RECORD_AUDIO);
        } else if (microphoneActive) {
            liveClient.stopMicrophone();
        } else {
            liveClient.startMicrophone();
        }
    }

    private void connect() {
        connecting = true;
        setLoading(true, "Đang thiết lập phiên AI...");
        executor.execute(() -> {
            try {
                LiveTokenProvider.LiveToken token = new LiveTokenProvider().requestToken();
                runOnUiThread(() -> {
                    if (isFinishing() || isDestroyed()) return;
                    liveClient = new GeminiLiveClient(this);
                    liveClient.setVoiceEnabled(voiceOn);
                    liveClient.connect(token.token, token.model, uk);
                });
            } catch (Exception ex) {
                runOnUiThread(() -> {
                    if (isFinishing() || isDestroyed()) return;
                    resetConnection();
                    tvStatus.setText("Không thể kết nối");
                    toast(ex.getMessage() == null
                            ? "Không kết nối được backend. Kiểm tra địa chỉ trong ApiConfig." : ex.getMessage());
                });
            }
        });
    }

    private void resetConnection() {
        connecting = false;
        connected = false;
        pendingMicStart = false;
        setMicActive(false);
        setLoading(false, null);
        if (liveClient != null) {
            liveClient.close();
            liveClient = null;
        }
    }

    private void sendTyped() {
        String text = etMessage.getText().toString().trim();
        if (text.isEmpty()) {
            toast("Bạn chưa nhập nội dung.");
            return;
        }
        if (sendToNova(text)) {
            showUserLine(text);
            etMessage.setText("");
        }
    }

    private void sendPrompt(String label, String prompt) {
        if (sendToNova(prompt)) showUserLine(label);
    }

    private boolean sendToNova(String text) {
        if (!connected || liveClient == null) {
            toast("Hãy nhấn micro để kết nối với Nova trước.");
            return false;
        }
        liveClient.sendText(text);
        novaTurnOpen = false;
        userTurnOpen = false;
        return true;
    }

    private void showUserLine(String text) {
        addUserBubble(text);
    }

    private TextView addUserBubble(String text) {
        hideEmpty();
        View v = LayoutInflater.from(this).inflate(R.layout.item_chat_user, chatList, false);
        TextView tv = v.findViewById(R.id.tvUserText);
        tv.setText(text);
        chatList.addView(v);
        scrollToBottom();
        return tv;
    }

    private void addNovaBubble() {
        hideEmpty();
        View v = LayoutInflater.from(this).inflate(R.layout.item_chat_nova, chatList, false);
        final TextView english = v.findViewById(R.id.tvEnglish);
        english.setText("...");
        curNovaEnglish = english;
        curNovaVi = v.findViewById(R.id.tvVi);
        curNovaViRow = v.findViewById(R.id.viRow);
        v.findViewById(R.id.btnSpeak).setOnClickListener(x -> {
            tts.setUk(uk);
            String t = speakableEnglish(english.getText().toString());
            if (t.isEmpty()) toast("Chưa có câu tiếng Anh nào để nghe lại.");
            else if (!tts.speak(t)) toast("Thiết bị chưa sẵn sàng giọng đọc tiếng Anh.");
        });
        chatList.addView(v);
        scrollToBottom();
    }

    private static String speakableEnglish(String raw) {
        String cleaned = raw.replaceAll("[*_#`>~|\\[\\]()]", " ")
                .replaceAll("[\\p{So}\\p{Cs}]", " ");
        StringBuilder out = new StringBuilder();
        for (String part : cleaned.split("(?<=[.!?:;])\\s+|\\n+")) {
            String sentence = part.trim();
            if (sentence.isEmpty() || "...".equals(sentence)) continue;
            if (sentence.matches(".*[ăâđêôơưĂÂĐÊÔƠƯàáảãạằắẳẵặầấẩẫậèéẻẽẹềếểễệìíỉĩịòóỏõọồốổỗộờớởỡợùúủũụừứửữựỳýỷỹỵ].*")) {
                continue;
            }
            out.append(sentence).append(' ');
        }
        return out.toString().trim();
    }

    private void updateVoiceChip() {
        tvVoice.setText(voiceOn ? "Giọng AI: Bật" : "Giọng AI: Tắt");
        tvVoice.setAlpha(voiceOn ? 1f : 0.6f);
    }

    private void hideEmpty() {
        if (tvEmpty != null) {
            chatList.removeView(tvEmpty);
            tvEmpty = null;
        }
    }

    private void scrollToBottom() {
        chatScroll.post(() -> chatScroll.fullScroll(View.FOCUS_DOWN));
    }

    @Override
    public void onStatus(String status) {
        runOnUiThread(() -> {
            if (isFinishing() || isDestroyed()) return;
            if (status.startsWith("Đã kết nối")) {
                connecting = false;
                connected = true;
                setLoading(false, "Online • Đã kết nối");
                if (pendingMicStart && liveClient != null) {
                    pendingMicStart = false;
                    liveClient.startMicrophone();
                }
            } else if (status.startsWith("Đang nghe")) {
                setMicActive(true);
                tvStatus.setText("Đang nghe bạn nói...");
            } else if (status.startsWith("Đã tạm dừng")) {
                setMicActive(false);
                tvStatus.setText("Online • Đã kết nối");
            } else if (status.startsWith("Đã ngắt kết nối")) {
                resetConnection();
                tvStatus.setText("Đã ngắt • Nhấn micro để nối lại");
            } else {
                tvStatus.setText(status);
            }
        });
    }

    @Override
    public void onTranscript(String speaker, String text) {
        runOnUiThread(() -> {
            if (isFinishing() || isDestroyed() || text == null || text.trim().isEmpty()) return;
            if (SPEAKER_USER.equals(speaker)) {
                if (!userTurnOpen) {
                    userTurnOpen = true;
                    userText = "";
                    curUserText = addUserBubble("...");
                }
                userText = merge(userText, text);
                curUserText.setText(userText.trim());
                scrollToBottom();
            } else {
                if (!novaTurnOpen) {
                    novaTurnOpen = true;
                    novaText = "";
                    addNovaBubble();
                }
                novaText = merge(novaText, text);
                curNovaEnglish.setText(novaText.trim());
                scrollToBottom();
                novaSpeaking = voiceOn;
                waveform.setActive(voiceOn || microphoneActive);
            }
        });
    }

    @Override
    public void onTranscriptComplete() {
        runOnUiThread(() -> {
            if (isFinishing() || isDestroyed()) return;
            userTurnOpen = false;
            novaTurnOpen = false;
            novaSpeaking = false;
            waveform.setActive(microphoneActive);
            String finished = novaText.trim();
            if (finished.isEmpty()) return;
            translate(finished, curNovaVi, curNovaViRow);
        });
    }

    @Override
    public void onError(String message) {
        runOnUiThread(() -> {
            if (isFinishing() || isDestroyed()) return;
            resetConnection();
            tvStatus.setText("Có lỗi • Nhấn micro thử lại");
            toast(message);
        });
    }

    private void translate(String english, TextView viView, View viRow) {
        if (viView == null || viRow == null) return;
        viView.setText("Đang dịch...");
        viRow.setVisibility(View.VISIBLE);
        scrollToBottom();
        executor.execute(() -> {
            String vi = null;
            try {
                vi = new AiTranslateApi().translate(english);
            } catch (Exception ignored) {
            }
            final String result = vi;
            runOnUiThread(() -> {
                if (isFinishing() || isDestroyed()) return;
                boolean ok = result != null && !result.trim().isEmpty();
                viView.setText(ok ? result.trim()
                        : "Chưa dịch được lúc này (có thể Gemini hết hạn mức).");
                scrollToBottom();
            });
        });
    }

    private void setLoading(boolean loading, String status) {
        progress.setVisibility(loading ? View.VISIBLE : View.INVISIBLE);
        if (status != null) tvStatus.setText(status);
    }

    private void setMicActive(boolean active) {
        microphoneActive = active;
        waveform.setActive(active || novaSpeaking);
        int color = ContextCompat.getColor(this, active ? R.color.ai_wrong : R.color.ai_primary);
        btnMic.setBackgroundTintList(ColorStateList.valueOf(color));
        tvMicCaption.setText(active ? "Đang nghe • Nhấn để dừng" : "Nhấn micro để nói");
    }

    private static String merge(String current, String incoming) {
        if (incoming.equals(current)) return current;
        if (!current.isEmpty() && incoming.startsWith(current)) return incoming;
        if (current.isEmpty()) return incoming;
        if (incoming.trim().length() >= 8 && current.endsWith(incoming)) return current;
        char last = current.charAt(current.length() - 1);
        char first = incoming.charAt(0);
        boolean needSpace = !Character.isWhitespace(last) && Character.isLetterOrDigit(first);
        return current + (needSpace ? " " : "") + incoming;
    }

    private void onPhotoTaken(Bitmap bitmap) {
        if (bitmap == null) return;
        if (!connected || liveClient == null) {
            toast("Phiên với Nova đã đóng. Hãy nhấn micro để kết nối lại.");
            return;
        }
        int max = 768;
        Bitmap scaled = bitmap;
        if (Math.max(bitmap.getWidth(), bitmap.getHeight()) > max) {
            float ratio = (float) max / Math.max(bitmap.getWidth(), bitmap.getHeight());
            scaled = Bitmap.createScaledBitmap(bitmap,
                    Math.max(1, Math.round(bitmap.getWidth() * ratio)),
                    Math.max(1, Math.round(bitmap.getHeight() * ratio)), true);
        }
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        scaled.compress(Bitmap.CompressFormat.JPEG, 80, out);
        novaTurnOpen = false;
        userTurnOpen = false;
        liveClient.sendImage(out.toByteArray(),
                "I just took a photo. Please read any English text you can see, explain what it means "
                        + "in simple English, then give me a short Vietnamese explanation and one new word to practise.");
        showUserLine("[Ảnh] Nhờ Nova đọc và giải thích");
    }

    private void toast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
    }

    @Override
    protected void onStop() {
        if (microphoneActive && liveClient != null) liveClient.stopMicrophone();
        super.onStop();
    }

    @Override
    protected void onDestroy() {
        if (liveClient != null) {
            liveClient.close();
            liveClient = null;
        }
        if (tts != null) tts.shutdown();
        executor.shutdownNow();
        super.onDestroy();
    }
}
