# Kịch bản bảo vệ • 5 đến 10 phút

## Chọn môi trường

- **Cloud** là lựa chọn chính cho đăng nhập và liên kết nếu có Internet ổn định và hai tài khoản trình diễn của nhóm đã xác minh, chưa liên kết với người thật. CloudPairTest 0.5 đã qua trên thiết bị ảo với Firebase thật. Phải chọn APK Cloud Debug có checksum trong RELEASE_GUIDE.md. Bốn bản bàn giao chuẩn tắt Gemini và push nền. Riêng AVD nội bộ đã có APK QA bật Gemini. Không thay APK QA bằng bản Cloud thường nếu muốn trình diễn AI. Hai tài khoản QA đã thu hồi. Không dùng cloud cho thao tác tạo báo cáo mẫu.
- **Demo** dùng cho toàn bộ phần ghi phiếu tổng hợp. Có thể chạy toàn bộ kịch bản trên Demo để tránh chuyển bản cài khi trình diễn. Nếu chọn cả hai, chuẩn bị sẵn hai bản cài song song, chỉ rõ app đang mở cho giảng viên, trở lại Cloud trước đoạn liên kết. Không có đồng bộ chéo.
- **Khách** dùng khi không có mạng và máy tính không chạy được Local Emulator Suite. Chỉ trình bày phần cục bộ.

## Phần giải thích AI tùy chọn trong bản 10 phút

Dùng giải thích trên thiết bị cho cả hai kịch bản. Có thể trình bày sơ đồ App Check → Firebase AI Logic và kết quả từng lượt trong TEST_REPORT.md. Ba lượt đo sau f409ef7 đều không nhận được lời giải thích, có dấu hiệu liên quan billing. Không gửi yêu cầu online khi điều kiện miễn phí chưa được xác nhận. Không trình chiếu Logcat hoặc màn hình quản lý token.

## Chuẩn bị trước buổi demo

- Dùng Android Studio AVD. AVD 2 GB đã hoạt động với API 36. Không cần đăng nhập vào dự án thật để chạy demo.
- Đóng các phiên Local Emulator Suite đang chiếm 8080 và 9099. Không đóng nhầm dịch vụ người khác. Dùng `firebase.cmd emulators:start --project demo-scamshield-vn --only auth,firestore` tại gốc dự án, để terminal chạy. Tránh chiếu lên màn hình liên kết xác minh email.
- Cài ScamShieldVN-demo-debug.apk trên hai AVD qua adb -s SERIAL install -r. Nếu máy yếu dùng một AVD và lần lượt chuyển tài khoản. Giữ Firebase Emulator chạy đến hết. Xác minh hai tài khoản giả lập riêng bằng liên kết do Auth Emulator đưa ra, bấm Kiểm tra xác minh. Mỗi lần emulator khởi động trắng cần đăng xuất tài khoản cũ và tạo lại.
- Đưa test-fixtures/bill-mau-100000.png vào Pictures. Kiểm tra tên ứng dụng kết thúc bằng Demo. Mã mời là UID trong Trang chủ → Bảo vệ người thân → Quản lý người thân. Dùng dữ liệu giả, không nhập tin nhắn hay giao dịch của người thật.

Giới thiệu ngắn với giảng viên rằng OCR, Room và bộ luật chạy trên thiết bị. Đăng nhập và sự kiện trực tuyến của bản Demo chạy qua Firebase Emulator trên máy tính. Rules của database thật đã được phát hành. Dùng đúng kết quả trong TEST_REPORT.md để phân biệt phạm vi từng môi trường.

## Bản rút gọn 5 phút

Trong 15 giây đầu nêu rủi ro giao hàng chỉ dựa trên ảnh giao dịch và mục đích hỗ trợ kiểm tra.

1. Phút đầu tiên. Mở Đối chiếu bill, nhập 90000, chọn ảnh 100.000 đồng. Chọn gợi ý đúng, chỉ ra phí 2.000 đồng đã được loại. Sửa thời gian sang ngày mai để xem nhắc nhở. Đối chiếu và kiểm tra chênh 10.000 đồng. Vào lịch sử, lọc Bill rồi mở chi tiết. Giải thích vì sao kiểm tra số dư vẫn bắt buộc.
2. Phút thứ hai. Tra cứu example.org/demo, chọn hình thức, gửi một lượt rồi chọn Xem thống kê và Xem báo cáo của tôi. Thử gửi lặp. Nêu giới hạn một phiếu mỗi tài khoản trên một đối tượng và 60 giây giữa hai mục.
3. Phút thứ ba. Trên cùng một môi trường, A nhập mã B, đọc nội dung đồng thuận, gửi. B đối chiếu đúng UID rồi đồng ý trong Quản lý người thân. Mở lại màn cảnh báo. Đợi liên kết được xác nhận trên cả hai phía. Nếu có hai AVD, B bật thông báo cục bộ trong Quản lý người thân, cho phép thông báo, giữ ứng dụng ở phía trước và đợi hộp thư tải xong.
4. Phút thứ tư. A chọn Tin nhắn → Dùng mẫu → Phân tích. B mở Bảo vệ người thân và đánh dấu đã đọc. Chỉ thấy mã người gửi, thời gian và thông báo chung. Với một AVD, chỉ minh họa hộp thư sau khi đăng nhập lại. Với hai AVD, có thể thấy thêm thông báo cục bộ. Không có FCM chạy nền.
5. Phút cuối. B hủy liên kết. Kiểm tra A không còn B trong danh sách. Qua 60 giây, quét lại. Không có cảnh báo mới. Kết luận bằng phạm vi kiểm chứng và hạn chế trong TEST_REPORT.md.

## Kiểm tra sau f409ef7

Trong cả hai kịch bản, dùng giải thích cục bộ. Không bấm gọi Gemini cho đến khi xác minh được trạng thái free tier trong AI Studio. Dữ liệu thử đã có phản hồi liên quan billing. Khi giảng viên hỏi về mô hình, dùng [kết quả thí nghiệm](SMS_EXPERIMENT.md) và nêu rõ nhãn gộp spam, chưa tích hợp LiteRT. Chỉ so sánh các phương pháp trên cùng tập. Không gọi kiểm tra URL ngoại tuyến là Google Safe Browsing.

## Phương án dự phòng

Nếu không chạy được Local Emulator Suite, dùng APK Khách trên điện thoại thật cho bill, tin nhắn, URL, QR và lịch sử. Trình bày kết quả test đã ghi trong báo cáo. Không thay thế số liệu bằng báo cáo tự sinh hoặc dùng cloud thật làm nơi thử.

## Bản 10 phút cho giảng viên

| Thời gian | Thao tác và lời giải thích |
|---|---|
| 0–1 phút | Nêu tình huống nhận yêu cầu gửi OTP gấp hoặc ảnh báo đã chuyển tiền. Giới thiệu ScamShield VN, luồng Compose → ViewModel → RuleEngine, Room và Firebase. Chỉ ra nhãn Demo trên máy |
| 1–2 phút | Tin nhắn → Dùng mẫu → Phân tích. Mẫu có yêu cầu OTP, áp lực thời gian và hứa thưởng. Giải thích ngưỡng 35 và 70, không đọc điểm như xác suất |
| 2–3 phút | Liên kết URL → Dùng mẫu. Cho thấy các tín hiệu khác với tin nhắn. Với camera đã thử trước, quét test-fixtures/qr-url.png, kiểm tra bản xem trước rồi mới chọn phân tích. Nếu camera chưa được xác minh, dùng URL mẫu và trình bày riêng kết quả giải mã PNG trong test tự động |
| 3–4 phút | Thử OCR như phút đầu của bản rút gọn. Nêu giới hạn của ảnh và việc kiểm tra số dư |
| 4–5 phút | Trên Demo, tra cứu và gửi một phiếu tổng hợp. Xem thống kê và kiểm tra gửi trùng. Phân tích cùng đường dẫn rồi nhấn Tra cứu báo cáo, chỉ ra điểm cập nhật. Không thực hiện bước ghi trên Cloud |
| 5–6 phút | Hai tài khoản trong cùng môi trường mời, xác minh mã và đồng ý. Nếu hai AVD hoạt động, bật thông báo cục bộ ở B. Giữ ứng dụng B đang mở |
| 6–7 phút | A phân tích lại SMS HIGH. B xem hộp thư, đánh dấu đã đọc, kiểm tra không có nội dung riêng tư. Thử hủy liên kết. Không giới thiệu push khi ứng dụng đóng |
| 7–8 phút | Mở lịch sử trên A, phân biệt lịch sử Room với báo cáo Firestore. Nói về quyền chủ sở hữu, giới hạn truy vấn và chống lặp. Sau 60 giây có thể quét lại để xác nhận đã hủy |
| 8–9 phút | Dùng bảng TEST_REPORT.md trình bày JVM, Android, Rules và phạm vi cloud. Nêu giới hạn OCR, 48 mẫu chỉ dùng cho hồi quy, chưa có push nền. Bản QA dùng Gemini thật có thể gặp lỗi dịch vụ. Khi đó hãy chỉ rõ phần giải thích cục bộ |
| 9–10 phút | Trả lời một câu trong Luyện phản xạ và chỉ ra giải thích. Kết thúc bằng giới hạn và kế hoạch kiểm thử thiết bị thật. Không giới thiệu dữ liệu tự tạo là dữ liệu thống kê thực tế |

Không đưa tài khoản QA tạm lên slide hoặc dựa vào chúng sau khi đã thu hồi. Nếu dùng Cloud, chỉ dùng tài khoản nhóm kiểm soát đã xác minh và không gửi báo cáo mẫu. Với một máy ảo, đăng xuất A rồi đăng nhập B để xem hộp thư, không hứa hiện thông báo cục bộ cho sự kiện cũ. Không có Internet vẫn có thể dùng Demo khi SDK, APK và Emulator Suite đã cài đủ trên máy. Nếu máy tính thiếu RAM, chuyển sang Khách.
