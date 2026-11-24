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
import com.example.englishmate.util.UiUtils;
import com.google.android.material.appbar.MaterialToolbar;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class ResultActivity extends AppCompatActivity {
    private String topic;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_result);
        UiUtils.applyInsets(findViewById(R.id.root), true);
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());
        long[] ids = getIntent().getLongArrayExtra(Constants.EXTRA_QUESTION_IDS);
        int[] answers = getIntent().getIntArrayExtra(Constants.EXTRA_ANSWERS);
        long duration = getIntent().getLongExtra(Constants.EXTRA_DURATION, 0);
        topic = getIntent().getStringExtra(Constants.EXTRA_TOPIC);
        if (topic == null) topic = Constants.ALL;
        if (ids == null || answers == null) {
            finish();
            return;
        }
        final int total = ids.length;
        findViewById(R.id.btnRetry).setOnClickListener(v -> {
            Intent i = new Intent(this, QuizActivity.class);
            i.putExtra(Constants.EXTRA_TOPIC, topic);
            i.putExtra(Constants.EXTRA_COUNT, total);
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
            int correct = 0;
            for (int i = 0; i < total; i++) {
                QuizQuestion q = map.get(ids[i]);
                if (q == null) continue;
                int chosen = answers[i];
                boolean isCorrect = chosen == q.getCorrectIndex();
                if (isCorrect) correct++;
                View item = inflater.inflate(R.layout.item_review, container, false);
                ((TextView) item.findViewById(R.id.tvReviewQuestion))
                        .setText((i + 1) + ". " + q.getQuestion());
                TextView tvYour = item.findViewById(R.id.tvReviewYour);
                String chosenText = chosen >= 0 && chosen < 4 ? q.getOption(chosen) : "(chưa trả lời)";
                tvYour.setText((isCorrect ? "✓ Bạn chọn: " : "✗ Bạn chọn: ") + chosenText);
                tvYour.setTextColor(Color.parseColor(isCorrect ? "#2E7D32" : "#C62828"));
                TextView tvCorrect = item.findViewById(R.id.tvReviewCorrect);
                if (isCorrect) {
                    tvCorrect.setVisibility(View.GONE);
                } else {
                    tvCorrect.setText("Đáp án đúng: " + q.getOption(q.getCorrectIndex()));
                }
                ((TextView) item.findViewById(R.id.tvReviewExplain))
                        .setText(q.getExplanation() == null ? "" : "Giải thích: " + q.getExplanation());
                container.addView(item);
            }
            double score = total == 0 ? 0 : Math.round(correct * 100.0 / total) / 10.0;
            ((TextView) findViewById(R.id.tvScore))
                    .setText(String.format(Locale.getDefault(), "%.1f / 10", score));
            ((TextView) findViewById(R.id.tvSummary))
                    .setText("Đúng " + correct + "/" + total + " câu  •  " + duration + " giây");
            String fb;
            if (score >= 8) fb = "Xuất sắc! Hãy tiếp tục phát huy.";
            else if (score >= 5) fb = "Khá tốt! Xem lại các câu sai bên dưới nhé.";
            else fb = "Cần ôn tập thêm. Đừng nản, hãy học lại từ vựng và ngữ pháp rồi thử lại.";
            ((TextView) findViewById(R.id.tvFeedback)).setText(fb);
        });
    }
}


