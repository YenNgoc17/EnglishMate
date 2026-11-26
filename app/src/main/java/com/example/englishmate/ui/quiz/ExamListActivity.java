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

/** Danh sách đề thi theo kỹ năng + trình độ. Bấm vào đề để bắt đầu làm bài có giới hạn thời gian. */
public class ExamListActivity extends AppCompatActivity {
    private String skill;
    private String level;
    private int minutes;
    private String skillLabel;
    private final List<String> examIds = new ArrayList<>();
    private final List<String> examTitles = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_exam_list);
        UiUtils.applyInsets(findViewById(R.id.root), true);

        skill = getIntent().getStringExtra(Constants.EXTRA_SKILL);
        level = getIntent().getStringExtra(Constants.EXTRA_LEVEL);
        if (skill == null) skill = Constants.SKILL_CODES[0];
        if (level == null) level = Constants.EXAM_LEVELS[0];
        minutes = ExamCatalog.minutesFor(skill, level);
        skillLabel = Constants.skillLabel(skill);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());
        toolbar.setTitle(skillLabel + " · " + level);
        ((TextView) findViewById(R.id.tvInfo)).setText(
                "Thời gian làm bài: " + minutes + " phút. Hết giờ bài sẽ tự động nộp.");

        ListView lv = findViewById(R.id.lvExams);
        TextView tvEmpty = findViewById(R.id.tvEmpty);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_list_item_1, examTitles);
        lv.setAdapter(adapter);
        lv.setOnItemClickListener((AdapterView<?> parent, View view, int pos, long id) -> {
            String examId = examIds.get(pos);
            String num = examNumber(examId);
            Intent i = new Intent(this, QuizActivity.class);
            i.putExtra(Constants.EXTRA_EXAM_ID, examId);
            i.putExtra(Constants.EXTRA_SKILL, skill);
            i.putExtra(Constants.EXTRA_LEVEL, level);
            i.putExtra(Constants.EXTRA_MINUTES, minutes);
            i.putExtra(Constants.EXTRA_TOPIC, skillLabel + " " + level + " · Đề " + num);
            startActivity(i);
        });

        EnglishRepository.getInstance(this).getExamIds(skill, level, ids -> {
            examIds.clear();
            examTitles.clear();
            if (ids != null) {
                for (String id : ids) {
                    examIds.add(id);
                    examTitles.add("Đề " + examNumber(id) + "  •  " + minutes + " phút");
                }
            }
            adapter.notifyDataSetChanged();
            tvEmpty.setVisibility(examIds.isEmpty() ? View.VISIBLE : View.GONE);
        });
    }

    /** "READING_B1_2" -> "2" */
    private static String examNumber(String examId) {
        return examId.substring(examId.lastIndexOf('_') + 1);
    }
}