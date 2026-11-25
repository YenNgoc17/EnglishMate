package com.example.englishmate.ui.quiz;
import android.content.Intent;
import android.os.Bundle;
import android.os.SystemClock;
import android.widget.Button;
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
import com.example.englishmate.util.UiUtils;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class QuizActivity extends AppCompatActivity {
    private EnglishRepository repo;
    private List<QuizQuestion> questions = new ArrayList<>();
    private int[] answers = new int[0];     // -1 = chưa chọn
    private int index = 0;
    private long startMillis;
    private String topic;
    private int count;
    private long lessonId = -1L;
    private TextView tvProgress, tvQuestion;
    private LinearProgressIndicator progressBar;
    private RadioGroup rg;
    private final RadioButton[] rbs = new RadioButton[4];
    private Button btnPrev, btnNext;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_quiz);
        UiUtils.applyInsets(findViewById(R.id.root), true);
        repo = EnglishRepository.getInstance(this);
        topic = getIntent().getStringExtra(Constants.EXTRA_TOPIC);
        if (topic == null) topic = Constants.ALL;
        count = getIntent().getIntExtra(Constants.EXTRA_COUNT, 5);
        lessonId = getIntent().getLongExtra(Constants.EXTRA_LESSON_ID, -1L);
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> getOnBackPressedDispatcher().onBackPressed());
        tvProgress = findViewById(R.id.tvProgress);
        tvQuestion = findViewById(R.id.tvQuestion);
        progressBar = findViewById(R.id.progressBar);
        rg = findViewById(R.id.rgOptions);
        rbs[0] = findViewById(R.id.rb0);
        rbs[1] = findViewById(R.id.rb1);
        rbs[2] = findViewById(R.id.rb2);
        rbs[3] = findViewById(R.id.rb3);
        btnPrev = findViewById(R.id.btnPrev);
        btnNext = findViewById(R.id.btnNext);
        // Mỗi lần chọn đáp án -> ghi nhận ngay vào mảng answers
        rg.setOnCheckedChangeListener((group, checkedId) -> {
            if (questions.isEmpty() || checkedId == -1) return;
            for (int i = 0; i < 4; i++) {
                if (rbs[i].getId() == checkedId) {
                    answers[index] = i;
                    break;
                }
            }
        });
        btnPrev.setOnClickListener(v -> {
            if (index > 0) {
                index--;
                showQuestion();
            }
        });
        btnNext.setOnClickListener(v -> onNext());
        // Hỏi xác nhận khi thoát giữa chừng
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                new MaterialAlertDialogBuilder(QuizActivity.this)
                        .setTitle("Thoát bài kiểm tra?")
                        .setMessage("Kết quả làm bài hiện tại sẽ không được lưu.")
                        .setPositiveButton("Thoát", (d, w) -> finish())
                        .setNegativeButton("Tiếp tục làm", null)
                        .show();
            }
        });
        // Tải câu hỏi ngẫu nhiên từ Room
        repo.getRandomQuestions(topic, count, list -> {
            if (list == null || list.isEmpty()) {
                Toast.makeText(this, "Chưa có câu hỏi cho chủ đề này", Toast.LENGTH_LONG).show();
                finish();
                return;
            }
            questions = list;
            answers = new int[list.size()];
            Arrays.fill(answers, -1);
            startMillis = SystemClock.elapsedRealtime();
            progressBar.setMax(list.size());
            showQuestion();
        });
    }
    private void showQuestion() {
        QuizQuestion q = questions.get(index);
        int n = questions.size();
        tvProgress.setText("Câu " + (index + 1) + " / " + n);
        progressBar.setProgressCompat(index + 1, true);
        tvQuestion.setText(q.getQuestion());
        // Reset trạng thái hiển thị trước khi bind câu mới để không giữ màu lựa chọn cũ.
        rg.setOnCheckedChangeListener(null);
        rg.clearCheck();
        for (int i = 0; i < 4; i++) {
            rbs[i].setChecked(false);
            rbs[i].setText(q.getOption(i));
            rbs[i].setBackgroundResource(R.drawable.bg_option);
            rbs[i].refreshDrawableState();
        }
        if (answers[index] != -1) {
            rbs[answers[index]].setChecked(true);
        }
        rg.setOnCheckedChangeListener((group, checkedId) -> {
            if (questions.isEmpty() || checkedId == -1) return;
            for (int i = 0; i < 4; i++) {
                if (rbs[i].getId() == checkedId) {
                    answers[index] = i;
                    break;
                }
            }
        });
        btnPrev.setVisibility(index == 0 ? android.view.View.INVISIBLE : android.view.View.VISIBLE);
        btnNext.setText(index == n - 1 ? "Nộp bài" : "Câu tiếp");
    }

    private void onNext() {
        if (questions.isEmpty()) return;
        if (answers[index] == -1) {
            Toast.makeText(this, "Hãy chọn một đáp án", Toast.LENGTH_SHORT).show();
            return;
        }
        if (index < questions.size() - 1) {
            index++;
            showQuestion();
        } else {
            finishQuiz();
        }
    }

    private void finishQuiz() {
        btnNext.setEnabled(false);
        int total = questions.size();
        int correct = 0;
        long[] ids = new long[total];
        for (int i = 0; i < total; i++) {
            ids[i] = questions.get(i).getId();
            if (answers[i] == questions.get(i).getCorrectIndex()) correct++;
        }
        double score = Math.round(correct * 100.0 / total) / 10.0;   // thang 10, làm tròn 1 chữ số
        long duration = (SystemClock.elapsedRealtime() - startMillis) / 1000;
        QuizResult result = new QuizResult(topic, total, correct, score,
                duration, System.currentTimeMillis(), ids, answers);
        final String finalTopic = topic;
        repo.saveResult(result, () -> {
            // Chỉ mở màn hình kết quả sau khi đã ghi nhận trạng thái bài học.
            Runnable openResult = () -> {
                Intent i = new Intent(this, ResultActivity.class);
                i.putExtra(Constants.EXTRA_QUESTION_IDS, ids);
                i.putExtra(Constants.EXTRA_ANSWERS, answers);
                i.putExtra(Constants.EXTRA_TOPIC, finalTopic);
                i.putExtra(Constants.EXTRA_DURATION, duration);
                startActivity(i);
                finish();
            };
            // Quiz được mở từ chi tiết một bài ngữ pháp thì đồng bộ hoàn thành.
            if (lessonId > 0) repo.setLessonCompleted(lessonId, true, openResult);
            else openResult.run();
        });
    }
}
