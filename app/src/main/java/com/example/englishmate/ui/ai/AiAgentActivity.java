package com.example.englishmate.ui.ai;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.englishmate.R;
import com.example.englishmate.ai.agent.AgentApi;
import com.example.englishmate.ai.agent.AgentTools;
import com.example.englishmate.util.UiUtils;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * AI AGENT: vòng lặp  Quan sát -> Suy luận -> Gọi tool -> Quan sát ... -> Trả lời.
 *
 *  1. Gửi hội thoại lên backend (Spring Boot -> Gemini function calling).
 *  2. Nếu model trả về functionCall: chạy tool trên máy (AgentTools -> ContentResolver ->
 *     EnglishMateProvider), gắn kết quả vào hội thoại rồi gọi lại backend.
 *  3. Lặp đến khi model trả lời bằng văn bản (tối đa MAX_STEPS vòng để tránh lặp vô hạn).
 */
public class AiAgentActivity extends AppCompatActivity {

    private static final int MAX_STEPS = 8;

    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final AgentApi api = new AgentApi();
    private AgentTools tools;

    /** Toàn bộ hội thoại ở định dạng Gemini; giữ nguyên các part model trả về (có cả thoughtSignature). */
    private final JsonArray contents = new JsonArray();

    private LinearLayout chatContainer;
    private ScrollView scrollChat;
    private EditText etInput;
    private ProgressBar progress;
    private View btnSend;
    private boolean busy = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ai_agent);
        UiUtils.applyInsets(findViewById(R.id.aiAgentRoot), true);

        tools = new AgentTools(this);
        chatContainer = findViewById(R.id.chatContainer);
        scrollChat = findViewById(R.id.scrollChat);
        etInput = findViewById(R.id.etInput);
        progress = findViewById(R.id.progress);
        btnSend = findViewById(R.id.btnSend);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        findViewById(R.id.btnReset).setOnClickListener(v -> resetChat());
        btnSend.setOnClickListener(v -> sendFromInput());
        etInput.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEND) { sendFromInput(); return true; }
            return false;
        });
        bindChip(R.id.chipWeak, "Hãy phân tích điểm yếu của mình dựa trên lịch sử làm bài và tiến độ học.");
        bindChip(R.id.chipReview, "Chọn 5 từ mình chưa thuộc để ôn hôm nay và đánh dấu yêu thích giúp mình.");
        bindChip(R.id.chipAdd, "Thêm từ 'resilient' vào sổ từ của mình, kèm nghĩa và ví dụ.");

        showGreeting();
        // Nếu được mở từ một bài học (ví dụ nút Hỏi AI trong Ngữ pháp),
        // tự gửi câu hỏi kèm ngữ cảnh để người học vào thẳng cuộc hội thoại.
        String initialContext = getIntent().getStringExtra(com.example.englishmate.util.Constants.EXTRA_AI_CONTEXT);
        if (initialContext != null && !initialContext.trim().isEmpty()) {
            getIntent().removeExtra(com.example.englishmate.util.Constants.EXTRA_AI_CONTEXT);
            etInput.post(() -> send(initialContext.trim()));
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdownNow();
    }

    // ------------------------------------------------------------------ UI
    private void bindChip(int id, String prompt) {
        findViewById(id).setOnClickListener(v -> send(prompt));
    }

    private void showGreeting() {
        addAgentBubble("Xin chào! Mình là trợ lý học tập của EnglishMate. Mình có thể xem tiến độ, "
                + "lịch sử làm bài và kho từ vựng của bạn, rồi tự động tìm từ cần ôn, đánh dấu yêu thích "
                + "hoặc thêm từ mới. Bạn muốn làm gì hôm nay?");
    }

    private void resetChat() {
        if (busy) return;
        while (contents.size() > 0) contents.remove(0);
        chatContainer.removeAllViews();
        showGreeting();
    }

    private void sendFromInput() {
        String text = etInput.getText().toString().trim();
        if (text.isEmpty()) return;
        etInput.setText("");
        send(text);
    }

    private void addUserBubble(String text) {
        View v = LayoutInflater.from(this).inflate(R.layout.item_chat_user, chatContainer, false);
        ((TextView) v.findViewById(R.id.tvUserText)).setText(text);
        chatContainer.addView(v);
        scrollToBottom();
    }

    private void addAgentBubble(String text) {
        View v = LayoutInflater.from(this).inflate(R.layout.item_chat_nova, chatContainer, false);
        ((TextView) v.findViewById(R.id.tvEnglish)).setText(cleanMarkdown(text));
        v.findViewById(R.id.btnSpeak).setVisibility(View.GONE);
        chatContainer.addView(v);
        scrollToBottom();
    }

    /** Dòng nhỏ cho thấy agent đang gọi tool nào (giúp demo "agent tự hành động"). */
    private void addToolLine(String text) {
        TextView t = new TextView(this);
        t.setText(text);
        t.setTextSize(12);
        t.setTextColor(getResources().getColor(R.color.ai_muted, getTheme()));
        float d = getResources().getDisplayMetrics().density;
        t.setPadding((int) (40 * d), (int) (2 * d), 0, (int) (2 * d));
        chatContainer.addView(t);
        scrollToBottom();
    }

    private void scrollToBottom() {
        scrollChat.post(() -> scrollChat.fullScroll(View.FOCUS_DOWN));
    }

    private void setBusy(boolean b) {
        busy = b;
        progress.setVisibility(b ? View.VISIBLE : View.INVISIBLE);
        btnSend.setEnabled(!b);
    }

    private static String cleanMarkdown(String s) {
        return s.replace("**", "").replace("__", "").replaceAll("(?m)^\\s*\\* ", "• ");
    }

    // ------------------------------------------------------------------ agent loop
    private void send(String text) {
        if (busy) return;
        addUserBubble(text);
        setBusy(true);

        JsonObject userContent = new JsonObject();
        userContent.addProperty("role", "user");
        JsonArray parts = new JsonArray();
        JsonObject p = new JsonObject();
        p.addProperty("text", text);
        parts.add(p);
        userContent.add("parts", parts);
        final int checkpoint = contents.size();
        contents.add(userContent);

        executor.execute(() -> runAgentLoop(checkpoint));
    }

    /** Chạy trên luồng nền. Khi lỗi, cắt hội thoại về `checkpoint` để lần sau không bị hỏng lịch sử. */
    private void runAgentLoop(int checkpoint) {
        try {
            for (int step = 0; step < MAX_STEPS; step++) {
                JsonObject modelContent = api.step(contents);
                JsonArray parts = modelContent.has("parts") && modelContent.get("parts").isJsonArray()
                        ? modelContent.getAsJsonArray("parts") : new JsonArray();
                if (parts.size() == 0) throw new java.io.IOException("Agent trả lời rỗng, hãy thử lại.");
                contents.add(modelContent);

                List<JsonObject> calls = new ArrayList<>();
                StringBuilder text = new StringBuilder();
                for (JsonElement e : parts) {
                    JsonObject part = e.getAsJsonObject();
                    if (part.has("functionCall")) calls.add(part.getAsJsonObject("functionCall"));
                    else if (part.has("text") && !part.has("thought")) text.append(part.get("text").getAsString());
                }

                if (calls.isEmpty()) {
                    final String answer = text.toString().trim();
                    runOnUiThread(() -> {
                        addAgentBubble(answer.isEmpty() ? "(Agent không có lời nhắn.)" : answer);
                        setBusy(false);
                    });
                    return;
                }

                // Chạy tất cả tool được yêu cầu rồi trả kết quả trong MỘT lượt "user"
                JsonArray responseParts = new JsonArray();
                for (JsonObject call : calls) {
                    String name = call.get("name").getAsString();
                    JsonObject args = call.has("args") && call.get("args").isJsonObject()
                            ? call.getAsJsonObject("args") : new JsonObject();
                    runOnUiThread(() -> addToolLine("⚙ Đang dùng công cụ: " + name + describeArgs(args)));

                    JsonObject result = tools.execute(name, args);

                    JsonObject fr = new JsonObject();
                    fr.addProperty("name", name);
                    fr.add("response", result);
                    JsonObject frPart = new JsonObject();
                    frPart.add("functionResponse", fr);
                    responseParts.add(frPart);
                }
                JsonObject toolContent = new JsonObject();
                toolContent.addProperty("role", "user");
                toolContent.add("parts", responseParts);
                contents.add(toolContent);
            }
            throw new java.io.IOException("Agent chạy quá " + MAX_STEPS + " bước, đã dừng để tránh lặp.");
        } catch (Exception e) {
            while (contents.size() > checkpoint) contents.remove(contents.size() - 1);
            final String msg = e.getMessage() == null ? "Không kết nối được agent." : e.getMessage();
            runOnUiThread(() -> {
                addAgentBubble("Xin lỗi, có lỗi: " + msg);
                setBusy(false);
            });
        }
    }

    private static String describeArgs(JsonObject args) {
        if (args.size() == 0) return "";
        String s = args.toString();
        return " " + (s.length() > 80 ? s.substring(0, 80) + "…" : s);
    }
}