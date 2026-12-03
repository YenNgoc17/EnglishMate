package com.example.englishmate.ai;

public final class ApiConfig {
    private ApiConfig() { }

    // Android Emulator: 10.0.2.2 trỏ về máy tính đang chạy Spring Boot.
    // Điện thoại thật: thay bằng IP LAN của máy tính, ví dụ http://192.168.1.10:8080.
    // Không dùng 127.0.0.1 trên Android vì đó là chính thiết bị Android.
    public static final String BASE_URL = "http://127.0.0.1:8080";
    public static final String LIVE_TOKEN_URL = BASE_URL + "/api/v1/ai/live/token";
    public static final String EXERCISES_URL = BASE_URL + "/api/v1/ai/exercises";
    public static final String TRANSLATE_URL = BASE_URL + "/api/v1/ai/translate";
    public static final String AGENT_STEP_URL = BASE_URL + "/api/v1/ai/agent/step";
    public static final String WRITING_EVALUATE_URL = BASE_URL + "/api/v1/ai/writing/evaluate";
}