package com.englishmate.backend.controller;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

/**
 * Chẩn đoán: liệt kê tên các model Gemini mà API key hiện tại dùng được cho generateContent.
 * Chỉ trả về TÊN model, không bao giờ trả về API key.
 */
@RestController
@RequestMapping("/api/v1/ai/models")
public class ModelsController {

    private final HttpClient client = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(15)).build();

    @Value("${gemini.api.key:}")
    private String apiKey;

    @GetMapping
    public List<String> list() {
        if (apiKey == null || apiKey.isBlank()) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "Backend chưa được cấu hình GEMINI_API_KEY.");
        }
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create("https://generativelanguage.googleapis.com/v1beta/models?pageSize=200"))
                    .timeout(Duration.ofSeconds(20))
                    .header("x-goog-api-key", apiKey)
                    .GET().build();
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() / 100 != 2) {
                throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,
                        "Gemini không liệt kê được model (HTTP " + response.statusCode() + ").");
            }
            JsonArray models = JsonParser.parseString(response.body())
                    .getAsJsonObject().getAsJsonArray("models");
            List<String> names = new ArrayList<>();
            if (models != null) {
                for (JsonElement e : models) {
                    JsonObject m = e.getAsJsonObject();
                    JsonArray methods = m.getAsJsonArray("supportedGenerationMethods");
                    boolean ok = false;
                    if (methods != null) {
                        for (JsonElement x : methods) if ("generateContent".equals(x.getAsString())) ok = true;
                    }
                    if (ok) names.add(m.get("name").getAsString().replace("models/", ""));
                }
            }
            return names;
        } catch (ResponseStatusException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,
                    "Không kết nối được Gemini: " + ex.getClass().getSimpleName());
        }
    }
}
