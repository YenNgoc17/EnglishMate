package com.englishmate.backend.service;

import com.englishmate.backend.dto.LiveTokenResponse;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.Instant;

@Service
public class GeminiLiveTokenService {
    private static final String TOKEN_ENDPOINT =
            "https://generativelanguage.googleapis.com/v1alpha/auth_tokens";

    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(15))
            .build();

    @Value("${gemini.api.key:}")
    private String apiKey;

    @Value("${gemini.api.live-model:gemini-3.8-live}")
    private String model;

    public LiveTokenResponse createToken() {
        if (apiKey == null || apiKey.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Backend chưa được cấu hình GEMINI_API_KEY."
            );
        }

        JsonObject body = new JsonObject();
        body.addProperty("uses", 1);
        body.addProperty("expireTime", Instant.now().plusSeconds(1800).toString());
        body.addProperty("newSessionExpireTime", Instant.now().plusSeconds(60).toString());

        JsonObject liveSetup = new JsonObject();
        liveSetup.addProperty("model", "models/" + model);

        JsonObject generationConfig = new JsonObject();
        JsonArray modalities = new JsonArray();
        modalities.add("AUDIO");
        generationConfig.add("responseModalities", modalities);
        liveSetup.add("generationConfig", generationConfig);
        liveSetup.add("sessionResumption", new JsonObject());

        JsonObject systemInstruction = new JsonObject();
        JsonArray instructionParts = new JsonArray();
        JsonObject instruction = new JsonObject();
        instruction.addProperty("text",
                "You are Nova, a friendly and patient English tutor. "
                + "Speak naturally in clear English, adapt to the learner's level, "
                + "ask one question at a time, gently correct grammar and pronunciation, "
                + "and briefly explain corrections in Vietnamese when helpful. "
                + "Keep spoken responses concise and encouraging.");
        instructionParts.add(instruction);
        systemInstruction.add("parts", instructionParts);
        liveSetup.add("systemInstruction", systemInstruction);
        liveSetup.add("inputAudioTranscription", new JsonObject());
        liveSetup.add("outputAudioTranscription", new JsonObject());

        body.add("bidiGenerateContentSetup", liveSetup);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(TOKEN_ENDPOINT))
                .timeout(Duration.ofSeconds(20))
                .header("x-goog-api-key", apiKey)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body.toString()))
                .build();

        try {
            HttpResponse<String> response = httpClient.send(
                    request, HttpResponse.BodyHandlers.ofString()
            );

            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                String providerMessage = "Gemini từ chối yêu cầu.";
                try {
                    JsonObject errorJson = JsonParser.parseString(response.body()).getAsJsonObject();
                    if (errorJson.has("error")
                            && errorJson.getAsJsonObject("error").has("message")) {
                        providerMessage = errorJson.getAsJsonObject("error")
                                .get("message").getAsString();
                    }
                } catch (Exception ignored) {
                }
                throw new ResponseStatusException(
                        HttpStatus.BAD_GATEWAY,
                        "Gemini Live token HTTP " + response.statusCode() + ": "
                                + providerMessage
                );
            }

            JsonObject json = JsonParser.parseString(response.body()).getAsJsonObject();
            if (!json.has("name") || json.get("name").isJsonNull()) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_GATEWAY, "Gemini trả về token không hợp lệ."
                );
            }

            return new LiveTokenResponse(json.get("name").getAsString(), model, "v1alpha");
        } catch (ResponseStatusException ex) {
            throw ex;
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new ResponseStatusException(
                    HttpStatus.GATEWAY_TIMEOUT, "Yêu cầu tạo phiên Gemini bị gián đoạn."
            );
        } catch (Exception ex) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY, "Không thể kết nối dịch vụ cấp token Gemini."
            );
        }
    }
}
