package com.example.englishmate.ui.vocab;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;
import com.example.englishmate.R;
import com.example.englishmate.data.entity.Word;
import java.util.Objects;

public class WordAdapter extends ListAdapter<Word, WordAdapter.VH> {
    public interface Listener {
        void onClick(Word word);
        void onBookmark(Word word);
        void onSpeak(Word word);
    }

    private final Listener listener;

    public WordAdapter(Listener listener) {
        super(DIFF);
        this.listener = listener;
    }

    private static final DiffUtil.ItemCallback<Word> DIFF = new DiffUtil.ItemCallback<Word>() {
        @Override
        public boolean areItemsTheSame(@NonNull Word a, @NonNull Word b) {
            return a.getId() == b.getId();
        }
        @Override
        public boolean areContentsTheSame(@NonNull Word a, @NonNull Word b) {
            return a.getWord().equals(b.getWord())
                    && a.getMeaning().equals(b.getMeaning())
                    && a.getTopic().equals(b.getTopic())
                    && Objects.equals(a.getPronunciation(), b.getPronunciation())
                    && Objects.equals(a.getPartOfSpeech(), b.getPartOfSpeech())
                    && Objects.equals(a.getExample(), b.getExample())
                    && a.isLearned() == b.isLearned()
                    && a.isBookmarked() == b.isBookmarked();
        }
    };

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_word, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        Word w = getItem(position);
        h.tvWord.setText(w.getWord());
        String sub = (w.getPronunciation() == null ? "" : w.getPronunciation())
                + (w.getPartOfSpeech() == null || w.getPartOfSpeech().isEmpty() ? "" : "  (" + w.getPartOfSpeech() + ")");
        h.tvSub.setText(sub);
        h.tvMeaning.setText(w.getMeaning());
        h.ivLearned.setVisibility(w.isLearned() ? View.VISIBLE : View.GONE);
        h.btnBookmark.setImageResource(w.isBookmarked() ? R.drawable.ic_star : R.drawable.ic_star_border);
        h.itemView.setOnClickListener(v -> listener.onClick(w));
        h.btnBookmark.setOnClickListener(v -> listener.onBookmark(w));
        h.btnSpeak.setOnClickListener(v -> listener.onSpeak(w));
    }

    static class VH extends RecyclerView.ViewHolder {
        final TextView tvWord, tvSub, tvMeaning;
        final ImageView ivLearned;
        final ImageButton btnSpeak, btnBookmark;
        VH(@NonNull View v) {
            super(v);
            tvWord = v.findViewById(R.id.tvWord);
            tvSub = v.findViewById(R.id.tvSub);
            tvMeaning = v.findViewById(R.id.tvMeaning);
            ivLearned = v.findViewById(R.id.ivLearned);
            btnSpeak = v.findViewById(R.id.btnSpeak);
            btnBookmark = v.findViewById(R.id.btnBookmark);
        }
    }
}