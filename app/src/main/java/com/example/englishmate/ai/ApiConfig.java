package com.example.englishmate.ai;

public final class ApiConfig {
    private ApiConfig() { }

    // Máy ảo: 10.0.2.2 là địa chỉ máy tính nhìn từ máy ảo
    // Máy thật: 127.0.0.1
    public static final String BASE_URL = "http://127.0.0.1:8080";
    public static final String LIVE_TOKEN_URL = BASE_URL + "/api/v1/ai/live/token";
    public static final String EXERCISES_URL = BASE_URL + "/api/v1/ai/exercises";
    public static final String TRANSLATE_URL = BASE_URL + "/api/v1/ai/translate";
    public static final String AGENT_STEP_URL = BASE_URL + "/api/v1/ai/agent/step";
    public static final String WRITING_EVALUATE_URL = BASE_URL + "/api/v1/ai/writing/evaluate";
}