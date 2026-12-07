package com.example.englishmate;

import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;

import com.example.englishmate.data.AuthManager;
import com.example.englishmate.data.provider.EnglishMateContract;
import com.example.englishmate.data.sync.FullSyncManager;
import com.example.englishmate.ui.auth.LoginActivity;
import com.example.englishmate.ui.category.CategoryFragment;
import com.example.englishmate.ui.common.AiHubFragment;
import com.example.englishmate.ui.grammar.GrammarFragment;
import com.example.englishmate.ui.home.HomeFragment;
import com.example.englishmate.ui.profile.ProfileFragment;
import com.example.englishmate.ui.progress.ProgressFragment;
import com.example.englishmate.ui.quiz.QuizFragment;
import com.example.englishmate.ui.vocab.FavoriteFragment;
import com.example.englishmate.ui.vocab.VocabFragment;
import com.example.englishmate.util.Constants;
import com.example.englishmate.util.LearnPrefs;
import com.example.englishmate.util.UiUtils;
import com.google.android.material.bottomnavigation.BottomNavigationView;

/**
 * Activity duy nhất chứa thanh điều hướng dưới (5 tab: Trang chủ, Học tập, AI Tutor, Tiến độ, Hồ sơ)
 * và các Fragment chính. Mục con của tab Học tập được đẩy vào back stack: bấm Back sẽ về danh mục.
 * File dùng chung do Yến Ngọc giữ.
 */
public class MainActivity extends AppCompatActivity {

    private BottomNavigationView bottomNav;
    private String pendingAiContext;   // câu hỏi gửi từ màn hình khác sang AI Tutor

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Chưa đăng nhập thì quay về màn hình đăng nhập, không dựng giao diện chính
        if (!AuthManager.getInstance().isLoggedIn()) {
            goToLogin();
            return;
        }

        setContentView(R.layout.activity_main);
        // BottomNavigationView tự xử lý inset phía dưới nên root chỉ cần trên/trái/phải (+ bàn phím)
        UiUtils.applyInsets(findViewById(R.id.main_root), false);

        bottomNav = findViewById(R.id.bottom_nav);
        bottomNav.setOnItemSelectedListener(item -> {
            showTab(item.getItemId());
            return true;
        });
        // Bấm lại tab đang mở: thoát mục con, về màn gốc của tab
        bottomNav.setOnItemReselectedListener(item -> {
            FragmentManager fm = getSupportFragmentManager();
            while (fm.getBackStackEntryCount() > 0) {
                fm.popBackStackImmediate();
            }
            // Bảo đảm màn hình gốc của tab vẫn được hiển thị khi bấm lại tab đang chọn.
            if (fm.findFragmentById(R.id.fragment_container) == null) {
                showTab(item.getItemId());
            }
        });

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                FragmentManager fm = getSupportFragmentManager();
                if (fm.getBackStackEntryCount() > 0) {
                    fm.popBackStack();                                   // thoát mục con
                } else if (bottomNav.getSelectedItemId() != R.id.nav_home) {
                    bottomNav.setSelectedItemId(R.id.nav_home);          // về Trang chủ trước
                } else {
                    finish();
                }
            }
        });

        // TẠM THỜI: test Content Provider (chụp Logcat xong thì XÓA dòng này và hàm runProviderTest)
        if (savedInstanceState == null) runProviderTest();

        if (savedInstanceState == null) {
            if (!handleIntent(getIntent())) {
                bottomNav.setSelectedItemId(R.id.nav_home);
                // setSelectedItemId() may not invoke the listener when Home is already selected.
                // Install the first fragment synchronously so the home screen is visible on launch.
                if (getSupportFragmentManager().findFragmentById(R.id.fragment_container) == null) {
                    showTab(R.id.nav_home);
                }
            }
        }
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        if (bottomNav != null) handleIntent(intent);
    }

    /** Mở tab được yêu cầu từ màn hình khác (ví dụ nút "Hỏi AI" trong bài ngữ pháp). */
    private boolean handleIntent(Intent intent) {
        int tab = intent.getIntExtra(Constants.EXTRA_OPEN_TAB, 0);
        if (tab == 0) return false;
        pendingAiContext = intent.getStringExtra(Constants.EXTRA_AI_CONTEXT);
        intent.removeExtra(Constants.EXTRA_OPEN_TAB);
        intent.removeExtra(Constants.EXTRA_AI_CONTEXT);
        navigateTo(tab);
        return true;
    }

    // ------------------------------------------------------------------
    //  Điều hướng (các Fragment con gọi các hàm public bên dưới)
    // ------------------------------------------------------------------

    /** Hiện Fragment gốc của một tab và bỏ các mục con còn trong back stack. */
    private void showTab(int menuId) {
        FragmentManager fm = getSupportFragmentManager();
        // Pop đồng bộ trước khi thay Fragment. Pop bất đồng bộ rồi commitNow() có thể
        // khiến lần chạm đầu chỉ xử lý back stack cũ, tạo cảm giác phải bấm tab lần hai.
        while (fm.getBackStackEntryCount() > 0) {
            fm.popBackStackImmediate();
        }
        fm.beginTransaction()
                .replace(R.id.fragment_container, fragmentFor(menuId))
                .setReorderingAllowed(true)
                .commitNow();
    }

    /** Chuyển sang một tab (đồng thời tô sáng icon tương ứng). */
    public void navigateTo(int menuId) {
        if (bottomNav.getSelectedItemId() == menuId) {
            showTab(menuId);                       // đã ở tab này: dựng lại màn gốc
        } else {
            bottomNav.setSelectedItemId(menuId);   // listener sẽ gọi showTab
        }
    }

    /** Mở một mục con của tab Học tập (đẩy vào back stack) và ghi nhớ cho nút "Làm tiếp". */
    public void openSection(int section) {
        LearnPrefs.setLastSection(this, section);
        FragmentManager fm = getSupportFragmentManager();
        fm.beginTransaction()
                .replace(R.id.fragment_container, sectionFragment(section))
                .setReorderingAllowed(true)
                .addToBackStack("learn_section_" + section)
                .commit();
    }

    /** Dùng từ Trang chủ: chuyển sang tab Học tập rồi mở thẳng mục con. */
    public void openLearnSection(int section) {
        navigateTo(R.id.nav_learn);
        openSection(section);
    }

    private void goToLogin() {
        Intent i = new Intent(this, LoginActivity.class);
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(i);
        finish();
    }

    // ------------------------------------------------------------------
    //  Tạo Fragment cho từng tab / mục
    // ------------------------------------------------------------------

    @NonNull
    private Fragment fragmentFor(int menuId) {
        if (menuId == R.id.nav_learn) return createCategory();
        if (menuId == R.id.nav_ai) {
            Fragment f = createAiTutor(pendingAiContext);
            pendingAiContext = null;
            return f;
        }
        if (menuId == R.id.nav_progress) return new ProgressFragment();
        if (menuId == R.id.nav_profile) return new ProfileFragment();
        return new HomeFragment();
    }

    @NonNull
    private Fragment sectionFragment(int section) {
        if (section == Constants.SECTION_VOCAB) return new VocabFragment();
        if (section == Constants.SECTION_GRAMMAR) return createGrammar();
        if (section == Constants.SECTION_QUIZ) return createQuiz();
        return new FavoriteFragment();
    }

    // ------------------------------------------------------------------
    //  Tạo Fragment của các thành viên (đã ghép xong)
    // ------------------------------------------------------------------

    private Fragment createCategory() { return new CategoryFragment(); }   // Quỳnh Như

    private Fragment createGrammar() { return new GrammarFragment(); }     // Quỳnh Như

    private Fragment createQuiz() { return new QuizFragment(); }           // Quỳnh Như

    /** Hiền: AI Tutor và Bài tập AI là 2 Activity riêng, tab chỉ là cửa vào. */
    private Fragment createAiTutor(String context) { return AiHubFragment.newInstance(context); }

    // ------------------------------------------------------------------
    //  Đồng bộ dữ liệu học với tài khoản (Firestore)
    // ------------------------------------------------------------------

    @Override
    protected void onStart() {
        super.onStart();
        // Nếu lần đăng nhập trước chưa khôi phục được (mất mạng...), thử lại ở đây
        if (AuthManager.getInstance().isLoggedIn()) {
            FullSyncManager.restoreIfNeeded(this, null);
        }
    }

    @Override
    protected void onStop() {
        super.onStop();
        // Tự lưu khi người dùng rời app; chỉ gửi nếu dữ liệu đã đổi so với lần gửi trước
        FullSyncManager.pushSilently(this);
    }

    // ------------------------------------------------------------------
    //  TẠM THỜI: kiểm tra Content Provider (Đoạn mã 5.30). Xóa sau khi chụp Logcat.
    //  Logcat lọc: tag:ProviderTest
    // ------------------------------------------------------------------
    private void runProviderTest() {
        new Thread(() -> {
            ContentResolver cr = getContentResolver();
            Uri words = EnglishMateContract.Words.CONTENT_URI;

            // 1. Truy vấn 5 từ đầu tiên
            Uri limited = words.buildUpon().appendQueryParameter("limit", "5").build();
            try (Cursor c = cr.query(limited, new String[]{"word", "meaning"}, null, null, "word ASC")) {
                while (c != null && c.moveToNext())
                    Log.d("ProviderTest", "query: " + c.getString(0) + " = " + c.getString(1));
            }

            // 2. Thêm từ mới -> trả về URI .../words/{id}
            ContentValues v = new ContentValues();
            v.put("word", "provider"); v.put("meaning", "nhà cung cấp");
            Uri created = cr.insert(words, v);
            Log.d("ProviderTest", "insert: " + created);

            // 3. Thêm lại từ trùng -> bị từ chối
            try { cr.insert(words, v); }
            catch (IllegalArgumentException e) { Log.d("ProviderTest", "insert trùng: " + e.getMessage()); }

            // 4. Đặt yêu thích rồi xóa từ vừa thêm
            ContentValues f = new ContentValues(); f.put("isBookmarked", true);
            Log.d("ProviderTest", "update: " + cr.update(created, f, null, null) + " dòng");
            Log.d("ProviderTest", "delete: " + cr.delete(created, null, null) + " dòng");

            // 5. Cột lạ và sortOrder không hợp lệ -> bị từ chối
            try { cr.query(words, new String[]{"password"}, null, null, null); }
            catch (IllegalArgumentException e) { Log.d("ProviderTest", "cột lạ: " + e.getMessage()); }
            try { cr.query(words, null, null, null, "word; DROP TABLE words"); }
            catch (IllegalArgumentException e) { Log.d("ProviderTest", "sort lạ: " + e.getMessage()); }

            // 6. Thống kê
            try (Cursor c = cr.query(EnglishMateContract.Stats.CONTENT_URI, null, null, null, null)) {
                if (c != null && c.moveToFirst())
                    Log.d("ProviderTest", "wordsTotal = " + c.getInt(c.getColumnIndexOrThrow("wordsTotal")));
            }
        }).start();
    }
}