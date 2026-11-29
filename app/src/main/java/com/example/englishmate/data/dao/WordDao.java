package com.example.englishmate.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import com.example.englishmate.data.entity.Word;
import java.util.List;

@Dao
public interface WordDao {
    @Insert long insert(Word word);
    @Insert void insertAll(List<Word> words);
    @Query("SELECT COUNT(*) FROM words WHERE LOWER(word) = LOWER(:word)")
    int countByWord(String word);

    @Query("SELECT * FROM words WHERE id = :id")
    LiveData<Word> observeById(long id);

    @Query("SELECT * FROM words WHERE id = :id")
    Word getById(long id);

    @Query("SELECT * FROM words " +
            "WHERE (word LIKE '%' || :keyword || '%' OR meaning LIKE '%' || :keyword || '%') " +
            "AND (:topic = 'ALL' OR topic = :topic) " +
            "AND (:pos = 'ALL' OR partOfSpeech = :pos) " +
            "AND (:onlyBookmarked = 0 OR isBookmarked = 1) " +
            "ORDER BY word COLLATE NOCASE ASC")
    LiveData<List<Word>> search(String keyword, String topic, String pos, boolean onlyBookmarked);

    @Query("SELECT * FROM words WHERE isCustom = 1 ORDER BY id DESC")
    LiveData<List<Word>> observeCustomWords();

    @Query("SELECT * FROM words ORDER BY RANDOM() LIMIT 1")
    Word getRandom();

    @Query("SELECT COUNT(*) FROM words")
    LiveData<Integer> countAll();

    @Query("SELECT COUNT(*) FROM words WHERE isLearned = 1")
    LiveData<Integer> countLearned();
    @Query("SELECT COUNT(*) FROM words WHERE LOWER(word) = LOWER(:w) AND id != :excludeId")
    int countDuplicate(String w, long excludeId);
    @Update void update(Word word);

    @Query("UPDATE words SET isBookmarked = NOT isBookmarked WHERE id = :id")
    void toggleBookmark(long id);

    @Query("UPDATE words SET isLearned = NOT isLearned WHERE id = :id")
    void toggleLearned(long id);

    @Query("SELECT * FROM words WHERE id = :id")
    Word getByIdSync(long id);

    @Delete void delete(Word word);

    // Dùng khi đăng xuất: xóa dữ liệu học của tài khoản cũ trên máy
    @Query("UPDATE words SET isLearned = 0, isBookmarked = 0")
    void resetProgress();

    @Query("DELETE FROM words WHERE isCustom = 1")
    void deleteCustomWords();

    // ---- Đồng bộ đầy đủ lên Firestore (FullSyncManager) ----
    @Query("SELECT LOWER(word) FROM words WHERE isLearned = 1")
    List<String> learnedKeys();

    @Query("SELECT LOWER(word) FROM words WHERE isBookmarked = 1")
    List<String> bookmarkedKeys();

    @Query("SELECT * FROM words WHERE isCustom = 1 ORDER BY id ASC")
    List<Word> customWordsSync();

    @Query("UPDATE words SET isLearned = 1 WHERE LOWER(word) IN (:keys)")
    int markLearnedByKeys(List<String> keys);

    @Query("UPDATE words SET isBookmarked = 1 WHERE LOWER(word) IN (:keys)")
    int markBookmarkedByKeys(List<String> keys);


    // ---- Seed nhanh / sửa dữ liệu ----
    /** Toàn bộ từ đã có (chữ thường) - một truy vấn thay cho hàng nghìn lần countByWord khi mở app. */
    @Query("SELECT LOWER(word) FROM words")
    List<String> allWordKeys();

    /** > 0 nếu máy còn dữ liệu cũ bị gán sai loại từ (department từng bị ghi là adjective). */
    @Query("SELECT COUNT(*) FROM words WHERE isCustom = 0 AND LOWER(word) = 'department' AND partOfSpeech = 'adjective'")
    int hasOutdatedPartOfSpeech();

    @Query("UPDATE words SET partOfSpeech = :pos, example = :example WHERE LOWER(word) = LOWER(:word) AND isCustom = 0")
    int fixPartOfSpeech(String word, String pos, String example);

    // ---- Phiên âm ----
    /** Số từ có sẵn (không phải từ do người dùng thêm) mà chưa có phiên âm. */
    @Query("SELECT COUNT(*) FROM words WHERE isCustom = 0 AND (pronunciation IS NULL OR TRIM(pronunciation) = '')")
    int countMissingPronunciation();

    /** Điền phiên âm cho từ có sẵn còn thiếu. Không đụng tới từ người dùng tự thêm hay phiên âm đã có. */
    @Query("UPDATE words SET pronunciation = :ipa WHERE LOWER(word) = LOWER(:word) AND isCustom = 0 "
            + "AND (pronunciation IS NULL OR TRIM(pronunciation) = '')")
    int fillPronunciation(String word, String ipa);

}