package com.example.englishmate.ui.ai;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.example.englishmate.R;
import com.example.englishmate.ai.exercise.AiExercise;
import com.example.englishmate.ai.exercise.AiExerciseApi;
import com.example.englishmate.ai.exercise.AiProgressStore;
import com.example.englishmate.util.TtsHelper;
import com.example.englishmate.util.UiUtils;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.button.MaterialButtonToggleGroup;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.materialswitch.MaterialSwitch;
import com.google.android.material.progressindicator.CircularProgressIndicator;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.google.android.material.slider.Slider;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class AiExerciseActivity extends AppCompatActivity {
    private static final String[] TOPIC_TITLE = {
            "Từ vựng công sở", "Ngữ pháp", "Luyện nghe phản xạ", "Giao tiếp nhà hàng"};
    private static final String[] TOPIC_SUB = {
            "Email, họp, thương lượng", "Các thì, câu điều kiện, so sánh", "Tốc độ chuẩn bản xứ", "Tình huống thực tế"};
    private static final int[] TOPIC_ICON = {
            R.drawable.ic_ai_building, R.drawable.ic_ai_spellcheck,
            R.drawable.ic_ai_headphones, R.drawable.ic_ai_restaurant};
    private static final String[] TOPIC_AI = {
            "Business vocabulary for the workplace (emails, meetings, negotiation)",
            "English grammar: a mix of tenses, conditionals, comparisons, articles and prepositions (not only one tense)",
            "Everyday listening and quick-reaction English",
            "Restaurant conversation"};
    private static final String[] TOPIC_KIND = {"Từ vựng", "Ngữ pháp", "Nghe hiểu", "Giao tiếp"};

    private static final String[] FORMAT_KEY = {
            AiExercise.MCQ, AiExercise.FILL, AiExercise.DICTATION, AiExercise.ORDER};
    private static final String[] FORMAT_TITLE = {
            "Trắc nghiệm 4 đáp án", "Điền từ vào chỗ trống", "Nghe chép chính tả", "Sắp xếp câu"};
    private static final String[] FORMAT_SUB = {
            "Luyện nhận diện từ & phản xạ nhanh", "Ghi nhớ cách viết & biến thể ngữ pháp",
            "Tăng cường thính giác và chính tả ngữ cảnh", "Nắm vững cấu trúc câu phức tạp"};
    private static final int[] FORMAT_ICON = {
            R.drawable.ic_ai_checklist, R.drawable.ic_ai_edit_note,
            R.drawable.ic_ai_headphones, R.drawable.ic_ai_swap};

    private static final String[] LEVELS = {"A1", "B1", "B2", "C1"};
    private static final int[] LEVEL_IDS = {R.id.lvA1, R.id.lvB1, R.id.lvB2, R.id.lvC1};
    private static final String[] LETTERS = {"A", "B", "C", "D"};

    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable tick = new Runnable() {
        @Override
        public void run() {
            if (!timerRunning) return;
            tvTimer.setText(format((SystemClock.elapsedRealtime() - startedAt) / 1000));
            handler.postDelayed(this, 1000);
        }
    };

    private View setupRoot, quizRoot, resultRoot;
    private final View[] topicItems = new View[4];
    private final View[] formatItems = new View[4];
    private final MaterialCardView[] optionCards = new MaterialCardView[4];
    private MaterialButtonToggleGroup groupLevel;
    private Slider slider;
    private MaterialSwitch swFocus;
    private MaterialButton btnGenerate, btnNext, btnRetryWrong, btnPlayBig;
    private View progressGenerate, mcqContainer, textContainer, orderContainer, btnSpeak;
    private LinearProgressIndicator progressQuiz;
    private TextView tvCount, tvProgress, tvTimer, tvQuestion, tvSubPrompt, tvInstruction,
            tvEmoji, tvFeedback, tvFilter, tvFocusSub;
    private EditText etAnswer;
    private FlowLayout orderAnswer, orderBank;

    private AiProgressStore store;
    private TtsHelper tts;
    private int topicIndex = 0;
    private int formatIndex = 0;
    private AiExercise exercise;
    private String[] given;
    private boolean[] correct;
    private boolean[] answered;
    private int index;
    private boolean checked;
    private long startedAt;
    private boolean timerRunning;
    private boolean onlyWrong;
    private boolean generating;
    private final List<String> orderPicked = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ai_exercise);
        UiUtils.applyInsets(findViewById(R.id.aiExerciseRoot), true);

        store = new AiProgressStore(this);
        tts = new TtsHelper(this);
        setupRoot = findViewById(R.id.setupRoot);
        quizRoot = findViewById(R.id.quizRoot);
        resultRoot = findViewById(R.id.resultRoot);

        bindSetup();
        bindQuiz();
        bindResult();
        selectTopic(0);
        selectFormat(0);
        showState(setupRoot);

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (quizRoot.getVisibility() == View.VISIBLE) confirmExitQuiz();
                else if (resultRoot.getVisibility() == View.VISIBLE) showState(setupRoot);
                else finish();
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshFocusHint();
    }

    private void bindSetup() {
        findViewById(R.id.btnBackSetup).setOnClickListener(v ->
                getOnBackPressedDispatcher().onBackPressed());
        LayoutInflater inflater = getLayoutInflater();

        LinearLayout row1 = findViewById(R.id.topicRow1);
        LinearLayout row2 = findViewById(R.id.topicRow2);
        for (int i = 0; i < 4; i++) {
            final int pos = i;
            LinearLayout parent = i < 2 ? row1 : row2;
            View item = inflater.inflate(R.layout.item_ai_topic, parent, false);
            LinearLayout.LayoutParams lp = (LinearLayout.LayoutParams) item.getLayoutParams();
            if (i % 2 == 0) lp.setMarginEnd(dp(5)); else lp.setMarginStart(dp(5));
            ((ImageView) item.findViewById(R.id.imgIcon)).setImageResource(TOPIC_ICON[i]);
            ((TextView) item.findViewById(R.id.tvTitle)).setText(TOPIC_TITLE[i]);
            ((TextView) item.findViewById(R.id.tvSub)).setText(TOPIC_SUB[i]);
            item.setOnClickListener(v -> selectTopic(pos));
            parent.addView(item);
            topicItems[i] = item;
        }

        LinearLayout formatList = findViewById(R.id.formatList);
        for (int i = 0; i < 4; i++) {
            final int pos = i;
            View item = inflater.inflate(R.layout.item_ai_format, formatList, false);
            ((ImageView) item.findViewById(R.id.imgIcon)).setImageResource(FORMAT_ICON[i]);
            ((TextView) item.findViewById(R.id.tvTitle)).setText(FORMAT_TITLE[i]);
            ((TextView) item.findViewById(R.id.tvSub)).setText(FORMAT_SUB[i]);
            item.setOnClickListener(v -> selectFormat(pos));
            formatList.addView(item);
            formatItems[i] = item;
        }

        groupLevel = findViewById(R.id.groupLevel);
        slider = findViewById(R.id.sliderCount);
        swFocus = findViewById(R.id.swFocus);
        tvCount = findViewById(R.id.tvCount);
        tvFocusSub = findViewById(R.id.tvFocusSub);
        progressGenerate = findViewById(R.id.progressGenerate);
        btnGenerate = findViewById(R.id.btnGenerate);

        slider.addOnChangeListener((s, value, fromUser) -> updateCountLabel((int) value));
        updateCountLabel((int) slider.getValue());
        btnGenerate.setOnClickListener(v -> generate());
    }

    private void updateCountLabel(int count) {
        int minutes = Math.round(count * 0.4f);
        tvCount.setText(count + " câu (~" + minutes + " phút)");
    }

    private void refreshFocusHint() {
        int n = store.mistakes().size();
        tvFocusSub.setText(n == 0
                ? "Chưa có lỗi nào được lưu. Làm một bài để bắt đầu."
                : "Dựa trên " + n + " lỗi gần nhất của bạn");
    }

    private void paintSelectable(View item, boolean selected) {
        MaterialCardView card = (MaterialCardView) item;
        card.setCardBackgroundColor(ContextCompat.getColor(this,
                selected ? R.color.ai_primary : R.color.ai_surface));
        card.setStrokeColor(ContextCompat.getColor(this,
                selected ? R.color.ai_primary : R.color.ai_stroke));
        ((TextView) item.findViewById(R.id.tvTitle)).setTextColor(ContextCompat.getColor(this,
                selected ? R.color.ai_on_primary : R.color.ai_ink));
        ((TextView) item.findViewById(R.id.tvSub)).setTextColor(ContextCompat.getColor(this,
                selected ? R.color.ai_on_hero_soft : R.color.ai_muted));
        View check = item.findViewById(R.id.imgCheck);
        if (check != null) check.setVisibility(selected ? View.VISIBLE : View.INVISIBLE);
    }

    private void selectTopic(int pos) {
        topicIndex = pos;
        for (int i = 0; i < 4; i++) paintSelectable(topicItems[i], i == pos);
    }

    private void selectFormat(int pos) {
        formatIndex = pos;
        for (int i = 0; i < 4; i++) paintSelectable(formatItems[i], i == pos);
    }

    private void generate() {
        if (generating) return;
        int checkedId = groupLevel.getCheckedButtonId();
        String level = "B1";
        for (int i = 0; i < LEVEL_IDS.length; i++) if (LEVEL_IDS[i] == checkedId) level = LEVELS[i];
        final String topic = TOPIC_AI[topicIndex];
        final String type = TOPIC_KIND[topicIndex];
        final String format = FORMAT_KEY[formatIndex];
        final String selectedLevel = level;
        final int count = (int) slider.getValue();
        final boolean focus = swFocus.isChecked();
        final List<String> weak = focus ? store.mistakes() : new ArrayList<>();

        setGenerating(true);
        executor.execute(() -> {
            try {
                AiExercise result = new AiExerciseApi().generate(
                        topic, selectedLevel, type, format, count, focus, weak);
                List<AiExercise.Question> valid = new ArrayList<>();
                for (AiExercise.Question q : result.questions) {
                    if (q != null && q.isValid()) valid.add(q);
                }
                if (valid.isEmpty()) throw new java.io.IOException("AI chưa tạo được câu hỏi hợp lệ.");
                result.questions = valid;
                runOnUiThread(() -> {
                    if (isFinishing() || isDestroyed()) return;
                    setGenerating(false);
                    startQuiz(result);
                });
            } catch (Exception ex) {
                runOnUiThread(() -> {
                    if (isFinishing() || isDestroyed()) return;
                    setGenerating(false);
                    btnGenerate.setText("Thử tạo lại");
                    Toast.makeText(this, ex.getMessage() == null
                            ? "Không thể tạo bài tập. Kiểm tra backend và địa chỉ trong ApiConfig."
                            : ex.getMessage(), Toast.LENGTH_LONG).show();
                });
            }
        });
    }

    private void setGenerating(boolean on) {
        generating = on;
        btnGenerate.setEnabled(!on);
        if (on) btnGenerate.setText("AI đang tạo câu hỏi...");
        else btnGenerate.setText("Tạo bài tập ngay (AI Powered)");
        progressGenerate.setVisibility(on ? View.VISIBLE : View.INVISIBLE);
    }

    private void bindQuiz() {
        tvProgress = findViewById(R.id.tvProgress);
        tvTimer = findViewById(R.id.tvTimer);
        tvQuestion = findViewById(R.id.tvQuestion);
        tvSubPrompt = findViewById(R.id.tvSubPrompt);
        tvInstruction = findViewById(R.id.tvInstruction);
        tvEmoji = findViewById(R.id.tvEmoji);
        tvFeedback = findViewById(R.id.tvFeedback);
        progressQuiz = findViewById(R.id.progressQuiz);
        btnNext = findViewById(R.id.btnNext);
        btnSpeak = findViewById(R.id.btnSpeak);
        btnPlayBig = findViewById(R.id.btnPlayBig);
        mcqContainer = findViewById(R.id.mcqContainer);
        textContainer = findViewById(R.id.textContainer);
        orderContainer = findViewById(R.id.orderContainer);
        etAnswer = findViewById(R.id.etAnswer);
        orderAnswer = findViewById(R.id.orderAnswer);
        orderBank = findViewById(R.id.orderBank);

        int[] slots = {R.id.slotA, R.id.slotB, R.id.slotC, R.id.slotD};
        for (int i = 0; i < 4; i++) {
            final int pos = i;
            ViewGroup slot = findViewById(slots[i]);
            optionCards[i] = (MaterialCardView) getLayoutInflater()
                    .inflate(R.layout.item_ai_option, slot, false);
            slot.addView(optionCards[i]);
            ((TextView) optionCards[i].findViewById(R.id.tvLetter)).setText(LETTERS[i]);
            optionCards[i].setOnClickListener(v -> onPick(pos));
        }

        findViewById(R.id.btnBackQuiz).setOnClickListener(v -> confirmExitQuiz());
        btnSpeak.setOnClickListener(v -> speakCurrent());
        btnPlayBig.setOnClickListener(v -> speakCurrent());
        findViewById(R.id.btnOrderReset).setOnClickListener(v -> {
            if (!checked) buildOrder(exercise.questions.get(index));
        });
        btnNext.setOnClickListener(v -> onNextClicked());
    }

    private void startQuiz(AiExercise ex) {
        exercise = ex;
        int n = ex.questions.size();
        given = new String[n];
        correct = new boolean[n];
        answered = new boolean[n];
        index = 0;
        startedAt = SystemClock.elapsedRealtime();
        timerRunning = true;
        handler.removeCallbacks(tick);
        handler.post(tick);
        showState(quizRoot);
        showQuestion();
        if (ex.fallback) {
            Toast.makeText(this, "Gemini đang hết hạn mức hoặc quá tải nên app dùng bộ câu hỏi dự phòng, "
                    + "không bám theo chủ đề bạn chọn. Hãy thử tạo lại sau ít phút.", Toast.LENGTH_LONG).show();
        }
    }

    private void showQuestion() {
        AiExercise.Question q = exercise.questions.get(index);
        String kind = q.kind();
        int total = answered.length;
        checked = false;

        tvProgress.setText("Câu " + (index + 1) + "/" + total);
        progressQuiz.setProgress((index + 1) * 100 / total);
        tvFeedback.setVisibility(View.GONE);
        tvSubPrompt.setText("");

        mcqContainer.setVisibility(AiExercise.MCQ.equals(kind) ? View.VISIBLE : View.GONE);
        textContainer.setVisibility(AiExercise.FILL.equals(kind) || AiExercise.DICTATION.equals(kind)
                ? View.VISIBLE : View.GONE);
        orderContainer.setVisibility(AiExercise.ORDER.equals(kind) ? View.VISIBLE : View.GONE);
        btnSpeak.setVisibility(AiExercise.ORDER.equals(kind) ? View.INVISIBLE : View.VISIBLE);
        btnNext.setText(AiExercise.MCQ.equals(kind) ? nextLabel() : "Kiểm tra");
        btnNext.setEnabled(!AiExercise.MCQ.equals(kind));

        String emoji = q.emoji == null || q.emoji.trim().isEmpty() ? null : q.emoji.trim();
        switch (kind) {
            case AiExercise.FILL:
                tvEmoji.setText(emoji != null ? emoji : "✏️");
                tvInstruction.setText("ĐIỀN TỪ CÒN THIẾU");
                tvQuestion.setText(q.prompt);
                tvSubPrompt.setText("Nhập từ hoặc cụm từ phù hợp vào chỗ trống");
                prepareTextInput(false);
                break;
            case AiExercise.DICTATION:
                tvEmoji.setText(emoji != null ? emoji : "🎧");
                tvInstruction.setText("NGHE VÀ CHÉP LẠI");
                tvQuestion.setText("Nhấn loa để nghe câu tiếng Anh");
                tvSubPrompt.setText("Gõ lại chính xác câu bạn nghe được");
                prepareTextInput(true);
                handler.postDelayed(this::speakCurrent, 500);
                break;
            case AiExercise.ORDER:
                tvEmoji.setText(emoji != null ? emoji : "🧩");
                tvInstruction.setText("SẮP XẾP THÀNH CÂU ĐÚNG");
                tvQuestion.setText("Chạm các từ theo đúng thứ tự");
                tvSubPrompt.setText(q.translation == null ? "" : "Nghĩa: " + q.translation);
                buildOrder(q);
                break;
            default:
                tvEmoji.setText(emoji != null ? emoji : "💡");
                tvInstruction.setText("CHỌN ĐÁP ÁN ĐÚNG");
                tvQuestion.setText(q.prompt);
                tvSubPrompt.setText("Chọn đáp án phù hợp nhất");
                for (int i = 0; i < 4; i++) {
                    ((TextView) optionCards[i].findViewById(R.id.tvOption)).setText(q.options.get(i));
                    String vi = q.optionsVi != null && i < q.optionsVi.size() ? q.optionsVi.get(i) : "";
                    TextView tvVi = optionCards[i].findViewById(R.id.tvOptionVi);
                    tvVi.setText(vi);
                    tvVi.setVisibility(vi == null || vi.isEmpty() ? View.GONE : View.VISIBLE);
                    paint(optionCards[i], R.color.ai_surface, R.color.ai_stroke);
                }
        }
    }

    private String nextLabel() {
        return index == answered.length - 1 ? "Xem kết quả" : "Tiếp tục / Next";
    }

    private void prepareTextInput(boolean dictation) {
        etAnswer.setText("");
        etAnswer.setEnabled(true);
        etAnswer.setTextColor(ContextCompat.getColor(this, R.color.ai_ink));
        btnPlayBig.setVisibility(dictation ? View.VISIBLE : View.GONE);
    }

    private void speakCurrent() {
        if (exercise == null || quizRoot.getVisibility() != View.VISIBLE) return;
        AiExercise.Question q = exercise.questions.get(index);
        String text;
        switch (q.kind()) {
            case AiExercise.DICTATION:
                text = q.answer;
                tts.setRate(0.85f);
                break;
            case AiExercise.FILL:
                text = q.prompt == null ? "" : q.prompt.replaceAll("_{2,}", "blank");
                tts.setRate(1.0f);
                break;
            default:
                text = q.prompt;
                tts.setRate(1.0f);
        }
        if (!tts.speak(text)) {
            Toast.makeText(this, "Thiết bị chưa sẵn sàng giọng đọc tiếng Anh.", Toast.LENGTH_SHORT).show();
        }
    }

    private void buildOrder(AiExercise.Question q) {
        orderPicked.clear();
        orderAnswer.removeAllViews();
        orderBank.removeAllViews();
        List<String> words = new ArrayList<>(q.options);
        Collections.shuffle(words);
        for (String w : words) orderBank.addView(wordChip(w, true));
    }

    private TextView wordChip(String word, boolean inBank) {
        TextView chip = new TextView(this);
        chip.setText(word);
        chip.setTextSize(16);
        chip.setTypeface(chip.getTypeface(), android.graphics.Typeface.BOLD);
        chip.setTextColor(ContextCompat.getColor(this, R.color.ai_ink));
        chip.setBackgroundResource(R.drawable.bg_ai_word_chip);
        chip.setPadding(dp(14), dp(9), dp(14), dp(9));
        chip.setOnClickListener(v -> {
            if (checked) return;
            if (inBank) {
                orderBank.removeView(chip);
                orderPicked.add(word);
                orderAnswer.addView(wordChip(word, false));
            } else {
                int at = orderAnswer.indexOfChild(chip);
                if (at >= 0 && at < orderPicked.size()) orderPicked.remove(at);
                orderAnswer.removeView(chip);
                orderBank.addView(wordChip(word, true));
            }
        });
        return chip;
    }

    private void onPick(int choice) {
        if (answered[index]) return;
        AiExercise.Question q = exercise.questions.get(index);
        answered[index] = true;
        checked = true;
        given[index] = q.options.get(choice);
        correct[index] = choice == q.correctIndex;
        paint(optionCards[q.correctIndex], R.color.ai_correct_bg, R.color.ai_correct);
        if (!correct[index]) paint(optionCards[choice], R.color.ai_wrong_bg, R.color.ai_wrong);
        showFeedback(q, correct[index]);
        btnNext.setText(nextLabel());
        btnNext.setEnabled(true);
    }

    private void onNextClicked() {
        AiExercise.Question q = exercise.questions.get(index);
        if (!checked) {
            checkTextOrOrder(q);
            return;
        }
        if (index < answered.length - 1) {
            index++;
            showQuestion();
        } else {
            finishQuiz();
        }
    }

    private void checkTextOrOrder(AiExercise.Question q) {
        String kind = q.kind();
        String user;
        if (AiExercise.ORDER.equals(kind)) {
            if (orderBank.getChildCount() > 0) {
                Toast.makeText(this, "Hãy xếp hết các từ vào câu.", Toast.LENGTH_SHORT).show();
                return;
            }
            user = String.join(" ", orderPicked);
        } else {
            user = etAnswer.getText().toString().trim();
            if (user.isEmpty()) {
                Toast.makeText(this, "Bạn chưa nhập câu trả lời.", Toast.LENGTH_SHORT).show();
                return;
            }
            etAnswer.setEnabled(false);
        }
        answered[index] = true;
        checked = true;
        given[index] = user;
        correct[index] = normalize(user).equals(normalize(q.answer));
        if (!AiExercise.ORDER.equals(kind)) {
            etAnswer.setTextColor(ContextCompat.getColor(this,
                    correct[index] ? R.color.ai_correct : R.color.ai_wrong));
        }
        showFeedback(q, correct[index]);
        btnNext.setText(nextLabel());
    }

    private void showFeedback(AiExercise.Question q, boolean ok) {
        StringBuilder sb = new StringBuilder(ok ? "Tuyệt vời! " : "Chưa đúng. ");
        if (!ok) sb.append("Đáp án đúng: \"").append(q.correctText()).append("\". ");
        if (!AiExercise.MCQ.equals(q.kind()) && q.translation != null && !q.translation.isEmpty()) {
            sb.append("\nNghĩa: ").append(q.translation).append(". ");
        }
        if (q.explanation != null && !q.explanation.trim().isEmpty()) {
            sb.append("\n").append(q.explanation);
        }
        tvFeedback.setText(sb.toString().trim());
        tvFeedback.setTextColor(ContextCompat.getColor(this, ok ? R.color.ai_correct : R.color.ai_wrong));
        tvFeedback.setVisibility(View.VISIBLE);
    }

    private static String normalize(String s) {
        if (s == null) return "";
        return s.toLowerCase(Locale.ROOT)
                .replace('’', '\'')
                .replaceAll("[^a-z0-9' ]", " ")
                .replaceAll("\\s+", " ")
                .trim();
    }

    private void paint(MaterialCardView card, int bg, int stroke) {
        card.setCardBackgroundColor(ContextCompat.getColor(this, bg));
        card.setStrokeColor(ContextCompat.getColor(this, stroke));
    }

    private void confirmExitQuiz() {
        new MaterialAlertDialogBuilder(this)
                .setTitle("Thoát bài tập?")
                .setMessage("Kết quả bài đang làm sẽ không được lưu.")
                .setPositiveButton("Thoát", (d, w) -> {
                    timerRunning = false;
                    handler.removeCallbacks(tick);
                    showState(setupRoot);
                })
                .setNegativeButton("Ở lại", null)
                .show();
    }

    private void bindResult() {
        tvFilter = findViewById(R.id.tvFilter);
        btnRetryWrong = findViewById(R.id.btnRetryWrong);
        tvFilter.setOnClickListener(v -> {
            onlyWrong = !onlyWrong;
            tvFilter.setText(onlyWrong ? "Chỉ câu sai" : "Tất cả");
            buildReview();
        });
        findViewById(R.id.btnBackResult).setOnClickListener(v -> showState(setupRoot));
        findViewById(R.id.btnNewExercise).setOnClickListener(v -> showState(setupRoot));
        btnRetryWrong.setOnClickListener(v -> retryWrong());
    }

    private void finishQuiz() {
        timerRunning = false;
        handler.removeCallbacks(tick);
        long seconds = (SystemClock.elapsedRealtime() - startedAt) / 1000;

        int total = answered.length;
        int right = 0;
        List<String> mistakes = new ArrayList<>();
        for (int i = 0; i < total; i++) {
            if (correct[i]) {
                right++;
            } else {
                mistakes.add(mistakeKey(exercise.questions.get(i)));
            }
        }
        int wrong = total - right;
        int percent = Math.round(right * 100f / total);

        int previous = store.lastPercent();
        int xp = right * 10 + 20;
        store.recordSession(xp, percent);
        if (!mistakes.isEmpty()) store.addMistakes(mistakes);

        String name = displayName();
        ((CircularProgressIndicator) findViewById(R.id.ringScore)).setProgress(percent);
        ((TextView) findViewById(R.id.tvScore)).setText(right + "/" + total);
        ((TextView) findViewById(R.id.tvPercent)).setText(percent + "%");
        ((TextView) findViewById(R.id.tvGrade)).setText(
                percent >= 90 ? "Xuất sắc" : percent >= 80 ? "Giỏi" : percent >= 50 ? "Khá" : "Cần cố gắng");
        ((TextView) findViewById(R.id.tvVerdict)).setText(
                (percent >= 80 ? "Tuyệt vời, " : percent >= 50 ? "Khá tốt, " : "Cố lên, ") + name + "!");
        ((TextView) findViewById(R.id.tvVerdictMessage)).setText(
                percent >= 80 ? "Bạn nắm rất vững phần này. Hãy thử trình độ cao hơn!"
                        : percent >= 50 ? "Xem lại các câu sai bên dưới để chắc hơn."
                        : "Đọc kỹ giải thích rồi làm lại câu sai nhé.");
        ((TextView) findViewById(R.id.tvStreak)).setText(
                "Chuỗi học tập\n" + store.streak() + " ngày liên tiếp");
        ((TextView) findViewById(R.id.tvXp)).setText("Kinh nghiệm\n+" + xp + " XP (tổng " + store.totalXp() + ")");
        ((TextView) findViewById(R.id.tvCorrect)).setText(String.valueOf(right));
        ((TextView) findViewById(R.id.tvWrong)).setText(String.valueOf(wrong));
        ((TextView) findViewById(R.id.tvTime)).setText(format(seconds));
        ((TextView) findViewById(R.id.tvReviewTitle)).setText("Phân tích câu hỏi (" + total + " câu)");

        View trend = findViewById(R.id.cardTrend);
        if (previous >= 0) {
            int diff = percent - previous;
            ((TextView) findViewById(R.id.tvTrendTitle)).setText(diff > 0
                    ? "Độ chính xác tăng +" + diff + "%"
                    : diff < 0 ? "Độ chính xác giảm " + diff + "%" : "Độ chính xác giữ nguyên");
            ((TextView) findViewById(R.id.tvTrendSub)).setText(
                    "So với lần làm bài trước (" + previous + "%)");
            trend.setVisibility(View.VISIBLE);
        } else {
            trend.setVisibility(View.GONE);
        }

        btnRetryWrong.setVisibility(wrong > 0 ? View.VISIBLE : View.GONE);
        btnRetryWrong.setText("Ôn lại câu sai (" + wrong + " câu)");
        onlyWrong = false;
        tvFilter.setText("Tất cả");
        buildReview();
        showState(resultRoot);
    }

    private String displayName() {
        try {
            com.google.firebase.auth.FirebaseUser user =
                    com.google.firebase.auth.FirebaseAuth.getInstance().getCurrentUser();
            if (user != null) {
                String n = user.getDisplayName();
                if (n != null && !n.trim().isEmpty()) return n.trim();
                String mail = user.getEmail();
                if (mail != null && mail.contains("@")) return mail.substring(0, mail.indexOf('@'));
            }
        } catch (Exception ignored) {
        }
        return "bạn";
    }

    private static String mistakeKey(AiExercise.Question q) {
        if (AiExercise.MCQ.equals(q.kind())) {
            String p = q.prompt == null ? "" : q.prompt.trim();
            if (p.length() > 70) p = p.substring(0, 70);
            return q.correctText() + " — " + p;
        }
        return q.answer;
    }

    private static String kindLabel(String kind) {
        switch (kind) {
            case AiExercise.FILL: return "Điền từ";
            case AiExercise.DICTATION: return "Nghe chép";
            case AiExercise.ORDER: return "Sắp xếp câu";
            default: return "Trắc nghiệm";
        }
    }

    private void buildReview() {
        LinearLayout list = findViewById(R.id.listReview);
        list.removeAllViews();
        for (int i = 0; i < answered.length; i++) {
            AiExercise.Question q = exercise.questions.get(i);
            boolean ok = correct[i];
            if (onlyWrong && ok) continue;

            MaterialCardView item = (MaterialCardView) getLayoutInflater()
                    .inflate(R.layout.item_ai_review, list, false);
            ((TextView) item.findViewById(R.id.tvIndex)).setText(String.valueOf(i + 1));
            ((TextView) item.findViewById(R.id.tvKind)).setText(kindLabel(q.kind()));
            TextView badge = item.findViewById(R.id.tvBadge);
            badge.setText(ok ? "Chính xác" : "Cần ôn lại");
            badge.setTextColor(ContextCompat.getColor(this, ok ? R.color.ai_correct : R.color.ai_wrong));

            String shown;
            switch (q.kind()) {
                case AiExercise.DICTATION: shown = "🔊 " + q.answer; break;
                case AiExercise.ORDER: shown = q.translation == null || q.translation.isEmpty()
                        ? q.answer : q.translation; break;
                default: shown = q.prompt;
            }
            ((TextView) item.findViewById(R.id.tvQuestion)).setText(shown);

            String chosen = given[i] == null || given[i].isEmpty() ? "(chưa trả lời)" : given[i];
            TextView tvChoice = item.findViewById(R.id.tvChoice);
            tvChoice.setText(ok ? "Lựa chọn của bạn: " + chosen + " ✓" : "Bạn đã chọn: " + chosen + " ✕");
            tvChoice.setTextColor(ContextCompat.getColor(this, ok ? R.color.ai_correct : R.color.ai_wrong));

            TextView tvAnswer = item.findViewById(R.id.tvAnswer);
            tvAnswer.setText("Đáp án đúng: " + q.correctText() + " ✓");
            tvAnswer.setVisibility(ok ? View.GONE : View.VISIBLE);

            boolean hasExplain = q.explanation != null && !q.explanation.trim().isEmpty();
            ((TextView) item.findViewById(R.id.tvExplain)).setText(hasExplain ? q.explanation : "");
            item.findViewById(R.id.boxExplain).setVisibility(hasExplain ? View.VISIBLE : View.GONE);

            item.setStrokeColor(ContextCompat.getColor(this, ok ? R.color.ai_stroke : R.color.ai_wrong));
            list.addView(item);
        }
    }

    private void retryWrong() {
        AiExercise retry = new AiExercise();
        retry.title = exercise.title;
        retry.topic = exercise.topic;
        retry.level = exercise.level;
        retry.questions = new ArrayList<>();
        for (int i = 0; i < answered.length; i++) {
            if (!correct[i]) retry.questions.add(exercise.questions.get(i));
        }
        if (retry.questions.isEmpty()) return;
        startQuiz(retry);
    }

    private void showState(View target) {
        setupRoot.setVisibility(target == setupRoot ? View.VISIBLE : View.GONE);
        quizRoot.setVisibility(target == quizRoot ? View.VISIBLE : View.GONE);
        resultRoot.setVisibility(target == resultRoot ? View.VISIBLE : View.GONE);
        if (target == setupRoot) refreshFocusHint();
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    private static String format(long seconds) {
        return String.format(Locale.US, "%02d:%02d", seconds / 60, seconds % 60);
    }

    @Override
    protected void onDestroy() {
        timerRunning = false;
        handler.removeCallbacksAndMessages(null);
        if (tts != null) tts.shutdown();
        executor.shutdownNow();
        super.onDestroy();
    }
}
