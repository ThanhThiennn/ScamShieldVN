# Kiểm thử P0 ScamShield VN 0.5

## Quét QR trên điện thoại Android

1. Cài APK Khách 0.5 lên điện thoại Android 8.0 trở lên. Bản Khách có package riêng nên có thể chạy song song với bản Cloud.
2. Mở `test-fixtures/qr-url.png` trên máy tính, phóng to đủ để thấy vùng trắng quanh mã. Trên điện thoại, mở **Trang chủ → Quét QR** và cấp quyền camera.
3. Giữ camera hướng về cùng một mã vài giây. App chỉ hiện một bản xem trước với nội dung `https://example.org`. Trình duyệt không mở và lịch sử chưa thêm lượt nào.
4. Nhấn **Kiểm tra URL**, đối chiếu ô nhập với bản xem trước rồi nhấn **Phân tích** đúng một lần. Kết quả luật là **0/100**. Trong **Lịch sử → QR**, phải có đúng một mục mới **QR · URL**.
5. Lặp lại với `test-fixtures/qr-tin-nhan.png`. Bản xem trước và ô Tin nhắn giữ nguyên **Gửi mã OTP ngay**. Sau khi phân tích, kết quả là **60/100** và có một mục **QR · Tin nhắn**.
6. Thử sao chép. Sau phân tích QR HTTPS điểm 0, kiểm tra máy chủ và bấm Hủy ở bước xác nhận. Khi vừa nhận mã, nhấn **Quét lại** rồi đưa mã thứ hai vào khung. Kiểm tra màn hình hiện nội dung mới. Cuối cùng, tắt quyền camera trong Cài đặt Android và mở lại Quét QR để kiểm tra màn hướng dẫn cấp quyền.
7. Ghi mẫu điện thoại, phiên bản Android, phiên bản app và kết quả từng ca. Mẫu QR và luồng phân tích đã kiểm thử bằng Android Emulator. Phần trên dành cho nghiệm thu camera vật lý.

Có thể chạy các ca QR khi tắt mạng. Bản Khách vẫn dùng bộ luật cục bộ và Room.

## Chia sẻ ảnh vào Bill OCR

1. Chép `test-fixtures/bill-mau-100000.png` vào thư viện điện thoại.
2. Đóng ScamShield, mở ảnh trong ứng dụng Tệp hoặc Ảnh và chọn **Chia sẻ → ScamShield VN Khách**. App mở **Đối chiếu bill**, đọc ảnh và đề xuất **100.000 ₫**.
3. Với app đang mở, chia sẻ ảnh khác. Ảnh và gợi ý trên màn hình phải đổi theo ảnh mới. Chỉ sau **Xác nhận và đối chiếu** mới ghi kết quả vào lịch sử.

Luồng chia sẻ hỗ trợ một ảnh PNG, JPEG hoặc định dạng ảnh Android có thể giải mã qua URI của trình cung cấp nội dung. Ảnh và URI không được đưa vào Room.

## Tra cứu từ kết quả URL

1. Chạy APK Demo có Auth và Firestore Emulator, đăng nhập tài khoản thử đã xác minh.
2. Trong **Cộng đồng**, gửi một báo cáo thử cho `example.org/p0-check`. Sau đó phân tích `https://example.org/p0-check?ref=demo#top`.
3. Trên **Kết quả → Báo cáo cộng đồng**, nhấn **Tra cứu báo cáo**. Số lượt phải khớp mục Cộng đồng vì cả hai chuẩn hóa cùng tên miền, cổng và đường dẫn, bỏ query và fragment. Một phiếu tăng 10 điểm, ba phiếu trở lên tăng 20. Mở lại lịch sử phải thấy cùng một kết quả đã cập nhật.
4. Thử một đường dẫn mới để thấy **Chưa có báo cáo trùng khớp**, rồi tắt Emulator hoặc đăng xuất để kiểm tra thông báo tương ứng.

App chỉ đọc bộ đếm khi nhấn nút. Kết quả cũ trong Room không lưu URL gốc hoặc khóa tra cứu, nên cần nhập lại URL để tra cứu.
