package com.englishmate.backend.service;

import com.englishmate.backend.dto.ExerciseQuestion;
import com.englishmate.backend.dto.GenerateExerciseRequest;
import com.englishmate.backend.dto.GenerateExerciseResponse;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.net.http.HttpClient;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

@Service
public class AiExerciseService {
    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(15))
            .build();

    @Value("${gemini.api.key:}")
    private String apiKey;

    private final GeminiTextClient geminiText;

    public AiExerciseService(GeminiTextClient geminiText) {
        this.geminiText = geminiText;
    }

    private static final String MALFORMED_MESSAGE =
            "AI trả về bài tập sai định dạng, hãy bấm tạo lại.";

    public GenerateExerciseResponse generate(GenerateExerciseRequest request) {
        try {
            return generateOnce(request);
        } catch (ResponseStatusException ex) {
            if (HttpStatus.BAD_GATEWAY.equals(ex.getStatusCode())
                    && MALFORMED_MESSAGE.equals(ex.getReason())) {
                return generateOnce(request);
            }
            throw ex;
        }
    }

    private GenerateExerciseResponse generateOnce(GenerateExerciseRequest request) {
        validate(request);
        if (apiKey == null || apiKey.isBlank()) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "Backend chưa được cấu hình GEMINI_API_KEY.");
        }

        String prompt = buildPrompt(request);
        JsonObject part = new JsonObject();
        part.addProperty("text", prompt);
        JsonArray parts = new JsonArray();
        parts.add(part);
        JsonObject content = new JsonObject();
        content.add("parts", parts);
        JsonArray contents = new JsonArray();
        contents.add(content);

        JsonObject generationConfig = new JsonObject();
        generationConfig.addProperty("responseMimeType", "application/json");

        generationConfig.addProperty("maxOutputTokens", Math.min(8192, 1024 + request.count() * 300));

        JsonObject body = new JsonObject();
        body.add("contents", contents);
        body.add("generationConfig", generationConfig);

        try {
            HttpResponse<String> response = geminiText.send(body.toString(), Duration.ofSeconds(60));
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                String message = "Gemini không thể tạo bài tập (HTTP "
                        + response.statusCode() + ").";
                try {
                    JsonObject error = JsonParser.parseString(response.body()).getAsJsonObject();
                    if (error.has("error") && error.getAsJsonObject("error").has("message")) {
                        message = error.getAsJsonObject("error").get("message").getAsString();
                    }
                } catch (Exception ignored) { }
                if (isQuotaError(message)) {
                    return buildFallbackExercise(request);
                }
                throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, message);
            }

            JsonObject result = JsonParser.parseString(response.body()).getAsJsonObject();
            JsonArray candidates = result.getAsJsonArray("candidates");
            if (candidates == null || candidates.isEmpty()) {
                throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,
                        "Gemini không trả về nội dung bài tập.");
            }
            JsonObject responseContent = candidates.get(0).getAsJsonObject()
                    .getAsJsonObject("content");
            JsonArray responseParts = responseContent == null
                    ? null : responseContent.getAsJsonArray("parts");
            if (responseParts == null || responseParts.isEmpty()) {
                throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,
                        "Nội dung bài tập từ Gemini đang trống.");
            }

            String output = responseParts.get(0).getAsJsonObject()
                    .get("text").getAsString().trim();
            return parseExercise(output, request);
        } catch (ResponseStatusException ex) {
            throw ex;
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new ResponseStatusException(HttpStatus.GATEWAY_TIMEOUT,
                    "Yêu cầu tạo bài tập bị gián đoạn.");
        } catch (java.net.http.HttpTimeoutException ex) {
            throw new ResponseStatusException(HttpStatus.GATEWAY_TIMEOUT,
                    "Gemini phản hồi quá chậm (quá 60 giây). Hãy thử tạo 5 câu hoặc kiểm tra kết nối mạng.");
        } catch (Exception ex) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,
                    "Kết nối Gemini thất bại: " + ex.getClass().getSimpleName());
        }
    }

    private boolean isQuotaError(String message) {
        if (message == null) return false;
        String normalized = message.toLowerCase();
        return normalized.contains("quota")
                || normalized.contains("rate limit")
                || normalized.contains("resource_exhausted")
                || normalized.contains("too many requests")
                || normalized.contains("429")
                || normalized.contains("high demand")
                || normalized.contains("temporarily unavailable")
                || normalized.contains("overloaded")
                || normalized.contains("model is busy");
    }

    private GenerateExerciseResponse buildFallbackExercise(GenerateExerciseRequest request) {
        String[][] bank = {
                {"She ___ to school every day.", "go", "goes", "going", "gone", "1", "He/She/It dùng động từ thêm -s/-es ở thì hiện tại đơn."},
                {"They ___ dinner at the moment.", "have", "has", "are having", "had", "2", "At the moment thường đi với hiện tại tiếp diễn."},
                {"I have lived here ___ 2020.", "for", "since", "during", "from", "1", "Since đi với mốc thời gian."},
                {"There isn't ___ milk in the fridge.", "some", "many", "any", "a few", "2", "Any thường dùng trong câu phủ định."},
                {"If it rains, we ___ at home.", "stay", "stayed", "will stay", "would stayed", "2", "Câu điều kiện loại 1: If + hiện tại đơn, will + động từ."},
                {"This book is ___ than that one.", "interesting", "more interesting", "most interesting", "the interesting", "1", "Tính từ dài dùng more để so sánh hơn."},
                {"You ___ wear a seat belt. It's the law.", "must", "might", "could", "would", "0", "Must diễn tả sự bắt buộc."},
                {"The letter ___ yesterday.", "sends", "sent", "was sent", "is sending", "2", "Bị động quá khứ đơn: was/were + V3."},
                {"She is interested ___ learning languages.", "on", "at", "in", "for", "2", "Cụm đúng là interested in."},
                {"I ___ my homework before my friends arrived.", "finish", "have finished", "had finished", "am finishing", "2", "Hành động hoàn tất trước một hành động quá khứ dùng quá khứ hoàn thành."},
                {"How ___ apples do you need?", "much", "many", "little", "any", "1", "Apples là danh từ đếm được số nhiều nên dùng many."},
                {"He asked me where I ___.", "live", "do I live", "lived", "am living", "2", "Câu hỏi gián tiếp lùi thì: live thành lived."},
                {"The woman ___ lives next door is a doctor.", "which", "whose", "who", "where", "2", "Who thay thế cho người trong mệnh đề quan hệ."},
                {"I look forward to ___ from you.", "hear", "hearing", "heard", " be heard", "1", "Look forward to + V-ing."},
                {"By next June, she ___ her course.", "completes", "completed", "will have completed", "has completing", "2", "By + mốc tương lai thường dùng tương lai hoàn thành."},
                {"Neither Tom nor his friends ___ ready.", "is", "are", "was", "be", "1", "Động từ hòa hợp với chủ ngữ gần nhất: friends."},
                {"The test was ___ difficult that many students failed.", "so", "such", "too", "enough", "0", "Cấu trúc so + adjective + that."},
                {"You should avoid ___ too much sugar.", "eat", "to eat", "eating", "ate", "2", "Avoid đi với V-ing."},
                {"Despite ___ tired, she finished the report.", "be", "being", "was", "been", "1", "Despite + danh từ hoặc V-ing."},
                {"If I ___ more time, I would learn Japanese.", "have", "had", "will have", "would have", "1", "Câu điều kiện loại 2: If + quá khứ đơn, would + V."}
        };

        List<String[]> items = new ArrayList<>(List.of(bank));
        java.util.Collections.shuffle(items);
        String format = formatOf(request);
        List<ExerciseQuestion> questions = new ArrayList<>();
        for (int i = 0; i < request.count(); i++) {
            String[] item = items.get(i % items.size());
            int correctIdx = Integer.parseInt(item[5]);
            String correctWord = item[correctIdx + 1].trim();
            String sentence = item[0].replace("___", correctWord);
            switch (format) {
                case "fill" -> questions.add(new ExerciseQuestion("fill", item[0].replace("___", "_____"),
                        List.of(), List.of(), -1, correctWord, "", "", item[6]));
                case "dictation" -> questions.add(new ExerciseQuestion("dictation",
                        "Nghe và chép lại câu bạn nghe được", List.of(), List.of(), -1, sentence, "", "", item[6]));
                case "order" -> {
                    List<String> words = new ArrayList<>(List.of(
                            sentence.replaceAll("[.,?!]", "").trim().split("\\s+")));
                    java.util.Collections.shuffle(words);
                    questions.add(new ExerciseQuestion("order", "Sắp xếp các từ thành câu đúng",
                            words, List.of(), -1, sentence, "", "", item[6]));
                }
                default -> {
                    List<String> options = List.of(item[1], item[2], item[3], item[4]);
                    questions.add(new ExerciseQuestion("mcq", item[0], options, List.of("", "", "", ""),
                            correctIdx, correctWord, "", "", item[6]));
                }
            }
        }
        return new GenerateExerciseResponse(
                "Ôn tập tiếng Anh tổng hợp (chế độ dự phòng)",
                request.topic(), request.level(), true, questions);
    }

    private void validate(GenerateExerciseRequest request) {
        if (request == null || request.topic() == null || request.topic().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Vui lòng nhập chủ đề.");
        }
        if (request.level() == null || !List.of("A1", "B1", "B2", "C1").contains(request.level())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Trình độ không hợp lệ.");
        }
        if (request.type() == null || request.type().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Dạng bài không hợp lệ.");
        }
        if (request.format() != null && !List.of("mcq", "fill", "dictation", "order").contains(request.format())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Định dạng bài tập không hợp lệ.");
        }
        if (!List.of(5, 10, 15, 20).contains(request.count())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Số câu phải là 5, 10, 15 hoặc 20.");
        }
    }

    private static String formatOf(GenerateExerciseRequest r) {
        return r.format() == null || r.format().isBlank() ? "mcq" : r.format();
    }

    private String buildPrompt(GenerateExerciseRequest request) {
        String format = formatOf(request);
        StringBuilder sb = new StringBuilder();
        sb.append("You are an expert English teacher creating a high-quality exercise for Vietnamese learners.\n")
          .append("Return ONLY valid JSON: {\"title\":\"...\",\"questions\":[ ... ]}\n")
          .append("Create exactly ").append(request.count()).append(" different questions. ")
          .append("Topic: ").append(request.topic()).append(". CEFR level: ").append(request.level()).append(". ")
          .append("Exercise kind: ").append(request.type()).append(". ");
        switch (format) {
            case "fill" -> sb.append("Each question is a fill-in-the-blank: "
                    + "{\"prompt\":\"one English sentence containing exactly one blank written as _____\","
                    + "\"answer\":\"the single correct word or short phrase\","
                    + "\"translation\":\"Vietnamese translation of the completed sentence\","
                    + "\"emoji\":\"one emoji that illustrates the sentence\","
                    + "\"explanation\":\"short Vietnamese explanation\"}. "
                    + "The blank must have only one correct answer. ");
            case "dictation" -> sb.append("Each question is a listening dictation: "
                    + "{\"answer\":\"a natural English sentence of 5 to 12 words that will be read aloud\","
                    + "\"translation\":\"Vietnamese translation\","
                    + "\"emoji\":\"one emoji that illustrates the sentence\","
                    + "\"explanation\":\"short Vietnamese tip about spelling or pronunciation\"}. "
                    + "Use simple punctuation only. ");
            case "order" -> sb.append("Each question is a sentence-ordering task: "
                    + "{\"answer\":\"a correct English sentence of 5 to 10 words\","
                    + "\"options\":[the words of that sentence in a shuffled order],"
                    + "\"translation\":\"Vietnamese translation\","
                    + "\"emoji\":\"one emoji that illustrates the sentence\","
                    + "\"explanation\":\"short Vietnamese explanation of the word order\"}. "
                    + "options must contain exactly the words of answer, without punctuation. ");
            default -> sb.append("Each question is multiple choice: "
                    + "{\"prompt\":\"question in natural English\","
                    + "\"options\":[\"A\",\"B\",\"C\",\"D\"],"
                    + "\"optionsVi\":[\"short Vietnamese meaning of each option\" x4],"
                    + "\"correctIndex\":0,"
                    + "\"emoji\":\"one emoji that illustrates the question\","
                    + "\"explanation\":\"short Vietnamese explanation\"}. "
                    + "Every question must have exactly 4 plausible options. "
                    + "correctIndex is an integer 0-3 pointing to the only correct answer. "
                    + "Avoid answers like 'all of the above'. ");
        }
        if (request.focusMistakes()) {
            sb.append("Prioritize common learner mistakes and confusing items. ");
            if (request.weakItems() != null && !request.weakItems().isEmpty()) {
                sb.append("The learner recently got these wrong, so test the same words or rules again "
                        + "in new sentences: ");
                int n = 0;
                for (String w : request.weakItems()) {
                    if (w == null || w.isBlank()) continue;
                    sb.append('"').append(w.replace('"', '\'')).append("\"; ");
                    if (++n >= 14) break;
                }
            }
        }
        sb.append("Do not repeat questions or write ambiguous wording. ")
          .append("Do not include markdown fences or any text outside the JSON object.");
        return sb.toString();
    }

    private static String str(JsonObject o, String key) {
        return o.has(key) && !o.get(key).isJsonNull() ? o.get(key).getAsString().trim() : "";
    }

    private static List<String> strList(JsonObject o, String key) {
        List<String> out = new ArrayList<>();
        if (o.has(key) && o.get(key).isJsonArray()) {
            for (var e : o.getAsJsonArray(key)) out.add(e.getAsString().trim());
        }
        return out;
    }

    private GenerateExerciseResponse parseExercise(String output, GenerateExerciseRequest request) {
        try {
            int start = output.indexOf('{');
            int end = output.lastIndexOf('}');
            if (start < 0 || end <= start) throw new IllegalArgumentException("Missing JSON");
            JsonObject json = JsonParser.parseString(output.substring(start, end + 1))
                    .getAsJsonObject();
            JsonArray items = json.getAsJsonArray("questions");
            if (items == null || items.size() != request.count()) {
                throw new IllegalArgumentException("Wrong question count");
            }
            String format = formatOf(request);

            List<ExerciseQuestion> questions = new ArrayList<>();
            for (int i = 0; i < items.size(); i++) {
                JsonObject item = items.get(i).getAsJsonObject();
                String explanation = str(item, "explanation");
                String translation = str(item, "translation");
                String emoji = str(item, "emoji");
                switch (format) {
                    case "fill" -> {
                        String prompt = str(item, "prompt");
                        String answer = str(item, "answer");
                        if (prompt.isEmpty() || answer.isEmpty() || !prompt.contains("__")) {
                            throw new IllegalArgumentException("Bad fill question");
                        }
                        questions.add(new ExerciseQuestion("fill", prompt, List.of(), List.of(), -1,
                                answer, translation, emoji, explanation));
                    }
                    case "dictation" -> {
                        String answer = str(item, "answer");
                        if (answer.isEmpty()) throw new IllegalArgumentException("Bad dictation");
                        questions.add(new ExerciseQuestion("dictation", "Nghe và chép lại câu bạn nghe được",
                                List.of(), List.of(), -1, answer, translation, emoji, explanation));
                    }
                    case "order" -> {
                        String answer = str(item, "answer");
                        List<String> words = strList(item, "options");
                        if (answer.isEmpty() || words.size() < 3) throw new IllegalArgumentException("Bad order");
                        questions.add(new ExerciseQuestion("order", "Sắp xếp các từ thành câu đúng",
                                words, List.of(), -1, answer, translation, emoji, explanation));
                    }
                    default -> {
                        List<String> options = strList(item, "options");
                        if (options.size() != 4) throw new IllegalArgumentException("Need four options");
                        List<String> vi = strList(item, "optionsVi");
                        while (vi.size() < 4) vi.add("");
                        int correctIndex = item.get("correctIndex").getAsInt();
                        if (correctIndex < 0 || correctIndex > 3) throw new IllegalArgumentException("Bad index");
                        String prompt = str(item, "prompt");
                        if (prompt.isEmpty()) throw new IllegalArgumentException("No prompt");
                        questions.add(new ExerciseQuestion("mcq", prompt, options, vi.subList(0, 4),
                                correctIndex, options.get(correctIndex), translation, emoji, explanation));
                    }
                }
            }
            String title = json.has("title") ? json.get("title").getAsString()
                    : "Bài tập " + request.topic();
            return new GenerateExerciseResponse(title, request.topic(), request.level(), false, questions);
        } catch (Exception ex) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, MALFORMED_MESSAGE);
        }
    }
}
