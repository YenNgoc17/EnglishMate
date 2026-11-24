package com.example.englishmate.ui.vocab;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.englishmate.R;
import com.example.englishmate.data.entity.Word;
import com.example.englishmate.util.Constants;
import com.example.englishmate.util.TtsHelper;
import com.google.android.material.textfield.TextInputEditText;

public class FavoriteFragment extends Fragment {
    private WordViewModel vm;
    private TtsHelper tts;
    private TextInputEditText etSearch;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_favorite, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View v, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(v, savedInstanceState);
        tts = new TtsHelper(requireContext());
        vm = new ViewModelProvider(this).get(WordViewModel.class);
        etSearch = v.findViewById(R.id.etFavSearch);
        TextView tvEmpty = v.findViewById(R.id.tvFavEmpty);
        RecyclerView rv = v.findViewById(R.id.rvFavorites);

        WordAdapter adapter = new WordAdapter(new WordAdapter.Listener() {
            @Override
            public void onClick(Word w) {
                Intent i = new Intent(requireContext(), WordDetailActivity.class);
                i.putExtra(Constants.EXTRA_WORD_ID, w.getId());
                startActivity(i);
            }
            @Override
            public void onBookmark(Word w) { vm.toggleBookmark(w.getId()); }
            @Override
            public void onSpeak(Word w) {
                if (!tts.speak(w.getWord())) {
                    Toast.makeText(requireContext(), tts.errorMessage(), Toast.LENGTH_SHORT).show();
                }
            }
        });
        rv.setLayoutManager(new LinearLayoutManager(requireContext()));
        rv.setAdapter(adapter);

        vm.getWords().observe(getViewLifecycleOwner(), list -> {
            adapter.submitList(list);
            tvEmpty.setVisibility(list == null || list.isEmpty() ? View.VISIBLE : View.GONE);
        });

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void afterTextChanged(Editable s) { applyFilter(); }
        });
        applyFilter();
    }

    private void applyFilter() {
        String keyword = etSearch.getText() == null ? ""
                : etSearch.getText().toString().trim().replace("%", "").replace("_", "");
        vm.setFilter(keyword, Constants.ALL, Constants.ALL, true);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (tts != null) { tts.shutdown(); tts = null; }
    }
}