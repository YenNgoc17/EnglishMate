package com.example.englishmate.ui.ai;

import android.app.Activity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.core.content.ContextCompat;

import com.example.englishmate.R;
import com.example.englishmate.ai.exercise.AiExercise;
import com.example.englishmate.ai.exercise.AiProgressStore;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.progressindicator.CircularProgressIndicator;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

final class AiResultView {
    interface Listener {
        void onRetryWrong();

        void onClose();
    }

    private final Activity activity;
    private final AiProgressStore store;
    private TextView tvFilter;
    private MaterialButton btnRetryWrong;
    private boolean onlyWrong;
    private AiExercise exercise;
    private String[] given;
    private boolean[] correct;

    AiResultView(Activity activity, AiProgressStore store) {
        this.activity = activity;
        this.store = store;
    }

    static String formatTime(long seconds) {
        return String.format(Locale.US, "%02d:%02d", seconds / 60, seconds % 60);
    }

    void bind(Listener listener) {
        tvFilter = activity.findViewById(R.id.tvFilter);
        btnRetryWrong = activity.findViewById(R.id.btnRetryWrong);
        tvFilter.setOnClickListener(v -> {
            onlyWrong = !onlyWrong;
            tvFilter.setText(onlyWrong ? R.string.ai_filter_wrong : R.string.ai_filter_all);
            buildReview();
        });
        activity.findViewById(R.id.btnBackResult).setOnClickListener(v -> listener.onClose());
        activity.findViewById(R.id.btnNewExercise).setOnClickListener(v -> listener.onClose());
        btnRetryWrong.setOnClickListener(v -> listener.onRetryWrong());
    }

    void render(AiExercise exercise, String[] given, boolean[] correct, long seconds) {
        this.exercise = exercise;
        this.given = given;
        this.correct = correct;

        int total = correct.length;
        int right = 0;
        List<String> mistakes = new ArrayList<>();
        for (int i = 0; i < total; i++) {
            if (correct[i]) {
                right++;
            } else {
                mistakes.add(AiAnswerChecker.mistakeKey(exercise.questions.get(i)));
            }
        }
        int wrong = total - right;
        int percent = Math.round(right * 100f / total);

        int previous = store.lastPercent();
        int xp = right * 10 + 20;
        store.recordSession(xp, percent);
        if (!mistakes.isEmpty()) store.addMistakes(mistakes);

        String name = displayName();
        ((CircularProgressIndicator) activity.findViewById(R.id.ringScore)).setProgress(percent);
        setText(R.id.tvScore, right + "/" + total);
        setText(R.id.tvPercent, percent + "%");
        setText(R.id.tvGrade, percent >= 90 ? R.string.ai_grade_excellent
                : percent >= 80 ? R.string.ai_grade_good
                : percent >= 50 ? R.string.ai_grade_fair : R.string.ai_grade_try);
        setText(R.id.tvVerdict, activity.getString(percent >= 80 ? R.string.ai_verdict_great
                : percent >= 50 ? R.string.ai_verdict_good : R.string.ai_verdict_try, name));
        setText(R.id.tvVerdictMessage, percent >= 80 ? R.string.ai_msg_great
                : percent >= 50 ? R.string.ai_msg_good : R.string.ai_msg_try);
        setText(R.id.tvStreak, activity.getString(R.string.ai_streak, store.streak()));
        setText(R.id.tvXp, activity.getString(R.string.ai_xp, xp, store.totalXp()));
        setText(R.id.tvCorrect, String.valueOf(right));
        setText(R.id.tvWrong, String.valueOf(wrong));
        setText(R.id.tvTime, formatTime(seconds));
        setText(R.id.tvReviewTitle, activity.getString(R.string.ai_review_title, total));

        View trend = activity.findViewById(R.id.cardTrend);
        if (previous >= 0) {
            int diff = percent - previous;
            setText(R.id.tvTrendTitle, diff > 0 ? activity.getString(R.string.ai_trend_up, diff)
                    : diff < 0 ? activity.getString(R.string.ai_trend_down, diff)
                    : activity.getString(R.string.ai_trend_same));
            setText(R.id.tvTrendSub, activity.getString(R.string.ai_trend_sub, previous));
            trend.setVisibility(View.VISIBLE);
        } else {
            trend.setVisibility(View.GONE);
        }

        btnRetryWrong.setVisibility(wrong > 0 ? View.VISIBLE : View.GONE);
        btnRetryWrong.setText(activity.getString(R.string.ai_retry_wrong, wrong));
        onlyWrong = false;
        tvFilter.setText(R.string.ai_filter_all);
        buildReview();
    }

    private void buildReview() {
        LinearLayout list = activity.findViewById(R.id.listReview);
        list.removeAllViews();
        for (int i = 0; i < correct.length; i++) {
            AiExercise.Question q = exercise.questions.get(i);
            boolean ok = correct[i];
            if (onlyWrong && ok) continue;

            MaterialCardView item = (MaterialCardView) activity.getLayoutInflater()
                    .inflate(R.layout.item_ai_review, list, false);
            ((TextView) item.findViewById(R.id.tvIndex)).setText(String.valueOf(i + 1));
            ((TextView) item.findViewById(R.id.tvKind)).setText(kindLabel(q.kind()));
            TextView badge = item.findViewById(R.id.tvBadge);
            badge.setText(ok ? R.string.ai_badge_correct : R.string.ai_badge_review);
            badge.setTextColor(color(ok ? R.color.ai_correct : R.color.ai_wrong));

            String shown;
            switch (q.kind()) {
                case AiExercise.DICTATION: shown = "🔊 " + q.answer; break;
                case AiExercise.ORDER: shown = q.translation == null || q.translation.isEmpty()
                        ? q.answer : q.translation; break;
                default: shown = q.prompt;
            }
            ((TextView) item.findViewById(R.id.tvQuestion)).setText(shown);

            String chosen = given[i] == null || given[i].isEmpty()
                    ? activity.getString(R.string.ai_not_answered) : given[i];
            TextView tvChoice = item.findViewById(R.id.tvChoice);
            tvChoice.setText(activity.getString(
                    ok ? R.string.ai_choice_correct : R.string.ai_choice_wrong, chosen));
            tvChoice.setTextColor(color(ok ? R.color.ai_correct : R.color.ai_wrong));

            TextView tvAnswer = item.findViewById(R.id.tvAnswer);
            tvAnswer.setText(activity.getString(R.string.ai_correct_answer, q.correctText()));
            tvAnswer.setVisibility(ok ? View.GONE : View.VISIBLE);

            boolean hasExplain = q.explanation != null && !q.explanation.trim().isEmpty();
            ((TextView) item.findViewById(R.id.tvExplain)).setText(hasExplain ? q.explanation : "");
            item.findViewById(R.id.boxExplain).setVisibility(hasExplain ? View.VISIBLE : View.GONE);

            item.setStrokeColor(color(ok ? R.color.ai_stroke : R.color.ai_wrong));
            list.addView(item);
        }
    }

    private int kindLabel(String kind) {
        switch (kind) {
            case AiExercise.FILL: return R.string.ai_kind_fill;
            case AiExercise.DICTATION: return R.string.ai_kind_dictation;
            case AiExercise.ORDER: return R.string.ai_kind_order;
            default: return R.string.ai_kind_mcq;
        }
    }

    private String displayName() {
        try {
            com.google.firebase.auth.FirebaseUser user =
                    com.google.firebase.auth.FirebaseAuth.getInstance().getCurrentUser();
            if (user != null) {
                String n = user.getDisplayName();
                if (n != null && !n.trim().isEmpty()) return n.trim();
                String mail = user.getEmail();
                if (mail != null && mail.contains("@")) return mail.substring(0, mail.indexOf('@'));
            }
        } catch (Exception ignored) {
        }
        return activity.getString(R.string.ai_default_name);
    }

    private void setText(int viewId, CharSequence text) {
        ((TextView) activity.findViewById(viewId)).setText(text);
    }

    private void setText(int viewId, int stringRes) {
        ((TextView) activity.findViewById(viewId)).setText(stringRes);
    }

    private int color(int res) {
        return ContextCompat.getColor(activity, res);
    }
}
