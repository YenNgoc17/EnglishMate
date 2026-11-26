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
import java.util.List;

/** Danh sách đề tổng hợp đủ bốn kỹ năng theo trình độ. */
public class ExamListActivity extends AppCompatActivity {
    private String level;
    private int minutes;
    private final List<String> examIds = new ArrayList<>();
    private final List<String> examTitles = new ArrayList<>();

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_exam_list);
        UiUtils.applyInsets(findViewById(R.id.root), true);

        level = getIntent().getStringExtra(Constants.EXTRA_LEVEL);
        if (level == null) level = Constants.EXAM_LEVELS[0];
        minutes = ExamCatalog.minutesForLevel(level);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());
        toolbar.setTitle("Đề tổng hợp · " + level);
        ((TextView) findViewById(R.id.tvInfo)).setText(
                "Mỗi đề có 100 câu, gồm Listening, Speaking, Reading và Writing trong cùng một lượt làm bài. Thời gian: "
                        + minutes + " phút.");

        ListView list = findViewById(R.id.lvExams);
        TextView empty = findViewById(R.id.tvEmpty);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, examTitles);
        list.setAdapter(adapter);
        list.setOnItemClickListener((AdapterView<?> parent, View view, int position, long id) -> {
            String examId = examIds.get(position);
            Intent intent = new Intent(this, QuizActivity.class);
            intent.putExtra(Constants.EXTRA_EXAM_ID, examId);
            intent.putExtra(Constants.EXTRA_LEVEL, level);
            intent.putExtra(Constants.EXTRA_MINUTES, minutes);
            intent.putExtra(Constants.EXTRA_TOPIC, "Đề tổng hợp " + examNumber(examId) + " · " + level);
            startActivity(intent);
        });

        EnglishRepository.getInstance(this).getExamIdsForLevel(level, ids -> {
            examIds.clear();
            examTitles.clear();
            if (ids != null) {
                for (String id : ids) {
                    examIds.add(id);
                    examTitles.add("Đề tổng hợp " + examNumber(id)
                            + "\n100 câu · Nghe · Nói · Đọc · Viết     •     " + minutes + " phút");
                }
            }
            adapter.notifyDataSetChanged();
            empty.setVisibility(examIds.isEmpty() ? View.VISIBLE : View.GONE);
        });
    }

    private static String examNumber(String id) {
        return id.substring(id.lastIndexOf('_') + 1);
    }
}
