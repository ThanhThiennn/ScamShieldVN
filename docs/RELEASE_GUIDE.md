# Đóng gói Android

**Dùng [manifest Nhóm 11 tại be3adfa](../APK_MANIFEST.md) cho bản mới.** Release chưa ký. Lệnh testReleaseUnitTest cần `-Pandroid.onlyEnableUnitTestForTheTestedBuildType=false`. Các SHA dưới đây thuộc bản cũ d296083. Giữ hướng dẫn ký và cách xác minh nhưng không dùng APK QA bật Gemini. Dừng thử nghiệm AI theo quyết định của chủ dự án.

## Lịch sử Cloud Debug riêng để kiểm thử App Check

Tệp `app/build/outputs/appcheck-qa/ScamShieldVN-cloud-gemini-debug.apk` chỉ dùng trên AVD QA đã đăng ký theo [MANUAL_SETUP.md](MANUAL_SETUP.md). Bản này ký debug và dùng cùng tên gói vn.scamshield với Cloud thông thường. Khi cài bản Cloud khác, cờ Gemini có thể bị tắt. Không dùng Wipe Data và không gỡ ứng dụng để cập nhật. Không phát hành APK QA hoặc tệp CloudQa-androidTest.apk.

SHA-256 của APK ứng dụng QA sau khi xử lý lỗi dịch vụ là `1B7D0370913C5809306D46AFA631FB276A846D46A612549B58EE78411EB7B32A`. Kiểm tra lại bằng Get-FileHash sau mọi lần build.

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

Xem [checklist chi tiết cho sideload, SHA-256 và Play Integrity](DEVICE_AND_INTEGRITY.md). Bản Release luôn đặt GEMINI_ENABLED=false, PUSH_ENABLED=false và LOCAL_FIREBASE=false. Bộ APK chuẩn không cần debug token. Không tái sử dụng chữ ký debug làm khóa phát hành.

Hiện chưa bật minify hay resource shrinking và chưa có quy tắc ProGuard riêng. Bản chưa ký chưa qua kiểm thử thiết bị với R8. Không coi việc rút gọn mã là cách bảo vệ khóa. Trước khi phân phối chính thức, đánh giá trên nhánh riêng theo [Android App Optimization](https://developer.android.com/topic/performance/app-optimization/enable-app-optimization). Bật đồng thời tối ưu mã và tài nguyên ở Release, dùng proguard-android-optimize.txt và consumer rules của các thư viện. Kiểm tra APK đã ký với Room migration, ML Kit, serializer JSON, CameraX, Auth và Firestore. Chỉ bổ sung keep rule cho lỗi tái hiện được. Lưu mapping theo bản phát hành ở nơi giới hạn truy cập. Chưa có số đo chênh lệch dung lượng hoặc khởi động sau tối ưu.

1. Dùng đúng project, nhánh đã review, kiểm tra `-PfirebaseMode=cloud` và thông tin trong [Firebase](FIREBASE_SETUP.md). Package thật trùng bản cũ, không cài thử lên thiết bị còn dữ liệu cần giữ. Nếu đã có khóa phát hành, cần cùng khóa để cập nhật ứng dụng.
2. Chạy `.\gradlew.bat -PfirebaseMode=cloud :app:assembleRelease :app:lintRelease`. Kiểm tra minSdk 26, targetSdk 37, versionName 0.5 và versionCode 4. Tăng versionCode khi cần cập nhật bản đã phân phối, phối hợp với Sơn.
3. Người chịu trách nhiệm giữ khóa dùng Android Studio, Build → Generate Signed Bundle / APK → APK → app. Chỉ tạo khóa mới khi chưa có khóa cần bảo toàn. Chọn nơi ngoài repository, đặt alias riêng, mật khẩu mạnh trong trình quản lý mật khẩu, sao lưu khóa mã hóa và hạn chế quyền. Không ghi bí mật trong Gradle, dòng lệnh hoặc chat.
4. Đảm bảo Gradle Sync của IDE dùng chế độ cloud, chọn release. Nếu IDE đang ở guest, không phát hành tệp vừa tạo. Kiểm tra kết quả bằng `apksigner verify --verbose --print-certs FILE.apk` và `aapt dump badging FILE.apk` trong Android SDK Build Tools. Xác minh package, chứng thư đã thỏa thuận và không debuggable. Chỉ cài bản đã ký lên thiết bị kiểm thử được phép.
5. Kiểm tra cold start, guest, đăng nhập bằng tài khoản thử được duyệt, OCR offline, xóa lịch sử, logout và quyền thông báo. Lưu checksum SHA-256 của đúng file phân phối. Không đưa keystore, cấu hình ký, APK hoặc JSON lên GitHub.

Tham khảo [hướng dẫn ký ứng dụng của Android](https://developer.android.com/studio/publish/app-signing).

## Kiểm tra hiện vật bàn giao

Đã kiểm tra bằng aapt và apksigner của SDK Build Tools 37.0.0. Bốn APK đúng package theo bảng, versionName 0.5, versionCode 4, minSdk 26, targetSdk 37, icon và MainActivity. Nhãn có hậu tố Khách và Demo ở hai bản tương ứng. Guest và Cloud trỏ đến network_security.xml cấm HTTP. Chỉ Demo trỏ đến local_firebase_network.xml cho phép hai host Emulator. Chỉ hai APK cloud có resource ID của dự án thật. Cả bốn đều tắt FamilyMessagingService. Ba APK debug có cờ debuggable và xác minh chữ ký thành công. Release không có debuggable, chưa ký. SHA256SUMS.txt trong handoff dùng kiểm tra file cục bộ.

Manifest hợp nhất có CAMERA, INTERNET, POST_NOTIFICATIONS và các quyền do SDK thêm gồm ACCESS_NETWORK_STATE, WAKE_LOCK, C2DM RECEIVE, READ_GSERVICES và quyền nội bộ cho receiver. Không có READ_SMS hay quyền đọc toàn bộ ảnh. Bản khách vẫn đóng gói thư viện Firebase dùng chung, không cấu hình dự án thật. Chưa kiểm chứng truyền tải bằng bắt gói tin.

## SHA-256 của bản tích hợp 0.5

Phiên 23/12/2026, nhánh integration/final-scamshield-vn, source d296083, cờ geminiReady tắt cả bốn bản, không deploy lại Rules. APK được lưu trên máy build, không nằm trong Git. Sau khi ký release cần tính lại checksum vì chữ ký thay đổi file.

```text
F0E7AB44334313DD87FF1620ADA79B74945A83F540FBC99E16E12B68A3CD29BE  ScamShieldVN-cloud-debug.apk
5C7712552CF5C8FEA910F4FCE1E66A6FA354985605B5AAC19C1FA10487464DB7  ScamShieldVN-cloud-release-unsigned.apk
62E4AD97130D95501F1B077986F97F6A855D67B46B85126CF53DF617B131EA84  ScamShieldVN-demo-debug.apk
52016DDEF939312D7E8C89A2B59369AB3526395CDA79AA5D878A688B84849CBA  ScamShieldVN-guest-debug.apk
```

Kiểm tra cấu hình Gradle, BuildConfig và manifest. Có bộ lọc ACTION_SEND trong cả bốn bản. Guest tắt FIRESTORE_ENABLED và LOCAL_FIREBASE. Demo bật cả hai. Cloud debug và release bật FIRESTORE_ENABLED, tắt LOCAL_FIREBASE. PUSH_ENABLED=false ở tất cả các bản. APK AndroidTest phục vụ QA có tên khác và không phân phối cho người dùng.
