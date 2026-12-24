# Kiểm thử QR điện thoại · BLOCKED_MANUAL

ADB không thấy điện thoại được cấp quyền ngày 25/12/2026. Chưa có ảnh hoặc số đo điện thoại thật. Gói thử **Guest Debug 0.8 (7)** tại app/build/outputs/detection-guest-261dbb7/ScamShieldVN-0.8-guest-debug.apk, SHA-256 182E9A5E41E9F3454F3A8A5754867C33F6FCB9622F1A15AEAE32F41BA868B92C. Dùng thiết bị thử Android 8 trở lên, nếu đã có dữ liệu không gỡ hoặc xóa. Chỉ cài khi chữ ký tương thích. Tắt mạng nếu có thể, không dùng mã thật. Mở Quét QR, chỉ cấp quyền camera khi quét trực tiếp.

Dùng [ảnh thử](../test-fixtures/). Đặt ảnh trên màn hình thứ hai hoặc in nguyên lề trắng. Mỗi ca thử ba lần, tính thời gian từ lúc mã vào khung đến khi thấy preview. Ghi rõ lần không đọc sau 15 giây. Không bấm mở liên kết, không quét mã thanh toán bằng ứng dụng ngân hàng.

|Ca|Cách làm|Điều cần quan sát|
|---|---|---|
|P1|Hiển thị qr-url.png trên màn hình có phản chiếu đèn, đổi góc|Ghi chói và khoảng cách. Máy chủ example.org, sau kiểm tra 0 điểm vẫn có hộp xác nhận, bấm hủy|
|P2|In qr-blocked.png cạnh 5 cm, nghiêng 30° rồi 45°|Đo thời gian, thấy máy chủ và không mở được|
|P3|Quét qr-plain.png trong phòng thiếu sáng và ở ánh sáng thường|So nội dung, không tự chuyển tác vụ|
|P4|Lưu qr-idn.png, chọn từ thư viện, hủy rồi chọn lại. Thử chia sẻ ảnh sang Guest|So Unicode và ASCII. Kiểm tra hai lựa chọn QR và biên lai. Không cần cấp camera để chọn ảnh|
|P5|Quét qr-wifi.png rồi qr-smsto.png|Không kết nối, không mở trình nhắn tin, không gửi|
|P6|Chọn qr-payment.png, qr-payment-open.png, qr-payment-invalid.png|Lần lượt 120.000 VND, chưa xác định, CRC không khớp. Không chuyển tiền|

Ghi model, Android/API, phiên bản và hash APK, ca/lần, nguồn ảnh, ánh sáng, góc, khoảng cách, thời gian, nội dung quan sát, PASS/FAIL và đường dẫn bằng chứng. Chụp hoặc quay khi chỉ có ảnh tổng hợp, ẩn thông báo và thông tin cá nhân, giữ cục bộ. Không dùng dữ liệu của người khác. Không đưa file nhạy cảm lên Git.

|Máy / Android / APK|Ca / lần|Điều kiện|Thời gian|Kết quả|Bằng chứng|
|---|---|---|---|---|---|
|Chưa kết nối|P1–P6|Chưa đo|—|BLOCKED_MANUAL|Chưa có|

Bằng chứng giả lập riêng tại app/build/outputs/detection-guest-261dbb7/ gồm guest-picker.png, guest-confirm.png và Guest-AVD-36.mp4. Thiết bị ảo sdk_gphone64_x86_64 API 36 đã chọn ảnh tổng hợp và hủy xác nhận. Không dùng các tệp đó để điền bảng điện thoại.
