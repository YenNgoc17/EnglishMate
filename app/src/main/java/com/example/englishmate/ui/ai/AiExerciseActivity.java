package com.example.englishmate.ui.ai;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.example.englishmate.R;
import com.example.englishmate.ai.exercise.AiExercise;
import com.example.englishmate.ai.exercise.AiExerciseApi;
import com.example.englishmate.ai.exercise.AiProgressStore;
import com.example.englishmate.util.TtsHelper;
import com.example.englishmate.util.UiUtils;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.progressindicator.LinearProgressIndicator;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class AiExerciseActivity extends AppCompatActivity {
    private static final String[] LETTERS = {"A", "B", "C", "D"};

    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable tick = new Runnable() {
        @Override
        public void run() {
            if (!timerRunning) return;
            tvTimer.setText(AiResultView.formatTime((SystemClock.elapsedRealtime() - startedAt) / 1000));
            handler.postDelayed(this, 1000);
        }
    };

    private View setupRoot, quizRoot, resultRoot;
    private final MaterialCardView[] optionCards = new MaterialCardView[4];
    private MaterialButton btnNext, btnPlayBig;
    private View mcqContainer, textContainer, orderContainer, btnSpeak;
    private LinearProgressIndicator progressQuiz;
    private TextView tvProgress, tvTimer, tvQuestion, tvSubPrompt, tvInstruction, tvEmoji, tvFeedback;
    private EditText etAnswer;
    private FlowLayout orderAnswer, orderBank;

    private AiProgressStore store;
    private TtsHelper tts;
    private AiSetupView setup;
    private AiResultView result;
    private AiExercise exercise;
    private String[] given;
    private boolean[] correct;
    private boolean[] answered;
    private int index;
    private boolean checked;
    private long startedAt;
    private boolean timerRunning;
    private final List<String> orderPicked = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ai_exercise);
        UiUtils.applyInsets(findViewById(R.id.aiExerciseRoot), true);

        store = new AiProgressStore(this);
        tts = new TtsHelper(this);
        setupRoot = findViewById(R.id.setupRoot);
        quizRoot = findViewById(R.id.quizRoot);
        resultRoot = findViewById(R.id.resultRoot);

        setup = new AiSetupView(this, store);
        setup.bind(new AiSetupView.Listener() {
            @Override
            public void onBack() {
                getOnBackPressedDispatcher().onBackPressed();
            }

            @Override
            public void onGenerate() {
                generate();
            }
        });
        bindQuiz();
        result = new AiResultView(this, store);
        result.bind(new AiResultView.Listener() {
            @Override
            public void onRetryWrong() {
                retryWrong();
            }

            @Override
            public void onClose() {
                showState(setupRoot);
            }
        });
        showState(setupRoot);

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (quizRoot.getVisibility() == View.VISIBLE) confirmExitQuiz();
                else if (resultRoot.getVisibility() == View.VISIBLE) showState(setupRoot);
                else finish();
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        setup.refreshFocusHint();
    }

    private void generate() {
        if (setup.isGenerating()) return;
        final String topic = setup.topicPrompt();
        final String type = setup.topicKind();
        final String format = setup.formatKey();
        final String level = setup.level();
        final int count = setup.questionCount();
        final boolean focus = setup.focusOnMistakes();
        final List<String> weak = focus ? store.mistakes() : new ArrayList<>();

        setup.setGenerating(true);
        executor.execute(() -> {
            try {
                AiExercise generated = new AiExerciseApi().generate(
                        topic, level, type, format, count, focus, weak);
                List<AiExercise.Question> valid = new ArrayList<>();
                for (AiExercise.Question q : generated.questions) {
                    if (q != null && q.isValid()) valid.add(q);
                }
                if (valid.isEmpty()) throw new java.io.IOException(getString(R.string.ai_err_no_valid));
                generated.questions = valid;
                runOnUiThread(() -> {
                    if (isFinishing() || isDestroyed()) return;
                    setup.setGenerating(false);
                    startQuiz(generated);
                });
            } catch (Exception ex) {
                runOnUiThread(() -> {
                    if (isFinishing() || isDestroyed()) return;
                    setup.setGenerating(false);
                    setup.showRetryLabel();
                    Toast.makeText(this, ex.getMessage() == null
                            ? getString(R.string.ai_err_generate)
                            : ex.getMessage(), Toast.LENGTH_LONG).show();
                });
            }
        });
    }

    private void bindQuiz() {
        tvProgress = findViewById(R.id.tvProgress);
        tvTimer = findViewById(R.id.tvTimer);
        tvQuestion = findViewById(R.id.tvQuestion);
        tvSubPrompt = findViewById(R.id.tvSubPrompt);
        tvInstruction = findViewById(R.id.tvInstruction);
        tvEmoji = findViewById(R.id.tvEmoji);
        tvFeedback = findViewById(R.id.tvFeedback);
        progressQuiz = findViewById(R.id.progressQuiz);
        btnNext = findViewById(R.id.btnNext);
        btnSpeak = findViewById(R.id.btnSpeak);
        btnPlayBig = findViewById(R.id.btnPlayBig);
        mcqContainer = findViewById(R.id.mcqContainer);
        textContainer = findViewById(R.id.textContainer);
        orderContainer = findViewById(R.id.orderContainer);
        etAnswer = findViewById(R.id.etAnswer);
        orderAnswer = findViewById(R.id.orderAnswer);
        orderBank = findViewById(R.id.orderBank);

        int[] slots = {R.id.slotA, R.id.slotB, R.id.slotC, R.id.slotD};
        for (int i = 0; i < 4; i++) {
            final int pos = i;
            ViewGroup slot = findViewById(slots[i]);
            optionCards[i] = (MaterialCardView) getLayoutInflater()
                    .inflate(R.layout.item_ai_option, slot, false);
            slot.addView(optionCards[i]);
            ((TextView) optionCards[i].findViewById(R.id.tvLetter)).setText(LETTERS[i]);
            optionCards[i].setOnClickListener(v -> onPick(pos));
        }

        findViewById(R.id.btnBackQuiz).setOnClickListener(v -> confirmExitQuiz());
        btnSpeak.setOnClickListener(v -> speakCurrent());
        btnPlayBig.setOnClickListener(v -> speakCurrent());
        findViewById(R.id.btnOrderReset).setOnClickListener(v -> {
            if (!checked) buildOrder(exercise.questions.get(index));
        });
        btnNext.setOnClickListener(v -> onNextClicked());
    }

    private void startQuiz(AiExercise ex) {
        exercise = ex;
        int n = ex.questions.size();
        given = new String[n];
        correct = new boolean[n];
        answered = new boolean[n];
        index = 0;
        startedAt = SystemClock.elapsedRealtime();
        timerRunning = true;
        handler.removeCallbacks(tick);
        handler.post(tick);
        showState(quizRoot);
        showQuestion();
        if (ex.fallback) {
            Toast.makeText(this, R.string.ai_fallback_notice, Toast.LENGTH_LONG).show();
        }
    }

    private void showQuestion() {
        AiExercise.Question q = exercise.questions.get(index);
        String kind = q.kind();
        int total = answered.length;
        checked = false;

        tvProgress.setText(getString(R.string.ai_question_progress, index + 1, total));
        progressQuiz.setProgress((index + 1) * 100 / total);
        tvFeedback.setVisibility(View.GONE);
        tvSubPrompt.setText("");

        mcqContainer.setVisibility(AiExercise.MCQ.equals(kind) ? View.VISIBLE : View.GONE);
        textContainer.setVisibility(AiExercise.FILL.equals(kind) || AiExercise.DICTATION.equals(kind)
                ? View.VISIBLE : View.GONE);
        orderContainer.setVisibility(AiExercise.ORDER.equals(kind) ? View.VISIBLE : View.GONE);
        btnSpeak.setVisibility(AiExercise.ORDER.equals(kind) ? View.INVISIBLE : View.VISIBLE);
        btnNext.setText(AiExercise.MCQ.equals(kind) ? nextLabel() : getString(R.string.ai_check));
        btnNext.setEnabled(!AiExercise.MCQ.equals(kind));

        String emoji = q.emoji == null || q.emoji.trim().isEmpty() ? null : q.emoji.trim();
        switch (kind) {
            case AiExercise.FILL:
                tvEmoji.setText(emoji != null ? emoji : "✏️");
                tvInstruction.setText(R.string.ai_instr_fill);
                tvQuestion.setText(q.prompt);
                tvSubPrompt.setText(R.string.ai_hint_fill);
                prepareTextInput(false);
                break;
            case AiExercise.DICTATION:
                tvEmoji.setText(emoji != null ? emoji : "🎧");
                tvInstruction.setText(R.string.ai_instr_dictation);
                tvQuestion.setText(R.string.ai_prompt_dictation);
                tvSubPrompt.setText(R.string.ai_hint_dictation);
                prepareTextInput(true);
                handler.postDelayed(this::speakCurrent, 500);
                break;
            case AiExercise.ORDER:
                tvEmoji.setText(emoji != null ? emoji : "🧩");
                tvInstruction.setText(R.string.ai_instr_order);
                tvQuestion.setText(R.string.ai_prompt_order);
                tvSubPrompt.setText(q.translation == null ? "" : getString(R.string.ai_meaning, q.translation));
                buildOrder(q);
                break;
            default:
                tvEmoji.setText(emoji != null ? emoji : "💡");
                tvInstruction.setText(R.string.ai_chon_dap_an_dung);
                tvQuestion.setText(q.prompt);
                tvSubPrompt.setText(R.string.ai_hint_mcq);
                for (int i = 0; i < 4; i++) {
                    ((TextView) optionCards[i].findViewById(R.id.tvOption)).setText(q.options.get(i));
                    String vi = q.optionsVi != null && i < q.optionsVi.size() ? q.optionsVi.get(i) : "";
                    TextView tvVi = optionCards[i].findViewById(R.id.tvOptionVi);
                    tvVi.setText(vi);
                    tvVi.setVisibility(vi == null || vi.isEmpty() ? View.GONE : View.VISIBLE);
                    paint(optionCards[i], R.color.ai_surface, R.color.ai_stroke);
                }
        }
    }

    private String nextLabel() {
        return index == answered.length - 1 ? getString(R.string.ai_see_result) : getString(R.string.ai_next);
    }

    private void prepareTextInput(boolean dictation) {
        etAnswer.setText("");
        etAnswer.setEnabled(true);
        etAnswer.setTextColor(ContextCompat.getColor(this, R.color.ai_ink));
        btnPlayBig.setVisibility(dictation ? View.VISIBLE : View.GONE);
    }

    private void speakCurrent() {
        if (exercise == null || quizRoot.getVisibility() != View.VISIBLE) return;
        AiExercise.Question q = exercise.questions.get(index);
        String text;
        switch (q.kind()) {
            case AiExercise.DICTATION:
                text = q.answer;
                tts.setRate(0.85f);
                break;
            case AiExercise.FILL:
                text = q.prompt == null ? "" : q.prompt.replaceAll("_{2,}", "blank");
                tts.setRate(1.0f);
                break;
            default:
                text = q.prompt;
                tts.setRate(1.0f);
        }
        if (!tts.speak(text)) {
            Toast.makeText(this, R.string.ai_tts_unavailable, Toast.LENGTH_SHORT).show();
        }
    }

    private void buildOrder(AiExercise.Question q) {
        orderPicked.clear();
        orderAnswer.removeAllViews();
        orderBank.removeAllViews();
        List<String> words = new ArrayList<>(q.options);
        Collections.shuffle(words);
        for (String w : words) orderBank.addView(wordChip(w, true));
    }

    private TextView wordChip(String word, boolean inBank) {
        TextView chip = new TextView(this);
        chip.setText(word);
        chip.setTextSize(16);
        chip.setTypeface(chip.getTypeface(), android.graphics.Typeface.BOLD);
        chip.setTextColor(ContextCompat.getColor(this, R.color.ai_ink));
        chip.setBackgroundResource(R.drawable.bg_ai_word_chip);
        chip.setPadding(dp(14), dp(9), dp(14), dp(9));
        chip.setOnClickListener(v -> {
            if (checked) return;
            if (inBank) {
                orderBank.removeView(chip);
                orderPicked.add(word);
                orderAnswer.addView(wordChip(word, false));
            } else {
                int at = orderAnswer.indexOfChild(chip);
                if (at >= 0 && at < orderPicked.size()) orderPicked.remove(at);
                orderAnswer.removeView(chip);
                orderBank.addView(wordChip(word, true));
            }
        });
        return chip;
    }

    private void onPick(int choice) {
        if (answered[index]) return;
        AiExercise.Question q = exercise.questions.get(index);
        answered[index] = true;
        checked = true;
        given[index] = q.options.get(choice);
        correct[index] = choice == q.correctIndex;
        paint(optionCards[q.correctIndex], R.color.ai_correct_bg, R.color.ai_correct);
        if (!correct[index]) paint(optionCards[choice], R.color.ai_wrong_bg, R.color.ai_wrong);
        showFeedback(q, correct[index]);
        btnNext.setText(nextLabel());
        btnNext.setEnabled(true);
    }

    private void onNextClicked() {
        AiExercise.Question q = exercise.questions.get(index);
        if (!checked) {
            checkTextOrOrder(q);
            return;
        }
        if (index < answered.length - 1) {
            index++;
            showQuestion();
        } else {
            finishQuiz();
        }
    }

    private void checkTextOrOrder(AiExercise.Question q) {
        String kind = q.kind();
        String user;
        if (AiExercise.ORDER.equals(kind)) {
            if (orderBank.getChildCount() > 0) {
                Toast.makeText(this, R.string.ai_order_incomplete, Toast.LENGTH_SHORT).show();
                return;
            }
            user = String.join(" ", orderPicked);
        } else {
            user = etAnswer.getText().toString().trim();
            if (user.isEmpty()) {
                Toast.makeText(this, R.string.ai_answer_empty, Toast.LENGTH_SHORT).show();
                return;
            }
            etAnswer.setEnabled(false);
        }
        answered[index] = true;
        checked = true;
        given[index] = user;
        correct[index] = AiAnswerChecker.isCorrect(user, q.answer);
        if (!AiExercise.ORDER.equals(kind)) {
            etAnswer.setTextColor(ContextCompat.getColor(this,
                    correct[index] ? R.color.ai_correct : R.color.ai_wrong));
        }
        showFeedback(q, correct[index]);
        btnNext.setText(nextLabel());
    }

    private void showFeedback(AiExercise.Question q, boolean ok) {
        StringBuilder sb = new StringBuilder(getString(
                ok ? R.string.ai_feedback_correct : R.string.ai_feedback_wrong)).append(' ');
        if (!ok) sb.append(getString(R.string.ai_feedback_answer, q.correctText())).append(' ');
        if (!AiExercise.MCQ.equals(q.kind()) && q.translation != null && !q.translation.isEmpty()) {
            sb.append('\n').append(getString(R.string.ai_feedback_meaning, q.translation)).append(' ');
        }
        if (q.explanation != null && !q.explanation.trim().isEmpty()) {
            sb.append('\n').append(q.explanation);
        }
        tvFeedback.setText(sb.toString().trim());
        tvFeedback.setTextColor(ContextCompat.getColor(this, ok ? R.color.ai_correct : R.color.ai_wrong));
        tvFeedback.setVisibility(View.VISIBLE);
    }

    private void paint(MaterialCardView card, int bg, int stroke) {
        card.setCardBackgroundColor(ContextCompat.getColor(this, bg));
        card.setStrokeColor(ContextCompat.getColor(this, stroke));
    }

    private void confirmExitQuiz() {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.ai_exit_title)
                .setMessage(R.string.ai_exit_message)
                .setPositiveButton(R.string.ai_exit, (d, w) -> {
                    timerRunning = false;
                    handler.removeCallbacks(tick);
                    showState(setupRoot);
                })
                .setNegativeButton(R.string.ai_stay, null)
                .show();
    }

    private void finishQuiz() {
        timerRunning = false;
        handler.removeCallbacks(tick);
        long seconds = (SystemClock.elapsedRealtime() - startedAt) / 1000;
        result.render(exercise, given, correct, seconds);
        showState(resultRoot);
    }

    private void retryWrong() {
        AiExercise retry = new AiExercise();
        retry.title = exercise.title;
        retry.topic = exercise.topic;
        retry.level = exercise.level;
        retry.questions = new ArrayList<>();
        for (int i = 0; i < answered.length; i++) {
            if (!correct[i]) retry.questions.add(exercise.questions.get(i));
        }
        if (retry.questions.isEmpty()) return;
        startQuiz(retry);
    }

    private void showState(View target) {
        setupRoot.setVisibility(target == setupRoot ? View.VISIBLE : View.GONE);
        quizRoot.setVisibility(target == quizRoot ? View.VISIBLE : View.GONE);
        resultRoot.setVisibility(target == resultRoot ? View.VISIBLE : View.GONE);
        if (target == setupRoot) setup.refreshFocusHint();
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    @Override
    protected void onDestroy() {
        timerRunning = false;
        handler.removeCallbacksAndMessages(null);
        if (tts != null) tts.shutdown();
        executor.shutdownNow();
        super.onDestroy();
    }
}
