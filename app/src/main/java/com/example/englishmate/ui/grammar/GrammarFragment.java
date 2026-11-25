package com.example.englishmate.ui.grammar;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.widget.TextView;
import com.example.englishmate.R;
import com.example.englishmate.data.repository.EnglishRepository;
import com.example.englishmate.util.Constants;

public class GrammarFragment extends Fragment{
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_grammar, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View v, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(v, savedInstanceState);
        LessonAdapter adapter = new LessonAdapter(lesson -> {
            Intent i = new Intent(requireContext(), LessonDetailActivity.class);
            i.putExtra(Constants.EXTRA_LESSON_ID, lesson.getId());
            startActivity(i);
        });
        RecyclerView rv = v.findViewById(R.id.rvLessons);
        rv.setLayoutManager(new LinearLayoutManager(requireContext()));
        rv.setAdapter(adapter);
        EnglishRepository repository = EnglishRepository.getInstance(requireContext());
        repository.getLessons().observe(getViewLifecycleOwner(), adapter::submitList);
        TextView tvProgress = v.findViewById(R.id.tvGrammarProgress);
        final int[] counts = {0, 0}; // [đã hoàn thành, tổng số]
        Runnable renderProgress = () -> tvProgress.setText(
                "Đã hoàn thành " + counts[0] + "/" + counts[1] + " bài ngữ pháp");
        repository.countCompletedLessons().observe(getViewLifecycleOwner(), completed -> {
            counts[0] = completed == null ? 0 : completed;
            renderProgress.run();
        });
        repository.countLessons().observe(getViewLifecycleOwner(), total -> {
            counts[1] = total == null ? 0 : total;
            renderProgress.run();
        });
    }

}
