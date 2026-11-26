package com.example.englishmate.ui.grammar;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.englishmate.R;
import com.example.englishmate.data.entity.Lesson;
import com.example.englishmate.data.repository.EnglishRepository;
import com.example.englishmate.util.Constants;
import java.util.ArrayList;
import java.util.List;

public class GrammarFragment extends Fragment {
    private final List<Lesson> allLessons = new ArrayList<>();
    private LessonAdapter adapter;
    private String selectedLevel = "Tất cả";
    private TextView tvProgress;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_grammar, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View v, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(v, savedInstanceState);
        Spinner spLevel = v.findViewById(R.id.spGrammarLevel);
        tvProgress = v.findViewById(R.id.tvGrammarProgress);
        String[] levels = {"Tất cả", "A1 – Cơ bản", "A2 – Sơ cấp", "B1 – Trung cấp", "B2 – Trung cao", "C1 – Nâng cao"};
        ArrayAdapter<String> levelAdapter = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_item, levels);
        levelAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spLevel.setAdapter(levelAdapter);
        adapter = new LessonAdapter(lesson -> {
            Intent i = new Intent(requireContext(), LessonDetailActivity.class);
            i.putExtra(Constants.EXTRA_LESSON_ID, lesson.getId());
            startActivity(i);
        });
        RecyclerView rv = v.findViewById(R.id.rvLessons);
        rv.setLayoutManager(new LinearLayoutManager(requireContext()));
        rv.setAdapter(adapter);
        spLevel.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(android.widget.AdapterView<?> parent, View view, int position, long id) {
                selectedLevel = position == 0 ? "Tất cả" : new String[]{"A1", "A2", "B1", "B2", "C1"}[position - 1];
                renderLessons();
            }
            @Override public void onNothingSelected(android.widget.AdapterView<?> parent) { }
        });
        EnglishRepository repository = EnglishRepository.getInstance(requireContext());
        repository.getLessons().observe(getViewLifecycleOwner(), lessons -> {
            allLessons.clear();
            if (lessons != null) allLessons.addAll(lessons);
            renderLessons();
        });
        final int[] counts = {0, 0};
        Runnable renderProgress = () -> tvProgress.setText("Đã hoàn thành " + counts[0] + "/" + counts[1] + " bài ngữ pháp");
        repository.countCompletedLessons().observe(getViewLifecycleOwner(), completed -> {
            counts[0] = completed == null ? 0 : completed;
            renderProgress.run();
        });
        repository.countLessons().observe(getViewLifecycleOwner(), total -> {
            counts[1] = total == null ? 0 : total;
            renderProgress.run();
        });
    }

    private void renderLessons() {
        if (adapter == null) return;
        List<Lesson> filtered = new ArrayList<>();
        for (Lesson lesson : allLessons) {
            if ("Tất cả".equals(selectedLevel) || selectedLevel.equalsIgnoreCase(lesson.getLevel())) filtered.add(lesson);
        }
        adapter.submitList(filtered);
    }
}
