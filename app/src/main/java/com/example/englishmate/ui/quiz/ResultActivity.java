package com.example.englishmate.ui.quiz;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.englishmate.R;
import com.example.englishmate.data.entity.QuizQuestion;
import com.example.englishmate.data.repository.EnglishRepository;
import com.example.englishmate.util.Constants;
import com.example.englishmate.util.ExamCatalog;
import com.example.englishmate.util.UiUtils;
import com.google.android.material.appbar.MaterialToolbar;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

public class ResultActivity extends AppCompatActivity {
    private String topic;
    private String examId;
    private String skill;
    private String level;
    private int minutes;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_result);
        UiUtils.applyInsets(findViewById(R.id.root), true);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        long[] ids = getIntent().getLongArrayExtra(Constants.EXTRA_QUESTION_IDS);
        int[] answers = getIntent().getIntArrayExtra(Constants.EXTRA_ANSWERS);
        String[] essays = getIntent().getStringArrayExtra(Constants.EXTRA_ESSAYS);
        long duration = getIntent().getLongExtra(Constants.EXTRA_DURATION, 0);
        topic = getIntent().getStringExtra(Constants.EXTRA_TOPIC);
        if (topic == null) topic = Constants.ALL;
        examId = getIntent().getStringExtra(Constants.EXTRA_EXAM_ID);
        skill = getIntent().getStringExtra(Constants.EXTRA_SKILL);
        level = getIntent().getStringExtra(Constants.EXTRA_LEVEL);
        minutes = getIntent().getIntExtra(Constants.EXTRA_MINUTES, 0);
        if (ids == null || answers == null) {
            finish();
            return;
        }
        final int total = ids.length;
        final boolean examMode = examId != null && !examId.isEmpty();
        toolbar.setTitle(examMode ? "Kết quả · " + topic : "Kết quả");

        findViewById(R.id.btnRetry).setOnClickListener(v -> {
            Intent i = new Intent(this, QuizActivity.class);
            i.putExtra(Constants.EXTRA_TOPIC, topic);
            i.putExtra(Constants.EXTRA_COUNT, total);
            if (examMode) {
                i.putExtra(Constants.EXTRA_EXAM_ID, examId);
                i.putExtra(Constants.EXTRA_SKILL, skill);
                i.putExtra(Constants.EXTRA_LEVEL, level);
                i.putExtra(Constants.EXTRA_MINUTES, minutes);
            }
            startActivity(i);
            finish();
        });
        findViewById(R.id.btnClose).setOnClickListener(v -> finish());

        EnglishRepository.getInstance(this).getQuestionsByIds(ids, list -> {
            // Truy vấn IN (...) không đảm bảo thứ tự -> sắp lại theo thứ tự đã làm bài
            Map<Long, QuizQuestion> map = new HashMap<>();
            for (QuizQuestion q : list) map.put(q.getId(), q);
            LinearLayout container = findViewById(R.id.reviewContainer);
            LayoutInflater inflater = LayoutInflater.from(this);
            int mcqTotal = 0;
            int correct = 0;
            boolean hasEssay = false;
            Map<String, int[]> sections = new LinkedHashMap<>(); // phần thi -> {số câu đúng, tổng số câu}

            for (int i = 0; i < total; i++) {
                QuizQuestion q = map.get(ids[i]);
                if (q == null) continue;
                View item = inflater.inflate(R.layout.item_review, container, false);
                ((TextView) item.findViewById(R.id.tvReviewQuestion))
                        .setText((i + 1) + ". " + q.getQuestion());
                TextView tvYour = item.findViewById(R.id.tvReviewYour);
                TextView tvCorrect = item.findViewById(R.id.tvReviewCorrect);
                TextView tvExplain = item.findViewById(R.id.tvReviewExplain);

                if ("ESSAY".equals(q.getQType())) {
                    hasEssay = true;
                    String mine = essays != null && i < essays.length && essays[i] != null ? essays[i] : "";
                    tvYour.setText(mine.trim().isEmpty() ? "✎ Bạn chưa viết bài này"
                            : "✎ Bài làm của bạn:\n" + mine);
                    tvYour.setTextColor(Color.parseColor("#37474F"));
                    tvCorrect.setVisibility(View.VISIBLE);
                    tvCorrect.setText("Bài mẫu: " + (q.getExplanation() == null ? "" : q.getExplanation()));
                    tvExplain.setText(q.getPassage() == null ? "" : q.getPassage());
                } else {
                    mcqTotal++;
                    int chosen = answers[i];
                    boolean isCorrect = chosen == q.getCorrectIndex();
                    if (isCorrect) correct++;
                    int[] st = sections.get(q.getTopic());
                    if (st == null) { st = new int[2]; sections.put(q.getTopic(), st); }
                    st[1]++;
                    if (isCorrect) st[0]++;
                    String chosenText = chosen >= 0 && chosen < 4 ? q.getOption(chosen) : "(chưa trả lời)";
                    tvYour.setText((isCorrect ? "✓ Bạn chọn: " : "✗ Bạn chọn: ") + chosenText);
                    tvYour.setTextColor(Color.parseColor(isCorrect ? "#2E7D32" : "#C62828"));
                    if (isCorrect) {
                        tvCorrect.setVisibility(View.GONE);
                    } else {
                        tvCorrect.setVisibility(View.VISIBLE);
                        tvCorrect.setText("Đáp án đúng: " + q.getOption(q.getCorrectIndex()));
                    }
                    String explain = q.getExplanation() == null ? "" : "Giải thích: " + q.getExplanation();
                    // Phần nghe: hiện script sau khi nộp bài để học thêm
                    if ("LISTENING".equals(q.getSkill()) && q.getPassage() != null) {
                        explain = "Script: " + q.getPassage() + "\n" + explain;
                    }
                    tvExplain.setText(explain);
                }
                container.addView(item);
            }

            double score = mcqTotal == 0 ? 0 : Math.round(correct * 100.0 / mcqTotal) / 10.0;
            ((TextView) findViewById(R.id.tvScore))
                    .setText(String.format(Locale.getDefault(), "%.1f / 10", score));
            String summary = "Trắc nghiệm đúng " + correct + "/" + mcqTotal + " câu  •  "
                    + formatDuration(duration);
            if (examMode && minutes > 0) summary += "  •  giới hạn " + minutes + " phút";
            if (examMode) summary += "\n" + ExamCatalog.estimate(examId, correct, mcqTotal);
            ((TextView) findViewById(R.id.tvSummary)).setText(summary);

            String fb;
            if (score >= 8) fb = "Xuất sắc! Hãy tiếp tục phát huy.";
            else if (score >= 5) fb = "Khá tốt! Xem lại các câu sai bên dưới nhé.";
            else fb = "Cần ôn tập thêm. Đừng nản, hãy học lại rồi thử lại.";
            if (hasEssay) fb += " Phần viết: so sánh bài của bạn với bài mẫu và tiêu chí chấm.";
            if (examMode && !sections.isEmpty()) {
                StringBuilder sb = new StringBuilder(fb).append("\n\nKết quả theo từng phần:");
                for (Map.Entry<String, int[]> e : sections.entrySet()) {
                    sb.append("\n• ").append(e.getKey()).append(": ")
                            .append(e.getValue()[0]).append("/").append(e.getValue()[1]);
                }
                fb = sb.toString();
            }
            ((TextView) findViewById(R.id.tvFeedback)).setText(fb);
        });
    }

    private static String formatDuration(long sec) {
        return String.format(Locale.US, "%02d:%02d", sec / 60, sec % 60);
    }
}