# Tích hợp với Sơn

## Cập nhật sau merge

Tiếp tục trên [PR #5](https://github.com/ThanhThiennn/ScamShieldVN/pull/5), checkpoint f409ef7. Giữ nguyên tác giả, không rebase hay force push. Nhóm thay đổi mới gồm Gemini có giới hạn và hủy, tín hiệu SMS/URL theo ngữ cảnh, benchmark SMS offline, quản lý vòng đời phiên và bố cục chữ lớn, chính sách mạng và Release, EXIF và test JPEG, kiểm tra trạng thái đăng xuất ở tiến trình mới. Không đưa ảnh chụp AVD, tệp CSV, APK, cấu hình máy hay dữ liệu xác thực vào PR.

Sơn đã bổ sung 95d1f9f và merge PR #4 tại 8f11119. Hai commit có cùng cây mã nguồn. Kiểm thử App Check và Gemini tiếp nối trên nhánh integration/final-scamshield-vn. Không cần merge lại PR #2, #3 hoặc #4.

## Lịch sử nhánh integration/final-scamshield-vn

- Thiên đưa OCR và chế độ build vào 2f673bd, Firestore và người thân vào b505c74, push tham khảo 8b51a1e, hồi quy eaca165, Spark 4db83f4, Rules test c297153, Cloud 47294f8. Tài liệu c5825a9, 3420aa2 và 1524230.
- Sơn phát triển quét và luyện tập ở 0b2c968, merge 2ec3740 với nhánh Thiên, nối luồng f4fd321, ADB loopback 72a2fb1, P0 43d9050, Gemini và fallback 85c0492. Đã có ac9cc8b của main. Không cherry-pick lại.
- Sau 85c0492, 198a631 hoàn thiện luyện tập, 5a0578f giới hạn AI và kiểm tra JSON, 789b26b nối tín hiệu, QR và cộng đồng, e66b8be sửa chia sẻ và giải mã bill. Bốn commit gồm 30 tệp mã và cấu hình. Commit tài liệu không thay đổi APK.
- Giữ [PR #2](https://github.com/ThanhThiennn/ScamShieldVN/pull/2) và [PR #3](https://github.com/ThanhThiennn/ScamShieldVN/pull/3) để đối chiếu. Chỉ xem xét merge nhánh cuối sau duyệt. Ưu tiên merge commit để giữ tác giả. Không merge riêng các PR cũ sau đó.
- Kiểm tra `git fetch origin --prune`, `git log --oneline 85c0492..HEAD`, `git diff --name-status origin/main...HEAD`, và `git merge-tree --write-tree --name-only origin/main HEAD`. Nếu nhánh gốc tiến thêm, đối chiếu phần chênh trước khi hợp nhất, chạy lại kiểm thử liên quan. Các thay đổi mới sau 8f11119 cần PR riêng và xác nhận trước khi merge.

## Lưu trữ hướng dẫn PR #2 trước khi Sơn tích hợp

Các số liệu tệp, trạng thái thiếu module và đề xuất dưới đây chỉ áp dụng tại 1524230. Xem [bảng hiện tại](FULL_PROJECT_AUDIT.md).

Nhánh feat/thien-bill-community-family tách từ e32d948. Đã xác nhận GitHub CLI, origin https://github.com/ThanhThiennn/ScamShieldVN.git và quyền của phiên hiện tại. Trong quá trình QA, main cập nhật từ e32d948 sang ac9cc8b, chỉ đổi tiêu đề README. Giữ nguyên tiêu đề nhóm và lớp. Không merge main. Lúc đối chiếu còn thấy feat/bill-ocr và import/scamshield-vn, không thấy nhánh tính năng mới của Sơn trên origin. Không kết luận về mã chưa push hoặc repo khác.

## Đối chiếu đề xuất đồ án

Tham chiếu tài liệu DOCX đặt cục bộ trong docs, không đưa file gốc lên Git. Đường dẫn Kotlin tương đối với app/src/main/java/vn/scamshield/. Xem [kết quả thực tế](TEST_REPORT.md).

| Hạng mục | Trạng thái trên nhánh | Điểm phối hợp |
|---|---|---|
| Tin nhắn | Có phân tích thủ công và test | Sơn, feature/scan/ScanScreens.kt. Xem lại câu không dấu và xuống dòng |
| URL | Có kiểm tra cục bộ | Sơn, domain/UrlRules.kt. Thử thêm tên miền tương đồng và chuỗi chuyển hướng |
| Rule Engine | Có chấm điểm theo quy tắc | Sơn, domain/RuleEngine.kt. Chưa đánh giá độ chính xác tổng thể |
| QR | Có CameraX, ML Kit và test ảnh QR | Sơn, feature/qr/QrScreen.kt. Chưa thử camera máy thật |
| Bill | Có OCR và đối chiếu ngoại tuyến | Thiên, feature/bill và data/ocr. Không gửi ảnh sang AI |
| Room | Có lịch sử, migration và lọc chủ sở hữu | data/local và feature/history. Thử nâng cấp trên máy thật |
| Cộng đồng | Đã triển khai, đã phát hành Rules | Thiên, feature/community, data/remote/FirestoreCommunity.kt, firestore.rules |
| Gia đình | Có mời, đồng ý, hủy, cảnh báo và hộp thư | Thiên, feature/family và data/remote/FirestoreFamily.kt. Đã thử liên kết, HIGH, đánh dấu đã đọc và hủy trên Emulator và cloud |
| Share Intent | Chưa thấy ACTION_SEND trong manifest, đã có prepareDraft và BillOcrViewModel.read | Sơn, app/src/main/AndroidManifest.xml và MainActivity.kt. Tách text/plain và image, kiểm tra URI và quyền trước khi chuyển màn |
| Gemini | Mới có hợp đồng ExplanationProvider, chưa có triển khai Gemini | Sơn, feature/scan/ScanScreens.kt. Bảo vệ nội dung, không nhúng secret, chỉ cân nhắc khi phù hợp ngân sách |
| Luyện phản xạ | Thiếu màn hình và route | Sơn, core/navigation/Screen.kt, ScamShieldApp.kt và feature/home/HomeScreen.kt. Có thể dùng kịch bản soạn sẵn ngoại tuyến |
| Safe Browsing | Chưa thấy SDK hay yêu cầu mạng tương ứng | Sơn, cân nhắc lớp riêng cho URL, không gửi URL riêng tư khi chưa được phép |
| LiteRT/TFLite | Chưa thấy model hoặc pipeline suy luận | Sơn, cần bộ dữ liệu đánh giá trước khi kết hợp điểm |
| Notification | Hộp thư và thông báo Android khi đang mở. Push FCM bị giới hạn ngân sách | Thiên, feature/family/ForegroundFamilyNotifications.kt, data/push, functions. Không có push nền |

## Trước khi tích hợp

1. Yêu cầu Sơn cung cấp nhánh khi đã sẵn sàng. Fetch lại, đối chiếu git diff --name-only từ merge base, chạy git merge-tree --write-tree trên hai ref đã commit để kiểm tra xung đột mà không đổi cây làm việc. Không ép ghi đè hoặc xóa thay đổi chưa commit.
2. Tích hợp trên nhánh thử sau khi nhóm duyệt. Bảo toàn MainActivity.onNewIntent và action mở hộp thư khi thêm Share Intent. Không dùng tài khoản, event ID hoặc token do intent ngoài cung cấp để quyết định quyền.
3. Kiểm tra các điểm dễ xung đột ở ScamShieldApp, Screen, HomeScreen, ScanViewModel, Contracts, AuthViewModel, ShieldApplication, app/build.gradle.kts và catalog. Dùng một FirebaseApp mặc định, giữ applicationId tách biệt. Chỉ phát HIGH một lần cho lượt quét mới. Không phát từ lịch sử hoặc bill.
4. So sánh Rules trước mọi thay đổi. Không dùng wildcard rộng hay deploy toàn bộ. Chạy lại ba chế độ, test Rules, test Android trên AVD và kiểm thử thủ công sau tích hợp. Chỉ merge PR khi nhóm đã duyệt.

## Nội dung Draft PR

**Hoàn thiện Bill OCR, cộng đồng và bảo vệ người thân trên Firebase Spark**

- Đọc ảnh trên thiết bị, kiểm soát bộ nhớ, cho sửa kết quả và lưu lịch sử theo hồ sơ.
- Báo cáo theo giao dịch, lịch sử riêng có phân trang, quản lý liên kết đồng thuận, nhận cảnh báo trong ứng dụng và tùy chọn thông báo cục bộ.
- Tách bản khách, demo và cloud. Giữ push ở mức mã tham khảo. Không thay đổi billing. Đã phát hành Rules riêng sau khi được phép, không deploy tự động khi merge.
- Nhờ Sơn review luồng HIGH, navigation, cờ Gradle, dữ liệu cá nhân và [diff Rules](FIRESTORE_RULES_DIFF.md). Phạm vi thử cloud được ghi trong TEST_REPORT.md, chưa thử máy vật lý. Kiểm tra [báo cáo](TEST_REPORT.md) và [kịch bản](DEMO_GUIDE.md).

## Hợp đồng để ghép tính năng mới

- Text và QR → ScanViewModel.prepareDraft rồi chờ thao tác Phân tích. Hình ảnh từ nguồn ngoài cần kiểm tra MIME, URI content và quyền tạm thời trước khi chuyển tới BillOcrViewModel.read. Chưa thêm intent-filter của Sơn.
- ScanResult từ RuleEngine là nguồn điểm duy nhất của SMS, URL và QR. Không sửa mốc 35 và 70. Room lưu kết quả theo chủ sở hữu. HIGH chỉ phát ra từ lượt phân tích mới, không phát từ bill hoặc mở lịch sử.
- CommunityRepository.lookup gọi theo yêu cầu, hiển thị tín hiệu tách biệt. Không đồng bộ hàng loạt nội dung người dùng hay tự thay đổi điểm. ExplanationProvider trả văn bản cho ExplanationInput từ ScanResult, không giao cho AI quyền xác định điểm hoặc nhận ảnh. Chưa nối UI Gemini.
- AuthViewModel theo dõi thay đổi hồ sơ qua một collector, dọn thông báo khi đổi tài khoản và sau đăng xuất. Không tạo thêm FirebaseApp mặc định trong luồng mới. Đóng màn hình cũ khi chuyển hồ sơ.

## Nhóm commit

- 2f673bd — OCR ngoại tuyến, cấu hình Gradle và các chế độ build.
- b505c74 — báo cáo cộng đồng, liên kết gia đình, dữ liệu và điều hướng.
- 8b51a1e — mã backend push tham khảo và kiểm thử.
- eaca165 — kiểm thử Android, JVM, Rules và QR.
- 4db83f4 — tối ưu truy vấn, phân quyền phiếu, giới hạn tần suất, thông báo cục bộ và kiểm thử hồi quy.
- c297153 — kiểm thử thêm cho Rules đã phát hành.
- 47294f8 — bật Firestore cloud sau triển khai, kiểm thử tài khoản tạm, bổ sung hợp đồng dùng chung, dọn thông báo khi đăng xuất.
- Tài liệu — hướng dẫn tích hợp, release và demo. Lấy mã commit hiện tại qua git log --oneline e32d948..HEAD.

## Danh sách 78 tệp của nhánh so với e32d948

Không có JSON cấu hình thật, file DOCX, khóa ký, log hoặc APK trong danh sách. Tệp docs/FIRESTORE_RULES_DIFF.md chứa diff của quy tắc deny-all đã xác minh, không chứa thông tin đăng nhập.

```text
.gitignore
README.md
app/build.gradle.kts
app/src/androidTest/java/vn/scamshield/FixtureRegressionTest.kt
app/src/androidTest/java/vn/scamshield/LocalFirebaseTest.kt
app/src/androidTest/java/vn/scamshield/NotificationChecks.kt
app/src/androidTest/java/vn/scamshield/data/local/BillOcrTest.kt
app/src/androidTest/java/vn/scamshield/data/local/RoomHistoryTest.kt
app/src/cloudQa/java/vn/scamshield/CloudPairTest.kt
app/src/localFirebase/AndroidManifest.xml
app/src/localFirebase/res/xml/local_firebase_network.xml
app/src/main/AndroidManifest.xml
app/src/main/java/vn/scamshield/MainActivity.kt
app/src/main/java/vn/scamshield/ScamShieldApp.kt
app/src/main/java/vn/scamshield/ShieldApplication.kt
app/src/main/java/vn/scamshield/core/navigation/Screen.kt
app/src/main/java/vn/scamshield/data/local/HistoryDatabase.kt
app/src/main/java/vn/scamshield/data/local/RoomHistory.kt
app/src/main/java/vn/scamshield/data/ocr/MlKitBillTextRecognizer.kt
app/src/main/java/vn/scamshield/data/push/FamilyMessagingService.kt
app/src/main/java/vn/scamshield/data/push/FamilyPush.kt
app/src/main/java/vn/scamshield/data/remote/Cloud.kt
app/src/main/java/vn/scamshield/data/remote/FirestoreCommunity.kt
app/src/main/java/vn/scamshield/data/remote/FirestoreFamily.kt
app/src/main/java/vn/scamshield/domain/BillAmounts.kt
app/src/main/java/vn/scamshield/domain/BillParser.kt
app/src/main/java/vn/scamshield/domain/Community.kt
app/src/main/java/vn/scamshield/domain/Contracts.kt
app/src/main/java/vn/scamshield/domain/Family.kt
app/src/main/java/vn/scamshield/domain/PushPolicy.kt
app/src/main/java/vn/scamshield/feature/ScanViewModel.kt
app/src/main/java/vn/scamshield/feature/auth/AuthViewModel.kt
app/src/main/java/vn/scamshield/feature/bill/BillOcrViewModel.kt
app/src/main/java/vn/scamshield/feature/bill/BillScreen.kt
app/src/main/java/vn/scamshield/feature/community/CommunityScreen.kt
app/src/main/java/vn/scamshield/feature/community/CommunityViewModel.kt
app/src/main/java/vn/scamshield/feature/family/FamilyPushSettings.kt
app/src/main/java/vn/scamshield/feature/family/FamilyScreen.kt
app/src/main/java/vn/scamshield/feature/family/FamilyViewModel.kt
app/src/main/java/vn/scamshield/feature/family/ForegroundFamilyNotifications.kt
app/src/main/java/vn/scamshield/feature/home/HomeScreen.kt
app/src/main/res/drawable/ic_notification.xml
app/src/main/res/drawable/ic_shield.xml
app/src/main/res/xml/data_extraction_rules.xml
app/src/test/java/vn/scamshield/domain/BillParserTest.kt
app/src/test/java/vn/scamshield/domain/CommunityTargetTest.kt
app/src/test/java/vn/scamshield/domain/FamilyPolicyTest.kt
app/src/test/java/vn/scamshield/domain/PushPolicyTest.kt
app/src/test/java/vn/scamshield/domain/SparkTest.kt
docs/ARCHITECTURE.md
docs/DEMO_GUIDE.md
docs/FIREBASE_SETUP.md
docs/FIRESTORE_RULES_DIFF.md
docs/FREE_TIER_LIMITATIONS.md
docs/IMPLEMENTATION_PLAN.md
docs/INTEGRATION_GUIDE.md
docs/MANUAL_SETUP.md
docs/PROGRESS.md
docs/RELEASE_GUIDE.md
docs/SECURITY_REVIEW.md
docs/TEST_REPORT.md
firebase.json
firebase.push.json
firestore.rules
functions/handlers.js
functions/index.js
functions/package-lock.json
functions/package.json
functions/policy.js
functions/test/push.test.js
gradle/libs.versions.toml
rules-tests/android.ps1
rules-tests/community.test.js
rules-tests/family.test.js
rules-tests/package-lock.json
rules-tests/package.json
rules-tests/support.js
test-fixtures/bill-synthetic-vi.txt
```
