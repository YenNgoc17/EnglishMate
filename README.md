# EnglishMate

EnglishMate là ứng dụng học tiếng Anh trên nền tảng Android, được xây dựng bằng Java và XML. Ứng dụng hỗ trợ người học trau dồi từ vựng, ngữ pháp, luyện tập qua bài kiểm tra, luyện kỹ năng và tương tác với các tính năng AI như gia sư hội thoại, bài tập do AI tạo và trợ lý học tập thông minh.

## 1. Công nghệ sử dụng

- **Android:** Java, XML, Android Studio.
- **Cơ sở dữ liệu cục bộ:** Room Database (trên nền SQLite).
- **Chia sẻ dữ liệu:** Content Provider.
- **Xác thực và lưu trữ đám mây:** Firebase Authentication, Cloud Firestore.
- **Backend:** Spring Boot.
- **AI:** Gemini API (hội thoại giọng nói, tạo bài tập, dịch, chấm bài viết và AI Agent với function calling).

## 2. Các chức năng chính

- **Tài khoản:** Đăng ký, đăng nhập, quên mật khẩu và quản lý hồ sơ cá nhân.
- **Từ vựng:** Tra cứu, tìm kiếm, lọc theo chủ đề, đánh dấu yêu thích, đánh dấu từ đã thuộc, phát âm và quản lý từ vựng cá nhân (thêm, sửa, xoá).
- **Ngữ pháp:** Học các bài ngữ pháp từ trình độ A1 đến B1, bao gồm công thức, cách dùng, ví dụ và lỗi thường gặp.
- **Bài kiểm tra:** Làm quiz từ vựng và ngữ pháp, luyện đề theo trình độ, chấm điểm, xem đáp án và giải thích.
- **Luyện kỹ năng:** Luyện nghe, đọc, viết; bài viết có thể gửi cho AI để nhận xét.
- **AI Tutor:**
    - *Luyện hội thoại với Nova:* trò chuyện tiếng Anh với gia sư AI bằng giọng nói hoặc văn bản, có góp ý ngữ pháp và bản dịch.
    - *Bài tập do AI tạo:* chọn chủ đề, trình độ và số câu để AI tạo bộ câu hỏi trắc nghiệm.
    - *Trợ lý học tập thông minh (AI Agent):* trợ lý tự xem tiến độ, lịch sử làm bài và kho từ vựng của người dùng, sau đó gợi ý và thực hiện các thao tác như chọn từ cần ôn, đánh dấu yêu thích, thêm từ mới (xem mục 4).
- **Tiến độ học tập:** Theo dõi kết quả học tập và lịch sử làm bài. Toàn bộ dữ liệu học (từ đã thuộc, từ yêu thích, từ tự thêm, bài đã hoàn thành, lịch sử làm bài) được đồng bộ lên Firestore theo từng tài khoản, tự lưu khi đăng xuất hoặc rời app và tự khôi phục khi đăng nhập lại, kể cả trên thiết bị khác.
- **Điều khoản và Chính sách:** Hiển thị nội dung điều khoản sử dụng và chính sách của ứng dụng.

## 3. Cấu trúc và kiến trúc hệ thống

Ứng dụng được tổ chức theo hướng phân chia giao diện, xử lý nghiệp vụ và dữ liệu.

- **Android App:** Giao diện và các chức năng dành cho người dùng.
- **Repository:** Trung gian xử lý và quản lý dữ liệu.
- **Room Database:** Lưu trữ dữ liệu học tập trên thiết bị (từ vựng, bài học, câu hỏi, lịch sử làm bài).
- **Content Provider:** Cung cấp dữ liệu học tập qua giao diện chuẩn của Android, được dùng bởi AI Agent và có thể được ứng dụng khác truy cập khi có quyền.
- **Firebase:** Quản lý tài khoản và lưu bản sao dữ liệu học của từng người dùng (`FullSyncManager`).
- **Spring Boot Backend:** Tiếp nhận yêu cầu từ ứng dụng và kết nối với Gemini API.

Luồng kết nối AI:

`Android App → Spring Boot Backend → Gemini API`

API Key của Gemini được cấu hình ở phía backend, không đặt trực tiếp trong mã nguồn Android.

Các lớp dữ liệu và dịch vụ trong ứng dụng:

| Lớp | Công nghệ | Vai trò |
|---|---|---|
| Dữ liệu cục bộ | Room (SQLite) | Từ vựng, ngữ pháp, quiz, lịch sử làm bài; có thêm, sửa, xoá |
| Chia sẻ dữ liệu | Content Provider | Truy cập từ vựng, lịch sử và thống kê qua `ContentResolver` |
| Dữ liệu đám mây | Firebase Auth, Firestore | Tài khoản; sao lưu và khôi phục dữ liệu học theo từng người dùng |
| Dịch vụ phía server | Spring Boot | Tạo bài tập, dịch, chấm bài viết, cấp token hội thoại, AI Agent |
| Trí tuệ nhân tạo | Gemini API | Hội thoại giọng nói, sinh nội dung, function calling |

## 4. Content Provider và AI Agent

### 4.1. Content Provider

Lớp `EnglishMateProvider` (thư mục `data/provider`) chia sẻ dữ liệu học tập qua authority `com.example.englishmate.provider`:

| URI | Thao tác | Nội dung |
|---|---|---|
| `content://com.example.englishmate.provider/words` | query, insert, update, delete | Toàn bộ từ vựng |
| `content://com.example.englishmate.provider/words/{id}` | query, update, delete | Một từ vựng |
| `content://com.example.englishmate.provider/words/bookmarked` | query | Các từ đã đánh dấu yêu thích |
| `content://com.example.englishmate.provider/history` | query | Lịch sử làm bài (chỉ đọc) |
| `content://com.example.englishmate.provider/stats` | query | Thống kê tiến độ (chỉ đọc) |

Có thể thêm tham số `?limit=N` để giới hạn số dòng trả về.

Quy tắc an toàn:

- Quyền đọc `com.example.englishmate.permission.READ_DATA` (mức `normal`); quyền ghi `com.example.englishmate.permission.WRITE_DATA` (mức `signature`, chỉ ứng dụng cùng chữ ký mới ghi được).
- Chỉ cho phép xoá từ do người dùng tự thêm, không xoá kho từ vựng gốc.
- Tên cột và `sortOrder` được kiểm tra theo danh sách cho phép để tránh chèn SQL.
- Hằng số URI và tên cột nằm trong `EnglishMateContract`.

Ví dụ đọc các từ đã đánh dấu yêu thích:

```java
Cursor c = getContentResolver().query(
        EnglishMateContract.Words.BOOKMARKED_URI,
        new String[]{"word", "meaning"}, null, null, "word ASC");
```

Ứng dụng khác muốn đọc dữ liệu cần khai báo `<uses-permission android:name="com.example.englishmate.permission.READ_DATA"/>` và, trên Android 11 trở lên, khai báo `<queries>` cho provider này.

### 4.2. AI Agent (Trợ lý học tập thông minh)

AI Agent khác với hội thoại thông thường ở chỗ nó **tự quyết định gọi công cụ** để đọc và thay đổi dữ liệu thật của người dùng, rồi mới trả lời. Mở tab **AI Tutor** và chọn **Trợ lý học tập thông minh** để sử dụng.

Vòng lặp hoạt động:

1. Ứng dụng gửi hội thoại đến backend (`POST /api/v1/ai/agent/step`).
2. Backend gắn lời nhắc hệ thống và danh sách công cụ, rồi gọi Gemini (function calling).
3. Nếu Gemini yêu cầu gọi công cụ, ứng dụng thực thi công cụ trên thiết bị thông qua `ContentResolver` và `EnglishMateProvider`, sau đó gửi kết quả trở lại backend.
4. Quá trình lặp lại cho đến khi Gemini trả lời bằng văn bản (tối đa 8 vòng để tránh lặp vô hạn).

Các công cụ của agent:

| Công cụ | Chức năng |
|---|---|
| `get_learning_stats` | Xem tiến độ tổng quan: số từ đã thuộc, bài học đã hoàn thành, điểm trung bình |
| `search_words` | Tìm từ trong sổ từ theo từ khoá, chủ đề, yêu thích, chưa thuộc |
| `get_quiz_history` | Xem các lần làm bài gần đây và điểm số |
| `add_word` | Thêm từ mới vào sổ từ |
| `set_bookmark` | Đánh dấu hoặc bỏ đánh dấu yêu thích |
| `mark_word_learned` | Đánh dấu từ đã thuộc hoặc chưa thuộc |

Ví dụ yêu cầu: "Hãy phân tích điểm yếu của mình", "Chọn 5 từ mình chưa thuộc để ôn hôm nay và đánh dấu yêu thích", "Thêm từ 'resilient' vào sổ từ của mình". Giao diện hiển thị từng công cụ mà agent đang sử dụng.

Các thao tác thay đổi dữ liệu (`add_word`, `set_bookmark`, `mark_word_learned`) chỉ được thực hiện khi người dùng yêu cầu. Lời nhắc hệ thống và danh sách công cụ nằm ở backend (`AiAgentService`); phần thực thi công cụ nằm ở ứng dụng (`AgentTools`).

### 4.3. Chế độ Admin (một tài khoản dùng được cả Người học và Admin)

Một email có thể dùng ở 2 chế độ và chuyển qua lại bất cứ lúc nào, miễn là tài khoản đó được cấp quyền Admin trên Firebase.

| Tài khoản | Hành vi |
|---|---|
| Có custom claim `admin: true` | Thẻ "Quyền quản trị" xuất hiện trong tab **Hồ sơ**; bấm **Chuyển sang chế độ Admin** để vào giao diện quản trị. Trong Admin có nút **Chuyển sang chế độ Người học** (tab Tổng quan và tab Tài khoản). App nhớ chế độ dùng lần cuối cho từng tài khoản. |
| Không có claim | Chỉ dùng được chế độ Người học, không thấy thẻ quản trị và không vào được `AdminMainActivity`. |

Giao diện Admin (`ui/admin`): **Tổng quan** (thống kê người dùng, phân bố trình độ, người dùng mới nhất), **Người dùng** (tìm, sửa, xoá dữ liệu), **Tài khoản** (chuyển chế độ, cài đặt, đăng xuất).

Quyền được kiểm tra ở 3 lớp: `AdminMode`/`AuthManager.checkAdmin()` khi vào chế độ Admin, `AdminMainActivity` mỗi lần mở, và `firestore.rules` ở phía server (trường `role` trong hồ sơ không được tin).

Cấp quyền Admin (chạy một lần bằng Firebase Admin SDK, ví dụ Node.js):

```js
const admin = require("firebase-admin");
admin.initializeApp({ credential: admin.credential.cert(require("./serviceAccountKey.json")) });
admin.auth().getUserByEmail("email@cua-ban.com")
  .then(u => admin.auth().setCustomUserClaims(u.uid, { admin: true }));
// Thu hồi: setCustomUserClaims(uid, { admin: false })  hoặc  null
```

Claim mới có hiệu lực sau khi token được làm mới: nút trong Hồ sơ tự hỏi lại server, hoặc đăng xuất rồi đăng nhập lại.

## 5. Hướng dẫn cài đặt và chạy ứng dụng

### 5.1. Chuẩn bị môi trường

Cần chuẩn bị:

- Android Studio.
- Android SDK và máy ảo Android hoặc thiết bị Android thật.
- Project Firebase đã cấu hình.
- Gemini API Key.
- Java JDK tương thích với cấu hình backend (backend khai báo JDK 25 trong `backend/build.gradle`).

### 5.2. Cấu hình Firebase

1. Mở Firebase Console và chọn project Firebase của nhóm.
2. Tải file `google-services.json`.
3. Đặt file vào thư mục:

   `app/google-services.json`

4. Kiểm tra cấu hình Firebase Authentication và Cloud Firestore trước khi chạy ứng dụng. Quy tắc bảo mật Firestore của project nằm ở `app/firestore.rules` (mỗi người dùng chỉ đọc và ghi được dữ liệu của chính mình).

### 5.3. Lấy Gemini API Key

1. Truy cập: https://aistudio.google.com/app/api-keys
2. Tạo hoặc lấy Gemini API Key.
3. Sao chép API Key để sử dụng khi khởi động backend.

Lưu ý: API Key hợp lệ có dạng bắt đầu bằng `AIzaSy...`. Không sử dụng nhầm mã khác và không chia sẻ API Key công khai.

### 5.4. Khởi động Backend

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

Hoặc chạy nhanh bằng file `run_backend.bat` ở thư mục gốc (file sẽ hỏi API Key nếu chưa cấu hình).

**Bước 5: Kiểm tra Backend**

Chờ đến khi Terminal hiển thị thông báo:

```text
Started BackendApplication
```

Khi đó, backend đã khởi động và sử dụng cổng `8080`. Có thể kiểm tra nhanh bằng cách mở `http://localhost:8080/api/v1/ai/health`.

Lưu ý: Giữ cửa sổ Terminal đang chạy backend trong suốt quá trình sử dụng các chức năng cần kết nối AI.

Các endpoint của backend:

| Endpoint | Chức năng |
|---|---|
| `GET /api/v1/ai/health` | Kiểm tra backend hoạt động |
| `POST /api/v1/ai/exercises` | Tạo bài tập trắc nghiệm |
| `POST /api/v1/ai/translate` | Dịch văn bản sang tiếng Việt |
| `POST /api/v1/ai/writing/evaluate` | Nhận xét bài viết |
| `POST /api/v1/ai/live/token` | Cấp token cho hội thoại giọng nói |
| `POST /api/v1/ai/agent/step` | Một bước của AI Agent (function calling) |

## 6. Cấu hình địa chỉ Backend trong Android

Mở file:

`app/src/main/java/com/example/englishmate/ai/ApiConfig.java`

### 6.1. Chạy trên máy ảo Android Emulator

Đặt:

```java
public static final String BASE_URL = "http://10.0.2.2:8080";
```

Địa chỉ `10.0.2.2` được sử dụng để máy ảo Android truy cập backend đang chạy trên máy tính.

### 6.2. Chạy trên điện thoại thật

**Bước 1:** Trong `ApiConfig.java`, đặt:

```java
public static final String BASE_URL = "http://127.0.0.1:8080";
```

**Bước 2:** Kết nối điện thoại với máy tính và bật USB Debugging.

**Bước 3:** Mở một Terminal PowerShell mới và chạy:

```powershell
& "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe" reverse tcp:8080 tcp:8080
```

**Bước 4:** Chọn thiết bị điện thoại trong Android Studio và nhấn Run để chạy ứng dụng.

Lưu ý: Nếu rút cáp hoặc kết nối lại điện thoại, cần chạy lại lệnh `adb reverse` để thiết lập kết nối.

## 7. Chạy ứng dụng

1. Mở project EnglishMate bằng Android Studio.
2. Kiểm tra Gradle Sync và cấu hình Firebase.
3. Khởi động backend nếu muốn sử dụng các chức năng AI cần kết nối server.
4. Chọn máy ảo hoặc thiết bị Android thật.
5. Nhấn **Run** để cài đặt và khởi chạy ứng dụng.

Gợi ý kiểm tra nhanh Content Provider và AI Agent:

1. Đăng nhập, vào tab **AI Tutor** và mở **Trợ lý học tập thông minh**.
2. Chọn gợi ý **Phân tích điểm yếu của mình**: agent sẽ lần lượt gọi các công cụ xem thống kê và lịch sử làm bài rồi đưa ra nhận xét.
3. Yêu cầu **Thêm từ 'resilient' vào sổ từ**, sau đó vào mục từ vựng cá nhân để thấy từ vừa được thêm.

## 8. Lưu ý khi sử dụng và phát triển

- Không đưa Gemini API Key thật vào mã nguồn hoặc đẩy API Key lên GitHub.
- Không chia sẻ file chứa thông tin bí mật của Firebase hoặc các dịch vụ bên ngoài.
- Backend cần được khởi động trước khi sử dụng các chức năng yêu cầu kết nối AI (AI Tutor, bài tập AI, trợ lý học tập, nhận xét bài viết).
- Địa chỉ BASE_URL cần được cấu hình phù hợp với môi trường chạy.
- Dữ liệu học tập cục bộ được quản lý thông qua Room Database. Khi đăng xuất, ứng dụng lưu toàn bộ dữ liệu học lên Firestore (`users/{uid}/progress/data`) rồi mới xoá dữ liệu trong máy; khi đăng nhập lại, dữ liệu được khôi phục về Room. Lịch sử làm bài chỉ lưu tối đa 300 lần gần nhất; bản nháp bài viết và tiến độ bài tập AI (lưu bằng SharedPreferences) chưa được đồng bộ.
- Backend hiện chưa có xác thực cho các endpoint AI, chỉ nên chạy trong môi trường phát triển.

## 9. Thành viên thực hiện

| Thành viên | Công việc phụ trách |
|---|---|
| Thùy Dương | Tài khoản và hồ sơ cá nhân |
| Kim Ngân | Chức năng từ vựng |
| Quỳnh Như | Danh mục học, ngữ pháp và bài kiểm tra |
| Hiền | AI Tutor, bài tập AI và Backend |
| Yến Ngọc | Trang chủ, tiến độ học tập và tích hợp |

## 10. Tài liệu tham khảo

- Google AI Studio: https://aistudio.google.com/
- Firebase Documentation: https://firebase.google.com/docs
- Android Developers: https://developer.android.com/
- Content Provider: https://developer.android.com/guide/topics/providers/content-providers
- Room: https://developer.android.com/training/data-storage/room
- Gemini API Function Calling: https://ai.google.dev/gemini-api/docs/function-calling
- Spring Boot Documentation: https://docs.spring.io/spring-boot/index.html
- British Council LearnEnglish – Grammar: https://learnenglish.britishcouncil.org/free-resources/grammar
- Cambridge Dictionary – English Grammar Today: https://dictionary.cambridge.org/grammar/british-grammar/