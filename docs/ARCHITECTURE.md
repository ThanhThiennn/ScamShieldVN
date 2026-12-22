# Kiến trúc và phạm vi đồ án

Tin nhắn gây áp lực, liên kết nhái thương hiệu và ảnh biên lai thiếu ngữ cảnh dễ khiến người nhận hành động vội. ScamShield VN giúp người dùng kiểm tra tín hiệu trước khi chia sẻ thông tin hay giao hàng. Điểm là tổng trọng số theo quy tắc, không phải xác suất đã hiệu chuẩn.

## Luồng Android

Một module app. Kotlin, Compose Material 3, Navigation và MVVM. Các đường dẫn Kotlin bên dưới tương đối với app/src/main/java/vn/scamshield/. MainActivity nhận action hộp thư cố định. ScamShieldApp điều phối core/navigation/Screen.kt, đổi hồ sơ theo UID, hủy trạng thái nhạy cảm của lượt quét cũ. ShieldApplication và data/remote/Cloud.kt khởi tạo theo chế độ build. Không dùng môi trường demo để chọn dự án cloud.

- **Quét**. feature/scan/ScanScreens.kt và feature/qr/QrScreen.kt đưa nội dung sang feature/ScanViewModel.kt để người dùng kiểm tra. QR đọc bằng CameraX và ML Kit. domain/RuleEngine.kt nhận dạng yêu cầu OTP hoặc mật khẩu (+40), áp lực (+20), phần thưởng (+20) và cộng các tín hiệu URL từ domain/UrlRules.kt. Có lọc một số câu phủ định. Giới hạn 0–100, dưới 35 là LOW, từ 35 là SUSPICIOUS, từ 70 là HIGH. Có thể bỏ sót nội dung không dấu, xuống dòng hoặc tên miền lạ. Không đánh giá độ chính xác trên dữ liệu thực.
- **Bill**. feature/bill/BillScreen.kt → BillOcrViewModel → data/ocr/MlKitBillTextRecognizer.kt → domain/BillParser.kt, BillAmounts.kt. Photo Picker cấp quyền đọc URI. Giới hạn kích thước giải mã, xoay theo EXIF, OCR tại máy. Người dùng kiểm tra năm trường và xác nhận tiền. Phí, số dư, thông tin thiếu và thời gian bất thường được giải thích riêng. Ảnh không chứng minh đã chuyển tiền. Luôn kiểm tra ứng dụng ngân hàng. Không phát HIGH từ bill, không đưa vào AI.
- **Lịch sử**. data/local/HistoryDatabase.kt và RoomHistory.kt theo hồ sơ. Schema 2, giữ migration từ 1. Trang chủ chỉ quan sát kết quả gần nhất. Lịch sử đầy đủ tải khi mở màn hình. Dữ liệu khách chia sẻ giữa những người dùng chung bản cài, cần xóa sau demo. Xóa lịch sử Room không xóa phiếu đã gửi.
- **Auth**. feature/auth/AuthViewModel.kt theo dõi FirebaseAuth, đăng ký email, xác minh, làm mới token, đăng nhập và đăng xuất. Không cần đăng nhập cho OCR hay phân tích cục bộ. Xác minh email cần cả ở ứng dụng lẫn Rules.
- **Cộng đồng**. CommunityScreen → CommunityViewModel → data/remote/FirestoreCommunity.kt. Chuẩn hóa theo loại, dùng khóa băm để tra cứu. Một giao dịch cập nhật reportLimits/{uid}, reportLimits/{uid}/votes/{key}, targets/{key} và trends/{reason}. Rules kiểm tra thay đổi đồng thời và đúng một lượt. Đây là tín hiệu cộng đồng. Không có cơ sở kết luận pháp lý hoặc đánh giá xu hướng theo thời gian từ bộ đếm lũy kế.
- **Người thân**. FamilyScreen → FamilyViewModel → data/remote/FirestoreFamily.kt. Mã cá nhân dùng cho lời mời trực tiếp. links/{sender~recipient} giữ cặp UID, thời gian và trạng thái pending/active. Chỉ người nhận chấp thuận. Hủy bằng xóa liên kết. Khi quét HIGH mới, báo cho người thân đang liên kết qua inbox/{uid}/alerts/{event} và limits/{sender}. Chỉ gồm mã liên kết, mã người gửi, thời gian và cờ đã đọc. Không có ảnh, tin nhắn hay số tài khoản. Khi hủy, chặn gửi mới, vẫn giữ cảnh báo trước đó.
- **Thông báo**. StateFlow dùng chung với vòng đời Compose và listener được gỡ qua awaitClose. ForegroundFamilyNotifications.kt chỉ hiển thị thông báo chung sau khi kiểm tra lại liên kết. functions/ là mã tham khảo. Xem [giới hạn Spark](FREE_TIER_LIMITATIONS.md).

## Ranh giới kiểm thử

Unit test kiểm tra quy tắc, parser, cache và chính sách sự kiện. Android instrumentation dùng SDK thật với dịch vụ giả lập, camera vật lý cần kiểm tra riêng. Rules chạy trên Local Emulator Suite, backend dùng Admin SDK hướng vào emulator cùng hàm gửi thay thế. [Kết quả](TEST_REPORT.md) và [việc phối hợp với Sơn](INTEGRATION_GUIDE.md).

## Hợp đồng giữa các module

Thiên phụ trách OCR, Room, cộng đồng, bảo vệ gia đình, Firebase, QA và phát hành. Sơn phụ trách nguồn phân tích và các module AI. Luồng văn bản có bước duyệt. QrScreen chuyển văn bản đã kiểm tra sang ScanViewModel.prepareDraft, từ chối trống, URL không hợp lệ hoặc quá giới hạn. Chỉ khi người dùng chọn Phân tích mới tạo ScanResult. MainActivity nhận ACTION_SEND text/plain hoặc image/*, kể cả onNewIntent. platform/SharedContent.kt đưa văn bản vào prepareDraft hoặc ảnh content có quyền đọc sang BillOcrViewModel. Chỉ đọc một nguồn, giới hạn 12 MiB trước giải mã, lấy mẫu xuống khoảng 2,5 triệu pixel và preview tối đa 1.200 px mỗi chiều.

Kết quả duy nhất đến từ RuleEngine. Quyết định và điểm trong ScanResult được dùng cho Room và giao diện, HIGH kích hoạt luồng cảnh báo. Khi người dùng đồng ý tra cứu trên kết quả, UrlReportTarget.extract tạo tối đa ba khóa băm không lưu trong Room. FirestoreCommunity.lookupTargets đọc song song, lấy số phiếu lớn nhất. RuleEngine.withCommunity cộng 10 điểm từ một phiếu, 20 từ ba phiếu, duy nhất một lần, giới hạn 100. Không thêm điểm khi lỗi hoặc không có phiếu. ScanViewModel.applyVotes kiểm tra ID, cập nhật Room cùng khóa và chỉ phát HIGH nếu vừa vượt ngưỡng. Người phân tích vẫn có thể tự tạo phiếu, nên số lượt chỉ là tín hiệu yếu.

Luật mới xét thêm hồ sơ định danh (+35), tự xưng tổ chức kèm yêu cầu (+15), chuyển sang tài khoản mới (+35), tiền trước và điều khiển từ xa (+35 mỗi loại). Mỗi mã luật chỉ xuất hiện một lần. Dùng Dispatchers.Default khi phân tích. URL không tự tải. Hành động mở ngoài chỉ xuất hiện với QR URL rõ ràng có HTTPS và điểm 0, có xác nhận riêng.

GeminiExplanationCard giữ phần giải thích cục bộ. Nếu bật cờ thử nghiệm Cloud, explanationPrompt chỉ đọc loại, điểm, mức và mã cho phép từ explanationInput(). GeminiRequest thực hiện một lượt theo yêu cầu, timeout 25 giây. ExplanationValidation nhận JSON bốn trường và chặn một số đầu ra sai. Không có công cụ hành động hay đường ghi ngược vào điểm. Bill bị loại. PracticeScreen dùng chín tình huống cục bộ, lưu đáp án và bước xem giải thích bằng rememberSaveable, tính lại điểm sau tái tạo.

Guest không khởi tạo app Firebase mặc định, Demo dùng project demo-scamshield-vn, Cloud dùng JSON đã kiểm tra và Rules đã phát hành ngày 22/12/2026. Mặc định chạy Khách nếu không chỉ rõ chế độ.
