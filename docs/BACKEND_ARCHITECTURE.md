# Kiến trúc backend và ranh giới tin cậy

## Bổ sung 0.7

- [Google](backend/16_google.svg) và [Facebook](backend/17_facebook.svg) cung cấp chứng thực cho Firebase Authentication. Xem [thiết kế](AUTHENTICATION_DESIGN.md), [liên kết](backend/18_link.svg), [vòng đời phiên](backend/19_session.svg). Cổng xác thực yêu cầu cả email có nội dung và email_verified khi nghiệp vụ yêu cầu xác minh. UID đến từ phiên Firebase. Không dùng tên hoặc email làm khóa.
- [Đường gửi HIGH](backend/22_fcm.svg) bổ sung pushOwners vào lược đồ cũ. Giao dịch xác nhận thiết bị cập nhật chủ sở hữu. Đăng ký cũ mất hiệu lực khi ánh xạ thay đổi. Người nhận phải có liên kết còn hiệu lực tại thời điểm kiểm tra. Có khoảng trễ từ lúc chốt giao dịch tới khi gửi ra mạng. Không thể thu hồi tin đã chuyển cho FCM.
- [Safe Browsing](backend/21_safe.svg) tách khỏi nguồn điểm URL. Callable trong Emulator chỉ kiểm tra hai mã mẫu. Máy chủ loopback có đường v5 riêng, không deploy. Xem [giới hạn và quy trình thử](SAFE_BROWSING.md).
- Bộ mô phỏng dùng Node 22.24.0. Thiết kế tổng quan và sơ đồ cũ số 01–15 được đọc cùng các sơ đồ 16–22.

## Các thành phần đang chạy

Ứng dụng Kotlin dùng Compose Material 3. ViewModel giữ trạng thái UI và gọi repository qua coroutine. Phân tích đầu vào và kiểm tra số tiền chạy trên thiết bị. Room lưu lịch sử theo chủ sở hữu, Firestore giữ dữ liệu phối hợp và Firebase Authentication phát hành danh tính. Không dùng Realtime Database. Các chức năng mới có giới hạn triển khai riêng.

| Chế độ | Dữ liệu | AI và thông báo |
|---|---|---|
| Guest | Room tại máy, không cần phiên Firebase | Giải thích tại máy, không gọi Gemini. |
| Demo | Auth 9099, Firestore 8080 tại máy chủ Emulator. AVD dùng 10.0.2.2. | Nút mô phỏng. Bài kiểm thử riêng đọc fixture từ Emulator. Không gửi FCM thật. |
| Cloud | Project scamshieldvn-mmb, Firestore (default) ở asia-southeast1 theo lần đọc cấu hình | Firebase AI Logic chỉ cho cấu hình nội bộ có opt-in. Cảnh báo Firestore và thông báo cục bộ trong phiên. Không có Functions production trong đợt này. |

## Đăng nhập và đổi tài khoản

AuthViewModel nhận thay đổi từ FirebaseAccounts qua AuthStateListener. Xác minh email cần reload và làm mới ID token. UID trong token là nguồn nhận diện của Rules. Đăng nhập thành công không đồng nghĩa có quyền đọc mọi tài liệu. Quy tắc verified kiểm tra phiên, email và email_verified. App Check xác thực nguồn ứng dụng, không thay thế quyền tài khoản. Không áp dụng trạng thái enforcement của AI cho Firestore hay Auth.

Khóa hồ sơ thay đổi theo UID. Khi đổi tài khoản, Compose dựng lại ProfileApp, kho ViewModel cũ được dọn, các tác vụ theo vòng đời bị hủy và thông báo cũ được thu hồi. Mỗi repository gắn với một chủ cụ thể. Giao dịch kiểm tra lại phiên khi được chạy lại. Không đưa mật khẩu, mã xác minh hoặc ID token vào nhật ký nghiệm thu.

## Tính nhất quán của báo cáo cộng đồng

1. Chuẩn hóa đối tượng theo loại. Tạo khóa có tiền tố loại, tra tài liệu votes của UID đang xác minh. Không hiển thị danh sách ai đã báo cáo cho người khác.
2. Transaction Android đọc trước khi ghi. Nếu phiếu tồn tại thì trả DuplicateReport. Nếu chưa có, ghi votes, reportLimits, tăng targets và trends bằng increment. Tất cả cùng thành công hoặc cùng bị từ chối. SDK cho phép tối đa ba lần chạy giao dịch.
3. Rules dùng getAfter để so khớp thời gian máy chủ, lý do, khóa và hai bộ đếm. Không thể chỉ tăng một bộ đếm hoặc ghi thêm trường nội dung. UID khác có thể bỏ phiếu trên cùng mục. Hai giao dịch cùng UID tranh chấp một phiếu chỉ được tính một lần.
4. Một triệu chứng cần phân biệt khi hết thời gian chờ là máy chủ có thể đã nhận commit. Đọc lại phiếu trước khi gửi tiếp. Mất mạng không được coi là ghi thành công. Chưa có bằng chứng về danh tính ngoài email hay việc một phiếu là đúng sự thật.

## Đồng thuận và cảnh báo

Mối quan hệ có hướng ở bước mời, có hiệu lực hai chiều sau chấp thuận. Liên kết ngược không được tồn tại đồng thời. Chỉ thành viên thứ hai được chuyển pending thành active. Hai bên đều có thể hủy. Transaction phía app đọc lại trạng thái và thời điểm tạo để tránh áp thao tác cũ lên lời mời mới.

Phía ứng dụng chỉ phát sự kiện cho kết quả HIGH ngoài biên lai. Nếu một hoặc hai phiếu làm nâng mức lên HIGH thì cần xác nhận bổ sung. Ghi đồng thời alerts và limits, trong đó event liên kết cả hai tài liệu, at bằng request.time. Rules kiểm tra quan hệ còn hiệu lực sau ghi và giới hạn mỗi chiều một lần/phút. Một client tự sửa có thể tự tạo cảnh báo hợp lệ cho người thân đã liên kết. Không có bằng chứng mật mã phía server về điểm HIGH vì nội dung được giữ tại máy.

Hộp thư là nguồn chính. Listener cục bộ chỉ xử lý thay đổi ở tiền cảnh sau khi đã lập đường cơ sở, bỏ qua bản ghi đang chờ ghi và kiểm tra lại liên kết trước khi thông báo. Mỗi phiên phải cấp quyền theo nền tảng. Nếu từ chối, người nhận tự mở hộp thư.

## Dịch vụ đặc quyền

- Callable familyDevice nhận hành động begin, confirm, remove. UID đến từ ngữ cảnh xác thực. Begin đặt thử thách gửi tới thiết bị. Chỉ khi xác nhận nonce mới chuyển sang đăng ký có hiệu lực. Mỗi lần bắt đầu cách nhau ít nhất 30 giây. Thu hồi đăng ký khi tắt hoặc đăng xuất theo khả năng kết nối. Cắt một liên kết loại bỏ quyền gửi của cặp đó, không xóa đăng ký dùng cho người thân khác.
- familyPush xử lý sự kiện tạo alert. Đọc lại alert, liên kết, giới hạn gửi, đăng ký và claim trong transaction. Ghi claim trước khi gửi. Cách này hạn chế gửi lặp khi trigger chạy lại, nhưng sự cố sau claim có thể làm mất lần gửi. Không bảo đảm exactly-once hoặc giao tới thiết bị.
- Admin SDK bỏ qua Rules. Quyền triển khai, IAM của service account và kiểm tra đầu vào từng handler là các lớp khác nhau. Không đưa bí mật máy chủ vào Android. Không cho client ghi cache chung. Dự án Spark giữ PUSH_ENABLED=false và tự khởi tạo FCM tắt. Các thử nghiệm backend dùng hàm gửi giả lập.
- Gemini chỉ chọn mã ưu tiên từ tập có sẵn. Trước khi dùng giới hạn quyền ở tài khoản xác minh, App Check và sự đồng ý. Kiểm tra hạn dùng, model và schema khi đọc lại. Chi tiết ở AI_CACHE_DESIGN.md. Kiểm tra UID ở client không tương đương một chính sách IAM bắt buộc trên Google API.

## Phục hồi và kiểm thử

Dùng dự án demo-scamshield-vn riêng. Không chạy rules-tests trên emulator chứa dữ liệu cần giữ vì bộ kiểm thử làm trống dữ liệu thử. Không chạy lệnh deploy. Đối chiếu DATABASE_TEST_REPORT.md, SECURITY_TEST_REPORT.md và DATA_DICTIONARY.md để phân biệt bằng chứng hiện tại với kiểm thử lịch sử.

Tham khảo [Firestore Security Rules](https://firebase.google.com/docs/firestore/security/rules-conditions), [giao dịch](https://firebase.google.com/docs/firestore/manage-data/transactions), [quản lý FCM token](https://firebase.google.com/docs/cloud-messaging/manage-tokens) và [điều kiện triển khai Functions](https://firebase.google.com/docs/functions/get-started).


## Sơ đồ có thể chỉnh sửa

Trong bản mã nguồn, xem thư mục backend với [giao dịch báo cáo](backend/04_tuan_tu.svg), [Room v3](backend/05_room.svg), [Firestore](backend/06_firestore.svg), [đăng nhập](backend/10_dang_nhap.svg), [đồng thuận](backend/11_lien_ket.svg), [FCM](backend/12_fcm.svg), [đọc bản lưu](backend/13_cache_hit.svg), [thiếu bản lưu](backend/14_cache_miss.svg) và [ranh giới quyền](backend/15_bao_mat.svg). Bộ bàn giao có thêm PNG trong So_do.
