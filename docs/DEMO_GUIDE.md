# Kịch bản bảo vệ • 5 phút

## Chuẩn bị trước buổi demo

- Dùng Wi-Fi nội bộ của máy tính và Android Studio AVD. AVD 2 GB đã hoạt động với API 36. Không cần đăng nhập vào dự án thật để chạy demo.
- Đóng các phiên Local Emulator Suite đang chiếm 8080 và 9099. Không đóng nhầm dịch vụ người khác. Dùng `firebase.cmd emulators:start --project demo-scamshield-vn --only auth,firestore` tại gốc dự án, để terminal chạy. Tránh chiếu lên màn hình liên kết xác minh email.
- Cài ScamShieldVN-demo-debug.apk trên hai AVD qua adb -s SERIAL install -r. Nếu máy yếu dùng một AVD và lần lượt chuyển tài khoản. Giữ Firebase Emulator chạy đến hết. Xác minh hai tài khoản giả lập riêng bằng liên kết do Auth Emulator đưa ra, bấm Kiểm tra xác minh. Mỗi lần emulator khởi động trắng cần đăng xuất tài khoản cũ và tạo lại.
- Đưa test-fixtures/bill-mau-100000.png vào Pictures. Kiểm tra tên ứng dụng kết thúc bằng Demo. Mã mời là UID trong Trang chủ → Bảo vệ người thân → Quản lý người thân. Dùng dữ liệu giả, không nhập tin nhắn hay giao dịch của người thật.

Giới thiệu ngắn với giảng viên rằng OCR, Room và bộ luật chạy trên thiết bị. Đăng nhập và sự kiện trực tuyến của bản Demo chạy qua Firebase Emulator trên máy tính. Dự án cloud chỉ xác minh cấu hình và Rules, chưa ghi thử dữ liệu thật.

## Trình diễn

1. Phút đầu tiên. Mở Đối chiếu bill, nhập 90000, chọn ảnh 100.000 đồng. Chọn gợi ý đúng, chỉ ra phí 2.000 đồng đã được loại. Sửa thời gian sang ngày mai để xem nhắc nhở. Đối chiếu và kiểm tra chênh 10.000 đồng. Vào lịch sử, lọc Bill rồi mở chi tiết. Giải thích vì sao kiểm tra số dư vẫn bắt buộc.
2. Phút thứ hai. Tra cứu example.org/demo, chọn hình thức, gửi một lượt rồi chọn Xem thống kê và Xem báo cáo của tôi. Thử gửi lặp. Nêu giới hạn một phiếu mỗi tài khoản trên một đối tượng và 60 giây giữa hai mục.
3. Phút thứ ba. A nhập mã B, đọc nội dung đồng thuận, gửi. B đối chiếu đúng UID rồi đồng ý trong Quản lý người thân. Mở lại màn cảnh báo. Đợi liên kết được xác nhận trên cả hai phía. Nếu có hai AVD, B bật thông báo cục bộ trong Quản lý người thân, cho phép thông báo, giữ ứng dụng ở phía trước và đợi hộp thư tải xong.
4. Phút thứ tư. A chọn Tin nhắn → Dùng mẫu → Phân tích. B mở Bảo vệ người thân và đánh dấu đã đọc. Chỉ thấy mã người gửi, thời gian và thông báo chung. Với một AVD, chỉ minh họa hộp thư sau khi đăng nhập lại. Với hai AVD, có thể thấy thêm thông báo cục bộ. Không có FCM chạy nền.
5. Phút cuối. B hủy liên kết. Kiểm tra A không còn B trong danh sách. Qua 60 giây, quét lại. Không có cảnh báo mới. Kết luận bằng phạm vi kiểm chứng và hạn chế trong TEST_REPORT.md.

## Phương án dự phòng

Nếu không chạy được Local Emulator Suite, dùng APK Khách trên điện thoại thật cho bill, tin nhắn, URL, QR và lịch sử. Trình bày kết quả test đã ghi trong báo cáo. Không thay thế số liệu bằng báo cáo tự sinh hoặc dùng cloud thật làm nơi thử.
