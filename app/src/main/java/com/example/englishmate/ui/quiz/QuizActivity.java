package com.example.englishmate.ui.quiz;

import android.content.Intent;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.SystemClock;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;

import com.example.englishmate.R;
import com.example.englishmate.data.entity.QuizQuestion;
import com.example.englishmate.data.entity.QuizResult;
import com.example.englishmate.data.repository.EnglishRepository;
import com.example.englishmate.util.Constants;
import com.example.englishmate.util.TtsHelper;
import com.example.englishmate.util.UiUtils;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.progressindicator.LinearProgressIndicator;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * Màn làm bài. Hai chế độ:
 *  - Luyện nhanh (examId rỗng): ngẫu nhiên 10/20/30/50 câu, không giới hạn thời gian.
 *  - Đề thi (examId có giá trị): có đồng hồ đếm ngược, hết giờ tự nộp bài, cho phép bỏ qua câu,
 *    có phần tự luận và phần nghe (đọc script bằng TTS, tối đa 2 lần/câu). Thứ tự câu trong từng phần
 *    và vị trí đáp án được trộn mỗi lần làm; chạm "Câu x / n" để nhảy tới câu bất kỳ.
 */
public class QuizActivity extends AppCompatActivity {
    private static final String TYPE_ESSAY = "ESSAY";
    private static final String SKILL_LISTENING = "LISTENING";
    private static final int MAX_PLAYS = 2;   // đề thi: mỗi câu nghe tối đa 2 lần

    private EnglishRepository repo;
    private TtsHelper tts;
    private List<QuizQuestion> questions = new ArrayList<>();
    private int[] answers = new int[0];      // -1 = chưa chọn; lưu theo thứ tự đáp án GỐC (không phụ thuộc việc trộn)
    private int[][] perm = new int[0][];     // perm[câu][vị trí hiển thị] = chỉ số đáp án gốc
    private int[] plays = new int[0];        // số lần đã nghe của từng câu
    private String[] essays = new String[0]; // "" = chưa viết
    private int index = 0;
    private long startMillis;
    private boolean finished = false;
    private boolean bindingQuestion = false;

    // Tham số
    private String topic;
    private int count;
    private long lessonId = -1L;
    private String examId;                   // "" = luyện nhanh
    private boolean examMode;
    private String skill;
    private String level;
    private int minutes;
    private CountDownTimer timer;

    // View
    private MaterialToolbar toolbar;
    private TextView tvProgress, tvTimer, tvQuestion, tvPassage;
    private View cardPassage;
    private LinearProgressIndicator progressBar;
    private Button btnPlay, btnPrev, btnNext, btnSubmit;
    private RadioGroup rg;
    private final RadioButton[] rbs = new RadioButton[4];
    private EditText etEssay;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_quiz);
        UiUtils.applyInsets(findViewById(R.id.root), true);
        repo = EnglishRepository.getInstance(this);
        tts = new TtsHelper(this);

        topic = getIntent().getStringExtra(Constants.EXTRA_TOPIC);
        if (topic == null) topic = Constants.ALL;
        count = getIntent().getIntExtra(Constants.EXTRA_COUNT, 5);
        lessonId = getIntent().getLongExtra(Constants.EXTRA_LESSON_ID, -1L);
        examId = getIntent().getStringExtra(Constants.EXTRA_EXAM_ID);
        examMode = examId != null && !examId.isEmpty();
        skill = getIntent().getStringExtra(Constants.EXTRA_SKILL);
        level = getIntent().getStringExtra(Constants.EXTRA_LEVEL);
        minutes = getIntent().getIntExtra(Constants.EXTRA_MINUTES, 0);

        toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> getOnBackPressedDispatcher().onBackPressed());
        toolbar.setTitle(examMode ? topic : "Luyện nhanh");

        tvProgress = findViewById(R.id.tvProgress);
        tvTimer = findViewById(R.id.tvTimer);
        tvQuestion = findViewById(R.id.tvQuestion);
        tvPassage = findViewById(R.id.tvPassage);
        cardPassage = findViewById(R.id.cardPassage);
        progressBar = findViewById(R.id.progressBar);
        btnPlay = findViewById(R.id.btnPlay);
        rg = findViewById(R.id.rgOptions);
        rbs[0] = findViewById(R.id.rb0);
        rbs[1] = findViewById(R.id.rb1);
        rbs[2] = findViewById(R.id.rb2);
        rbs[3] = findViewById(R.id.rb3);
        etEssay = findViewById(R.id.etEssay);
        btnPrev = findViewById(R.id.btnPrev);
        btnNext = findViewById(R.id.btnNext);
        btnSubmit = findViewById(R.id.btnSubmit);

        tvTimer.setVisibility(examMode ? View.VISIBLE : View.GONE);
        btnSubmit.setVisibility(examMode ? View.VISIBLE : View.GONE);

        // Chọn đáp án -> ghi nhận ngay. Listener đặt một lần; khi bind câu mới, giá trị ghi lại trùng với giá trị cũ nên an toàn.
        rg.setOnCheckedChangeListener((group, checkedId) -> {
            if (bindingQuestion || questions.isEmpty() || checkedId == -1) return;
            for (int i = 0; i < 4; i++) {
                if (rbs[i].getId() == checkedId) {
                    answers[index] = perm[index][i];
                    break;
                }
            }
        });

        // Ghi nhận bài tự luận khi gõ
        etEssay.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void afterTextChanged(Editable s) {
                if (questions.isEmpty() || finished) return;
                essays[index] = s.toString();
            }
        });

        btnPlay.setOnClickListener(v -> {
            QuizQuestion q = questions.get(index);
            if (q.getPassage() == null || q.getPassage().isEmpty()) {
                Toast.makeText(this, "Câu này không có đoạn nghe", Toast.LENGTH_SHORT).show();
            } else if (examMode && plays[index] >= MAX_PLAYS) {
                Toast.makeText(this, "Bạn đã nghe tối đa " + MAX_PLAYS + " lần ở câu này", Toast.LENGTH_SHORT).show();
            } else if (!tts.speak(q.getPassage())) {
                Toast.makeText(this, tts.errorMessage(), Toast.LENGTH_SHORT).show();
            } else {
                plays[index]++;
                updatePlayLabel();
            }
        });
        // Đề thi: chạm vào "Câu x / n" để xem danh sách câu và nhảy tới câu bất kỳ
        tvProgress.setOnClickListener(v -> {
            if (examMode && !questions.isEmpty() && !finished) showNavigator();
        });
        btnPrev.setOnClickListener(v -> {
            if (index > 0) {
                index--;
                showQuestion();
            }
        });
        btnNext.setOnClickListener(v -> onNext());
        btnSubmit.setOnClickListener(v -> confirmSubmit());

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (finished) { finish(); return; }
                new MaterialAlertDialogBuilder(QuizActivity.this)
                        .setTitle("Thoát bài làm?")
                        .setMessage("Bài làm hiện tại sẽ không được lưu.")
                        .setPositiveButton("Thoát", (d, w) -> finish())
                        .setNegativeButton("Tiếp tục làm", null)
                        .show();
            }
        });

        // Tải câu hỏi: đề thi theo đúng thứ tự, luyện nhanh thì ngẫu nhiên
        if (examMode) {
            repo.getQuestionsByExam(examId, this::onQuestionsLoaded);
        } else {
            repo.getRandomQuestions(topic, count, this::onQuestionsLoaded);
        }
    }

    private void onQuestionsLoaded(List<QuizQuestion> list) {
        if (list == null || list.isEmpty()) {
            Toast.makeText(this, "Chưa có câu hỏi cho bài này", Toast.LENGTH_LONG).show();
            finish();
            return;
        }
        // Đề thi: giữ thứ tự các phần (Nghe -> Đọc -> Viết) nhưng trộn câu trong từng phần.
        // Luyện nhanh: giữ thứ tự ngẫu nhiên đã có.
        questions = examMode ? arrangeForExam(list) : new ArrayList<>(list);
        int n = questions.size();
        answers = new int[n];
        Arrays.fill(answers, -1);
        essays = new String[n];
        Arrays.fill(essays, "");
        plays = new int[n];
        perm = buildPerm(questions);
        progressBar.setMax(n);
        if (examMode) {
            confirmStart();
        } else {
            startMillis = SystemClock.elapsedRealtime();
            showQuestion();
        }
    }

    /** Trộn câu trong từng phần; phần dùng chung một bài đọc thì giữ nguyên thứ tự câu. */
    private List<QuizQuestion> arrangeForExam(List<QuizQuestion> list) {
        List<QuizQuestion> out = new ArrayList<>();
        int i = 0;
        while (i < list.size()) {
            int j = i;
            while (j < list.size() && list.get(j).getTopic().equals(list.get(i).getTopic())) j++;
            List<QuizQuestion> group = new ArrayList<>(list.subList(i, j));
            if (!sharesPassage(group)) Collections.shuffle(group);
            out.addAll(group);
            i = j;
        }
        return out;
    }

    private static boolean sharesPassage(List<QuizQuestion> group) {
        if (group.size() < 2) return false;
        String p = group.get(0).getPassage();
        if (p == null || p.isEmpty()) return false;
        for (QuizQuestion q : group) if (!p.equals(q.getPassage())) return false;
        return true;
    }

    /** Trộn vị trí đáp án của câu trắc nghiệm 4 lựa chọn. Câu True/False/Not Given (đáp án D trống) giữ nguyên. */
    private int[][] buildPerm(List<QuizQuestion> list) {
        int[][] p = new int[list.size()][4];
        for (int i = 0; i < list.size(); i++) {
            QuizQuestion q = list.get(i);
            for (int k = 0; k < 4; k++) p[i][k] = k;
            boolean full = !q.getOptionA().isEmpty() && !q.getOptionB().isEmpty()
                    && !q.getOptionC().isEmpty() && !q.getOptionD().isEmpty();
            if (!isEssay(q) && full) {
                List<Integer> order = Arrays.asList(0, 1, 2, 3);
                Collections.shuffle(order);
                for (int k = 0; k < 4; k++) p[i][k] = order.get(k);
            }
        }
        return p;
    }

    private void confirmStart() {
        int mcq = 0;
        int essay = 0;
        for (QuizQuestion q : questions) if (isEssay(q)) essay++; else mcq++;
        String msg = mcq + " câu trắc nghiệm" + (essay > 0 ? " + " + essay + " bài viết" : "")
                + "\nThời gian: " + minutes + " phút. Đồng hồ chạy ngay khi bạn bấm Bắt đầu và hết giờ sẽ tự nộp bài."
                + "\nPhần nghe tối đa " + MAX_PLAYS + " lần mỗi câu."
                + "\nChạm vào \"Câu x / n\" để xem danh sách và nhảy tới câu bất kỳ."
                + "\nThứ tự câu hỏi và đáp án được xáo ngẫu nhiên.";
        new MaterialAlertDialogBuilder(this)
                .setTitle(topic)
                .setMessage(msg)
                .setCancelable(false)
                .setPositiveButton("Bắt đầu", (d, w) -> {
                    startMillis = SystemClock.elapsedRealtime();
                    if (minutes > 0) startTimer(minutes * 60_000L);
                    showQuestion();
                })
                .setNegativeButton("Quay lại", (d, w) -> finish())
                .show();
    }

    private void showNavigator() {
        String[] items = new String[questions.size()];
        for (int i = 0; i < items.length; i++) {
            items[i] = (isAnswered(i) ? "✓  " : "○  ") + "Câu " + (i + 1) + "  ·  " + questions.get(i).getTopic();
        }
        new MaterialAlertDialogBuilder(this)
                .setTitle("Danh sách câu (✓ = đã làm)")
                .setItems(items, (d, which) -> {
                    index = which;
                    showQuestion();
                })
                .setNegativeButton("Đóng", null)
                .show();
    }

    private void updatePlayLabel() {
        if (!examMode) {
            btnPlay.setText("▶ Nghe đoạn hội thoại");
            return;
        }
        btnPlay.setText("▶ Nghe (còn " + Math.max(0, MAX_PLAYS - plays[index]) + " lần)");
    }

    private void startTimer(long millis) {
        tvTimer.setText(formatClock(millis));
        timer = new CountDownTimer(millis, 1000) {
            @Override
            public void onTick(long remaining) {
                tvTimer.setText(formatClock(remaining));
                // Còn dưới 1 phút thì đổi màu cảnh báo
                tvTimer.setTextColor(remaining <= 60_000L ? 0xFFC62828 : 0xFF0047CC);
            }

            @Override
            public void onFinish() {
                tvTimer.setText("00:00");
                if (!finished) {
                    Toast.makeText(QuizActivity.this, "Hết giờ! Bài làm được nộp tự động.", Toast.LENGTH_LONG).show();
                    finishQuiz();
                }
            }
        }.start();
    }

    private static String formatClock(long ms) {
        long sec = Math.max(0, ms / 1000);
        return String.format(Locale.US, "%02d:%02d", sec / 60, sec % 60);
    }

    private boolean isEssay(QuizQuestion q) {
        return TYPE_ESSAY.equals(q.getQType());
    }

    private boolean isAnswered(int i) {
        return isEssay(questions.get(i)) ? !essays[i].trim().isEmpty() : answers[i] != -1;
    }

    private void showQuestion() {
        QuizQuestion q = questions.get(index);
        int n = questions.size();
        String skillName = Constants.skillLabel(q.getSkill());
        tvProgress.setText(examMode
                ? q.getTopic() + "  •  Câu " + (index + 1) + " / " + n + "  ▾"
                : skillName + "  •  Câu " + (index + 1) + " / " + n);
        progressBar.setProgressCompat(index + 1, true);
        tvQuestion.setText(q.getQuestion());

        boolean essay = isEssay(q);
        rg.setVisibility(essay ? View.GONE : View.VISIBLE);
        etEssay.setVisibility(essay ? View.VISIBLE : View.GONE);
        if (essay) {
            etEssay.setText(essays[index]);
            etEssay.setSelection(etEssay.getText().length());
        } else {
            // Đang bind câu mới: tạm khóa listener để việc bỏ chọn câu trước
            // không làm thay đổi mảng đáp án đã lưu.
            bindingQuestion = true;
            rg.clearCheck();
            for (int i = 0; i < 4; i++) {
                rbs[i].setChecked(false);
                rbs[i].setSelected(false);
                rbs[i].setPressed(false);
                String optionText = q.getOption(perm[index][i]);
                rbs[i].setText(optionText);
                rbs[i].setVisibility(optionText.isEmpty() ? View.GONE : View.VISIBLE);
                rbs[i].setBackgroundResource(R.drawable.bg_option);
                rbs[i].refreshDrawableState();
                rbs[i].jumpDrawablesToCurrentState();
            }
            if (answers[index] >= 0 && answers[index] < 4) {
                for (int i = 0; i < 4; i++) {
                    if (perm[index][i] == answers[index]) {
                        rbs[i].setChecked(true);
                        break;
                    }
                }
            }
            bindingQuestion = false;
        }

        // Phần nghe: ẩn script, chỉ có nút phát. Phần đọc/viết: hiện đoạn văn hoặc tiêu chí.
        boolean listening = SKILL_LISTENING.equals(q.getSkill());
        btnPlay.setVisibility(listening ? View.VISIBLE : View.GONE);
        if (listening) updatePlayLabel();
        boolean showText = !listening && q.getPassage() != null && !q.getPassage().isEmpty();
        tvPassage.setVisibility(showText ? View.VISIBLE : View.GONE);
        cardPassage.setVisibility(showText ? View.VISIBLE : View.GONE);
        if (showText) tvPassage.setText(q.getPassage());

        btnPrev.setVisibility(index == 0 ? View.INVISIBLE : View.VISIBLE);
        btnNext.setText(index == n - 1 ? "Nộp bài" : "Câu sau");
    }

    private void onNext() {
        if (questions.isEmpty()) return;
        // Luyện nhanh: bắt buộc chọn đáp án. Đề thi: được bỏ qua câu.
        if (!examMode && !isAnswered(index)) {
            Toast.makeText(this, "Hãy chọn một đáp án", Toast.LENGTH_SHORT).show();
            return;
        }
        if (index < questions.size() - 1) {
            index++;
            showQuestion();
        } else {
            confirmSubmit();
        }
    }

    private void confirmSubmit() {
        if (finished) return;
        int unanswered = 0;
        for (int i = 0; i < questions.size(); i++) if (!isAnswered(i)) unanswered++;
        if (unanswered == 0 || !examMode) {
            finishQuiz();
            return;
        }
        new MaterialAlertDialogBuilder(this)
                .setTitle("Nộp bài?")
                .setMessage("Bạn còn " + unanswered + " câu chưa làm. Nộp bài bây giờ?")
                .setPositiveButton("Nộp bài", (d, w) -> finishQuiz())
                .setNegativeButton("Làm tiếp", null)
                .show();
    }

    private void finishQuiz() {
        if (finished) return;
        finished = true;
        if (timer != null) timer.cancel();
        btnNext.setEnabled(false);
        btnSubmit.setEnabled(false);

        int total = questions.size();
        int mcqTotal = 0;
        int correct = 0;
        long[] ids = new long[total];
        for (int i = 0; i < total; i++) {
            QuizQuestion q = questions.get(i);
            ids[i] = q.getId();
            if (!isEssay(q)) {
                mcqTotal++;
                if (answers[i] == q.getCorrectIndex()) correct++;
            }
        }
        // Điểm chỉ tính phần trắc nghiệm; bài tự luận được đối chiếu với bài mẫu ở màn kết quả.
        double score = mcqTotal == 0 ? 0 : Math.round(correct * 100.0 / mcqTotal) / 10.0;
        long duration = (SystemClock.elapsedRealtime() - startMillis) / 1000;

        QuizResult result = new QuizResult(topic, mcqTotal, correct, score,
                duration, System.currentTimeMillis(), ids, answers);
        result.setExamId(examMode ? examId : "");
        result.setEssayAnswers(joinEssays());

        repo.saveResult(result, () -> {
            Runnable openResult = () -> {
                Intent i = new Intent(this, ResultActivity.class);
                i.putExtra(Constants.EXTRA_QUESTION_IDS, ids);
                i.putExtra(Constants.EXTRA_ANSWERS, answers);
                i.putExtra(Constants.EXTRA_ESSAYS, essays);
                i.putExtra(Constants.EXTRA_TOPIC, topic);
                i.putExtra(Constants.EXTRA_DURATION, duration);
                i.putExtra(Constants.EXTRA_COUNT, count);
                i.putExtra(Constants.EXTRA_EXAM_ID, examMode ? examId : null);
                i.putExtra(Constants.EXTRA_SKILL, skill);
                i.putExtra(Constants.EXTRA_LEVEL, level);
                i.putExtra(Constants.EXTRA_MINUTES, minutes);
                startActivity(i);
                finish();
            };
            // Quiz mở từ bài ngữ pháp thì đồng bộ trạng thái hoàn thành
            if (lessonId > 0) repo.setLessonCompleted(lessonId, true, openResult);
            else openResult.run();
        });
    }

    /** Ghép các bài tự luận bằng ký tự phân tách (\u001E) để lưu vào DB. */
    private String joinEssays() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < essays.length; i++) {
            if (i > 0) sb.append('\u001E');
            sb.append(essays[i]);
        }
        return sb.toString();
    }

    @Override
    protected void onDestroy() {
        if (timer != null) timer.cancel();
        if (tts != null) tts.shutdown();
        super.onDestroy();
    }
}