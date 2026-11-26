package com.example.englishmate.ui.vocab;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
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
import com.google.android.material.chip.Chip;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;

public class VocabFragment extends Fragment {
    private WordViewModel vm;
    private WordAdapter adapter;
    private TtsHelper tts;
    private TextInputEditText etSearch;
    private Spinner spTopic, spPos;
    private Chip chipFav;
    private TextView tvEmpty, tvWordCount;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_vocab, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View v, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(v, savedInstanceState);
        tts = new TtsHelper(requireContext());
        vm = new ViewModelProvider(this).get(WordViewModel.class);
        etSearch = v.findViewById(R.id.etSearch);
        spTopic = v.findViewById(R.id.spTopic);
        spPos = v.findViewById(R.id.spPos);
        chipFav = v.findViewById(R.id.chipFav);
        tvEmpty = v.findViewById(R.id.tvEmpty);
        tvWordCount = v.findViewById(R.id.tvWordCount);
        RecyclerView rv = v.findViewById(R.id.rvWords);
        FloatingActionButton fab = v.findViewById(R.id.fabAdd);

        adapter = new WordAdapter(new WordAdapter.Listener() {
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

        spTopic.setAdapter(new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_dropdown_item,
                Constants.withAll(Constants.WORD_TOPICS)));
        spPos.setAdapter(new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_dropdown_item,
                Constants.withAll(Constants.WORD_POS)));

        vm.getWords().observe(getViewLifecycleOwner(), list -> {
            adapter.submitList(list);
            int count = list == null ? 0 : list.size();
            tvWordCount.setText("Đang hiển thị " + count + " từ vựng");
            tvEmpty.setVisibility(count == 0 ? View.VISIBLE : View.GONE);
        });

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void afterTextChanged(Editable s) { applyFilter(); }
        });
        AdapterView.OnItemSelectedListener filterListener = new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> p, View view, int pos, long id) { applyFilter(); }
            @Override
            public void onNothingSelected(AdapterView<?> p) { }
        };
        spTopic.setOnItemSelectedListener(filterListener);
        spPos.setOnItemSelectedListener(filterListener);
        chipFav.setOnCheckedChangeListener((btn, checked) -> applyFilter());

        // AddEditWordActivity sẽ làm ở Bước 7
        fab.setOnClickListener(x ->
                startActivity(new Intent(requireContext(), AddEditWordActivity.class)));
    }

    private void applyFilter() {
        String keyword = etSearch.getText() == null ? ""
                : etSearch.getText().toString().trim().replace("%", "").replace("_", "");        int t = spTopic.getSelectedItemPosition();
        String topic = t <= 0 ? Constants.ALL : Constants.WORD_TOPICS[t - 1];
        int p = spPos.getSelectedItemPosition();
        String pos = p <= 0 ? Constants.ALL : Constants.WORD_POS[p - 1];
        vm.setFilter(keyword, topic, pos, chipFav.isChecked());
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (tts != null) { tts.shutdown(); tts = null; }
    }
}