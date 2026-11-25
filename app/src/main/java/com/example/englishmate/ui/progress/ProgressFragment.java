package com.example.englishmate.ui.progress;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.englishmate.R;
import com.example.englishmate.ai.exercise.AiProgressStore;
import com.example.englishmate.data.ProgressSyncManager;
import com.example.englishmate.data.entity.QuizResult;
import com.example.englishmate.data.repository.EnglishRepository;
import com.example.englishmate.ui.quiz.ResultActivity;
import com.example.englishmate.util.Constants;
import com.example.englishmate.util.UiUtils;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.progressindicator.LinearProgressIndicator;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Tiến độ học: thống kê thật từ Room, lịch sử làm bài, gợi ý ôn tập theo quy tắc đơn giản
 * và đồng bộ bản tóm tắt lên Firestore theo tài khoản.
 */
public class ProgressFragment extends Fragment {

    private static final int MAX_HISTORY = 20;
    private static final long SYNC_DELAY_MS = 1500;

    // 6 nguồn dữ liệu LiveData; đủ cả 6 mới coi là "đã tải xong" (tránh đồng bộ số 0 giả)
    private static final int B_WORDS = 1, B_LEARNED = 2, B_LESSONS = 4, B_DONE = 8, B_AVG = 16, B_RESULTS = 32;
    private static final int ALL_LOADED = 63;
    private int loadedMask = 0;

    private int wordTotal, wordLearned, lessonTotal, lessonDone, quizCount;
    private double avgScore = 0;
    private List<QuizResult> results;

    private TextView tvWords, tvLessons, tvQuiz, tvAi, tvSuggest, tvHistEmpty, tvSync;
    private LinearProgressIndicator pbWords, pbLessons;
    private MaterialButton btnSync;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable autoSync = () -> pushNow(false);
    private boolean pullDone = false;                       // đã đọc trạng thái đồng bộ từ Firestore chưa
    private ProgressSyncManager.Summary cloud = null;       // bản đã lưu trên tài khoản (nếu có)
    private boolean syncing = false;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_progress, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View v, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(v, savedInstanceState);
        EnglishRepository repo = EnglishRepository.getInstance(requireContext());

        tvWords = v.findViewById(R.id.tvStatWords);
        tvLessons = v.findViewById(R.id.tvStatLessons);
        tvQuiz = v.findViewById(R.id.tvStatQuiz);
        tvAi = v.findViewById(R.id.tvStatAi);
        tvSuggest = v.findViewById(R.id.tvSuggest);
        tvHistEmpty = v.findViewById(R.id.tvHistEmpty);
        tvSync = v.findViewById(R.id.tvSync);
        pbWords = v.findViewById(R.id.pbStatWords);
        pbLessons = v.findViewById(R.id.pbStatLessons);
        btnSync = v.findViewById(R.id.btnSync);

        HistoryAdapter adapter = new HistoryAdapter(this::openReview);
        RecyclerView rv = v.findViewById(R.id.rvHistory);
        rv.setLayoutManager(new LinearLayoutManager(requireContext()));
        rv.setAdapter(adapter);

        repo.countWords().observe(getViewLifecycleOwner(), n -> {
            wordTotal = n == null ? 0 : n; loadedMask |= B_WORDS; refresh(); });
        repo.countLearnedWords().observe(getViewLifecycleOwner(), n -> {
            wordLearned = n == null ? 0 : n; loadedMask |= B_LEARNED; refresh(); });
        repo.countLessons().observe(getViewLifecycleOwner(), n -> {
            lessonTotal = n == null ? 0 : n; loadedMask |= B_LESSONS; refresh(); });
        repo.countCompletedLessons().observe(getViewLifecycleOwner(), n -> {
            lessonDone = n == null ? 0 : n; loadedMask |= B_DONE; refresh(); });
        repo.getAverageScore().observe(getViewLifecycleOwner(), a -> {
            avgScore = a == null ? 0 : a; loadedMask |= B_AVG; refresh(); });
        repo.getResults().observe(getViewLifecycleOwner(), list -> {
            results = list;
            quizCount = list == null ? 0 : list.size();
            tvHistEmpty.setVisibility(quizCount == 0 ? View.VISIBLE : View.GONE);
            // Danh sách đã sắp xếp mới nhất trước; chỉ hiện MAX_HISTORY lần gần nhất
            adapter.submitList(list != null && list.size() > MAX_HISTORY
                    ? list.subList(0, MAX_HISTORY) : list);
            loadedMask |= B_RESULTS;
            refresh();
        });

        showAiStats();
        btnSync.setOnClickListener(x -> pushNow(true));
        tvSync.setText("Đang kiểm tra trạng thái đồng bộ...");
        loadCloudState();
    }

    // ------------------------------------------------------------------ giao diện

    private void refresh() {
        if (getView() == null) return;
        tvWords.setText("Từ vựng đã thuộc: " + wordLearned + " / " + wordTotal);
        pbWords.setMax(Math.max(wordTotal, 1));
        pbWords.setProgress(wordLearned);
        tvLessons.setText("Bài ngữ pháp hoàn thành: " + lessonDone + " / " + lessonTotal);
        pbLessons.setMax(Math.max(lessonTotal, 1));
        pbLessons.setProgress(lessonDone);
        tvQuiz.setText(String.format(Locale.getDefault(),
                "Số lần làm bài: %d  •  Điểm trung bình: %.1f", quizCount, avgScore));
        tvSuggest.setText(buildSuggestions());
        if (loadedMask == ALL_LOADED) scheduleAutoSync();
    }

    /** Thống kê bài tập AI của Hiền (lưu bằng SharedPreferences trong AiProgressStore). */
    private void showAiStats() {
        AiProgressStore store = new AiProgressStore(requireContext());
        int last = store.lastPercent();
        String lastText = last < 0 ? "chưa làm bài" : "lần gần nhất " + last + "%";
        tvAi.setText("Bài tập AI: chuỗi " + store.streak() + " ngày  •  " + store.totalXp()
                + " XP  •  " + lastText);
    }

    /** Gợi ý ôn tập theo quy tắc đơn giản. */
    private String buildSuggestions() {
        StringBuilder sb = new StringBuilder();
        if (wordTotal - wordLearned > 0) {
            sb.append("• Còn ").append(wordTotal - wordLearned)
                    .append(" từ chưa thuộc, hãy ôn lại trong mục Từ vựng.\n");
        }
        if (lessonTotal - lessonDone > 0) {
            sb.append("• Còn ").append(lessonTotal - lessonDone).append(" bài ngữ pháp chưa hoàn thành.\n");
        }
        if (quizCount > 0 && avgScore < 6) {
            sb.append("• Điểm trung bình còn thấp, hãy học lại lý thuyết rồi làm lại bài kiểm tra.\n");
        }
        String weak = weakestTopic();
        if (weak != null) sb.append("• ").append(weak).append("\n");
        if (sb.length() == 0) {
            sb.append("Bạn đang học rất tốt! Hãy thử thêm từ mới của riêng bạn.");
        }
        return sb.toString().trim();
    }

    /** Chủ đề có điểm trung bình thấp nhất (dưới 7), bỏ qua các lần làm "Tất cả chủ đề". */
    @Nullable
    private String weakestTopic() {
        if (results == null || results.isEmpty()) return null;
        Map<String, double[]> sum = new HashMap<>();   // chủ đề -> {tổng điểm, số lần}
        for (QuizResult r : results) {
            String t = r.getTopic();
            if (Constants.ALL.equals(t)) continue;
            double[] a = sum.get(t);
            if (a == null) {
                a = new double[2];
                sum.put(t, a);
            }
            a[0] += r.getScore();
            a[1] += 1;
        }
        String worst = null;
        double worstAvg = 11;
        for (Map.Entry<String, double[]> e : sum.entrySet()) {
            double avg = e.getValue()[0] / e.getValue()[1];
            if (avg < worstAvg) {
                worstAvg = avg;
                worst = e.getKey();
            }
        }
        if (worst != null && worstAvg < 7) {
            return String.format(Locale.getDefault(),
                    "Chủ đề \"%s\" có điểm trung bình thấp nhất (%.1f), nên ôn lại.", worst, worstAvg);
        }
        return null;
    }

    // ------------------------------------------------------------------ đồng bộ Firestore

    /** Đọc bản tóm tắt đã lưu trên tài khoản để hiện thời điểm đồng bộ gần nhất. */
    private void loadCloudState() {
        ProgressSyncManager.getInstance().pull(new ProgressSyncManager.PullCallback() {
            @Override
            public void onResult(ProgressSyncManager.Summary summary) {
                if (!isAdded() || getView() == null) return;
                cloud = summary;
                pullDone = true;
                showSyncText();
                if (loadedMask == ALL_LOADED) scheduleAutoSync();
            }

            @Override
            public void onFailure(String message) {
                if (!isAdded() || getView() == null) return;
                pullDone = true;
                tvSync.setText("Chưa kiểm tra được trạng thái đồng bộ (cần kết nối mạng).");
                if (loadedMask == ALL_LOADED) scheduleAutoSync();
            }
        });
    }

    private void showSyncText() {
        if (cloud == null) {
            tvSync.setText("Chưa đồng bộ lên tài khoản.");
        } else {
            tvSync.setText("Đồng bộ lần cuối: " + UiUtils.formatDate(cloud.updatedAt));
        }
    }

    /** Chỉ tự gửi khi số liệu thật sự khác bản đã lưu, và gom nhiều thay đổi liên tiếp thành một lần gửi. */
    private void scheduleAutoSync() {
        if (!pullDone || syncing) return;
        if (cloud != null && sameAsLocal(cloud)) return;
        handler.removeCallbacks(autoSync);
        handler.postDelayed(autoSync, SYNC_DELAY_MS);
    }

    private boolean sameAsLocal(ProgressSyncManager.Summary s) {
        return s.wordsLearned == wordLearned && s.wordsTotal == wordTotal
                && s.lessonsDone == lessonDone && s.lessonsTotal == lessonTotal
                && s.quizCount == quizCount && Math.abs(s.avgScore - avgScore) < 0.001;
    }

    private void pushNow(boolean manual) {
        if (getView() == null || syncing) return;
        if (loadedMask != ALL_LOADED) {
            if (manual) Toast.makeText(requireContext(), "Dữ liệu đang tải, thử lại sau giây lát.",
                    Toast.LENGTH_SHORT).show();
            return;
        }
        syncing = true;
        btnSync.setEnabled(false);
        tvSync.setText("Đang đồng bộ...");

        final ProgressSyncManager.Summary s = new ProgressSyncManager.Summary();
        s.wordsLearned = wordLearned;
        s.wordsTotal = wordTotal;
        s.lessonsDone = lessonDone;
        s.lessonsTotal = lessonTotal;
        s.quizCount = quizCount;
        s.avgScore = avgScore;

        ProgressSyncManager.getInstance().push(s, new ProgressSyncManager.PushCallback() {
            @Override
            public void onSuccess(long syncedAt) {
                syncing = false;
                if (!isAdded() || getView() == null) return;
                s.updatedAt = syncedAt;
                cloud = s;
                btnSync.setEnabled(true);
                showSyncText();
                if (manual) Toast.makeText(requireContext(), "Đã đồng bộ tiến độ lên tài khoản.",
                        Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onFailure(String message) {
                syncing = false;
                if (!isAdded() || getView() == null) return;
                btnSync.setEnabled(true);
                tvSync.setText("Đồng bộ thất bại: " + message);
            }
        });
    }

    // ------------------------------------------------------------------ xem lại bài đã làm

    /** Bấm vào một lần làm bài cũ để xem lại chi tiết (ResultActivity của Quỳnh Như). */
    private void openReview(QuizResult r) {
        Intent i = new Intent(requireContext(), ResultActivity.class);
        i.putExtra(Constants.EXTRA_QUESTION_IDS, QuizResult.parseLongs(r.getQuestionIds()));
        i.putExtra(Constants.EXTRA_ANSWERS, QuizResult.parseInts(r.getAnswers()));
        i.putExtra(Constants.EXTRA_TOPIC, r.getTopic());
        i.putExtra(Constants.EXTRA_DURATION, r.getDurationSec());
        try {
            startActivity(i);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(requireContext(), "Màn hình xem lại kết quả chưa sẵn sàng.",
                    Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        handler.removeCallbacks(autoSync);
    }
}
