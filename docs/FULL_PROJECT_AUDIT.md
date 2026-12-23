# Kiểm toán tích hợp ScamShield VN 0.5

Đã đối chiếu tài liệu Word đề xuất gốc trong docs, lịch sử Git và mã nguồn. Tên tệp Kotlin dưới đây tính từ `app/src/main/java/vn/scamshield/`. Đọc [báo cáo QA](TEST_REPORT.md) để xem kết quả chạy cụ thể và [bảng phát hành](RELEASE_GUIDE.md) để nhận đúng APK.

## Đợt bàn giao PR #5

Xem [ma trận yêu cầu đề xuất, source, bằng chứng và giới hạn](../REPORT_INPUT_INDEX.md), [QA mới](../PROGRESS.md) và [APK](../APK_MANIFEST.md). Mã fcaba0a giữ ngưỡng, bổ sung nhận diện OTP cách dấu chấm, ký tự tên miền tương tự và tách cấu hình Demo. Gemini dừng thử nghiệm, giải thích ngoại tuyến độc lập. Đọc các mốc dưới theo thời điểm tương ứng.

## Cập nhật 23/12/2026

PR #4 đã được Sơn merge vào main ở 8f11119. Cây nguồn tích hợp 95d1f9f có cùng nội dung. ScanViewModelSafetyTest bổ sung năm ca về xác nhận cảnh báo khi ít phiếu, phản hồi đến muộn, tính duy nhất của HIGH và xác nhận URL gắn với kết quả QR. Xem [quy trình thử Cloud Debug](MANUAL_SETUP.md).

## Đợt sau f409ef7

Đối chiếu lại Word, không sửa đề xuất. [Kết quả kiểm thử](TEST_REPORT.md) phân biệt bản chuẩn, QA và dữ liệu cũ.

| Yêu cầu | Thay đổi và bằng chứng | Giới hạn |
|---|---|---|
| Luật và URL ngoại tuyến | domain/RuleEngine.kt, UrlRules.kt, SignalContextTest và [48 mẫu không đổi](RULE_ENGINE_EVALUATION.md) | Tín hiệu cú pháp không kết luận được đích chuyển hướng |
| Session, quyền, coroutine | AuthViewModel, ScamShieldApp, ForegroundFamilyNotifications, Cloud.kt, SessionLifecycleTest, CloudPairTest và CloudLogoutTest | Chưa thử tải kéo dài hoặc đồng thời hai điện thoại |
| Gemini | GeminiRequestTest kiểm tra hủy, backoff, lỗi lồng và giới hạn. CloudGeminiProbeTest tách yêu cầu tối giản và có schema | Gặp lỗi kèm dấu hiệu billing. Không đủ điều kiện nghiệm thu online |
| Giao diện và phát hành | Đã kiểm tra HomeScreen và Components trên AVD rộng 320 dp với chữ 180% và khoảng 610 dp với chữ 100%. Release khóa Gemini, cấu hình mạng riêng cho Demo | Cần [kiểm tra thiết bị và chữ ký](DEVICE_AND_INTEGRITY.md) |

## Mốc nhận bàn giao

Sơn đã gộp ac9cc8b và 1524230 vào 2ec3740. Nhánh integration/scamshield-0.4 tại 85c0492 đã chứa cả hai. Giữa 1524230 và 85c0492 có 45 tệp đổi, +1.247/−73 dòng. Dùng `git diff --name-status 1524230 85c0492` để lấy đủ đường dẫn. Nhánh integration/final-scamshield-vn kế thừa nguyên tác giả và lịch sử. Sơn đã hợp nhất PR #4 sau mốc bàn giao này.

| Yêu cầu | Thực trạng ở 85c0492 và vấn đề | Xử lý trên bản tích hợp | Bằng chứng kiểm thử và giới hạn |
|---|---|---|---|
| Tin nhắn và điểm | domain/RuleEngine.kt, domain/Contracts.kt. Có luật và ngưỡng, thiếu tín hiệu định danh và giả danh | NFKC, bỏ ký tự định dạng ẩn, thêm xin giấy tờ, tự xưng tổ chức kèm yêu cầu, chuyển sang tài khoản mới. feature/ScanViewModel.kt tính nền | RuleEngineTest, RuleEngineRegressionTest, IntegrationSignalsTest và [48 mẫu](RULE_ENGINE_EVALUATION.md). Không suy rộng ra thực tế |
| URL | domain/UrlRules.kt phân tích URI và IDN, gộp lý do chưa đầy đủ | Lọc ký tự điều hướng, phát hiện thêm IPv4 trong tin, biến thể Unicode, thay số và tách nhãn. Không truy cập đích | UrlRulesTest và IntegrationSignalsTest. Thiếu dữ liệu danh tiếng bên ngoài |
| Tra cứu → điểm | domain/UrlReportTarget.kt, feature/scan/UrlCommunityCard.kt trước đây chỉ hiện số báo cáo URL | Tối đa một URL hợp lệ, một số di động và một STK có nhãn. Bấm tra cứu mới đọc Firestore. Tính một tín hiệu, cập nhật cùng ID và xét lại HIGH | LocalFirebaseTest. Ghi báo cáo cách ly ở Emulator. Chưa kiểm chứng độ tin cậy của phiếu |
| QR | feature/qr/QrPayload.kt và QrScreen.kt đã có CameraX, quyền và ML Kit. Thiếu sao chép | Hiển thị máy chủ, sao chép, chặn scheme lạ. feature/scan/ScanScreens.kt yêu cầu xác nhận riêng sau phân tích cho HTTPS rõ ràng, điểm 0 | QrDecodeTest dùng QR tổng hợp. Cần thử ống kính, từ chối quyền và hộp thoại trên máy thật |
| Chia sẻ | MainActivity.kt, ScamShieldApp.kt, platform/SharedContent.kt, app/src/main/AndroidManifest.xml đã có SEND, singleTop và onNewIntent | Kiểm tra MIME, quyền đọc và URI, xử lý nội dung một lần. Không tự chấm điểm hay gọi AI | SharedImageTest gồm ảnh, text, URL và đổi cấu hình. Chưa kiểm tra mọi trình cung cấp tệp |
| Bill | feature/bill/BillScreen.kt, domain/BillParser.kt, data/ocr/MlKitBillTextRecognizer.kt từng mở lại nguồn ba lần | Đọc luồng có giới hạn, dùng cùng dữ liệu cho EXIF và pixel, giữ sửa tay. OCR tại máy | BillParserTest, BillOcrTest. Chỉ đối chiếu, cần xem sao kê |
| Room | data/local/HistoryDatabase.kt, RoomHistory.kt | Giữ schema 2, migration 1→2 và phân vùng chủ sở hữu | RoomHistoryTest. Lịch sử khách dùng chung trên bản cài |
| Auth và cộng đồng | data/remote/Cloud.kt, FirestoreCommunity.kt, feature/auth/AuthViewModel.kt | Giữ project, Rules và các giao dịch. Demo hỗ trợ ADB loopback. Không đổi cấu hình riêng | LocalFirebaseTest, CloudPairTest và rules-tests. Không gửi phiếu công khai khi test cloud |
| Người thân | data/remote/FirestoreFamily.kt, feature/family/FamilyViewModel.kt | Giữ đồng thuận, giới hạn HIGH, hộp thư, thông báo cục bộ | LocalFirebaseTest và CloudPairTest. Thiếu hai thiết bị vật lý cùng lúc |
| Gemini | feature/scan/GeminiExplanation.kt, GeminiRequest.kt, OfflineExplanation.kt đã có yêu cầu SDK và fallback. Bật mặc định trước cấu hình, nhận văn bản tự do | Chặn theo build, App Check, giới hạn lượt, JSON bốn trường và ExplanationValidation.kt | ExplanationPromptTest, GeminiRequestTest, OfflineExplanationTest. Trên 74c8be8 AVD nhận đủ bốn mục từ Gemini thật, điểm 80/100 không đổi. Sau đó có lỗi dịch vụ. Từ ae2c809 có CloudGeminiTest và thông báo riêng, xem [kết quả từng lượt](TEST_REPORT.md). Chưa kiểm chứng Play Integrity |
| Luyện phản xạ | feature/practice/PracticeScreen.kt đã có 5 câu và giao diện. Chưa test, điểm có thể tăng khi bấm dồn | 9 tình huống, trạng thái dựa trên đáp án, có giải thích, khôi phục và tổng kết | PracticeTest. Nội dung biên soạn ngoại tuyến, chưa có hội thoại AI |
| Safe Browsing và gỡ link | Không có client hoặc cơ chế giữ credential ngoài APK | Chỉ phân tích tĩnh và tra cứu cộng đồng | Không kiểm tra dịch vụ Google, không gửi request tới URL mẫu |
| LiteRT | Không có model phân loại, dữ liệu cấp phép hay tập đánh giá độc lập | Giữ luật. ML Kit dùng cho OCR và QR. Có thí nghiệm mô hình offline Python | [597 SMS ngoài bộ hồi quy](SMS_EXPERIMENT.md), nhãn gộp spam, chưa xuất LiteRT |
| FCM | data/push và functions có mã tham khảo | Giữ tắt push nền. Firestore và thông báo tại máy khi đang hoạt động | Backend dùng cổng gửi giả lập. Không có xác nhận FCM thật |

## Tệp tích hợp dùng chung

- Navigation thêm Practice trong core/navigation/Screen.kt, HomeScreen tại feature/home, dự thảo từ Share và QR ở ScamShieldApp. Giao diện dùng Material 3, theme sáng và tối hiện hữu. Không có màn hình chờ giả cho AI.
- Manifest thêm ACCESS_NETWORK_STATE và hai bộ lọc SEND. Không có READ_SMS. Bản Cloud dùng applicationId vn.scamshield, khác hai bản thử.
- app/build.gradle.kts và gradle/libs.versions.toml dùng Firebase BoM hiện có. Sơn thêm firebase-ai, debug App Check và release Play Integrity. Bản tích hợp khai báo trực tiếp thư viện JSON cho kiểm tra phản hồi. Giữ nguyên toolchain.
- Không đổi firestore.rules, schema Room, cấu hình production hay tiêu đề nhóm từ main. Kiểm tra thay đổi sau mốc Sơn bằng `git diff --stat 85c0492 HEAD`.
