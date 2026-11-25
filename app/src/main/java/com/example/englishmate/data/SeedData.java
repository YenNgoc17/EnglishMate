package com.example.englishmate.data;

import com.example.englishmate.data.entity.Lesson;
import com.example.englishmate.data.entity.QuizQuestion;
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

    public static List<Lesson> lessons() {
        List<Lesson> l = new ArrayList<>();

        l.add(new Lesson("Thì hiện tại đơn (Present Simple)", "Thì", "A1",
                "CÔNG THỨC\n"
                        + "• Khẳng định: S + V(s/es) + O\n"
                        + "• Phủ định: S + do/does + not + V (nguyên mẫu)\n"
                        + "• Nghi vấn: Do/Does + S + V (nguyên mẫu)?\n\n"
                        + "CÁCH DÙNG\n"
                        + "1. Thói quen, hành động lặp lại (every day, often, usually...).\n"
                        + "2. Sự thật hiển nhiên, chân lý.\n"
                        + "3. Lịch trình, thời gian biểu cố định.\n\n"
                        + "Lưu ý: chủ ngữ He/She/It thì động từ thêm -s/-es.",
                "She goes to school every day.\nThe sun rises in the east.\nDo you like coffee?",
                "• Sai: She go to school.  → Đúng: She goes to school.\n"
                        + "• Sai: He doesn't likes fish. → Đúng: He doesn't like fish.\n"
                        + "• Quên dùng do/does khi đặt câu hỏi hoặc câu phủ định."));

        l.add(new Lesson("Thì hiện tại tiếp diễn (Present Continuous)", "Thì", "A1",
                "CÔNG THỨC\n"
                        + "• Khẳng định: S + am/is/are + V-ing\n"
                        + "• Phủ định: S + am/is/are + not + V-ing\n"
                        + "• Nghi vấn: Am/Is/Are + S + V-ing?\n\n"
                        + "CÁCH DÙNG\n"
                        + "1. Hành động đang diễn ra ngay lúc nói (now, at the moment).\n"
                        + "2. Kế hoạch chắc chắn trong tương lai gần.\n\n"
                        + "Lưu ý: các động từ chỉ trạng thái (know, like, love, want...) thường không dùng ở thì tiếp diễn.",
                "They are playing football now.\nI am studying English at the moment.",
                "• Sai: I am knowing the answer. → Đúng: I know the answer.\n"
                        + "• Sai: She is go to school. → Đúng: She is going to school."));

        l.add(new Lesson("Mạo từ a / an / the", "Mạo từ", "A2",
                "CÁCH DÙNG\n"
                        + "• a: trước danh từ đếm được số ít, âm đầu là phụ âm (a book, a university).\n"
                        + "• an: trước danh từ đếm được số ít, âm đầu là nguyên âm (an apple, an hour).\n"
                        + "• the: khi người nói và người nghe đều biết rõ đối tượng; vật duy nhất (the sun, the moon).\n"
                        + "• Không dùng mạo từ với danh từ số nhiều/không đếm được nói chung (I like music).",
                "I saw an elephant at the zoo.\nThe sun is very hot today.",
                "• Sai: an university → Đúng: a university (âm đầu /j/).\n"
                        + "• Sai: a hour → Đúng: an hour (chữ h câm)."));

        l.add(new Lesson("Câu điều kiện loại 1 (First Conditional)", "Câu điều kiện", "B1",
                "CÔNG THỨC\n"
                        + "If + S + V(s/es), S + will + V (nguyên mẫu)\n\n"
                        + "CÁCH DÙNG\n"
                        + "Diễn tả điều kiện có thể xảy ra ở hiện tại hoặc tương lai và kết quả của nó.\n"
                        + "Mệnh đề If có thể đứng trước hoặc sau (đứng trước thì có dấu phẩy).",
                "If it rains, we will stay at home.\nShe will pass the exam if she studies hard.",
                "• Sai: If it will rain, we stay at home.\n"
                        + "  → Đúng: If it rains, we will stay at home.\n"
                        + "• Không dùng will trong mệnh đề If."));
        return l;
    }

    public static List<QuizQuestion> questions() {
        String V = "Từ vựng";
        String G = "Ngữ pháp";
        List<QuizQuestion> l = new ArrayList<>();

        l.add(new QuizQuestion(V, "Từ nào có nghĩa là \"hạn chót\"?",
                "salary", "deadline", "meeting", "ticket", 1,
                "deadline = hạn chót. salary = lương, meeting = cuộc họp, ticket = vé."));
        l.add(new QuizQuestion(V, "\"Passport\" nghĩa là gì?",
                "Vé máy bay", "Hành lý", "Hộ chiếu", "Khách sạn", 2,
                "passport = hộ chiếu."));
        l.add(new QuizQuestion(V, "She is very ___ to her teachers. (lịch sự)",
                "polite", "rude", "angry", "noisy", 0,
                "polite = lịch sự; rude = thô lỗ."));
        l.add(new QuizQuestion(V, "\"Colleague\" nghĩa là gì?",
                "Bạn học", "Đồng nghiệp", "Hàng xóm", "Khách hàng", 1,
                "colleague = đồng nghiệp."));
        l.add(new QuizQuestion(V, "I have an ___ tomorrow, so I must study tonight.",
                "exam", "luggage", "hotel", "greeting", 0,
                "exam = kỳ thi, phù hợp với việc phải học bài."));
        l.add(new QuizQuestion(V, "\"Library\" nghĩa là gì?",
                "Phòng học", "Hiệu sách", "Thư viện", "Căn tin", 2,
                "library = thư viện (bookstore mới là hiệu sách)."));
        l.add(new QuizQuestion(V, "Từ nào chỉ \"hành lý\"?",
                "luggage", "ticket", "passport", "salary", 0,
                "luggage = hành lý."));

        l.add(new QuizQuestion(G, "She ___ to school every day.",
                "go", "goes", "going", "gone", 1,
                "Hiện tại đơn, chủ ngữ She -> động từ thêm -es: goes."));
        l.add(new QuizQuestion(G, "They ___ football now.",
                "play", "plays", "are playing", "played", 2,
                "\"now\" là dấu hiệu hiện tại tiếp diễn: are + V-ing."));
        l.add(new QuizQuestion(G, "I saw ___ elephant at the zoo.",
                "a", "an", "the", "(không cần mạo từ)", 1,
                "elephant bắt đầu bằng nguyên âm nên dùng an."));
        l.add(new QuizQuestion(G, "If it rains, we ___ at home.",
                "stay", "stayed", "will stay", "would stayed", 2,
                "Câu điều kiện loại 1: If + hiện tại đơn, S + will + V."));
        l.add(new QuizQuestion(G, "He ___ not like coffee.",
                "do", "does", "is", "are", 1,
                "Phủ định hiện tại đơn với He: does not + V."));
        l.add(new QuizQuestion(G, "___ sun rises in the east.",
                "A", "An", "The", "(không cần mạo từ)", 2,
                "Mặt trời là vật duy nhất nên dùng the."));
        l.add(new QuizQuestion(G, "Câu nào đúng?",
                "She don't like fish.", "She doesn't likes fish.", "She doesn't like fish.", "She not like fish.", 2,
                "Sau does not dùng động từ nguyên mẫu: doesn't like."));
        return l;
    }
}
