package com.example.englishmate.data;

import com.example.englishmate.data.entity.Word;
import java.util.ArrayList;
import java.util.List;

public final class SeedData {
    private SeedData() { }

    public static List<Word> words() {
        List<Word> l = new ArrayList<>();
        l.add(new Word("study", "/ˈstʌdi/", "verb", "học, nghiên cứu", "I study English every evening.", "Học tập", false));
        l.add(new Word("homework", "/ˈhoʊmwɜːrk/", "noun", "bài tập về nhà", "I have a lot of homework today.", "Học tập", false));
        l.add(new Word("exam", "/ɪɡˈzæm/", "noun", "kỳ thi", "She is nervous about the exam.", "Học tập", false));
        l.add(new Word("library", "/ˈlaɪbreri/", "noun", "thư viện", "We read books in the library.", "Học tập", false));
        l.add(new Word("meeting", "/ˈmiːtɪŋ/", "noun", "cuộc họp", "The meeting starts at nine.", "Công việc", false));
        l.add(new Word("deadline", "/ˈdedlaɪn/", "noun", "hạn chót", "The deadline is next Friday.", "Công việc", false));
        l.add(new Word("salary", "/ˈsæləri/", "noun", "tiền lương", "He gets a good salary.", "Công việc", false));
        l.add(new Word("colleague", "/ˈkɑːliːɡ/", "noun", "đồng nghiệp", "My colleague helped me with the report.", "Công việc", false));
        l.add(new Word("passport", "/ˈpæspɔːrt/", "noun", "hộ chiếu", "Don't forget your passport.", "Du lịch", false));
        l.add(new Word("luggage", "/ˈlʌɡɪdʒ/", "noun", "hành lý", "Her luggage is very heavy.", "Du lịch", false));
        l.add(new Word("ticket", "/ˈtɪkɪt/", "noun", "vé", "I bought two train tickets.", "Du lịch", false));
        l.add(new Word("hotel", "/hoʊˈtel/", "noun", "khách sạn", "We stayed in a small hotel.", "Du lịch", false));
        l.add(new Word("greeting", "/ˈɡriːtɪŋ/", "noun", "lời chào", "He gave me a warm greeting.", "Giao tiếp", false));
        l.add(new Word("polite", "/pəˈlaɪt/", "adjective", "lịch sự", "She is always polite to everyone.", "Giao tiếp", false));
        l.add(new Word("opinion", "/əˈpɪnjən/", "noun", "ý kiến, quan điểm", "In my opinion, this plan is good.", "Giao tiếp", false));
        l.add(new Word("appreciate", "/əˈpriːʃieɪt/", "verb", "trân trọng, cảm kích", "I really appreciate your help.", "Giao tiếp", false));
        l.add(new Word("lecture", "/ˈlektʃər/", "noun", "bài giảng", "The lecture was very interesting.", "Học tập", false));
        l.add(new Word("scholarship", "/ˈskɑːlərʃɪp/", "noun", "học bổng", "She won a scholarship.", "Học tập", false));
        l.add(new Word("assignment", "/əˈsaɪnmənt/", "noun", "bài tập được giao", "I finished my assignment.", "Học tập", false));
        l.add(new Word("graduate", "/ˈɡrædʒueɪt/", "verb", "tốt nghiệp", "He will graduate next year.", "Học tập", false));
        l.add(new Word("manager", "/ˈmænɪdʒər/", "noun", "quản lý", "The manager is very kind.", "Công việc", false));
        l.add(new Word("interview", "/ˈɪntərvjuː/", "noun", "buổi phỏng vấn", "I have a job interview today.", "Công việc", false));
        l.add(new Word("promote", "/prəˈmoʊt/", "verb", "thăng chức", "She was promoted last month.", "Công việc", false));
        l.add(new Word("resign", "/rɪˈzaɪn/", "verb", "từ chức", "He decided to resign.", "Công việc", false));
        l.add(new Word("destination", "/ˌdestɪˈneɪʃn/", "noun", "điểm đến", "Paris is my dream destination.", "Du lịch", false));
        l.add(new Word("itinerary", "/aɪˈtɪnəreri/", "noun", "lịch trình", "We planned our itinerary.", "Du lịch", false));
        l.add(new Word("reservation", "/ˌrezərˈveɪʃn/", "noun", "việc đặt chỗ", "I made a reservation online.", "Du lịch", false));
        l.add(new Word("sightseeing", "/ˈsaɪtsiːɪŋ/", "noun", "tham quan", "We went sightseeing all day.", "Du lịch", false));
        l.add(new Word("introduce", "/ˌɪntrəˈduːs/", "verb", "giới thiệu", "Let me introduce my friend.", "Giao tiếp", false));
        l.add(new Word("apologize", "/əˈpɑːlədʒaɪz/", "verb", "xin lỗi", "I apologize for being late.", "Giao tiếp", false));
        l.add(new Word("suggest", "/səˈdʒest/", "verb", "đề nghị", "I suggest taking a taxi.", "Giao tiếp", false));
        l.add(new Word("fluent", "/ˈfluːənt/", "adjective", "trôi chảy", "She speaks fluent English.", "Giao tiếp", false));
        return l;
    }
}