package com.englishmate.backend.service;

import com.englishmate.backend.dto.WritingEvaluateRequest;
import com.englishmate.backend.dto.WritingEvaluateResponse;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.net.http.HttpResponse;
import java.time.Duration;

@Service
public class AiWritingService {
    private static final int MAX_CHARS = 5000;
    private final GeminiTextClient geminiText;

    public AiWritingService(GeminiTextClient geminiText) {
        this.geminiText = geminiText;
    }

    public WritingEvaluateResponse evaluate(WritingEvaluateRequest request) {
        if (request == null || request.text() == null || request.text().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Bạn chưa nhập bài viết.");
        }
        String essay = request.text().trim();
        if (essay.length() > MAX_CHARS) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Bài viết tối đa 5000 ký tự.");
        }
        if (!geminiText.hasKey()) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "Backend chưa được cấu hình GEMINI_API_KEY.");
        }

        JsonObject part = new JsonObject();
        part.addProperty("text", "Bạn là giáo viên tiếng Anh thân thiện. Hãy nhận xét bài viết tiếng Anh sau bằng tiếng Việt, phù hợp người học từ A1 đến C1. " +
                "Trình bày rõ các mục: (1) Đánh giá tổng quan và mức độ hoàn thành chủ đề; (2) Ngữ pháp: trích câu sai và sửa; " +
                "(3) Từ vựng: từ/cụm từ nên thay thế và gợi ý tự nhiên hơn; (4) Chính tả và dấu câu; " +
                "(5) Mạch lạc, liên kết ý; (6) Bản viết đề xuất đã chỉnh sửa, giữ nguyên ý của người học. " +
                "Không bịa lỗi nếu câu đúng, không khẳng định điểm CEFR chính thức, không chấm điểm tùy tiện. " +
                "Dùng nhận xét cụ thể, dễ hiểu và khuyến khích người học.\n\nBÀI VIẾT:\n" + essay);
        JsonArray parts = new JsonArray();
        parts.add(part);
        JsonObject content = new JsonObject();
        content.add("parts", parts);
        JsonArray contents = new JsonArray();
        contents.add(content);
        JsonObject generationConfig = new JsonObject();
        generationConfig.addProperty("maxOutputTokens", 1800);
        JsonObject body = new JsonObject();
        body.add("contents", contents);
        body.add("generationConfig", generationConfig);

        try {
            HttpResponse<String> response = geminiText.send(body.toString(), Duration.ofSeconds(30));
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,
                        "Gemini không thể nhận xét bài viết lúc này (HTTP " + response.statusCode() + ").");
            }
            JsonObject result = JsonParser.parseString(response.body()).getAsJsonObject();
            JsonArray candidates = result.getAsJsonArray("candidates");
            if (candidates == null || candidates.isEmpty()) {
                throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Gemini chưa trả về nhận xét.");
            }
            JsonObject responseContent = candidates.get(0).getAsJsonObject().getAsJsonObject("content");
            JsonArray outputParts = responseContent == null ? null : responseContent.getAsJsonArray("parts");
            if (outputParts == null || outputParts.isEmpty() || !outputParts.get(0).getAsJsonObject().has("text")) {
                throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Nội dung nhận xét đang trống.");
            }
            return new WritingEvaluateResponse(outputParts.get(0).getAsJsonObject().get("text").getAsString().trim());
        } catch (ResponseStatusException ex) {
            throw ex;
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new ResponseStatusException(HttpStatus.GATEWAY_TIMEOUT, "Yêu cầu nhận xét bị gián đoạn.");
        } catch (Exception ex) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Không kết nối được dịch vụ AI nhận xét bài viết.");
        }
    }
}
