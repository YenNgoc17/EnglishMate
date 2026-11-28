package com.example.englishmate.data;

import com.example.englishmate.data.entity.QuizQuestion;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.regex.Pattern;

/**
 * Bộ đề thi thử kiểu TOEIC / IELTS (50 đề).
 *  - TOEIC mini (36 câu: Nghe 16 + Đọc 20, 30 phút): A1 và A2 mỗi trình độ 10 đề, B1 và B2 mỗi trình độ 5 đề.
 *  - IELTS mini (30 câu trắc nghiệm + 1 bài viết, 40 phút): B1 và B2 mỗi trình độ 5 đề, C1 có 10 đề.
 * Mã đề: TOEIC_A1_01, IELTS_C1_10, ... (số đề luôn 2 chữ số).
 * Mỗi đề được rút ngẫu nhiên (cố định theo mã đề) từ ngân hàng câu hỏi của trình độ đó; các đề dùng
 * cặp bài đọc khác nhau. Số câu hỏi/thời gian thật của từng đề được app đọc từ DB để hiển thị.
 * Thứ tự câu và đáp án được trộn lại mỗi lần làm bài trong QuizActivity.
 * Muốn thêm đề: tăng số đề trong PLAN (cần ngân hàng đủ lớn) hoặc bổ sung câu vào ExamBankExtra.
 */
public final class ExamSeed {
    private ExamSeed() { }

    /** Kế hoạch đề: {loại đề, trình độ, số đề}. */
    private static final String[][] PLAN = {
            {"TOEIC", "A1", "10"}, {"TOEIC", "A2", "10"}, {"TOEIC", "B1", "5"}, {"TOEIC", "B2", "5"},
            {"IELTS", "B1", "5"}, {"IELTS", "B2", "5"}, {"IELTS", "C1", "10"}};

    /** Tổng số đề (tính từ PLAN). */
    public static final int EXAM_COUNT = countExams();

    // Số câu rút ra cho mỗi phần của một đề
    private static final int TOEIC_QA = 8, TOEIC_CONV = 8, TOEIC_P5 = 12;   // + 2 bài đọc x 4 câu = 36 câu
    private static final int IELTS_LISTEN = 10, IELTS_VOCAB = 8;            // + 2 bài đọc x 6 câu = 30 câu + 1 bài viết

    private static int countExams() {
        int n = 0;
        for (String[] p : PLAN) n += Integer.parseInt(p[2]);
        return n;
    }

    private static final Pattern SEP = Pattern.compile(" \\| ");

    // ======================= NGÂN HÀNG CÂU HỎI =======================
    // Quy ước mọi dòng: đáp án ĐÚNG viết đầu tiên, app tự trộn vị trí khi nạp đề.
    private static final String T_A2_QA =
            "What time does the meeting start? | At ten o'clock. | In the meeting room. | Yes, it does. | Two hours. | Hỏi giờ thì trả lời giờ.\n"
                    + "Where did you put my keys? | They're on the kitchen table. | Yes, I did. | At six o'clock. | Because I was late. | Hỏi nơi chốn: on the kitchen table.\n"
                    + "How much is this shirt? | It's twenty dollars. | Yes, it's blue. | In the store. | Every day. | Hỏi giá: twenty dollars.\n"
                    + "Would you like some coffee? | Yes, please. | On the second floor. | Last week. | Ten minutes. | Lời mời: Yes, please.\n"
                    + "Who is the new manager? | Mr. Brown, from the Tokyo office. | At the front desk. | It's a large office. | Yes, he is. | Who hỏi người.\n"
                    + "When is your flight? | On Friday morning. | To Singapore. | Yes, I like flying. | About three hours. | When hỏi thời gian.\n"
                    + "Why are you late today? | Because the bus broke down. | At eight thirty. | Yes, I'm late. | By bus. | Why hỏi lý do: Because...\n"
                    + "How do you go to work? | I go by train. | At nine o'clock. | Because I like it. | It's very far. | How do you go hỏi phương tiện.\n"
                    + "Is the library open on Sundays? | No, it's closed at weekends. | Two books, please. | It's next to the park. | I read a lot. | Câu hỏi Yes/No về giờ mở cửa.\n"
                    + "Can you help me with this box? | Sure, where should I put it? | It's very cheap. | At the bus station. | Yes, I was there. | Nhờ giúp đỡ: Sure.\n"
                    + "Which bus goes to the airport? | Number twelve does. | At the airport. | Yes, every day. | It's too expensive. | Which hỏi lựa chọn: số xe.\n"
                    + "How long is the lesson? | About forty-five minutes. | In Room Five. | Every Tuesday. | The teacher is kind. | How long hỏi khoảng thời gian.";
    private static final String T_A2_CONV =
            "Man: Hello, I'd like to book a table for two tonight. ~ Woman: Certainly. What time would you like? ~ Man: Around seven, please. | What does the man want to do? | Reserve a table | Order food to go | Pay the bill | Ask for the menu | Anh ấy muốn đặt bàn (book a table).\n"
                    + "Woman: Excuse me, is this seat taken? ~ Man: No, please sit down. I'm just waiting for my friend. | What is the man doing? | Waiting for a friend | Leaving the room | Reading a menu | Looking for a seat | Anh ấy đang chờ bạn.\n"
                    + "Man: The printer isn't working again. ~ Woman: Let me call the technician. He can fix it this afternoon. | Who will fix the printer? | A technician | The man | The woman | A teacher | Kỹ thuật viên sẽ sửa.\n"
                    + "Woman: Are you going to the party on Saturday? ~ Man: I'd love to, but I have to work until six. | What will the man do on Saturday until six? | Work | Go shopping | Cook dinner | Meet friends | Anh ấy phải làm việc đến 6 giờ.\n"
                    + "Woman: How was your holiday in Da Nang? ~ Man: Wonderful! The weather was sunny and the beach was clean. | What does the man say about the weather? | It was sunny | It was rainy | It was cold | It was windy | Sunny = nắng.\n"
                    + "Man: I'd like a ticket to Hue, please. ~ Woman: One way or return? ~ Man: Return. I'll come back on Sunday. | What kind of ticket does the man want? | A return ticket | A one-way ticket | A student ticket | A free ticket | Anh chọn vé khứ hồi (return).\n"
                    + "Woman: Your phone is ringing. ~ Man: Oh, thanks. It's my boss. I'll take it outside. | Who is calling the man? | His boss | His wife | His teacher | A friend | It's my boss.\n"
                    + "Man: Where is the post office? ~ Woman: It's across from the supermarket, next to the bank. | Where is the post office? | Next to the bank | Behind the hotel | Inside the supermarket | Near the school | Next to the bank.\n"
                    + "Woman: Why don't you wear a jacket? It's cold outside. ~ Man: Good idea. I'll get one from my room. | What will the man do? | Get a jacket | Stay at home | Turn on the heater | Buy a coat | Anh sẽ lấy áo khoác.\n"
                    + "Man: Can I pay by credit card? ~ Woman: I'm sorry, we only accept cash. | What does the woman say? | Only cash is accepted | Credit cards are welcome | The shop is closed | Prices are high | Chỉ nhận tiền mặt.\n"
                    + "Woman: What do you do on weekends? ~ Man: I usually play football with my brother and then we have lunch at my grandmother's house. | What does the man do after football? | Has lunch at his grandmother's | Goes home to sleep | Studies English | Watches TV | Sau bóng đá, ăn trưa ở nhà bà.\n"
                    + "Man: Is the hotel far from the beach? ~ Woman: Not at all. You can walk there in five minutes. | How can the man get to the beach? | On foot | By taxi | By bus | By bicycle | Walk = đi bộ.";
    private static final String T_A2_P5 =
            "She ___ to school by bike every day. | goes | go | going | gone | Chủ ngữ ngôi thứ ba số ít: goes.\n"
                    + "We ___ dinner when the phone rang. | were having | have | had | are having | Hành động đang diễn ra thì bị cắt ngang: quá khứ tiếp diễn.\n"
                    + "My brother is taller ___ me. | than | that | then | as | So sánh hơn dùng than.\n"
                    + "There isn't ___ milk in the fridge. | any | some | many | a | Câu phủ định + danh từ không đếm được: any.\n"
                    + "I'm interested ___ learning Japanese. | in | on | at | of | interested in.\n"
                    + "Please ___ the door; it's cold. | close | closes | closing | to close | Câu mệnh lệnh dùng động từ nguyên mẫu.\n"
                    + "He has lived here ___ 2015. | since | for | during | from | since + mốc thời gian.\n"
                    + "This is the ___ book I have ever read. | best | good | better | most good | the best: so sánh nhất.\n"
                    + "They ___ football yesterday afternoon. | played | play | plays | playing | Yesterday: quá khứ đơn.\n"
                    + "How ___ students are there in your class? | many | much | long | often | Students đếm được: how many.\n"
                    + "Yesterday I ___ my homework before dinner. | finished | finish | finishing | finishes | Yesterday: quá khứ đơn.\n"
                    + "Could you tell me where ___ the nearest bank? | is | are | be | does | Câu hỏi gián tiếp: where + is (không đảo).\n"
                    + "She is afraid ___ dogs. | of | from | to | for | afraid of.\n"
                    + "We should leave now, ___ we'll miss the bus. | or | but | so | because | or = nếu không thì.\n"
                    + "The shop ___ at 9 a.m. and closes at 9 p.m. | opens | open | opening | is open | Thói quen/lịch cố định: hiện tại đơn, he/she/it + s.\n"
                    + "Would you like ___ tea? | some | a | an | many | Lời mời dùng some.";
    private static final String T_A2_PASS =
            "Sunrise Language Center - New evening classes! English for beginners starts on 5 March. Classes are on Monday and Wednesday from 6:30 to 8:00 p.m. The price is 1,200,000 VND for two months. Students who register before 20 February get a 10% discount. To register, visit our office at 25 Le Loi Street or call 028 1234 5678. The office is open from 8 a.m. to 5 p.m., Monday to Saturday.\n"
                    + "When does the beginners' class start? | On 5 March | On 20 February | On 1 April | Every Monday | The class starts on 5 March.\n"
                    + "How long is each class? | 90 minutes | 60 minutes | 2 hours | 30 minutes | 6:30 đến 8:00 = 90 phút.\n"
                    + "How can students get a discount? | Register before 20 February | Pay in cash | Bring a friend | Take two classes | Register before 20 February = giảm 10%.\n"
                    + "When is the office closed? | On Sundays | On Mondays | On Saturdays | On Wednesdays | Văn phòng mở thứ Hai đến thứ Bảy.\n"
                    + "@@\n"
                    + "Hi Tom, Thanks for your email. I'm happy you're coming to visit me in Da Lat next month. The weather here is cool, so bring a warm jacket. I live in a small house near the market. You can take a bus from the airport to the city center, and I'll meet you at the bus station. On Saturday we can visit the flower garden and have dinner at my favorite restaurant. Best wishes, Mai\n"
                    + "Why does Mai suggest bringing a jacket? | The weather is cool | It will rain | The house has no heater | They will go swimming | The weather here is cool.\n"
                    + "Where will Mai meet Tom? | At the bus station | At the airport | At the market | At her house | I'll meet you at the bus station.\n"
                    + "What will they do on Saturday? | Visit a flower garden and have dinner | Go shopping at the market | Take a bus to the airport | Stay home | Flower garden và dinner.\n"
                    + "Where does Mai live? | Near the market | In a big hotel | Next to the airport | In the city center | A small house near the market.\n"
                    + "@@\n"
                    + "WANTED: part-time waiter. Blue Bay Restaurant needs a friendly waiter to work on weekends. No experience is necessary because we will train you. Work hours are from 5 p.m. to 10 p.m. on Saturday and Sunday. The pay is 35,000 VND per hour. Students are welcome. Please send your name and phone number to jobs@bluebay.example.\n"
                    + "What job is advertised? | A part-time waiter | A cook | A cleaner | A manager | Wanted: part-time waiter.\n"
                    + "Which is true about the job? | No experience is needed | Experience is required | It is only on weekdays | The pay is per month | No experience is necessary.\n"
                    + "How many hours does the person work each day? | Five | Three | Seven | Ten | 5 p.m. đến 10 p.m. = 5 giờ.\n"
                    + "How should people apply? | Send their name and phone number by email | Visit the restaurant at night | Call the manager | Fill in an online form | Gửi tên và số điện thoại qua email.\n"
                    + "@@\n"
                    + "Lan's weekend: On Saturday morning, Lan usually cleans her room and helps her mother cook lunch. In the afternoon, she meets her friends at the cafe near her school. They drink tea and talk about music. On Sunday, Lan's family goes to the countryside to visit her grandparents. They have a big dinner together, and Lan's grandfather tells funny stories. She always feels happy after the weekend.\n"
                    + "What does Lan do on Saturday morning? | Cleans her room and helps cook lunch | Visits her grandparents | Meets friends at a cafe | Goes to school | Sáng thứ Bảy: dọn phòng và giúp mẹ nấu ăn.\n"
                    + "Where does Lan meet her friends? | At a cafe near her school | At school | At home | In the countryside | At the cafe near her school.\n"
                    + "What does Lan's family do on Sunday? | Visit her grandparents in the countryside | Go shopping | Stay at home | Watch a film | Về quê thăm ông bà.\n"
                    + "How does Lan feel after the weekend? | Happy | Tired | Bored | Worried | She always feels happy.";
    private static final String T_B1_QA =
            "Could you send me the sales report by Friday? | Sure, I'll email it on Thursday. | It was a great sale. | At the sales department. | He is in a meeting. | Đồng ý yêu cầu: Sure, I'll email it.\n"
                    + "Why was the conference postponed? | Because the speaker is ill. | In the main hall. | I'll attend it. | Yes, it was good. | Why hỏi lý do.\n"
                    + "Who's in charge of the new project? | Ms. Garcia is. | It's due next month. | On the second floor. | Yes, it's new. | Who hỏi người phụ trách.\n"
                    + "Do you mind if I open the window? | Not at all, go ahead. | Yes, it is a window. | I opened a bank account. | Two or three days. | Do you mind...? trả lời Not at all = đồng ý.\n"
                    + "How often does the shuttle bus run? | Every fifteen minutes. | To the airport. | About five dollars. | It's very comfortable. | How often hỏi tần suất.\n"
                    + "Haven't you finished the budget yet? | Almost, I just need one more hour. | At the finance office. | Three or four copies. | The bank is closed. | Trả lời trực tiếp: Almost.\n"
                    + "Where can I find the staff cafeteria? | It's at the end of this corridor. | Around noon. | A chicken sandwich. | Yes, I'm on staff. | Where hỏi vị trí.\n"
                    + "Would you rather take the train or drive? | I'd prefer to drive. | Yes, I would. | The train is red. | At the station. | Câu hỏi lựa chọn: nêu sự lựa chọn.\n"
                    + "What's the problem with your laptop? | The screen keeps freezing. | It's on sale. | Yes, it's mine. | I bought it online. | Hỏi vấn đề: màn hình bị đơ.\n"
                    + "When will the new menu be available? | Starting next week. | It has pasta. | In the kitchen. | Mr. Lee ordered it. | When hỏi thời điểm.\n"
                    + "I'd like to change my seat, please. | Let me check if there's another one. | It's a nice chair. | At seven o'clock. | You're welcome. | Phản hồi yêu cầu đổi chỗ.\n"
                    + "Which department is Ms. Kim in? | She works in accounting. | Yes, she's in. | Since last year. | Next to the elevator. | Which department: tên phòng ban.";
    private static final String T_B1_CONV =
            "Woman: Did you see the email about the office move? ~ Man: Yes. We're moving to the new building on the first of June. ~ Woman: That's sooner than I expected. | What are the speakers discussing? | An office relocation | A holiday schedule | A new product | A job interview | Office move = chuyển văn phòng.\n"
                    + "Man: I'm calling about the apartment advertised online. ~ Woman: It's still available. Would you like to see it this weekend? ~ Man: Saturday morning would suit me best. | When does the man want to visit the apartment? | Saturday morning | Friday evening | Sunday afternoon | Monday morning | Saturday morning would suit me best.\n"
                    + "Woman: The client cancelled tomorrow's presentation. ~ Man: Again? That's the second time this month. ~ Woman: I'll ask her to reschedule for next week. | What will the woman do? | Ask the client to set a new date | Cancel the project | Give the presentation alone | Contact another client | Cô ấy sẽ nhờ khách hàng dời lịch.\n"
                    + "Man: Our flight leaves in two hours but the check-in line is huge. ~ Woman: Let's use the self-service machines instead. They're much faster. | What does the woman suggest? | Using self-service machines | Taking a later flight | Waiting in line | Going to another airport | Cô gợi ý dùng máy tự phục vụ.\n"
                    + "Woman: I'm having trouble logging in to my account. ~ Man: Have you tried resetting your password? ~ Woman: Not yet. Where do I do that? | What does the man suggest? | Resetting her password | Opening a new account | Calling a manager | Using another computer | Resetting password = đặt lại mật khẩu.\n"
                    + "Man: The training session was very useful. ~ Woman: I agree, especially the part about time management. ~ Man: I'm going to try those tips starting tomorrow. | What part did the woman find especially useful? | Time management | Team building | Public speaking | Customer service | Especially the part about time management.\n"
                    + "Woman: Would you like to join us for lunch? ~ Man: I'd love to, but I have to finish this report before one o'clock. ~ Woman: No problem. Maybe tomorrow, then. | Why can't the man have lunch with the woman today? | He must complete a report | He is on a diet | He has a meeting | He is going home | Phải hoàn thành báo cáo trước 1 giờ.\n"
                    + "Man: Excuse me, my order hasn't arrived yet. It's been forty minutes. ~ Woman: I'm very sorry, sir. I'll check with the kitchen right away and bring you a free drink. | What does the woman offer to do? | Give the man a free drink | Cancel the order | Change the table | Call the manager | Bring you a free drink.\n"
                    + "Woman: How's the new marketing campaign going? ~ Man: Better than expected. Sales have gone up by fifteen percent since we launched it. | What does the man say about the campaign? | Sales have increased | It was cancelled | It costs too much | It hasn't started | Doanh số tăng 15%.\n"
                    + "Man: I heard you're moving to the Paris branch. ~ Woman: Yes, in September. I'm excited, but I'll miss my colleagues here. | What will the woman miss? | Her colleagues | Her apartment | Her salary | Her hometown | I'll miss my colleagues.\n"
                    + "Woman: Is the projector in Room 3 working? ~ Man: It was broken this morning, but maintenance fixed it at noon. | What happened to the projector? | It was repaired | It was stolen | It was sold | It was moved | Maintenance fixed it.\n"
                    + "Man: Could you recommend a good place for a team dinner? ~ Woman: Try the Italian restaurant on Pine Street. They have a private room for groups. | What feature of the restaurant does the woman mention? | A private room | Low prices | Live music | A garden | A private room for groups.";
    private static final String T_B1_P5 =
            "The manager asked all employees ___ the form by Friday. | to complete | complete | completing | completed | ask somebody to do something.\n"
                    + "If I ___ more time, I would learn another language. | had | have | will have | having | Điều kiện loại 2: If + quá khứ đơn.\n"
                    + "The new policy will be ___ next month. | introduced | introduce | introducing | introduction | Bị động tương lai: will be + V3.\n"
                    + "She is responsible ___ training new staff. | for | to | with | at | responsible for.\n"
                    + "We couldn't go out ___ the heavy rain. | due to | because | although | but | due to + danh từ.\n"
                    + "This printer is ___ than the old one. | more efficient | most efficient | efficient | efficiently | So sánh hơn của tính từ dài.\n"
                    + "By the time we arrived, the meeting ___. | had already started | already started | has already started | was already start | By the time + quá khứ: quá khứ hoàn thành.\n"
                    + "He suggested ___ a taxi to the airport. | taking | to take | take | took | suggest + V-ing.\n"
                    + "Neither the manager ___ the assistants were told about the change. | nor | or | and | but | neither ... nor.\n"
                    + "The report, ___ was written by Ms. Lee, is very detailed. | which | who | what | whose | Đại từ quan hệ chỉ vật: which.\n"
                    + "I look forward ___ you at the conference. | to seeing | to see | seeing | see | look forward to + V-ing.\n"
                    + "Please remember ___ the lights before you leave. | to turn off | turning off | turn off | turned off | remember to do: nhớ phải làm.\n"
                    + "The company has grown ___ over the past five years. | rapidly | rapid | rapidness | more rapid | Trạng từ bổ nghĩa động từ.\n"
                    + "You ___ wear a uniform; it's optional. | don't have to | mustn't | shouldn't | can't | Không bắt buộc: don't have to.\n"
                    + "We are pleased to ___ you that your application was successful. | inform | speak | say | explain | inform somebody that.\n"
                    + "Mr. Park has worked here ___ ten years. | for | since | during | ago | for + khoảng thời gian.";
    private static final String T_B1_PASS =
            "To: All staff. From: Human Resources. Subject: New flexible working hours. Starting 1 September, employees may choose to start work between 7:30 and 9:30 a.m., as long as they complete eight hours a day. Everyone must be in the office during the core hours of 10:00 a.m. to 3:00 p.m. Staff who want to use flexible hours need to fill in a request form and give it to their supervisor by 15 August. The company hopes the change will help employees avoid rush-hour traffic and improve their work-life balance.\n"
                    + "What is the purpose of the memo? | To announce a change in working hours | To ask for volunteers | To explain a new salary system | To announce a holiday | Thông báo giờ làm việc linh hoạt.\n"
                    + "What time must staff be in the office? | 10:00 a.m. to 3:00 p.m. | 7:30 to 9:30 a.m. | 9:30 a.m. to 5:00 p.m. | All day | Core hours 10:00 - 3:00.\n"
                    + "What should employees do by 15 August? | Submit a request form | Start work at 7:30 | Attend a meeting | Sign a new contract | Nộp đơn đăng ký cho cấp trên.\n"
                    + "What is one expected benefit of the new system? | Avoiding rush-hour traffic | Higher pay | Fewer working days | Longer holidays | Tránh giờ cao điểm.\n"
                    + "@@\n"
                    + "Dear Mr. Nguyen, Thank you for contacting us about the damaged coffee machine you received on 3 October. We are sorry for the inconvenience. We would like to offer you two options: a free replacement, which will be delivered within five working days, or a full refund to your credit card. Please reply to this email with your choice and a photo of the damage. If we don't hear from you by 20 October, we will send a replacement automatically. Sincerely, Linda Carter, Customer Care Team\n"
                    + "Why is Ms. Carter writing? | To respond to a complaint | To advertise a product | To confirm an order | To ask for a job | Phản hồi khiếu nại về máy hỏng.\n"
                    + "What are Mr. Nguyen's options? | A replacement or a refund | A discount or a gift | A repair or a replacement | A refund or a coupon | Free replacement hoặc full refund.\n"
                    + "What does Mr. Nguyen need to send? | A photo of the damage | His credit card number | The receipt | The old machine | Gửi ảnh chụp chỗ hỏng.\n"
                    + "What will happen if he doesn't reply by 20 October? | A replacement will be sent | His order will be cancelled | He will get a refund | He will receive a call | Sẽ tự động gửi hàng thay thế.\n"
                    + "@@\n"
                    + "A growing number of cities are introducing bike-sharing schemes. Users can unlock a bicycle with a smartphone app and leave it at any official parking point. Supporters say the schemes reduce traffic and pollution, and they are cheaper than owning a car. However, some residents complain that bikes are sometimes left on pavements, blocking pedestrians. To solve this problem, several cities now fine users who park in the wrong places. Experts expect the number of bike-sharing users to double in the next three years.\n"
                    + "How do people unlock the bicycles? | With a smartphone app | With a key | With a coin | With a membership card | Unlock a bicycle with a smartphone app.\n"
                    + "What do some residents complain about? | Bikes blocking pavements | High prices | Slow service | Noisy bikes | Bikes left on pavements.\n"
                    + "What are several cities doing about the problem? | Fining wrongly parked users | Banning bikes | Raising prices | Closing parking points | Phạt người đỗ sai chỗ.\n"
                    + "What do experts predict? | Users will double in three years | The schemes will end soon | Cars will disappear | Prices will fall | Double in the next three years.\n"
                    + "@@\n"
                    + "Harbor City Museum - Summer Opening Hours. Tuesday to Friday: 9:00 a.m. to 5:00 p.m. Saturday and Sunday: 10:00 a.m. to 8:00 p.m. (late opening until 10:00 p.m. on the first Saturday of the month). Closed on Mondays. Admission: adults 80,000 VND; students 40,000 VND; children under 6 free. Guided tours are available in English and French at 11:00 a.m. and 2:00 p.m. for an extra fee of 30,000 VND. Visitors may not use flash photography in the galleries.\n"
                    + "When is the museum open latest? | On the first Saturday of each month | Every Friday | Every Sunday | On Tuesdays | Late opening đến 10 p.m. thứ Bảy đầu tháng.\n"
                    + "How much is a student ticket? | 40,000 VND | 30,000 VND | 80,000 VND | Free | Students 40,000 VND.\n"
                    + "Which is NOT allowed in the galleries? | Using flash photography | Bringing students | Joining a tour | Visiting on Sunday | Không được dùng đèn flash.\n"
                    + "What is true about the guided tours? | They are offered twice a day for an extra fee | They are free | They are in three languages | They are only at weekends | 11:00 và 2:00, phụ phí 30,000.";
    private static final String T_B2_QA =
            "Wouldn't it be more cost-effective to outsource the printing? | Yes, we'd save nearly a third. | I printed it yesterday. | The effect was dramatic. | It's on the second shelf. | Đồng ý và nêu lý do tiết kiệm.\n"
                    + "Who was responsible for the delay in shipment? | The supplier, apparently. | By express mail. | Yes, we shipped it. | Three days at most. | Who hỏi người chịu trách nhiệm.\n"
                    + "I thought the seminar was supposed to be held in the main auditorium. | It's been moved to Room 204. | No, I didn't hear him. | The audience was large. | Yes, at the seminary. | Thông tin thay đổi địa điểm.\n"
                    + "Could you walk me through the new expense procedure? | Of course, it's fairly straightforward. | I walk to work every day. | The expenses are high this year. | Through the front door. | Nhờ hướng dẫn: Of course.\n"
                    + "How come the quarterly figures haven't been released yet? | The auditors are still reviewing them. | In the third quarter. | I figure it's fine. | They're very high. | How come = tại sao: nêu lý do.\n"
                    + "Shall we postpone the launch until the prototype is approved? | That seems like the safest option. | The prototype is on the roof. | I approve of her. | At the launch party. | Đồng ý với đề xuất.\n"
                    + "Has the candidate's reference been checked? | I'm waiting for her former employer to call back. | Yes, I'd like a reference book. | The checkout is over there. | Candidates are listed alphabetically. | Trả lời gián tiếp: đang chờ gọi lại.\n"
                    + "Why don't we ask the vendor for a discount on bulk orders? | Good idea, we order in large quantities anyway. | The vendor is across town. | Yes, the order was late. | It is not discounted. | Why don't we...? = lời đề nghị.\n"
                    + "The air conditioning in the conference room is too cold. | I'll ask maintenance to adjust it. | Yes, the conference was cold. | It is on the second floor. | Conditions are fine. | Phản hồi phàn nàn: hứa xử lý.\n"
                    + "Do you know if the new hires have received their security badges? | HR said they'd be issued on Monday. | Yes, they were hired in March. | The badges are red. | There are two hundred. | Trả lời thông tin về thời điểm cấp.\n"
                    + "I can't seem to find the latest version of the contract. | Check the shared folder under Legal. | Yes, the lawyer is late. | It was a very long contract. | Not until next fall. | Gợi ý nơi tìm tài liệu.\n"
                    + "Is it necessary to book the venue this far in advance? | Yes, it fills up quickly in spring. | The advance is paid. | I'm not very adventurous. | Seven o'clock would be fine. | Trả lời Yes + lý do.";
    private static final String T_B2_CONV =
            "Man: Our quarterly sales fell short of the target by eight percent. ~ Woman: Mainly because the supplier couldn't deliver on time. ~ Man: Then we need to renegotiate the contract before the next quarter. | What does the man want to do? | Renegotiate the supplier contract | Hire more salespeople | Lower the target | Change the product | Renegotiate the contract.\n"
                    + "Woman: I've reviewed your proposal, and the content is impressive. However, the budget seems unrealistic. ~ Man: I based the figures on last year's costs. ~ Woman: Prices have risen since then. Could you revise them? | What does the woman ask the man to do? | Update the cost estimates | Shorten the proposal | Present it again | Find a new supplier | Revise the figures = chỉnh lại số liệu.\n"
                    + "Man: Are you attending the sustainability workshop next week? ~ Woman: I'd like to, but it clashes with the client visit. ~ Man: They're recording the sessions, so you can watch them later. | What does the man say about the workshop? | It will be recorded | It has been cancelled | It is fully booked | It is free of charge | They're recording the sessions.\n"
                    + "Woman: The software update is scheduled for tonight, which means the system will be offline from ten until midnight. ~ Man: Should we notify the customers? ~ Woman: Yes, I'll send an announcement this afternoon. | What will the woman do this afternoon? | Send an announcement | Update the software | Call the customers | Shut down the system | Gửi thông báo vào chiều nay.\n"
                    + "Man: I noticed that the invoice includes a charge for express delivery, but we chose standard shipping. ~ Woman: I'm sorry about that. It must be a mistake. I'll issue a corrected invoice immediately. | What is the problem? | A wrong charge on an invoice | A late delivery | A damaged package | A missing order | Hóa đơn tính phí giao nhanh sai.\n"
                    + "Woman: Our new intern seems to be picking things up quickly. ~ Man: She is. I'm thinking of recommending her for a permanent position when her contract ends. ~ Woman: I'd support that. | What does the man plan to do? | Recommend the intern for a permanent job | Extend the internship | End the contract | Transfer the intern | Recommend her for a permanent position.\n"
                    + "Man: The keynote speaker has just cancelled because of a family emergency. ~ Woman: That's unfortunate. Do we have a backup? ~ Man: I'll ask Dr. Evans. She's presented on the same topic before. | What does the man intend to do? | Contact a replacement speaker | Cancel the event | Delay the event | Give the speech himself | Anh sẽ nhờ Dr. Evans thay thế.\n"
                    + "Woman: I'd like to return this jacket. It doesn't fit. ~ Man: Do you have the receipt? ~ Woman: I left it at home, but I paid by credit card. ~ Man: In that case, I can look up the transaction. | How can the man verify the purchase? | By checking the credit card transaction | By calling the manufacturer | By asking a manager | By reading the label | Look up the transaction.\n"
                    + "Man: Why has the parking lot been closed? ~ Woman: They're resurfacing it this week. Employees are advised to use the garage across the street, and the company will cover the cost. | What will the company do? | Pay for alternative parking | Provide free shuttle buses | Build a new lot | Give employees days off | The company will cover the cost.\n"
                    + "Woman: Have you seen the draft of the annual report? ~ Man: Yes, but the financial section needs more detail, especially regarding overseas expenses. ~ Woman: I'll have the accounting team expand it by Thursday. | What does the man say about the draft? | One section needs more detail | It is too long | It contains spelling errors | It is ready for printing | Phần tài chính cần chi tiết hơn.\n"
                    + "Man: I'm concerned about the tight deadline for the Anderson account. ~ Woman: We could ask the design team to start before the contract is finalized. ~ Man: That's risky, but it might be our only option. | What does the woman propose? | Starting design work early | Asking for an extension | Dropping the account | Reducing the staff | Bắt đầu thiết kế trước khi ký hợp đồng.\n"
                    + "Woman: This cafe is so crowded. Should we find somewhere quieter for the interview? ~ Man: There's a meeting room on the fifth floor that's available until three. | What does the man suggest? | Using a meeting room | Postponing the interview | Moving to a restaurant | Doing the interview online | Meeting room on the fifth floor.";
    private static final String T_B2_P5 =
            "The board has decided to ___ the merger until further notice. | postpone | prevent | resume | accomplish | postpone = hoãn lại.\n"
                    + "___ the heavy traffic, the delegates arrived on time. | Despite | Although | However | Because | Despite + cụm danh từ.\n"
                    + "Had we known about the delay, we ___ another airline. | would have chosen | will choose | would choose | had chosen | Điều kiện loại 3 đảo ngữ.\n"
                    + "The proposal was rejected ___ it failed to meet the criteria. | because | so | despite | unless | Chỉ lý do: because.\n"
                    + "Employees are expected to ___ with safety regulations at all times. | comply | adjust | accept | submit | comply with = tuân thủ.\n"
                    + "The CEO, ___ speech inspired the audience, will retire next year. | whose | who | which | whom | Sở hữu: whose speech.\n"
                    + "We would appreciate it if you ___ us your response by Friday. | could send | send | will send | sending | would appreciate it if + could/can.\n"
                    + "The new software is considerably ___ than the previous version. | more user-friendly | most user-friendly | as user-friendly | very user-friendly | So sánh hơn.\n"
                    + "Not only ___ the deadline, but they also exceeded expectations. | did they meet | they met | they did meet | met they | Đảo ngữ với Not only.\n"
                    + "The company is looking for a candidate ___ is fluent in at least two languages. | who | whom | whose | which | Chủ ngữ chỉ người: who.\n"
                    + "Sales ___ sharply since the product was relaunched. | have risen | rose | are rising | would rise | Since + quá khứ: hiện tại hoàn thành.\n"
                    + "Please submit your expense report ___ the end of the month. | by | until | during | since | by = chậm nhất vào.\n"
                    + "The contract is ___ to approval by the legal department. | subject | related | prior | due | be subject to = phụ thuộc vào.\n"
                    + "He apologized for ___ the meeting without notice. | missing | to miss | miss | being missed | apologize for + V-ing.\n"
                    + "The results were ___ better than we had anticipated. | far | very | so | quite | far + so sánh hơn.\n"
                    + "All applicants must provide proof of ___. | identity | identify | identical | identically | Sau of cần danh từ.";
    private static final String T_B2_PASS =
            "Fresh Start Foods, a regional supplier of organic produce, announced yesterday that it will open three new distribution centers by the end of next year. The expansion, which is expected to create about 200 jobs, follows a 25 percent rise in demand for locally grown vegetables. CEO Marta Ruiz said the company would prioritize hiring from nearby communities. However, she warned that rising fuel costs could slow the project if prices continue to climb. The company will fund the expansion partly through a bank loan and partly through its own profits.\n"
                    + "What is the main topic of the article? | A company's expansion plan | A new product line | A merger of two firms | A change of CEO | Kế hoạch mở rộng của công ty.\n"
                    + "What has led to the expansion? | Increased demand for local vegetables | Government support | A fall in fuel prices | A new competitor | A 25 percent rise in demand.\n"
                    + "What could slow down the project? | Higher fuel costs | A lack of workers | Unfavorable weather | Bank restrictions | Rising fuel costs.\n"
                    + "How will the company finance the expansion? | Partly by a bank loan and partly by profits | Only by selling shares | By a government grant | By raising prices | Bank loan + own profits.\n"
                    + "@@\n"
                    + "Dear Ms. Alvarez, I am writing to confirm your appointment as Marketing Coordinator, effective 4 March. Your starting salary will be $52,000 per year, with a performance review after six months. You will report to Mr. Tran, Director of Marketing. Please bring two forms of identification and your signed contract to the orientation session on your first day, which begins at 9:00 a.m. in the main lobby. Should you have any questions before then, do not hesitate to contact me. We look forward to welcoming you to the team. Sincerely, Paula Reed, Human Resources\n"
                    + "What is the purpose of the letter? | To confirm a job offer | To invite her to an interview | To announce a promotion | To request a reference | Xác nhận bổ nhiệm.\n"
                    + "Who will Ms. Alvarez report to? | Mr. Tran | Ms. Reed | The HR manager | A coordinator | You will report to Mr. Tran.\n"
                    + "What must she bring on the first day? | Two forms of ID and a signed contract | A letter of reference | Her diploma | A portfolio | Two forms of identification + signed contract.\n"
                    + "When will her performance be reviewed? | After six months | After one year | After one month | At orientation | Performance review after six months.\n"
                    + "@@\n"
                    + "Many retailers are rethinking the role of physical stores. Although online sales continue to grow, a recent survey found that 60 percent of customers still prefer to see products in person before buying expensive items such as furniture or electronics. As a result, some companies are redesigning their stores as showrooms, where customers can try products and then order them online for home delivery. Analysts say this approach reduces the need for large stockrooms and lowers rental costs, but it requires well-trained staff who can offer detailed advice.\n"
                    + "What did the survey find? | Most customers like to see expensive items first | Online shopping is declining | Customers prefer cheap items | Stores are too crowded | 60% muốn xem hàng đắt tiền trực tiếp.\n"
                    + "How are some companies redesigning their stores? | As showrooms | As warehouses | As cafes | As offices | Redesigning stores as showrooms.\n"
                    + "What is one advantage of the new approach? | Lower rental costs | Higher prices | Faster delivery | Fewer customers | Lowers rental costs.\n"
                    + "What does the new approach require? | Well-trained staff | Larger stores | More stockrooms | Cheaper products | Requires well-trained staff.\n"
                    + "@@\n"
                    + "Notice to residents of Lakeside Towers: The building's elevators will undergo maintenance on Saturday, 14 June, from 8:00 a.m. to 4:00 p.m. During this time, only one elevator will be operating for emergency use. Residents with mobility difficulties may request assistance from the security desk in advance by calling extension 100. Please avoid moving furniture on that day. We apologize for any inconvenience and thank you for your cooperation. The management is also planning to install a new security system next month; details will follow.\n"
                    + "Why is the notice being sent? | To inform residents of elevator maintenance | To announce a new noise rule | To request payment | To invite residents to a party | Thông báo bảo trì thang máy.\n"
                    + "What can residents with mobility difficulties do? | Ask the security desk for help in advance | Use the stairs | Wait until 4 p.m. | Call the elevator company | Request assistance from the security desk.\n"
                    + "What are residents asked to avoid on 14 June? | Moving furniture | Using water | Parking | Receiving visitors | Avoid moving furniture.\n"
                    + "What will happen next month? | A new security system will be installed | Rent will rise | Elevators will be replaced | The lobby will be repainted | Install a new security system next month.";
    private static final String I_B1_LISTEN =
            "Receptionist: Good morning, City Gym. ~ Caller: Hi, I'd like to join. How much is a monthly membership? ~ Receptionist: It's forty-five pounds, but if you pay for six months in advance, it's two hundred and thirty. | How much is a six-month membership? | 230 pounds | 45 pounds | 270 pounds | 180 pounds | Trả trước 6 tháng là 230 bảng.\n"
                    + "Guide: Welcome to the castle tour. Please stay with the group and do not touch the exhibits. The tour takes about an hour, and the gift shop is at the exit. | Where is the gift shop? | At the exit | At the entrance | In the garden | Next to the cafe | The gift shop is at the exit.\n"
                    + "Student: Could I extend my library book? ~ Librarian: You can renew it online once, for another two weeks. After that, you need to bring it back. | How long can the student keep the book after renewing? | Two more weeks | One more month | Three days | One more week | Gia hạn thêm hai tuần.\n"
                    + "Man: Let's meet at the train station at half past eight. ~ Woman: That's too early for me. How about nine? ~ Man: OK, but the train leaves at nine fifteen, so we mustn't be late. | What time will they meet? | Nine o'clock | Half past eight | Nine fifteen | Ten o'clock | Họ chọn 9 giờ.\n"
                    + "Announcer: Due to engineering work, trains between Oxford and Reading will be replaced by buses this weekend. Passengers should allow an extra forty minutes for their journey. | What should passengers do? | Allow extra travel time | Buy new tickets | Travel on Monday | Go by car | Allow an extra forty minutes.\n"
                    + "Woman: I'm doing a survey about eating habits. Do you usually have breakfast? ~ Man: Not really. I just have a coffee because I'm always in a hurry in the morning. | Why doesn't the man eat breakfast? | He is always in a hurry | He doesn't like food | He is on a diet | He drinks coffee at work | Always in a hurry in the morning.\n"
                    + "Tutor: Your essay was well organized, but you need to check your spelling and add more examples. ~ Student: Should I rewrite the whole essay? ~ Tutor: No, just revise the second paragraph. | What must the student do? | Revise the second paragraph | Rewrite the whole essay | Change the topic | Submit it again today | Chỉ sửa đoạn thứ hai.\n"
                    + "Man: Have you decided where to go on holiday? ~ Woman: I'm thinking about Portugal. The weather's warm, and flights are cheaper in May than in July. | Why does the woman prefer May? | Flights are cheaper | It is less crowded | It is a school holiday | Hotels are free | Flights are cheaper in May.\n"
                    + "Presenter: Today's weather will be cloudy in the morning with a chance of rain by lunchtime. By evening, it will clear up, and temperatures will drop to five degrees. | What will the weather be like in the evening? | Clear | Rainy | Snowy | Windy | It will clear up.\n"
                    + "Woman: I'm looking for a flat near the university. ~ Agent: There's a two-bedroom one on Mill Road. It's five hundred pounds a month, bills included. ~ Woman: That sounds good. Can I see it today? | What is included in the rent? | Bills | Furniture | Internet only | Parking | Bills included.\n"
                    + "Man: I'd like to volunteer at the animal shelter. ~ Woman: Great. We need help on weekends, mainly walking the dogs and cleaning the cages. | When does the shelter need volunteers? | At weekends | On weekday mornings | Every evening | During holidays only | We need help on weekends.\n"
                    + "Speaker: Our company recycling program began in January. So far, we have reduced paper waste by thirty percent, and next year we aim to cut plastic use as well. | What does the company plan to do next year? | Reduce plastic use | Reduce paper use further | Stop recycling | Sell recycled paper | Cut plastic use.";
    private static final String I_B1_VOCAB =
            "The city council has ___ a new law to reduce plastic bags. | introduced | invented | discovered | inspected | introduce a law = ban hành luật.\n"
                    + "Heavy rain caused serious ___ to the crops. | damage | injury | wound | pain | Collocation: damage to crops.\n"
                    + "She was ___ to learn that she had won the prize. | delighted | delightful | delight | delighting | Tính từ chỉ cảm xúc: delighted.\n"
                    + "I'd rather ___ at home than go out in this weather. | stay | to stay | staying | stayed | would rather + V nguyên mẫu.\n"
                    + "He is the person ___ car was stolen last week. | whose | who | which | whom | Sở hữu: whose.\n"
                    + "The film was so ___ that I fell asleep. | boring | bored | bore | bores | Tính từ chỉ tính chất: boring.\n"
                    + "You'd better ___ a doctor if the pain continues. | see | to see | seeing | saw | had better + V nguyên mẫu.\n"
                    + "We have been waiting ___ more than an hour. | for | since | during | from | for + khoảng thời gian.\n"
                    + "If it ___ tomorrow, we will cancel the picnic. | rains | will rain | would rain | rain | Điều kiện loại 1.\n"
                    + "The ___ of living in big cities is higher than in small towns. | cost | price | fee | fare | the cost of living = chi phí sinh hoạt.\n"
                    + "She apologised ___ arriving late. | for | about | of | to | apologise for.\n"
                    + "Tourism is an important ___ of income for the region. | source | resource | cause | origin | source of income.";
    private static final String I_B1_PASS =
            "In recent years, more city residents have started growing their own food. Rooftops, balconies and unused corners of parks are now being turned into small gardens. One reason for this trend is that people want fresher, healthier food and are worried about the chemicals used in large-scale farming. Another reason is cost: although seeds and soil are not free, a single tomato plant can produce enough fruit to save a family several dollars each month. Urban gardens also bring neighbours together. In many cities, community gardens organise weekly workshops where beginners learn from experienced gardeners. However, gardening in the city is not always easy. Space is limited, and pollution can affect the quality of the soil. Some local governments therefore test the soil before allowing people to plant vegetables. Despite these difficulties, interest in urban gardening continues to grow.\n"
                    + "Urban gardens are only built in public parks. | F | Còn mái nhà và ban công.\n"
                    + "Some people grow food because they worry about chemicals used in farming. | T | Worried about the chemicals.\n"
                    + "Seeds and soil are free of charge. | F | Although seeds and soil are not free.\n"
                    + "What do community gardens offer? | Weekly workshops for beginners | Free vegetables | Cooking classes | Sales of seeds | Weekly workshops.\n"
                    + "What can affect the quality of city soil? | Pollution | Heavy rain | Too much sunshine | Insects | Pollution can affect the soil.\n"
                    + "Urban gardening is more popular among young people than older people. | N | Bài không đề cập độ tuổi.\n"
                    + "@@\n"
                    + "More and more people are using apps to learn a foreign language. These apps usually offer short lessons that learners can complete in ten or fifteen minutes, which makes them convenient for busy people. Many include games, points and rewards to keep users motivated. Research from a university in Spain found that learners who practiced daily for twenty minutes made faster progress than those who studied for two hours once a week. However, teachers warn that apps cannot replace conversation with real speakers. Learners who only use apps often understand written sentences well but find it hard to speak naturally. Therefore, many experts recommend combining an app with regular speaking practice, for example by joining a conversation club or finding an online language partner.\n"
                    + "Why are language apps convenient? | Lessons are short | They are free | They have no tests | They need no phone | Short lessons of ten or fifteen minutes.\n"
                    + "Games and points are used to motivate users. | T | Games, points and rewards.\n"
                    + "Learners who studied two hours once a week progressed fastest. | F | Học 20 phút mỗi ngày tiến bộ nhanh hơn.\n"
                    + "The research was carried out in Italy. | F | Research from Spain.\n"
                    + "What problem do teachers mention? | Apps do not help learners speak naturally | Apps are too expensive | Apps contain mistakes | Apps are too long | Hard to speak naturally.\n"
                    + "What do experts recommend? | Combining apps with speaking practice | Stopping using apps | Studying only grammar | Studying for two hours weekly | Combine an app with speaking practice.\n"
                    + "@@\n"
                    + "Before lighthouses became automatic, keepers lived at the lighthouse for months at a time. Their most important job was to make sure the light was always working, so they climbed the tower every evening to light the lamp and every morning to turn it off. During the day, they cleaned the lens, which had to be perfectly clear to send the light far across the sea. Keepers also recorded the weather and reported ships passing by. Life was lonely, and supplies arrived only by boat when the sea was calm. Today, most lighthouses are controlled by computers, and visitors can often tour the buildings. Some former keepers' houses have even been turned into guesthouses, where guests can experience the peaceful atmosphere of the coast.\n"
                    + "What was a keeper's most important job? | Making sure the light worked | Catching fish | Repairing ships | Guiding tourists | Making sure the light was always working.\n"
                    + "Keepers turned the lamp off every morning. | T | Turn it off every morning.\n"
                    + "Supplies were delivered by helicopter. | F | Supplies arrived by boat.\n"
                    + "Most keepers had large families living with them. | N | Không đề cập gia đình.\n"
                    + "How are most lighthouses controlled today? | By computers | By volunteers | By ship captains | By local police | Controlled by computers.\n"
                    + "Some keepers' houses now welcome guests. | T | Turned into guesthouses.\n"
                    + "@@\n"
                    + "Doctors recommend that teenagers sleep between eight and ten hours a night, but surveys show that many get far less. One reason is the use of phones and tablets late in the evening. The light from screens makes it harder for the brain to produce melatonin, the hormone that helps us feel sleepy. In addition, early school start times force many students to wake up while their bodies still want to sleep. Several schools in the United States have moved their start time by an hour, and they report better attendance and higher test scores. Experts also advise teenagers to avoid caffeine in the afternoon and to keep a regular bedtime, even at weekends.\n"
                    + "How much sleep do doctors recommend for teenagers? | Eight to ten hours | Five to six hours | Six to seven hours | Eleven to twelve hours | Between eight and ten hours.\n"
                    + "What does screen light affect? | The production of melatonin | The appetite | The eyesight permanently | The heartbeat | Harder to produce melatonin.\n"
                    + "Schools in the United States have all changed their start time. | F | Chỉ một số trường (several schools).\n"
                    + "Later start times have improved attendance in some schools. | T | Better attendance and higher test scores.\n"
                    + "Teenagers should drink coffee in the evening to stay awake. | F | Nên tránh caffeine buổi chiều.\n"
                    + "Teenagers in Asia sleep less than those in Europe. | N | Không so sánh châu lục.";
    private static final String I_B1_ESSAY =
            "Some people prefer to live in a big city, while others prefer a small town. Which do you prefer? Write 80-100 words giving reasons. | I prefer living in a big city. First, there are more job opportunities, so it is easier to build a career. Second, big cities have excellent public transport, shops and entertainment, which makes daily life convenient. On the other hand, cities can be noisy, crowded and expensive. However, I believe the advantages are greater than the disadvantages. In a small town, you may feel bored after a while. For these reasons, I would choose a big city, at least while I am young. | Tiêu chí: nêu rõ lựa chọn; ít nhất 2 lý do và 1 ý đối lập; dùng từ nối (First, Second, However); 80-100 từ.\n"
                    + "Write an email (about 80 words) to a friend who is visiting your city. Suggest two places to visit and explain why. | Hi Anna, I'm so happy you are coming to Ho Chi Minh City! I think you should visit the War Remnants Museum first, because it teaches a lot about our history. You could also walk around Nguyen Hue Street in the evening. It is lively, and there are many cafes with beautiful views. If you have time, we can try street food together on Saturday. Please tell me when your flight arrives, and I will meet you at the airport. See you soon! Linh | Tiêu chí: chào hỏi và kết thư đúng; đề xuất 2 địa điểm kèm lý do; giọng thân mật; khoảng 80 từ.\n"
                    + "Do you think children should have mobile phones? Write 80-100 words giving your opinion and reasons. | In my opinion, children should not have mobile phones until they are about twelve. Firstly, phones can distract them from homework and reduce the time they spend playing outside. Secondly, young children may see unsuitable content online. However, phones can be useful for safety, because parents can contact their children easily. Therefore, I think a simple phone with limited functions is a good compromise for younger children. Older children can have smartphones if their parents set clear rules. | Tiêu chí: nêu quan điểm rõ ràng; 2 lý do và 1 ý nhượng bộ; có kết luận; 80-100 từ.\n"
                    + "Describe a memorable trip you took. Say where you went, who you went with and why it was memorable (80-100 words). | Last summer I went to Da Nang with my family. We stayed in a small hotel near the beach, and every morning we swam in the sea before breakfast. One day we visited the Marble Mountains and climbed to a cave with a temple inside. It was memorable because it was the first time all of us were together for a whole week. We also tried delicious seafood and took many photos. I hope we can travel together again next year. | Tiêu chí: trả lời đủ ba ý (đâu, với ai, vì sao); dùng thì quá khứ đúng; có chi tiết cụ thể; 80-100 từ.";
    private static final String I_B2_LISTEN =
            "Lecturer: Coral reefs cover less than one percent of the ocean floor, yet they support around a quarter of all marine species. This is why their decline, caused mainly by rising sea temperatures, is so alarming. | What is the main cause of coral decline? | Rising sea temperatures | Overfishing | Tourism | Oil spills | Caused mainly by rising sea temperatures.\n"
                    + "Woman: I know the deadline for the group project is Friday, but my teammate hasn't sent his part yet. ~ Man: Have you tried contacting him? ~ Woman: Twice. If he doesn't reply by tomorrow, I'll talk to the tutor. | What will the woman do if her teammate doesn't reply? | Talk to the tutor | Do his part herself | Postpone the deadline | Change groups | I'll talk to the tutor.\n"
                    + "Presenter: Archaeologists working near the coast have uncovered a Roman villa dating back almost two thousand years. The most striking discovery is a well-preserved mosaic floor, which will be displayed at the local museum from next spring. | What will happen to the mosaic? | It will be exhibited in a museum | It will be sold | It will stay buried | It will be moved abroad | Displayed at the local museum.\n"
                    + "Man: I've been offered a job abroad, but I'm hesitant. The salary is attractive, yet I'd be leaving my family. ~ Woman: Why not ask whether you could work remotely for the first six months? | What does the woman suggest? | Asking to work remotely at first | Refusing the job | Taking his family along | Negotiating the salary | Work remotely for the first six months.\n"
                    + "Speaker: The new library will open to the public in September. Unlike the old building, it will have extended opening hours until midnight during exam periods, as well as quiet study pods that can be reserved online. | What is new about the library? | Late opening during exams | Free coffee | A bigger book collection | Weekend closing | Open until midnight during exams.\n"
                    + "Interviewer: What made you take up photography? ~ Guest: Honestly, it was an accident. I borrowed my uncle's camera for a trip and found I couldn't stop taking pictures. | How did the guest start photography? | By borrowing a camera | By taking a course | By winning a prize | By buying a phone | Borrowed his uncle's camera.\n"
                    + "Tutor: Your presentation was engaging, but the statistics on slide four were out of date. ~ Student: I used the figures from last year's report. ~ Tutor: There's a newer edition, so please update them before the final assessment. | What is the tutor's criticism? | Some data was outdated | The talk was too long | The slides were unclear | The topic was irrelevant | Statistics were out of date.\n"
                    + "Announcer: Passengers on flight 308 to Madrid are advised that boarding has been moved from gate 12 to gate 21 due to a technical fault with the aircraft's door at the original gate. | Why has the gate changed? | A technical fault | Bad weather | A security alert | A late crew | Due to a technical fault.\n"
                    + "Woman: The survey results were surprising. Most respondents said they would pay more for products with less packaging. ~ Man: That contradicts what the marketing team assumed. | What do the survey results show? | Customers would pay more for less packaging | Customers dislike all packaging | Customers want lower prices | Customers ignore packaging | Would pay more for less packaging.\n"
                    + "Speaker: Contrary to popular belief, goldfish have a memory span of months rather than seconds. Experiments show they can recognize feeding times and even find their way through simple mazes. | What is the speaker's point? | Goldfish have better memories than people think | Goldfish are hard to train | Goldfish forget quickly | Goldfish cannot see well | Contrary to popular belief.\n"
                    + "Man: The city plans to introduce a congestion charge for vehicles entering the centre during rush hour. ~ Woman: Won't that hurt small businesses? ~ Man: The council says the money will fund cheaper public transport. | What will the revenue be used for? | Cheaper public transport | New roads | Business grants | Parking lots | Fund cheaper public transport.\n"
                    + "Lecturer: The Industrial Revolution didn't happen overnight. Historians now describe it as a gradual process that began in textile manufacturing and then spread to other industries over several decades. | How do historians view the Industrial Revolution? | As a gradual process | As a sudden event | As a political movement | As a local event | A gradual process.";
    private static final String I_B2_VOCAB =
            "The government has pledged to ___ carbon emissions by 2035. | curb | cure | collect | conceal | curb emissions = hạn chế khí thải.\n"
                    + "Prices have ___ dramatically since the new tax was introduced. | soared | soaked | scored | stirred | soar = tăng vọt.\n"
                    + "Her argument was ___ by several studies. | supported | supporting | support | supports | Bị động: was + V3.\n"
                    + "The company's success is largely ___ to its innovative products. | attributed | contributed | distributed | attributing | be attributed to = được cho là nhờ.\n"
                    + "Hardly had we left the house ___ it began to rain. | when | than | then | while | Hardly ... when.\n"
                    + "She is considered ___ the best candidate for the position. | to be | being | be | as being | be considered to be.\n"
                    + "The proposal was turned ___ by the committee because it was too expensive. | down | off | away | over | turn down = từ chối.\n"
                    + "It is high time the authorities ___ action. | took | take | will take | have taken | It is high time + quá khứ đơn.\n"
                    + "Despite ___ hard, he failed the exam. | studying | to study | he studied | study | Despite + V-ing.\n"
                    + "This research could ___ the way we treat the disease. | transform | transfer | translate | transmit | transform = làm thay đổi hoàn toàn.\n"
                    + "Not until the results were published ___ the team realise the mistake. | did | does | had | was | Not until + đảo ngữ.\n"
                    + "Her explanation was so ___ that everyone understood immediately. | lucid | luxurious | lengthy | lasting | lucid = rõ ràng, dễ hiểu.";
    private static final String I_B2_PASS =
            "Habits account for around forty percent of our daily actions, according to research at a US university. A habit forms through a loop: a cue triggers a routine, which leads to a reward. Over time, the brain begins to anticipate the reward, and the behavior becomes automatic. This is why simply relying on willpower to break a bad habit is rarely effective. Psychologists suggest replacing the routine while keeping the cue and the reward the same. For example, someone who snacks on sweets whenever they feel stressed might substitute a short walk, which also provides relief. Another important factor is the environment. Studies show that people are more likely to maintain healthy habits when the desired behavior is made easy, for instance by keeping fruit visible on the kitchen counter. Nevertheless, researchers caution that the often-quoted claim that a habit takes exactly twenty-one days to form has no scientific basis; the time varies considerably between individuals and behaviors.\n"
                    + "According to the passage, what happens when a habit forms? | The brain begins to anticipate a reward | Willpower increases | The cue disappears | The routine becomes difficult | The brain anticipates the reward.\n"
                    + "Willpower alone is usually enough to break a bad habit. | F | Rarely effective.\n"
                    + "Psychologists advise changing the cue and the reward. | F | Giữ nguyên cue và reward, chỉ thay routine.\n"
                    + "What example is given of changing the environment? | Keeping fruit visible in the kitchen | Removing the television | Moving house | Joining a gym | Fruit visible on the counter.\n"
                    + "It takes exactly twenty-one days to form any habit. | F | Claim has no scientific basis.\n"
                    + "Habits form more quickly in children than in adults. | N | Không đề cập.\n"
                    + "@@\n"
                    + "Microplastics are tiny fragments of plastic less than five millimetres long. Some are manufactured at that size, for example the beads once added to cosmetics, while others result from larger items breaking down. They have been discovered in places as remote as Arctic ice and the deepest ocean trenches, and increasingly in drinking water and food. Scientists remain uncertain about the effects on human health. Laboratory studies suggest that certain particles can carry harmful chemicals, but there is little evidence so far of direct harm to people at the levels currently found. Several countries have banned microbeads in cosmetics, a measure that has reduced one source of pollution. Yet experts point out that the largest contribution comes from synthetic clothing, which sheds fibres each time it is washed. Fitting filters to washing machines is one proposed solution, although manufacturers have been slow to adopt it.\n"
                    + "What are microplastics? | Plastic fragments under five millimetres | Large plastic bags | Biodegradable plastic | Recycled plastic bottles | Less than five millimetres long.\n"
                    + "Microplastics have been found in the Arctic. | T | Arctic ice.\n"
                    + "There is strong evidence that microplastics directly harm people. | F | Little evidence so far.\n"
                    + "What has the ban on microbeads achieved? | It reduced one source of pollution | It eliminated all microplastics | It cut cosmetic prices | It improved water taste | Reduced one source.\n"
                    + "According to experts, what is the largest source? | Synthetic clothing | Cosmetics | Car tires | Fishing nets | Largest contribution from synthetic clothing.\n"
                    + "Washing machine manufacturers have quickly fitted filters. | F | Have been slow to adopt it.\n"
                    + "@@\n"
                    + "After decades of decline, night trains are making a comeback across Europe. Rising concern about the carbon emissions of short-haul flights has led many travellers to look for alternatives, and several governments have responded by funding new sleeper services. A night train allows passengers to cover long distances while sleeping, saving the cost of a hotel room. Operators have also improved comfort, offering private cabins with showers on some routes. Nevertheless, the revival faces obstacles. Different countries use different signalling systems and ticketing platforms, making cross-border journeys complicated to organise and sometimes more expensive than flying. Industry analysts argue that unless these barriers are removed, night trains will remain a niche option rather than a mainstream form of transport.\n"
                    + "Why are more people looking for alternatives to flying? | Concern about carbon emissions | Higher ticket prices | Longer security queues | Fewer airports | Concern about emissions of short-haul flights.\n"
                    + "Governments have funded some new sleeper services. | T | Funding new sleeper services.\n"
                    + "All night trains now have showers in every cabin. | F | Chỉ trên một số tuyến.\n"
                    + "What is one obstacle for cross-border journeys? | Different signalling and ticketing systems | Lack of passengers | Strict border police | Old tracks only | Different systems.\n"
                    + "Cross-border train tickets are always cheaper than flights. | F | Sometimes more expensive than flying.\n"
                    + "What do analysts believe will happen without removing barriers? | Night trains will remain a niche option | They will disappear | They will become cheap | They will replace planes | Remain a niche option.\n"
                    + "@@\n"
                    + "Many museums have reported a surprising effect of digital technology: instead of keeping people at home, online collections seem to encourage visits. A study of twelve European museums found that those that published high-quality images of their exhibits online saw a ten percent rise in attendance over three years. Curators suggest that viewing a work on screen sparks curiosity about seeing the real object. At the same time, some museums are experimenting with augmented reality, allowing visitors to point a tablet at a painting and see how it looked when it was first painted. Not all staff are enthusiastic, however. A few curators worry that visitors will spend more time looking at screens than at the exhibits themselves, losing the sense of wonder that museums aim to create.\n"
                    + "What did the study of twelve museums find? | Online images were linked to more visits | Attendance fell by ten percent | Digital tools reduced costs | Visitors preferred screens | Ten percent rise in attendance.\n"
                    + "The study covered a period of three years. | T | Over three years.\n"
                    + "What does augmented reality allow visitors to do? | See how a painting looked originally | Buy tickets online | Listen to music | Take photographs for free | See how it looked when first painted.\n"
                    + "All curators are enthusiastic about the technology. | F | Not all staff are enthusiastic.\n"
                    + "The twelve museums were all located in France. | N | Chỉ nói European museums.\n"
                    + "What concern do some curators have? | Visitors may focus on screens | Costs are rising | Exhibits may be damaged | Fewer staff | Spend more time looking at screens.";
    private static final String I_B2_ESSAY =
            "Some people believe that university education should be free for everyone. To what extent do you agree or disagree? (120-150 words) | I partly agree that university education should be free. On the one hand, free tuition would give talented students from poor families a fair chance, and society would benefit from a better-educated workforce. On the other hand, funding universities for everyone requires very high taxes, and not all graduates earn more than people without degrees. A balanced solution is to make education free for low-income students and to offer low-interest loans to others, so that costs are shared fairly. In conclusion, access to university should depend on ability, not on income, but a completely free system may not be realistic. | Tiêu chí: nêu rõ mức độ đồng ý; 2 luận điểm có ví dụ; đoạn kết; từ nối (On the one hand, In conclusion); 120-150 từ.\n"
                    + "Many people now work from home. Discuss the advantages and disadvantages of this trend and give your opinion. (120-150 words) | Working from home has become common, and it brings both benefits and drawbacks. The main advantage is flexibility: employees save commuting time and can organise their day around personal needs. Companies also reduce office costs. However, remote workers may feel isolated, and communication with colleagues can be slower. Moreover, some people find it difficult to separate work from home life. In my opinion, a hybrid model is the best solution, because it combines the freedom of remote work with the teamwork of the office. Employers should therefore allow staff to work from home two or three days a week. | Tiêu chí: thảo luận cả hai mặt; đưa ý kiến cá nhân; liên kết ý rõ; 120-150 từ.\n"
                    + "Technology has made life easier but also more stressful. Do you agree? (120-150 words) | I agree that technology has simplified our lives while adding new pressures. Smartphones let us pay bills, find directions and contact friends instantly, which saves time. Nevertheless, constant notifications and the expectation to reply immediately can cause anxiety. Many workers also feel they can never switch off, because emails follow them home. To reduce this stress, people should set limits, for example by turning off notifications in the evening. In short, technology is a useful tool, but we need to control it rather than let it control us. | Tiêu chí: thể hiện quan điểm; nêu lợi ích và áp lực; có giải pháp; 120-150 từ.\n"
                    + "Governments should spend more money on public transport than on building new roads. Discuss. (120-150 words) | I believe governments should invest more in public transport. Firstly, buses and trains carry many more people than private cars, so they reduce traffic jams and air pollution. Secondly, public transport is cheaper for low-income families, which makes cities fairer. Building new roads, by contrast, often attracts more cars and the congestion returns after a few years. Some people argue that roads are necessary for rural areas, and this is true, but these needs can be met with smaller budgets. Overall, improving public transport offers better long-term value for both citizens and the environment. | Tiêu chí: lập luận có lý do và ví dụ; có ý phản biện ngắn; kết luận rõ; 120-150 từ.";
    private static final String I_C1_LISTEN =
            "Lecturer: The concept of tipping points in climate science refers to thresholds beyond which changes become self-reinforcing and potentially irreversible. The melting of Arctic ice, for instance, exposes darker ocean water, which absorbs more heat and accelerates further melting. | What does a tipping point involve? | Changes that reinforce themselves | Temporary climate fluctuations | A reversal of warming | A political agreement | Self-reinforcing changes.\n"
                    + "Interviewer: Your novel has been described as a meditation on memory. Is that fair? ~ Author: Partly. But I'd say it's less about remembering than about the stories we tell ourselves to make the past bearable. | How does the author view her novel? | As being about the stories people tell themselves | As a purely historical work | As a study of forgetting | As a crime story | Less about remembering, more about stories.\n"
                    + "Professor: Critics of the study point out that the sample was drawn exclusively from university students, which limits how far the findings can be generalised to the wider population. | What is the criticism of the study? | The sample was too narrow | The methods were unethical | The results were falsified | The study was too expensive | Sample limited to students.\n"
                    + "Man: I'm inclined to accept the offer, but the contract contains a non-compete clause. ~ Woman: Those can be negotiated. It might be worth asking a lawyer to look at the wording before you sign. | What does the woman recommend? | Having a lawyer review the clause | Rejecting the offer | Signing immediately | Removing the clause himself | Ask a lawyer to look at the wording.\n"
                    + "Speaker: Urban planners increasingly advocate mixed-use neighbourhoods, where housing, shops and workplaces sit side by side. The rationale is that shorter journeys reduce car dependence and foster a stronger sense of community. | Why do planners support mixed-use neighbourhoods? | They shorten journeys and reduce car reliance | They lower property prices | They increase industrial output | They reduce population | Shorter journeys reduce car dependence.\n"
                    + "Woman: The seminar was stimulating, but I felt the speaker glossed over the ethical implications. ~ Man: Agreed. He was more interested in the technical breakthrough. | What do both speakers feel about the seminar? | Ethical issues were neglected | It was too technical | It was too long | The speaker was unprepared | Glossed over the ethical implications.\n"
                    + "Presenter: Contrary to expectations, the introduction of self-checkout machines has not led to widespread job losses in supermarkets. Instead, many employees have moved into customer assistance roles. | What happened to supermarket employees? | Many moved into assistance roles | Most lost their jobs | Their wages doubled | They were replaced by robots | Moved into customer assistance roles.\n"
                    + "Student: I'm struggling to balance my part-time job with my dissertation. ~ Advisor: Have you considered requesting an extension? Given your circumstances, the department would probably be sympathetic, provided you apply before the deadline. | What condition does the advisor mention? | Applying before the deadline | Paying a fee | Quitting the job | Writing a new proposal | Provided you apply before the deadline.\n"
                    + "Lecturer: Linguists have long debated whether language shapes thought. The weaker version of the hypothesis holds that language merely influences certain cognitive habits, and this claim has attracted considerable empirical support. | Which version of the hypothesis is better supported? | The weaker version | The stronger version | Neither | Both equally | The weaker version has empirical support.\n"
                    + "Man: Our latest prototype was lighter, but it proved less durable under stress tests. ~ Woman: So there's a trade-off between weight and strength? ~ Man: Precisely, and we haven't yet found the optimum balance. | What problem does the man describe? | A trade-off between weight and durability | A lack of funding | A delay in production | A safety recall | Trade-off giữa trọng lượng và độ bền.\n"
                    + "Announcer: The exhibition, which was due to close on Sunday, has been extended by two weeks in response to overwhelming public demand. | Why was the exhibition extended? | Because of public demand | To allow repairs | To honour a donor | Due to staff shortage | In response to public demand.\n"
                    + "Woman: Initially, I regarded the proposal with scepticism, but the pilot results have won me over. ~ Man: What changed your mind? ~ Woman: The retention figures. They were far higher than anyone anticipated. | What convinced the woman? | The retention figures | The cost savings | The management's opinion | A visit to the site | The retention figures.";
    private static final String I_C1_VOCAB =
            "The report highlights the ___ between rich and poor regions. | disparity | dispersal | dispatch | disposal | disparity = sự chênh lệch.\n"
                    + "Her ___ remarks offended several colleagues. | tactless | tactful | tactical | tacit | tactless = thiếu tế nhị.\n"
                    + "The findings were ___ with earlier research. | consistent | consisting | constant | consistence | consistent with = nhất quán với.\n"
                    + "He was reluctant to ___ responsibility for the failure. | accept | adopt | allow | assure | accept responsibility.\n"
                    + "The minister's resignation ___ widespread speculation about the government's future. | fuelled | fulfilled | fooled | fastened | fuel speculation = thổi bùng đồn đoán.\n"
                    + "Rarely ___ such a talented performer. | have I seen | I have seen | do I saw | I saw | Đảo ngữ với Rarely.\n"
                    + "The scheme was abandoned owing to a lack of ___. | funding | fundamental | fund-raise | funded | a lack of + danh từ.\n"
                    + "Were it not for her support, I ___ have succeeded. | would not | will not | did not | had not | Đảo ngữ điều kiện loại 2.\n"
                    + "The committee has yet to ___ a decision on the matter. | reach | arrive | achieve | attain | reach a decision.\n"
                    + "His argument was ___ by a lack of evidence. | undermined | undertaken | underlined | understood | undermine = làm suy yếu.\n"
                    + "Little ___ they know that the plan had already failed. | did | do | had | were | Đảo ngữ với Little.\n"
                    + "The author's style is ___ of Hemingway's. | reminiscent | remindful | recollected | memorable | reminiscent of = gợi nhớ đến.";
    private static final String I_C1_PASS =
            "Conventional economic theory assumes that more options are always preferable, since consumers can then select the one that best matches their preferences. Yet a growing body of psychological research challenges this assumption. In one well-known experiment, shoppers were offered either six or twenty-four flavours of jam. Although the larger display attracted more attention, customers presented with fewer varieties were considerably more likely to make a purchase. Researchers attribute this to decision fatigue: when confronted with too many alternatives, people find comparison burdensome and may defer the decision altogether. Moreover, those who do choose from an extensive range often report lower satisfaction, because they imagine that a better option may have been available. Critics, however, note that the effect is not universal. Subsequent studies have found that it weakens when consumers possess clear preferences or expertise, suggesting that the optimal number of choices depends on the individual and the context.\n"
                    + "What does conventional economic theory assume? | More options are always better | Fewer options increase profit | Consumers dislike variety | Choices should be limited | More options are always preferable.\n"
                    + "The larger jam display attracted less attention. | F | Attracted more attention.\n"
                    + "More shoppers bought jam when offered fewer varieties. | T | Fewer varieties, more purchases.\n"
                    + "What do researchers believe causes this result? | Decision fatigue | Higher prices | Poor packaging | Lack of advertising | Researchers attribute this to decision fatigue.\n"
                    + "People who choose from many options are generally more satisfied. | F | Often report lower satisfaction.\n"
                    + "What do subsequent studies suggest? | The optimal number of choices varies | The effect is universal | Variety should be abolished | Experiments are unreliable | Depends on the individual and the context.\n"
                    + "@@\n"
                    + "Rewilding, the large-scale restoration of ecosystems to a more natural state, has moved from the fringes of conservation to the mainstream. Proponents argue that reintroducing key species can trigger cascading effects. The return of wolves to Yellowstone National Park in the 1990s is frequently cited: by altering the behaviour of elk, wolves allowed riverside vegetation to recover, which in turn benefited beavers, birds and fish. Yet the extent of these benefits remains contested. Some ecologists maintain that other factors, such as changes in climate and in elk numbers caused by hunting, account for much of the recovery. Rewilding also provokes resistance from farming communities, who fear for their livestock and livelihoods. Advocates counter that compensation schemes and ecotourism can offset losses, although these solutions are not always adequately funded. The debate illustrates the difficulty of reconciling ecological ambition with human interests.\n"
                    + "What is rewilding? | Restoring ecosystems to a more natural state | Building wildlife parks | Breeding endangered pets | Hunting predators | Large-scale restoration of ecosystems.\n"
                    + "Wolves returned to Yellowstone in the 1990s. | T | The return of wolves in the 1990s.\n"
                    + "Wolves directly planted riverside vegetation. | F | Họ làm thay đổi hành vi của nai, giúp cây phục hồi.\n"
                    + "What do some ecologists argue about the Yellowstone recovery? | Other factors explain much of it | It was entirely due to wolves | It never happened | Beavers caused it | Climate and elk numbers account for much.\n"
                    + "Farming communities have welcomed rewilding without concern. | F | They fear for their livestock.\n"
                    + "Compensation schemes have always been adequately funded. | F | Not always adequately funded.\n"
                    + "@@\n"
                    + "Advances in machine learning have transformed automated translation. Early systems relied on rules written by linguists and dictionaries, producing stilted results. Contemporary neural systems instead learn statistical patterns from millions of previously translated texts, which allows them to generate far more fluent output. Nevertheless, professional translators remain unconvinced that they are redundant. Machines still struggle with ambiguity, humour and cultural allusions, areas in which context and background knowledge are crucial. A phrase that is innocuous in one culture may be offensive in another, and software has no means of recognising the difference. Consequently, many agencies now employ translators to post-edit machine output rather than to translate from scratch. While this speeds up production, some translators complain that it reduces their status and pay, since the work is treated as mere correction rather than creative craft.\n"
                    + "How did early translation systems work? | They followed rules written by linguists | They learned from millions of texts | They used human translators | They guessed words | Rules written by linguists and dictionaries.\n"
                    + "Neural systems learn from previously translated texts. | T | Learn statistical patterns from translated texts.\n"
                    + "What do machines still find difficult? | Ambiguity, humour and cultural references | Simple sentences | Spelling | Numbers | Ambiguity, humour and cultural allusions.\n"
                    + "Software can recognise when a phrase is offensive in another culture. | F | Has no means of recognising the difference.\n"
                    + "What do many agencies now ask translators to do? | Edit machine output | Write dictionaries | Train software | Work for free | Post-edit machine output.\n"
                    + "Some translators feel post-editing lowers their status. | T | Some complain it reduces status and pay.\n"
                    + "@@\n"
                    + "The notion that we can catch up on lost sleep at weekends has been challenged by recent research. In one laboratory study, participants who slept five hours a night during the week and then slept as long as they liked at weekends still showed impaired metabolism and poorer concentration compared with those who maintained a consistent eight hours. Researchers call the cumulative shortfall sleep debt, and they argue that while a single long night may reduce fatigue, it does not fully reverse the physiological damage of chronic deprivation. The findings carry implications for employers, who often reward long working hours. Some sleep scientists advocate later start times and strict limits on after-hours emails. Sceptics, however, point out that individual needs vary widely, and that laboratory conditions may not replicate real-life circumstances.\n"
                    + "What did the weekend sleepers in the study still show? | Impaired metabolism and poorer concentration | Better memory | Normal energy | Faster reactions | Impaired metabolism and poorer concentration.\n"
                    + "The study compared two groups with different sleep patterns. | T | Five hours versus a consistent eight hours.\n"
                    + "What is sleep debt? | The cumulative shortfall of sleep | A medical disorder | An extra long night | A sleeping pill | The cumulative shortfall.\n"
                    + "One long sleep completely reverses the damage of chronic deprivation. | F | Does not fully reverse the damage.\n"
                    + "Employers have introduced strict limits on after-hours emails. | N | Chỉ nói some sleep scientists advocate.\n"
                    + "What do sceptics argue? | Needs vary and lab conditions may differ from real life | Sleep is unimportant | The study was too long | Weekends are irrelevant | Individual needs vary widely.";
    private static final String I_C1_ESSAY =
            "Some argue that the rise of social media has weakened genuine human relationships. To what extent do you agree? (150-180 words) | I largely agree that social media has weakened the quality of human relationships, although it has also created new forms of connection. On the one hand, online communication often replaces face-to-face conversation, and friendships can become superficial when they are reduced to likes and short messages. Moreover, constant comparison with carefully edited lives can undermine trust and self-esteem. On the other hand, social media allows people to maintain contact across great distances and helps isolated individuals find supportive communities. Nevertheless, these benefits do not fully compensate for the loss of attention and empathy that real-life interaction requires. In conclusion, social media is a useful supplement to relationships, but when it becomes a substitute, genuine bonds inevitably suffer. | Tiêu chí: lập trường rõ ràng; luận điểm có chiều sâu và phản biện; từ vựng học thuật; kết luận; 150-180 từ.\n"
                    + "In many countries, the gap between rich and poor is widening. What are the causes, and what measures could governments take? (150-180 words) | The widening gap between rich and poor stems from several interrelated causes. Firstly, globalisation and automation have increased demand for highly skilled workers while reducing well-paid jobs in manufacturing. Secondly, unequal access to quality education perpetuates disadvantage across generations. Finally, tax systems in some countries favour capital over labour, allowing wealth to accumulate among a small minority. Governments can respond in several ways. Progressive taxation would redistribute income more fairly, while investment in public education and vocational training would improve opportunities for disadvantaged groups. In addition, stronger minimum wage laws and support for small businesses could raise living standards. Although no single policy is sufficient, a combination of these measures could narrow inequality significantly. | Tiêu chí: nêu nguyên nhân và giải pháp tách bạch; cấu trúc rõ ràng; từ nối đa dạng; 150-180 từ.\n"
                    + "Some people think that traditional cultures will disappear because of globalisation. Is this a positive or negative development? (150-180 words) | In my view, the erosion of traditional cultures is largely a negative development, although globalisation also brings tangible benefits. As global brands and media spread, local languages, crafts and customs are increasingly neglected by younger generations. This represents an irreversible loss of knowledge and identity. Furthermore, cultural diversity enriches societies by offering alternative ways of understanding the world. Admittedly, globalisation promotes mutual understanding and gives people access to wider opportunities. However, these advantages need not come at the expense of heritage. Governments and communities can protect traditions through education, festivals and support for local artisans. Ultimately, a balanced approach allows societies to engage with the world while preserving what makes them distinctive. | Tiêu chí: trả lời đúng câu hỏi (positive hay negative); nhượng bộ có kiểm soát; ví dụ hoặc giải pháp; 150-180 từ.\n"
                    + "It is sometimes argued that scientific research should be driven by commercial interests. Discuss both views and give your opinion. (150-180 words) | There are persuasive arguments on both sides of this debate. Proponents of commercially driven research point out that private funding accelerates innovation and ensures that discoveries are translated into useful products, such as new medicines. Companies also have strong incentives to be efficient. Conversely, critics argue that profit-oriented research neglects areas with little market value, such as rare diseases or basic science, which often lead to unexpected breakthroughs. Moreover, commercial pressure may compromise objectivity. In my opinion, the most effective system combines both approaches: governments should fund fundamental research that benefits society as a whole, while businesses invest in applied development. Such a partnership would balance long-term curiosity with practical outcomes. | Tiêu chí: trình bày cả hai quan điểm công bằng; nêu ý kiến riêng; lập luận mạch lạc; 150-180 từ.\n"
                    + "Some people believe that the best way to reduce crime is to give longer prison sentences. Others think there are better alternatives. Discuss both views. (150-180 words) | Opinions differ on how best to reduce crime. Those who favour longer sentences argue that harsh punishment deters potential offenders and keeps dangerous individuals away from the public. Nevertheless, evidence suggests that the severity of a sentence is less effective than the likelihood of being caught. Furthermore, prison can expose first-time offenders to hardened criminals, increasing the risk of reoffending. Alternatives such as rehabilitation programmes, education and community service address the underlying causes of crime, including unemployment and addiction. Countries that have invested in such programmes often report lower rates of reoffending. In my view, prison should be reserved for serious crimes, while other measures should be used for minor offences. This approach would be both more humane and more cost-effective. | Tiêu chí: cân bằng hai phía; dẫn chứng hoặc lý lẽ; ý kiến cá nhân; 150-180 từ.";

    // ======================= GHÉP ĐỀ =======================
    public static List<QuizQuestion> questions() {
        List<QuizQuestion> out = new ArrayList<>();
        Map<String, String[]> banks = banks();
        for (String[] p : PLAN) {
            String[] bank = banks.get(p[0] + "_" + p[1]);
            int n = Integer.parseInt(p[2]);
            for (int t = 0; t < n; t++) {
                if ("TOEIC".equals(p[0])) buildToeic(out, p[1], t, bank);
                else buildIelts(out, p[1], t, bank);
            }
        }
        return out;
    }

    /** Ngân hàng của từng loại đề + trình độ = ngân hàng gốc ghép với phần bổ sung trong ExamBankExtra. */
    private static Map<String, String[]> banks() {
        Map<String, String[]> m = new HashMap<>();
        m.put("TOEIC_A1", new String[]{ExamBankExtra.A1_QA, ExamBankExtra.A1_CONV, ExamBankExtra.A1_P5, ExamBankExtra.A1_PASS});
        m.put("TOEIC_A2", new String[]{lines(T_A2_QA, ExamBankExtra.A2_QA), lines(T_A2_CONV, ExamBankExtra.A2_CONV),
                lines(T_A2_P5, ExamBankExtra.A2_P5), passages(T_A2_PASS, ExamBankExtra.A2_PASS)});
        m.put("TOEIC_B1", new String[]{T_B1_QA, T_B1_CONV, T_B1_P5, passages(T_B1_PASS, ExamBankExtra.B1T_PASS)});
        m.put("TOEIC_B2", new String[]{T_B2_QA, T_B2_CONV, T_B2_P5, passages(T_B2_PASS, ExamBankExtra.B2T_PASS)});
        m.put("IELTS_B1", new String[]{I_B1_LISTEN, I_B1_VOCAB, passages(I_B1_PASS, ExamBankExtra.I_B1_PASS), I_B1_ESSAY});
        m.put("IELTS_B2", new String[]{I_B2_LISTEN, I_B2_VOCAB, passages(I_B2_PASS, ExamBankExtra.I_B2_PASS), I_B2_ESSAY});
        m.put("IELTS_C1", new String[]{lines(I_C1_LISTEN, ExamBankExtra.I_C1_LISTEN), lines(I_C1_VOCAB, ExamBankExtra.I_C1_VOCAB),
                passages(I_C1_PASS, ExamBankExtra.I_C1_PASS), I_C1_ESSAY});
        return m;
    }

    private static String lines(String a, String b) { return a + "\n" + b; }
    private static String passages(String a, String b) { return a + "\n@@\n" + b; }

    private static void buildToeic(List<QuizQuestion> out, String level, int t, String[] d) {
        String id = String.format(Locale.US, "TOEIC_%s_%02d", level, t + 1);
        B b = new B(out, id, level);
        Random pick = new Random(id.hashCode() * 31L + 7);
        List<String[]> qa = rows(d[0]);
        for (int i : sample(qa.size(), TOEIC_QA, pick)) {
            String[] r = qa.get(i);
            b.mcq("Nghe · Part 2 – Question & Response", "LISTENING",
                    "Listen to the question and choose the best response.", r[0], r[1], r[2], r[3], r[4], r[5]);
        }
        List<String[]> conv = rows(d[1]);
        for (int i : sample(conv.size(), TOEIC_CONV, pick)) {
            String[] r = conv.get(i);
            b.mcq("Nghe · Part 3 – Conversations", "LISTENING", r[1], r[0].replace(" ~ ", "\n"),
                    r[2], r[3], r[4], r[5], r[6]);
        }
        List<String[]> p5 = rows(d[2]);
        for (int i : sample(p5.size(), TOEIC_P5, pick)) {
            String[] r = p5.get(i);
            b.mcq("Đọc · Part 5 – Incomplete Sentences", "READING", r[0], null, r[1], r[2], r[3], r[4], r[5]);
        }
        List<String> pass = passageBlocks(d[3]);
        int[] pair = passagePair(t, pass.size());
        for (int k = 0; k < 2; k++) {
            readingBlock(b, "Đọc · Part 7 – Bài đọc " + (k + 1), pass.get(pair[k]));
        }
    }

    private static void buildIelts(List<QuizQuestion> out, String level, int t, String[] d) {
        String id = String.format(Locale.US, "IELTS_%s_%02d", level, t + 1);
        B b = new B(out, id, level);
        Random pick = new Random(id.hashCode() * 31L + 7);
        List<String[]> ls = rows(d[0]);
        for (int i : sample(ls.size(), IELTS_LISTEN, pick)) {
            String[] r = ls.get(i);
            b.mcq("Nghe · Short Extracts", "LISTENING", r[1], r[0].replace(" ~ ", "\n"),
                    r[2], r[3], r[4], r[5], r[6]);
        }
        List<String> pass = passageBlocks(d[2]);
        int[] pair = passagePair(t, pass.size());
        for (int k = 0; k < 2; k++) {
            readingBlock(b, "Đọc · Reading Passage " + (k + 1), pass.get(pair[k]));
        }
        List<String[]> vo = rows(d[1]);
        for (int i : sample(vo.size(), IELTS_VOCAB, pick)) {
            String[] r = vo.get(i);
            b.mcq("Đọc · Sentence Completion", "READING", r[0], null, r[1], r[2], r[3], r[4], r[5]);
        }
        List<String[]> essays = rows(d[3]);
        String[] e = essays.get(t % essays.size());
        b.essay("Viết · Writing Task", e[0], e[1], e[2]);
    }

    /** Chọn 2 bài đọc khác nhau cho đề thứ t; các đề khác nhau nhận cặp bài đọc khác nhau. */
    private static int[] passagePair(int t, int count) {
        int a = t % count;
        int b = (t + 1 + t / count) % count;
        if (b == a) b = (a + 1) % count;
        return new int[]{a, b};
    }

    /** Một bài đọc: dòng đầu là đoạn văn, các dòng sau là câu hỏi (6 trường = trắc nghiệm, 3 trường = True/False/Not Given). */
    private static void readingBlock(B b, String section, String block) {
        String[] lines = block.split("\n");
        String passage = lines[0];
        for (int i = 1; i < lines.length; i++) {
            if (lines[i].trim().isEmpty()) continue;
            String[] r = SEP.split(lines[i].trim());
            if (r.length == 3) b.tfng(section, passage, r[0], r[1], r[2]);
            else b.mcq(section, "READING", r[0], passage, r[1], r[2], r[3], r[4], r[5]);
        }
    }

    private static List<String> passageBlocks(String data) {
        List<String> blocks = new ArrayList<>();
        for (String s : data.split("\n@@\n")) blocks.add(s.trim());
        return blocks;
    }

    private static List<String[]> rows(String data) {
        List<String[]> out = new ArrayList<>();
        for (String line : data.split("\n")) {
            if (line.trim().isEmpty()) continue;
            out.add(SEP.split(line.trim()));
        }
        return out;
    }

    /** Rút ngẫu nhiên k vị trí khác nhau trong ngân hàng n câu (cố định theo Random truyền vào), giữ thứ tự tăng dần. */
    private static int[] sample(int n, int k, Random rnd) {
        List<Integer> idx = new ArrayList<>();
        for (int i = 0; i < n; i++) idx.add(i);
        Collections.shuffle(idx, rnd);
        int size = Math.min(k, n);
        int[] r = new int[size];
        for (int i = 0; i < size; i++) r[i] = idx.get(i);
        java.util.Arrays.sort(r);
        return r;
    }

    /** Dựng câu hỏi cho một đề; đáp án được trộn cố định theo mã đề nên kết quả luôn giống nhau giữa các lần cài. */
    private static final class B {
        final List<QuizQuestion> out;
        final String examId;
        final String level;
        final Random rnd;
        int order = 0;

        B(List<QuizQuestion> out, String examId, String level) {
            this.out = out;
            this.examId = examId;
            this.level = level;
            this.rnd = new Random(examId.hashCode());
        }

        void mcq(String section, String skill, String question, String passage,
                 String correct, String w1, String w2, String w3, String explain) {
            List<String> opts = new ArrayList<>();
            opts.add(correct); opts.add(w1); opts.add(w2); opts.add(w3);
            Collections.shuffle(opts, rnd);
            add(new QuizQuestion(section, question, opts.get(0), opts.get(1), opts.get(2), opts.get(3),
                    opts.indexOf(correct), explain), skill, "MCQ", passage);
        }

        /** True / False / Not Given: 3 đáp án cố định, đáp án D để trống. */
        void tfng(String section, String passage, String statement, String ans, String explain) {
            int idx = "T".equals(ans) ? 0 : "F".equals(ans) ? 1 : 2;
            add(new QuizQuestion(section, "True / False / Not Given: " + statement,
                    "True", "False", "Not Given", "", idx, explain), "READING", "MCQ", passage);
        }

        void essay(String section, String prompt, String model, String rubric) {
            add(new QuizQuestion(section, prompt, "", "", "", "", 0, model), "WRITING", "ESSAY", rubric);
        }

        private void add(QuizQuestion q, String skill, String type, String passage) {
            q.setExamId(examId);
            q.setExamOrder(++order);
            q.setSkill(skill);
            q.setLevel(level);
            q.setQType(type);
            q.setPassage(passage);
            out.add(q);
        }
    }
}