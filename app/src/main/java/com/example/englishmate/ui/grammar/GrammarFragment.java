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
        EnglishRepository.getInstance(requireContext())
                .getLessons()
                .observe(getViewLifecycleOwner(), adapter::submitList);
    }

}
