package com.example.englishmate.ai.live;

import com.example.englishmate.ai.ApiConfig;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class LiveTokenProvider {
    public static class LiveToken {
        public final String token;
        public final String model;

        LiveToken(String token, String model) {
            this.token = token;
            this.model = model;
        }
    }

    private final OkHttpClient client = new OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .build();

    public LiveToken requestToken() throws IOException {
        Request request = new Request.Builder()
                .url(ApiConfig.LIVE_TOKEN_URL)
                .post(RequestBody.create(new byte[0], null))
                .build();

        try (Response response = client.newCall(request).execute()) {
            String body = response.body() == null ? "" : response.body().string();
            if (!response.isSuccessful()) {
                throw new IOException(readMessage(body,
                        "Không thể cấp Gemini Live token (HTTP " + response.code() + ")."));
            }
            JsonObject json = JsonParser.parseString(body).getAsJsonObject();
            if (!json.has("token") || json.get("token").isJsonNull()) {
                throw new IOException("Backend không trả về token hợp lệ.");
            }
            String model = json.has("model") && !json.get("model").isJsonNull()
                    ? json.get("model").getAsString() : "gemini-3.8-live";
            return new LiveToken(json.get("token").getAsString(), model);
        }
    }

    private static String readMessage(String body, String fallback) {
        try {
            JsonObject error = JsonParser.parseString(body).getAsJsonObject();
            if (error.has("message")) return error.get("message").getAsString();
        } catch (Exception ignored) { }
        return fallback;
    }
}
