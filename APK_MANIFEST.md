# Bản thử nội bộ ScamShield VN 0.6 · 24/12/2026

Mã ứng dụng c2b0586 trên feature/verified-services-20261224, kế thừa 6f4d620. versionCode 5, minSdk 26, targetSdk 37. Bản 0.5 nằm riêng trong FINAL_SUBMISSION. Không cài hạ cấp trên tệp Room v3.

| Tệp | Package | Byte | SHA-256 |
|---|---|---:|---|
| ScamShieldVN-guest-debug.apk | vn.scamshield.guest | 92775934 | 502EEC551996B2E770149B943C6E4B1E4C1433E763C8F1CE8F6890AAEAAF54EB |
| ScamShieldVN-demo-debug.apk | vn.scamshield.demo | 92776422 | 0CB9483A3FD9A5353514007937CAB0DEF6EA5D246A2C2873D93BE86862370F5B |
| ScamShieldVN-cloud-debug.apk | vn.scamshield | 92778430 | E05B34B38A3CC3F2322B6E30B77428ACF9AAB2E41D981CF7704B3258914AB937 |
| ScamShieldVN-cloud-release-unsigned.apk | vn.scamshield | 84142070 | A878181ED2B8A126EAEDEAE5130B6EBBE62626FD33807D829940446E9EEE4991 |

Ba Debug có chữ ký phát triển hợp lệ và đã cài trên Android Emulator API 36, mã băm tệp cài khớp. Cloud Release chưa ký, không cài trực tiếp. Công cụ tools/qa/verify_apks.py kiểm tra CRC, package, phiên bản, quyền, chữ ký, môi trường và provider.

- Guest không khởi tạo Firebase, không gọi Google AI.
- Demo kết nối Firebase Emulator. Chức năng Gemini trên giao diện là mô phỏng tại thiết bị. Cache chia sẻ chỉ được thử bằng instrumentation riêng.
- Cloud Debug nội bộ dùng -PfirebaseMode=cloud -PgeminiReady=true -PcloudQa=true. Không phát hành công khai. Chưa nghiệm thu lượt gọi thật. Cờ QA chỉ thêm nguồn thử vào APK instrumentation, không đóng gói lớp thử vào APK sản phẩm.
- Cloud Release tắt Gemini và dùng Play Integrity. Push nền tắt ở cả bốn bản. Không đưa khóa ký, thông tin xác thực máy chủ hoặc file cấu hình gốc vào bộ bàn giao.

---

## Lịch sử 0.5 · tệp nằm trong FINAL_SUBMISSION

# ScamShield VN 0.5 · Nhóm 11 · 24/12/2026

Mã nguồn ứng dụng tại `be3adfa9b2ed8752b7f2a8cf9ec8e8f2f80a72aa` trên nhánh `completion/final-20261224`. Các commit tài liệu tiếp theo không thay đổi APK. Cả bốn bản dùng versionCode 4, minSdk 26 và targetSdk 37. Gemini và gửi FCM nền đều tắt.

| Tệp | Package | Ký | Byte | SHA-256 |
|---|---|---|---:|---|
| `ScamShieldVN-guest-debug.apk` | vn.scamshield.guest | Debug | 92786648 | `EA6ADD351BB071A3C72C60F92986283697760F92DEF3215F9D2926DB71084D34` |
| `ScamShieldVN-demo-debug.apk` | vn.scamshield.demo | Debug | 92743654 | `FDAFA7C6F9F664E5BA28B1CC397386656579C693274161F6842734DC8E4505FF` |
| `ScamShieldVN-cloud-debug.apk` | vn.scamshield | Debug | 92745662 | `9F0A4ABE32383543DC240815DC7907E9D6CF74799E1379251318049E2F3A23A0` |
| `ScamShieldVN-cloud-release-unsigned.apk` | vn.scamshield | Chưa ký | 84125686 | `BC9B9B59826E90E4FAF9ABB3DC20E193087267DB549485116FEE681B06F8AE96` |

Kết quả kiểm tra bằng aapt, apksigner và tools/qa/verify_apks.py xác nhận package, phiên bản, quyền, cờ debuggable, tính toàn vẹn ZIP, cấu hình Firebase và provider theo loại bản dựng. Ba bản Debug cài được trên AVD API 36 và có SHA-256 sau cài khớp bảng trên. Release chưa ký, không cài trực tiếp. Chưa có khóa phát hành chính thức. Sau khi ký bằng khóa của nhóm phải tính lại SHA-256, kiểm tra chứng thư và nghiệm thu trên máy riêng.

Guest dùng ngoại tuyến. Demo chỉ dành cho Auth và Firestore Emulator. Cloud có kết nối thật, không dùng để tạo phiếu mẫu. Khi nhận bộ nộp, so từng tệp bằng Get-FileHash với SHA256SUMS.txt đi kèm. Không chạy lại công cụ ghi checksum vào bản nhận trước khi đối chiếu. Không cài đè bản khác chữ ký hoặc gỡ ứng dụng để xử lý xung đột.

---

## Lưu trữ lịch sử PR #5 · Không dùng mã băm dưới đây cho bộ nộp Nhóm 11

### APK ScamShield VN 0.5 · versionCode 4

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
