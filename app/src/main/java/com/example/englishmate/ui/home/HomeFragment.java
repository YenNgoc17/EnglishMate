package com.example.englishmate.ui.home;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.englishmate.MainActivity;
import com.example.englishmate.R;
import com.example.englishmate.data.AuthManager;
import com.example.englishmate.data.entity.UserProfile;
import com.example.englishmate.data.entity.Word;
import com.example.englishmate.data.repository.EnglishRepository;
import com.example.englishmate.util.Constants;
import com.example.englishmate.util.LearnPrefs;
import com.example.englishmate.util.TtsHelper;
import com.google.android.material.progressindicator.LinearProgressIndicator;

import java.util.Calendar;

/**
 * Trang chủ: lời chào theo tên, mục tiêu hôm nay (lấy từ hồ sơ Firestore), từ của hôm nay,
 * gợi ý nên học gì, nút "Làm tiếp" và lối tắt tới các chức năng.
 */
public class HomeFragment extends Fragment {

    private static final int DEFAULT_GOAL = 10;

    private EnglishRepository repo;
    private TtsHelper tts;

    private int wordTotal, wordLearned, lessonTotal, lessonDone;
    private int todayLearned = 0;
    private int todayActivities = 0;
    private boolean learnedLoaded = false;   // đã nhận số "đã thuộc" thật từ Room chưa
    private int dailyGoal = DEFAULT_GOAL;
    private String userName = "";

    private TextView tvGreeting, tvGoal, tvProgress, tvSuggest;
    private TextView tvDailyWord, tvDailyPron, tvDailyMeaning;
    private ImageButton btnDailySpeak;
    private LinearProgressIndicator pbGoal, pbWords;
    private Button btnContinue;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_home, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View v, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(v, savedInstanceState);
        repo = EnglishRepository.getInstance(requireContext());
        tts = new TtsHelper(requireContext());

        tvGreeting = v.findViewById(R.id.tvGreeting);
        tvGoal = v.findViewById(R.id.tvGoal);
        pbGoal = v.findViewById(R.id.pbGoal);
        tvProgress = v.findViewById(R.id.tvProgress);
        pbWords = v.findViewById(R.id.pbWords);
        tvSuggest = v.findViewById(R.id.tvSuggest);
        tvDailyWord = v.findViewById(R.id.tvDailyWord);
        tvDailyPron = v.findViewById(R.id.tvDailyPron);
        tvDailyMeaning = v.findViewById(R.id.tvDailyMeaning);
        btnDailySpeak = v.findViewById(R.id.btnDailySpeak);
        btnContinue = v.findViewById(R.id.btnContinue);

        tvGreeting.setText(greetingText());
        updateContinueLabel();
        updateGoal();
        loadProfile();
        loadDailyWord();

        // Số liệu thật từ Room (LiveData tự cập nhật khi người dùng đánh dấu đã thuộc)
        repo.countWords().observe(getViewLifecycleOwner(), n -> {
            wordTotal = n == null ? 0 : n;
            updateOverall();
        });
        repo.countLearnedWords().observe(getViewLifecycleOwner(), n -> {
            wordLearned = n == null ? 0 : n;
            learnedLoaded = true;
            updateOverall();
            updateGoal();
        });
        repo.countLessons().observe(getViewLifecycleOwner(), n -> {
            lessonTotal = n == null ? 0 : n;
            updateSuggest();
        });
        repo.countCompletedLessons().observe(getViewLifecycleOwner(), n -> {
            lessonDone = n == null ? 0 : n;
            updateSuggest();
            updateGoal();
        });

        // Lối tắt: Từ vựng, Ngữ pháp, Bài kiểm tra nằm trong tab Học tập
        v.findViewById(R.id.btnGoVocab).setOnClickListener(x -> main().openLearnSection(Constants.SECTION_VOCAB));
        v.findViewById(R.id.btnGoGrammar).setOnClickListener(x -> main().openLearnSection(Constants.SECTION_GRAMMAR));
        v.findViewById(R.id.btnGoQuiz).setOnClickListener(x -> main().openLearnSection(Constants.SECTION_QUIZ));
        v.findViewById(R.id.btnGoAi).setOnClickListener(x -> main().navigateTo(R.id.nav_ai));
        v.findViewById(R.id.btnGoProgress).setOnClickListener(x -> main().navigateTo(R.id.nav_progress));

        // Làm tiếp: mở lại mục học gần nhất (mặc định là Từ vựng)
        btnContinue.setOnClickListener(x -> main().openLearnSection(
                LearnPrefs.getLastSection(requireContext(), Constants.SECTION_VOCAB)));
    }

    @Override
    public void onResume() {
        super.onResume();
        if (isAdded() && getView() != null) updateGoal();
    }

    private MainActivity main() {
        return (MainActivity) requireActivity();
    }

    // ---------------------------------------------------------------- hồ sơ (Firestore)

    private void loadProfile() {
        String uid = AuthManager.getInstance().getCurrentUserId();
        if (uid == null) return;
        AuthManager.getInstance().getUserProfile(uid, new AuthManager.ProfileCallBack() {
            @Override
            public void onSuccess(UserProfile profile) {
                if (!isAdded() || getView() == null || profile == null) return;
                if (profile.fullName != null) userName = profile.fullName.trim();
                if (profile.dailyGoal > 0) dailyGoal = profile.dailyGoal;
                tvGreeting.setText(greetingText());
                updateGoal();
            }

            @Override
            public void onFailure(String errorMessage) {
                // Không tải được hồ sơ (mất mạng...): giữ lời chào chung và mục tiêu mặc định
            }
        });
    }

    // ---------------------------------------------------------------- từ của hôm nay

    /** Từ của hôm nay cố định trong ngày: lần đầu trong ngày chọn ngẫu nhiên rồi ghi nhớ id. */
    private void loadDailyWord() {
        EnglishRepository.Callback<Word> show = w -> {
            if (!isAdded() || getView() == null) return;
            showDailyWord(w);
            if (w != null) LearnPrefs.setDailyWordId(requireContext(), w.getId());
        };
        long savedId = LearnPrefs.getDailyWordId(requireContext());
        if (savedId > 0) {
            repo.getWordOnce(savedId, w -> {
                if (w != null) show.onResult(w);
                else repo.getRandomWord(show);      // từ đã bị xóa: chọn từ khác
            });
        } else {
            repo.getRandomWord(show);
        }
    }

    private void showDailyWord(Word w) {
        if (w == null) {
            tvDailyWord.setText("...");
            tvDailyPron.setText("");
            tvDailyMeaning.setText("Chưa có dữ liệu, hãy thử lại sau giây lát.");
            return;
        }
        tvDailyWord.setText(w.getWord());
        tvDailyPron.setText(w.getPronunciation() == null ? "" : w.getPronunciation());
        tvDailyMeaning.setText(w.getMeaning());
        btnDailySpeak.setOnClickListener(x -> {
            if (tts == null || !tts.speak(w.getWord())) {
                String msg = tts != null ? tts.errorMessage() : "Chưa phát âm được";
                Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show();
            }
        });
    }

    // ---------------------------------------------------------------- cập nhật giao diện

    private void updateOverall() {
        if (getView() == null) return;
        tvProgress.setText("Đã thuộc " + wordLearned + " / " + wordTotal + " từ");
        pbWords.setMax(Math.max(wordTotal, 1));
        pbWords.setProgress(wordLearned);
    }

    private void updateGoal() {
        if (getView() == null) return;
        if (!learnedLoaded) {   // chưa có số thật thì chưa tính, tránh đặt mốc sai
            tvGoal.setText("Hôm nay: " + LearnPrefs.activitiesToday(requireContext()) + " / " + dailyGoal + " hoạt động");
            pbGoal.setMax(Math.max(dailyGoal, 1));
            pbGoal.setProgress(Math.min(LearnPrefs.activitiesToday(requireContext()), dailyGoal));
            return;
        }
        todayActivities = LearnPrefs.activitiesToday(requireContext());
        todayLearned = todayActivities;
        String text = "Hôm nay: " + todayActivities + " / " + dailyGoal + " hoạt động";
        if (todayActivities >= dailyGoal) text += ". Bạn đã đạt mục tiêu!";
        tvGoal.setText(text);
        pbGoal.setMax(Math.max(dailyGoal, 1));
        pbGoal.setProgress(Math.min(todayActivities, dailyGoal));
        updateSuggest();
    }

    /** Gợi ý theo quy tắc đơn giản (chưa dùng AI). */
    private void updateSuggest() {
        if (getView() == null) return;
        String s;
        if (learnedLoaded && wordLearned < wordTotal && todayLearned < dailyGoal) {
            s = "Gợi ý: còn " + (dailyGoal - todayLearned)
                    + " hoạt động nữa là đạt mục tiêu hôm nay. Hãy tiếp tục học từ vựng, ngữ pháp hoặc luyện tập nhé.";
        } else if (lessonTotal > 0 && lessonDone < lessonTotal) {
            s = "Gợi ý: học tiếp ngữ pháp, còn " + (lessonTotal - lessonDone) + " bài chưa hoàn thành.";
        } else if (wordTotal > 0 && wordLearned < wordTotal) {
            s = "Gợi ý: ôn thêm từ vựng, còn " + (wordTotal - wordLearned) + " từ chưa thuộc.";
        } else {
            s = "Gợi ý: làm bài kiểm tra để xem bạn nhớ được bao nhiêu.";
        }
        tvSuggest.setText(s);
    }

    private void updateContinueLabel() {
        int last = LearnPrefs.getLastSection(requireContext(), Constants.SECTION_VOCAB);
        btnContinue.setText("Làm tiếp: " + sectionName(last));
    }

    private static String sectionName(int section) {
        if (section == Constants.SECTION_GRAMMAR) return "Ngữ pháp";
        if (section == Constants.SECTION_QUIZ) return "Bài kiểm tra";
        if (section == Constants.SECTION_FAVORITE) return "Từ yêu thích";
        return "Từ vựng";
    }

    private String greetingText() {
        int h = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        String base = h < 12 ? "Chào buổi sáng" : (h < 18 ? "Chào buổi chiều" : "Chào buổi tối");
        String name = shortName(userName);
        return name.isEmpty() ? base + "! Cùng học tiếng Anh nào" : base + ", " + name + "!";
    }

    /** Tên gọi = từ cuối của họ tên (cách gọi thông thường trong tiếng Việt). */
    private static String shortName(String fullName) {
        if (fullName == null) return "";
        String n = fullName.trim();
        int i = n.lastIndexOf(' ');
        return i < 0 ? n : n.substring(i + 1);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (tts != null) {
            tts.shutdown();
            tts = null;
        }
    }
}
