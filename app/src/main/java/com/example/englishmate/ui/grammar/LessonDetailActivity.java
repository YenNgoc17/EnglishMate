package com.example.englishmate.ui.grammar;
import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.example.englishmate.ui.ai.AiAgentActivity;
import com.example.englishmate.R;
import com.example.englishmate.data.entity.Lesson;
import com.example.englishmate.data.repository.EnglishRepository;
import com.example.englishmate.ui.quiz.QuizActivity;
import com.example.englishmate.util.Constants;
import com.example.englishmate.util.UiUtils;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;


public class LessonDetailActivity extends  AppCompatActivity{
    private EnglishRepository repo;
    private long lessonId;
    private String lessonTitle = "";
    private TextView tvTitle, tvMeta, tvContent, tvExample, tvMistakes;
    private MaterialButton btnDone;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_lesson_detail);
        UiUtils.applyInsets(findViewById(R.id.root), true);
        repo = EnglishRepository.getInstance(this);
        lessonId = getIntent().getLongExtra(Constants.EXTRA_LESSON_ID, -1);
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());
        tvTitle = findViewById(R.id.tvTitle);
        tvMeta = findViewById(R.id.tvMeta);
        tvContent = findViewById(R.id.tvContent);
        tvExample = findViewById(R.id.tvExample);
        tvMistakes = findViewById(R.id.tvMistakes);
        btnDone = findViewById(R.id.btnDone);
        btnDone.setOnClickListener(v -> repo.toggleLessonCompleted(lessonId));
        // Bài tập liên quan: mở quiz chủ đề Ngữ pháp
        findViewById(R.id.btnPractice).setOnClickListener(v -> {
            Intent i = new Intent(this, QuizActivity.class);
            i.putExtra(Constants.EXTRA_TOPIC, "Ngữ pháp");
            i.putExtra(Constants.EXTRA_COUNT, 5);
            i.putExtra(Constants.EXTRA_LESSON_ID, lessonId);
            startActivity(i);
        });
        // Hỏi AI Agent trực tiếp và gửi sẵn ngữ cảnh của bài ngữ pháp đang xem.
        findViewById(R.id.btnAskAi).setOnClickListener(v -> {
            Intent i = new Intent(this, AiAgentActivity.class);
            String context = "Mình đang học bài ngữ pháp: " + lessonTitle
                    + ". Hãy giải thích nội dung bài theo cách dễ hiểu, nêu cấu trúc, cách dùng, "
                    + "ví dụ tiếng Anh kèm nghĩa tiếng Việt và những lỗi thường gặp. "
                    + "Nếu cần, hãy hỏi lại mình để kiểm tra mức độ hiểu bài.";
            i.putExtra(Constants.EXTRA_AI_CONTEXT, context);
            startActivity(i);
        });
        repo.getLesson(lessonId).observe(this, this::bind);
    }

    private void bind(Lesson l) {
        if (l == null) return;
        lessonTitle = l.getTitle();
        tvTitle.setText(l.getTitle());
        tvMeta.setText(l.getCategory() + "  •  Trình độ " + l.getLevel());
        tvContent.setText(l.getContent());
        tvExample.setText(l.getExample());
        tvMistakes.setText(l.getCommonMistakes());
        btnDone.setText(l.isCompleted() ? "Bỏ đánh dấu hoàn thành" : "Đánh dấu đã hoàn thành");
    }

}
