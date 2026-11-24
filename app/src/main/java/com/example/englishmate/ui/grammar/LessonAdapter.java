package com.example.englishmate.ui.grammar;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;
import com.example.englishmate.R;
import com.example.englishmate.data.entity.Lesson;

public class LessonAdapter extends ListApdapter<Lesson, LessonAdapter.VH> {
    public interface Listener {
        void onClick(Lesson lesson);
    }

    private final Listener listener;
    public LessonAdapter(Listener listener) {
        super(DIFF);
        this.listener = listener;
    }

    private static final DiffUtil.ItemCallback<Lesson> DIFF = new DiffUtil.ItemCallback<Lesson>() {
        @Override
        public boolean areItemsTheSame(@NonNull Lesson a, @NonNull Lesson b) {
            return a.getId() == b.getId();
        }
        @Override
        public boolean areContentsTheSame(@NonNull Lesson a, @NonNull Lesson b) {
            return a.getTitle().equals(b.getTitle()) && a.isCompleted() == b.isCompleted();
        }
    };
    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new VH(LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_lesson, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        Lesson l = getItem(position);
        h.tvTitle.setText(l.getTitle());
        h.tvMeta.setText(l.getCategory() + "  •  Trình độ " + l.getLevel());
        h.ivDone.setVisibility(l.isCompleted() ? View.VISIBLE : View.INVISIBLE);
        h.itemView.setOnClickListener(v -> listener.onClick(l));
    }

    static class VH extends RecyclerView.ViewHolder {
        final TextView tvTitle, tvMeta;
        final ImageView ivDone;
        VH(@NonNull View v) {
            super(v);
            tvTitle = v.findViewById(R.id.tvTitle);
            tvMeta = v.findViewById(R.id.tvMeta);
            ivDone = v.findViewById(R.id.ivDone);
        }
    }

}
