package com.example.englishmate.ui.quiz;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Spinner;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.englishmate.R;
import com.example.englishmate.util.Constants;

/**
 * Tab Kiểm tra:
 *  - Đề thi mô phỏng: chọn kỹ năng (Nghe/Nói/Đọc/Viết) + trình độ -> danh sách đề có tính giờ.
 *  - Luyện nhanh: 5/10 câu từ vựng/ngữ pháp, không tính giờ.
 */
public class QuizFragment extends Fragment {
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_quiz, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View v, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(v, savedInstanceState);

        // ---- Đề thi ----
        Spinner spSkill = v.findViewById(R.id.spSkill);
        Spinner spLevel = v.findViewById(R.id.spLevel);
        spSkill.setAdapter(new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_dropdown_item, Constants.SKILL_LABELS));
        spLevel.setAdapter(new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_dropdown_item, Constants.EXAM_LEVELS));
        v.findViewById(R.id.btnExamList).setOnClickListener(x -> {
            int sp = spSkill.getSelectedItemPosition();
            String skillCode = Constants.SKILL_CODES[sp];
            String level = Constants.EXAM_LEVELS[spLevel.getSelectedItemPosition()];
            Intent i = new Intent(requireContext(), ExamListActivity.class);
            i.putExtra(Constants.EXTRA_SKILL, skillCode);
            i.putExtra(Constants.EXTRA_LEVEL, level);
            startActivity(i);
        });

        // ---- Luyện nhanh ----
        Spinner spTopic = v.findViewById(R.id.spQuizTopic);
        Spinner spCount = v.findViewById(R.id.spQuizCount);
        spTopic.setAdapter(new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_dropdown_item,
                Constants.withAll(Constants.QUIZ_TOPICS)));
        spCount.setAdapter(new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_dropdown_item,
                new String[]{"5 câu", "10 câu"}));
        v.findViewById(R.id.btnStartQuiz).setOnClickListener(x -> {
            int tp = spTopic.getSelectedItemPosition();
            String topic = tp <= 0 ? Constants.ALL : Constants.QUIZ_TOPICS[tp - 1];
            int count = spCount.getSelectedItemPosition() == 0 ? 5 : 10;
            Intent i = new Intent(requireContext(), QuizActivity.class);
            i.putExtra(Constants.EXTRA_TOPIC, topic);
            i.putExtra(Constants.EXTRA_COUNT, count);
            startActivity(i);
        });
    }
}