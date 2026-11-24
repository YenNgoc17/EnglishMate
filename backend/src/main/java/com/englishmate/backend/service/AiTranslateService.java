package com.englishmate.backend.service;

import com.englishmate.backend.dto.TranslateRequest;
import com.englishmate.backend.dto.TranslateResponse;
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

@Service
public class AiTranslateService {
    private static final int MAX_CHARS = 1000;

    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();

    @Value("${gemini.api.key:}")
    private String apiKey;

    private final GeminiTextClient geminiText;

    public AiTranslateService(GeminiTextClient geminiText) {
        this.geminiText = geminiText;
    }

    public TranslateResponse translate(TranslateRequest request) {
        if (request == null || request.text() == null || request.text().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Không có nội dung để dịch.");
        }
        if (request.text().length() > MAX_CHARS) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Nội dung quá dài để dịch.");
        }
        if (apiKey == null || apiKey.isBlank()) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "Backend chưa được cấu hình GEMINI_API_KEY.");
        }

        JsonObject part = new JsonObject();
        part.addProperty("text", "Translate the following English text into natural Vietnamese. "
                + "Return only the translation, no quotes, no notes.\n\n" + request.text().trim());
        JsonArray parts = new JsonArray();
        parts.add(part);
        JsonObject content = new JsonObject();
        content.add("parts", parts);
        JsonArray contents = new JsonArray();
        contents.add(content);
        JsonObject generationConfig = new JsonObject();
        generationConfig.addProperty("maxOutputTokens", 1024);
        JsonObject body = new JsonObject();
        body.add("contents", contents);
        body.add("generationConfig", generationConfig);

        try {
            HttpResponse<String> response = geminiText.send(body.toString(), Duration.ofSeconds(20));
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                String detail = "";
                try {
                    detail = " " + JsonParser.parseString(response.body()).getAsJsonObject()
                            .getAsJsonObject("error").get("message").getAsString();
                } catch (Exception ignored) { }
                throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,
                        "Gemini không dịch được (HTTP " + response.statusCode() + ")." + detail);
            }
            JsonObject result = JsonParser.parseString(response.body()).getAsJsonObject();
            JsonArray candidates = result.getAsJsonArray("candidates");
            if (candidates == null || candidates.isEmpty()) {
                throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Gemini không trả về bản dịch.");
            }
            JsonObject first = candidates.get(0).getAsJsonObject().getAsJsonObject("content");
            JsonArray out = first == null ? null : first.getAsJsonArray("parts");
            if (out == null || out.isEmpty() || !out.get(0).getAsJsonObject().has("text")) {
                throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Bản dịch từ Gemini đang trống.");
            }
            return new TranslateResponse(out.get(0).getAsJsonObject().get("text").getAsString().trim());
        } catch (ResponseStatusException ex) {
            throw ex;
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new ResponseStatusException(HttpStatus.GATEWAY_TIMEOUT, "Yêu cầu dịch bị gián đoạn.");
        } catch (Exception ex) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Không kết nối được dịch vụ dịch.");
        }
    }
}
