# Kiểm toán an toàn 0.8 · phạm vi nội bộ

Các mức ưu tiên dưới đây là đánh giá kỹ thuật của đợt kiểm thử. P0 cần ngăn phát hành ngay vì nguy cơ nghiêm trọng hoặc mất dữ liệu, P1 có thể làm sai nghiệp vụ hoặc mở rộng quyền, P2 ảnh hưởng tính nhất quán và trải nghiệm. Chưa phát hiện P0 trong phạm vi đã thực hiện. Điều này không bảo đảm ứng dụng an toàn tuyệt đối.

## Phát hiện và quyết định

| Mức | Bằng chứng và tác động | Xử lý và phép kiểm tra |
|---|---|---|
| P1 | Manifest hợp nhất đưa bốn quyền AdServices từ facebook-core 19.1.0 vào Cloud dù đã bỏ AD_ID và không có nghiệp vụ quảng cáo. Khai báo quyền chưa chứng minh có thu thập dữ liệu. | Loại quyền attribution, AD_ID, custom audience, topics ở src/cloud. Trình kiểm tra bác bỏ APK trung gian và chấp nhận cả bốn gói cuối. |
| P1 | Danh sách gia đình có thể vừa đổi cursor nhưng còn giữ hàng của trang trước. HIGH có thể dùng nhầm trang làm trang đầu. | Giữ cursor của kết quả, ẩn trang sai, không dùng lại trang sau, trang lỗi hoặc offline để gửi. JVM kiểm tra nhánh này. Giao dịch kiểm tra timestamp và trạng thái. |
| P1 | Đường dẫn tiếng Việt có dấu trên host mạo danh không khớp từ khóa đã hỗ trợ ở dạng không dấu. QR có thể đề nghị chuyển tiếp host bị ánh xạ IDN hoặc URL chứa ký tự điều khiển mã hóa. | Chuẩn hóa riêng chuỗi xét từ khóa, không sửa URL thật. Chặn đề nghị chuyển tiếp QR khi host gốc ngoài ASCII hoặc thành phần giải mã chứa điều khiển. Test có ca đối chứng tên miền chính thức, từ dài hơn, dấu tiếng Việt và percent encoding. |
| P1 | Hủy await không hủy lệnh Firebase đã gửi. UI có thể chờ quá lâu hoặc nhận thao tác mới khi SDK còn xử lý. | Hạn chờ, kiểm tra chủ phiên và cổng Task. Hủy scope cha không chuyển thành lỗi UI. Trạng thái auth thực vẫn có thể về muộn. Chưa kiểm thử timeout nhà cung cấp thật. |
| P1 | Dữ liệu v5 hỏng có thể tạo kết quả âm hoặc dùng lại tiền tố vừa hết hạn. | Từ chối định dạng bất hợp lệ, kiểm tra lại thời hạn và tạm dừng truy vấn khi gặp 429. MOCK PASS 11/11. |
| P2 | Ô xác nhận còn sửa khi đang gửi, xử lý tên miền trên luồng giao diện mỗi ký tự, chia sẻ URL độc lập hỏng có thể chuyển thành tin nhắn. | Khóa ô khi gửi, chờ ngắn rồi xử lý host trên Dispatchers.Default, từ chối địa chỉ HTTP(S) đơn lẻ sai. Không suy ra giảm độ trễ từ thay đổi mã. |

## Ranh giới tin cậy

- MainActivity exported nhận chia sẻ. Không tự mở URL. Nhận một URI content có authority và cờ cấp đọc, kiểm tra MIME và quy tắc ClipData. Android vẫn quyết định quyền đọc thực. Không xin quyền đọc hộp SMS hoặc toàn bộ thư viện. Không có luồng WebView tự tải trang cần phân tích. Backup tắt. Cloud chặn cleartext. Demo chỉ cho ngoại lệ host cục bộ.
- Manifest Cloud có callback Firebase Auth và reCAPTCHA do SDK quản lý, receiver FCM và dịch vụ thu hồi có quyền phía hệ thống. CustomTabActivity Facebook bị vô hiệu khi chưa cấu hình. PreviewActivity của Compose chỉ có ở Debug. Chưa đánh giá callback thực tế khi có cấu hình Meta. Không phân phối Debug như Release.
- Rules EMULATOR PASS 27/27 gồm hai UID đọc cache đúng quyền, cấm ghi, dữ liệu sai, thiếu email, sai kiểu, sai version, truy cập sau đăng xuất hoặc đổi UID, quyền trên phiếu và ánh xạ push. Không thay Rules trên server thật. Authentication là nguồn UID. Admin SDK cần IAM và kiểm tra độc lập. Không tin vai trò trong hồ sơ client.
- Backend FCM dùng Firestore Emulator và hàm gửi thay thế, 7/7. Các tình huống thử lại bao gồm hủy liên kết, đã đọc, đổi chủ, mất phản hồi, chỉ dẫn chờ dài và lỗi lần hai. Không gửi tới FCM thật. Không có cam kết chuyển phát đúng một lần.
- Dữ liệu được phân vùng trong Room nhưng chưa mã hóa riêng. Hạn dùng cache khác việc xóa vật lý, dòng hết hạn có thể còn tới lần ghi tiếp theo. Lịch sử khách dùng chung. Hủy liên kết không thu hồi dữ liệu cũ. Không có tác vụ xóa toàn bộ dữ liệu tài khoản từ xa. Firebase có thể quản lý phiên riêng.
- Dò cấu hình riêng theo mẫu trong diff và tên tệp đóng gói, kiểm tra các chuỗi nhạy cảm đã biết trong DEX. Không xuất giá trị xác thực. Cấu hình client Firebase cần cho Cloud vẫn có trong ứng dụng. Không coi quét theo mẫu là bằng chứng không tồn tại mọi bí mật. Không công bố nhật ký hoặc dữ liệu xác minh.

## Trước khi phát hành

OAuth và kiểm tra liên kết thật, TalkBack đầy đủ, điện thoại, ký, xác minh App Check bản phát hành, đánh giá IAM và quyền production vẫn bắt buộc trước khi tuyên bố đạt các hạng mục đó. Xem MANUAL_SETUP_CHECKLIST.md. Không triển khai backend hoặc đổi gói trong đợt này.

---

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
