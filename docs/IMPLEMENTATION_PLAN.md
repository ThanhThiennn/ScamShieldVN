# Kế hoạch triển khai của Thiên

## Sau PR #5 dạng nháp

1. Giữ Gemini ở Cloud QA. Có giới hạn gửi, phân loại quyền và hủy tác vụ. Không tiếp tục gọi khi chưa xác nhận quyền free tier.
2. Kiểm tra hồi quy luật và URL, so sánh [mô hình SMS](SMS_EXPERIMENT.md) độc lập. Chưa bật LiteRT hoặc Safe Browsing.
3. Kiểm tra vòng đời profile, quyền thông báo, ảnh và màn hình hẹp. Chặn HTTP ngoài kết nối Emulator cục bộ. Giữ AGP, Gradle và Kotlin.
4. Đối chiếu [báo cáo test](TEST_REPORT.md) và [APK](RELEASE_GUIDE.md). Hoàn thành [checklist thiết bị](DEVICE_AND_INTEGRITY.md) trước khi quyết định ký và phân phối.

## Sau PR #4 · 23/12/2026

Đã đăng ký AVD thử nghiệm, kiểm tra Gemini thật qua AI Logic với App Check. Tiếp tục giữ cờ AI riêng cho Cloud Debug thử nghiệm. Nghiệm thu Play Integrity và thiết bị vật lý là hạng mục riêng. Không bổ sung dịch vụ tính phí.

## Tích hợp toàn nhóm 0.5 · mốc trước PR #4

1. A–B đã nhận lịch sử của hai phía từ 85c0492, xem [kiểm toán](FULL_PROJECT_AUDIT.md).
2. C–F đã nối điểm cộng đồng, tăng kiểm tra URL, quyền chia sẻ, QR và giới hạn bộ nhớ ảnh.
3. G–I giữ giải thích cục bộ, thêm kiểm tra App Check, cấu trúc JSON, giới hạn lượt và chín ca luyện tập. Hoãn AI thật và danh tiếng URL tới khi đủ điều kiện. LiteRT thiếu tập dữ liệu có căn cứ.
4. J–N kiểm tra theo [ma trận QA](TEST_REPORT.md), ưu tiên tác động chuyển tài khoản, sự kiện HIGH, phân vùng dữ liệu và mạng.
5. O–Q dùng nhánh tích hợp, chờ chủ dự án xác nhận merge. [Ký và bàn giao](RELEASE_GUIDE.md) sau khi kiểm tra máy thật.

## Các mốc phát triển nền từ nhánh Thiên

Nhánh feat/thien-bill-community-family, gốc e32d948. Đối chiếu đề xuất ScamShield_VN (1).docx mục 3, 4.4, 5 và 7. Giữ nguyên toolchain và các feature của Sơn.

1. Bill dùng Photo Picker, ảnh giảm mẫu có xoay EXIF, OCR Latin, parser Kotlin và biểu mẫu xác nhận. Chỉ lưu số tiền trong schema Room 2. Dữ liệu thiếu, định dạng lạ và EXIF được giải thích độc lập với chênh lệch và thời gian tương lai.
2. Cộng đồng chỉ cho email xác minh. Chuẩn hóa và băm mục tiêu trước khi tra cứu. Giao dịch Firestore ghi báo cáo duy nhất, giới hạn tần suất và cập nhật bộ đếm có Rules kiểm chứng. Kiểm thử riêng bằng project demo.
3. Liên kết gia đình hai chiều qua lời mời đích danh, xác nhận, từ chối, thu hồi và cảnh báo trong ứng dụng khi quét HIGH. Chỉ truyền sự kiện chung. FCM ban đầu nằm ngoài phạm vi, giữ backend làm tài liệu tham khảo, khóa cờ push trên Spark.

Mỗi mốc chạy assembleDebug, testDebugUnitTest, lintDebug, kiểm tra lại sai lệch và ghi kết quả. Đã triển khai riêng Firestore Rules theo phê duyệt ngày 22/12/2026, không thay đổi hạ tầng khác.

## Hợp đồng dữ liệu cộng đồng

- `targets/{type_sha256}` và `trends/{reason}` chỉ có count. Khóa là loại và SHA-256 của chuỗi loại, dấu | và giá trị chuẩn hóa UTF-8. URL bỏ giao thức, query, fragment, giữ host, cổng ngoài mặc định và path. Không tự truy cập liên kết. Điện thoại Việt Nam chuẩn hóa +84 và 0. Số tài khoản giữ số 0 đầu, có thể trùng giữa ngân hàng. Băm không ngăn được suy đoán giá trị từ không gian nhỏ. Không sử dụng trường trích xuất của bill làm báo cáo.
- `reportLimits/{uid}/votes/{key}` chỉ tạo mới với reason, at. `reportLimits/{uid}` lưu target, reason và at của lượt cuối. Người dùng xác minh chỉ được đọc phiếu và giới hạn của chính họ. Mọi cập nhật phải cùng một lần ghi nguyên tử. Rules kiểm tra phiếu chưa tồn tại, thời gian máy chủ, khóa, loại và hai bộ đếm tăng đúng 1. Cấm liệt kê targets. Các bộ đếm chỉ truy vấn từng document, không cần composite index.
- Không có kết luận tự động, không lưu nội dung tự do, không cho tự nhập điểm. Ngưỡng 3 chỉ thay đổi lời nhắc. Giới hạn 60 giây/UID chưa chống được nhiều tài khoản, tự động hóa hoặc đầu vào giả dạng mã băm. Cần quy trình kiểm duyệt, xử lý khiếu nại và xóa dữ liệu trước khi vận hành công khai.
- Báo cáo dùng giao dịch trực tuyến, tra cứu dùng Source.SERVER, cache Firestore chỉ trong RAM. Hết thời gian chờ không đảm bảo giao dịch bị hủy. Tải lại trước khi thử lại. Thống kê là tổng lũy kế theo loại, không đo tỷ lệ theo thời gian.

## Liên kết và cảnh báo

Mỗi người chỉ chia sẻ mã UID qua kênh tin cậy. Không tìm kiếm qua danh bạ hay email. UID là mã định danh, không phải mật khẩu. Kiểm tra với người thân trước khi xác nhận. Người gửi biết UID vẫn có thể nhập nhầm một mã chưa tồn tại, khi đó cần thu hồi lời mời.

- `links/{from}~{to}` chứa members theo thứ tự gửi và nhận, state, at. Bên gửi xác nhận khi mời. Chỉ bên nhận chuyển pending sang active. Hai phía đều có thể xóa. Chặn cặp ngược, mời chính mình, thay thành viên hoặc tự kích hoạt.
- Luồng chỉ phát sự kiện Unit khi có phân tích mới mức HIGH ngoài BILL. Thông báo tự động trong app chỉ cho liên kết active. Không phát khi đọc lại lịch sử, không chia sẻ nội dung, điểm chi tiết, số tiền, email hoặc vị trí.
- `inbox/{recipient}/alerts/{event}` chỉ có sender, link, at, read. Rules kiểm tra quan hệ sau giao dịch và chỉ người nhận đọc hoặc chuyển sang đã đọc. `inbox/{recipient}/limits/{sender}` giới hạn mỗi cặp theo chiều gửi trong 60 giây. Cảnh báo cũ vẫn còn sau hủy. Cảnh báo trong app hoạt động độc lập với dịch vụ push. App chỉ nhận cập nhật khi đang kết nối, không gửi bù khi mất mạng.
- Query dùng array-contains trên members và orderBy at cho 20 cảnh báo gần nhất. Dự kiến dùng index đơn mặc định. Tra cứu theo khóa, trang phiếu rỗng, links và inbox được gọi trong bài test cloud. Chưa thử trang sau trên cloud. Số chưa đọc chỉ tính trong 20 mục này. Chưa có tác vụ xóa theo thời hạn hay chống lạm dụng bằng nhiều tài khoản. Rules không thể xác minh trên server thiết bị có thật sự quét dữ liệu HIGH. Đối tượng có liên kết có thể gửi tín hiệu chung trong giới hạn.
- Tài liệu tham chiếu gồm [Firestore Rules và getAfter](https://firebase.google.com/docs/firestore/security/rules-conditions), [giao dịch và hành vi ngoại tuyến](https://firebase.google.com/docs/firestore/manage-data/transactions), [Auth Emulator](https://firebase.google.com/docs/emulator-suite/connect_auth), [Firestore Emulator](https://firebase.google.com/docs/emulator-suite/connect_firestore), [ML Kit Text Recognition](https://developers.google.com/ml-kit/vision/text-recognition/v2/android) và [giảm mẫu bitmap Android](https://developer.android.com/topic/performance/graphics/load-bitmap).

## Quyết định sau QA

| Mục | Thay đổi và lý do | Tiêu chí nghiệm thu |
|---|---|---|
| A | Giữ MVVM. Trang chủ chỉ theo dõi LIMIT 1, danh sách đầy đủ chỉ khi vào lịch sử. Đưa giải mã snapshot ra Default, đóng listener khi ngừng theo dõi, hủy listener Auth khi ViewModel kết thúc | Test Room, trạng thái tài khoản, build và lint |
| B | Giới hạn pixel trước decode, giữ preview tối đa 1200 px, loại phí, số dư và thời gian mơ hồ, chặn xác nhận lặp khi chuyển màn | Test Unicode, ảnh lỗi, ảnh trống lớn, nhiều ảnh, ảnh fixture thật cục bộ |
| C | Tách rõ ba applicationId. Chỉ áp dụng Google Services khi yêu cầu cloud. Không mở Firestore nếu chưa duyệt Rules. Thống kê qua giao dịch kiểm tra nguyên tử | Build từng chế độ, kiểm thử permission, count, logout và offline ở emulator |
| D | Gửi theo nhóm tối đa 4 người đồng thời, timeout tổng 20 giây. Hộp thư và quản lý liên kết có nút chuyển ngay đầu màn hình | Thử với 2 người nhận, hủy và kiểm tra lỗi quyền |
| E | Service Android, quyền, channel, PendingIntent, đăng ký hai bước và trigger Admin SDK. Mặc định tắt. File cấu hình riêng cho Functions | Test logic, mock gateway và Firestore Emulator. Cần xác nhận chi phí, deploy và thử trên máy thật |
| F | Nhãn build khác nhau, icon, tiêu đề hỗ trợ accessibility, gợi ý bằng chữ, loading/empty/error, điều hướng tới hộp thư | Rà soát Compose và smoke test. TalkBack trên máy thật vẫn cần kiểm tra |
| G–H | Cổng kiểm thử trước PR, danh sách tệp giới hạn, không ghi đè nhánh Sơn | Xem TEST_REPORT.md và INTEGRATION_GUIDE.md |

Không có thay đổi schema Room. Không dùng destructive migration. Còn rủi ro lịch sử dài khi mở màn danh sách và chưa đo peak RAM trên máy thật. Không thay thuật toán nhận diện tin nhắn và URL của Sơn.

## Bổ sung Spark

Các quyết định này áp dụng cho bản bàn giao hiện tại. Tra cứu theo yêu cầu, hạn chế nhấn lặp và cache ngắn theo mã băm. Lịch sử báo cáo riêng của người gửi có 10 mục/trang. Phiếu mới chuyển từ đường dẫn thử nghiệm targets/{key}/votes/{uid} sang reportLimits/{uid}/votes/{key}. Khi đối chiếu trước phát hành chưa thấy collection cấp gốc. Rules cloud đã được triển khai. Không tự chuyển dữ liệu demo cũ. Chạy phiên emulator trống. Không mở quyền đọc đường dẫn cũ. Không tăng số lần ghi. Chỉ đọc thống kê khi người dùng chọn.

Quản lý người thân theo trang 25 mục. Quét HIGH đọc đủ trang trong thời hạn chờ trước khi gửi. Hộp thư 20 mục gần nhất. Luồng StateFlow dùng chung cho giao diện và thông báo trong phiên, ngừng khi mất subscriber. FCM không thuộc bản chạy. Không triển khai Functions hoặc thay đổi billing. Xem [hạn mức](FREE_TIER_LIMITATIONS.md).

## Bản Cloud sau phê duyệt

Đã phát hành Rules của commit b505c74 với cập nhật quyền và giới hạn truy vấn ở 4db83f4. Nội dung cuối đối chiếu theo SHA-256 trong FIREBASE_SETUP.md. Không có thay đổi Rules khi bổ sung kiểm thử tranh chấp. Cấu hình Cloud mở Firestore, Guest và Demo giữ đường dữ liệu cũ. Tách bài kiểm thử ghi cloud sang source app/src/cloudQa chỉ dùng khi bật cờ riêng, trên thiết bị thử sạch với hai tài khoản tạm. Không tạo phiếu hợp lệ tác động bộ đếm chung. Ghi báo cáo đầy đủ chạy qua Emulator Suite. Giữ FCM khóa theo ngân sách.
