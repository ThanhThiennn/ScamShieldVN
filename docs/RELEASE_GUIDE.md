# Đóng gói Android

## Cloud Debug riêng để kiểm thử App Check

Tệp `app/build/outputs/appcheck-qa/ScamShieldVN-cloud-gemini-debug.apk` chỉ dùng trên AVD QA đã đăng ký theo [MANUAL_SETUP.md](MANUAL_SETUP.md). Bản này ký debug và dùng cùng tên gói vn.scamshield với Cloud thông thường. Khi cài bản Cloud khác, cờ Gemini có thể bị tắt. Không dùng Wipe Data và không gỡ ứng dụng để cập nhật. Không phát hành APK QA hoặc tệp CloudQa-androidTest.apk.

SHA-256 của APK ứng dụng QA sau khi xử lý lỗi dịch vụ là `89FCA283342231F5B8AD2FF8704BD1291E7AA43D3E31E60F7A63A4DC0BAC3653`. Kiểm tra lại bằng Get-FileHash sau mọi lần build.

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
2. Chạy `.\gradlew.bat -PfirebaseMode=cloud :app:assembleRelease :app:lintRelease`. Kiểm tra minSdk 26, targetSdk 37, versionName 0.5 và versionCode 4. Tăng versionCode khi cần cập nhật bản đã phân phối, phối hợp với Sơn.
3. Người chịu trách nhiệm giữ khóa dùng Android Studio, Build → Generate Signed Bundle / APK → APK → app. Chỉ tạo khóa mới khi chưa có khóa cần bảo toàn. Chọn nơi ngoài repository, đặt alias riêng, mật khẩu mạnh trong trình quản lý mật khẩu, sao lưu khóa mã hóa và hạn chế quyền. Không ghi bí mật trong Gradle, dòng lệnh hoặc chat.
4. Đảm bảo Gradle Sync của IDE dùng chế độ cloud, chọn release. Nếu IDE đang ở guest, không phát hành tệp vừa tạo. Kiểm tra kết quả bằng `apksigner verify --verbose --print-certs FILE.apk` và `aapt dump badging FILE.apk` trong Android SDK Build Tools. Xác minh package, chứng thư đã thỏa thuận và không debuggable. Chỉ cài bản đã ký lên thiết bị kiểm thử được phép.
5. Kiểm tra cold start, guest, đăng nhập bằng tài khoản thử được duyệt, OCR offline, xóa lịch sử, logout và quyền thông báo. Lưu checksum SHA-256 của đúng file phân phối. Không đưa keystore, cấu hình ký, APK hoặc JSON lên GitHub.

Tham khảo [hướng dẫn ký ứng dụng của Android](https://developer.android.com/studio/publish/app-signing).

## Kiểm tra hiện vật bàn giao

Đã kiểm tra bằng aapt và apksigner của SDK Build Tools 37.0.0. Bốn APK đúng package theo bảng, versionName 0.5, versionCode 4, minSdk 26, targetSdk 37, icon và MainActivity. Nhãn có hậu tố Khách và Demo ở hai bản tương ứng. Chỉ demo có cấu hình networkSecurityConfig riêng. Chỉ hai APK cloud có resource ID của dự án thật. Cả bốn đều tắt FamilyMessagingService. Ba APK debug có cờ debuggable và xác minh chữ ký thành công. Release không có debuggable, chưa ký. SHA256SUMS.txt trong handoff dùng kiểm tra file cục bộ.

Manifest hợp nhất có CAMERA, INTERNET, POST_NOTIFICATIONS và các quyền do SDK thêm gồm ACCESS_NETWORK_STATE, WAKE_LOCK, C2DM RECEIVE, READ_GSERVICES và quyền nội bộ cho receiver. Không có READ_SMS hay quyền đọc toàn bộ ảnh. Bản khách vẫn đóng gói thư viện Firebase dùng chung, không cấu hình dự án thật. Chưa kiểm chứng truyền tải bằng bắt gói tin.

## SHA-256 của bản tích hợp 0.5

Phiên 23/12/2026, nhánh integration/final-scamshield-vn, source ae2c809, cờ geminiReady tắt cả bốn bản, không deploy lại Rules. APK được lưu trên máy build, không nằm trong Git. Sau khi ký release cần tính lại checksum vì chữ ký thay đổi file.

```text
4AFB2D8618A72E0FECA5CA867694EF3016EFCB0A0F49A0185CBB954E3E56BDB9  ScamShieldVN-cloud-debug.apk
338A6E9D56A90BE67B85B9D966638094A7686C8DA85D4CD91D12B022F37C0CD7  ScamShieldVN-cloud-release-unsigned.apk
5229086D6E18E91D97C7DBB82C01E2DE6674585989649B37ED4E8972042EC99F  ScamShieldVN-demo-debug.apk
F8E4E7398E3FF57AA85D1E4387A9295AECECD55B3B8479840379EE50A112D683  ScamShieldVN-guest-debug.apk
```

Kiểm tra cấu hình Gradle, BuildConfig và manifest. Có bộ lọc ACTION_SEND trong cả bốn bản. Guest tắt FIRESTORE_ENABLED và LOCAL_FIREBASE. Demo bật cả hai. Cloud debug và release bật FIRESTORE_ENABLED, tắt LOCAL_FIREBASE. PUSH_ENABLED=false ở tất cả các bản. APK AndroidTest phục vụ QA có tên khác và không phân phối cho người dùng.
