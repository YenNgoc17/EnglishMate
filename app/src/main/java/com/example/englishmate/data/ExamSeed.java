package com.example.englishmate.data;

import com.example.englishmate.data.entity.QuizQuestion;
import java.util.ArrayList;
import java.util.List;

/** Bộ đề tổng hợp: 5 trình độ x 10 đề, mỗi đề 100 câu chia đều 4 kỹ năng. */
public final class ExamSeed {
    private ExamSeed() { }

    private static final String[][] A1 = {
            {"apple","quả táo","I eat an apple every day."},{"family","gia đình","My family is small."},{"breakfast","bữa sáng","I have breakfast at seven."},{"kitchen","nhà bếp","My mother is in the kitchen."},{"thirsty","khát nước","I am thirsty after running."},
            {"usually","thường xuyên","I usually walk to school."},{"friendly","thân thiện","Our new teacher is friendly."},{"weather","thời tiết","The weather is sunny today."},{"library","thư viện","She reads in the library."},{"holiday","kỳ nghỉ","We travel during the holiday."},
            {"market","chợ","They buy fruit at the market."},{"expensive","đắt","This jacket is expensive."},{"beautiful","đẹp","The garden is beautiful."},{"hungry","đói","The children are hungry."},{"arrive","đến nơi","The bus will arrive soon."},
            {"borrow","mượn","Can I borrow your pen?"},{"careful","cẩn thận","Be careful on the stairs."},{"between","ở giữa","The bank is between two shops."},{"often","thường","He often plays football."},{"weekend","cuối tuần","I relax at the weekend."},
            {"ticket","vé","I need a train ticket."},{"message","tin nhắn","Please send me a message."},{"early","sớm","She gets up early."},{"quiet","yên tĩnh","This room is quiet."},{"choose","lựa chọn","Choose your favourite colour."}
    };
    private static final String[][] A2 = {
            {"appointment","cuộc hẹn","I have a dentist appointment."},{"available","có sẵn","Are you available tomorrow?"},{"complain","phàn nàn","Customers complain about the delay."},{"direction","chỉ đường","Could you give me directions?"},{"environment","môi trường","We should protect the environment."},
            {"improve","cải thiện","I want to improve my English."},{"invitation","lời mời","Thank you for the invitation."},{"neighbourhood","khu dân cư","This neighbourhood is peaceful."},{"opportunity","cơ hội","It is a good opportunity."},{"prepare","chuẩn bị","We need to prepare for the exam."},
            {"recommend","giới thiệu","Can you recommend a restaurant?"},{"repair","sửa chữa","They will repair the road."},{"reservation","sự đặt chỗ","I made a hotel reservation."},{"schedule","lịch trình","My schedule is very busy."},{"solution","giải pháp","We need a practical solution."},
            {"suggest","đề nghị","I suggest taking a taxi."},{"surprised","ngạc nhiên","She was surprised by the news."},{"traditional","truyền thống","This is a traditional dish."},{"traffic","giao thông","Traffic is heavy this morning."},{"volunteer","tình nguyện viên","He works as a volunteer."},
            {"appointment","cuộc hẹn","Please confirm your appointment."},{"comfortable","thoải mái","The hotel room is comfortable."},{"dangerous","nguy hiểm","It is dangerous to drive fast."},{"decision","quyết định","It was a difficult decision."},{"experience","kinh nghiệm","It was a useful experience."}
    };
    private static final String[][] B1 = {
            {"achievement","thành tựu","Graduation was a major achievement."},{"alternative","sự lựa chọn thay thế","We need an alternative plan."},{"benefit","lợi ích","Exercise has many benefits."},{"challenge","thử thách","Learning a language is a challenge."},{"consequence","hậu quả","Every decision has consequences."},
            {"contribute","đóng góp","Everyone can contribute ideas."},{"efficient","hiệu quả","The new system is more efficient."},{"essential","thiết yếu","Water is essential for life."},{"evidence","bằng chứng","There is evidence to support the claim."},{"flexible","linh hoạt","Flexible hours help employees."},
            {"influence","ảnh hưởng","Friends can influence our choices."},{"maintain","duy trì","It is important to maintain balance."},{"occur","xảy ra","The problem may occur again."},{"persuade","thuyết phục","She tried to persuade him."},{"prevent","ngăn chặn","Vaccines help prevent disease."},
            {"priority","ưu tiên","Safety is our top priority."},{"require","đòi hỏi","The job requires experience."},{"resource","tài nguyên","Time is a valuable resource."},{"significant","đáng kể","There was a significant improvement."},{"various","đa dạng","The course covers various topics."},
            {"approach","cách tiếp cận","We need a different approach."},{"attitude","thái độ","A positive attitude is helpful."},{"circumstance","hoàn cảnh","Under these circumstances, we should wait."},{"community","cộng đồng","The project supports the community."},{"reliable","đáng tin cậy","Choose a reliable source."}
    };
    private static final String[][] B2 = {
            {"ambiguous","mơ hồ","The instructions were ambiguous."},{"coherent","mạch lạc","Write a coherent argument."},{"compelling","thuyết phục","She presented a compelling case."},{"controversial","gây tranh cãi","It remains a controversial issue."},{"conventional","theo lối thông thường","They rejected conventional methods."},
            {"derive","bắt nguồn","The word derives from Latin."},{"diminish","giảm sút","The pain began to diminish."},{"enhance","nâng cao","Technology can enhance learning."},{"inevitable","không thể tránh khỏi","Some change is inevitable."},{"innovative","đổi mới","They developed an innovative solution."},
            {"interpret","diễn giải","How do you interpret the data?"},{"negotiate","đàm phán","The teams will negotiate a deal."},{"obstacle","trở ngại","Lack of funding is an obstacle."},{"preliminary","sơ bộ","These are preliminary findings."},{"profound","sâu sắc","The book had a profound impact."},
            {"reluctant","miễn cưỡng","He was reluctant to leave."},{"retain","giữ lại","The company wants to retain staff."},{"subsequent","tiếp theo","Subsequent studies confirmed it."},{"sufficient","đầy đủ","We have sufficient evidence."},{"undergo","trải qua","The building will undergo repairs."},
            {"validity","tính hợp lệ","Researchers questioned the validity."},{"widespread","phổ biến rộng rãi","The disease became widespread."},{"allocate","phân bổ","We must allocate resources carefully."},{"comprehensive","toàn diện","The report provides a comprehensive review."},{"feasible","khả thi","The proposal is financially feasible."}
    };
    private static final String[][] C1 = {
            {" alleviate","làm dịu","The policy may alleviate poverty."},{" arduous","khó khăn","It was an arduous journey."},{" corroborate","xác nhận bằng chứng","The data corroborate the theory."},{" detrimental","có hại","Smoking is detrimental to health."},{" disparity","sự chênh lệch","The report highlights income disparity."},
            {"eloquent","hùng biện","She gave an eloquent speech."},{" exacerbate","làm trầm trọng","Stress can exacerbate the condition."},{" meticulous","tỉ mỉ","He kept meticulous records."},{" mitigate","giảm nhẹ","New measures may mitigate the risk."},{" obsolete","lỗi thời","The technology is now obsolete."},
            {" paramount","quan trọng nhất","Public safety is paramount."},{" pervasive","lan rộng","The influence is pervasive."},{" pragmatic","thực tế","We need a pragmatic response."},{" scrutinize","xem xét kỹ","Experts scrutinized the evidence."},{" stringent","nghiêm ngặt","The industry faces stringent rules."},
            {"substantiate","chứng minh","Further research must substantiate the claim."},{" succinct","ngắn gọn","Please provide a succinct summary."},{"tentative","chưa chắc chắn","They reached a tentative agreement."},{"ubiquitous","có mặt khắp nơi","Smartphones are ubiquitous."},{"undermine","làm suy yếu","The scandal could undermine trust."},
            {" vehement","mãnh liệt","She expressed vehement opposition."},{" alleviate","làm giảm","The treatment can alleviate symptoms."},{"contemplate","suy ngẫm","He contemplated the consequences."},{"discrepancy","sự khác biệt","There is a discrepancy in the figures."},{"equitable","công bằng","They aim for an equitable outcome."}
    };

    private static final String[][] GRAMMAR = {
            {"She ___ to school every day.","go","goes","going","gone","1","Hiện tại đơn: chủ ngữ ngôi thứ ba số ít thêm -s/-es."},
            {"They ___ dinner when I called.","have","were having","are having","has","1","Hành động đang diễn ra trong quá khứ dùng quá khứ tiếp diễn."},
            {"I have lived here ___ 2021.","for","since","during","from","1","Since đi với mốc thời gian."},
            {"If I ___ more time, I would travel.","have","had","will have","has","1","Điều kiện loại 2: If + quá khứ đơn, would + động từ nguyên mẫu."},
            {"The report ___ yesterday.","writes","wrote","was written","is writing","2","Bị động quá khứ đơn: was/were + V3."},
            {"This is the person ___ helped me.","which","who","where","whose","1","Who thay thế cho người làm chủ ngữ."},
            {"She is interested in ___ abroad.","study","studied","studying","to study","2","Giới từ in theo sau bởi V-ing."},
            {"By next June, I ___ here for five years.","work","will have worked","worked","am working","1","Tương lai hoàn thành diễn tả việc hoàn tất trước mốc tương lai."},
            {"Hardly ___ when the phone rang.","I had sat down","had I sat down","I sat down","did I sit down","1","Hardly đầu câu yêu cầu đảo ngữ với had."},
            {"The more you practise, ___ you become.","the confident","more confident","the more confident","most confident","2","So sánh kép: The + comparative, the + comparative."},
            {"He denied ___ the confidential file.","to take","taking","take","taken","1","Deny đi với V-ing."},
            {"The proposal, ___ was revised twice, was accepted.","that","what","which","who","2","Mệnh đề quan hệ không xác định dùng which, không dùng that."},
            {"I wish I ___ more attention in class.","pay","paid","will pay","have paid","1","Wish trái với hiện tại dùng quá khứ đơn."},
            {"No sooner ___ than it started raining.","we left","had we left","we had left","did we leave","1","No sooner đầu câu: đảo ngữ had + chủ ngữ + V3."},
            {"Despite ___ tired, she continued working.","be","being","was","to be","1","Despite + danh từ/V-ing."},
            {"The manager insisted that he ___ present.","is","be","was","being","1","Sau insist that trong cấu trúc giả định dùng động từ nguyên mẫu."},
            {"Not only ___ late, but he also forgot the documents.","he arrived","did he arrive","he did arrive","arrived he","1","Not only đầu câu cần đảo trợ động từ."},
            {"The results are consistent ___ previous research.","to","with","for","at","1","Collocation: consistent with."},
            {"Were the data more reliable, the conclusion ___ different.","is","will be","would be","has been","2","Đảo điều kiện loại 2: Were + chủ ngữ... would."},
            {"The issue needs ___ before a decision is made.","to investigate","investigating","investigated","investigate","1","Need + V-ing mang nghĩa bị động: cần được xem xét."},
            {"She speaks as though she ___ everything.","knows","knew","will know","has known","1","As though giả định trái thực tế hiện tại dùng quá khứ đơn."},
            {"Neither the manager nor the employees ___ available.","is","are","was","be","1","Neither...nor: động từ hòa hợp với chủ ngữ gần nhất."},
            {"The evidence is insufficient ___ the allegation.","prove","proving","to prove","proved","2","Insufficient + to-infinitive."},
            {"He would rather you ___ him beforehand.","inform","informed","will inform","informing","1","Would rather + chủ ngữ + quá khứ đơn khi nói mong muốn hiện tại."},
            {"Only after the meeting ___ the problem.","we understood","did we understand","we did understand","understood we","1","Only after đầu câu yêu cầu đảo ngữ."}
    };

    public static List<QuizQuestion> questions() {
        List<QuizQuestion> out = new ArrayList<>();
        String[] levels = {"A1","A2","B1","B2","C1"};
        String[][][] banks = {A1,A2,B1,B2,C1};
        for (int levelIndex = 0; levelIndex < levels.length; levelIndex++) {
            String level = levels[levelIndex];
            String[][] words = banks[levelIndex];
            for (int exam = 1; exam <= 10; exam++) {
                String examId = "FULL_" + level + "_" + String.format(java.util.Locale.US, "%02d", exam);
                for (int section = 0; section < 4; section++) {
                    String skill = new String[]{"LISTENING","SPEAKING","READING","WRITING"}[section];
                    for (int q = 0; q < 25; q++) {
                        int idx = (q + (exam - 1) * 2) % words.length;
                        String[] w = words[idx];
                        QuizQuestion item;
                        if (section == 3) {
                            String[] g = GRAMMAR[(q + levelIndex * 3 + exam - 1) % GRAMMAR.length];
                            item = new QuizQuestion("Viết", g[0], g[1], g[2], g[3], g[4], Integer.parseInt(g[5]), g[6]);
                        } else if (section == 0) {
                            String script = "Hello. Today's word is " + w[0].trim() + ". It means " + w[1] + ". " + w[2];
                            item = new QuizQuestion("Nghe", "Listen to the recording. What does '" + w[0].trim() + "' mean?", w[1], words[(idx+1)%words.length][1], words[(idx+2)%words.length][1], words[(idx+3)%words.length][1], 0, "The script explains that " + w[0].trim() + " means " + w[1] + ".");
                            item.setPassage(script);
                        } else if (section == 1) {
                            item = new QuizQuestion("Nói", "Choose the most natural response. A friend says: 'Could you explain the word " + w[0].trim() + "?'", "It means " + w[1] + ".", "I am at home yesterday.", "The weather is a table.", "I don't have any blue.", 0, "Give a clear explanation of the word in context.");
                        } else {
                            item = new QuizQuestion("Đọc", "Read the sentence: '" + w[2] + "' What is the meaning of '" + w[0].trim() + "'?", w[1], words[(idx+1)%words.length][1], words[(idx+2)%words.length][1], words[(idx+3)%words.length][1], 0, "In this context, " + w[0].trim() + " means " + w[1] + ".");
                            item.setPassage(w[2]);
                        }
                        item.setExamId(examId);
                        item.setExamOrder(section * 25 + q + 1);
                        item.setSkill(skill);
                        item.setLevel(level);
                        item.setQType("MCQ");
                        out.add(item);
                    }
                }
            }
        }
        return out;
    }
}
