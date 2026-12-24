# Nghiệm thu trên điện thoại Android

Ngày 24/12/2026 ADB chưa có điện thoại kết nối. **Tất cả ca vật lý dưới đây chưa chạy**. Kết quả AVD ở TEST_REPORT.md trong bộ nộp. Lần này chưa chạy dịch vụ thật. Không suy ra phần cứng hoạt động chỉ từ việc giải mã ảnh QR tổng hợp.

## Chuẩn bị và khắc phục kết nối

1. Dùng máy thử của nhóm, Android 8.0 trở lên. Sao lưu dữ liệu cần giữ trước khi cài. Mở Cài đặt → Giới thiệu điện thoại → Số bản dựng, chạm bảy lần. Trên Samsung vào Thông tin phần mềm. Xác nhận mã mở khóa ngay trên điện thoại rồi mở Tùy chọn nhà phát triển → Gỡ lỗi USB.
2. Android Studio → Tools → SDK Manager → SDK Tools → Android SDK Platform-Tools. Cắm cáp truyền dữ liệu, mở khóa và chấp nhận dấu vân tay RSA của đúng máy phát triển. Dùng Device Manager → Physical. Nếu unauthorized, kết nối lại rồi xác nhận. Chỉ thu hồi ủy quyền USB nếu chấp nhận đăng ký lại các máy khác.
3. Nếu không có thiết bị, thử cổng trực tiếp, cáp khác và chế độ truyền tệp. Kiểm tra Device Manager trên Windows và driver chính hãng. Với offline, thử Tools → Troubleshoot Device Connections. Không dừng adb server khi có người khác dùng.
4. Đối chiếu SHA-256 với APK_MANIFEST.md. Tại PowerShell trong thư mục FINAL_SUBMISSION, thay SERIAL bằng máy được phép, không đưa serial vào báo cáo. Chọn Guest Debug trước. Cloud Debug dùng cùng package với Release, khác chữ ký. Nếu INSTALL_FAILED_UPDATE_INCOMPATIBLE thì dừng, không gỡ ứng dụng đang chứa dữ liệu. Không cài unsigned. Demo mặc định cần AVD.

```powershell
$adb = "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe"
& $adb devices -l
$apk = ".\ScamShieldVN-guest-debug.apk"
Get-FileHash $apk -Algorithm SHA256
& $adb -s SERIAL install -r $apk
```

## Bảng ghi kết quả

Ghi riêng ngày, phiên bản Android, model máy, SHA-256, trạng thái đạt/trượt/bị chặn, hiện tượng và bước tái hiện. Chỉ chụp dữ liệu tổng hợp. Không chia sẻ Logcat, UID hay thông tin đăng nhập.

| Ca | Thực hiện | Tiêu chí đạt |
|---|---|---|
| G1 | Tắt Wi-Fi và dữ liệu di động. Mở Khách, nhập “Không chia sẻ OTP” rồi “Bạn trúng thưởng! Gửi OTP ngay”. Kiểm tra URL example.org và chuỗi HTTP chứa IP TEST-NET | Giải thích cục bộ, điểm nhất quán với luật, không truy cập liên kết |
| G2 | Từ chối camera, cấp lại qua Cài đặt → Ứng dụng → Quyền. Dùng QR chữ và QR https://example.org do nhóm tạo. Giữ lâu, xoay, đưa app xuống nền, quay lại | Hiện nội dung một lần, không tự mở trình duyệt. Khi mất quyền không crash. Camera nhả khi rời màn |
| G3 | Chọn ảnh mẫu test-fixtures/bill-mau-100000.png, thử ảnh chụp lại từ giấy có EXIF xoay, ảnh mờ, hủy picker rồi chọn lại. Nhập dự kiến 90000 | Ảnh rõ gợi ý 100000, có thể sửa tay, lệch 10000. Có khuyến cáo xem số dư, không gửi ảnh. Xem và xóa mục Room |
| G4 | Chia sẻ ảnh từ bộ sưu tập, URL và chữ từ ghi chú lúc app đóng/mở. Xoay và nhấn Back | Mở đúng trang một lần, giữ quyền đọc tạm, lỗi dễ hiểu khi nguồn không còn |
| G5 | Bật TalkBack ở Cài đặt → Hỗ trợ tiếp cận, tăng cỡ chữ, thử sáng/tối, dọc/ngang, bàn phím. Chạy hết bài luyện | Focus và nhãn đọc đúng, mọi nút thao tác được, không dựa riêng vào màu, không cộng điểm hai lần |
| C1 | Cài Cloud Debug trên máy thử sạch tương thích. Hai tài khoản thử của nhóm đã xác minh. Đăng nhập, tra cứu tên miền .invalid mới, ngắt rồi nối mạng | Có trạng thái đang tải, trống hoặc lỗi, thử lại có kiểm soát. Không gửi phiếu mẫu lên production |
| C2 | Trên hai máy, A mời B, B từ chối. Mời lại và đồng ý. B vào màn người thân, thử từ chối rồi cấp quyền thông báo (API 33+), bật thông báo trong phiên. A tạo kết quả HIGH tổng hợp | Chưa đồng ý thì không nhận. Khi đồng ý và đang mở app, B thấy cảnh báo tối thiểu, một thông báo cục bộ khi được phép. Không truyền nội dung gốc |
| C3 | Chạm thông báo, đánh dấu đọc, hủy liên kết. Tạo kết quả mới, đổi tài khoản và đăng xuất, mở lại | Không nhận sau hủy, không còn thông báo hoặc dữ liệu lịch sử của phiên trước. Không kỳ vọng push nền |
| R1 | Chỉ sau khi chủ khóa ký release, xác minh chữ ký thật rồi thử trên máy riêng | Không debuggable, không có Debug Provider, toàn bộ G và C đạt. Không bật Gemini |

Kết thúc bằng đăng xuất tài khoản thử, xóa lịch sử mẫu của chính mình nếu cần, trả các cài đặt và tắt gỡ lỗi USB. [Ký và attestation](docs/DEVICE_AND_INTEGRITY.md).
