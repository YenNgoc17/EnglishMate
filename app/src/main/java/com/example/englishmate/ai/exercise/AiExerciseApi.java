package com.example.englishmate.ai.exercise;

import com.example.englishmate.ai.ApiConfig;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import java.util.concurrent.TimeUnit;

public class AiExerciseApi {
    private static final String URL = ApiConfig.EXERCISES_URL;
    private static final MediaType JSON = MediaType.parse("application/json; charset=utf-8");
    private final OkHttpClient client = new OkHttpClient.Builder()
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(100, TimeUnit.SECONDS)
            .callTimeout(110, TimeUnit.SECONDS)
            .build();
    private final Gson gson = new Gson();

    public AiExercise generate(String topic, String level, String type, String format,
                               int count, boolean focusMistakes,
                               java.util.List<String> weakItems) throws IOException {
        JsonObject payload = new JsonObject();
        payload.addProperty("topic", topic);
        payload.addProperty("level", level);
        payload.addProperty("type", type);
        payload.addProperty("format", format);
        payload.addProperty("count", count);
        payload.addProperty("focusMistakes", focusMistakes);
        com.google.gson.JsonArray weak = new com.google.gson.JsonArray();
        if (weakItems != null) for (String w : weakItems) weak.add(w);
        payload.add("weakItems", weak);

        Request request = new Request.Builder().url(URL)
                .post(RequestBody.create(payload.toString(), JSON)).build();
        try (Response response = client.newCall(request).execute()) {
            if (response.body() == null) throw new IOException("Backend không trả về dữ liệu.");
            String body = response.body().string();
            if (!response.isSuccessful()) {
                String message = "Không thể tạo bài tập (HTTP " + response.code() + ").";
                try {
                    JsonObject error = JsonParser.parseString(body).getAsJsonObject();
                    if (error.has("message")) message = error.get("message").getAsString();
                    else if (error.has("detail")) message = error.get("detail").getAsString();
                } catch (Exception ignored) { }
                throw new IOException(message);
            }
            AiExercise result = gson.fromJson(body, AiExercise.class);
            if (result == null || result.questions == null || result.questions.isEmpty())
                throw new IOException("AI chưa tạo được câu hỏi hợp lệ.");
            return result;
        }
    }
}
