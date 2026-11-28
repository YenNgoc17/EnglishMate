package com.example.englishmate.ui.quiz;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.englishmate.R;
import com.example.englishmate.data.entity.ExamInfo;
import com.example.englishmate.data.repository.EnglishRepository;
import com.example.englishmate.util.Constants;
import com.example.englishmate.util.ExamCatalog;
import com.example.englishmate.util.UiUtils;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.tabs.TabLayout;

import java.util.ArrayList;
import java.util.List;

/**
 * Danh sách đề thi thử theo trình độ. Đề TOEIC và IELTS nằm ở hai tab riêng, mỗi đề là một thẻ
 * hiện số đề, số câu, thời gian và cấu trúc. Số câu / thời gian lấy từ chính dữ liệu của đề
 * nên luôn khớp với bài làm thật.
 */
public class ExamListActivity extends AppCompatActivity {
    private String level;
    private final List<ExamInfo> allExams = new ArrayList<>();
    private final List<String> types = new ArrayList<>();
    private ExamAdapter adapter;
    private TextView tvEmpty, tvExamCount, tvTypeInfo;
    private TabLayout tabs;

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_exam_list);
        UiUtils.applyInsets(findViewById(R.id.root), true);

        level = getIntent().getStringExtra(Constants.EXTRA_LEVEL);
        if (level == null) level = Constants.EXAM_LEVELS[0];

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());
        toolbar.setTitle("Đề thi thử · " + level);
        ((TextView) findViewById(R.id.tvHeroTitle)).setText("Trình độ " + level);
        ((TextView) findViewById(R.id.tvInfo)).setText(
                "Mỗi đề có tính giờ và tự nộp khi hết giờ. Thứ tự câu hỏi và đáp án được xáo mỗi lần làm.");

        tvEmpty = findViewById(R.id.tvEmpty);
        tvExamCount = findViewById(R.id.tvExamCount);
        tvTypeInfo = findViewById(R.id.tvTypeInfo);
        tabs = findViewById(R.id.tabType);

        RecyclerView rv = findViewById(R.id.rvExams);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ExamAdapter(this::openExam);
        rv.setAdapter(adapter);

        EnglishRepository.getInstance(this).getExamInfosForLevel(level, infos -> {
            allExams.clear();
            if (infos != null) allExams.addAll(infos);
            setupTabs();
        });
    }

    /** Mỗi loại đề (TOEIC / IELTS) có ở trình độ này là một tab; chỉ có một loại thì ẩn thanh tab. */
    private void setupTabs() {
        types.clear();
        for (String type : new String[]{ExamCatalog.TOEIC, ExamCatalog.IELTS}) {
            if (countOf(type) > 0) types.add(type);
        }
        tabs.clearOnTabSelectedListeners();
        tabs.removeAllTabs();
        if (types.isEmpty()) {
            tabs.setVisibility(View.GONE);
            showType(null);
            return;
        }
        for (String type : types) {
            tabs.addTab(tabs.newTab().setText(type + "  ·  " + countOf(type) + " đề"));
        }
        tabs.setVisibility(types.size() > 1 ? View.VISIBLE : View.GONE);
        tabs.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override public void onTabSelected(TabLayout.Tab tab) { showType(types.get(tab.getPosition())); }
            @Override public void onTabUnselected(TabLayout.Tab tab) { }
            @Override public void onTabReselected(TabLayout.Tab tab) { }
        });
        showType(types.get(0));
    }

    private int countOf(String type) {
        int n = 0;
        for (ExamInfo e : allExams) if (type.equals(ExamCatalog.typeName(e.examId))) n++;
        return n;
    }

    private void showType(String type) {
        List<ExamInfo> shown = new ArrayList<>();
        if (type != null) {
            for (ExamInfo e : allExams) if (type.equals(ExamCatalog.typeName(e.examId))) shown.add(e);
        }
        adapter.submit(shown);
        tvExamCount.setText(shown.size() + " đề");
        if (ExamCatalog.IELTS.equals(type)) {
            tvTypeInfo.setText("IELTS: Nghe + Đọc + Viết, điểm ước tính theo band.");
        } else if (ExamCatalog.TOEIC.equals(type)) {
            tvTypeInfo.setText("TOEIC: Nghe (Part 2, 3) + Đọc (Part 5, 7), điểm ước tính thang 990.");
        } else {
            tvTypeInfo.setText("");
        }
        boolean empty = shown.isEmpty();
        tvEmpty.setVisibility(empty ? View.VISIBLE : View.GONE);
        tvExamCount.setVisibility(empty ? View.GONE : View.VISIBLE);
    }

    private void openExam(ExamInfo info) {
        Intent intent = new Intent(this, QuizActivity.class);
        intent.putExtra(Constants.EXTRA_EXAM_ID, info.examId);
        intent.putExtra(Constants.EXTRA_LEVEL, level);
        intent.putExtra(Constants.EXTRA_MINUTES, ExamCatalog.minutesFor(info));
        intent.putExtra(Constants.EXTRA_TOPIC, ExamCatalog.title(info.examId, level));
        startActivity(intent);
    }

    // ---------------- Adapter ----------------
    private static final class ExamAdapter extends RecyclerView.Adapter<ExamAdapter.VH> {
        interface Listener { void onClick(ExamInfo info); }

        private final List<ExamInfo> items = new ArrayList<>();
        private final Listener listener;

        ExamAdapter(Listener listener) { this.listener = listener; }

        void submit(List<ExamInfo> list) {
            items.clear();
            items.addAll(list);
            notifyDataSetChanged();
        }

        @NonNull @Override
        public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            return new VH(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_exam_card, parent, false));
        }

        @Override public void onBindViewHolder(@NonNull VH h, int position) {
            ExamInfo e = items.get(position);
            boolean ielts = ExamCatalog.isIelts(e.examId);
            String number = ExamCatalog.examNumber(e.examId);
            h.num.setText(number);
            h.num.setBackgroundResource(ielts ? R.drawable.bg_exam_badge_ielts : R.drawable.bg_exam_badge_toeic);
            h.num.setTextColor(h.num.getResources().getColor(ielts ? R.color.ai_gold : R.color.ai_primary, null));
            h.title.setText("Đề số " + number);
            h.type.setText(ExamCatalog.typeName(e.examId) + " · Trình độ " + e.level);
            h.questions.setText(e.mcq() + " câu" + (e.essays > 0 ? " + " + e.essays + " bài viết" : ""));
            h.time.setText(ExamCatalog.minutesFor(e) + " phút");
            h.level.setText(e.level);
            h.parts.setText(ExamCatalog.structure(e));
            h.itemView.setOnClickListener(v -> listener.onClick(e));
        }

        @Override public int getItemCount() { return items.size(); }

        static final class VH extends RecyclerView.ViewHolder {
            final TextView num, title, type, questions, time, level, parts;
            VH(@NonNull View v) {
                super(v);
                num = v.findViewById(R.id.tvExamNum);
                title = v.findViewById(R.id.tvExamTitle);
                type = v.findViewById(R.id.tvExamType);
                questions = v.findViewById(R.id.tvChipQuestions);
                time = v.findViewById(R.id.tvChipTime);
                level = v.findViewById(R.id.tvChipLevel);
                parts = v.findViewById(R.id.tvExamParts);
            }
        }
    }
}