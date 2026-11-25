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
        // Bổ sung vốn từ theo các chủ đề thường gặp trong học tập và giao tiếp.
        String[][] extraWords = {
                {"achieve","/əˈtʃiːv/","verb","đạt được","You can achieve your goals with practice.","Học tập"},
                {"attend","/əˈtend/","verb","tham dự","I attend an English class twice a week.","Học tập"},
                {"concentrate","/ˈkɑːnsəntreɪt/","verb","tập trung","Please concentrate on the lesson.","Học tập"},
                {"revise","/rɪˈvaɪz/","verb","ôn tập, xem lại","I revise new words before bed.","Học tập"},
                {"improve","/ɪmˈpruːv/","verb","cải thiện","Reading helps improve your vocabulary.","Học tập"},
                {"knowledge","/ˈnɑːlɪdʒ/","noun","kiến thức","Knowledge comes from learning.","Học tập"},
                {"research","/ˈriːsɜːrtʃ/","noun","nghiên cứu","Our team is doing research.","Học tập"},
                {"presentation","/ˌprezənˈteɪʃn/","noun","bài thuyết trình","My presentation is about technology.","Học tập"},
                {"skill","/skɪl/","noun","kỹ năng","Speaking is an important skill.","Học tập"},
                {"confident","/ˈkɑːnfɪdənt/","adjective","tự tin","She feels confident when speaking English.","Giao tiếp"},
                {"conversation","/ˌkɑːnvərˈseɪʃn/","noun","cuộc trò chuyện","We had a short conversation.","Giao tiếp"},
                {"communicate","/kəˈmjuːnɪkeɪt/","verb","giao tiếp","English helps us communicate globally.","Giao tiếp"},
                {"request","/rɪˈkwest/","noun","lời yêu cầu","Could you help me with this request?","Giao tiếp"},
                {"available","/əˈveɪləbl/","adjective","có sẵn, rảnh","Are you available this afternoon?","Giao tiếp"},
                {"schedule","/ˈskedʒuːl/","noun","lịch trình","Let us check the schedule.","Công việc"},
                {"project","/ˈprɑːdʒekt/","noun","dự án","We are working on a new project.","Công việc"},
                {"colleague","/ˈkɑːliːɡ/","noun","đồng nghiệp","My colleague sent me an email.","Công việc"},
                {"negotiate","/nɪˈɡoʊʃieɪt/","verb","đàm phán","They need to negotiate the price.","Công việc"},
                {"customer","/ˈkʌstəmər/","noun","khách hàng","The customer needs more information.","Công việc"},
                {"experience","/ɪkˈspɪriəns/","noun","kinh nghiệm","She has three years of experience.","Công việc"},
                {"departure","/dɪˈpɑːrtʃər/","noun","sự khởi hành","Our departure is at 8 a.m.","Du lịch"},
                {"arrival","/əˈraɪvl/","noun","sự đến nơi","The arrival time is 10 p.m.","Du lịch"},
                {"boarding pass","/ˈbɔːrdɪŋ pæs/","noun","thẻ lên máy bay","Please show your boarding pass.","Du lịch"},
                {"luggage","/ˈlʌɡɪdʒ/","noun","hành lý","Where can I collect my luggage?","Du lịch"},
                {"journey","/ˈdʒɜːrni/","noun","chuyến đi","Have a safe journey!","Du lịch"},
                {"reservation","/ˌrezərˈveɪʃn/","noun","sự đặt chỗ","I have a hotel reservation.","Du lịch"},
                {"delicious","/dɪˈlɪʃəs/","adjective","ngon","This local food is delicious.","Ẩm thực"},
                {"ingredient","/ɪnˈɡriːdiənt/","noun","nguyên liệu","What ingredients are in this soup?","Ẩm thực"},
                {"recommend","/ˌrekəˈmend/","verb","giới thiệu, đề xuất","Can you recommend a restaurant?","Ẩm thực"},
                {"appointment","/əˈpɔɪntmənt/","noun","cuộc hẹn","I have a doctor's appointment.","Đời sống"},
                {"neighborhood","/ˈneɪbərhʊd/","noun","khu phố","My neighborhood is quiet.","Đời sống"},
                {"environment","/ɪnˈvaɪrənmənt/","noun","môi trường","We should protect the environment.","Đời sống"},
                {"healthy","/ˈhelθi/","adjective","khỏe mạnh","A healthy diet is important.","Đời sống"},
                {"exercise","/ˈeksərsaɪz/","noun","việc tập thể dục","I do exercise every morning.","Đời sống"},
                {"weather","/ˈweðər/","noun","thời tiết","The weather is sunny today.","Đời sống"},
                {"crowded","/ˈkraʊdɪd/","adjective","đông đúc","The bus is crowded.","Đời sống"},
                {"convenient","/kənˈviːniənt/","adjective","thuận tiện","Online learning is convenient.","Đời sống"},
                {"borrow","/ˈbɑːroʊ/","verb","mượn","Can I borrow your dictionary?","Học tập"},
                {"lend","/lend/","verb","cho mượn","Could you lend me a pen?","Giao tiếp"},
                {"decision","/dɪˈsɪʒn/","noun","quyết định","It was a difficult decision.","Công việc"},
                {"opportunity","/ˌɑːpərˈtuːnəti/","noun","cơ hội","This is a good opportunity.","Công việc"},
                {"prepare","/prɪˈper/","verb","chuẩn bị","I need to prepare for the interview.","Công việc"},
                {"successful","/səkˈsesfl/","adjective","thành công","The event was successful.","Công việc"},
                {"carefully","/ˈkerfəli/","adverb","một cách cẩn thận","Please read the instructions carefully.","Học tập"},
                {"usually","/ˈjuːʒuəli/","adverb","thường xuyên","I usually get up at six.","Đời sống"},
                {"sometimes","/ˈsʌmtaɪmz/","adverb","thỉnh thoảng","We sometimes eat out.","Đời sống"},
                {"although","/ɔːlˈðoʊ/","conjunction","mặc dù","Although it rained, we went out.","Ngữ pháp"},
                {"because","/bɪˈkɔːz/","conjunction","bởi vì","I stayed home because I was tired.","Ngữ pháp"},
                {"therefore","/ˈðerfɔːr/","adverb","do đó","It was late; therefore, we left.","Ngữ pháp"},
                {"instead","/ɪnˈsted/","adverb","thay vào đó","I walked instead of taking a taxi.","Ngữ pháp"}
        };
        for (String[] w : extraWords) {
            String word = w[0].trim();
            boolean exists = false;
            for (Word old : l) if (old.getWord().equalsIgnoreCase(word)) { exists = true; break; }
            if (!exists) l.add(new Word(word, w[1], w[2], w[3], w[4], w[5], false));
        }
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
        l.add(new Lesson("Thì quá khứ đơn (Past Simple)", "Thì", "A1",
                "CÔNG THỨC\n• Khẳng định: S + V2/ed + O\n• Phủ định: S + did not + V nguyên mẫu\n• Nghi vấn: Did + S + V nguyên mẫu?\n\nCÁCH DÙNG\nDiễn tả hành động đã xảy ra và kết thúc trong quá khứ. Dấu hiệu: yesterday, last week, ago, in 2020.\n\nĐỘNG TỪ\nĐộng từ có quy tắc thêm -ed; động từ bất quy tắc dùng cột 2.",
                "I visited my grandparents yesterday.\nShe bought a new phone last week.\nDid you watch the film?",
                "Sai: Did you went...? → Đúng: Did you go...? Sau did/didn't luôn dùng V nguyên mẫu."));
        l.add(new Lesson("Thì tương lai đơn (Future Simple)", "Thì", "A2",
                "CÔNG THỨC\n• Khẳng định: S + will + V\n• Phủ định: S + will not (won't) + V\n• Nghi vấn: Will + S + V?\n\nCÁCH DÙNG\nDự đoán, quyết định ngay lúc nói, lời hứa hoặc đề nghị.\nLưu ý: shall đôi khi dùng với I/We trong văn phong trang trọng.",
                "I will call you tonight.\nIt will rain tomorrow.\nWill you help me?",
                "Sai: She will goes. → Đúng: She will go. Sau will dùng động từ nguyên mẫu."));
        l.add(new Lesson("Thì hiện tại hoàn thành (Present Perfect)", "Thì", "B1",
                "CÔNG THỨC\nS + have/has + V3/ed\nPhủ định: have/has not + V3\nNghi vấn: Have/Has + S + V3?\n\nCÁCH DÙNG\nKinh nghiệm, hành động vừa hoàn tất hoặc bắt đầu trong quá khứ và còn liên quan hiện tại. Dấu hiệu: already, yet, just, ever, never, since, for.",
                "I have visited Da Nang twice.\nShe has lived here for five years.\nHave you ever tried sushi?",
                "Không dùng mốc quá khứ đã kết thúc như yesterday với hiện tại hoàn thành. Sai: I have seen him yesterday."));
        l.add(new Lesson("Danh từ đếm được và không đếm được", "Danh từ", "A2",
                "DANH TỪ ĐẾM ĐƯỢC\nCó dạng số ít/số nhiều: a book, two books. Dùng a/an ở số ít.\n\nDANH TỪ KHÔNG ĐẾM ĐƯỢC\nKhông dùng a/an và thường không thêm -s: water, advice, information, furniture.\n\nLƯỢNG TỪ\nMany/few dùng với danh từ đếm được; much/little dùng với danh từ không đếm được; a lot of dùng được với cả hai.",
                "There are many books on the shelf.\nWe don't have much time.\nCan I have some water?",
                "Sai: an advice / many informations. → Đúng: some advice / much information."));
        l.add(new Lesson("Danh từ số ít và số nhiều", "Danh từ", "A1",
                "QUY TẮC\n• Thông thường thêm -s: book → books.\n• Thêm -es sau s, sh, ch, x, z: box → boxes.\n• Phụ âm + y: đổi y thành ies: city → cities.\n• Một số bất quy tắc: child → children; man → men; foot → feet.",
                "One child is playing. Two children are reading.\nThere are three boxes.",
                "Không phải danh từ nào cũng thêm -s. Cần ghi nhớ các dạng bất quy tắc như people, men, women."));
        l.add(new Lesson("Đại từ nhân xưng và tính từ sở hữu", "Đại từ", "A1",
                "ĐẠI TỪ CHỦ NGỮ: I, you, we, they, he, she, it đứng trước động từ.\nTÂN NGỮ: me, you, us, them, him, her, it đứng sau động từ/giới từ.\nTÍNH TỪ SỞ HỮU: my, your, our, their, his, her, its + danh từ.\nĐẠI TỪ SỞ HỮU: mine, yours, ours, theirs, his, hers đứng độc lập.",
                "She loves her dog.\nThis book is mine.\nThe teacher gave us homework.",
                "Sai: Me am a student. → Đúng: I am a student. Không nhầm my book với mine."));
        l.add(new Lesson("Giới từ chỉ thời gian in / on / at", "Giới từ", "A2",
                "IN: tháng, năm, mùa, buổi trong ngày (in July, in 2026, in the morning).\nON: ngày và thứ (on Monday, on 25 November).\nAT: giờ và thời điểm cụ thể (at 7 o'clock, at noon, at night).\nMột số cụm cố định: at the weekend (Anh-Anh), on the weekend (Anh-Mỹ).",
                "My birthday is in May.\nThe meeting is on Friday.\nI wake up at 6 a.m.",
                "Không nói at Monday hoặc in 7 o'clock. Hãy xác định đơn vị thời gian trước khi chọn giới từ."));
        l.add(new Lesson("Giới từ chỉ nơi chốn", "Giới từ", "A2",
                "IN: bên trong không gian/khu vực (in the room, in Vietnam).\nON: trên bề mặt (on the table, on the wall).\nAT: tại một địa điểm/điểm cụ thể (at the bus stop, at school).\nUNDER: bên dưới; BETWEEN: ở giữa hai đối tượng; NEXT TO: bên cạnh; IN FRONT OF: phía trước.",
                "The keys are on the table.\nShe is waiting at the station.\nThe cat is under the chair.",
                "Phân biệt at school (tại trường) và in the classroom (bên trong lớp học)."));
        l.add(new Lesson("Động từ khuyết thiếu can / could / must / should", "Động từ khuyết thiếu", "A2",
                "CAN: khả năng/cho phép. COULD: khả năng trong quá khứ hoặc lời nhờ lịch sự. MUST: sự bắt buộc mạnh. SHOULD: lời khuyên.\nCẤU TRÚC: S + modal verb + V nguyên mẫu. Không thêm -s ở ngôi thứ ba và không dùng do/does để tạo phủ định/câu hỏi.",
                "I can swim.\nCould you open the window?\nYou should get more sleep.\nYou must wear a helmet.",
                "Sai: She can sings. → Đúng: She can sing. Sau modal verb luôn là V nguyên mẫu."));
        l.add(new Lesson("So sánh hơn và so sánh nhất", "Tính từ", "A2",
                "SO SÁNH HƠN\nTính từ ngắn: adj-er + than. Tính từ dài: more + adj + than.\nSO SÁNH NHẤT\nTính từ ngắn: the + adj-est. Tính từ dài: the most + adj.\nBẤT QUY TẮC: good → better → the best; bad → worse → the worst.",
                "My bag is heavier than yours.\nThis is the most interesting book.\nToday is better than yesterday.",
                "Sai: more easier. → Đúng: easier. Không dùng đồng thời more và hậu tố -er."));
        l.add(new Lesson("Trạng từ tần suất", "Trạng từ", "A2",
                "Các trạng từ phổ biến: always, usually, often, sometimes, rarely, never.\nVỊ TRÍ\n• Đứng trước động từ thường: I usually walk.\n• Đứng sau động từ to be: She is always kind.\n• Đứng giữa trợ động từ và động từ chính: I have never been there.",
                "He often plays tennis.\nThey are sometimes late.\nI never drink coffee at night.",
                "Sai: I go always to school. → Đúng: I always go to school."));
        l.add(new Lesson("There is / There are", "Cấu trúc câu", "A1",
                "THERE IS + danh từ số ít/không đếm được.\nTHERE ARE + danh từ số nhiều.\nPhủ định: There isn't / There aren't.\nCâu hỏi: Is there...? / Are there...?\nDùng để giới thiệu sự tồn tại/vị trí của người hoặc vật.",
                "There is a book on the desk.\nThere are five students in the room.\nIs there any milk?",
                "Sai: There is two cats. → Đúng: There are two cats. Động từ hòa hợp với danh từ phía sau."));
        l.add(new Lesson("Some / Any / Much / Many", "Lượng từ", "A2",
                "SOME: thường dùng trong câu khẳng định và lời mời/đề nghị. ANY: thường dùng trong câu phủ định và nghi vấn.\nMANY: danh từ đếm được số nhiều. MUCH: danh từ không đếm được.\nA FEW: một vài (đếm được); A LITTLE: một ít (không đếm được).",
                "I have some questions.\nDo you have any brothers?\nThere isn't much sugar.\nHow many students are there?",
                "Không dùng much với danh từ đếm được số nhiều trong cách dùng cơ bản: many books, không phải much books."));
        l.add(new Lesson("Liên từ and / but / because / so / although", "Liên từ", "B1",
                "AND: bổ sung ý. BUT: tương phản. BECAUSE: nêu nguyên nhân. SO: nêu kết quả. ALTHOUGH: nhượng bộ/tương phản.\nAlthough và but không thường dùng cùng nhau trong cùng một cấu trúc. Because và so cũng không cần ghép đôi trong cùng một câu đơn.",
                "I was tired, but I finished my work.\nShe stayed home because it rained.\nAlthough it was cold, we went out.",
                "Sai: Although it rained, but we went out. → Đúng: Although it rained, we went out."));
        l.add(new Lesson("Câu bị động cơ bản (Passive Voice)", "Câu bị động", "B1",
                "CẤU TRÚC CHUNG: S + be + V3/ed (+ by O).\nDùng khi muốn nhấn mạnh hành động/đối tượng chịu tác động hơn người thực hiện. Thì của be thay đổi theo thì của câu chủ động.\nHiện tại đơn: am/is/are + V3. Quá khứ đơn: was/were + V3.",
                "English is spoken in many countries.\nThe window was broken yesterday.\nThe homework is checked by the teacher.",
                "Không bỏ động từ be. Sai: The room cleaned every day. → Đúng: The room is cleaned every day."));
        l.add(new Lesson("Động từ theo sau bởi V-ing hoặc to V", "Động từ", "B1",
                "Một số động từ + V-ing: enjoy, avoid, finish, mind, suggest.\nMột số động từ + to V: want, decide, hope, plan, need.\nMột số động từ có thể đi với cả hai nhưng nghĩa thay đổi: stop, remember, forget.",
                "I enjoy reading books.\nShe decided to study abroad.\nHe stopped smoking.",
                "Sai: I enjoy to read. → Đúng: I enjoy reading. Học theo cụm động từ để nhớ dạng theo sau."));
        l.add(new Lesson("Câu hỏi Wh- questions", "Cấu trúc câu", "A1",
                "Từ để hỏi: What (cái gì), Where (ở đâu), When (khi nào), Who (ai), Why (tại sao), Which (cái nào), How (như thế nào).\nCấu trúc thường gặp: Wh-word + do/does/did + S + V? Với to be: Wh-word + am/is/are + S?",
                "Where do you live?\nWhat does she do?\nWhy are you late?\nHow did they travel?",
                "Sau does/did dùng động từ nguyên mẫu: What does he likes? là sai; What does he like? là đúng."));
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
        l.add(new QuizQuestion(G, "We ___ a movie last night.", "watch", "watched", "watches", "watching", 1, "Last night là dấu hiệu quá khứ đơn; watch → watched."));
        l.add(new QuizQuestion(G, "Did she ___ you yesterday?", "called", "calls", "call", "calling", 2, "Sau did dùng động từ nguyên mẫu."));
        l.add(new QuizQuestion(G, "I ___ my homework already.", "have finished", "has finished", "finish", "finishing", 0, "I + have + V3; already thường gặp trong hiện tại hoàn thành."));
        l.add(new QuizQuestion(G, "There ___ two chairs in the room.", "is", "are", "am", "be", 1, "Two chairs là danh từ số nhiều nên dùng there are."));
        l.add(new QuizQuestion(G, "You ___ wear a seat belt. It's the law.", "might", "could", "must", "would", 2, "Must diễn tả sự bắt buộc."));
        l.add(new QuizQuestion(G, "This test is ___ than the last one.", "easy", "easier", "easiest", "more easy", 1, "Tính từ ngắn easy đổi y thành ier: easier."));
        l.add(new QuizQuestion(G, "She is ___ late for class.", "usually", "usual", "use", "usage", 0, "Usually là trạng từ tần suất, đứng trước động từ thường."));
        l.add(new QuizQuestion(G, "There isn't ___ milk in the fridge.", "many", "a few", "much", "several", 2, "Milk không đếm được nên dùng much trong câu phủ định."));
        l.add(new QuizQuestion(G, "I stayed at home ___ I was sick.", "because", "although", "but", "so", 0, "Because giới thiệu nguyên nhân."));
        l.add(new QuizQuestion(G, "The classroom ___ every afternoon.", "clean", "cleans", "is cleaned", "cleaning", 2, "Câu bị động hiện tại đơn: is + V3."));
        l.add(new QuizQuestion(G, "He enjoys ___ books.", "read", "to read", "reading", "reads", 2, "Enjoy đi với V-ing."));
        l.add(new QuizQuestion(G, "___ do you go to the library? - Twice a week.", "How often", "How long", "How far", "How much", 0, "How often hỏi tần suất."));
        l.add(new QuizQuestion(G, "I have lived here ___ 2021.", "for", "since", "during", "from", 1, "Since + mốc thời gian; for + khoảng thời gian."));
        l.add(new QuizQuestion(G, "She bought ___ umbrella.", "a", "an", "the", "some", 1, "Umbrella bắt đầu bằng âm nguyên âm nên dùng an."));
        l.add(new QuizQuestion(G, "If you study hard, you ___ the exam.", "pass", "passed", "will pass", "would passed", 2, "Điều kiện loại 1: If + hiện tại đơn, will + V."));
        l.add(new QuizQuestion(G, "My brother is interested ___ music.", "on", "at", "in", "for", 2, "Cụm cố định: be interested in."));
        l.add(new QuizQuestion(G, "The keys are ___ the table.", "in", "on", "at", "between", 1, "On dùng cho vị trí trên bề mặt."));
        l.add(new QuizQuestion(G, "___ you help me, please?", "Could", "Must", "Should", "Have", 0, "Could you...? là cách nhờ vả lịch sự."));
        l.add(new QuizQuestion(G, "I don't have ___ questions.", "some", "any", "much", "a little", 1, "Any thường dùng trong câu phủ định."));
        l.add(new QuizQuestion(G, "Although it was raining, we ___ out.", "go", "went", "gone", "going", 1, "Mệnh đề chính ở quá khứ đơn: went."));
        l.add(new QuizQuestion(V, "\"Achieve\" gần nghĩa nhất với từ nào?", "forget", "reach", "lose", "avoid", 1, "Achieve = đạt được; gần nghĩa với reach."));
        l.add(new QuizQuestion(V, "\"Confident\" nghĩa là gì?", "tự tin", "lo lắng", "mệt mỏi", "bối rối", 0, "Confident = tự tin."));
        l.add(new QuizQuestion(V, "Từ nào có nghĩa là \"kinh nghiệm\"?", "opportunity", "experience", "environment", "appointment", 1, "Experience = kinh nghiệm/trải nghiệm."));
        l.add(new QuizQuestion(V, "\"Convenient\" nghĩa là gì?", "nguy hiểm", "bất tiện", "thuận tiện", "đắt đỏ", 2, "Convenient = thuận tiện."));
        l.add(new QuizQuestion(V, "What is the opposite of \"crowded\"?", "busy", "empty", "noisy", "modern", 1, "Empty = trống; trái nghĩa với crowded = đông đúc."));
        l.add(new QuizQuestion(V, "\"Borrow\" nghĩa là gì?", "cho mượn", "mượn", "mua", "bán", 1, "Borrow = mượn; lend = cho mượn."));
        l.add(new QuizQuestion(V, "A person who buys goods or services is a ___.", "customer", "colleague", "manager", "passenger", 0, "Customer = khách hàng."));
        l.add(new QuizQuestion(V, "\"Delicious\" thường dùng để miêu tả điều gì?", "thời tiết", "món ăn", "lịch trình", "cuộc họp", 1, "Delicious = ngon, thường mô tả đồ ăn."));
        l.add(new QuizQuestion(V, "\"Departure\" có nghĩa là gì?", "sự đến nơi", "sự khởi hành", "đặt chỗ", "hành lý", 1, "Departure = sự khởi hành; arrival = sự đến nơi."));
        l.add(new QuizQuestion(V, "Choose the correct phrase:", "make a homework", "do homework", "do a progress", "make an exercise", 1, "Cụm đúng là do homework."));
        l.add(new QuizQuestion(V, "\"Opportunity\" nghĩa là gì?", "khó khăn", "cơ hội", "quyết định", "kỹ năng", 1, "Opportunity = cơ hội."));
        l.add(new QuizQuestion(V, "Từ nào là trạng từ?", "careful", "carefully", "carefulness", "care", 1, "Carefully là trạng từ; careful là tính từ."));
        l.add(new QuizQuestion(V, "\"Recommend\" nghĩa là gì?", "từ chối", "đề xuất/giới thiệu", "quên", "chuẩn bị", 1, "Recommend = đề xuất hoặc giới thiệu."));
        l.add(new QuizQuestion(V, "\"Healthy\" gần nghĩa nhất với:", "fit", "sick", "weak", "tired", 0, "Healthy = khỏe mạnh; fit có nghĩa gần nhất trong các lựa chọn."));
        l.add(new QuizQuestion(V, "What does \"schedule\" mean?", "lịch trình", "nguyên liệu", "môi trường", "học bổng", 0, "Schedule = lịch trình/thời gian biểu."));
        return l;
    }
}
