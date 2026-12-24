# ScamShield VN 0.8 · versionCode 7 · nội bộ

Android minSdk 26, targetSdk 37. Cloud Release unsigned chưa thể cài. Ba APK Debug sử dụng chữ ký phát triển. Kiểm tra lại SHA bằng SHA256SUMS.txt và kiểm tra chứng thư theo MANUAL_SETUP_CHECKLIST.md. SHA-256 tệp APK khác SHA-256 chứng thư ký.

| Tệp | Package | Byte | SHA-256 |
|---|---|---:|---|
| ScamShieldVN-guest-debug.apk | vn.scamshield.guest | 92808706 | 4EB9E53AC70D39B8F50D5AB71A38C8799264EA024D49EE9D6AF94EA0D9D421D9 |
| ScamShieldVN-demo-debug.apk | vn.scamshield.demo | 92809198 | 1AEE78D623AA3BC5D57F44BAE4E8C7A265EDFFD0E1D7179D7C3BB53412A4FA28 |
| ScamShieldVN-cloud-debug.apk | vn.scamshield | 94554575 | BCD15AD0FA33464AC711BF80CA14DC8A18220F62B65D612372530B2EF50C3B73 |
| ScamShieldVN-cloud-release-unsigned.apk | vn.scamshield | 85598711 | E8662001B9416419F9C26F404A9A12A416A8908FD3FB548AB45B5D02A8C22FE8 |

Guest chạy offline. Demo dùng Emulator qua 10.0.2.2. Cloud có thể truy cập dịch vụ thật, không dùng để ghi mẫu vào production. Không có chứng thư phát hành được cấp phép. APK cũ không tự nhận cấu hình OAuth sau khi sửa Console.

## Đối chiếu kích thước

| Tệp | 0.7 (byte) | 0.8 (byte) | Chênh lệch |
|---|---:|---:|---:|
| ScamShieldVN-guest-debug.apk | 92808706 | 92808706 | +0 |
| ScamShieldVN-demo-debug.apk | 92809190 | 92809198 | +8 |
| ScamShieldVN-cloud-debug.apk | 94538187 | 94554575 | +16388 |
| ScamShieldVN-cloud-release-unsigned.apk | 85582439 | 85598711 | +16272 |
