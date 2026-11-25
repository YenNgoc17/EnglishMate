# EnglishMate - AI Tutor & Bài tập AI (phần của Hiền)

## Kiến trúc
- Android xin **token tạm** từ Spring Boot, rồi nối thẳng Gemini Live bằng WebSocket (key thật không bao giờ nằm trong app).
- Bài tập và bản dịch đi qua backend: app -> Spring Boot -> Gemini (`generateContent`).
- Model dùng (đã đối chiếu với trang model của Google): Live = `gemini-3.8-live`, văn bản = `gemini-3.6-flash`.
  Đổi bằng biến môi trường `GEMINI_LIVE_MODEL`, `GEMINI_TEXT_MODEL`. App lấy tên model Live từ backend nên không phải sửa code Android.

## Chạy backend (PowerShell)
```powershell
cd D:\EnglishMate_final\backend -> cd backend
$env:GEMINI_API_KEY = "KEY_MOI_TAO"
.\gradlew.bat bootRun
```
Không ghi key vào code, Gradle, resource Android hay Git. Key đã lộ trong ảnh chụp thì phải xóa và tạo key mới.

## Endpoint
| Method | Đường dẫn | Việc |
|---|---|---|
| GET | `/api/v1/ai/health` | Kiểm tra backend sống, đã có key chưa |
| POST | `/api/v1/ai/live/token` | Cấp token tạm 1 lần dùng cho Gemini Live |
| POST | `/api/v1/ai/exercises` | Sinh bài trắc nghiệm `{topic, level A1/B1/B2/C1, type, count 5/10/15/20, focusMistakes}` |
| POST | `/api/v1/ai/translate` | Dịch Anh -> Việt `{text}` (thẻ Tutor Nova) |

Lỗi trả về dạng JSON có trường `message` (Spring `server.error.include-message=always`); app hiển thị nguyên văn.

## Android: địa chỉ backend
Chỉ sửa ở `app/src/main/java/com/example/englishmate/ai/ApiConfig.java`:
- Máy ảo Android Studio: `http://10.0.2.2:8080` (mặc định).
- Máy thật: `http://<IPv4 của laptop>:8080` (lấy bằng `ipconfig`), cùng Wi-Fi, cho Java qua Windows Firewall (cổng 8080).
- Kiểm tra nhanh trên trình duyệt điện thoại: `http://<IP>:8080/api/v1/ai/health`.
`127.0.0.1` trên điện thoại/máy ảo là chính thiết bị đó, không phải laptop.

## Kiểm thử thủ công
1. `GET /api/v1/ai/health` -> `geminiConfigured: true`.
2. `POST /api/v1/ai/exercises` với `count: 5` -> đúng 5 câu, mỗi câu 4 đáp án, `correctIndex` 0-3.
3. Gửi `count: 7` hoặc `level: "Z9"` -> HTTP 400 kèm `message`.
4. Chạy backend KHÔNG đặt key -> 503 "Backend chưa được cấu hình GEMINI_API_KEY".
5. App: mở AI Tutor -> bấm micro -> cho quyền -> nghe Nova chào, thấy chữ + bản dịch.
6. App: tắt backend rồi bấm micro/tạo bài tập -> thấy thông báo lỗi, app không crash.
7. App: tạo 5 câu, làm hết, xem kết quả, thử "Ôn lại câu sai".
Mic và âm thanh realtime chỉ thử đúng trên **máy thật**.

## Giới hạn đã biết (ghi vào báo cáo)
- `/live/token` và các endpoint chưa xác thực người dùng (cần xác minh Firebase ID token ở backend khi lên production).
- Cleartext HTTP chỉ dùng cho demo local; production phải dùng HTTPS.
- Bài tập AI chưa lưu vào lịch sử Tiến độ (Room); 3 định dạng bài ngoài trắc nghiệm, quét ảnh bằng camera chưa làm.
- Khi Gemini hết hạn mức, backend trả bộ câu hỏi ngữ pháp dự phòng (tiêu đề ghi rõ "chế độ dự phòng"), không cá nhân hóa theo chủ đề.
- Giọng UK/US do model tự điều chỉnh theo yêu cầu bằng lời, không phải thiết lập giọng cố định.
