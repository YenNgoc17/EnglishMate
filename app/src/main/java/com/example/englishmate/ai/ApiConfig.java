package com.example.englishmate.ai;

public final class ApiConfig {
    private ApiConfig() { }

    public static final String BASE_URL = "http://10.206.190.172:8080";

    public static final String LIVE_TOKEN_URL = BASE_URL + "/api/v1/ai/live/token";
    public static final String EXERCISES_URL = BASE_URL + "/api/v1/ai/exercises";
    public static final String TRANSLATE_URL = BASE_URL + "/api/v1/ai/translate";
}
