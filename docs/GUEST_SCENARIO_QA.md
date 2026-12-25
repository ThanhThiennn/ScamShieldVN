# Kiểm thử Guest sau đợt sửa SMS, URL và QR · 25/12/2026

Guest Debug 0.8 (7), gói `vn.scamshield.guest`, nhánh `feature/detection-security-20261225`. Bản này chứa thay đổi chưa commit sau `665fc33`. Bộ bảo vệ `FINAL_DEFENSE` vẫn dùng mã và APK cũ.

Tệp tại gốc workspace là `ScamShieldVN-Guest-SMS-URL-QR-dcefb05c.apk`. SHA-256 của bản sao đã khôi phục, APK Gradle và APK cài trên máy ảo đều là `DCEFB05C72E7EB6BE8559A67EC3D8CA984E2519375D37BE2CB39BC4B478D8469`. apksigner xác nhận chữ ký v2. APK kiểm thử có SHA-256 `4F79EAE40B75E1A705F84B747D85341CD99C202CE99C72EC259DC93742390CD4`.

## Kết quả trên Pixel 7 API 36

Máy ảo dùng ảnh dữ liệu mới và chế độ chỉ đọc. Mở lạnh Guest thành công. Kịch bản tắt Wi-Fi và dữ liệu di động trước khi cài. Do vẫn thấy tuyến mạng mặc định, đã bật chế độ máy bay sau khi bắt đầu kiểm thử SMS. Android xác nhận không còn mạng mặc định khi đang chạy SMS và sau khi kiểm tra URL. Chưa xác nhận ngoại tuyến suốt thời gian khởi động và các mẫu SMS đầu.

| Phạm vi | Kết quả | Nội dung đã kiểm tra |
|---|---|---|
| SmsAuditUiTest | 2/2 trong 142,608 giây | Chia sẻ văn bản, nhấn phân tích, kiểm tra điểm, mức, dấu hiệu, điểm thành phần và lời khuyên trên 30 tình huống mới cùng 8 mẫu cũ |
| FixtureRegressionTest, QrPhotoTest, QrDecodeTest | 9/9 | Văn bản tiếng Việt, URL, ảnh tối, xoay 90° và 180°, nhiều mã, lỗi ảnh và quyền đọc, mã thanh toán 120.000 VND, mã không có số tiền và CRC sai |
| SharedImageTest | 3/3 | Chia sẻ văn bản, URL và ảnh, thay ảnh OCR, chuyển sang QR và hủy chọn ảnh |
| RoomHistoryTest | 6/6 | Mở lại, tách chủ sở hữu, số tiền, phân trang và nâng cấp từ v1, v2 |

Ba dòng cuối thuộc cùng lượt 18 bài trong 42,611 giây. Tổng cộng 20/20 bài Android. Ba ca giao diện URL dưới đây chạy riêng bằng ADB qua ACTION_SEND và nút Phân tích, không mở trang đích.

| Đầu vào | Kết quả giao diện |
|---|---|
| `g00gle.com` | 45 điểm, LOOKALIKE, nhận diện chữ số thay chữ cái, chặn mở từ QR |
| `gооgle.com/login` với hai chữ о Cyrillic | 60 điểm, LOOKALIKE và URL_SIGNAL, hiển thị Punycode và cảnh báo trộn hệ chữ, chặn mở từ QR |
| `example.com` | 0 điểm, không có dấu hiệu khớp |

## Đối chiếu JVM

Đã kiểm tra lại XML của lượt build Guest trước khi tiếp quản. Cả 147 bài JVM đạt, không bỏ qua bài nào. Lint có 19 cảnh báo, 0 lỗi. Ca VietQR 150.000 VND và 38 vector được kiểm tra trên JVM. Chưa quét mã 150.000 VND bằng camera.

Trong [30 tình huống](../test-fixtures/sms-scenarios.tsv), số mẫu đáp ứng cả mức điểm và căn cứ tăng từ 19 lên 30. Mẫu 2, 4, 10, 12, 13, 17, 18, 19 và 20 tăng từ 0 lên 35. Mẫu 6 và 21 bổ sung căn cứ, giữ nguyên 40 và 55 điểm. Sau sửa có 10 mẫu thấp, 19 đáng ngờ và 1 nguy hiểm. Điểm và ID dấu hiệu trên giao diện khớp JVM. Tám dòng kết quả UI cũ giữ nguyên cả điểm, nhãn và từng dấu hiệu.

Các mẫu dùng khi sửa luật chỉ cho biết kết quả hồi quy. Ở ngưỡng 35, tập giữ lại v1 vẫn bỏ sót 63/90 SMS lừa đảo, gồm 18/18 mẫu G4, và 8/30 URL lừa đảo. Không có cảnh báo nhầm trong 90 SMS và 30 URL đối chứng của tập này. Cần dữ liệu độc lập để đánh giá ngoài mẫu.

## Bằng chứng cục bộ

Trong `app/build/outputs/qa-scenarios/resume-0939/`, xem `before.xml`, `after.xml`, `paired.csv`, `android-sms.txt`, `sms-scenarios-ui.tsv`, `sms-ui.tsv`, `android-qr.txt` và `urls-result.txt`. Lệnh `python app/build/outputs/qa-scenarios/resume-0939/check.py ui` dùng cả XML và APK hiện có trong app/build. Chỉ dùng lệnh này khi đầu ra Gradle vẫn thuộc cùng bản. `python benchmark/verify.py` xác nhận manifest v1.

Chưa chạy lại Demo, Cloud, Release hoặc kiểm thử điện thoại thật ở đợt này. [P1–P6](PHYSICAL_QR_TEST_GUIDE.md) còn chờ phần cứng. Ghi SHA-256 bản đang thử khi thực hiện vì hướng dẫn cũ dẫn tới APK khác.
