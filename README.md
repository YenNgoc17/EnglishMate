# EnglishMate

EnglishMate là ứng dụng học tiếng Anh trên nền tảng Android, được xây dựng bằng Java và XML. Ứng dụng hỗ trợ người học trau dồi từ vựng, ngữ pháp, luyện tập qua bài kiểm tra và tương tác với AI Tutor.

## 1. Công nghệ sử dụng

- **Android:** Java, XML, Android Studio.
- **Cơ sở dữ liệu cục bộ:** Room Database.
- **Xác thực và lưu trữ:** Firebase Authentication, Cloud Firestore.
- **Backend:** Spring Boot.
- **AI:** Gemini API.

## 2. Các chức năng chính

- **Tài khoản:** Đăng ký, đăng nhập, quên mật khẩu và quản lý hồ sơ cá nhân.
- **Từ vựng:** Tra cứu, tìm kiếm, lọc theo chủ đề, đánh dấu yêu thích, đánh dấu từ đã thuộc và phát âm.
- **Ngữ pháp:** Học các bài ngữ pháp từ trình độ A1 đến B1, bao gồm công thức, cách dùng, ví dụ và lỗi thường gặp.
- **Bài kiểm tra:** Làm quiz từ vựng và ngữ pháp, chấm điểm, xem đáp án và giải thích.
- **AI Tutor:** Hỗ trợ học tiếng Anh và tương tác với AI thông qua Gemini.
- **Điều khoản và Chính sách:** Hiển thị nội dung điều khoản sử dụng và chính sách của ứng dụng.
- **Tiến độ học tập:** Theo dõi kết quả học tập và lịch sử làm bài.

## 3. Cấu trúc và kiến trúc hệ thống

Ứng dụng được tổ chức theo hướng phân chia giao diện, xử lý nghiệp vụ và dữ liệu.

- **Android App:** Giao diện và các chức năng dành cho người dùng.
- **Repository:** Trung gian xử lý và quản lý dữ liệu.
- **Room Database:** Lưu trữ dữ liệu học tập trên thiết bị.
- **Firebase:** Quản lý tài khoản, hồ sơ và thông tin tiến độ được đồng bộ.
- **Spring Boot Backend:** Tiếp nhận yêu cầu từ ứng dụng và kết nối với Gemini API.

Luồng kết nối AI:

`Android App → Spring Boot Backend → Gemini API`

API Key của Gemini được cấu hình ở phía backend, không đặt trực tiếp trong mã nguồn Android.

## 4. Hướng dẫn cài đặt và chạy ứng dụng

### 4.1. Chuẩn bị môi trường

Cần chuẩn bị:

- Android Studio.
- Android SDK và máy ảo Android hoặc thiết bị Android thật.
- Project Firebase đã cấu hình.
- Gemini API Key.
- Java JDK tương thích với cấu hình backend.

### 4.2. Cấu hình Firebase

1. Mở Firebase Console và chọn project Firebase của nhóm.
2. Tải file `google-services.json`.
3. Đặt file vào thư mục:

   `app/google-services.json`

4. Kiểm tra cấu hình Firebase Authentication và Cloud Firestore trước khi chạy ứng dụng.

### 4.3. Lấy Gemini API Key

1. Truy cập: https://aistudio.google.com/app/api-keys
2. Tạo hoặc lấy Gemini API Key.
3. Sao chép API Key để sử dụng khi khởi động backend.

Lưu ý: API Key hợp lệ có dạng bắt đầu bằng `AIzaSy...`. Không sử dụng nhầm mã khác và không chia sẻ API Key công khai.

### 4.4. Khởi động Backend

**Bước 1: Mở Terminal trong Android Studio**

Đảm bảo Terminal đang ở thư mục gốc của project EnglishMate.

**Bước 2: Cấu hình Java từ Android Studio**

Chạy lệnh PowerShell:

```powershell
$jbr = Split-Path (Split-Path (Get-Process studio64).Path)
$env:JAVA_HOME = "$jbr\jbr"
```

**Bước 3: Cấu hình Gemini API Key**

Thay `AIzaSy...` bằng API Key của bạn:

```powershell
$env:GEMINI_API_KEY = "AIzaSy..."
```

**Bước 4: Chạy Backend**

```powershell
.\backend\gradlew.bat -p backend bootRun "-Dorg.gradle.java.installations.paths=$env:JAVA_HOME" "-Dorg.gradle.java.installations.auto-download=false"
```

**Bước 5: Kiểm tra Backend**

Chờ đến khi Terminal hiển thị thông báo:

```text
Started BackendApplication
```

Khi đó, backend đã khởi động và sử dụng cổng `8080`.

Lưu ý: Giữ cửa sổ Terminal đang chạy backend trong suốt quá trình sử dụng các chức năng cần kết nối AI.

## 5. Cấu hình địa chỉ Backend trong Android

Mở file:

`app/src/main/java/com/example/englishmate/ai/ApiConfig.java`

### 5.1. Chạy trên máy ảo Android Emulator

Sử dụng địa chỉ:

```java
//http://10.0.2.2:8080
```

Địa chỉ `10.0.2.2` được sử dụng để máy ảo Android truy cập backend đang chạy trên máy tính.

### 5.2. Chạy trên điện thoại thật

**Bước 1:** Trong `ApiConfig.java`, thay địa chỉ BASE_URL thành:

```java
//http://127.0.0.1:8080
```

**Bước 2:** Kết nối điện thoại với máy tính và bật USB Debugging.

**Bước 3:** Mở một Terminal PowerShell mới và chạy:

```powershell
& "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe" reverse tcp:8080 tcp:8080
```

**Bước 4:** Chọn thiết bị điện thoại trong Android Studio và nhấn Run để chạy ứng dụng.

Lưu ý: Nếu rút cáp hoặc kết nối lại điện thoại, cần chạy lại lệnh `adb reverse` để thiết lập kết nối.

## 6. Chạy ứng dụng

1. Mở project EnglishMate bằng Android Studio.
2. Kiểm tra Gradle Sync và cấu hình Firebase.
3. Khởi động backend nếu muốn sử dụng các chức năng AI cần kết nối server.
4. Chọn máy ảo hoặc thiết bị Android thật.
5. Nhấn **Run** để cài đặt và khởi chạy ứng dụng.

## 7. Lưu ý khi sử dụng và phát triển

- Không đưa Gemini API Key thật vào mã nguồn hoặc đẩy API Key lên GitHub.
- Không chia sẻ file chứa thông tin bí mật của Firebase hoặc các dịch vụ bên ngoài.
- Backend cần được khởi động trước khi sử dụng các chức năng yêu cầu kết nối AI.
- Địa chỉ BASE_URL cần được cấu hình phù hợp với môi trường chạy.
- Dữ liệu học tập cục bộ được quản lý thông qua Room Database.

## 8. Thành viên thực hiện

| Thành viên | Công việc phụ trách |
|---|---|
| Thùy Dương | Tài khoản và hồ sơ cá nhân |
| Kim Ngân | Chức năng từ vựng |
| Quỳnh Như | Danh mục học, ngữ pháp và bài kiểm tra |
| Hiền | AI Tutor, bài tập AI và Backend |
| Yến Ngọc | Trang chủ, tiến độ học tập và tích hợp |

## 9. Tài liệu tham khảo

- Google AI Studio: https://aistudio.google.com/
- Firebase Documentation: https://firebase.google.com/docs
- Android Developers: https://developer.android.com/
- Spring Boot Documentation: https://docs.spring.io/spring-boot/index.html
- British Council LearnEnglish – Grammar: https://learnenglish.britishcouncil.org/free-resources/grammar
- Cambridge Dictionary – English Grammar Today: https://dictionary.cambridge.org/grammar/british-grammar/
