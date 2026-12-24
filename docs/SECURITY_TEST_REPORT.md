# An toàn bản 0.7 · 24/12/2026

| Hạng mục | Trạng thái | Phạm vi |
|---|---|---|
| Firestore Rules | PASS 25/25 | Emulator, chạy tuần tự để tránh hai tiến trình cùng làm sạch dữ liệu. Chặn giả UID, email không đủ điều kiện, đọc token, ghi cache, thiếu đồng thuận, trùng và vượt giới hạn. |
| Auth | PASS cục bộ | Hợp đồng điều phối Google, Facebook, lỗi, hủy, xung đột và giới hạn gỡ phương thức. Cloud AVD cho thấy cả hai nút bị khóa khi thiếu cấu hình. |
| OAuth, liên kết và thu hồi thật | BLOCKED | Chưa có SHA trên cấu hình dự án và OAuth client Google, chưa có cấu hình Meta. Chưa thử trình duyệt, chuyển sang ứng dụng nhà cung cấp, hủy Activity và tài khoản bị vô hiệu hóa thật. |
| Đăng ký thiết bị | PASS 6/6 | Handler dùng giao dịch và bộ gửi thay thế. Kiểm tra chuyển quyền sau thử thách. FCM thực tế chưa nghiệm thu. |
| Functions | PASS 2/2 | Node 22.24.0, callable cấm khi thiếu quyền, trigger Firestore tạo dấu xử lý. Admin SDK cần IAM riêng và kiểm tra nghiệp vụ. |
| Safe Browsing | PASS 7/7 | Dữ liệu tổng hợp, kiểm thử xử lý băm, lỗi và giới hạn backend. Chưa kích hoạt API Google. |
| APK | PASS 4/4 theo cấu hình | Kiểm tra package, chữ ký Debug, Release unsigned, dự án, điểm đến emulator, cách ly Facebook, App Check và một số chuỗi nhạy cảm. Không chứng minh vắng mặt mọi lỗ hổng. |
| Gemini | NOT RUN thật | Hồi quy mapper, cache, fallback bằng mock. Chủ dự án phụ trách kiểm tra dịch vụ. |

Không bật billing, không deploy. Không thay quyền App Check. Bản Cloud có cấu hình Firebase dành cho client. Không dùng API key ứng dụng Android làm ranh giới phân quyền. Meta Client Token về bản chất đọc được từ APK khi cấu hình, tuyệt đối không dùng App Secret cho mục này. Chưa kiểm thử quyền của hệ thống production sau khi thay đổi Rules trên mã nguồn.

---

# Rà soát an toàn bản 0.6

Ngày 24/12/2026. Phạm vi gồm mã nguồn, thiết bị Android ảo API 36 và dự án giả lập demo-scamshield-vn. Kết quả chỉ áp dụng cho các ca và dữ liệu đã thử. Không kiểm thử xâm nhập dịch vụ đang vận hành.

## Kiểm soát quyền

| Mối nguy | Cơ chế và bằng chứng | Kết quả |
|---|---|---|
| Đọc phiếu, liên kết hoặc hộp thư của người khác | Guest, tài khoản chưa xác minh, người ngoài liên kết, truy vấn vượt giới hạn bị từ chối trên Emulator | PASS |
| Giả mạo UID hoặc tăng tổng phiếu tùy ý | Rules ràng buộc chủ, khóa, tập trường, kiểu, thời điểm và bộ đếm trước/sau ghi. Thử ghi thiếu, sai kiểu, vượt độ dài, trùng hoặc song song | PASS |
| Tự chấp nhận lời mời, ghi sau hủy, phát lại cảnh báo | Xác nhận bên nhận, trạng thái sau ghi và dấu hạn gửi. Kiểm tra cả gỡ và gửi trong cùng commit | PASS |
| Client truy cập token hoặc pushClaims | Chặn cả đọc và ghi. Handler kiểm tra UID, thiết bị, chứng minh nhận thử thách, không nhận tham số định tuyến tùy ý | PASS Emulator |
| Ghi đè đăng ký mới sau khi gửi lỗi | Thử tranh chấp giữa ghi đăng ký mới và phản hồi lỗi cũ, thử trigger trùng | PASS mock |
| Giả mạo cache chung | Client không được tạo, sửa, xóa hoặc liệt kê. Từ chối bản ghi sai cấu trúc, giả khóa hay hết hạn | PASS Emulator |
| Lộ dữ liệu qua prompt | Mapper chọn hằng mã, không nối văn bản thô. Kết quả ngoài từ điển hoặc có dữ liệu thừa bị loại | PASS JVM |
| Dùng mô hình khi chưa xác minh | Nút gọi bị chặn trên Cloud Debug ngoại tuyến chưa đăng nhập. Guest không hiển thị Gemini. | PASS AVD |
| App Check trên thiết bị thật và gọi Gemini thành công | Thiếu xác nhận điều kiện, tài khoản thử xác minh và bằng chứng attestation cho phiên này | BLOCKED |
| Triển khai Rules hoặc Functions, FCM thật | Không có quyền triển khai Rules mới. Chưa có backend được duyệt cho FCM | NOT RUN |

## Kiểm tra cấu hình chỉ đọc

Firestore (default) tại asia-southeast1 freeTier=true, billingEnabled=false. API AI Logic và Gemini Developer API bật. AI Logic ENFORCED, đăng ký Debug có một mục, Play Integrity có cấu hình. Không suy ra thiết bị hiện tại đã attestation. Firestore và Identity Toolkit đang UNENFORCED với App Check. Không thay đổi cấu hình. Cloud Functions và Safe Browsing tắt. FCM API bật không chứng minh có máy chủ gửi.

## Rủi ro tồn dư và quyết định phát hành

1. **Cao**. Không phân phối bản Cloud Debug nội bộ. Cần xác nhận điều kiện [Gemini](https://ai.google.dev/gemini-api/terms), phiên thử chuyên môn, quyền theo khu vực, thiết bị App Check, hạn mức và chính sách sử dụng dữ liệu. Bộ chặn UID trong client không thay thế kiểm soát máy chủ. Không ghi secret từ Logcat hoặc đăng ký thiết bị tùy tiện.
2. **Cao**. Admin SDK vượt qua Rules. Công cụ cache cố định Emulator. Không cấp quyền ghi cho Android. Không chạy backend bằng thông tin xác thực production. Dịch vụ tin cậy sau này phải dùng IAM tối thiểu, kiểm toán riêng, kiểm tra liên kết và thu hồi token. Quyết định HIGH tại máy không được máy chủ chứng thực.
3. **Trung bình**. Room không mã hóa riêng. Bản ghi không tự mất khi đăng xuất. Khóa băm của số điện thoại không loại trừ việc suy đoán. Hủy liên kết không xóa hộp thư đã nhận. Xem DATABASE_DESIGN.md về vòng đời và phục hồi.
4. **Trung bình**. Ghi claim trước khi gửi có thể mất lần phát nếu worker dừng. Thiết bị không được coi payload là bằng chứng còn quyền. Mạng, đổi phiên và thay đổi liên kết sau transaction là khoảng thời gian có thể thay đổi trạng thái. Không có cam kết phát đúng một lần.

Các ca chi tiết và lệnh chạy nằm trong DATABASE_TEST_REPORT.md. Không có thay đổi tài nguyên cloud, dữ liệu người dùng hoặc thanh toán trong đợt kiểm tra.

## Kiểm tra APK và khóa

Cả bốn APK qua tools/qa/verify_apks.py. Đã rà thêm mẫu khóa trong DEX, tài nguyên, thư viện và cấu hình nhúng. Guest và Demo không có khóa Google nhận diện được. Mỗi APK Cloud có một giá trị khớp khóa client Firebase cấu hình cục bộ, không phát hiện khóa Google khác. Đọc metadata của ứng dụng và chính sách API Keys theo định danh, không in khóa. Cấu hình hiện có giới hạn Android và danh sách API, cho phép firebasevertexai và không cho generativelanguage trực tiếp. Không phát hiện private key, token hoặc kho khóa ký trong phạm vi kiểm tra. Kiểm tra theo mẫu có thể bỏ sót bí mật dạng khác.

Theo [hướng dẫn khóa Firebase](https://firebase.google.com/docs/projects/api-keys), khóa client dùng để nhận diện dự án. Quyền dữ liệu còn phụ thuộc Auth, Rules, App Check và IAM. Giữ tách biệt khóa máy chủ, không mở Gemini Developer API trực tiếp trên khóa nhúng.
