# Nâng cấp phát hiện · feature/detection-security-20261225

Đọc AGENTS.md và mục cuối tại đây. HEAD ghi ngay trước commit tương ứng. Kiểm tra lại bằng git status -sb, git log -5 --oneline và git diff. Không stage gradle.properties, cấu hình, APK hay docs/TEST_REPORT.md có sẵn. CHATGPT_HANDOVER.md ban đầu là untracked. Gốc 0547407 có 19 commit ngoài refs origin. Bản sao cục bộ app/build/outputs/detection-before-0547407 gồm history.bundle, source.tar loại cấu hình, apk, reports, test-results, manifest.csv (bỏ qua sha.csv dở dang). Giữ nguyên thư mục này, tránh clean.

Mục tiêu theo thứ tự là taxonomy và protocol, khóa mẫu, baseline, URL, SMS, QR ảnh và chia sẻ, điều hướng, VietQR, đo kiểm, lỗi, thiết bị, báo cáo. Chưa có thiết bị ADB nên BLOCKED_MANUAL cho điện thoại. Không đổi Firebase, Auth, Gemini, Account Linking, LiteRT hay UIT. Chạy .\gradlew.bat -PfirebaseMode=guest :app:assembleDebug :app:testDebugUnitTest :app:lintDebug. Sao lưu trước đổi mode. Không push.

## 2026-12-25T04:50:17.0736036+07:00 · bb8dff3 · 4 mục thay đổi trước ghi sổ
Tiếp quản 0.8 (7), tách commit bb8dff3 bảo toàn mã đã nghiệm thu. Google và Facebook có bằng chứng đăng nhập AVD trong PROGRESS và docs/TEST_REPORT.

Tệp liên quan gồm checkpoint, PROGRESS. Báo cáo cũ 49 JVM đạt, Lint 0 lỗi 17 cảnh báo. ADB trống. Chưa build mới. Manifest v1 SHA-256 chưa khóa.

Bước tiếp theo → Xác minh nguồn, lập taxonomy và protocol trước khi tạo mẫu.

## 2026-12-25T04:52:29.6348729+07:00 · bb8dff3 · 8 mục thay đổi trước ghi sổ
Chốt taxonomy 4 nhóm 15 dạng, protocol và nguồn A–D. Tập giữ lại có cùng tác giả.

Tệp liên quan gồm docs/SCAM_TAXONOMY, DATASET_SOURCES, EVALUATION_PROTOCOL (.md). Đã mở và kiểm tra 4 nguồn, 2 trang thương hiệu. Guest cần thêm -PgeminiReady=false cho từng lần chạy. Manifest v1 SHA-256 chưa khóa.

Bước tiếp theo → Ghi và khóa mẫu, lưu đầu ra baseline development.

## 2026-12-25T04:55:36.6917305+07:00 · f02e576 · 7 mục thay đổi trước ghi sổ
Khóa benchmark 1.0. Đã chạy luật cũ trên toàn tập, lưu baseline.csv cạnh guest.apk, chỉ đọc lỗi development. D191/192 và D219/220 nhầm tên gần giống, D199/200 và D223/224 nhầm APK đơn lẻ. D016 và D082 là cảnh báo bị tính nhầm.

Tệp liên quan gồm benchmark/, test/baseline, BenchmarkTest, docs/DATASET_CARD.md. verify.py OK, Guest 92808706 byte và BenchmarkTest.paired PASS trên luật cũ. Manifest v1 SHA-256 BFE141EF86EF6F4AD57889A8E71D617638B5EF707DBE41B822CBC635E150E815.

Bước tiếp theo → Nâng URL bằng Guava và ICU4J, kiểm tra SDK, đo Guest.

## 2026-12-25T04:59:35.6008476+07:00 · 356d810 · 11 mục thay đổi trước ghi sổ
URL v5, Guava Android và ICU4J, cache rules 5. Chặn QR không có PSL, chỉnh kỳ vọng điểm APK và typo theo development, giữ nguyên 48 mẫu. AVD 5580 chỉ đọc đã đo cold start, PSS.

Tệp liên quan gồm UrlRules, UrlSecurity, PlanCache, app/build.gradle.kts, test liên quan và docs/URL_SECURITY_DESIGN.md. Guest URL 120/120 ma trận cùng các test Signals, RuleEngine, PlanCache và development đạt. APK chỉ thêm dependency 105721173 byte. Số đo ở app/build/bench/perf.txt. Manifest v1 SHA-256 BFE141EF86EF6F4AD57889A8E71D617638B5EF707DBE41B822CBC635E150E815.

Bước tiếp theo → Bổ sung SMS và kiểm tra development. Giữ AVD 5580 cho kiểm thử Android.

## 2026-12-25T05:01:17.0504972+07:00 · 360984b · 9 mục thay đổi trước ghi sổ
SMS v5 ưu tiên yêu cầu trong ngữ cảnh, phủ định, lời khuyên và gộp phí. Room v3 không đổi.

Tệp liên quan gồm RuleEngine, OfflineExplanation, ExplanationValidation, ScanScreens, SmsContextTest, docs/RULE_ENGINE_DESIGN.md. JVM SMS, Signal, Explanation và development PASS. Chưa đọc holdout. Manifest v1 SHA-256 BFE141EF86EF6F4AD57889A8E71D617638B5EF707DBE41B822CBC635E150E815.

Bước tiếp theo → Tách bộ đọc ảnh dùng chung, thêm Photo Picker và hộp chọn ACTION_SEND.

## 2026-12-25T05:05:08.6352421+07:00 · 1d8cc15 · 15 mục thay đổi trước ghi sổ
Thêm luồng ảnh QR, chọn nhiều mã và điều hướng ảnh chia sẻ theo lựa chọn. EXIF dùng chung, giới hạn QR 4,5 MP. AVD đầu đầy sau đo hiệu năng. Khởi động AVD read-only với -data riêng app/build/qa-fresh, không xóa dữ liệu.

Tệp liên quan gồm ScamShieldApp, QrScreen, QrPhotoViewModel, MlKitBillTextRecognizer, SharedImageTest, QrPhotoTest, tools/QrFixtures.java và test-fixtures. assembleDebug và assembleDebugAndroidTest PASS. Instrumentation đang chờ boot. Manifest v1 SHA-256 BFE141EF86EF6F4AD57889A8E71D617638B5EF707DBE41B822CBC635E150E815.

Bước tiếp theo → Chạy SharedImageTest, QrDecodeTest, QrPhotoTest và BillOcrTest rồi thêm phân loại preview.

## 2026-12-25T05:07:40.6075229+07:00 · 1d8cc15 · 17 mục thay đổi trước ghi sổ
AVD 36 Guest 16/17 ban đầu. Sửa instrumentation đợi cửa sổ Picker ổn định rồi Back, chạy lại ca chia sẻ OCR → QR → hủy Picker PASS. Số đo perf.txt cũ loại bỏ vì sai package, đang đo lại guestPerf.txt.

Tệp liên quan gồm SharedImageTest, QrPhotoTest và nhóm ảnh vừa ghi. Tất cả 17 ca đã qua ít nhất một lần. Picker chọn ảnh thực và điện thoại thật chưa xác nhận. Manifest v1 SHA-256 BFE141EF86EF6F4AD57889A8E71D617638B5EF707DBE41B822CBC635E150E815.

Bước tiếp theo → Áp dụng preview, chặn tác vụ và phân biệt payload.

## 2026-12-25T05:09:04.2201511+07:00 · 026afff · 9 mục thay đổi trước ghi sổ
Preview QR dùng UrlAnalysis chung. Kiểm tra eTLD+1, hiển thị host và chặn scheme. Xác nhận gắn với kết quả, chỉ giải quyết trình duyệt có bộ lọc web chung. Giữ sao chép chủ động với URL và văn bản.

Tệp liên quan gồm QrPayload, QrScreen, HostPreview, ScanScreens, AndroidManifest và QrSecurityTest. Ma trận 40/40 payload và 40/40 quyết định, ScanViewModelSafetyTest đạt. Chưa build lại sau khôi phục nút sao chép. Manifest v1 SHA-256 BFE141EF86EF6F4AD57889A8E71D617638B5EF707DBE41B822CBC635E150E815.

Bước tiếp theo → Thêm parser VietQR giới hạn chuyển đến tài khoản theo tài liệu 09/2021.

## 2026-12-25T05:10:47.4192230+07:00 · 0e01c08 · 9 mục thay đổi trước ghi sổ
VietQR QRIBFTTA ngoại tuyến với 38 vector và oracle CRC độc lập. Giới hạn ASCII, VND, không giữ thông tin tài khoản.

Tệp liên quan gồm VietQr.kt, QrScreen, VietQrTest, vietqr.tsv, benchmark/vietqr_vectors.py và docs/VIETQR_PARSER_DESIGN.md. VietQrTest PASS 38/38 + 29B1. Manifest v1 SHA-256 BFE141EF86EF6F4AD57889A8E71D617638B5EF707DBE41B822CBC635E150E815.

Bước tiếp theo → Đóng băng luật 5, chạy nghiệm thu Guest, đo benchmark và kiểm thử Android trên emulator-5580.

## 2026-12-25T05:14:24.5663893+07:00 · 261dbb7 · 7 mục thay đổi trước ghi sổ
Chốt luật 5 ở 261dbb7. Toàn bộ 528 cặp điểm và ID của baseline khớp lần chạy trước chỉnh luật. F1 holdout 35 từ 0,526 lên 0,554, khoảng bootstrap của hiệu chứa 0. Không dùng lỗi holdout để thay đổi luật.

Tệp liên quan gồm benchmark/run.ps1, report.py, results/, docs/EVALUATION_REPORT và app/build/guest-{picker,confirm}.png. Guest 135/135 JVM, Lint 0 lỗi 19 cảnh báo, AVD API 36 23/23 gồm Room v1/v2. Chọn ảnh thật trong Picker AVD và mở hộp xác nhận 0 điểm, đã hủy. APK 105805455 byte SHA-256 182E9A5E41E9F3454F3A8A5754867C33F6FCB9622F1A15AEAE32F41BA868B92C khớp gói vn.scamshield.guest. Manifest v1 SHA-256 BFE141EF86EF6F4AD57889A8E71D617638B5EF707DBE41B822CBC635E150E815.
Lệnh .\gradlew.bat --offline -PfirebaseMode=guest -PgeminiReady=false :app:assembleDebug :app:assembleDebugAndroidTest :app:testDebugUnitTest :app:lintDebug. Đo lại bằng benchmark/run.ps1.
Bước tiếp theo → Phân tích lỗi, đo QR tổng hợp bổ sung, chuẩn bị bàn giao.

## 2026-12-25T05:15:22.2791258+07:00 · 261dbb7 · 15 mục thay đổi trước ghi sổ
Đã phân tích chênh lệch theo nhóm, SMS và URL. Holdout bỏ sót toàn bộ 18 mẫu G4, không đổi trọng số. Thêm ba ảnh thanh toán tổng hợp với BIN và số định danh toàn 0.

Tệp liên quan gồm docs/ERROR_ANALYSIS.md, test-fixtures, QrPhotoTest, tools/QrFixtures.java. Lint và test APK PASS. offlinePayloadFixtures 1/1 đạt 8 ảnh, bổ sung vào 23 ca Android. Gói Guest không đổi. Manifest v1 SHA-256 BFE141EF86EF6F4AD57889A8E71D617638B5EF707DBE41B822CBC635E150E815.

Bước tiếp theo → Đóng gói bằng chứng AVD, hướng dẫn điện thoại, cập nhật hồ sơ bàn giao.

## 2026-12-25T05:18:38.8991147+07:00 · 5a9e115 · 12 mục thay đổi trước ghi sổ
Hoàn thành phạm vi cục bộ trên feature/detection-security-20261225. Bộ Guest app/build/outputs/detection-guest-261dbb7 có APK, ảnh, video AVD, bảng và SHA256SUMS.txt. Không chạy clean trước khi sao lưu ra ngoài. AVD 5580 đã tắt. Không còn lỗi build. Chưa có bằng chứng điện thoại thật, OTP thật, Gemini, Demo/Cloud/Release không chạy trong lượt này.

Tệp liên quan gồm docs/PHYSICAL_QR_TEST_GUIDE.md, QR_SECURITY_DESIGN.md, URL_SECURITY_DESIGN.md, DATASET_CARD.md, REPORT_INPUT_INDEX.md, NEXT_SESSION_PROMPT.md, REMAINING_TASKS.md, CHATGPT_HANDOVER.md cục bộ. Đối chiếu 59/59 SHA, 11 tài liệu và liên kết nội bộ, git bundle verify, git diff --check, verify.py PASS. Bốn lần COLD mỗi cấu hình đo lại trên vn.scamshield.guest. BLOCKED_MANUAL điện thoại. Manifest v1 SHA-256 BFE141EF86EF6F4AD57889A8E71D617638B5EF707DBE41B822CBC635E150E815.
Sau commit dự kiến còn docs/TEST_REPORT.md, gradle.properties gốc và CHATGPT_HANDOVER.md untracked có thêm phần bàn giao. Không push. Điểm yếu còn lại là bỏ sót SMS, G4 và URL không thể suy ra nội dung đích.
Bước tiếp theo → Kiểm tra git status -sb, git log -5 --oneline, python benchmark/verify.py. Khi có điện thoại được cấp quyền, thực hiện P1–P6 theo docs/PHYSICAL_QR_TEST_GUIDE.md và ghi bằng chứng riêng. Không dùng holdout v1 điều chỉnh luật rồi báo cáo như tập mới.

## SMS · 2026-12-25T06:38:06 · feature/detection-security-20261225 · 4c52809 trước commit
Tái hiện nguyên văn trước sửa mã. test-fixtures/SMS_TEST_CASES.csv có 8 dòng đầu. Java Probe chạy trên classes.jar Guest hiện có, điểm 0/40/40/40/0/0/0/0. Chỉ OTP_REQUEST +40 ở 002–004, thiếu chủ thể. 001, 005, 006 bỏ sót. Đối chứng LOW. verify.py OK.

Bản sao APK gốc khớp 182E9A5E…868B92C, base.jar, Probe.java và before.tsv ở app/build/outputs/sms-4c52809. Đang mở Pixel riêng do Medium bận. Tiếp theo chạy .\gradlew.bat --offline -PfirebaseMode=guest -PgeminiReady=false :app:assembleDebugAndroidTest và kiểm tra UI trước sửa luật. Chưa đo sau sửa. Giữ ba tệp ngoài phạm vi theo mốc trước.

## SMS · 2026-12-25T07:02:47 · feature/detection-security-20261225 · 4c52809 trước commit
Sau mất điện kiểm tra status, diff, SHA, 118 ID và tệp AVD. Đã hoàn tất trước sự cố, không chạy lại. test-fixtures/SMS_TEST_CASES.csv gồm 8 hồi quy và 110 development, tổng 59/59. SmsAuditUiTest.kt qua 8/8 đầu vào trên Pixel API 36 trong 1 test 123,258 giây. Điểm, mức, mô tả, ID, điểm từng luật và khuyến nghị khớp JVM.

Dưới app/build/outputs/sms-4c52809 giữ before.tsv, original8.tsv, dev-before.csv, before-{ui.tsv,android.txt,test.apk}. Luật chưa sửa. Gốc bỏ sót quan hệ qua câu và không xét né xác minh, báo nhầm thông báo mã và trích dẫn. Tiếp theo sửa domain và chạy .\gradlew.bat --offline -PfirebaseMode=guest -PgeminiReady=false :app:testDebugUnitTest --tests '*domain*'. AVD đã dừng.

## SMS · 2026-12-25T07:06:16 · feature/detection-security-20261225 · 92c7364 trước commit
Đã tách SmsRules.kt khỏi RuleEngine.kt, thay phiên bản khóa giải thích ở PlanCache.kt và test tương ứng, thêm SmsAuditTest.kt. JVM domain, PlanCacheTest, BenchmarkTest.development thành công. Điểm 50/55/75/75/55/35/0/0. Lần đo đầu 2 FP ở 115,118 vì ghép từ thiện với ví cá nhân dù hành động bị phủ định. Development SMS v1 còn 8 lỗi.

Chưa chốt. Sửa điều kiện G4.3, xử lý ngắt từ và thêm assertion trên nhãn đã commit. Chạy lại .\gradlew.bat --offline -PfirebaseMode=guest -PgeminiReady=false :app:testDebugUnitTest --tests '*domain*' --tests '*BenchmarkTest.development' --rerun. Sau đó so ba mode, build và kiểm tra AVD lại.

## SMS · 2026-12-25T07:28:29 · feature/detection-security-20261225 · 92c7364 trước commit
Sau lần mất điện tiếp theo, xác minh git, diff, thời điểm ghi. 92 JVM chọn lọc đạt lúc 07:06:44, sửa được 115,118 nhờ yêu cầu hành động hướng tới ví riêng. Còn d063, d117 trên development v1. SmsRules.kt, SmsAuditTest.kt lúc 07:07:29 thêm thu gọn nguyên âm lặp cuối từ, tách “mời” khỏi dấu hiệu đã gửi. Không dùng XML cũ cho bản sau.

Chưa có đầu ra mới của ba mode. Đang chạy JVM Demo và Cloud ngoại tuyến, kế tiếp .\gradlew.bat --offline -PfirebaseMode=guest -PgeminiReady=false :app:assembleDebug :app:assembleDebugAndroidTest :app:testDebugUnitTest :app:lintDebug và SmsAuditUiTest trên Pixel 7 riêng. Giữ APK và bảng cũ tại app/build/outputs/sms-4c52809. verify.py vẫn OK.

## SMS · 2026-12-25T07:31:25 · feature/detection-security-20261225 · 92c7364 trước commit
Chốt luật SMS và kiểm thử trước khi xem kết quả tổng hợp holdout. Thay RuleEngine.kt, SmsRules.kt, PlanCache.kt, PlanCacheTest.kt, SmsAuditTest.kt. 140/140 JVM Guest gồm URL, QR, VietQR và BenchmarkTest. Lint 0 lỗi 19 cảnh báo. Demo và Cloud mỗi mode 5/5 JVM SmsAuditTest, chưa chạy Android hai mode. 118/118 ở ngưỡng 35, bảng TSV ba mode cùng SHA 6C74BA88…E57A72. Tập này dùng để sửa luật.

Build ngoại tuyến thành công dù Gradle báo hỏng cache classAnalysis, file-access và fileHashes sau mất điện. app/build/outputs/sms-4c52809/Guest-SMS-debug.apk 105767976 byte SHA-256 9A2643C37C57BAF121717E71B475B5354CC64611738A99D457F6FDE0F9514B66. Thư mục có guest-tests, guest.tsv, demo.tsv, cloud.tsv. Tiếp tục adb -s emulator-5582 shell am instrument -w -e class vn.scamshield.SmsAuditUiTest vn.scamshield.guest.test/androidx.test.runner.AndroidJUnitRunner, python tools/qa/sms_audit.py và tổng hợp tách tập. Không sửa luật theo holdout.
