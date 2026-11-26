package com.example.englishmate.data;

import com.example.englishmate.data.entity.Lesson;
import com.example.englishmate.data.entity.QuizQuestion;
import com.example.englishmate.data.entity.Word;

import java.util.ArrayList;
import java.util.List;

/**
 * Học liệu bổ sung: từ vựng, ngữ pháp, câu hỏi luyện nhanh.
 * Thêm nội dung mới vào đây. Seed kiểm tra trùng (từ / tiêu đề / câu hỏi) nên an toàn khi chạy lại.
 */
public final class SeedDataExtra {
    private SeedDataExtra() { }

    public static List<Word> words() {
        List<Word> l = new ArrayList<>();
        l.add(new Word("comfortable", "/ˈkʌmftəbl/", "adjective", "thoải mái", "This sofa is very comfortable.", "Đời sống", false));
        l.add(new Word("frequently", "/ˈfriːkwəntli/", "adverb", "thường xuyên", "He frequently works late.", "Đời sống", false));
        l.add(new Word("unfortunately", "/ʌnˈfɔːrtʃənətli/", "adverb", "tiếc là, không may", "Unfortunately, the shop was closed.", "Giao tiếp", false));
        l.add(new Word("consider", "/kənˈsɪdər/", "verb", "cân nhắc, xem xét", "Please consider my suggestion.", "Giao tiếp", false));
        l.add(new Word("familiar", "/fəˈmɪliər/", "adjective", "quen thuộc", "This song sounds familiar.", "Giao tiếp", false));
        l.add(new Word("argue", "/ˈɑːrɡjuː/", "verb", "tranh luận", "They often argue about money.", "Giao tiếp", false));
        l.add(new Word("advantage", "/ədˈvæntɪdʒ/", "noun", "lợi thế, ưu điểm", "The main advantage is the low price.", "Công việc", false));
        l.add(new Word("disadvantage", "/ˌdɪsədˈvæntɪdʒ/", "noun", "bất lợi, nhược điểm", "One disadvantage is the long commute.", "Công việc", false));
        l.add(new Word("approve", "/əˈpruːv/", "verb", "phê duyệt, chấp thuận", "The director approved the plan.", "Công việc", false));
        l.add(new Word("deliver", "/dɪˈlɪvər/", "verb", "giao hàng; truyền đạt", "The parcel will be delivered tomorrow.", "Công việc", false));
        l.add(new Word("launch", "/lɔːntʃ/", "verb", "khởi động, ra mắt", "The company will launch a new app.", "Công việc", false));
        l.add(new Word("budget", "/ˈbʌdʒɪt/", "noun", "ngân sách", "We have a limited budget for travel.", "Công việc", false));
        l.add(new Word("increase", "/ɪnˈkriːs/", "verb", "tăng lên", "Prices increased last year.", "Công việc", false));
        l.add(new Word("reduce", "/rɪˈduːs/", "verb", "giảm bớt", "We need to reduce costs.", "Công việc", false));
        l.add(new Word("temporary", "/ˈtemprəri/", "adjective", "tạm thời", "She has a temporary job.", "Công việc", false));
        l.add(new Word("accommodation", "/əˌkɑːməˈdeɪʃn/", "noun", "chỗ ở, nơi lưu trú", "Accommodation is included in the price.", "Du lịch", false));
        l.add(new Word("currency", "/ˈkɜːrənsi/", "noun", "tiền tệ", "Which currency do they use in Japan?", "Du lịch", false));
        l.add(new Word("tourist", "/ˈtʊrɪst/", "noun", "khách du lịch", "The old town attracts many tourists.", "Du lịch", false));
        l.add(new Word("transport", "/ˈtrænspɔːrt/", "noun", "phương tiện đi lại; vận chuyển", "Public transport is cheap here.", "Du lịch", false));
        l.add(new Word("delay", "/dɪˈleɪ/", "noun", "sự chậm trễ, trì hoãn", "Our flight had a long delay.", "Du lịch", false));
        l.add(new Word("cancel", "/ˈkænsl/", "verb", "hủy bỏ", "The train was cancelled because of the storm.", "Du lịch", false));
        l.add(new Word("recipe", "/ˈresəpi/", "noun", "công thức nấu ăn", "Can you share this recipe?", "Ẩm thực", false));
        l.add(new Word("flavor", "/ˈfleɪvər/", "noun", "hương vị", "This soup has a rich flavor.", "Ẩm thực", false));
        l.add(new Word("spicy", "/ˈspaɪsi/", "adjective", "cay", "I prefer food that is not spicy.", "Ẩm thực", false));
        l.add(new Word("rent", "/rent/", "verb", "thuê (nhà, đồ vật)", "We rent a small flat near the center.", "Đời sống", false));
        l.add(new Word("expensive", "/ɪkˈspensɪv/", "adjective", "đắt tiền", "Living in the city is expensive.", "Đời sống", false));
        l.add(new Word("pollution", "/pəˈluːʃn/", "noun", "ô nhiễm", "Air pollution is a serious problem.", "Đời sống", false));
        l.add(new Word("recycle", "/ˌriːˈsaɪkl/", "verb", "tái chế", "Please recycle plastic bottles.", "Đời sống", false));
        return l;
    }

    public static List<Lesson> lessons() {
        List<Lesson> l = new ArrayList<>();

        l.add(new Lesson("Thì quá khứ tiếp diễn (Past Continuous)", "Thì", "A2",
                "CÔNG THỨC\n"
                        + "• Khẳng định: S + was/were + V-ing\n"
                        + "• Phủ định: S + was/were not + V-ing\n"
                        + "• Nghi vấn: Was/Were + S + V-ing?\n\n"
                        + "CÁCH DÙNG\n"
                        + "1. Hành động đang diễn ra tại một thời điểm trong quá khứ (at 8 p.m. yesterday).\n"
                        + "2. Hành động đang xảy ra thì một hành động khác xen vào: quá khứ tiếp diễn + when + quá khứ đơn.",
                "I was watching TV when the phone rang.\nWhat were you doing at nine last night?",
                "• Sai: I was study at 8 p.m. → Đúng: I was studying at 8 p.m.\n"
                        + "• Dùng while với hành động dài, when với hành động ngắn xen vào."));

        l.add(new Lesson("Câu điều kiện loại 2 (Second Conditional)", "Câu điều kiện", "B1",
                "CÔNG THỨC\n"
                        + "If + S + V2/ed, S + would/could/might + V (nguyên mẫu)\n\n"
                        + "CÁCH DÙNG\n"
                        + "Diễn tả tình huống không có thật hoặc khó xảy ra ở hiện tại/tương lai.\n"
                        + "Lưu ý: với to be, dùng were cho mọi chủ ngữ trong văn phong trang trọng (If I were you...).",
                "If I had more time, I would learn the guitar.\nIf I were you, I would apologize.",
                "• Sai: If I would have money, I would buy a car. → Đúng: If I had money, I would buy a car.\n"
                        + "• Không dùng would trong mệnh đề If."));

        l.add(new Lesson("Mệnh đề quan hệ (Relative Clauses)", "Cấu trúc câu", "B1",
                "ĐẠI TỪ QUAN HỆ\n"
                        + "• who: thay cho người (the man who lives next door)\n"
                        + "• which: thay cho vật (the book which I bought)\n"
                        + "• that: thay cho người hoặc vật, thường dùng trong mệnh đề xác định\n"
                        + "• where: thay cho nơi chốn (the city where I was born)\n"
                        + "• whose: chỉ sở hữu (the girl whose bag was stolen)\n\n"
                        + "LƯU Ý\n"
                        + "Mệnh đề quan hệ không xác định nằm giữa hai dấu phẩy và không dùng that.",
                "The woman who called you is my teacher.\nThis is the café where we met.",
                "• Sai: The man who I met he is kind. → Đúng: The man who I met is kind.\n"
                        + "• Không dùng that sau dấu phẩy: My father, that lives in Hue... → sai."));

        l.add(new Lesson("Used to và be used to", "Cấu trúc câu", "B1",
                "USED TO + V: diễn tả thói quen hoặc trạng thái trong quá khứ, nay không còn.\n"
                        + "BE USED TO + V-ing / danh từ: quen với điều gì đó.\n"
                        + "GET USED TO + V-ing: dần quen với điều gì đó.",
                "I used to live in a small village.\nI am used to waking up early now.",
                "• Sai: I am used to wake up early. → Đúng: I am used to waking up early.\n"
                        + "• Không nhầm used to (quá khứ) với be used to (quen với)."));

        l.add(new Lesson("Cấu trúc so sánh as ... as", "Tính từ", "A2",
                "CÔNG THỨC\n"
                        + "• Bằng nhau: S + be + as + adj + as + O\n"
                        + "• Không bằng: S + be + not as/so + adj + as + O\n\n"
                        + "CÁCH DÙNG\n"
                        + "Dùng để so sánh hai đối tượng có mức độ tương đương hoặc khác biệt.",
                "My brother is as tall as my father.\nThis hotel is not as expensive as that one.",
                "• Sai: as tall than → Đúng: as tall as.\n"
                        + "• Sau as thứ nhất và as thứ hai là một tính từ hoặc trạng từ."));

        l.add(new Lesson("Câu gián tiếp (Reported Speech) cơ bản", "Cấu trúc câu", "B2",
                "CÁCH CHUYỂN\n"
                        + "• Lùi thì: hiện tại đơn → quá khứ đơn; will → would; can → could.\n"
                        + "• Đổi đại từ và trạng từ thời gian: today → that day, tomorrow → the next day, now → then.\n\n"
                        + "CÂU HỎI\n"
                        + "Dùng asked/wondered + if/whether hoặc từ để hỏi, và đổi về trật tự câu khẳng định.",
                "She said she was tired.\nHe asked me where I lived.",
                "• Sai: He asked me where do I live. → Đúng: He asked me where I lived.\n"
                        + "• Không dùng dấu hỏi trong câu gián tiếp."));

        return l;
    }

    public static List<QuizQuestion> questions() {
        String V = "Từ vựng";
        String G = "Ngữ pháp";
        List<QuizQuestion> l = new ArrayList<>();

        l.add(new QuizQuestion(V, "\"Comfortable\" nghĩa là gì?",
                "khó chịu", "thoải mái", "đắt tiền", "bận rộn", 1, "comfortable = thoải mái."));
        l.add(new QuizQuestion(V, "\"Delay\" có nghĩa gần nhất với từ nào?",
                "arrival", "departure", "postpone", "recycle", 2, "delay và postpone (hoãn lại) đều chỉ việc trì hoãn."));
        l.add(new QuizQuestion(V, "\"Cancel\" nghĩa là gì?",
                "hủy bỏ", "đến nơi", "tăng lên", "giao hàng", 0, "cancel = hủy bỏ."));
        l.add(new QuizQuestion(V, "Chọn từ phù hợp: We need to ___ our costs this year.",
                "increase", "reduce", "approve", "launch", 1, "reduce costs = giảm chi phí."));
        l.add(new QuizQuestion(V, "\"Advantage\" là trái nghĩa với từ nào?",
                "benefit", "strength", "disadvantage", "success", 2, "advantage (lợi thế) ↔ disadvantage (bất lợi)."));
        l.add(new QuizQuestion(V, "\"Pollution\" nghĩa là gì?",
                "tái chế", "ô nhiễm", "thuê", "ngân sách", 1, "pollution = ô nhiễm."));

        l.add(new QuizQuestion(G, "I ___ TV when the phone rang.",
                "watch", "was watching", "watched", "am watching", 1,
                "Hành động đang diễn ra thì hành động khác xen vào: quá khứ tiếp diễn."));
        l.add(new QuizQuestion(G, "If I ___ more time, I would travel more.",
                "have", "had", "will have", "has", 1, "Câu điều kiện loại 2: If + V2/ed."));
        l.add(new QuizQuestion(G, "The man ___ lives next door is a doctor.",
                "which", "where", "who", "whose", 2, "Thay cho người, dùng who."));
        l.add(new QuizQuestion(G, "I am used to ___ early.",
                "wake up", "waking up", "woke up", "to wake", 1, "be used to + V-ing."));
        l.add(new QuizQuestion(G, "My sister is ___ tall ___ my mother.",
                "as / as", "more / than", "so / that", "not / as", 0, "Cấu trúc as ... as: bằng nhau."));
        l.add(new QuizQuestion(G, "She said she ___ tired.",
                "is", "was", "be", "were being", 1, "Câu gián tiếp: lùi thì hiện tại đơn → quá khứ đơn."));
        l.add(new QuizQuestion(G, "He asked me where I ___.",
                "live", "lived", "do live", "am living", 1, "Trong câu gián tiếp, động từ lùi về quá khứ và không đảo trợ động từ."));
        l.add(new QuizQuestion(G, "Chọn câu đúng về câu điều kiện loại 2:",
                "If I would have money, I would buy a car.",
                "If I had money, I would buy a car.",
                "If I have money, I would buy a car.",
                "If I had money, I will buy a car.", 1, "Điều kiện loại 2 dùng If + V2/ed, would + V."));
        return l;
    }
}