# APK ScamShield VN 0.5 · versionCode 4

## Nguồn và nơi nhận

Mã ứng dụng được kiểm thử ở fcaba0a, bao gồm aa93efa. Các commit tiếp theo trong PR #5 chỉ dành cho công cụ kiểm thử và tài liệu. Đối chiếu bằng git diff fcaba0a HEAD -- app/src/main app/build.gradle.kts gradle và kiểm tra riêng thay đổi test ở app/src/androidTest. Ma trận bên dưới là bằng chứng **trước merge**. APK kiểm thử ở app/build/outputs/final-qa/ trên máy build. Không đưa APK và cấu hình riêng vào Git.

Bộ bàn giao cuối cùng ở D:\ScamShieldVN\ScamShieldVN\app\build\outputs\handoff\. Dùng **APK_MANIFEST.md và SHA256SUMS.txt trong cùng thư mục với APK** để xác định SHA main thực tế và kiểm tra file. Khi nhận mã qua GitHub, tra [PR #5](https://github.com/ThanhThiennn/ScamShieldVN/pull/5) để xác nhận merge và mã nguồn. Bản dựng lại có thể khác byte do công cụ và chữ ký. Không suy từ tên tệp ra nguồn hay trạng thái ký.

## Có chữ ký Debug, chỉ dùng kiểm thử

| Tệp | Package | SHA-256 tham chiếu fcaba0a |
|---|---|---|
| ScamShieldVN-guest-debug.apk | vn.scamshield.guest | DB4CD42EFC1821A2721334F38F52487CD535C54CE9B2B2C0DAF394EC5F5DD2A8 |
| ScamShieldVN-demo-debug.apk | vn.scamshield.demo | E05CFB883B4886C3C3FD0202740086DCD27C7ABE7B0957284C98B5F6D7DB8124 |
| ScamShieldVN-cloud-debug.apk | vn.scamshield | 4215D0BB41FF4B6646881FE2836492E4A7E2693E07B63F21694A879880B2D9C6 |

## Release chưa ký, không cài trực tiếp

ScamShieldVN-cloud-release-unsigned.apk, vn.scamshield, SHA-256 tham chiếu fcaba0a `5087E339E3913F27B26B09CD55CD37FB03F1F02F5D72AD1DA6944F536987F76A`. Không có cấu hình ký release hoặc keystore được cấu hình trong kho. Xem [quy trình ký](docs/DEVICE_AND_INTEGRITY.md). Sau ký phải xác minh lại chứng thư và checksum. Không dùng debug key, không cài đè khi chữ ký không tương thích.

## Kiểm tra trước khi cài

Android API 26 trở lên, target 37. Dùng python tools/qa/verify_apks.py THU_MUC trên Windows cho đúng bốn tệp 0.5, công cụ ghi lại SHA256SUMS.txt sau khi xác minh. Để đối chiếu tệp nhận được, dùng Get-FileHash trước và giữ bản checksum gốc ở nơi tin cậy. Guest không có dự án cloud, Demo chỉ dùng Emulator và Cloud dùng đúng scamshieldvn-mmb. Cả bốn tắt Gemini và FCM nền. Không triển khai thêm tài nguyên. Xem [kiểm thử thực tế](PROGRESS.md).
