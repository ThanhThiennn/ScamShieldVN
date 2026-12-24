# Giới hạn và công việc còn lại · Nhóm 11

## 0.8 · Đổi phiên và thông báo người thân

Giữ quyền push tắt. Chưa có backend vận hành, chưa thử FCM thật. Đo lại trên thiết bị và kiểm tra độ trễ, quyền nền, chuyển UID, hủy liên kết trước khi phát hành.

## 0.8 · Loại quyền quảng cáo Cloud và kiểm tra APK

Đo Cloud bằng đúng gói đã sửa, chạy Demo với cache luật 4 và Functions smoke. Chưa chạy TalkBack đầy đủ, OAuth thật hoặc kiểm thử phần cứng.

## 0.8 · Backend cục bộ và nghiên cứu

Chạy smoke Functions trên Node 22 và kiểm thử Android Demo trước khi chốt mã. Thiếu dịch vụ production, không deploy. Danh sách 13 mục thao tác nằm trong MANUAL_SETUP_CHECKLIST.md.

## 0.8 · Đối chiếu bốn APK và dữ liệu

Chưa kiểm thử provider hoặc dữ liệu production. Không thay Rules đã triển khai. Xem MANUAL_SETUP_CHECKLIST.md cho phần thiết bị và quản trị.

## 0.8 · Android và khóa cache

Chạy Rules cho phiên bản 3 và 4. Xác nhận quyền sau đăng xuất, cache và UI trên AVD. OAuth Android/Web trống, không có cấu hình Meta cục bộ.

## 0.8 · Tiếp quản từ 3600785

Khóa Gemini thật theo yêu cầu chủ dự án. Chỉ cập nhật báo cáo UIT sau nghiệm thu dịch vụ thật. Hướng dẫn chung sẽ nằm trong MANUAL_SETUP_CHECKLIST.md.

## 0.7 · Bàn giao 0.7 và tài liệu

Đây là bản kiểm thử nội bộ. Hướng dẫn tập trung tại docs/SOCIAL_AUTH_SETUP.md. Ưu tiên cấu hình nhà cung cấp và kiểm thử trên thiết bị được phép. Chưa có khóa Release, FCM thật, backend Safe Browsing thật, hoặc dữ liệu scam riêng cho LiteRT. Các mục bên dưới giữ lịch sử từng đợt, không thay thế kết quả 0.7.

## 0.7 · Nghiệm thu Android và cache

Chưa có thiết bị thật. Chưa đăng nhập Google hoặc Facebook thật. Cần quản trị viên thiết lập theo docs/SOCIAL_AUTH_SETUP.md và kiểm thử sau khi build lại Cloud. Không merge khi chưa nghiệm thu.

## 0.7 · Safe Browsing, LiteRT và kiểm thử hồi quy

Chưa nối API v5 thật hoặc triển khai UI Safe Browsing. Cần backend đủ điều kiện. LiteRT chờ nhãn scam riêng. Các mẫu U10, U11, U18, U20 vẫn phân loại sai.

## 0.7 · Firebase, dữ liệu và Node 22

Cần xét duyệt trước khi deploy. Chưa có môi trường FCM production. Kiểm thử đăng nhập email trên AVD cùng gói cuối.

## 0.7 · Xác thực và sao lưu

Google/Facebook thật BLOCKED chờ thiết lập Console. Tiếp tục backend, AVD và bộ bàn giao riêng. Gemini thật do chủ dự án thực hiện.

## 0.6 · Bàn giao 0.6 · kiểm tra cuối

Chỉ chạy Gemini thật khi đủ điều kiện trong docs/GEMINI_QA.md. Thử Android vật lý, kiểm tra Node 22, cấu hình IAM, ký chính thức khi có quyền. Giữ shared cache production và gửi nền tắt. Không dùng bản nội bộ thay cho gói 0.5 đã nghiệm thu.

## 0.6 · Chốt mã ứng dụng c2b0586, backend bda5050

Tiếp tục xác minh gói FEATURE_HANDOFF. Không đẩy nhánh khi Gemini thật và thiết bị thật chưa nghiệm thu. Bản 0.5 giữ nguyên. Không hạ cấp trên cơ sở dữ liệu Room v3.

## 0.6 · Nghiệm thu emulator, khởi động và nghiên cứu SMS

Tiếp tục xác minh Demo và Cloud, tài liệu và gói 0.6. Chưa có cơ sở đưa LiteRT vào app. Thử lại backend trên Node 22 trước khi cân nhắc phát hành. Gemini thật và FCM nền BLOCKED.

## 0.6 · Đo đối chứng, kiểm tra dịch vụ và luật URL

Đo 0.6, kiểm thử Functions và Rules, kiểm tra lại SMS nghiên cứu. Safe Browsing BLOCKED do API tắt và thiếu máy chủ giữ khóa phù hợp. Không bật billing.

## 0.6 · Cache hai tầng · 24/12

Shared cache Cloud và Gemini thật chưa nghiệm thu dịch vụ. Cần phê duyệt riêng trước triển khai. Không bật TTL trả phí. Tiếp theo đo A/B Guest và rà soát tính năng ngoài.

## 0.6 · Room v3 và truy vấn · 24/12

Chưa có Firestore cache production. Tiếp theo kiểm tra Rules và luồng cache trên Emulator. Không triển khai Rules.

## 0.6 · Tiếp quản Gemini · 24/12/2026

BLOCKED gọi thật do chưa có xác nhận điều kiện 18+, phạm vi chuyên môn, khu vực, điều khoản và phiên QA đã xác minh. Chưa xác nhận Play Integrity Release. Không mở billing. Các ghi chú 0.5 bên dưới thuộc bộ bàn giao cũ.

Mốc Android 0.5 (4) tại be3adfa ngày 24/12/2026. Bản Khách phục vụ trình diễn khi không có mạng. Các ca mô phỏng không thay thế kiểm tra dịch vụ thật và phần cứng.

| Mức ưu tiên | Trạng thái | Việc còn lại và tiêu chí |
|---|---|---|
| Trước khi nộp | Chờ nhóm | So tên thành viên trên bìa, kiểm tra quy định có yêu cầu Release ký hay không và diễn tập theo DEMO_GUIDE.md. So SHA-256 sau khi sao chép APK. |
| P0 nếu phát hành | BLOCKED | Chưa có keystore chính thức. Chỉ ký bằng khóa được nhóm cho phép, kiểm tra apksigner, chứng thư, SHA-256 và cài thử trên máy riêng. Không đưa khóa vào kho hay bộ nộp. |
| P1 phần cứng | BLOCKED | Chưa có điện thoại ADB. Chạy PHYSICAL_DEVICE_TEST_GUIDE.md với camera thật, ánh sáng yếu, Photo Picker, chia sẻ, TalkBack, quyền và hai thiết bị. Ghi từng kết quả cùng môi trường. |
| P1 hiệu năng | Cần xác minh | Mở lạnh AVD trung vị 6072 ms so với 2976 ms ở mốc gốc. Đo xen kẽ trên cùng thiết bị, ghi trace, PSS, ảnh lớn, khởi động và OCR. Cần đủ mẫu trước khi dùng p95. |
| P1 luồng trực tuyến | NOT RUN trên Cloud thật ở bản nộp | Phần tích hợp mới chỉ kiểm thử trên Auth và Firestore Emulator. Không ghi thử trên production. Cần kế hoạch riêng được duyệt nếu phải kiểm tra end-to-end trên dịch vụ thật. |
| P1 an toàn dữ liệu | Giới hạn thiết kế | Room tách theo chủ sở hữu nhưng lịch sử Guest dùng chung trong cùng bản cài, có lưu số tiền. Khóa băm đối tượng không bảo đảm ẩn danh tuyệt đối. Cảnh báo cũ không biến mất sau khi ngắt liên kết. |
| P2 thuật toán | Chưa có dữ liệu độc lập | Bộ 48 mẫu đã biết còn hai FP và hai FN. Cần phân tách theo chiến dịch và nhãn lừa đảo có xác minh. Nhãn spam gộp không dùng để suy ra độ chính xác thực tế. |
| P2 đóng gói | NOT RUN | Nếu bật R8, so kích thước và kiểm thử lại Room, Auth, ML Kit, CameraX, JSON, phản chiếu và migration trên bản ký. |
| Phạm vi ngân sách | Dừng | Giữ Spark, chi phí 0 đồng. Gemini tắt, chưa triển khai Functions hoặc FCM nền thật, chưa tích hợp Safe Browsing hay LiteRT. Không tự triển khai Rules. |

Điểm thấp có thể bỏ sót rủi ro. OCR đối chiếu hai số tiền, không xác nhận người nhận đã được chuyển tiền. Chỉ sử dụng dữ liệu tổng hợp khi thuyết trình.
