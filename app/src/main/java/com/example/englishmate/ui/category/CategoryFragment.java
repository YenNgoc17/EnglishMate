package com.example.englishmate.ui.category;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.englishmate.MainActivity;
import com.example.englishmate.R;
import com.example.englishmate.ui.vocab.MyWordsActivity;
import com.example.englishmate.ui.skills.SkillPracticeFragment;
import com.example.englishmate.util.Constants;


public class CategoryFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_category, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View v, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(v, savedInstanceState);
        MainActivity main = (MainActivity) requireActivity();
        v.findViewById(R.id.cardSkillPractice).setOnClickListener(x ->
                getParentFragmentManager().beginTransaction()
                        .replace(R.id.fragment_container, new SkillPracticeFragment())
                        .addToBackStack("skill_practice").commit());
        v.findViewById(R.id.cardVocab).setOnClickListener(x -> main.openSection(Constants.SECTION_VOCAB));
        v.findViewById(R.id.cardGrammar).setOnClickListener(x -> main.openSection(Constants.SECTION_GRAMMAR));
        v.findViewById(R.id.cardQuiz).setOnClickListener(x -> main.openSection(Constants.SECTION_QUIZ));
        v.findViewById(R.id.cardFavorite).setOnClickListener(x -> main.openSection(Constants.SECTION_FAVORITE));
        v.findViewById(R.id.cardMyWords).setOnClickListener(x ->
                startActivity(new Intent(requireContext(), MyWordsActivity.class)));
    }
}
