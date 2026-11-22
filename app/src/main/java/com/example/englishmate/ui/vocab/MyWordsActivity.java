package com.example.englishmate.ui.vocab;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.englishmate.R;
import com.example.englishmate.data.entity.Word;
import com.example.englishmate.data.repository.EnglishRepository;
import com.example.englishmate.util.Constants;
import com.example.englishmate.util.TtsHelper;
import com.example.englishmate.util.UiUtils;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.snackbar.Snackbar;

public class MyWordsActivity extends AppCompatActivity {
    private EnglishRepository repo;
    private TtsHelper tts;
    private WordAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_words);
        UiUtils.applyInsets(findViewById(R.id.my_words_root), true);
        repo = EnglishRepository.getInstance(this);
        tts = new TtsHelper(this);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());
        TextView tvEmpty = findViewById(R.id.tvMyWordsEmpty);
        RecyclerView rv = findViewById(R.id.rvMyWords);
        FloatingActionButton fab = findViewById(R.id.fabAddMyWord);

        adapter = new WordAdapter(new WordAdapter.Listener() {
            @Override
            public void onClick(Word w) {
                Intent i = new Intent(MyWordsActivity.this, WordDetailActivity.class);
                i.putExtra(Constants.EXTRA_WORD_ID, w.getId());
                startActivity(i);
            }
            @Override
            public void onBookmark(Word w) { repo.toggleBookmark(w.getId()); }
            @Override
            public void onSpeak(Word w) {
                if (!tts.speak(w.getWord())) {
                    Toast.makeText(MyWordsActivity.this, tts.errorMessage(), Toast.LENGTH_SHORT).show();
                }
            }
        });
        rv.setLayoutManager(new LinearLayoutManager(this));
        rv.setAdapter(adapter);

        repo.getCustomWords().observe(this, list -> {
            adapter.submitList(list);
            tvEmpty.setVisibility(list == null || list.isEmpty() ? View.VISIBLE : View.GONE);
        });

        fab.setOnClickListener(v -> startActivity(new Intent(this, AddEditWordActivity.class)));

        new ItemTouchHelper(new ItemTouchHelper.SimpleCallback(0,
                ItemTouchHelper.LEFT | ItemTouchHelper.RIGHT) {
            @Override
            public boolean onMove(@NonNull RecyclerView r, @NonNull RecyclerView.ViewHolder a,
                                  @NonNull RecyclerView.ViewHolder b) { return false; }

            @Override
            public void onSwiped(@NonNull RecyclerView.ViewHolder holder, int direction) {
                int pos = holder.getBindingAdapterPosition();
                if (pos == RecyclerView.NO_POSITION) return;
                confirmDelete(adapter.getCurrentList().get(pos), pos);
            }
        }).attachToRecyclerView(rv);
    }

    private void confirmDelete(Word w, int position) {
        new MaterialAlertDialogBuilder(this)
                .setTitle("Xóa từ vựng")
                .setMessage("Bạn có chắc muốn xóa \"" + w.getWord() + "\"?")
                .setPositiveButton("Xóa", (d, which) ->
                        repo.deleteWord(w, () ->
                                Snackbar.make(findViewById(R.id.my_words_root), "Đã xóa", Snackbar.LENGTH_LONG)
                                        .setAction("Hoàn tác", v -> repo.insertWord(w, null))
                                        .show()))
                .setNegativeButton("Hủy", (d, which) -> adapter.notifyItemChanged(position))
                .setOnCancelListener(d -> adapter.notifyItemChanged(position))
                .show();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (tts != null) tts.shutdown();
    }
}