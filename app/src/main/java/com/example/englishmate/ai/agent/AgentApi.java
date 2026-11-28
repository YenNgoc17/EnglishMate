package com.example.englishmate.ai.agent;

import com.example.englishmate.ai.ApiConfig;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

/**
 * Gọi 1 "bước" của agent trên backend Spring Boot: gửi toàn bộ hội thoại (định dạng Gemini
 * `contents`), nhận về 1 lượt trả lời của model — hoặc là văn bản, hoặc là yêu cầu gọi tool.
 */
public class AgentApi {
    private static final MediaType JSON = MediaType.parse("application/json; charset=utf-8");
    private final OkHttpClient client = new OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .build();

    /** @return đối tượng `content` của model ({role, parts[]}); phải được thêm NGUYÊN VẸN vào hội thoại. */
    public JsonObject step(JsonArray contents) throws IOException {
        JsonObject payload = new JsonObject();
        payload.add("contents", contents);
        Request request = new Request.Builder().url(ApiConfig.AGENT_STEP_URL)
                .post(RequestBody.create(payload.toString(), JSON)).build();
        try (Response response = client.newCall(request).execute()) {
            String body = response.body() == null ? "" : response.body().string();
            if (!response.isSuccessful()) {
                String msg = "";
                try {
                    JsonObject err = JsonParser.parseString(body).getAsJsonObject();
                    if (err.has("message")) msg = " " + err.get("message").getAsString();
                } catch (Exception ignored) { }
                throw new IOException("Agent lỗi (HTTP " + response.code() + ")." + msg);
            }
            JsonObject json = JsonParser.parseString(body).getAsJsonObject();
            if (!json.has("content") || !json.get("content").isJsonObject())
                throw new IOException("Agent không trả về nội dung.");
            return json.getAsJsonObject("content");
        }
    }
}