package com.example.englishmate.data;

import com.example.englishmate.data.entity.QuizQuestion;
import com.example.englishmate.util.Constants;

import java.util.ArrayList;
import java.util.List;

/**
 * Ngân hàng ĐỀ THI mô phỏng (Nghe / Nói / Đọc / Viết) theo trình độ A2 và B1.
 *
 * Quy ước:
 *  - examId = SKILL_TRÌNH ĐỘ_SỐ ĐỀ, ví dụ "READING_B1_1".
 *  - Câu MCQ: qType "MCQ". Câu tự luận: qType "ESSAY" (q = đề bài, explanation = bài mẫu, passage = tiêu chí).
 *  - LISTENING: passage là script đọc bằng TTS, người học không thấy script khi làm bài.
 *  - SPEAKING: bài nói thật cần ghi âm & chấm người; ở đây là bài phản xạ chọn câu trả lời phù hợp.
 *  - Muốn thêm đề: copy một khối mcq()/essay() và đổi examId, examOrder. Câu hỏi phải có nội dung khác nhau
 *    (seed kiểm tra trùng theo nội dung câu hỏi).
 */
public final class ExamSeed {
    private ExamSeed() { }

    private static final String LISTENING = "LISTENING";
    private static final String SPEAKING = "SPEAKING";
    private static final String READING = "READING";
    private static final String WRITING = "WRITING";

    private static final String RP_A2 = "Hi Anna,\n\nI'm writing to tell you about our trip. On Saturday we visited the old town in Hội An. "
            + "The shops were small and the food was delicious. We ate noodles by the river. "
            + "Unfortunately, it rained in the afternoon, so we went back to the hotel early.\n\nSee you next week!\nLan";

    private static final String RP_B1 = "Remote work has become popular since the pandemic. Many companies now allow employees to work from home "
            + "two or three days a week. Supporters say it saves time spent commuting and gives workers more flexibility. "
            + "However, critics argue that it can make teamwork harder, and some employees feel lonely or find it difficult "
            + "to separate work from family life. Experts suggest that the most successful arrangement is a hybrid model, "
            + "combining office work with remote days.";

    public static List<QuizQuestion> questions() {
        List<QuizQuestion> l = new ArrayList<>();

        // ================= NGHE A2 (15 phút) =================
        String e = LISTENING + "_A2_1", lv = "A2";
        mcq(l, e, LISTENING, lv, 1, "Man: Excuse me, where is the nearest bus stop?\nWoman: Go straight, then turn left at the bank. It's next to the post office.",
                "Where is the bus stop?", "Next to the post office", "Opposite the hospital", "Behind the school", "Near the train station", 0,
                "Script: 'next to the post office'. Đáp án: Next to the post office.");
        mcq(l, e, LISTENING, lv, 2, "Woman: What would you like to drink?\nMan: A cup of tea, please. No sugar, thanks.",
                "What does the man want to drink?", "Coffee", "Tea without sugar", "Orange juice", "Water", 1,
                "Anh ấy gọi trà, không đường.");
        mcq(l, e, LISTENING, lv, 3, "Narrator: The museum is open from nine in the morning until five in the afternoon. It is closed on Mondays.",
                "When is the museum closed?", "On Sundays", "On Mondays", "On Fridays", "Every day", 1,
                "Bảo tàng đóng cửa vào thứ Hai.");
        mcq(l, e, LISTENING, lv, 4, "Girl: Mom, can we go to the park after school?\nMother: Yes, but first finish your homework.",
                "What must the girl do before going to the park?", "Clean her room", "Finish her homework", "Call her friend", "Buy some food", 1,
                "Mẹ yêu cầu làm xong bài tập về nhà trước.");
        mcq(l, e, LISTENING, lv, 5, "Man: I'm sorry I'm late. The bus was very crowded.\nWoman: That's okay. The meeting starts at ten, so we still have time.",
                "Why was the man late?", "He overslept", "The bus was crowded", "The meeting was cancelled", "He lost his keys", 1,
                "Anh ấy đến muộn vì xe buýt quá đông.");
        mcq(l, e, LISTENING, lv, 6, "Woman: How often do you go swimming?\nMan: Twice a week, usually on Tuesdays and Thursdays.",
                "How often does the man go swimming?", "Every day", "Once a week", "Twice a week", "Never", 2,
                "Twice a week = hai lần một tuần.");

        // ================= ĐỌC A2 (15 phút) =================
        e = READING + "_A2_1"; lv = "A2";
        mcq(l, e, READING, lv, 1, RP_A2, "Where did Lan go on Saturday?",
                "To the beach", "To the old town in Hội An", "To a hotel", "To the airport", 1, "Bài viết nói họ đến phố cổ Hội An.");
        mcq(l, e, READING, lv, 2, RP_A2, "What was the food like?",
                "Bad", "Expensive", "Delicious", "Cold", 2, "Food was delicious = đồ ăn rất ngon.");
        mcq(l, e, READING, lv, 3, RP_A2, "Why did they go back to the hotel early?",
                "It was too hot", "It rained in the afternoon", "The shops were closed", "They were tired of walking", 1,
                "Unfortunately, it rained in the afternoon.");
        mcq(l, e, READING, lv, 4, RP_A2, "Who is Lan writing to?",
                "Her mother", "Anna", "Her teacher", "Her brother", 1, "Hi Anna, ...");
        mcq(l, e, READING, lv, 5, RP_A2, "Where did they eat noodles?",
                "In a restaurant", "At the hotel", "By the river", "In a shop", 2, "We ate noodles by the river.");

        // ================= VIẾT A2 (20 phút) =================
        e = WRITING + "_A2_1"; lv = "A2";
        mcq(l, e, WRITING, lv, 1, null, "Yesterday I ___ to the market with my mother.",
                "go", "went", "going", "goes", 1, "Yesterday -> quá khứ đơn: went.");
        mcq(l, e, WRITING, lv, 2, null, "There ___ many people in the park yesterday.",
                "is", "are", "was", "were", 3, "Danh từ số nhiều ở quá khứ: there were.");
        mcq(l, e, WRITING, lv, 3, null, "She is very good ___ English.",
                "in", "at", "on", "with", 1, "Good at = giỏi về.");
        essay(l, e, WRITING, lv, 4,
                "Viết email ngắn (50–60 từ) gửi bạn Minh để mời bạn đi xem phim vào cuối tuần. Nêu thời gian, địa điểm và hỏi ý kiến của bạn ấy.",
                "Hi Minh,\n\nHow are you? I'd like to invite you to see a movie this Saturday at 2 p.m. at Galaxy Cinema. "
                        + "It's a comedy and I think you will enjoy it. Are you free? Please let me know.\n\nSee you soon,\nLan",
                "Tiêu chí: đủ 3 ý (thời gian, địa điểm, hỏi ý kiến); câu đơn giản đúng ngữ pháp; có lời chào và kết thư.");

        // ================= NÓI A2 (10 phút - phản xạ) =================
        e = SPEAKING + "_A2_1"; lv = "A2";
        mcq(l, e, SPEAKING, lv, 1, null, "A: Hi, what's your name?\nB: ___",
                "My name is Hoa.", "I am fine, thanks.", "I'm from Hanoi.", "It is ten dollars.", 0, "Hỏi tên thì trả lời tên.");
        mcq(l, e, SPEAKING, lv, 2, null, "A: How do you feel today?\nB: ___",
                "It's on the table.", "I'm feeling great, thanks!", "Ten o'clock.", "I like pizza.", 1, "Hỏi cảm thấy thế nào thì nói trạng thái.");
        mcq(l, e, SPEAKING, lv, 3, null, "A: Could you tell me the way to the station?\nB: ___",
                "No, I don't like trains.", "The station is very big.", "Sure. Go straight and turn right at the traffic lights.", "I went there yesterday.", 2,
                "Chỉ đường: Go straight, turn right...");
        mcq(l, e, SPEAKING, lv, 4, null, "A: Thank you for helping me.\nB: ___",
                "You're welcome.", "Goodbye.", "How much is it?", "I'm sorry, I'm late.", 0, "Đáp lại lời cảm ơn: You're welcome.");

        // ================= NGHE B1 (25 phút) =================
        e = LISTENING + "_B1_1"; lv = "B1";
        mcq(l, e, LISTENING, lv, 1, "Woman: The flight to Singapore has been delayed by two hours.\nMan: Oh no. Will we still make the connection?\nWoman: I'm afraid not. The airline will book us on the next flight.",
                "What has happened to the flight?", "It was cancelled", "It will leave early", "It has been delayed", "The man lost his bag", 2,
                "Chuyến bay bị hoãn hai tiếng (delayed).");
        mcq(l, e, LISTENING, lv, 2, "Man: I think we should start a vegetable garden at the back of the house.\nWoman: That's a good idea, but it takes a lot of time to look after it.\nMan: True, but we'd have fresh vegetables every day.",
                "What is the woman's concern?", "The cost is too high", "It needs a lot of time", "The vegetables will not grow", "The garden is too small", 1,
                "Cô ấy lo ngại việc chăm sóc tốn thời gian.");
        mcq(l, e, LISTENING, lv, 3, "Announcement: The library will close early today at four o'clock because of a staff meeting.",
                "Why is the library closing early?", "It is raining heavily", "There is a staff meeting", "The roof is being repaired", "It is a public holiday", 1,
                "Lý do: có cuộc họp nhân viên.");
        mcq(l, e, LISTENING, lv, 4, "Woman: Did you finish the report?\nMan: Almost. I just need to check the figures for the last quarter.\nWoman: Great. Please send it to me before the meeting tomorrow morning.",
                "What does the woman ask the man to do?", "Call the client", "Check the figures again", "Send the report before the meeting", "Cancel the meeting", 2,
                "Cô ấy nhờ gửi báo cáo trước cuộc họp.");
        mcq(l, e, LISTENING, lv, 5, "Man: Our new smartphone will be released next month, but the price has not been decided yet.\nWoman: Will it be cheaper than the old model?\nMan: We are hoping so.",
                "What is still uncertain about the new phone?", "Its release date", "Its price", "Its colour", "Its battery life", 1,
                "Giá chưa được quyết định.");
        mcq(l, e, LISTENING, lv, 6, "Woman: If you want to improve your speaking, you should practise with native speakers every day.\nMan: Even for just ten minutes?\nWoman: Yes, consistency is more important than the length of time.",
                "According to the woman, what is most important?", "Studying grammar for hours", "Speaking consistently", "Living abroad", "Reading newspapers", 1,
                "Sự đều đặn quan trọng hơn thời lượng.");

        // ================= ĐỌC B1 (45 phút) =================
        e = READING + "_B1_1"; lv = "B1";
        mcq(l, e, READING, lv, 1, RP_B1, "According to the passage, why do supporters like remote work?",
                "It is cheaper for the company", "It saves commuting time", "It makes teamwork easier", "It reduces salaries", 1,
                "Supporters say it saves time spent commuting.");
        mcq(l, e, READING, lv, 2, RP_B1, "What disadvantage of remote work is mentioned?",
                "Workers earn less money", "Teamwork can become harder", "Offices become too noisy", "Employees take more holidays", 1,
                "Critics argue that it can make teamwork harder.");
        mcq(l, e, READING, lv, 3, RP_B1, "What do experts recommend?",
                "Working from home full time", "Never working remotely", "A mix of office and remote work", "Working only at weekends", 2,
                "The most successful arrangement is a hybrid model.");
        mcq(l, e, READING, lv, 4, RP_B1, "The word 'critics' in the passage is closest in meaning to:",
                "supporters", "opponents", "workers", "managers", 1, "Critics ~ những người phản đối, chỉ trích.");
        mcq(l, e, READING, lv, 5, RP_B1, "How many days a week do many companies allow working from home?",
                "One day", "Two or three days", "Five days", "Never", 1, "Two or three days a week.");

        // ================= VIẾT B1 (30 phút) =================
        e = WRITING + "_B1_1"; lv = "B1";
        mcq(l, e, WRITING, lv, 1, null, "If she ___ harder, she would pass the test.",
                "study", "studied", "studying", "studies", 1, "Điều kiện loại 2: If + V2/ed.");
        mcq(l, e, WRITING, lv, 2, null, "The house ___ in 1990.",
                "built", "was built", "has built", "is building", 1, "Bị động quá khứ đơn: was + V3.");
        mcq(l, e, WRITING, lv, 3, null, "She has been working here ___ 2018.",
                "since", "for", "during", "ago", 0, "Since + mốc thời gian.");
        essay(l, e, WRITING, lv, 4,
                "Viết đoạn văn (80–100 từ) về lợi ích và bất lợi của việc học trực tuyến. Nêu ít nhất 2 lợi ích, 1 bất lợi và ý kiến cá nhân.",
                "Online learning has become very popular. One major advantage is flexibility, because students can study at any time and from any place. "
                        + "It can also be cheaper than attending a university. However, online learning has disadvantages. Many students feel isolated "
                        + "without face-to-face interaction, and some find it hard to stay motivated. In my opinion, online learning is useful, but it works best "
                        + "as a supplement to traditional classes.",
                "Tiêu chí: có ý kiến rõ ràng; 2 lợi ích + 1 bất lợi có ví dụ; liên kết câu bằng từ nối (However, In my opinion); đủ độ dài 80–100 từ.");

        // ================= NÓI B1 (15 phút - phản xạ) =================
        e = SPEAKING + "_B1_1"; lv = "B1";
        mcq(l, e, SPEAKING, lv, 1, null, "A: I'm thinking about buying a new laptop. What do you suggest?\nB: ___",
                "Why don't you compare prices online before you decide?", "Laptops are made of metal.", "I bought a bag yesterday.", "Yes, the laptop is on the desk.", 0,
                "Đưa ra lời gợi ý: Why don't you...?");
        mcq(l, e, SPEAKING, lv, 2, null, "A: I'm sorry, I forgot your birthday.\nB: ___",
                "Your birthday is in May.", "I forgot my umbrella.", "Don't worry, it's not a big deal.", "Birthdays are on Sundays.", 2,
                "Đáp lại lời xin lỗi: Don't worry...");
        mcq(l, e, SPEAKING, lv, 3, null, "A: Do you think working from home is better than working in an office?\nB: ___",
                "I work in a bank.", "Offices are large.", "In my opinion, it depends on the job and the person.", "I think it is raining.", 2,
                "Nêu ý kiến: In my opinion, ...");
        mcq(l, e, SPEAKING, lv, 4, null, "A: Could you explain why the project was delayed?\nB: ___",
                "The project is on the second floor.", "Certainly. The main reason was a shortage of staff.", "I like projects a lot.", "Delays are very long.", 1,
                "Giải thích lý do: The main reason was...");

        return l;
    }

    private static void mcq(List<QuizQuestion> l, String examId, String skill, String level, int order,
                            String passage, String q, String a, String b, String c, String d,
                            int correct, String expl) {
        QuizQuestion x = new QuizQuestion(label(skill), q, a, b, c, d, correct, expl);
        x.setExamId(examId);
        x.setExamOrder(order);
        x.setSkill(skill);
        x.setLevel(level);
        x.setQType("MCQ");
        x.setPassage(passage);
        l.add(x);
    }

    private static void essay(List<QuizQuestion> l, String examId, String skill, String level, int order,
                              String prompt, String model, String rubric) {
        QuizQuestion x = new QuizQuestion(label(skill), prompt, "", "", "", "", 0, model);
        x.setExamId(examId);
        x.setExamOrder(order);
        x.setSkill(skill);
        x.setLevel(level);
        x.setQType("ESSAY");
        x.setPassage(rubric);
        l.add(x);
    }

    private static String label(String skill) {
        return Constants.skillLabel(skill);
    }
}