package com.englishmate.backend.service;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.net.http.HttpResponse;
import java.time.Duration;

/**
 * AI Agent (một "bước" của vòng lặp agent).
 *
 * Backend KHÔNG giữ trạng thái: app gửi toàn bộ hội thoại (định dạng Gemini `contents`),
 * backend gắn thêm system prompt + danh sách tool (function declarations) rồi gọi Gemini.
 * Model trả về văn bản HOẶC yêu cầu gọi tool; app chạy tool trên máy (vì dữ liệu học nằm
 * trong SQLite của app), gắn kết quả vào hội thoại rồi gọi lại endpoint này.
 */
@Service
public class AiAgentService {
    private static final int MAX_MESSAGES = 60;
    private static final int MAX_CHARS = 200_000;

    private static final String SYSTEM_PROMPT =
            "You are EnglishMate Study Agent, an autonomous assistant inside an English-learning app. "
                    + "The learner speaks Vietnamese; reply in Vietnamese and keep English words/examples in English. "
                    + "You have tools that read and modify the learner's REAL data (vocabulary book, quiz history, "
                    + "progress stats). Rules: (1) Before giving advice about the learner's progress, call the relevant "
                    + "tools first (get_learning_stats, get_quiz_history, search_words) - never invent data. "
                    + "(2) For 'review/ôn tập' requests: look at stats and history, find weak topics, pick unlearned "
                    + "words with search_words, then act (set_bookmark) when the learner asks or clearly agrees. "
                    + "(3) Only call add_word, set_bookmark or mark_word_learned when the learner asked for that action. "
                    + "When adding a word, fill meaning (Vietnamese), an English example, part_of_speech and topic "
                    + "(one of: Học tập, Giao tiếp, Du lịch, Đời sống, Công việc, Ẩm thực). "
                    + "(4) If a tool returns an error, explain it briefly and do not retry blindly. "
                    + "(5) Finish with a short, friendly summary of what you found and what you did.";

    @Value("${gemini.api.key:}")
    private String apiKey;

    private final GeminiTextClient geminiText;

    public AiAgentService(GeminiTextClient geminiText) {
        this.geminiText = geminiText;
    }

    /** @param requestJson {"contents":[...]}  @return {"content":{role, parts[]}} */
    public String step(String requestJson) {
        if (apiKey == null || apiKey.isBlank()) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "Backend chưa được cấu hình GEMINI_API_KEY.");
        }
        JsonArray contents = parseContents(requestJson);

        JsonObject body = new JsonObject();
        body.add("systemInstruction", textContent(SYSTEM_PROMPT));
        body.add("contents", contents);
        body.add("tools", tools());
        JsonObject generationConfig = new JsonObject();
        generationConfig.addProperty("maxOutputTokens", 2048);
        body.add("generationConfig", generationConfig);

        try {
            HttpResponse<String> response = geminiText.send(body.toString(), Duration.ofSeconds(40));
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                String detail = "";
                try {
                    detail = " " + JsonParser.parseString(response.body()).getAsJsonObject()
                            .getAsJsonObject("error").get("message").getAsString();
                } catch (Exception ignored) { }
                throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,
                        "Gemini từ chối yêu cầu agent (HTTP " + response.statusCode() + ")." + detail);
            }
            JsonObject result = JsonParser.parseString(response.body()).getAsJsonObject();
            JsonArray candidates = result.getAsJsonArray("candidates");
            if (candidates == null || candidates.isEmpty()) {
                throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Gemini không trả về kết quả.");
            }
            JsonObject content = candidates.get(0).getAsJsonObject().getAsJsonObject("content");
            if (content == null || content.getAsJsonArray("parts") == null
                    || content.getAsJsonArray("parts").isEmpty()) {
                throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Agent trả lời rỗng.");
            }
            // Trả nguyên vẹn (giữ cả thoughtSignature nếu có) để app đưa lại vào hội thoại.
            if (!content.has("role")) content.addProperty("role", "model");
            JsonObject out = new JsonObject();
            out.add("content", content);
            return out.toString();
        } catch (ResponseStatusException ex) {
            throw ex;
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new ResponseStatusException(HttpStatus.GATEWAY_TIMEOUT, "Yêu cầu agent bị gián đoạn.");
        } catch (Exception ex) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Không kết nối được dịch vụ agent.");
        }
    }

    // ------------------------------------------------------------------ validation
    private static JsonArray parseContents(String requestJson) {
        if (requestJson == null || requestJson.isBlank() || requestJson.length() > MAX_CHARS) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Yêu cầu agent không hợp lệ.");
        }
        try {
            JsonElement root = JsonParser.parseString(requestJson);
            JsonArray contents = root.getAsJsonObject().getAsJsonArray("contents");
            if (contents == null || contents.isEmpty() || contents.size() > MAX_MESSAGES) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Hội thoại trống hoặc quá dài, hãy bắt đầu cuộc trò chuyện mới.");
            }
            // Chỉ nhận role user/model để client không chèn được system prompt giả.
            for (JsonElement e : contents) {
                JsonObject c = e.getAsJsonObject();
                String role = c.has("role") ? c.get("role").getAsString() : "";
                if (!role.equals("user") && !role.equals("model")) {
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Role không hợp lệ.");
                }
                if (!c.has("parts") || !c.get("parts").isJsonArray()) {
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Thiếu parts.");
                }
            }
            return contents;
        } catch (ResponseStatusException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "JSON hội thoại không hợp lệ.");
        }
    }

    // ------------------------------------------------------------------ tool declarations
    private static JsonArray tools() {
        JsonArray decls = new JsonArray();

        decls.add(fn("get_learning_stats",
                "Get the learner's overall progress: total words, words learned, bookmarked words, "
                        + "custom words, lessons done/total, number of quizzes taken and average quiz score (out of 10).",
                new JsonObject()));

        JsonObject search = new JsonObject();
        search.add("keyword", prop("string", "Substring to look for in the English word or its Vietnamese meaning."));
        search.add("topic", prop("string", "Topic filter, e.g. 'Công việc', 'Du lịch', 'Giao tiếp', 'Học tập', 'Đời sống', 'Ẩm thực'."));
        search.add("only_bookmarked", prop("boolean", "Only return bookmarked (favorite) words."));
        search.add("only_unlearned", prop("boolean", "Only return words not yet marked as learned (random order)."));
        search.add("limit", prop("integer", "Max number of words to return (1-20, default 10)."));
        decls.add(fn("search_words", "Search the learner's vocabulary book.", search));

        JsonObject hist = new JsonObject();
        hist.add("limit", prop("integer", "How many recent quiz results to return (1-30, default 10)."));
        decls.add(fn("get_quiz_history",
                "Get the learner's most recent quiz results (topic, score out of 10, correct/total, date), newest first.",
                hist));

        JsonObject add = new JsonObject();
        add.add("word", prop("string", "The English word to add."));
        add.add("meaning", prop("string", "Vietnamese meaning."));
        add.add("example", prop("string", "An English example sentence."));
        add.add("part_of_speech", prop("string", "noun, verb, adjective, adverb, ..."));
        add.add("topic", prop("string", "One of: Học tập, Giao tiếp, Du lịch, Đời sống, Công việc, Ẩm thực."));
        decls.add(fn("add_word", "Add a new custom word to the learner's vocabulary book.", add, "word", "meaning"));

        JsonObject bm = new JsonObject();
        bm.add("word", prop("string", "The English word (exact)."));
        bm.add("bookmarked", prop("boolean", "true to bookmark, false to remove the bookmark."));
        decls.add(fn("set_bookmark", "Bookmark or un-bookmark a word in the vocabulary book.", bm, "word", "bookmarked"));

        JsonObject lr = new JsonObject();
        lr.add("word", prop("string", "The English word (exact)."));
        lr.add("learned", prop("boolean", "true if learned, false otherwise."));
        decls.add(fn("mark_word_learned", "Mark a word as learned or not learned.", lr, "word", "learned"));

        JsonObject tool = new JsonObject();
        tool.add("functionDeclarations", decls);
        JsonArray tools = new JsonArray();
        tools.add(tool);
        return tools;
    }

    private static JsonObject fn(String name, String description, JsonObject properties, String... required) {
        JsonObject f = new JsonObject();
        f.addProperty("name", name);
        f.addProperty("description", description);
        if (properties.size() > 0) { // tool không tham số thì bỏ "parameters"
            JsonObject params = new JsonObject();
            params.addProperty("type", "object");
            params.add("properties", properties);
            if (required.length > 0) {
                JsonArray req = new JsonArray();
                for (String r : required) req.add(r);
                params.add("required", req);
            }
            f.add("parameters", params);
        }
        return f;
    }

    private static JsonObject prop(String type, String description) {
        JsonObject p = new JsonObject();
        p.addProperty("type", type);
        p.addProperty("description", description);
        return p;
    }

    private static JsonObject textContent(String text) {
        JsonObject part = new JsonObject();
        part.addProperty("text", text);
        JsonArray parts = new JsonArray();
        parts.add(part);
        JsonObject c = new JsonObject();
        c.add("parts", parts);
        return c;
    }
}