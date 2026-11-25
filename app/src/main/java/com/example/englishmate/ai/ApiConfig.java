package com.example.englishmate.ai;

public final class ApiConfig {
    private ApiConfig() { }

    // Máy ảo: 10.0.2.2 là địa chỉ máy tính nhìn từ máy ảo
    public static final String BASE_URL = "http://10.0.2.2:8080";
    // Máy thật cùng Wi-Fi: đổi thành IPv4 của laptop chạy backend (xem bằng lệnh ipconfig),
    // ví dụ "http://192.168.1.10:8080"
    public static final String LIVE_TOKEN_URL = BASE_URL + "/api/v1/ai/live/token";
    public static final String EXERCISES_URL = BASE_URL + "/api/v1/ai/exercises";
    public static final String TRANSLATE_URL = BASE_URL + "/api/v1/ai/translate";
}
