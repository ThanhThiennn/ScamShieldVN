# Google Safe Browsing v5 · 0.8

## Kiểm tra tính hợp lệ và hạn mức

Không cho fullHashes dạng null, phần tử thiếu chi tiết hoặc sai kiểu chuyển thành NO_MATCH có thể được lưu. Trường fullHashes có thể vắng khi API trả tập rỗng đúng giao thức. Tôn trọng [cacheDuration theo từng tiền tố](https://developers.google.com/safe-browsing/reference/rest/v5/hashes/search) và kiểm tra lại TTL sau khi chờ mạng. Nếu tiền tố cũ vừa hết hạn trong lúc ghép kết quả, trả UNAVAILABLE. Khi có HTTP 429, tạm ngừng gọi nhà cung cấp trong tiến trình theo Retry-After hoặc 60 giây mặc định. Không lưu lỗi vào cache kết quả.

MOCK PASS 11/11 trên Node 22. Bốn ca bổ sung kiểm tra địa chỉ IPv4 dạng số và chuỗi ví dụ chuẩn hóa, phản hồi lỗi, 429 giữa hai caller, hết hạn khi chờ. Lần chạy đầu có hai ca lỗi do biến deadline ngoài phạm vi catch. Đã sửa phạm vi và kiểm tra lại. Không mở địa chỉ kiểm tra hoặc gọi Google. Máy chủ loopback dùng ID token và App Check. Khi chưa có khóa hay máy chủ tin cậy, không được bật công khai. Quy tắc cảnh báo khi triển khai thật ở MANUAL_SETUP_CHECKLIST.md mục 07.

Chưa nghiệm thu API production và chưa có cảnh báo Safe Browsing trên UI sản phẩm. Không bật gói tính phí. Phân tích URL hiện tại vẫn chạy bằng luật trên thiết bị. Các phép thử không gửi dữ liệu tới Google hoặc tải trang đích.

## Hai cách kiểm tra cục bộ

- webRiskFixture chỉ được export khi chạy Functions Emulator với demo-scamshield-vn. Caller phải đăng nhập bằng tài khoản đã xác minh trên Emulator. Chỉ chấp nhận sample bằng flag hoặc unlisted. Android instrumentation dùng [giao thức HTTP của callable](https://firebase.google.com/docs/functions/callable-reference) tới cổng 5001 trên 10.0.2.2 hoặc loopback, tắt chuyển hướng, không gửi URL tùy ý. Bộ trả lời mô phỏng cho phép kiểm tra điều phối và đối chiếu hash. Không tạo tín hiệu cho Rule Engine.
- functions/local-browsing.js là điểm vào dành cho máy chủ tin cậy, chỉ lắng nghe 127.0.0.1:8787. Không deploy. Chỉ cho POST /v1/check, Host loopback khớp, không nhận Origin của trình duyệt. Yêu cầu Firebase ID token hợp lệ, kiểm tra thu hồi, App Check khớp Android App ID, email đã xác minh và trường consent=true. Giao diện nội bộ nhận url và consent, không nhận UID, khóa, hash hay địa chỉ máy chủ khác. Bộ thử thay xác thực và transport trong tiến trình. Không dùng cho thiết bị qua mạng LAN. Không công khai cổng.
- Muốn chạy thật sau khi được duyệt cần dự án đủ điều kiện, ADC tối thiểu trên máy tin cậy, SCAMSHIELD_ANDROID_APP_ID, SAFE_BROWSING_KEY chỉ giới hạn API này và xác nhận SCAMAUDIT_NONCOMMERCIAL. Không dùng khóa Firebase client. Kiểm tra điều khoản và hạn mức trước. Chưa có đường kết nối sản phẩm tới server này. Không nhập dữ liệu cá nhân khi thử.

## Thuật toán và giới hạn

Chỉ nhận HTTP hoặc HTTPS, tối đa 4.096 ký tự, từ chối thông tin xác thực, scheme khác và cú pháp không hỗ trợ. Loại fragment, giải mã percent nhiều lớp giới hạn 32, chuẩn hóa IDN, IPv4, IPv6, IPv4-mapped và NAT64, xử lý phân đoạn đường dẫn và giữ query riêng. Dùng Public Suffix List từ tldts để sinh tối đa 5 host × 6 path. Chỉ gửi tiền tố SHA-256 bốn byte qua GET hashes:search cố định, không theo chuyển hướng. Không truy vấn DNS hoặc tải tài nguyên của URL đang kiểm tra.

Kiểm đủ hash 32 byte. Bỏ detail không hỗ trợ, chưa áp dụng cho điều hướng chính hoặc chỉ thử nghiệm. Lưu tối đa 4.096 tiền tố trong tiến trình theo cacheDuration của từng phản hồi, kể cả tập rỗng. Không lưu timeout hoặc lỗi. Giới hạn 6 yêu cầu mỗi UID và 60 toàn tiến trình mỗi phút, tối đa 4 tra cứu đồng thời, 4 giây cho transport và 256 KiB phản hồi. Hủy khi ngắt client. Không phải hạn mức phân tán. Mẫu chưa bao quát mọi URL hoặc loại nguy cơ.

MATCH chỉ báo có khả năng gây hại. NO_MATCH không xác nhận an toàn. Khi mất dịch vụ giữ lý do tại máy và ghi rõ chưa tra cứu được. Nếu mở tính năng thật, thông báo trước và tại cảnh báo rằng Google Safe Browsing có thể bỏ sót hoặc cảnh báo nhầm. Chỉ khi có kết quả thật từ Google mới đính kèm [Advisory provided by Google](https://developers.google.com/safe-browsing/v4/advisory). Không gắn nguồn Google cho dữ liệu giả, luật hay phiếu cộng đồng.

Nguồn [tổng quan](https://developers.google.com/safe-browsing/reference), [chuẩn hóa](https://developers.google.com/safe-browsing/reference/URLs.and.Hashing), [hashes.search](https://developers.google.com/safe-browsing/reference/rest/v5/hashes/search), [điều khoản](https://developers.google.com/safe-browsing/terms), [hướng dẫn cảnh báo](https://developers.google.com/safe-browsing/v4/usage-guidelines).
