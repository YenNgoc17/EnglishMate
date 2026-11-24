package com.englishmate.backend.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;

@Component
public class GeminiTextClient {
    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();

    @Value("${gemini.api.key:}")
    private String apiKey;

    @Value("${gemini.api.text-model:gemini-flash-latest}")
    private String models;

    public boolean hasKey() {
        return apiKey != null && !apiKey.isBlank();
    }

    public HttpResponse<String> send(String bodyJson, Duration perModelTimeout)
            throws java.io.IOException, InterruptedException {
        HttpResponse<String> last = null;
        java.io.IOException lastIo = null;
        for (String raw : List.of(models.split(","))) {
            String model = raw.trim();
            if (model.isEmpty()) continue;
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create("https://generativelanguage.googleapis.com/v1beta/models/"
                            + model + ":generateContent"))
                    .timeout(perModelTimeout)
                    .header("x-goog-api-key", apiKey)
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(bodyJson))
                    .build();
            try {
                last = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
                lastIo = null;
            } catch (java.net.http.HttpTimeoutException ex) {
                lastIo = ex;
                continue;
            }
            if (!shouldTryNext(last)) return last;
        }
        if (last != null) return last;
        throw lastIo != null ? lastIo : new java.io.IOException("Chưa cấu hình model Gemini.");
    }

    private static boolean shouldTryNext(HttpResponse<String> r) {
        int code = r.statusCode();
        if (code >= 200 && code < 300) return false;
        if (code == 404 || code == 429 || code >= 500) return true;
        String body = r.body() == null ? "" : r.body().toLowerCase();
        return body.contains("no longer available") || body.contains("not found");
    }
}
