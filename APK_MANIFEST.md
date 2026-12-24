# APK thử nội bộ ScamShield VN 0.7 · versionCode 6

Nhánh feature/verified-services-20261224 từ af65c96. Ứng dụng 347fe97 và 3811b8b. SDK tối thiểu 26, SDK đích 37. Bộ đóng gói riêng HANDOFF_0_7, không kèm khóa ký. Ba bản Debug dùng khóa phát triển. Cloud Release chưa ký nên chưa thể cài trực tiếp.

| APK | Package | Byte | SHA-256 |
|---|---|---:|---|
| ScamShieldVN-guest-debug.apk | vn.scamshield.guest | 92808706 | BECB9B1ED5E2123E0939213FB982449C06A07BC6628EB2867EA48762A52C59B2 |
| ScamShieldVN-demo-debug.apk | vn.scamshield.demo | 92809190 | 7F55CFFB7BAE84E85FA7C56FA20209B6A9E24B18D916F7537FAF484891483E1D |
| ScamShieldVN-cloud-debug.apk | vn.scamshield | 94538187 | 1E5F70575AE4DE35339AE0D296EA674B61E0176B518EF5FA6C0CDB484588A0F5 |
| ScamShieldVN-cloud-release-unsigned.apk | vn.scamshield | 85582439 | 2F708F3F52BCE3AE9B048099C177BA744AF75F00CAB1B96659507AF494F9099A |

Guest ngoại tuyến. Demo cần Emulator demo-scamshield-vn cho các chức năng tài khoản. Cloud dùng cấu hình Firebase hiện có, thiếu Web client Google và cấu hình Meta nên khóa hai nút OAuth. Không bật gửi FCM nền, không có tra cứu Safe Browsing thật trong ứng dụng. Gemini thật do chủ dự án kiểm tra riêng. Đối chiếu chứng thư Debug, SHA-1 và Meta Key Hash theo SOCIAL_AUTH_SETUP.md.

Mỗi khi cập nhật cấu hình OAuth phải build và nghiệm thu lại bản Cloud, tạo checksum mới. Không cài đè dữ liệu cá nhân để thử nghiệm.
