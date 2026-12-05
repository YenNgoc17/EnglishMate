package com.example.englishmate.ui.ai;

import android.app.Activity;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.core.content.ContextCompat;

import com.example.englishmate.R;
import com.example.englishmate.ai.exercise.AiExercise;
import com.example.englishmate.ai.exercise.AiProgressStore;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.button.MaterialButtonToggleGroup;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.materialswitch.MaterialSwitch;
import com.google.android.material.slider.Slider;

final class AiSetupView {
    interface Listener {
        void onBack();

        void onGenerate();
    }

    private static final int[] TOPIC_ICON = {
            R.drawable.ic_ai_building, R.drawable.ic_ai_spellcheck,
            R.drawable.ic_ai_headphones, R.drawable.ic_ai_ticket};
    private static final String[] FORMAT_KEY = {
            AiExercise.MCQ, AiExercise.FILL, AiExercise.DICTATION, AiExercise.ORDER};
    private static final int[] FORMAT_ICON = {
            R.drawable.ic_ai_checklist, R.drawable.ic_ai_edit_note,
            R.drawable.ic_ai_headphones, R.drawable.ic_ai_swap};
    private static final String[] LEVELS = {"A1", "B1", "B2", "C1"};
    private static final int[] LEVEL_IDS = {R.id.lvA1, R.id.lvB1, R.id.lvB2, R.id.lvC1};
    private static final int CHOICES = 4;

    private final Activity activity;
    private final AiProgressStore store;
    private final View[] topicItems = new View[CHOICES];
    private final View[] formatItems = new View[CHOICES];

    private MaterialButtonToggleGroup groupLevel;
    private Slider slider;
    private MaterialSwitch swFocus;
    private MaterialButton btnGenerate;
    private TextView tvCount;
    private TextView tvFocusSub;
    private View progressGenerate;
    private int topicIndex;
    private int formatIndex;
    private boolean generating;

    AiSetupView(Activity activity, AiProgressStore store) {
        this.activity = activity;
        this.store = store;
    }

    void bind(Listener listener) {
        activity.findViewById(R.id.btnBackSetup).setOnClickListener(v -> listener.onBack());
        LayoutInflater inflater = activity.getLayoutInflater();
        String[] topicTitles = activity.getResources().getStringArray(R.array.ai_topic_titles);
        String[] topicSubs = activity.getResources().getStringArray(R.array.ai_topic_subs);
        String[] formatTitles = activity.getResources().getStringArray(R.array.ai_format_titles);
        String[] formatSubs = activity.getResources().getStringArray(R.array.ai_format_subs);

        LinearLayout row1 = activity.findViewById(R.id.topicRow1);
        LinearLayout row2 = activity.findViewById(R.id.topicRow2);
        for (int i = 0; i < CHOICES; i++) {
            final int pos = i;
            LinearLayout parent = i < 2 ? row1 : row2;
            View item = inflater.inflate(R.layout.item_ai_topic, parent, false);
            LinearLayout.LayoutParams lp = (LinearLayout.LayoutParams) item.getLayoutParams();
            if (i % 2 == 0) lp.setMarginEnd(dp(5)); else lp.setMarginStart(dp(5));
            ((ImageView) item.findViewById(R.id.imgIcon)).setImageResource(TOPIC_ICON[i]);
            ((TextView) item.findViewById(R.id.tvTitle)).setText(topicTitles[i]);
            ((TextView) item.findViewById(R.id.tvSub)).setText(topicSubs[i]);
            item.setOnClickListener(v -> selectTopic(pos));
            parent.addView(item);
            topicItems[i] = item;
        }

        LinearLayout formatList = activity.findViewById(R.id.formatList);
        for (int i = 0; i < CHOICES; i++) {
            final int pos = i;
            View item = inflater.inflate(R.layout.item_ai_format, formatList, false);
            ((ImageView) item.findViewById(R.id.imgIcon)).setImageResource(FORMAT_ICON[i]);
            ((TextView) item.findViewById(R.id.tvTitle)).setText(formatTitles[i]);
            ((TextView) item.findViewById(R.id.tvSub)).setText(formatSubs[i]);
            item.setOnClickListener(v -> selectFormat(pos));
            formatList.addView(item);
            formatItems[i] = item;
        }

        groupLevel = activity.findViewById(R.id.groupLevel);
        slider = activity.findViewById(R.id.sliderCount);
        swFocus = activity.findViewById(R.id.swFocus);
        tvCount = activity.findViewById(R.id.tvCount);
        tvFocusSub = activity.findViewById(R.id.tvFocusSub);
        progressGenerate = activity.findViewById(R.id.progressGenerate);
        btnGenerate = activity.findViewById(R.id.btnGenerate);

        slider.addOnChangeListener((s, value, fromUser) -> updateCountLabel((int) value));
        updateCountLabel((int) slider.getValue());
        btnGenerate.setOnClickListener(v -> listener.onGenerate());
        selectTopic(0);
        selectFormat(0);
    }

    boolean isGenerating() {
        return generating;
    }

    String topicPrompt() {
        return activity.getResources().getStringArray(R.array.ai_topic_prompts)[topicIndex];
    }

    String topicKind() {
        return activity.getResources().getStringArray(R.array.ai_topic_kinds)[topicIndex];
    }

    String formatKey() {
        return FORMAT_KEY[formatIndex];
    }

    String level() {
        int checkedId = groupLevel.getCheckedButtonId();
        for (int i = 0; i < LEVEL_IDS.length; i++) {
            if (LEVEL_IDS[i] == checkedId) return LEVELS[i];
        }
        return "B1";
    }

    int questionCount() {
        return (int) slider.getValue();
    }

    boolean focusOnMistakes() {
        return swFocus.isChecked();
    }

    void setGenerating(boolean on) {
        generating = on;
        btnGenerate.setEnabled(!on);
        btnGenerate.setText(on ? R.string.ai_generating : R.string.ai_generate_now);
        progressGenerate.setVisibility(on ? View.VISIBLE : View.INVISIBLE);
    }

    void showRetryLabel() {
        btnGenerate.setText(R.string.ai_retry_generate);
    }

    void refreshFocusHint() {
        int n = store.mistakes().size();
        tvFocusSub.setText(n == 0
                ? activity.getString(R.string.ai_focus_empty)
                : activity.getString(R.string.ai_focus_count, n));
    }

    private void updateCountLabel(int count) {
        int minutes = Math.round(count * 0.4f);
        tvCount.setText(activity.getString(R.string.ai_count_label, count, minutes));
    }

    private void selectTopic(int pos) {
        topicIndex = pos;
        for (int i = 0; i < CHOICES; i++) paintSelectable(topicItems[i], i == pos);
    }

    private void selectFormat(int pos) {
        formatIndex = pos;
        for (int i = 0; i < CHOICES; i++) paintSelectable(formatItems[i], i == pos);
    }

    private void paintSelectable(View item, boolean selected) {
        MaterialCardView card = (MaterialCardView) item;
        card.setCardBackgroundColor(color(selected ? R.color.ai_primary : R.color.ai_surface));
        card.setStrokeColor(color(selected ? R.color.ai_primary : R.color.ai_stroke));
        ((TextView) item.findViewById(R.id.tvTitle)).setTextColor(
                color(selected ? R.color.ai_on_primary : R.color.ai_ink));
        ((TextView) item.findViewById(R.id.tvSub)).setTextColor(
                color(selected ? R.color.ai_on_hero_soft : R.color.ai_muted));
        View check = item.findViewById(R.id.imgCheck);
        if (check != null) check.setVisibility(selected ? View.VISIBLE : View.INVISIBLE);
    }

    private int color(int res) {
        return ContextCompat.getColor(activity, res);
    }

    private int dp(int value) {
        return Math.round(value * activity.getResources().getDisplayMetrics().density);
    }
}
