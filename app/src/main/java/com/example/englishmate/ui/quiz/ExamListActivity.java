package com.example.englishmate.ui.quiz;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.englishmate.R;
import com.example.englishmate.data.repository.EnglishRepository;
import com.example.englishmate.util.Constants;
import com.example.englishmate.util.ExamCatalog;
import com.example.englishmate.util.UiUtils;
import com.google.android.material.appbar.MaterialToolbar;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Danh sách đề thi thử (TOEIC / IELTS) theo trình độ. Thứ tự đề được trộn ngẫu nhiên mỗi lần mở. */
public class ExamListActivity extends AppCompatActivity {
    private String level;
    private final List<String> examIds = new ArrayList<>();
    private final List<String> examTitles = new ArrayList<>();

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_exam_list);
        UiUtils.applyInsets(findViewById(R.id.root), true);

        level = getIntent().getStringExtra(Constants.EXTRA_LEVEL);
        if (level == null) level = Constants.EXAM_LEVELS[0];

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());
        toolbar.setTitle("Đề thi thử · " + level);
        ((TextView) findViewById(R.id.tvInfo)).setText(
                "Đề kiểu TOEIC (Nghe + Đọc) và IELTS (Nghe + Đọc + Viết), có tính giờ và tự nộp bài khi hết giờ. "
                        + "Thứ tự đề được trộn mỗi lần mở; thứ tự câu hỏi và đáp án cũng được xáo mỗi lần làm.");

        ListView list = findViewById(R.id.lvExams);
        TextView empty = findViewById(R.id.tvEmpty);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, examTitles);
        list.setAdapter(adapter);
        list.setOnItemClickListener((AdapterView<?> parent, View view, int position, long id) -> {
            String examId = examIds.get(position);
            Intent intent = new Intent(this, QuizActivity.class);
            intent.putExtra(Constants.EXTRA_EXAM_ID, examId);
            intent.putExtra(Constants.EXTRA_LEVEL, level);
            intent.putExtra(Constants.EXTRA_MINUTES, ExamCatalog.minutesFor(examId));
            intent.putExtra(Constants.EXTRA_TOPIC, ExamCatalog.title(examId, level));
            startActivity(intent);
        });

        EnglishRepository.getInstance(this).getExamIdsForLevel(level, ids -> {
            examIds.clear();
            examTitles.clear();
            if (ids != null) {
                List<String> shuffled = new ArrayList<>(ids);
                Collections.shuffle(shuffled);
                for (String id : shuffled) {
                    examIds.add(id);
                    examTitles.add(ExamCatalog.title(id, level) + "\n" + ExamCatalog.description(id));
                }
            }
            adapter.notifyDataSetChanged();
            empty.setVisibility(examIds.isEmpty() ? View.VISIBLE : View.GONE);
        });
    }
}