# Đóng gói Android

## APK bàn giao

Thư mục `app/build/outputs/handoff/` là bản sao cục bộ, bị bỏ qua bởi Git. Sao lưu riêng trước khi clean. Không dùng các APK androidTest trong thư mục tests để trình diễn.

| Tệp | Package | Phạm vi |
|---|---|---|
| ScamShieldVN-guest-debug.apk | vn.scamshield.guest | Chạy cục bộ trên điện thoại thử |
| ScamShieldVN-demo-debug.apk | vn.scamshield.demo | AVD nối Auth và Firestore Emulator |
| ScamShieldVN-cloud-debug.apk | vn.scamshield | Auth thật và Firestore (default), không dùng làm nơi nhập báo cáo mẫu |
| ScamShieldVN-cloud-release-unsigned.apk | vn.scamshield | Chưa ký. Không cài trực tiếp |

Các chế độ là thuộc tính Gradle với hai build type debug và release. Hãy sao chép APK từng lần trước khi build chế độ khác, kiểm tra output-metadata.json. Demo không có release. Firestore cloud đã bật sau khi xác minh release Rules. Cờ -PfirestoreReady=false cho bản Auth riêng. Không bật FCM. Không chia sẻ file cấu hình riêng, khóa ký hay APK Cloud công khai.

## Kiểm tra và ký khi nhóm quyết định phát hành

1. Dùng đúng project, nhánh đã review, kiểm tra `-PfirebaseMode=cloud` và thông tin trong [Firebase](FIREBASE_SETUP.md). Package thật trùng bản cũ, không cài thử lên thiết bị còn dữ liệu cần giữ. Nếu đã có khóa phát hành, cần cùng khóa để cập nhật ứng dụng.
2. Chạy `.\gradlew.bat -PfirebaseMode=cloud :app:assembleRelease :app:lintRelease`. Kiểm tra minSdk 26, targetSdk 37, versionName 0.3 và versionCode 2. Tăng versionCode khi cần cập nhật bản đã phân phối, phối hợp với Sơn.
3. Người chịu trách nhiệm giữ khóa dùng Android Studio, Build → Generate Signed Bundle / APK → APK → app. Chỉ tạo khóa mới khi chưa có khóa cần bảo toàn. Chọn nơi ngoài repository, đặt alias riêng, mật khẩu mạnh trong trình quản lý mật khẩu, sao lưu khóa mã hóa và hạn chế quyền. Không ghi bí mật trong Gradle, dòng lệnh hoặc chat.
4. Đảm bảo Gradle Sync của IDE dùng chế độ cloud, chọn release. Nếu IDE đang ở guest, không phát hành tệp vừa tạo. Kiểm tra kết quả bằng `apksigner verify --verbose --print-certs FILE.apk` và `aapt dump badging FILE.apk` trong Android SDK Build Tools. Xác minh package, chứng thư đã thỏa thuận và không debuggable. Chỉ cài bản đã ký lên thiết bị kiểm thử được phép.
5. Kiểm tra cold start, guest, đăng nhập bằng tài khoản thử được duyệt, OCR offline, xóa lịch sử, logout và quyền thông báo. Lưu checksum SHA-256 của đúng file phân phối. Không đưa keystore, cấu hình ký, APK hoặc JSON lên GitHub.

Tham khảo [hướng dẫn ký ứng dụng của Android](https://developer.android.com/studio/publish/app-signing).

## Kiểm tra hiện vật bàn giao

Đã kiểm tra bằng aapt và apksigner của SDK Build Tools 37.0.0. Bốn APK đúng package theo bảng, versionName 0.3, versionCode 2, minSdk 26, targetSdk 37, icon và MainActivity. Nhãn có hậu tố Khách và Demo ở hai bản tương ứng. Chỉ demo có cấu hình networkSecurityConfig riêng. Chỉ hai APK cloud có resource ID của dự án thật. Cả bốn đều tắt FamilyMessagingService. Ba APK debug có cờ debuggable và xác minh chữ ký thành công. Release không có debuggable, chưa ký. SHA256SUMS.txt trong handoff dùng kiểm tra file cục bộ.

Manifest hợp nhất có CAMERA, INTERNET, POST_NOTIFICATIONS và các quyền do SDK thêm gồm ACCESS_NETWORK_STATE, WAKE_LOCK, C2DM RECEIVE, READ_GSERVICES và quyền nội bộ cho receiver. Không có READ_SMS hay quyền đọc toàn bộ ảnh. Bản khách vẫn đóng gói thư viện Firebase dùng chung, không cấu hình dự án thật. Chưa kiểm chứng truyền tải bằng bắt gói tin.

## SHA-256 lần đóng gói sau triển khai Rules

Phiên 22/12/2026, source cập nhật cấu hình cloud. APK được lưu trên máy build, không nằm trong Git. Sau khi ký release cần tính lại checksum vì chữ ký thay đổi file.

```text
98FAE3A93906B293E8296E5D05EE95E177C4E2C20A551BDB4AF78A8595E579B4  ScamShieldVN-cloud-debug.apk
43135C3597A12AF0DC4102564EB3954D9A0805F0D5E48C558BD81BA00CB98540  ScamShieldVN-cloud-release-unsigned.apk
3CFB0B2798A75B95321C966BC4116929455157755241FD731A1BE0AC6A858C67  ScamShieldVN-demo-debug.apk
9BE4A8BE3B3D53B6F6BE764F1CCD155A386407A10498DB912668553537567E1E  ScamShieldVN-guest-debug.apk
```

Cờ đã kiểm tra trong BuildConfig. Guest tắt FIRESTORE_ENABLED và LOCAL_FIREBASE. Demo bật cả hai. Cloud debug và release bật FIRESTORE_ENABLED, tắt LOCAL_FIREBASE. PUSH_ENABLED=false ở tất cả các bản. APK AndroidTest phục vụ QA có tên khác và không phân phối cho người dùng.
