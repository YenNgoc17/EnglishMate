package com.example.englishmate.ui.common;

import android.content.Intent;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.englishmate.ui.ai.AiAgentActivity;
import com.example.englishmate.ui.ai.AiExerciseActivity;
import com.example.englishmate.ui.ai.AiTutorActivity;
import com.example.englishmate.util.Constants;
import com.google.android.material.button.MaterialButton;

/**
 * Nội dung của tab "AI Tutor". Phần AI của Hiền được làm bằng 2 Activity riêng
 * (AiTutorActivity, AiExerciseActivity) nên tab này chỉ là cửa vào để mở chúng.
 */
public class AiHubFragment extends Fragment {

    private static final String ARG_CONTEXT = "ai_context";

    /**
     * context: câu hỏi gửi từ màn khác (ví dụ nút "Hỏi AI" trong bài ngữ pháp), có thể null.
     */
    public static AiHubFragment newInstance(@Nullable String context) {
        AiHubFragment f = new AiHubFragment();
        Bundle b = new Bundle();
        b.putString(ARG_CONTEXT, context);
        f.setArguments(b);
        return f;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        float d = getResources().getDisplayMetrics().density;
        int pad = (int) (16 * d);

        LinearLayout root = new LinearLayout(requireContext());
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(pad, pad, pad, pad);

        TextView title = new TextView(requireContext());
        title.setText("AI Tutor");
        title.setTextSize(22);
        title.setTypeface(title.getTypeface(), Typeface.BOLD);
        root.addView(title);

        final String aiContext = getArguments() != null ? getArguments().getString(ARG_CONTEXT) : null;
        if (aiContext != null && !aiContext.isEmpty()) {
            TextView ctx = new TextView(requireContext());
            ctx.setText("Câu hỏi của bạn: " + aiContext + "\n(hãy hỏi Nova câu này khi bắt đầu trò chuyện)");
            ctx.setTextSize(14);
            ctx.setPadding(0, (int) (12 * d), 0, 0);
            root.addView(ctx);
        }

        addCard(root, "Luyện hội thoại với Nova",
                "Trò chuyện tiếng Anh cùng gia sư AI Nova, nhận góp ý ngữ pháp và bản dịch ngay trong lúc luyện tập.",
                "Bắt đầu trò chuyện",
                v -> {
                    Intent i = new Intent(requireContext(), AiTutorActivity.class);
                    // AiTutorActivity hiện chưa đọc extra này; Hiền thêm getStringExtra là dùng được
                    if (aiContext != null) i.putExtra(Constants.EXTRA_AI_CONTEXT, aiContext);
                    startActivity(i);
                });

        addCard(root, "Bài tập do AI tạo",
                "Chọn chủ đề, trình độ và số câu; AI tạo bộ câu hỏi trắc nghiệm cho bạn.",
                "Tạo bài tập",
                v -> startActivity(new Intent(requireContext(), AiExerciseActivity.class)));

        addCard(root, "Trợ lý học tập thông minh",
                "Trợ lý AI theo sát quá trình học của bạn: gợi ý từ vựng cần ôn, theo dõi tiến độ và giúp bạn quản lý sổ từ.",
                "Mở trợ lý",
                v -> startActivity(new Intent(requireContext(), AiAgentActivity.class)));

        ScrollView sv = new ScrollView(requireContext());
        sv.addView(root);
        return sv;
    }

    private void addCard(LinearLayout parent, String heading, String desc, String button,
                         View.OnClickListener click) {
        float d = getResources().getDisplayMetrics().density;
        TextView h = new TextView(requireContext());
        h.setText(heading);
        h.setTextSize(17);
        h.setTypeface(h.getTypeface(), Typeface.BOLD);
        LinearLayout.LayoutParams hp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        hp.topMargin = (int) (24 * d);
        parent.addView(h, hp);

        TextView t = new TextView(requireContext());
        t.setText(desc);
        t.setTextSize(14);
        LinearLayout.LayoutParams tp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        tp.topMargin = (int) (4 * d);
        parent.addView(t, tp);

        MaterialButton b = new MaterialButton(requireContext());
        b.setText(button);
        b.setOnClickListener(click);
        LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        bp.topMargin = (int) (8 * d);
        parent.addView(b, bp);
    }
}