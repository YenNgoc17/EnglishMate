package com.example.englishmate.ui.vocab;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.englishmate.R;
import com.example.englishmate.data.entity.Word;
import com.example.englishmate.data.repository.EnglishRepository;
import com.example.englishmate.util.Constants;
import com.example.englishmate.util.TtsHelper;
import com.example.englishmate.util.UiUtils;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

public class WordDetailActivity extends AppCompatActivity {
    private EnglishRepository repo;
    private TtsHelper tts;
    private boolean autoSpoken = false;   // chỉ tự đọc một lần mỗi lần mở màn
    private Word current;
    private long wordId;
    private MaterialToolbar toolbar;
    private TextView tvWord, tvPron, tvPos, tvMeaning, tvExample, tvTopic;
    private Button btnLearned, btnBookmark;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_word_detail);
        UiUtils.applyInsets(findViewById(R.id.root), true);
        repo = EnglishRepository.getInstance(this);
        tts = new TtsHelper(this);
        wordId = getIntent().getLongExtra(Constants.EXTRA_WORD_ID, -1);

        toolbar = findViewById(R.id.toolbar);
        tvWord = findViewById(R.id.tvWord);
        tvPron = findViewById(R.id.tvPron);
        tvPos = findViewById(R.id.tvPos);
        tvMeaning = findViewById(R.id.tvMeaning);
        tvExample = findViewById(R.id.tvExample);
        tvTopic = findViewById(R.id.tvTopic);
        btnLearned = findViewById(R.id.btnLearned);
        btnBookmark = findViewById(R.id.btnBookmark);

        toolbar.setNavigationOnClickListener(v -> finish());
        toolbar.inflateMenu(R.menu.menu_word_detail);
        toolbar.setOnMenuItemClickListener(item -> {
            if (current == null) return false;
            if (item.getItemId() == R.id.action_edit) {
                Intent i = new Intent(this, AddEditWordActivity.class);
                i.putExtra(Constants.EXTRA_WORD_ID, current.getId());
                startActivity(i);
                return true;
            } else if (item.getItemId() == R.id.action_delete) {
                confirmDelete();
                return true;
            }
            return false;
        });

        findViewById(R.id.btnSpeak).setOnClickListener(v -> {
            if (current != null && !tts.speak(current.getWord())) {
                Toast.makeText(this, tts.errorMessage(), Toast.LENGTH_SHORT).show();
            }
        });
        findViewById(R.id.btnSpeakExample).setOnClickListener(v -> {
            if (current != null && current.getExample() != null && !current.getExample().isEmpty()) {
                if (!tts.speak(current.getExample())) {
                    Toast.makeText(this, tts.errorMessage(), Toast.LENGTH_SHORT).show();
                }
            }
        });
        btnLearned.setOnClickListener(v -> repo.toggleLearned(wordId));
        btnBookmark.setOnClickListener(v -> repo.toggleBookmark(wordId));

        repo.getWord(wordId).observe(this, w -> {
            if (w == null) return;
            current = w;
            bind(w);
            if (!autoSpoken) {
                autoSpoken = true;
                boolean auto = getSharedPreferences("app_settings", MODE_PRIVATE)
                        .getBoolean("auto_speech", true);
                // Đợi 700 ms để bộ đọc khởi tạo xong rồi mới đọc
                if (auto) tvWord.postDelayed(() -> { if (tts != null) tts.speak(w.getWord()); }, 700);
            }
        });

    }

    private void bind(Word w) {
        tvWord.setText(w.getWord());
        tvPron.setText(w.getPronunciation() == null ? "" : w.getPronunciation());
        tvPos.setText(w.getPartOfSpeech() == null || w.getPartOfSpeech().isEmpty() ? "" : "(" + w.getPartOfSpeech() + ")");
        tvMeaning.setText(w.getMeaning());
        tvExample.setText(w.getExample() == null || w.getExample().isEmpty() ? "(Chưa có ví dụ)" : w.getExample());
        tvTopic.setText("Chủ đề: " + w.getTopic() + (w.isCustom() ? "  •  Từ của tôi" : ""));
        btnLearned.setText(w.isLearned() ? "Bỏ đánh dấu đã thuộc" : "Đánh dấu đã thuộc");
        btnBookmark.setText(w.isBookmarked() ? "Bỏ yêu thích" : "Thêm vào yêu thích");
        toolbar.getMenu().findItem(R.id.action_edit).setVisible(w.isCustom());
        toolbar.getMenu().findItem(R.id.action_delete).setVisible(w.isCustom());
    }

    private void confirmDelete() {
        new MaterialAlertDialogBuilder(this)
                .setTitle("Xóa từ vựng")
                .setMessage("Bạn có chắc muốn xóa \"" + current.getWord() + "\"?")
                .setPositiveButton("Xóa", (d, which) ->
                        repo.deleteWord(current, () -> {
                            Toast.makeText(this, "Đã xóa", Toast.LENGTH_SHORT).show();
                            finish();
                        }))
                .setNegativeButton("Hủy", null)
                .show();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (tts != null) tts.shutdown();
    }
}