# EnglishMate

Ứng dụng học tiếng Anh trên Android (Java + XML, Room, Firebase, Spring Boot, Gemini).

## Chức năng
- Đăng ký, đăng nhập, quên mật khẩu, hồ sơ cá nhân (Firebase Authentication + Cloud Firestore)
- Từ vựng: tìm kiếm, lọc theo chủ đề và loại từ, bookmark, đánh dấu đã thuộc, phát âm (TextToSpeech), CRUD từ cá nhân (Room)
- Ngữ pháp: danh sách bài, chi tiết, đánh dấu hoàn thành
- Quiz: chọn đáp án, chấm điểm, xem đáp án và giải thích, lịch sử làm bài
- Tiến độ: thống kê, lịch sử, đồng bộ bản tóm tắt lên Firestore
- AI Tutor: hội thoại giọng nói với Gemini Live; bài tập AI do backend tạo

## Kiến trúc
Android App -> Repository -> Room (dữ liệu cục bộ)
Android App -> Firebase (tài khoản, hồ sơ, tóm tắt tiến độ)
Android App -> Spring Boot backend -> Gemini API (key chỉ nằm ở backend)

## Chạy backend
Cần JDK 25. Trong PowerShell:

    cd backend
    $env:GEMINI_API_KEY = "<key Gemini của bạn>"
    .\gradlew.bat bootRun

Hoặc chạy `run_backend.bat` ở thư mục gốc. Không commit API key lên GitHub.
Danh sách endpoint và cách kiểm thử: xem `backend/README_AI_LIVE.md`.

## Chạy app
1. Mở thư mục gốc bằng Android Studio.
2. Đảm bảo có `app/google-services.json` của project Firebase.
3. Chạy bản **debug** (bản release không cho phép HTTP thường).
4. Địa chỉ backend sửa tại `app/src/main/java/com/example/englishmate/ai/ApiConfig.java`:
    - Máy ảo: `http://10.0.2.2:8080` (mặc định)
    - Máy thật cùng Wi-Fi: `http://<IPv4 của laptop>:8080` và mở cổng 8080 trên firewall

## Hạn chế đã biết
- Backend chưa xác thực người dùng (cần kiểm tra Firebase ID token khi triển khai thật).
- Dữ liệu học trong Room là dữ liệu cục bộ của thiết bị và bị xóa khi đăng xuất; Firestore chỉ lưu bản tóm tắt tiến độ.
- Bookmark hiện chỉ áp dụng cho từ vựng; bài tập AI chưa lưu vào lịch sử Tiến độ.

## Thành viên
| Thành viên | Phụ trách |
|---|---|
| Thùy Dương | Tài khoản, hồ sơ |
| Kim Ngân | Từ vựng |
| Quỳnh Như | Danh mục học, ngữ pháp, bài kiểm tra |
| Hiền | AI Tutor, bài tập AI, backend |
| Yến Ngọc | Trang chủ, tiến độ, tích hợp |
