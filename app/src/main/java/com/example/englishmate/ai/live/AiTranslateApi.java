package com.example.englishmate.ai.live;

import com.example.englishmate.ai.ApiConfig;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class AiTranslateApi {
    private static final MediaType JSON = MediaType.parse("application/json; charset=utf-8");
    private final OkHttpClient client = new OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .build();

    public String translate(String text) throws IOException {
        JsonObject payload = new JsonObject();
        payload.addProperty("text", text);
        Request request = new Request.Builder().url(ApiConfig.TRANSLATE_URL)
                .post(RequestBody.create(payload.toString(), JSON)).build();
        try (Response response = client.newCall(request).execute()) {
            String body = response.body() == null ? "" : response.body().string();
            if (!response.isSuccessful()) throw new IOException("Không dịch được (HTTP " + response.code() + ").");
            JsonObject json = JsonParser.parseString(body).getAsJsonObject();
            if (!json.has("translation") || json.get("translation").isJsonNull())
                throw new IOException("Bản dịch trống.");
            return json.get("translation").getAsString();
        }
    }
}
