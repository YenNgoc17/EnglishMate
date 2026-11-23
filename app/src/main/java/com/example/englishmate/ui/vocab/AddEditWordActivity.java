package com.example.englishmate.ui.vocab;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.englishmate.R;
import com.example.englishmate.data.entity.Word;
import com.example.englishmate.data.repository.EnglishRepository;
import com.example.englishmate.util.Constants;
import com.example.englishmate.util.UiUtils;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class AddEditWordActivity extends AppCompatActivity {
    private EnglishRepository repo;
    private Word editing;   // null = đang thêm mới
    private TextInputLayout tilWord, tilMeaning;
    private TextInputEditText etWord, etPron, etMeaning, etExample;
    private Spinner spTopic, spPos;
    private MaterialButton btnSave;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_word);
        UiUtils.applyInsets(findViewById(R.id.root), true);
        repo = EnglishRepository.getInstance(this);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());
        tilWord = findViewById(R.id.tilWord);
        tilMeaning = findViewById(R.id.tilMeaning);
        etWord = findViewById(R.id.etWord);
        etPron = findViewById(R.id.etPron);
        etMeaning = findViewById(R.id.etMeaning);
        etExample = findViewById(R.id.etExample);
        spTopic = findViewById(R.id.spTopic);
        spPos = findViewById(R.id.spPos);
        btnSave = findViewById(R.id.btnSave);

        spTopic.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, Constants.WORD_TOPICS));
        spPos.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, Constants.WORD_POS));

        long id = getIntent().getLongExtra(Constants.EXTRA_WORD_ID, -1);
        if (id != -1) {
            toolbar.setTitle("Sửa từ vựng");
            repo.getWordOnce(id, w -> {
                if (w == null) { finish(); return; }
                editing = w;
                etWord.setText(w.getWord());
                etPron.setText(w.getPronunciation());
                etMeaning.setText(w.getMeaning());
                etExample.setText(w.getExample());
                for (int i = 0; i < Constants.WORD_TOPICS.length; i++)
                    if (Constants.WORD_TOPICS[i].equals(w.getTopic())) spTopic.setSelection(i);
                for (int i = 0; i < Constants.WORD_POS.length; i++)
                    if (Constants.WORD_POS[i].equals(w.getPartOfSpeech())) spPos.setSelection(i);
            });
        } else {
            toolbar.setTitle("Thêm từ mới");
        }
        btnSave.setOnClickListener(v -> save());
    }

    private String text(TextInputEditText et) {
        return et.getText() == null ? "" : et.getText().toString().trim();
    }

    private void save() {
        String word = text(etWord);
        String meaning = text(etMeaning);

        tilWord.setError(null);
        tilMeaning.setError(null);
        boolean ok = true;
        if (word.isEmpty()) { tilWord.setError("Vui lòng nhập từ tiếng Anh"); ok = false; }
        if (meaning.isEmpty()) { tilMeaning.setError("Vui lòng nhập nghĩa tiếng Việt"); ok = false; }
        if (!ok) return;

        btnSave.setEnabled(false);
        long excludeId = editing == null ? -1 : editing.getId();
        repo.isDuplicate(word, excludeId, dup -> {
            if (dup) {
                tilWord.setError("Từ này đã có trong danh sách");
                btnSave.setEnabled(true);
                return;
            }
            doSave(word, meaning);
        });
    }

    private void doSave(String word, String meaning) {
        String topic = Constants.WORD_TOPICS[spTopic.getSelectedItemPosition()];
        String pos = Constants.WORD_POS[spPos.getSelectedItemPosition()];
        if (editing == null) {
            Word w = new Word(word, text(etPron), pos, meaning, text(etExample), topic, true);
            repo.insertWord(w, () -> {
                Toast.makeText(this, "Đã thêm từ mới", Toast.LENGTH_SHORT).show();
                finish();
            });
        } else {
            editing.setWord(word);
            editing.setPronunciation(text(etPron));
            editing.setPartOfSpeech(pos);
            editing.setMeaning(meaning);
            editing.setExample(text(etExample));
            editing.setTopic(topic);
            repo.updateWord(editing, () -> {
                Toast.makeText(this, "Đã cập nhật", Toast.LENGTH_SHORT).show();
                finish();
            });
        }
    }
}