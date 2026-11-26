package com.example.englishmate.ui.skills;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.speech.RecognizerIntent;
import android.speech.tts.TextToSpeech;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
import android.content.Context;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.LinearLayout;
import android.graphics.Rect;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import com.example.englishmate.R;
import com.example.englishmate.ai.ApiConfig;
import com.example.englishmate.util.LearnPrefs;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Locale;
import java.util.concurrent.TimeUnit;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

/** Bộ đề luyện riêng từng kỹ năng; audio được đọc bằng giọng English TTS của thiết bị. */
public class SkillPracticeFragment extends Fragment {
    private static final int REQ_SPEECH = 731;
    private static final MediaType JSON = MediaType.get("application/json; charset=utf-8");
    private final OkHttpClient http = new OkHttpClient.Builder().callTimeout(35, TimeUnit.SECONDS).build();
    private TextToSpeech tts;
    private boolean ttsReady = false, writingRequest = false;
    private int skillIndex = 0, lessonIndex = 0, flashIndex = 0;
    private Spinner spSkill, spLesson;
    private TextView tvMeta, tvListenScript, tvListenStatus, tvListenAnswer,
            tvSpeakPrompt, tvSpeechResult, tvReadingPassage, tvReadingAnswer,
            tvWritingPrompt, tvWritingFeedback, tvFlashWord, tvFlashMeaning;
    private LinearLayout listenQuestionsContainer, readingQuestionsContainer;
    private ScrollView practiceScroll;
    private EditText etWriting;
    private SharedPreferences prefs;
    private View cardListening, cardSpeaking, cardReading, cardWriting;

    private static final String[] SKILLS = {"Listening · Nghe", "Speaking · Nói", "Reading · Đọc", "Writing · Viết"};
    private static final String[] TITLES = {
            "Daily routines", "Travel arrangements", "At the restaurant", "Job interview", "Online shopping",
            "Healthy lifestyle", "Environment", "Education", "Technology at work", "Customer service",
            "City transport", "Hotel reservation", "Team project", "News and media", "Business meeting",
            "Community event", "Work-life balance", "University life", "Tourism development", "Future plans"
    };
    private static final String[] LEVELS = {"A2","A2","A2","B1","B1","B1","B1","B1","B1","B1","B1","B1","B1","B2","B2","B2","B2","B2","B2","B2"};
    private static final String[] AUDIO = {
            "Emma usually wakes up at seven. She prepares breakfast, checks her schedule and takes the bus to work. In the evening, she studies English for thirty minutes.",
            "Good morning. Your train to Brighton leaves at 9:15 from platform four. Please arrive ten minutes early because the station is busy today.",
            "Are you ready to order? I would like the grilled chicken with rice, please. Could I have a glass of water as well? Certainly. Would you like dessert?",
            "Interviewer: Why are you interested in this position? Candidate: I enjoy solving problems and working with people. I also want to develop my communication skills.",
            "Your order has been confirmed. The blue jacket will arrive on Thursday. If the size is not suitable, you can return it within fourteen days.",
            "Doctors recommend regular exercise, enough sleep and a balanced diet. Small changes, such as walking after dinner, can improve your health.",
            "The city plans to reduce plastic waste by providing more recycling bins and encouraging shops to use reusable packaging.",
            "The library will extend its opening hours during the examination period. Students can study until ten in the evening from Monday to Friday.",
            "Our company introduced a new online system last month. Employees can now share documents, track tasks and arrange meetings more efficiently.",
            "Thank you for calling. Your delivery was delayed because of heavy rain. We apologise and expect it to arrive before six this evening.",
            "The local council is adding two bus routes to connect the residential area with the university and the city centre.",
            "I booked a double room for three nights under the name Nguyen. Breakfast is included, and check-in begins at two p.m.",
            "Our group has completed the research. Lan will prepare the slides, Minh will check the figures, and I will present the conclusion.",
            "The report says that more people are choosing digital newspapers. However, printed magazines remain popular among some readers.",
            "The meeting has been moved to Thursday afternoon. Please read the sales report before the discussion and bring your suggestions.",
            "The neighbourhood festival starts at nine on Saturday. Visitors can enjoy local food, music performances and activities for children.",
            "Flexible working hours help employees manage family responsibilities. Nevertheless, clear communication is necessary when teams work remotely.",
            "International students must submit their application forms before the end of June. They should also provide proof of English proficiency.",
            "The coastal town hopes to attract more visitors while protecting its natural landscape. New walking paths will avoid sensitive wildlife areas.",
            "After graduation, Daniel plans to work for an international company and take a professional course in project management."
    };
    private static final String[] SPEAK = {
            "Describe your usual weekday. Mention when you wake up, what you do and how you spend your evening.",
            "You are planning a weekend trip. Explain where you want to go, how you will travel and what you will do.",
            "Talk about a restaurant you enjoy. Describe its food, service and atmosphere.",
            "Answer this interview question: What are your strengths, and how can they help you in this job?",
            "Describe a product you bought online. Explain why you chose it and whether you were satisfied.",
            "What do you do to stay healthy? Give examples of your daily habits.",
            "Describe one environmental problem in your area and suggest practical solutions.",
            "Do you prefer studying alone or in a group? Explain your reasons with examples.",
            "Describe a piece of technology that has changed the way you work or study.",
            "Explain how you would handle a customer who is unhappy with a service.",
            "What improvements would make public transport better in your city?",
            "Describe the facilities you expect to find in a good hotel.",
            "Talk about a successful team project and explain what made the teamwork effective.",
            "How do social media and online news influence people's opinions?",
            "Give a short update about a project, including progress, a challenge and the next step.",
            "Describe an event in your community that you would like to organise.",
            "Why is work-life balance important, and how can people achieve it?",
            "Describe a university course that has been useful to you.",
            "How can a tourist destination attract visitors without damaging the environment?",
            "Where do you see yourself in five years? Describe your goals and the steps you will take."
    };
    private static final String[] WRITING = {
            "TOEIC Writing · Write an email to a colleague explaining a change to your weekly meeting. Include the new time, reason and a request for confirmation (120–150 words).",
            "IELTS Task 2 · Some people believe travelling is the best way to learn about other cultures. To what extent do you agree? (250 words).",
            "TOEIC Writing · Write a response to a customer whose restaurant reservation was recorded incorrectly. Apologise and offer a solution (120–150 words).",
            "IELTS Task 2 · Many employers value work experience more than academic qualifications. Discuss both views and give your opinion (250 words).",
            "TOEIC Writing · Write an email recommending a product to a customer. Explain its main features and benefits (120–150 words).",
            "IELTS Task 2 · Governments should spend more money on public health campaigns than on hospitals. Do you agree or disagree? (250 words).",
            "IELTS Task 2 · Plastic pollution is becoming a serious global issue. What are its causes and what measures can be taken? (250 words).",
            "TOEIC Writing · Write to your professor asking for an extension on an assignment. Explain the situation politely (120–150 words).",
            "IELTS Task 2 · Technology has made communication easier, but some people feel less connected. Discuss both sides (250 words).",
            "TOEIC Writing · Respond to a customer complaint about a delayed delivery. Apologise and explain the next steps (120–150 words).",
            "IELTS Task 2 · Some people think cities should make public transport free. Discuss the advantages and disadvantages (250 words).",
            "TOEIC Writing · Write an email to a hotel asking about room facilities, breakfast and airport transportation (120–150 words).",
            "IELTS Task 2 · Teamwork is more important than individual talent in achieving success. To what extent do you agree? (250 words).",
            "IELTS Task 2 · News on social media is replacing traditional newspapers. Is this a positive or negative development? (250 words).",
            "TOEIC Writing · Write a follow-up email after a business meeting, summarising decisions and assigning next actions (120–150 words).",
            "IELTS Task 2 · Community events can improve the quality of life in cities. Explain how and give examples (250 words).",
            "IELTS Task 2 · Employees should be allowed to work from home whenever possible. Discuss the benefits and drawbacks (250 words).",
            "TOEIC Writing · Write to the university administration suggesting improvements to the library (120–150 words).",
            "IELTS Task 2 · Tourism creates jobs but can harm local environments. How can destinations balance these effects? (250 words).",
            "IELTS Task 2 · Some people prefer to plan their future carefully, while others prefer to be flexible. Discuss both views (250 words)."
    };
    private static final String[] PASSAGES = {
            "Many employees have changed their morning routines to become more productive. Some prepare clothes and meals the night before, which saves time in the morning. Others avoid checking social media until they have completed their first important task. Researchers suggest that a consistent routine can reduce stress because people make fewer small decisions. However, a routine should remain flexible enough to accommodate unexpected events.",
            "A regional railway company has introduced advance-purchase tickets for weekend journeys. Passengers who book at least seven days early can receive a discount of up to twenty percent. The offer is not available on public holidays, and tickets cannot be refunded after departure. The company expects the scheme to encourage people to travel outside peak hours and make better use of available seats.",
            "A family-owned restaurant recently changed its menu after receiving feedback from customers. It now offers vegetarian meals and clearly identifies dishes containing common allergens. The owner says that the changes required additional staff training, but customer satisfaction has improved. The restaurant also works with nearby farms to obtain seasonal vegetables, reducing transportation costs and supporting local producers.",
            "A recruitment survey found that employers value communication, reliability and problem-solving skills. Technical knowledge remains important, but many managers believe it can be developed through training. Applicants are advised to provide specific examples rather than simply listing personal qualities. The survey also notes that candidates who ask thoughtful questions often leave a stronger impression during interviews.",
            "Online retailers increasingly provide detailed product descriptions, customer photographs and flexible return policies. These features help buyers make informed decisions without visiting a physical shop. Nevertheless, consumers should compare prices and check seller ratings carefully. Consumer organisations recommend reading the return conditions before payment, particularly when purchasing electronics or clothing from unfamiliar websites.",
            "Public health specialists encourage people to build sustainable habits instead of following extreme diets. Walking regularly, drinking enough water and sleeping at consistent times can improve general well-being. The specialists emphasise that small changes are easier to maintain than sudden lifestyle transformations. People with specific health concerns should seek professional advice before beginning a new exercise programme.",
            "A coastal community has launched a campaign to protect its beaches. Volunteers collect rubbish every weekend, while local schools teach students how plastic affects marine animals. The council has also installed water refill stations to reduce the use of disposable bottles. Organisers say that long-term progress depends on residents, businesses and visitors working together.",
            "A university library has created quiet zones and group-study rooms. Students can reserve a group room online for up to two hours, while individual study spaces are available without booking. During examination periods, the library extends its opening hours. Staff members remind visitors that food is not permitted near computers and that borrowed books must be returned on time.",
            "A medium-sized company introduced a digital task-management platform to improve collaboration. Team members can assign responsibilities, set deadlines and share progress updates. Managers report fewer missed deadlines, although some employees initially found the system difficult. The company now provides short training sessions and encourages teams to review their working methods every month.",
            "A delivery company has apologised for delays caused by severe weather. Customers whose parcels are affected receive text messages with updated delivery estimates. The company has temporarily increased its customer-service staff and is prioritising urgent medical supplies. It advises customers to use the tracking page rather than placing repeated calls, so staff can focus on resolving complex cases.",
            "The city council is considering a new bus network connecting outer neighbourhoods with major employment areas. A public consultation showed strong support among residents who currently rely on private cars. Some business owners are concerned about temporary roadworks, but transport planners argue that reliable services could reduce congestion in the long term.",
            "A hotel chain has introduced a digital check-in service. Guests can confirm their arrival time, request additional towels and receive information about local attractions before reaching the reception desk. The traditional check-in counter remains open for visitors who need assistance. The hotel says the system is designed to reduce waiting times rather than replace personal service.",
            "Successful project teams usually establish clear goals and agree on individual responsibilities. Regular meetings help members identify problems early, but unnecessary meetings can reduce productivity. Experts recommend sharing brief written updates and allowing team members to ask for support when deadlines become difficult. Trust is also important because people need to feel comfortable discussing mistakes.",
            "Digital news platforms allow readers to access information quickly and follow developing stories. However, the speed of publication can increase the risk of inaccurate reports. Media educators advise readers to check the original source, compare independent reports and distinguish factual information from personal opinion. A headline alone rarely provides enough context to understand a complex issue.",
            "A sales department has changed the format of its weekly meeting. Instead of giving long presentations, employees now submit a one-page progress report in advance. Meeting time is used to discuss obstacles and agree on decisions. The manager believes this approach makes discussions shorter and gives staff more time to complete their work.",
            "A neighbourhood association organises a yearly cultural festival. Local businesses provide food, artists perform music and volunteers manage activities for children. The event raises money for a community garden. Organisers say that its greatest benefit is bringing together residents who might not otherwise meet, including newcomers and older people living alone.",
            "Remote work can reduce commuting time and give employees greater control over their schedules. However, it may also make informal communication more difficult. Organisations that offer flexible arrangements often establish clear expectations about availability and response times. Managers are encouraged to assess results rather than measure performance only by the number of hours employees appear online.",
            "A university careers office offers workshops on CV writing, interview skills and workplace communication. Students can book individual appointments with advisers or attend group sessions. The office also invites graduates to describe their first years at work. According to the coordinator, early preparation helps students understand the skills employers expect and identify areas for improvement.",
            "Tourism can provide income for small communities, but rapid growth may put pressure on water supplies and natural habitats. Some destinations limit visitor numbers in sensitive areas and encourage travel during quieter seasons. Local guides can also explain conservation rules and direct visitors towards businesses that follow responsible practices.",
            "Career planning can help people set priorities, but plans may need to change when opportunities arise. Professionals recommend identifying long-term values while remaining open to new experiences. Short courses, volunteering and conversations with experienced colleagues can help individuals explore different paths before making major decisions."
    };
    private static final String[] QUESTIONS = {
            "What is one advantage mentioned in the passage?", "What does the company aim to achieve?", "What change was introduced?", "What skill do employers value?", "What should consumers do before buying?",
            "What do specialists recommend?", "What is necessary for long-term progress?", "How can students reserve a group room?", "What was a difficulty after the launch?", "What should customers use to get updates?",
            "Why is the bus network being considered?", "What is the purpose of digital check-in?", "What helps teams identify problems early?", "What should readers do to verify a report?", "How are meetings now made shorter?",
            "What is one benefit of the festival?", "What can make remote communication difficult?", "What service does the careers office provide?", "How can destinations protect sensitive areas?", "What does effective career planning require?"
    };
    private static final String[][] OPTIONS = {
            {"It saves time", "It increases costs", "It removes all tasks", "It prevents changes"},
            {"Encourage early or off-peak travel", "Close the railway", "Increase public holidays", "Remove all discounts"},
            {"The menu and allergen information", "The restaurant location", "The opening hours only", "The payment method"},
            {"Communication and reliability", "Driving speed", "Physical strength", "Social popularity"},
            {"Compare prices and return conditions", "Ignore seller ratings", "Buy immediately", "Avoid product details"},
            {"Build sustainable daily habits", "Follow extreme diets", "Stop exercising", "Change everything at once"},
            {"Cooperation across the community", "More disposable bottles", "Fewer school lessons", "Private beaches"},
            {"By booking online", "By sending a letter", "Only by telephone", "Without any time limit"},
            {"Some employees found it difficult", "The platform had no deadlines", "Managers stopped sharing tasks", "The company closed"},
            {"The online tracking page", "A printed newspaper", "A social event", "A travel agent"},
            {"To connect neighbourhoods and jobs", "To remove all buses", "To increase parking", "To close the city centre"},
            {"To reduce waiting time", "To remove all staff", "To stop guest requests", "To shorten every stay"},
            {"Regular communication", "Avoiding all meetings", "Keeping goals secret", "Changing roles daily"},
            {"Check sources and compare reports", "Read only the headline", "Share it immediately", "Ignore the publication date"},
            {"By submitting short reports in advance", "By adding longer speeches", "By cancelling all updates", "By inviting more guests"},
            {"It brings different residents together", "It closes local businesses", "It reduces public spaces", "It prevents volunteering"},
            {"Less informal communication", "Too many office desks", "Longer holidays", "More printed books"},
            {"CV and interview workshops", "Free international flights", "Medical treatment", "Housing loans"},
            {"Limit visitors in sensitive places", "Build roads through habitats", "Increase waste", "Remove local guides"},
            {"Clear priorities with flexibility", "Never changing a plan", "Avoiding new skills", "Ignoring opportunities"}
    };
    private static final String[] FLASH_WORDS = {"achieve","environment","opportunity","reliable","improve","challenge","sustainable","efficient","negotiate","significant","allocate","approach","contribute","consequence","evaluate","maintain","perspective","requirement","strategy","beneficial"};
    private static final String[] FLASH_MEANINGS = {"đạt được","môi trường","cơ hội","đáng tin cậy","cải thiện","thử thách","bền vững","hiệu quả","đàm phán","đáng kể","phân bổ","cách tiếp cận","đóng góp","hậu quả","đánh giá","duy trì","góc nhìn","yêu cầu","chiến lược","có lợi"};

    @Nullable @Override public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle state) {
        return inflater.inflate(R.layout.fragment_skill_practice, container, false);
    }

    @Override public void onViewCreated(@NonNull View v, @Nullable Bundle state) {
        super.onViewCreated(v, state);
        spSkill=v.findViewById(R.id.spSkill); spLesson=v.findViewById(R.id.spLesson); tvMeta=v.findViewById(R.id.tvLessonMeta);
        tvListenScript=v.findViewById(R.id.tvListenScript); tvListenStatus=v.findViewById(R.id.tvListenStatus); tvListenAnswer=v.findViewById(R.id.tvListenAnswer); listenQuestionsContainer=v.findViewById(R.id.listenQuestionsContainer);
        tvSpeakPrompt=v.findViewById(R.id.tvSpeakPrompt); tvSpeechResult=v.findViewById(R.id.tvSpeechResult);
        tvReadingPassage=v.findViewById(R.id.tvReadingPassage); tvReadingAnswer=v.findViewById(R.id.tvReadingAnswer); readingQuestionsContainer=v.findViewById(R.id.readingQuestionsContainer);
        practiceScroll=v.findViewById(R.id.skillPracticeScroll);
        tvWritingPrompt=v.findViewById(R.id.tvWritingPrompt); tvWritingFeedback=v.findViewById(R.id.tvWritingFeedback); etWriting=v.findViewById(R.id.etWriting);
        tvFlashWord=v.findViewById(R.id.tvFlashWord); tvFlashMeaning=v.findViewById(R.id.tvFlashMeaning);
        cardListening=v.findViewById(R.id.cardListening); cardSpeaking=v.findViewById(R.id.cardSpeaking); cardReading=v.findViewById(R.id.cardReading); cardWriting=v.findViewById(R.id.cardWriting);
        prefs=requireContext().getSharedPreferences("skill_practice",0);
        etWriting.setText(prefs.getString("writing_draft_0", ""));
        spSkill.setAdapter(new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_dropdown_item, SKILLS));
        spSkill.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener(){
            @Override public void onItemSelected(android.widget.AdapterView<?> p, View view,int pos,long id){skillIndex=pos; updateSkillVisibility(); updateLessonList();}
            @Override public void onNothingSelected(android.widget.AdapterView<?> p){}
        });
        spLesson.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener(){
            @Override public void onItemSelected(android.widget.AdapterView<?> p,View view,int pos,long id){lessonIndex=pos; showLesson();}
            @Override public void onNothingSelected(android.widget.AdapterView<?> p){}
        });
        v.findViewById(R.id.btnListenPlay).setOnClickListener(x -> playAudio());
        v.findViewById(R.id.btnListenStop).setOnClickListener(x -> {if(tts!=null)tts.stop();tvListenStatus.setText("Đã dừng audio.");});
        v.findViewById(R.id.btnListenCheck).setOnClickListener(x -> checkQuestionSet(listenQuestionsContainer,tvListenAnswer));
        v.findViewById(R.id.btnSpeakStart).setOnClickListener(x -> startSpeech());
        v.findViewById(R.id.btnReadingCheck).setOnClickListener(x -> checkQuestionSet(readingQuestionsContainer,tvReadingAnswer));
        v.findViewById(R.id.btnWritingSave).setOnClickListener(x -> saveDraft());
        v.findViewById(R.id.btnWritingCheck).setOnClickListener(x -> evaluateWriting());
        etWriting.setOnFocusChangeListener((view, focused) -> {
            if (focused) etWriting.postDelayed(() -> {
                if (practiceScroll != null && etWriting != null) {
                    int[] editPos = new int[2], scrollPos = new int[2];
                    etWriting.getLocationOnScreen(editPos); practiceScroll.getLocationOnScreen(scrollPos);
                    int targetY = practiceScroll.getScrollY() + editPos[1] - scrollPos[1] - 24;
                    practiceScroll.smoothScrollTo(0, Math.max(0, targetY));
                }
            }, 300);
        });
        // Ẩn thanh tab khi bàn phím mở để nhường diện tích cho vùng soạn thảo.
        View root = v;
        root.getViewTreeObserver().addOnGlobalLayoutListener(() -> {
            if (!isAdded()) return;
            Rect visible = new Rect(); root.getWindowVisibleDisplayFrame(visible);
            int screenHeight = root.getRootView().getHeight();
            boolean keyboardShown = screenHeight - visible.bottom > 180 * getResources().getDisplayMetrics().density;
            View nav = requireActivity().findViewById(R.id.bottom_nav);
            if (nav != null) nav.setVisibility(keyboardShown ? View.GONE : View.VISIBLE);
        });
        v.findViewById(R.id.btnFlashReveal).setOnClickListener(x -> tvFlashMeaning.setVisibility(tvFlashMeaning.getVisibility()==View.VISIBLE?View.GONE:View.VISIBLE));
        v.findViewById(R.id.btnFlashNext).setOnClickListener(x -> {flashIndex=(flashIndex+1)%FLASH_WORDS.length;showFlash();});
        tts=new TextToSpeech(requireContext(), status -> {if(status==TextToSpeech.SUCCESS){int result=tts.setLanguage(Locale.US);tts.setSpeechRate(0.88f);ttsReady=result!=TextToSpeech.LANG_MISSING_DATA&&result!=TextToSpeech.LANG_NOT_SUPPORTED;}});
        updateSkillVisibility(); updateLessonList(); showLesson(); showFlash();
    }

    private void updateSkillVisibility(){cardListening.setVisibility(skillIndex==0?View.VISIBLE:View.GONE);cardSpeaking.setVisibility(skillIndex==1?View.VISIBLE:View.GONE);cardReading.setVisibility(skillIndex==2?View.VISIBLE:View.GONE);cardWriting.setVisibility(skillIndex==3?View.VISIBLE:View.GONE);}
    private void updateLessonList(){String[] labels=new String[20];for(int i=0;i<20;i++)labels[i]=String.format(Locale.getDefault(),"Đề %02d · %s",i+1,TITLES[i]);spLesson.setAdapter(new ArrayAdapter<>(requireContext(),android.R.layout.simple_spinner_dropdown_item,labels));spLesson.setSelection(lessonIndex<20?lessonIndex:0);}
    private void showLesson(){if(!isAdded()||lessonIndex<0||lessonIndex>=20)return;tvMeta.setText("Đề "+String.format(Locale.getDefault(),"%02d",lessonIndex+1)+" · "+LEVELS[lessonIndex]+" · "+TITLES[lessonIndex]);
        tvListenScript.setText("Nghe đoạn hội thoại và chọn đáp án phù hợp. Bản lời thoại sẽ hiện sau khi bạn nộp câu trả lời.");tvListenStatus.setText("Audio tiếng Anh · Đề "+(lessonIndex+1));String fullPassage = PASSAGES[lessonIndex] + " " + readingExtension(lessonIndex) + " " + readingExtension2(lessonIndex);
        String longAudio = AUDIO[lessonIndex] + " " + fullPassage;
        tvListenScript.setText("Nghe đoạn hội thoại/bản tin và trả lời 3 câu hỏi bên dưới. Transcript chỉ hiện sau khi nộp bài.");
        buildQuestionSet(listenQuestionsContainer, longAudio, OPTIONS[lessonIndex], true);tvListenAnswer.setText("");
        tvSpeakPrompt.setText("Speaking task · "+TITLES[lessonIndex]+"\n\n"+SPEAK[lessonIndex]);tvSpeechResult.setText("Hãy nhấn bắt đầu và trả lời bằng tiếng Anh.");
        String extendedPassage = PASSAGES[lessonIndex] + "\n\n" + readingExtension(lessonIndex) + "\n\n" + readingExtension2(lessonIndex);
        tvReadingPassage.setText(extendedPassage);buildQuestionSet(readingQuestionsContainer, QUESTIONS[lessonIndex], OPTIONS[lessonIndex], false);tvReadingAnswer.setText("");
        tvWritingPrompt.setText(WRITING[lessonIndex]);etWriting.setText(prefs.getString("writing_draft_"+lessonIndex,""));tvWritingFeedback.setText("Bài viết sẽ được nhận xét theo nội dung, ngữ pháp và từ vựng.");
    }
    private void buildQuestionSet(LinearLayout container, String source, String[] options, boolean listening) {
        container.removeAllViews();
        String[] prompts = listening ? new String[]{
                "1. What is the main information in the recording?",
                "2. Which statement is NOT supported by the recording?",
                "3. What detail should the listener remember?"
        } : new String[]{
                "1. " + source,
                "2. Which statement is NOT supported by the passage?",
                "3. Which detail is directly mentioned in the passage?"
        };
        for (int q = 0; q < prompts.length; q++) {
            TextView label = new TextView(requireContext());
            label.setText(prompts[q]); label.setTextSize(16); label.setTypeface(null, android.graphics.Typeface.BOLD);
            label.setPadding(0, q == 0 ? 0 : 18, 0, 6); container.addView(label);
            RadioGroup group = new RadioGroup(requireContext()); group.setOrientation(RadioGroup.VERTICAL);
            group.setTag(q == 1 ? 1 : 0);
            for (int i = 0; i < options.length; i++) {
                RadioButton b = new RadioButton(requireContext()); b.setId(View.generateViewId());
                b.setText((char)('A'+i)+". "+options[i]); b.setTag(i); b.setPadding(4, 7, 4, 7); group.addView(b);
            }
            container.addView(group);
        }
    }
    private void checkQuestionSet(LinearLayout container, TextView result) {
        int total = 0, correct = 0, unanswered = 0;
        for (int i = 0; i < container.getChildCount(); i++) {
            View child = container.getChildAt(i);
            if (!(child instanceof RadioGroup)) continue;
            total++; RadioGroup group = (RadioGroup) child;
            int id = group.getCheckedRadioButtonId();
            if (id == -1) { unanswered++; continue; }
            RadioButton selected = group.findViewById(id);
            int answer = (int) group.getTag();
            if ((int) selected.getTag() == answer) correct++;
        }
        if (unanswered > 0) { result.setText("Bạn còn " + unanswered + " câu chưa chọn đáp án."); return; }
        result.setText("Kết quả: " + correct + "/" + total + " câu đúng. " + (correct == total ? "Xuất sắc!" : "Hãy xem lại nội dung và thử lại nhé."));
        if (container == listenQuestionsContainer) tvListenScript.setText(AUDIO[lessonIndex] + "\n\n" + PASSAGES[lessonIndex] + "\n\n" + readingExtension(lessonIndex) + "\n\n" + readingExtension2(lessonIndex));
        LearnPrefs.addDailyActivity(requireContext());
    }
    private String readingExtension(int i) {
        String[] extra = {
                "The human resources team later surveyed employees and found that most participants preferred preparing a short list of priorities. The company now recommends reviewing the routine every few weeks so that it remains useful when workloads change.",
                "The railway will review passenger numbers at the end of the season. If the trial is successful, similar discounts may be introduced on selected routes. Travellers are advised to check the timetable before leaving home because engineering work can affect departure times.",
                "The restaurant publishes its weekly menu online and asks customers to report any dietary requirements when booking. Although the new procedures take more time, the owner believes that clear information helps guests make safer choices and encourages repeat visits.",
                "The survey included businesses from several industries and different company sizes. Its authors warn that interview performance should be assessed alongside relevant experience. They also recommend that applicants research the organisation before attending an interview.",
                "Some retailers have responded by offering virtual product demonstrations and customer support through live chat. These services can answer questions, but buyers should still keep receipts and review warranty information in case an item needs to be repaired.",
                "Rather than measuring success by short-term results, the specialists suggest tracking habits over several months. Community centres have started offering free walking groups, giving residents an opportunity to exercise with others and maintain motivation.",
                "The campaign will continue throughout the year, with progress reports published every three months. Local shops are being invited to offer discounts to customers who bring reusable containers, while volunteers will monitor the amount of rubbish collected.",
                "The library plans to evaluate the new facilities after the semester. Students have requested more charging points and longer weekend hours. The administration will use feedback forms to decide which improvements should receive funding first.",
                "To improve adoption, the company has appointed one employee in each department as a platform adviser. These advisers collect feedback and share practical tips. Management will compare completion rates before and after the next training programme.",
                "The company is also reviewing its emergency procedures and working with local authorities. Customers who need to change an address are encouraged to update their details online, where the latest information can be checked at any time.",
                "Before making a final decision, the council will examine traffic data and collect comments from local businesses. The proposal includes more frequent services during rush hour and improved shelters at several busy stops.",
                "Guests can still speak to reception staff about special requests or accessibility needs. The company will assess customer feedback over the next six months before deciding whether to introduce the service at its other properties.",
                "At the end of each stage, the team reviews its progress and records lessons for future projects. This process makes responsibilities more transparent and allows managers to provide help before a small issue becomes a serious delay.",
                "Several news organisations have introduced correction notices and links to supporting documents. Teachers say that these features can help students develop critical thinking, provided that readers take time to examine the evidence rather than sharing a story immediately.",
                "Employees receive the report template every Monday morning. They are asked to identify one priority, one challenge and any decision that requires management approval. The new format has also made it easier to compare progress across teams.",
                "The association publishes a schedule in advance and welcomes suggestions from residents. Organisers are seeking additional volunteers this year because attendance has increased. They hope the festival will remain affordable and accessible to families.",
                "Some employees say they miss spontaneous conversations with colleagues. To address this concern, the organisation has introduced optional online social sessions and monthly in-person meetings for teams that live near the same office.",
                "The workshops are free, but places are limited and students must register in advance. Participants receive a checklist after each session so they can continue practising independently and prepare questions for their next appointment.",
                "Local authorities are also working with residents to create clear signs and waste collection points. The approach aims to protect the environment while ensuring that tourism income continues to support local jobs and services.",
                "A useful plan includes realistic short-term goals and regular opportunities to review progress. People are encouraged to seek advice, but the final decision should reflect their interests, abilities and personal circumstances."
        };
        return extra[i];
    }

    private String readingExtension2(int i) {
        String[] extra = {
                "A pilot programme has also allowed staff to exchange suggestions with their supervisors. Several employees said that planning their most demanding work for the morning helped them concentrate. The company has therefore decided to share practical examples rather than require every department to follow exactly the same routine.",
                "The promotion is being tested on three routes before it is expanded. Passengers can purchase tickets through the mobile application or at station counters, although the discounted allocation is limited. Customer service representatives have been instructed to explain the restrictions clearly to avoid misunderstandings at the platform.",
                "In addition, suppliers are asked to provide information about the origin of their ingredients. The restaurant has placed notices beside popular dishes and trained its servers to answer questions. Customers have responded positively, particularly those who need to avoid certain ingredients for personal or dietary reasons.",
                "The report concludes that recruitment practices are changing as workplaces become more collaborative. Employers still expect applicants to demonstrate the technical skills required for a role, but they increasingly use practical tasks to understand how candidates communicate, organise information and respond when unexpected problems occur.",
                "A recent consumer survey found that clear photographs and detailed specifications were among the most useful features on shopping websites. Respondents also valued quick responses from sellers. The survey recommends that customers keep a copy of order confirmations and contact the retailer promptly if the product does not match its description.",
                "Local health programmes have focused on making these activities accessible to people with different schedules. Some workplaces now provide short exercise breaks, while schools have introduced lessons about sleep and nutrition. Specialists say that consistent support from families and communities can make healthy choices easier to maintain.",
                "The organisers have invited local businesses to sponsor collection equipment and educational materials. They are also measuring the amount of waste removed from the coastline to understand which areas require additional attention. The campaign leaders believe that publishing these results will encourage more residents to participate.",
                "The library has allocated part of its annual budget to improve internet access and replace older computers. Students are invited to complete a short online survey about the changes. The librarian says that future decisions will depend on actual usage figures as well as feedback from different study groups.",
                "The platform is not intended to monitor employees continuously. Instead, it gives teams a shared view of deadlines and makes it easier to identify tasks that depend on one another. The company expects that regular feedback and clear training materials will help staff use the system with greater confidence.",
                "The updated delivery estimates are based on road conditions and the location of each distribution centre. Customers can choose to receive notifications by text or email. The company has promised to review the situation daily and publish an announcement if normal service cannot be restored as expected.",
                "If approved, the first stage will begin with a six-month trial. Transport officials will measure passenger numbers, journey times and the effect on nearby streets. Residents will be able to submit comments during the trial, and the council says that the final network may be adjusted in response.",
                "The hotel has provided a short guide showing how guests can use the service. Staff members are available by telephone for visitors who are unfamiliar with digital tools. Management says that offering both options is important because convenience should not prevent guests from receiving personal assistance when they need it.",
                "The project leader also encourages members to record decisions after each meeting. Written notes reduce confusion when someone is absent and provide a clear record of agreed actions. Teams that review these notes regularly are often able to solve problems sooner and avoid repeating work that has already been completed.",
                "Readers can use these checks before forwarding an article to friends or posting it online. Some platforms now display the date of publication and identify edited stories. Media specialists argue that these small steps do not remove every risk, but they make it easier to recognise misleading information.",
                "Staff members say that the revised meeting is more focused because everyone arrives with the same background information. The manager will compare the time spent in meetings over the next quarter and ask employees whether the new approach has improved decision-making without reducing opportunities to raise concerns.",
                "The event committee is working with nearby schools to include performances by young musicians. A separate information desk will help visitors find accessible routes and learn about the garden project. Organisers hope that the festival will strengthen neighbourhood connections while raising enough money for future activities.",
                "To keep teams connected, managers have agreed on regular check-ins and shared online spaces for informal discussion. Employees are also encouraged to set boundaries between work and personal time. The organisation believes that flexibility is most effective when expectations are clear and applied fairly.",
                "Advisers recommend that students bring a draft CV and a list of questions to their appointments. This allows each session to focus on individual needs instead of general information. The office plans to publish additional resources for students who cannot attend workshops during normal opening hours.",
                "Tour operators are being encouraged to use local suppliers and explain environmental guidelines before each visit. Community groups will review the impact of busy periods on public facilities. By involving residents in planning, destinations can balance visitor demand with the needs of people who live there throughout the year.",
                "Career advisers suggest reviewing goals at the end of each year and identifying skills that may be useful in the future. A change in direction does not necessarily mean that an earlier plan was unsuccessful. Experience from different roles can provide valuable knowledge and reveal new opportunities."
        };
        return extra[i];
    }

    private void playAudio(){if(tts==null||!ttsReady){tvListenStatus.setText("Đang khởi tạo giọng đọc. Vui lòng thử lại sau vài giây.");return;}tts.stop();tts.speak(AUDIO[lessonIndex] + " " + PASSAGES[lessonIndex] + " " + readingExtension(lessonIndex) + " " + readingExtension2(lessonIndex),TextToSpeech.QUEUE_FLUSH,null,"listen_"+lessonIndex);tvListenStatus.setText("Đang phát audio tiếng Anh · "+TITLES[lessonIndex]);LearnPrefs.addDailyActivity(requireContext());}
    private void startSpeech(){Intent i=new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);i.putExtra(RecognizerIntent.EXTRA_LANGUAGE,Locale.US.toLanguageTag());i.putExtra(RecognizerIntent.EXTRA_PROMPT,"Hãy trả lời: "+SPEAK[lessonIndex]);i.putExtra(RecognizerIntent.EXTRA_MAX_RESULTS,1);try{startActivityForResult(i,REQ_SPEECH);}catch(Exception e){Toast.makeText(requireContext(),"Thiết bị chưa hỗ trợ nhận dạng giọng nói.",Toast.LENGTH_LONG).show();}}
    @Override public void onActivityResult(int requestCode,int resultCode,@Nullable Intent data){super.onActivityResult(requestCode,resultCode,data);if(requestCode==REQ_SPEECH&&resultCode==Activity.RESULT_OK&&data!=null){ArrayList<String> r=data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);if(r!=null&&!r.isEmpty()){String spoken=r.get(0);tvSpeechResult.setText("Bạn đã nói:\n"+spoken+"\n\nGợi ý: Hãy nói đủ ý theo yêu cầu, dùng câu hoàn chỉnh và thêm ví dụ cụ thể. Đây là nhận dạng nội dung, không phải chấm phát âm chuyên sâu.");LearnPrefs.addDailyActivity(requireContext());}}}
    private void saveDraft(){String text=etWriting.getText().toString().trim();prefs.edit().putString("writing_draft_"+lessonIndex,text).apply();Toast.makeText(requireContext(),"Đã lưu nháp đề "+(lessonIndex+1),Toast.LENGTH_SHORT).show();}
    private void evaluateWriting(){String draft=etWriting.getText().toString().trim();if(draft.length()<30){tvWritingFeedback.setText("Bạn hãy viết thêm nội dung (ít nhất 30 ký tự) rồi chấm bài nhé.");return;}prefs.edit().putString("writing_draft_"+lessonIndex,draft).apply();String local="Độ dài: "+draft.trim().split("\\s+").length+" từ.\n"+(draft.matches("(?s).*[.!?]$")?"Đã có dấu câu kết thúc.":"Gợi ý: kiểm tra dấu câu kết thúc.")+"\nHãy kiểm tra sự rõ ràng của luận điểm, ví dụ và liên kết giữa các câu.\nĐang gửi bài đến AI để nhận xét...";tvWritingFeedback.setText(local);JsonObject body=new JsonObject();body.addProperty("text",draft);Request req=new Request.Builder().url(ApiConfig.WRITING_EVALUATE_URL).post(RequestBody.create(body.toString(),JSON)).build();new Thread(()->{String answer;try(Response res=http.newCall(req).execute()){if(res.isSuccessful()&&res.body()!=null){JsonObject j=com.google.gson.JsonParser.parseString(res.body().string()).getAsJsonObject();answer=j.has("feedback")?j.get("feedback").getAsString():j.toString();}else answer="AI chưa thể chấm bài lúc này (HTTP "+res.code()+").";}catch(Exception e){answer="Không kết nối được backend. Bản nháp đã được lưu trên thiết bị.";}String finalAnswer=answer;if(isAdded())requireActivity().runOnUiThread(()->{if(tvWritingFeedback!=null)tvWritingFeedback.setText(local+"\n\nNHẬN XÉT AI\n"+finalAnswer);});}).start();LearnPrefs.addDailyActivity(requireContext());}
    private void showFlash(){tvFlashWord.setText(FLASH_WORDS[flashIndex]);tvFlashMeaning.setText(FLASH_MEANINGS[flashIndex]);tvFlashMeaning.setVisibility(View.GONE);}
    @Override public void onDestroyView(){
        if (getActivity() != null) {
            View nav = requireActivity().findViewById(R.id.bottom_nav);
            if (nav != null) nav.setVisibility(View.VISIBLE);
        }
        if(tts!=null){tts.stop();tts.shutdown();tts=null;}
        super.onDestroyView();
    }
}
