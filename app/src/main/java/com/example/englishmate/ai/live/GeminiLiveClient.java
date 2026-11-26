package com.example.englishmate.ai.live;

import android.media.AudioFormat;
import android.media.AudioRecord;
import android.media.AudioTrack;
import android.media.MediaRecorder;
import android.media.AudioManager;
import android.util.Base64;
import android.util.Log;
import android.os.Handler;
import android.os.Looper;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.IOException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.WebSocket;
import okhttp3.WebSocketListener;
import okio.ByteString;

public class GeminiLiveClient {
    public interface Listener {
        void onStatus(String status);
        void onTranscript(String speaker, String text);
        void onTranscriptComplete();
        void onError(String message);
    }

    private static final String WS_BASE =
            "wss://generativelanguage.googleapis.com/ws/google.ai.generativelanguage.v1alpha."
                    + "GenerativeService.BidiGenerateContentConstrained?access_token=";

    private final Listener listener;
    private final OkHttpClient httpClient = new OkHttpClient();
    private final ExecutorService audioExecutor = Executors.newSingleThreadExecutor();
    private final AtomicBoolean recording = new AtomicBoolean(false);

    private String model = "gemini-3.8-live";
    private String accentName = "British";
    private WebSocket webSocket;
    private AudioRecord audioRecord;
    private AudioTrack audioTrack;
    private volatile boolean voiceEnabled = false;

    private static final int MIC_GAIN = 6;

    private volatile boolean setupComplete = false;
    private volatile boolean setupTimedOut = false;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private Runnable setupTimeoutRunnable;

    public GeminiLiveClient(Listener listener) {
        this.listener = listener;
    }

    public void connect(String ephemeralToken, String model, boolean uk) {
        if (model != null && !model.isBlank()) this.model = model;
        this.accentName = uk ? "British" : "American";
        Request request = new Request.Builder()
                .url(WS_BASE + java.net.URLEncoder.encode(ephemeralToken,
                        java.nio.charset.StandardCharsets.UTF_8))
                .build();

        webSocket = httpClient.newWebSocket(request, new WebSocketListener() {
            @Override
            public void onOpen(WebSocket webSocket, Response response) {
                Log.i("GeminiLiveClient", "WebSocket opened. HTTP=" + response.code());
                sendSetup(webSocket);
                listener.onStatus("Đang thiết lập phiên AI...");
            }

            @Override
            public void onMessage(WebSocket webSocket, String text) {
                Log.d("GeminiLiveClient", "Server JSON message received (" + text.length() + " chars)");
                handleServerMessage(text);
            }

            @Override
            public void onMessage(WebSocket webSocket, ByteString bytes) {
                String message = bytes.utf8();
                Log.d("GeminiLiveClient", "Server binary JSON message received (" + message.length() + " chars)");
                handleServerMessage(message);
            }

            @Override
            public void onFailure(WebSocket webSocket, Throwable t, Response response) {
                Log.e("GeminiLiveClient", "WebSocket failure", t);
                removeSetupTimeout();
                stopAudio();
                String detail = t.getMessage() == null ? "Lỗi mạng không xác định." : t.getMessage();
                if (response != null) {
                    detail += " (HTTP " + response.code() + ")";
                    try {
                        if (response.body() != null) {
                            detail += ": " + response.peekBody(2048).string();
                        }
                    } catch (IOException ignored) {
                    }
                }
                listener.onError("Kết nối Gemini thất bại: " + detail);
            }

            @Override
            public void onClosed(WebSocket webSocket, int code, String reason) {
                Log.w("GeminiLiveClient", "WebSocket closed: " + code + " / " + reason);
                removeSetupTimeout();
                stopAudio();
                if (!setupComplete && !setupTimedOut) {
                    listener.onError("Gemini đã đóng kết nối trước khi hoàn tất thiết lập (mã "
                            + code + "): " + reason);
                } else if (!setupTimedOut) {
                    listener.onStatus("Đã ngắt kết nối");
                }
            }
        });
    }

    private void sendSetup(WebSocket socket) {
        JsonObject setup = new JsonObject();
        setup.addProperty("model", "models/" + model);
        JsonObject generationConfig = new JsonObject();
        JsonArray modalities = new JsonArray();
        modalities.add("AUDIO");
        generationConfig.add("responseModalities", modalities);
        setup.add("generationConfig", generationConfig);
        setup.add("sessionResumption", new JsonObject());

        JsonObject systemInstruction = new JsonObject();
        JsonArray parts = new JsonArray();
        JsonObject instruction = new JsonObject();
        instruction.addProperty("text",
                "You are Nova, a friendly and patient English tutor. "
                + "Speak naturally in clear English, adapt to the learner's level, "
                + "ask one question at a time, gently correct grammar and pronunciation, "
                + "and briefly explain corrections in Vietnamese when helpful. "
                + "Keep spoken responses concise and encouraging.");
        parts.add(instruction);
        systemInstruction.add("parts", parts);
        setup.add("systemInstruction", systemInstruction);
        setup.add("inputAudioTranscription", new JsonObject());
        setup.add("outputAudioTranscription", new JsonObject());

        JsonObject message = new JsonObject();
        message.add("setup", setup);
        Log.i("GeminiLiveClient", "Sending setup message for model " + model);
        socket.send(message.toString());

        setupTimedOut = false;
        setupTimeoutRunnable = () -> {
            if (!setupComplete) {
                setupTimedOut = true;
                Log.e("GeminiLiveClient", "Timed out waiting for setupComplete after 15 seconds.");
                listener.onError("Gemini chưa hoàn tất thiết lập sau 15 giây. "
                        + "Hãy thử kết nối lại; xem log GeminiLiveClient để biết phản hồi máy chủ.");
                WebSocket current = webSocket;
                if (current != null) {
                    current.close(1011, "Setup timeout");
                }
            }
        };
        mainHandler.postDelayed(setupTimeoutRunnable, 15000);
    }

    private void handleServerMessage(String raw) {
        try {
            JsonObject root = JsonParser.parseString(raw).getAsJsonObject();

            if (root.has("setupComplete")) {
                setupComplete = true;
                removeSetupTimeout();
                Log.i("GeminiLiveClient", "Gemini setupComplete received.");
                listener.onStatus("Đã kết nối • Sẵn sàng trò chuyện");
                sendText("Speak with a " + accentName + " English accent. "
                        + "Greet the learner warmly as Nova, introduce yourself as their English speaking tutor, "
                        + "and ask one simple opening question about their day. Speak in natural, concise English.");
                return;
            }

            if (root.has("error")) {
                removeSetupTimeout();
                Log.e("GeminiLiveClient", "Gemini setup error: " + root.get("error"));
                listener.onError(root.get("error").toString());
                return;
            }

            dispatchTranscription(root, "inputTranscription", "Bạn");
            dispatchTranscription(root, "outputTranscription", "Tutor Nova");

            if (!root.has("serverContent")) return;
            JsonObject content = root.getAsJsonObject("serverContent");
            dispatchTranscription(content, "inputTranscription", "Bạn");
            dispatchTranscription(content, "outputTranscription", "Tutor Nova");

            if (content.has("modelTurn")) {
                JsonArray turnParts = content.getAsJsonObject("modelTurn").getAsJsonArray("parts");
                for (int i = 0; i < turnParts.size(); i++) {
                    JsonObject part = turnParts.get(i).getAsJsonObject();
                    if (part.has("inlineData")) {
                        String encoded = part.getAsJsonObject("inlineData")
                                .get("data").getAsString();
                        if (voiceEnabled) playAudio(Base64.decode(encoded, Base64.DEFAULT));
                    }
                }
            }
            if (content.has("interrupted") && content.get("interrupted").getAsBoolean()) {
                flushPlayback();
            }
            if (content.has("turnComplete") && content.get("turnComplete").getAsBoolean()) {
                listener.onTranscriptComplete();
            }
        } catch (Exception ex) {
            listener.onError("Không đọc được phản hồi Gemini: " + ex.getMessage());
        }
    }

    private void dispatchTranscription(JsonObject source, String field, String speaker) {
        if (source == null || !source.has(field) || source.get(field).isJsonNull()) return;
        try {
            JsonObject transcription = source.getAsJsonObject(field);
            if (!transcription.has("text") || transcription.get("text").isJsonNull()) return;
            String transcript = transcription.get("text").getAsString();
            if (!transcript.isBlank()) {
                Log.i("GeminiLiveClient", speaker + " transcription received (" + transcript.length() + " chars)");
                listener.onTranscript(speaker, transcript);
            }
        } catch (Exception ex) {
            Log.w("GeminiLiveClient", "Invalid " + field + " payload: " + ex.getMessage());
        }
    }

    public void sendText(String text) {
        if (!setupComplete || webSocket == null || text == null || text.isBlank()) return;
        JsonObject realtime = new JsonObject();
        realtime.addProperty("text", text);
        JsonObject envelope = new JsonObject();
        envelope.add("realtimeInput", realtime);
        webSocket.send(envelope.toString());
    }

    public void sendImage(byte[] jpeg, String instruction) {
        if (!setupComplete || webSocket == null || jpeg == null || jpeg.length == 0) return;
        JsonObject blob = new JsonObject();
        blob.addProperty("mimeType", "image/jpeg");
        blob.addProperty("data", android.util.Base64.encodeToString(jpeg, android.util.Base64.NO_WRAP));
        JsonObject realtime = new JsonObject();
        realtime.add("video", blob);
        JsonObject envelope = new JsonObject();
        envelope.add("realtimeInput", realtime);
        webSocket.send(envelope.toString());
        sendText(instruction);
    }

    public void startMicrophone() {
        if (!setupComplete || webSocket == null || recording.get()) return;

        int minBuffer = AudioRecord.getMinBufferSize(
                16000, AudioFormat.CHANNEL_IN_MONO,
                AudioFormat.ENCODING_PCM_16BIT
        );
        if (minBuffer <= 0) {
            listener.onError("Thiết bị không hỗ trợ ghi âm 16 kHz.");
            return;
        }

        audioRecord = new AudioRecord(
                MediaRecorder.AudioSource.VOICE_RECOGNITION,
                16000,
                AudioFormat.CHANNEL_IN_MONO,
                AudioFormat.ENCODING_PCM_16BIT,
                Math.max(minBuffer, 6400)
        );

        if (audioRecord.getState() != AudioRecord.STATE_INITIALIZED) {
            listener.onError("Không thể khởi tạo microphone.");
            return;
        }

        final AudioRecord recorder = audioRecord;
        recorder.startRecording();
        if (recorder.getRecordingState() != AudioRecord.RECORDSTATE_RECORDING) {
            recorder.release();
            audioRecord = null;
            listener.onError("Microphone không bắt đầu ghi âm được.");
            return;
        }
        recording.set(true);
        Log.i("GeminiLiveClient", "Microphone recording started; source=VOICE_RECOGNITION, 16kHz mono PCM16");
        listener.onStatus("Đang nghe bạn nói...");

        audioExecutor.execute(() -> {
            byte[] buffer = new byte[3200];
            long chunksSent = 0;
            long totalBytes = 0;
            while (recording.get()) {
                int read;
                try {
                    read = recorder.read(buffer, 0, buffer.length);
                } catch (IllegalStateException released) {
                    break;
                }
                if (read > 0) {
                    int peak = 0;
                    for (int i = 0; i + 1 < read; i += 2) {
                        int sample = (short) ((buffer[i] & 0xff) | (buffer[i + 1] << 8));
                        peak = Math.max(peak, Math.abs(sample));
                    }

                    for (int i = 0; i + 1 < read; i += 2) {
                        int sample = (short) ((buffer[i] & 0xff) | (buffer[i + 1] << 8));
                        sample = Math.max(-32768, Math.min(32767, sample * MIC_GAIN));
                        buffer[i] = (byte) (sample & 0xff);
                        buffer[i + 1] = (byte) ((sample >> 8) & 0xff);
                    }
                    WebSocket socket = webSocket;
                    if (socket != null && recording.get()) {
                        byte[] chunk = new byte[read];
                        System.arraycopy(buffer, 0, chunk, 0, read);
                        JsonObject blob = new JsonObject();
                        blob.addProperty("data", Base64.encodeToString(chunk, Base64.NO_WRAP));
                        blob.addProperty("mimeType", "audio/pcm;rate=16000");
                        JsonObject realtime = new JsonObject();
                        realtime.add("audio", blob);
                        JsonObject envelope = new JsonObject();
                        envelope.add("realtimeInput", realtime);
                        boolean queued = socket.send(envelope.toString());
                        chunksSent++;
                        totalBytes += read;
                        if (chunksSent == 1 || chunksSent % 20 == 0) {
                            Log.i("GeminiLiveClient", "Mic chunks=" + chunksSent
                                    + ", bytes=" + totalBytes + ", rawPeak=" + peak + ", sentPeak~" + Math.min(32767, peak * MIC_GAIN)
                                    + ", websocketQueued=" + queued);
                        }
                    }
                } else if (read < 0) {
                    Log.e("GeminiLiveClient", "AudioRecord.read failed: " + read);
                    mainHandler.post(() -> listener.onError(
                            "Không đọc được âm thanh từ microphone (AudioRecord: " + read + ")."));
                    break;
                }
            }
            Log.i("GeminiLiveClient", "Microphone loop ended; chunksSent=" + chunksSent
                    + ", totalBytes=" + totalBytes);
        });
    }

    public void stopMicrophone() {
        WebSocket socket = webSocket;
        if (socket != null && setupComplete) {
            JsonObject realtime = new JsonObject();
            realtime.addProperty("audioStreamEnd", true);
            JsonObject envelope = new JsonObject();
            envelope.add("realtimeInput", realtime);
            socket.send(envelope.toString());
        }
        stopRecording();
        listener.onStatus("Đã tạm dừng microphone");
    }

    public void setVoiceEnabled(boolean enabled) {
        voiceEnabled = enabled;
        if (!enabled) flushPlayback();
    }

    private void playAudio(byte[] pcm) {
        synchronized (this) {
            if (audioTrack == null) {
                int minBuffer = AudioTrack.getMinBufferSize(
                        24000, AudioFormat.CHANNEL_OUT_MONO,
                        AudioFormat.ENCODING_PCM_16BIT
                );
                audioTrack = new AudioTrack(
                        AudioManager.STREAM_MUSIC,
                        24000,
                        AudioFormat.CHANNEL_OUT_MONO,
                        AudioFormat.ENCODING_PCM_16BIT,
                        Math.max(minBuffer, 8192),
                        AudioTrack.MODE_STREAM
                );
                audioTrack.play();
            }
            audioTrack.write(pcm, 0, pcm.length);
        }
    }

    private void stopRecording() {
        recording.set(false);
        AudioRecord recorder = audioRecord;
        audioRecord = null;
        if (recorder != null) {
            try {
                recorder.stop();
            } catch (Exception ignored) {
            }
            try {
                recorder.release();
            } catch (Exception ignored) {
            }
        }
    }

    private void flushPlayback() {
        synchronized (this) {
            if (audioTrack != null) {
                try {
                    audioTrack.pause();
                    audioTrack.flush();
                    audioTrack.play();
                } catch (Exception ignored) {
                }
            }
        }
    }

    private void stopAudio() {
        stopRecording();
        synchronized (this) {
            if (audioTrack != null) {
                try {
                    audioTrack.stop();
                    audioTrack.release();
                } catch (Exception ignored) {
                }
                audioTrack = null;
            }
        }
    }

    private void removeSetupTimeout() {
        if (setupTimeoutRunnable != null) {
            mainHandler.removeCallbacks(setupTimeoutRunnable);
            setupTimeoutRunnable = null;
        }
    }

    public void close() {
        removeSetupTimeout();
        stopAudio();
        setupComplete = false;
        if (webSocket != null) {
            webSocket.close(1000, "User ended session");
            webSocket = null;
        }
        audioExecutor.shutdownNow();
        httpClient.dispatcher().executorService().shutdown();
    }
}
