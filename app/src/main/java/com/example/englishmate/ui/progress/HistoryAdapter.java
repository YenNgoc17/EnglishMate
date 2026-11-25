package com.example.englishmate.ui.progress;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.example.englishmate.R;
import com.example.englishmate.data.entity.QuizResult;
import com.example.englishmate.util.UiUtils;

import java.util.Locale;

/** Danh sách lịch sử làm bài kiểm tra (bấm vào một dòng để xem lại chi tiết). */
public class HistoryAdapter extends ListAdapter<QuizResult, HistoryAdapter.VH> {

    public interface Listener {
        void onClick(QuizResult result);
    }

    private final Listener listener;

    public HistoryAdapter(Listener listener) {
        super(DIFF);
        this.listener = listener;
    }

    private static final DiffUtil.ItemCallback<QuizResult> DIFF = new DiffUtil.ItemCallback<QuizResult>() {
        @Override
        public boolean areItemsTheSame(@NonNull QuizResult a, @NonNull QuizResult b) {
            return a.getId() == b.getId();
        }

        @Override
        public boolean areContentsTheSame(@NonNull QuizResult a, @NonNull QuizResult b) {
            return a.getScore() == b.getScore() && a.getCompletedAt() == b.getCompletedAt();
        }
    };

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new VH(LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_history, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        QuizResult r = getItem(position);
        String topicLabel = "ALL".equals(r.getTopic()) ? "Tất cả chủ đề" : r.getTopic();
        h.tvTitle.setText(topicLabel + "  •  " + r.getCorrectAnswers() + "/" + r.getTotalQuestions() + " đúng");
        h.tvSub.setText(UiUtils.formatDate(r.getCompletedAt()) + "  •  " + r.getDurationSec() + " giây");
        h.tvScore.setText(String.format(Locale.getDefault(), "%.1f", r.getScore()));
        h.itemView.setOnClickListener(v -> listener.onClick(r));
    }

    static class VH extends RecyclerView.ViewHolder {
        final TextView tvTitle, tvSub, tvScore;

        VH(@NonNull View v) {
            super(v);
            tvTitle = v.findViewById(R.id.tvHistTitle);
            tvSub = v.findViewById(R.id.tvHistSub);
            tvScore = v.findViewById(R.id.tvHistScore);
        }
    }
}
