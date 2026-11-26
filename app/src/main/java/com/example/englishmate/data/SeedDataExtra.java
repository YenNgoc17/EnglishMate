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
        // Từ vựng mở rộng theo nhiều mức độ. Mức CEFR không dùng làm chủ đề lọc từ vựng.
        String[][] levels = {
                {"A1","school","/skuːl/","noun","trường học","My school is near my house.","A1"},
                {"A1","pencil","/ˈpensl/","noun","bút chì","I write with a pencil.","A1"},
                {"A1","market","/ˈmɑːrkɪt/","noun","chợ","We buy vegetables at the market.","A1"},
                {"A1","doctor","/ˈdɑːktər/","noun","bác sĩ","The doctor helps sick people.","A1"},
                {"A1","beautiful","/ˈbjuːtɪfl/","adjective","đẹp","It is a beautiful day.","A1"},
                {"A1","thirsty","/ˈθɜːrsti/","adjective","khát nước","I am thirsty after the game.","A1"},
                {"A1","usually","/ˈjuːʒuəli/","adverb","thường xuyên","She usually walks to work.","A1"},
                {"A1","breakfast","/ˈbrekfəst/","noun","bữa sáng","We have breakfast at seven.","A1"},
                {"A1","borrow","/ˈbɑːroʊ/","verb","mượn","May I borrow your book?","A1"},
                {"A1","weekend","/ˌwiːkˈend/","noun","cuối tuần","I visit my grandparents at the weekend.","A1"},
                {"A2","appointment","/əˈpɔɪntmənt/","noun","cuộc hẹn","I have a doctor's appointment tomorrow.","A2"},
                {"A2","recommend","/ˌrekəˈmend/","verb","đề xuất, giới thiệu","Can you recommend a good café?","A2"},
                {"A2","reservation","/ˌrezərˈveɪʃn/","noun","sự đặt chỗ","I made a reservation for two.","A2"},
                {"A2","neighbourhood","/ˈneɪbərhʊd/","noun","khu dân cư","Our neighbourhood is quiet.","A2"},
                {"A2","improve","/ɪmˈpruːv/","verb","cải thiện","Reading helps improve your vocabulary.","A2"},
                {"A2","available","/əˈveɪləbl/","adjective","có sẵn, rảnh","Are you available this afternoon?","A2"},
                {"A2","solution","/səˈluːʃn/","noun","giải pháp","We need a simple solution.","A2"},
                {"A2","traffic","/ˈtræfɪk/","noun","giao thông","There is heavy traffic today.","A2"},
                {"A2","prepare","/prɪˈper/","verb","chuẩn bị","Please prepare for the interview.","A2"},
                {"A2","traditional","/trəˈdɪʃənl/","adjective","truyền thống","We tried traditional food.","A2"},
                {"B1","achievement","/əˈtʃiːvmənt/","noun","thành tựu","Graduation was a major achievement.","B1"},
                {"B1","efficient","/ɪˈfɪʃnt/","adjective","hiệu quả","The new system is more efficient.","B1"},
                {"B1","contribute","/kənˈtrɪbjuːt/","verb","đóng góp","Everyone can contribute ideas.","B1"},
                {"B1","consequence","/ˈkɑːnsɪkwens/","noun","hậu quả","Every action has a consequence.","B1"},
                {"B1","reliable","/rɪˈlaɪəbl/","adjective","đáng tin cậy","Use information from reliable sources.","B1"},
                {"B1","maintain","/meɪnˈteɪn/","verb","duy trì","It is important to maintain a balance.","B1"},
                {"B1","priority","/praɪˈɔːrəti/","noun","sự ưu tiên","Safety is our top priority.","B1"},
                {"B1","significant","/sɪɡˈnɪfɪkənt/","adjective","đáng kể","There was a significant improvement.","B1"},
                {"B1","flexible","/ˈfleksəbl/","adjective","linh hoạt","Flexible hours help employees.","B1"},
                {"B1","prevent","/prɪˈvent/","verb","ngăn chặn","Exercise can help prevent illness.","B1"},
                {"B2","ambiguous","/æmˈbɪɡjuəs/","adjective","mơ hồ, đa nghĩa","The wording of the rule is ambiguous.","B2"},
                {"B2","compelling","/kəmˈpelɪŋ/","adjective","đầy sức thuyết phục","She presented a compelling argument.","B2"},
                {"B2","enhance","/ɪnˈhæns/","verb","nâng cao, tăng cường","Technology can enhance learning.","B2"},
                {"B2","inevitable","/ɪnˈevɪtəbl/","adjective","không thể tránh khỏi","Some changes are inevitable.","B2"},
                {"B2","negotiate","/nɪˈɡoʊʃieɪt/","verb","đàm phán","The teams will negotiate a deal.","B2"},
                {"B2","obstacle","/ˈɑːbstəkl/","noun","trở ngại","Lack of funding is a major obstacle.","B2"},
                {"B2","retain","/rɪˈteɪn/","verb","giữ lại, duy trì","The company hopes to retain its staff.","B2"},
                {"B2","feasible","/ˈfiːzəbl/","adjective","khả thi","The proposal is financially feasible.","B2"},
                {"B2","allocate","/ˈæləkeɪt/","verb","phân bổ","We must allocate resources carefully.","B2"},
                {"B2","comprehensive","/ˌkɑːmprɪˈhensɪv/","adjective","toàn diện","The report offers a comprehensive review.","B2"},
                {"C1","alleviate","/əˈliːvieɪt/","verb","làm dịu, giảm nhẹ","The policy may alleviate poverty.","C1"},
                {"C1","corroborate","/kəˈrɑːbəreɪt/","verb","xác nhận bằng chứng","The findings corroborate the theory.","C1"},
                {"C1","detrimental","/ˌdetrɪˈmentl/","adjective","có hại","Excessive stress is detrimental to health.","C1"},
                {"C1","exacerbate","/ɪɡˈzæsərbeɪt/","verb","làm trầm trọng thêm","Poor planning may exacerbate the problem.","C1"},
                {"C1","meticulous","/məˈtɪkjələs/","adjective","tỉ mỉ, cẩn trọng","The researcher kept meticulous records.","C1"},
                {"C1","mitigate","/ˈmɪtɪɡeɪt/","verb","giảm thiểu","New measures could mitigate the risk.","C1"},
                {"C1","pervasive","/pərˈveɪsɪv/","adjective","lan rộng, phổ biến","Digital media has a pervasive influence.","C1"},
                {"C1","pragmatic","/præɡˈmætɪk/","adjective","thực tế","We need a pragmatic approach.","C1"},
                {"C1","scrutinize","/ˈskruːtənaɪz/","verb","xem xét kỹ lưỡng","Experts scrutinized the evidence.","C1"},
                {"C1","substantiate","/səbˈstænʃieɪt/","verb","chứng minh, củng cố","Further data must substantiate the claim.","C1"}
        };
        for (String[] w : levels) l.add(new Word(w[1].trim(), w[2], w[3], w[4], w[5], topicForWord(w[1]), false));

        // Nạp thêm kho từ vựng mở rộng (hơn 500 từ gốc riêng biệt).
        // AppDatabase kiểm tra trùng theo từ trước khi insert nên không tạo bản ghi lặp.
        l.addAll(VocabularyExpansion.words());
        return l;
    }


    /** Phân loại từ mở rộng theo chủ đề thực tế; CEFR chỉ là mức độ học, không phải chủ đề. */
    private static String topicForWord(String word) {
        switch (word) {
            case "appointment": case "recommend": return "Giao tiếp";
            case "reservation": case "traffic": return "Du lịch";
            case "neighbourhood": return "Đời sống";
            case "available": case "achievement": case "efficient": case "contribute":
            case "reliable": case "maintain": case "priority": case "flexible":
            case "negotiate": case "retain": case "allocate": return "Công việc";
            case "traditional": return "Ẩm thực";
            default: return "Học tập";
        }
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

        l.add(new Lesson("Hiện tại đơn và trạng từ tần suất", "Thì", "A1",
                "CÔNG THỨC\nS + V(s/es). Phủ định: do/does not + V. Nghi vấn: Do/Does + S + V?\n\nCÁCH DÙNG\nDiễn tả thói quen, sự thật hiển nhiên và lịch trình. Trạng từ usually, often, sometimes thường đứng trước động từ thường.",
                "She usually walks to school. / Water boils at 100°C.",
                "Không thêm -s sau does: Does he likes...? → Does he like...?"));
        l.add(new Lesson("There is / There are và lượng từ", "Cấu trúc câu", "A1",
                "There is + danh từ số ít/không đếm được. There are + danh từ số nhiều.\nSome thường dùng trong câu khẳng định; any thường dùng trong phủ định và câu hỏi; much đi với danh từ không đếm được, many đi với danh từ đếm được.",
                "There are some books on the desk. / Is there any milk?",
                "Không dùng there is với danh từ số nhiều: There is two chairs → There are two chairs."));
        l.add(new Lesson("So sánh hơn và so sánh nhất", "Tính từ", "A2",
                "Tính từ ngắn: adj-er / the adj-est. Tính từ dài: more + adj / the most + adj. Bất quy tắc: good–better–best; bad–worse–worst.",
                "This route is shorter than the old one. / It is the most useful lesson.",
                "Không dùng đồng thời more và -er: more easier → easier."));
        l.add(new Lesson("Hiện tại hoàn thành", "Thì", "A2",
                "S + have/has + V3. Dùng cho trải nghiệm, hành động vừa hoàn tất hoặc bắt đầu trong quá khứ và còn liên quan hiện tại. Since + mốc; for + khoảng thời gian.",
                "I have visited Da Nang twice. / She has worked here for three years.",
                "Không dùng present perfect với mốc quá khứ đã kết thúc như yesterday."));
        l.add(new Lesson("Câu bị động và động từ khuyết thiếu", "Cấu trúc câu", "B1",
                "Tân ngữ + be + V3 (+ by...). Với modal verbs: modal + be + V3. Chọn thì của be theo thì câu chủ động.",
                "The report was published last week. / The form must be completed today.",
                "Sau modal dùng be + V3, không dùng is/are: must be submit → must be submitted."));
        l.add(new Lesson("Mệnh đề quan hệ xác định và không xác định", "Cấu trúc câu", "B1",
                "Who/that cho người; which/that cho vật; whose cho sở hữu; where cho nơi chốn. Mệnh đề không xác định có dấu phẩy và không dùng that.",
                "The student who won the prize is my friend. / My laptop, which I bought last year, is still fast.",
                "Không lặp đại từ chủ ngữ sau đại từ quan hệ: The woman who she called → The woman who called."));
        l.add(new Lesson("Đảo ngữ với trạng từ phủ định", "Cấu trúc nâng cao", "B2",
                "Khi Never, Rarely, Seldom, Hardly, No sooner đứng đầu câu, đảo trợ động từ lên trước chủ ngữ. No sooner...than; Hardly/Scarcely...when.",
                "Never have I seen such a view. / No sooner had we left than it rained.",
                "Không giữ trật tự câu khẳng định sau trạng từ phủ định đặt đầu câu."));
        l.add(new Lesson("Câu điều kiện hỗn hợp", "Câu điều kiện", "B2",
                "Kết hợp điều kiện quá khứ với kết quả hiện tại: If + had + V3, would + V. Có thể đảo Had lên đầu câu để trang trọng.",
                "If I had accepted the offer, I would be living abroad now.",
                "Phân biệt mốc thời gian của điều kiện và kết quả; không máy móc dùng cùng một thì cho cả hai vế."));
        l.add(new Lesson("Cấu trúc giả định (Subjunctive)", "Cấu trúc nâng cao", "C1",
                "Sau suggest, recommend, insist, demand trong mệnh đề that có thể dùng S + (should) + V nguyên mẫu. Trong văn phong trang trọng, should thường được lược bỏ.",
                "The committee recommended that he (should) revise the proposal.",
                "Không chia động từ theo ngôi trong cấu trúc giả định: recommends that he revises → recommends that he revise."));
        l.add(new Lesson("Nhấn mạnh và đảo ngữ nâng cao", "Cấu trúc nâng cao", "C1",
                "Cleft sentences: It is/was + thành phần nhấn mạnh + that/who... Inversion: Under no circumstances, Not until, Only when + trợ động từ + chủ ngữ + động từ.",
                "It was the lack of evidence that delayed the decision. / Not until midnight did they reach an agreement.",
                "Chỉ đảo mệnh đề chính sau cụm trạng từ; không đảo trong mệnh đề phụ bắt đầu bằng when/that."));

        // Bộ bài học mở rộng theo CEFR: mỗi trình độ có thêm nhiều chủ điểm riêng.
        String[][] moreGrammar = {
                {"A1","Danh từ số ít và số nhiều","Danh từ","Quy tắc cơ bản: thêm -s; thêm -es sau -s, -sh, -ch, -x, -z. Một số danh từ bất quy tắc: child–children, man–men, foot–feet.","one box – two boxes; one child – three children","Không thêm -s với danh từ bất quy tắc theo quy tắc thường: childs → children."},
                {"A1","Mạo từ a, an và the","Mạo từ","a đứng trước âm phụ âm; an đứng trước âm nguyên âm. the dùng khi người nghe đã biết đối tượng hoặc đối tượng xác định.","She is a teacher. He ate an apple. The sun is bright.","Chọn theo âm, không chỉ theo chữ cái: an hour nhưng a university."},
                {"A1","Đại từ nhân xưng và tính từ sở hữu","Đại từ","I–my, you–your, he–his, she–her, it–its, we–our, they–their. Đại từ nhân xưng làm chủ ngữ/tân ngữ; tính từ sở hữu đứng trước danh từ.","They love their new house. I called him yesterday.","Không dùng my đứng một mình thay cho mine khi không có danh từ."},
                {"A1","Giới từ chỉ thời gian in, on, at","Giới từ","at + giờ; on + ngày/thứ; in + tháng, năm, mùa và khoảng thời gian dài.","at 7 o’clock; on Monday; in July; in 2026","Không dùng at Monday; dùng on Monday."},
                {"A1","Can và can’t diễn tả khả năng","Động từ khuyết thiếu","Can + động từ nguyên mẫu để nói khả năng hoặc xin phép. Phủ định: cannot/can’t. Câu hỏi: Can + chủ ngữ + V?","She can swim. Can you help me?","Sau can không thêm to hoặc chia -s: can sings → can sing."},
                {"A2","Quá khứ đơn với động từ có quy tắc và bất quy tắc","Thì","S + V2/ed; phủ định did not + V; nghi vấn Did + S + V? Dùng cho hành động đã kết thúc trong quá khứ.","We visited Hue last summer. She went home early.","Sau did/didn’t dùng động từ nguyên mẫu, không dùng V2."},
                {"A2","Tương lai gần với be going to","Thì","S + am/is/are + going to + V dùng cho dự định đã có hoặc dự đoán có căn cứ.","They are going to move next month. Look at the clouds! It is going to rain.","Không bỏ động từ be: She going to study → She is going to study."},
                {"A2","Danh từ đếm được và không đếm được","Danh từ","Danh từ đếm được có dạng số ít/số nhiều; danh từ không đếm được thường không thêm -s. Dùng many/few với danh từ đếm được, much/little với không đếm được.","many books; much water; a little sugar","Không nói informations; dùng some information."},
                {"A2","Too và enough","Trạng từ","too + tính từ/trạng từ mang nghĩa quá mức; tính từ + enough; enough + danh từ.","The bag is too heavy. She is old enough to drive. We have enough time.","Vị trí enough khác nhau: tall enough nhưng enough money."},
                {"A2","Động từ theo sau bởi V-ing hoặc to-V","Động từ","Một số động từ theo sau bởi V-ing (enjoy, avoid, finish); một số theo sau bởi to-V (want, decide, hope). Học theo cụm động từ.","I enjoy reading. They decided to leave.","Không dùng enjoy to read trong cấu trúc thông dụng."},
                {"B1","Quá khứ hoàn thành (Past Perfect)","Thì","S + had + V3 diễn tả hành động xảy ra trước một thời điểm/hành động khác trong quá khứ.","The train had left before we arrived.","Không dùng past perfect cho mọi hành động quá khứ; cần quan hệ trước–sau rõ ràng."},
                {"B1","Tương lai tiếp diễn (Future Continuous)","Thì","S + will be + V-ing diễn tả hành động đang diễn ra tại một thời điểm xác định trong tương lai.","At this time tomorrow, I will be flying to Singapore.","Không nhầm will be doing với will do khi muốn nhấn mạnh tiến trình tại thời điểm tương lai."},
                {"B1","Câu hỏi đuôi (Tag Questions)","Cấu trúc câu","Mệnh đề khẳng định thường đi với đuôi phủ định và ngược lại. Lặp trợ động từ/modal và đại từ chủ ngữ.","You are tired, aren’t you? She can drive, can’t she?","I am thường đi với aren’t I? trong câu hỏi đuôi thông dụng."},
                {"B1","So và such","Cấu trúc câu","so + tính từ/trạng từ; such + (a/an) + tính từ + danh từ. Dùng để nhấn mạnh mức độ.","It was so cold. It was such a difficult test.","Không dùng so a difficult test; dùng such a difficult test."},
                {"B1","Although, despite và in spite of","Liên từ","Although + mệnh đề; despite/in spite of + danh từ hoặc V-ing. Có thể dùng despite the fact that + mệnh đề.","Although it rained, we went out. Despite the rain, we went out.","Không viết although ... but trong cùng cấu trúc."},
                {"B2","Mệnh đề danh từ với that, whether và từ để hỏi","Mệnh đề","Mệnh đề danh từ có thể làm chủ ngữ, tân ngữ hoặc bổ ngữ. Dùng trật tự câu khẳng định bên trong mệnh đề.","I believe that she is right. What he said surprised us.","Không đảo trợ động từ trong mệnh đề danh từ: I wonder where is he → where he is."},
                {"B2","Mệnh đề nhượng bộ với even though và whereas","Liên từ","Even though + mệnh đề nhấn mạnh sự tương phản; whereas/while dùng đối chiếu hai sự việc hoặc quan điểm.","Even though the task was difficult, they finished it. City life is fast, whereas village life is quieter.","Whereas nối hai vế tương phản, không dùng như giới từ trước danh từ."},
                {"B2","Cấu trúc wish và if only","Cấu trúc nâng cao","wish/if only + quá khứ đơn diễn tả điều trái với hiện tại; + past perfect diễn tả tiếc nuối quá khứ; + would diễn tả mong muốn thay đổi.","I wish I knew the answer. If only we had booked earlier.","Không dùng will ngay sau wish để nói điều trái hiện tại."},
                {"B2","Câu chẻ (Cleft Sentences)","Cấu trúc nâng cao","It is/was + thành phần nhấn mạnh + that/who... dùng để nhấn mạnh người, vật, thời gian hoặc lý do.","It was Anna who found the solution. It was yesterday that I met him.","Giữ đúng thành phần được nhấn mạnh và hòa hợp thì trong câu."},
                {"B2","Liên từ kép either...or, neither...nor, not only...but also","Liên từ","Các cặp liên từ nối hai thành phần tương đương. Với not only đặt đầu câu có thể cần đảo ngữ.","You can either call me or send an email. Neither Tom nor Jack was ready.","Hai thành phần nối với nhau cần song song về cấu trúc."},
                {"C1","Đảo ngữ với Only và Not until","Cấu trúc nâng cao","Only + trạng từ/cụm trạng từ đặt đầu câu: đảo trợ động từ ở mệnh đề chính. Not until cũng yêu cầu đảo ở mệnh đề chính.","Only after the meeting did I understand. Not until midnight did they arrive.","Không đảo trong mệnh đề phụ theo sau only when/after."},
                {"C1","Rút gọn mệnh đề quan hệ","Mệnh đề","Có thể lược đại từ quan hệ và dùng V-ing cho nghĩa chủ động, V3 cho nghĩa bị động; dùng to-V trong một số cấu trúc sau the first/only/superlative.","The woman talking to John is my manager. The documents signed yesterday are here.","Chỉ rút gọn khi chủ thể và quan hệ nghĩa phù hợp."},
                {"C1","Cấu trúc đảo ngữ với So và Such","Cấu trúc nâng cao","So + tính từ + be/trợ động từ + chủ ngữ + that...; Such + be + danh từ/cụm danh từ + that... dùng nhấn mạnh.","So difficult was the exam that few passed. Such was her influence that everyone listened.","Đảo trợ động từ trước chủ ngữ trong cấu trúc nhấn mạnh."},
                {"C1","Thức giả định trong mệnh đề điều kiện trang trọng","Cấu trúc nâng cao","Were/Had/Should có thể đảo lên đầu mệnh đề điều kiện để thay If trong văn phong trang trọng.","Were I in your position, I would reconsider. Had they known, they would have acted.","Không dùng đồng thời If và đảo ngữ: If had I known → Had I known."},
                {"C1","Danh hóa (Nominalisation) trong văn học thuật","Cấu trúc học thuật","Chuyển động từ/tính từ thành danh từ để tạo văn phong cô đọng, thường gặp trong báo cáo và bài luận học thuật.","The company expanded rapidly → The company experienced rapid expansion.","Tránh danh hóa quá mức khiến câu nặng nề hoặc thiếu động từ chính."}
        };
        for (String[] g : moreGrammar) {
            l.add(new Lesson(g[1], g[2], g[0], g[3], g[4], g[5]));
        }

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

        // Bổ sung ngân hàng để các mức luyện nhanh 20/30/50 câu có đủ câu hỏi.
        String[][] extra = {
                {V,"'Accommodation' nghĩa là gì?","phương tiện","chỗ ở","hành lý","hướng dẫn viên","1","accommodation = chỗ ở."},
                {V,"'Currency' nghĩa là gì?","tiền tệ","hành trình","thời tiết","hóa đơn","0","currency = tiền tệ."},
                {V,"Từ nào gần nghĩa với 'frequently'?","rarely","never","often","slowly","2","frequently = often = thường xuyên."},
                {V,"'Temporary' trái nghĩa gần nhất với từ nào?","short-term","permanent","usual","limited","1","temporary (tạm thời) trái nghĩa permanent (lâu dài)."},
                {V,"'Deliver' trong ngữ cảnh mua hàng nghĩa là gì?","giao hàng","hủy đơn","giảm giá","đổi tiền","0","deliver = giao hàng."},
                {V,"'Spicy' mô tả món ăn như thế nào?","ngọt","mặn","cay","đắng","2","spicy = cay."},
                {V,"'Recipe' là gì?","thực đơn","công thức nấu ăn","nhà hàng","nguyên liệu","1","recipe = công thức nấu ăn."},
                {V,"'Reduce' gần nghĩa nhất với từ nào?","decrease","increase","approve","create","0","reduce = decrease = giảm."},
                {V,"'Launch a product' có nghĩa là gì?","sửa sản phẩm","ra mắt sản phẩm","đóng cửa hàng","mua sản phẩm","1","launch = ra mắt."},
                {V,"'Pollution' thường liên quan đến vấn đề nào?","môi trường","giải trí","thể thao","âm nhạc","0","pollution = ô nhiễm môi trường."},
                {V,"'Familiar' nghĩa là gì?","xa lạ","quen thuộc","nguy hiểm","ồn ào","1","familiar = quen thuộc."},
                {V,"'Budget' nghĩa là gì?","ngân sách","nhân viên","hợp đồng","lịch trình","0","budget = ngân sách."},
                {V,"'Tourist' là ai?","hướng dẫn viên","khách du lịch","phi công","đầu bếp","1","tourist = khách du lịch."},
                {V,"'Expensive' trái nghĩa với từ nào?","modern","cheap","useful","crowded","1","expensive (đắt) trái nghĩa cheap (rẻ)."},
                {V,"'Consider' nghĩa là gì?","cân nhắc","quên","từ chối","di chuyển","0","consider = cân nhắc."},
                {V,"'Advantage' có nghĩa là gì?","bất lợi","lợi thế","thất bại","trì hoãn","1","advantage = lợi thế."},
                {V,"She usually ___ to school by bus.","go","goes","going","gone","1","Chủ ngữ số ít, hiện tại đơn: goes."},
                {G,"They ___ dinner when I arrived.","have","had","were having","are having","2","Hành động đang diễn ra trong quá khứ: were having."},
                {G,"I have lived here ___ 2020.","for","since","during","from","1","Since đi với mốc thời gian."},
                {G,"There isn't ___ milk in the fridge.","many","a few","much","several","2","Milk không đếm được, dùng much trong câu phủ định."},
                {G,"This book is ___ than that one.","interesting","more interesting","most interesting","the interesting","1","Tính từ dài dùng more để so sánh hơn."},
                {G,"You ___ wear a seat belt in a car.","must","might","would","couldn’t","0","Must diễn tả sự bắt buộc."},
                {G,"The emails ___ every morning.","check","are checked","checked","checking","1","Bị động hiện tại đơn: am/is/are + V3."},
                {G,"If it rains, we ___ at home.","stay","stayed","will stay","would stayed","2","Điều kiện loại 1: If + hiện tại đơn, will + V."},
                {G,"I enjoy ___ English podcasts.","listen","to listen","listening to","listened","2","enjoy + V-ing; listen đi với to."},
                {G,"He has worked here ___ five years.","since","for","from","during","1","For + khoảng thời gian."},
                {G,"Neither Tom nor his friends ___ ready.","is","are","was","be","1","Động từ hòa hợp với chủ ngữ gần nhất: friends."},
                {G,"She asked me ___ I was tired.","what","whether","which","whose","1","Câu hỏi Yes/No gián tiếp dùng whether/if."},
                {G,"I wish I ___ speak French fluently.","can","could","will","am","1","Wish hiện tại: wish + quá khứ đơn/could."},
                {G,"The man ___ car was stolen called the police.","who","which","whose","where","2","Whose chỉ sở hữu."},
                {G,"We arrived ___ the airport at 6 a.m.","in","on","at","to","2","Arrive at + địa điểm cụ thể."},
                {G,"You don't have to come, ___?","do you","don't you","have you","haven't you","0","Câu hỏi đuôi: don't have to -> do you."},
                {G,"By the time we arrived, the film ___. ","starts","has started","had started","will start","2","Hành động xảy ra trước một mốc quá khứ: quá khứ hoàn thành."},
                {G,"I look forward to ___ from you.","hear","hearing","heard","be heard","1","Look forward to + V-ing."},
                {G,"The exam was ___ difficult that many students failed.","so","such","too","enough","0","So + adjective + that."},
                {G,"You should avoid ___ too much coffee.","drink","to drink","drinking","drank","2","Avoid + V-ing."}
        };
        for (String[] q : extra) {
            l.add(new QuizQuestion(q[0], q[1], q[2], q[3], q[4], q[5],
                    Integer.parseInt(q[6]), q[7]));
        }
        // Tạo thêm câu luyện từ vựng từ toàn bộ danh sách học liệu A1-C1.
        List<Word> vocabulary = words();
        for (int i = 0; i < vocabulary.size(); i++) {
            Word w = vocabulary.get(i);
            String[] distractors = new String[3];
            for (int j = 0; j < 3; j++) distractors[j] = vocabulary.get((i + 1 + j * 7) % vocabulary.size()).getMeaning();
            l.add(new QuizQuestion(V, "Chọn nghĩa đúng của từ '" + w.getWord() + "' (" + w.getPartOfSpeech() + ").",
                    w.getMeaning(), distractors[0], distractors[1], distractors[2], 0,
                    w.getWord() + " = " + w.getMeaning() + ". Ví dụ: " + w.getExample()));
        }
        // Bổ sung câu ngữ pháp ở nhiều mức độ để riêng bộ lọc Ngữ pháp cũng đủ 50 câu.
        String[][] grammarMore = {
                {"She has worked here ___ 2020.","for","since","during","from","1","Since + mốc thời gian."},
                {"There are ___ apples in the basket.","much","a little","many","any of","2","Many đi với danh từ đếm được số nhiều."},
                {"If I see him, I ___ him the news.","tell","told","will tell","would told","2","Điều kiện loại 1: If + hiện tại đơn, will + V."},
                {"The room ___ every morning.","cleans","is cleaned","cleaned","cleaning","1","Bị động hiện tại đơn: is/am/are + V3."},
                {"I would rather ___ at home tonight.","stay","staying","to stay","stayed","0","Would rather + V nguyên mẫu."},
                {"He is the student ___ won the scholarship.","which","whose","who","where","2","Who thay thế cho người."},
                {"By the time we arrived, the train ___.","leaves","has left","had left","will leave","2","Quá khứ hoàn thành diễn tả hành động xảy ra trước một mốc quá khứ."},
                {"I suggest that she ___ a short break.","takes","take","took","taking","1","Suggest that + chủ ngữ + động từ nguyên mẫu trong cấu trúc giả định."},
                {"The harder you work, ___ results you get.","good","the better","better","the best","1","So sánh kép: The + comparative, the + comparative."},
                {"He apologized for ___ the meeting.","miss","to miss","missing","missed","2","Apologize for + V-ing."},
                {"Neither answer ___ correct.","are","were","is","be","2","Neither + danh từ số ít thường đi với động từ số ít."},
                {"I wish I ___ more confident.","am","were","will be","have been","1","Wish trái với hiện tại dùng quá khứ đơn; were dùng cho mọi chủ ngữ trong văn phong trang trọng."},
                {"Not until the end ___ the truth.","he knew","did he know","he did know","knew he","1","Not until đầu câu cần đảo ngữ ở mệnh đề chính."},
                {"The proposal needs ___ carefully.","review","to reviewing","reviewing","reviewed","2","Need + V-ing mang nghĩa bị động."},
                {"She speaks as if she ___ the answer.","knows","knew","will know","has known","1","As if giả định trái thực tế hiện tại dùng quá khứ đơn."},
                {"The book, ___ was published last year, became popular.","that","which","who","what","1","Mệnh đề quan hệ không xác định dùng which."},
                {"You had better ___ a doctor.","see","to see","seeing","saw","0","Had better + động từ nguyên mẫu."},
                {"I am looking forward to ___ you.","meet","meeting","met","be meet","1","Look forward to + V-ing."},
                {"The task was too difficult for us ___.","finish","finishing","to finish","finished","2","Too + adjective + to-infinitive."},
                {"She asked me where I ___.","live","do live","lived","am living","2","Câu hỏi gián tiếp dùng trật tự câu khẳng định và lùi thì khi cần."},
                {"Despite ___ ill, he went to work.","be","being","was","to be","1","Despite + danh từ hoặc V-ing."},
                {"No sooner had she arrived ___ the meeting began.","when","then","than","while","2","No sooner...than."},
                {"The manager insisted that the report ___ revised.","is","be","was","being","1","Cấu trúc giả định sau insist that dùng be + V3."},
                {"Were I in your position, I ___ the offer.","accept","accepted","would accept","will accept","2","Đảo ngữ điều kiện loại 2: Were I... = If I were..."},
                {"The data ___ collected from three sources.","was","were","is","has","1","Data thường được xem là danh từ số nhiều trong văn phong học thuật."},
                {"Only after checking the figures ___ the error.","they noticed","did they notice","they did notice","noticed they","1","Only after đầu câu yêu cầu đảo ngữ ở mệnh đề chính."}
        };
        for (String[] q : grammarMore) {
            l.add(new QuizQuestion(G, q[0], q[1], q[2], q[3], q[4], Integer.parseInt(q[5]), q[6]));
        }
        return l;
    }
}