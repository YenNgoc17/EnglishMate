package com.example.englishmate.ui.vocab;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import com.example.englishmate.data.entity.Word;
import com.example.englishmate.data.repository.EnglishRepository;
import com.example.englishmate.util.Constants;
import java.util.List;

public class WordViewModel extends AndroidViewModel {
    private final EnglishRepository repo;
    private final MediatorLiveData<List<Word>> words = new MediatorLiveData<>();
    private LiveData<List<Word>> source;

    public WordViewModel(@NonNull Application application) {
        super(application);
        repo = EnglishRepository.getInstance(application);
        setFilter("", Constants.ALL, Constants.ALL, false);
    }

    public void setFilter(String keyword, String topic, String pos, boolean onlyBookmarked) {
        if (source != null) words.removeSource(source);
        source = repo.searchWords(keyword, topic, pos, onlyBookmarked);
        words.addSource(source, words::setValue);
    }

    public LiveData<List<Word>> getWords() { return words; }

    public void toggleBookmark(long id) { repo.toggleBookmark(id); }
}