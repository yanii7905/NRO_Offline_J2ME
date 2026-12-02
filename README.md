# Ngọc Rồng Yanii — hướng dẫn nhanh

Project dùng J2ME Loader làm engine để đóng gói game JAR thành APK Android.

## Chuẩn bị

- Cài JDK 21 và Android Studio (để cài Android SDK/NDK).
- Giải nén project, mở terminal tại thư mục `J2ME-Loader-master` — nơi có `gradlew.bat`.
- Đảm bảo JAR game có tên và nằm đúng đường dẫn:

```text
app/libs/Ngoc_Rong_Offline_Yanii_v1.0.jar
```

Lần build đầu cần Internet để Gradle tải các plugin và thư viện. Nếu thiếu SDK/NDK, mở project bằng Android Studio và cài các gói được yêu cầu.

## Build

Chạy lệnh từ thư mục project:

**Windows (PowerShell):**

```bat
.\build-yanii.bat
```

**Linux/macOS:**

```bash
chmod +x gradlew build-yanii.sh
./build-yanii.sh
```

Có thể gọi Gradle trực tiếp:

```powershell
.\gradlew.bat :app:assembleMidletDebug
```

Để chạy unit tests, lint và các bước kiểm tra của project:

```powershell
.\gradlew.bat check
```

APK đầu ra:

```text
app/build/outputs/apk/midlet/debug/Ngoc_Rong_Offline_Yanii-1.0.0-debug.apk
```

## Cài và chơi

Chép APK sang thiết bị Android, mở file để cài đặt và cho phép cài ứng dụng từ nguồn đó nếu Android hỏi. Sau khi cài, mở **Ngọc Rồng**.

Khi đã vào màn chơi, chạm nút tăng tốc bên dưới nút chat để chọn tốc độ từ `1.00x` đến `5.00x`, theo nấc `0.25x`; xác nhận lựa chọn để áp dụng.

## Thay JAR hoặc xử lý lỗi

- Khi thay game JAR, dùng đúng tên file và đường dẫn ở mục **Chuẩn bị**, rồi build lại. JAR đã instrument được sinh trong quá trình build; không cần sửa thủ công.
- Nếu báo thiếu JAR, kiểm tra lại tên file và vị trí.
- Nếu không thấy APK, chỉ lấy file sau khi Gradle báo `BUILD SUCCESSFUL`, tại đường dẫn đầu ra phía trên.
- Nếu lỗi Java hoặc thiếu SDK/NDK, kiểm tra JDK 21 và cài các thành phần Android SDK/NDK mà Gradle yêu cầu.
