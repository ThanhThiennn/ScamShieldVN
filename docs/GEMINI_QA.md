# Điều kiện thử và giới hạn phát hành bản 0.6

## Kiểm thử Gemini thật còn thiếu

1. Người phụ trách xác nhận đã đọc và chấp nhận [điều khoản Google](https://ai.google.dev/gemini-api/terms), từ đủ 18 tuổi, khu vực được phép, dùng cho phát triển chuyên môn nội bộ, không hướng tới người dùng chưa đủ tuổi. Không dùng cờ thử để phân phối cho công chúng. Nếu không đáp ứng thì giữ Guest hoặc Demo.
2. Mở Firebase Console, chọn đúng dự án scamshieldvn-mmb. Kiểm tra gói Spark, không liên kết thanh toán. Trong AI Logic kiểm tra Gemini Developer API và hạn mức [miễn phí](https://firebase.google.com/docs/ai-logic/pricing). Trong App Check xác nhận AI Logic vẫn được thực thi. Dừng khi có yêu cầu thanh toán. Không tự tạo khóa Gemini trong app.
3. Chỉ dùng thiết bị thử được phép. Nếu thiết bị chưa được đăng ký, quản trị viên vào App Check → Apps → Android vn.scamshield → Manage debug tokens và đăng ký mã của đúng bản Debug theo [hướng dẫn Firebase](https://firebase.google.com/docs/app-check/android/debug-provider). Thao tác trực tiếp trên máy, không gửi mã qua chat, không quay màn hình hoặc đưa token vào Git. Không tắt enforcement.
4. Đăng nhập tài khoản QA được phép và đã xác minh email trên Cloud Debug nội bộ. Dùng **Tin nhắn → Dùng mẫu → Phân tích**, kiểm tra điểm 80. Đọc phạm vi dữ liệu trước khi đồng ý cho một lượt. Không dùng SMS thật, ảnh, URL cá nhân hoặc dữ liệu tài khoản. Chỉ ghi nhận bằng chứng khi giao diện báo **Gemini vừa trả lời**. Không coi phản hồi lưu, mock hoặc màn hình chặn là thành công. Không xóa dữ liệu để ép trượt cache.
5. Ghi lại trạng thái và ảnh đã rà dữ liệu, kiểm tra lại billing và quota. Nếu cần chẩn đoán, chỉ lưu loại lỗi. Dừng khi lỗi quyền, điều khoản, model, thanh toán hoặc quota. Tuyệt đối không ghi log thô vào bộ nộp.

## Các giới hạn khác

Shared cache thật tắt. Chưa deploy Rules, Functions, chưa có FCM nền, Safe Browsing hoặc LiteRT trong sản phẩm. Cần kiểm thử lại trên Node 22 và phần cứng, có kế hoạch thu hồi dữ liệu, kiểm tra các cấu hình chỉ mục, đồng thuận, IAM và có phê duyệt trước mọi triển khai. Release chưa ký. Không thay thế bộ nộp 0.5. Xem SECURITY_TEST_REPORT.md, DATABASE_TEST_REPORT.md và TEST_REPORT.md.
