# Nhật ký nghiệm thu và bàn giao

## 0.8 · Nghiệm thu ba lỗi cốt lõi · 25/12/2026

Nhánh `feature/verified-services-20261224`, HEAD `0547407f1f8aac68a3b0925dc61b453c0e2d78c1`. Không đổi mã sản phẩm, JVM hoặc cấu hình của chủ dự án. Cloud `:app:lintDebug` PASS, 0 lỗi và 17 cảnh báo. Kế thừa JVM 49/49 và Room 3.600 dòng. Sao lưu Cloud, build offline Demo và androidTest với Gemini tắt riêng cho lệnh Demo. Cài -r trên Medium_Phone_API_36, SHA-256 hai gói khớp. Chỉ chạy 3 ca AndroidJUnitRunner dưới đây. Auth và Firestore Emulator dùng demo-scamshield-vn, Rules cục bộ, đã dừng sau kiểm thử.

- PASS `LocalFirebaseTest#highQueueRetryHasOneDelivery`. Giữ lượt gửi đầu, lấp bộ đệm với lượt hai, kiểm tra lượt ba có cờ thử lại và đúng ID. Giải phóng hàng đợi rồi xác nhận hai lần. Kết quả gửi 1/1, 0/1, 0/1 trong cùng cửa sổ giới hạn, cờ thử lại được dọn và hộp nhận có đúng một cảnh báo từ người gửi đã liên kết.
- PASS `LocalFirebaseTest#bankLookupRejectsPartialKeys`. Bốn dạng STK ghép dấu gạch, chấm, chữ hoặc dấu / không tạo khóa. STK hợp lệ có khoảng trắng và số 0 đầu tra được đúng một phiếu tổng hợp.
- PASS `BillOcrTest#negativeReceiptDoesNotSuggestUnsignedSuffix`. ML Kit nhận dấu âm trên ảnh tổng hợp, bỏ số âm và chỉ gợi ý 123.000 VND.

APK Demo, APK test và SHA256SUMS.txt ở `app/build/outputs/core-08-demo-1798141954182`. Chưa chạy UI bấm nút thực tế, điện thoại thật hoặc toàn bộ bộ kiểm thử. Không gọi dịch vụ production. Danh sách tệp hiện tại ở NEXT_SESSION_PROMPT.md.

## 0.8 · Sprint hoàn thiện cốt lõi · 25/12/2026

Nhánh `feature/verified-services-20261224`, HEAD `0547407f1f8aac68a3b0925dc61b453c0e2d78c1`, chưa có upstream. Main và origin/main cục bộ `6f4d620`. Có 19 commit chưa nằm trên các nhánh origin theo refs cục bộ. Không stage, commit, push hay merge trong sprint.

- P0. Rà soát Room v3, migration 1→2→3, khóa owner/id, chỉ mục owner/createdAt và trang 50+1. PASS truy vấn DAO trên SQLite trong RAM, 3.600 dòng trùng thời điểm ở ba hồ sơ, lọc URL + QR + HIGH, 50/30 dòng mỗi hồ sơ, đúng thứ tự và chỉ mục. Kế thừa kiểm thử migration trước, không đổi schema.
- P0. Firebase Rules API chỉ GET. Release Cloud Firestore `2026-12-22T07:08:41.616759Z` khớp `6f4d620:firestore.rules` sau chuẩn hóa xuống dòng và khoảng trắng đầu cuối. Bản cục bộ có thêm kiểm tra định dạng email, kiểu mã sự kiện và quyền đọc cache đã duyệt. Không deploy. Rà soát giao dịch phiếu, giới hạn 60 giây, chống trùng theo UID, chấp thuận ở phía nhận, kiểm tra lại liên kết và trạng thái thu hồi. Kết quả Rules 27/27 thuộc Emulator đợt trước.
- P0/P2. Khi hàng đợi gửi HIGH đầy, hai đường phát tự động từng bỏ qua kết quả tryEmit. Nay giữ quyền thử lại cho đúng kết quả đang xem, yêu cầu xác nhận, không tự phát lại. Kiểm thử làm chậm bên nhận, lấp bộ đệm, đổi kết quả, thử lại hai lần và xác nhận số sự kiện. Không thay đổi quyền hay giới hạn gửi.
- P1. Đối chứng trên mã đã biên dịch trước và sau sửa. OCR từng gợi ý 234567 từ `-1 234 567 VND` và 100000 từ `- 100.000 VND`. Nay bỏ cả hai và vẫn nhận `123 000 VND`. Tra cứu SMS từng tạo khóa cho phần đầu `STK 123456-789`, `123456.789` và `123456ABC`. Nay bỏ các trường hợp đó, giữ số hợp lệ. Rà soát đường nhập Share, QR/CameraX, hiển thị lý do, đối chiếu bill, lịch sử và luyện tập. Không đổi Rule Engine hoặc ngưỡng 35/70.

Build offline PASS và JVM **49/49** ở 8 lớp, không bỏ qua. ScanViewModelSafetyTest 6, BillParserTest 10, BillAmountsTest 3, UrlReportTargetTest 3, FinalSignalsTest 13, IntegrationSignalsTest 5, FamilyPolicyTest 4, CommunityTargetTest 5. Cloud Debug 0.8 (7) ở `app/build/outputs/core-08-1798140435301/ScamShieldVN-cloud-debug.apk`. SHA-256 `A9A74CA6ADB476ACE44323BD8D7BDA85EF1BE6448ED0DB7466FA7B4F002BD073`. Đã kiểm tra gói, chữ ký, chứng thư và cờ sẵn sàng Google/Facebook. Chưa cài lên AVD. Bộ `HANDOFF_0_8` giữ nguyên 4/4 SHA-256.

NOT RUN trên bản mới gồm Lint, JVM toàn bộ, Guest/Demo/Release, Android, Rules/Functions Emulator và điện thoại thật. Không thử đăng nhập thêm, không gọi Gemini. Xem NEXT_SESSION_PROMPT.md để đối chiếu danh sách thay đổi chưa commit và REMAINING_TASKS.md để tiếp tục.

## 0.8 · Mục 02 và 03 · Phiên Facebook và rà soát liên kết · 25/12/2026

Trên ScamShield_AppCheck_API_36, APK Cloud Debug khớp bản mục 02. Chủ dự án đã bổ sung quyền email trên Meta để xử lý lỗi Invalid Scopes. PASS đăng nhập thật, phiên Firebase có người dùng và Tài khoản hiện Facebook đã liên kết. Nhãn lấy từ `FirebaseUser.providerData` với mã `facebook.com`. Email đang chờ xác minh. PASS đăng xuất, kho phiên và giao diện trở về Khách. Đã mở lại luồng Facebook. Chờ chủ dự án chọn danh tính.

Mục 03 đã rà soát mã và đọc kết quả IdentityTest 8/8 từ lần build trước, không chạy lại. NOT RUN liên kết thật, đối chiếu UID, lịch sử, dữ liệu gia đình và xung đột giữa các tài khoản. Xem [bảng kiểm thử](docs/TEST_REPORT.md).

## 0.8 · Mục 02 · Facebook Login sẵn sàng trên AVD · 25/12/2026

Chủ dự án xác nhận đã cấu hình Meta, nhà cung cấp Facebook trên Firebase và URI chuyển hướng. Đã kiểm tra định dạng hai thuộc tính Meta, Git bỏ qua local.properties. Manifest hợp nhất khớp cấu hình cục bộ, bật FacebookActivity, CustomTabActivity và có bộ lọc callback. Tắt tự khởi tạo, ghi sự kiện tự động và thu thập ID quảng cáo. FACEBOOK_READY và GOOGLE_READY đều bật.

Cloud Debug offline PASS, JVM 124/124, Lint 0 lỗi và 17 cảnh báo. APK `app/build/outputs/facebook-login-08-1798138868984/ScamShieldVN-cloud-debug.apk`, SHA-256 `016692C58294272B2D4C3FCDE4B97BAAD8448F55B619BDC55B0025D71FD06444`. Đã kiểm tra manifest trong APK, package, Activity, chữ ký, SHA-1, SHA-256 chứng thư và Meta Key Hash khớp checklist. Giữ APK trước và HANDOFF_0_8 riêng.

AVD ScamShield_AppCheck_API_36, cài cập nhật bằng -r. SHA-256 bản cài khớp. EMULATOR PASS cho trạng thái nút Facebook và Google trên trang Đăng nhập ở phiên Khách. Dừng trước khi chọn Facebook. Chưa xác minh đăng nhập thật, phiên Firebase, đăng xuất hoặc đăng nhập lại Facebook. Chưa có kết quả chuyển tài khoản Google A → B.

## 0.8 · Mục 01 · Google A → Khách → A · 25/12/2026

PRODUCTION AUTH PASS trên AVD cho tài khoản A. UID **MATCH** sau khi đăng xuất và chọn lại A. Đã so sánh trong bộ nhớ qua mã hồ sơ lấy trực tiếp từ UID của phiên Firebase. Ô Tin nhắn trống sau đăng nhập lại. [Bằng chứng theo từng ca](docs/TEST_REPORT.md). Tách riêng ca chuyển sang tài khoản Google khác. Không sửa mã hay build lại.

## 0.8 · Mục 01 · Google A → Khách · 25/12/2026

PASS trên ScamShield_AppCheck_API_36. Đã xác nhận đúng APK, phiên Firebase có người dùng, Google đã liên kết và email đã xác minh. Bản nháp mẫu vẫn hiện khi mở lại Tin nhắn trong phiên A. Sau đăng xuất, kho phiên Firebase không còn người dùng, app hiện Khách, bản nháp trống, giao diện Tài khoản không còn email hay nhãn Google của A. Đóng tiến trình và mở lại vẫn là Khách. Lần đối chiếu UID đầu bị gián đoạn do biến PowerShell trùng tên biến chỉ đọc, không dùng lượt này để kết luận về UID. Đã lấy mốc mới trong bộ nhớ.

## 0.8 · Mục 01 · Kiểm tra phiên và hủy Google · 25/12/2026

Chủ dự án đã thử đăng nhập Google thật, đăng xuất và chọn lại cùng tài khoản thành công trên AVD. Rà soát mã xác nhận gọi FirebaseAuth.signOut, đặt phiên về null rồi yêu cầu Credential Manager dọn trạng thái. Tài khoản Google vẫn có thể xuất hiện trong trình chọn Android.

Đã mở lại đúng ScamShield_AppCheck_API_36, đối chiếu SHA-256 bản cài và xác nhận trạng thái Khách. PASS khi hủy trình chọn bằng Quay lại, có thông báo hủy, nút Google bật lại và không có phiên Firebase hiện hành. Chưa có mốc UID trước khi thoát ở lượt thử của chủ dự án. Chờ chọn tài khoản để đối chiếu hai phiên và thử đổi danh tính. [Bằng chứng ẩn danh](docs/TEST_REPORT.md). Không sửa mã, build, đổi cấu hình hay triển khai.

## 0.8 · Mục 01 Google Login · Chờ chọn tài khoản · 25/12/2026

Nhánh `feature/verified-services-20261224`, HEAD `0547407`. Chủ dự án xác nhận Google Auth Platform ở In production, External. Đã kiểm tra tệp mới trong `incoming`. Project, ứng dụng Android, package, OAuth Android với SHA-1 Debug và Web client cùng dự án đều khớp. Đã sao lưu và so SHA-256 cấu hình cũ ngoài kho, thay `app/google-services.json` và kiểm tra bản mới khớp nguồn. Git bỏ qua tệp này.

Lần đầu Gradle offline thiếu dependency. Build lại Cloud Debug với quyền tải dependency thành công. JVM 124/124, không bỏ qua. Lint Debug 0 lỗi, 17 cảnh báo. Bản mới ở `app/build/outputs/google-login-08-1798135154554/ScamShieldVN-cloud-debug.apk`, SHA-256 `1E7F2D913BD28AAC776991145B3EF7E9318F761A510075D0737E28888FA48949`. Đã kiểm tra bằng hàm verify của tools/qa/verify_apks.py. Package vn.scamshield, 0.8 (7), chữ ký hợp lệ, SHA-1 và SHA-256 chứng thư khớp checklist và keystore Debug. GOOGLE_READY bật, Web client khớp trong BuildConfig, tài nguyên và DEX. Giữ nguyên HANDOFF_0_8.

AVD ScamShield_AppCheck_API_36 có mạng, Google Play services và Play Store. Cài cập nhật bằng -r từ 0.5, SHA-256 APK đã cài khớp. EMULATOR PASS cho đường Khách → Tài khoản → Đăng nhập, nút “Tiếp tục với Google” hiển thị và bật. Dừng trước khi bấm. Chưa thử hủy, đăng nhập thật, kiểm tra UID hoặc chuyển tài khoản. Chưa nghiệm thu production. Không gọi Gemini hoặc triển khai dịch vụ.

## 0.8 · Kiểm tra trước khi cấu hình Google Login · 25/12/2026

Cloud Debug khớp manifest và SHA256SUMS. Dấu vân tay SHA-1 và SHA-256 của chứng thư ký APK khớp cả keystore Debug mặc định và checklist. Cấu hình dự án và package MATCH. OAuth Android MISSING, Web MISSING. Git bỏ qua `app/google-services.json`, không có bản trong `app/src`. Đã sao lưu ngoài kho và xác nhận SHA-256 bản sao khớp tệp gốc. Chưa thay cấu hình, build, kiểm tra Console hay đăng nhập thật.

## 0.8 · Tiếp quản ngày 25/12/2026

Đã đối chiếu GitHub và Git cục bộ. Nhánh `feature/verified-services-20261224` ở `0547407`, chưa có upstream, còn 19 commit chưa push so với các nhánh trên origin. Main ở `6f4d620`. Cả 4 APK trong HANDOFF_0_8 khớp SHA-256, kích thước, package và phiên bản 0.8 (7). Chữ ký Cloud Debug hợp lệ, SHA-1 và SHA-256 của chứng thư khớp checklist.

Tệp cấu hình cục bộ đúng dự án và package nhưng thiếu OAuth Android và Web. Chưa kiểm tra Firebase Console hoặc đăng nhập thật. Không build, chạy lại bộ kiểm thử, đổi cấu hình hay triển khai.

## 0.8 · Chốt nghiệm thu cục bộ ngày 25/12/2026

Mốc mã ứng dụng 479c920, bổ sung backend và kiểm thử tại 787ddb7. Bộ HANDOFF_0_8 chứa 4 APK đã kiểm tra, 20 ảnh AVD chọn lọc, JVM.csv, báo cáo kiểm thử, thiết kế và checklist 13 mục. Tệp THAY_DOI.md ghi SHA toàn bộ đợt. Đối chiếu lại 111/111 tệp 0.7 với bản sao ngoài repo. Chỉ commit cục bộ.

EMULATOR PASS Guest 21/21, Demo 31/31 và một lượt từ chối quyền riêng. UI Cloud ngoại tuyến qua kiểm tra trạng thái provider, tiếp tục làm khách, sáng và tối chữ 130%, lỗi email, hiện ẩn mật khẩu, điều hướng quên mật khẩu và đăng ký. Không có sự kiện crash hoặc ANR của ứng dụng trong các lần kiểm tra. Cloud 0.7 và 0.8 đo lại cùng AVD API 36 có trung vị lần lượt 3048 và 3198 ms. Không kết luận cải thiện. Xem docs/TEST_REPORT.md.

Không gọi Gemini, không đổi cấu hình riêng, không triển khai. Các mục bên dưới là nhật ký theo từng mốc, kể cả việc đang làm tại thời điểm ghi.

## 0.8 · Đổi phiên và thông báo người thân

Sau 479c920. Bổ sung thử lại một lần có điều kiện với lỗi gửi tạm thời. Kiểm tra lại quyền, quan hệ, trạng thái đã đọc và thiết bị. MOCK PASS 7/7. Functions Emulator Node 22.24.0 EMULATOR PASS 3/3, gồm trường hợp đã đọc có đối chứng. AVD Demo API 36 EMULATOR PASS 31/31, 0 bỏ qua, từ chối quyền thông báo riêng 1/1. Hai UID dùng kế hoạch tổng hợp luật 4, Room hit 1571 và 3497 µs. Xác nhận SHA Demo đã cài. Không gửi thông báo thật. Chi tiết ở docs/DATABASE_TEST_REPORT.md.

## 0.8 · Loại quyền quảng cáo Cloud và kiểm tra APK

Từ cb512eb. EMULATOR PASS Guest 21/21 trong 32,447 giây. UI Guest SMS 80, URL 30, lịch sử, QR trước cấp quyền, OCR, cộng đồng, gia đình, luyện tập đã chụp. Phát hiện facebook-core khai báo bốn quyền AdServices trên Cloud. Bổ sung loại bỏ ở manifest riêng và test chặn gói chứa quyền này. Gate FAIL đúng với bản trung gian. Chỉ build lại Cloud. Bản mới PASS 4/4 gói, không có quyền AdServices hoặc AD_ID. Ký Debug, unsigned Release. Checklist đối chiếu đúng chứng thư.

## 0.8 · Backend cục bộ và nghiên cứu

Xác thực tại 7d4490e và URL/cache 42c76d2. Rules 27/27, handler FCM 7/7 với bộ gửi giả. Safe Browsing 9/11 lần đầu, biến deadline thiếu trong catch. Sửa rồi MOCK PASS 11/11. Python 5/5. F1 logistic sau loại trùng trên 561 nhóm nhất quán 71,97–72,20%, vẫn chỉ dùng nhãn gộp. Không xuất LiteRT.

## 0.8 · Đối chiếu bốn APK và dữ liệu

Guest, Demo, Cloud Debug và Cloud Release build offline PASS, 124/124 JVM mỗi cấu hình và 0 lỗi Lint. SHA-256, package, phiên bản, chứng thư Debug, Key Hash đối chiếu PASS. Release unsigned. SQL trong bộ nhớ 1→2→3, 2.000 dòng và giới hạn cache PASS. EMULATOR PASS 27/27 Rules, gồm hai phiên đọc cache, phiên cũ, đăng xuất và quyền token. AVD đang chạy.

## 0.8 · Android và khóa cache

Guest Debug build PASS 124/124 JVM, Lint 0 lỗi 17 cảnh báo. Giới hạn chờ xác thực, khóa khi Task chưa xong, chặn nhầm trang gia đình, xử lý URL chia sẻ sai định dạng, đường dẫn tiếng Việt và QR. Tăng ruleVersion lên 4 trong định danh cache, không đổi prompt, model hay ngưỡng. Đang build Demo và Cloud.

## 0.8 · Tiếp quản từ 3600785

Nhánh feature/verified-services-20261224. Đã đọc tài liệu, xác minh bản sao D:\ScamShieldVN\BACKUP_3600785_v07 khớp 111/111 SHA-256. ADB chỉ có emulator-5554 đang dùng, dự kiến AVD riêng. Không sửa gradle.properties của chủ dự án.

## 0.7 · Bàn giao 0.7 và tài liệu

Kiểm thử tại 40730c5. HANDOFF_0_7 riêng gồm 4 APK, Word và PDF 62 trang, 14 slide kèm PDF, 22 sơ đồ và 26 ảnh có phân mốc. Word COM đã cập nhật trường. PASS đối chiếu 76 đề mục, 20 bảng, 31 hình và kiểm tra không còn trang trống. SHA khung UIT không đổi. 87/87 tệp FEATURE_HANDOFF khớp bản sao lưu. Không ghi đè cấu hình cá nhân trong gradle.properties. Không gọi Gemini thật hoặc deploy.

## 0.7 · Nghiệm thu Android và cache

Sau 090dc88, PASS Guest 21/21, Demo 30/30 sau sửa ca test HTTP local, quyền thông báo bị từ chối 1/1. Ban đầu Demo 29/30 vì SDK Functions yêu cầu khóa cấu hình hợp lệ. Không chỉnh mã sản phẩm để né yêu cầu. Cloud AVD ngoại tuyến khóa hai provider chưa cấu hình, nút khách PASS. Trung vị 5 lần mở lạnh Cloud 0.6 và 0.7 là 3.081 và 3.184 ms. Không ghi nhận crash/ANR ứng dụng trong bộ đệm kiểm tra. Bốn APK có SHA-256, chứng thư Debug đã đối chiếu.

## 0.7 · Safe Browsing, LiteRT và kiểm thử hồi quy

Kế thừa 3811b8b. Backend v5 chạy loopback, 7/7 ca dùng transport thay thế. Demo chỉ nhận hai tình huống tổng hợp. Python 3/3, 597 SMS test, F1 logistic 71,94% và 71,73% theo nhóm nhất quán. Giữ luật 35/70. Build 4 APK, mỗi cấu hình 118/118 JVM, Lint 0 lỗi. Guest 21/21 Android, mẫu 80 điểm PASS.

## 0.7 · Firebase, dữ liệu và Node 22

Mã đăng nhập 347fe97. Rules kiểm tra email không rỗng. PASS 25/25 khi chạy tuần tự, lần đầu 24/25 do các tệp cùng làm trống dữ liệu. Đã sửa lỗi cú pháp policy.js phát hiện ở lần thử đầu. FCM giả lập 6/6 với chuyển chủ sau xác nhận, kiểm tra chỉ mục pushOwners phía server. Functions Emulator Node 22.24.0 PASS callable từ chối thiếu quyền và trigger ghi claim. Không gửi FCM thật.

## 0.7 · Xác thực và sao lưu

Đã đối chiếu 87/87 tệp với D:\ScamShieldVN\BACKUP_af65c96_v06, giữ thay đổi của chủ dự án trong gradle.properties. Firebase GET cho thấy billing=false, không có SHA đã đăng ký hay provider Google/Facebook ở lần kiểm tra. Chuyển FirebaseAccounts về data, hồ sơ theo UID, kiểm soát xác thực lại và liên kết. Debug Cloud biên dịch với Credential Manager 1.6.0, googleid 1.1.1, Facebook Login 19.1.0. googleid 1.2.1 không tương thích Kotlin, không nâng toolchain. JVM 117/117, lint không lỗi.

## 0.6 · Bàn giao 0.6 · kiểm tra cuối

Mã kiểm thử 74d657d và 4efef5c. Probe chỉ chấp nhận nguồn FRESH, build androidTest và Lint Cloud Debug PASS. Không có lượt API thật mới. Bản sao khung UIT được cập nhật trường bằng Word COM. PDF 54 trang, 78 đề mục, 19 bảng, 24 hình, khớp 121/121 đích. PowerPoint 12 slide có PDF, không còn cảnh báo tràn chữ. Giữ đủ 61/61 file 0.5 khớp bản sao. Đã kiểm tra metadata giới hạn khóa Android và quét APK, không phát hiện khóa máy chủ hoặc Gemini riêng. Tài liệu đối chiếu trong docs và FEATURE_HANDOFF. Không deploy hay đẩy GitHub.

## 0.6 · Chốt mã ứng dụng c2b0586, backend bda5050

Bản 0.6 code 5. Offline Gradle bốn APK, mỗi cấu hình 111/111 JVM, Lint Debug 0 lỗi 4 cảnh báo, Release 0 lỗi 3 cảnh báo. Ba Debug cài đúng SHA-256, Release unsigned. Guest UI, Demo mô phỏng, Cloud Debug ngoại tuyến chưa xác minh PASS trên AVD. Demo 28/28 và từ chối thông báo 1/1. Đo hai tài khoản, Room 1,868 và 2,989 ms, Firestore Emulator 71,022 và 24,903 ms, trượt hai tầng dùng mock 17,770 và 17,310 ms. Không đo Google API. Không thấy crash/ANR ứng dụng trong bộ đệm sự kiện cuối lượt.

## 0.6 · Nghiệm thu emulator, khởi động và nghiên cứu SMS

Guest AVD 21/21 (28,452 s), mẫu UI 80 PASS, cold 4.693, 4.788, 4.848, 5.254, 4.967 ms. Đọc lại Firebase chỉ GET, billing=false, freeTier=true, AI Logic ENFORCED, API Functions và Safe Browsing tắt. Rules 24/24, mock FCM 5/5, Functions Emulator từ chối thiếu quyền và tạo claim qua trigger PASS trên Node 26 thay vì 22. Đã bổ sung kiểm tra dữ liệu đăng ký, tranh chấp và token hết hiệu lực. Đánh giá SMS 2/2 test, chạy đủ 597 mẫu. Xem docs/SMS_EXPERIMENT.md. Không triển khai cloud.

## 0.6 · Đo đối chứng, kiểm tra dịch vụ và luật URL

Sau b1d7fce, dựng Guest 0.6 offline PASS, 111/111 JVM, Lint 0 lỗi 4 cảnh báo. Sửa nhận diện đường dẫn đăng nhập và tăng phiên bản luật cache lên 3. Không đổi ngưỡng 35/70. Phép đo AVD ngoại tuyến cài xen kẽ 9a79099 và 6f4d620 có trung vị 5.542 và 4.797 ms, chưa tái hiện mức tăng lịch sử. Đã thêm tài liệu backend, từ điển và sơ đồ cho bộ riêng.

## 0.6 · Cache hai tầng · 24/12

Sau 0093590, cache Room theo phạm vi và SHA-256 canonical, lookup Firestore bằng get, kiểm tra kế hoạch, không kéo dài TTL và gom yêu cầu trong tiến trình. Lượt Rules đầu FAIL do dạng hex, sửa chuẩn hóa chữ thường. Emulator PASS 24/24 Rules, 3/3 backend mô phỏng. Demo 108/108 JVM, Lint 0 lỗi, 4 cảnh báo phiên bản. AVD 28/28 (93,040 giây) gồm 2 tài khoản đọc fixture dùng chung rồi Room offline, từ chối thông báo riêng 1/1, UI mô phỏng PASS. Không có phản hồi Gemini thật.

## 0.6 · Room v3 và truy vấn · 24/12

Sau f68451f, Cloud Debug trên AVD API 36 ngoại tuyến hiển thị 80 điểm, giải thích tại máy và yêu cầu xác minh tài khoản. Không gọi AI. Một hộp thoại ANR của com.android.systemui lúc khởi động AVD đã được xử lý trước khi chạy lại. Room v3 thêm bảng ai_cache riêng. Lịch sử lọc theo chủ, loại, QR và mức trước LIMIT 51, hiển thị 50. Bỏ lặp khóa tra cứu, kiểm tra lại phiên khi nhận kết quả Firestore. Guest build và JVM PASS. RoomHistoryTest 6/6 trên AVD gồm 1→2→3, 2→3, phân trang, giới hạn cache.

## 0.6 · Tiếp quản Gemini · 24/12/2026

Từ 6f4d620, nhánh feature/verified-services-20261224. Sao lưu 61 tệp. AI Logic ENFORCED, API bật và billingEnabled=false theo lần đọc metadata. Cloud Debug 0.6 (5) bật geminiReady, cloudQa. XML 101/101 JVM, 0 skip. build/next/checkpoint lưu APK và kết quả. Chỉ UID xác minh, chủ động đồng ý, App Check và kế hoạch chọn mã hợp lệ, lời khuyên dựng tại máy. Demo mô phỏng, Guest offline. Chưa gọi Gemini thật. Tiếp theo kiểm tra database và cache.

## 24/12/2026 · 07:31 ICT · Báo cáo UIT và đóng gói

- Đã cập nhật trường hai lượt bằng Word COM, khôi phục updateFields=true sau khi lưu, xuất PDF và đối chiếu 102/102 mục theo trang in. 44 trang gồm 71 đề mục, 15 bảng, 16 hình có SEQ, trong đó 9 sơ đồ và 7 cặp ảnh AVD. Không còn trang trắng, mục lục tự liệt kê hoặc lỗi trường. Khung nguồn giữ nguyên SHA. Giữ nguyên phần đầu theo yêu cầu, kiểu TOC Heading kế thừa số chương nên Tổng quan bắt đầu ở II.
- Đã cập nhật tài liệu nghiệm thu, giới hạn, hướng dẫn cài đặt, kịch bản và câu hỏi. FINAL_SUBMISSION được loại khỏi Git. Các file Word, PDF, APK, số liệu CSV và dữ liệu minh họa chỉ có ở bản nộp cục bộ. Đối chiếu trạng thái Git sau cùng trong THAY_DOI.md ở bộ nộp.

## 24/12/2026 · 07:28 ICT · Hồ sơ nghiệm thu Nhóm 11

- Đã tổng hợp JVM.csv theo lớp từ XML tách riêng bốn cấu hình, đối chiếu từng tổng 95/95. Đã kiểm tra lại tiếng Việt trong APK_MANIFEST.md, lưu bốn mã băm riêng với mốc lịch sử. Đã ghi TEST_REPORT.md cho bản nộp và chuẩn bị kịch bản, 30 câu hỏi cùng dữ liệu tổng hợp.
- Word COM đã tạo mục lục và hai danh mục, xuất PDF thử. Phát hiện TOC Heading của khung kế thừa đánh số chương. Đang kiểm tra bố cục, thứ tự trang và các trường Word. Không thay đổi bản khung gốc.

## 24/12/2026 · 07:21 ICT · Hoàn tất kiểm thử Android

- Demo cài -r đúng SHA, 25/25 trong 39,648 s và quyền thông báo bị từ chối 1/1 trong 2,048 s. Kiểm tra email trống PASS. Photo Picker đã chọn đúng ảnh tổng hợp duy nhất trong phiên AVD và nhận gợi ý 100.000 đồng. Không thấy sự kiện am_anr hoặc am_crash hay dòng crash gắn với vn.scamshield khi kiểm tra cuối. Không suy rộng thành chứng nhận ổn định dài hạn.
- Đã lưu ảnh kiểm thử, trả cỡ chữ và độ phân giải mặc định, kết thúc AVD chỉ đọc. Máy thật, TalkBack thực tế và Release ký BLOCKED. Không gọi dịch vụ production hoặc Gemini. Tiếp tục cập nhật Word và PDF từ khung UIT.

## 24/12/2026 · 07:19 ICT · Kiểm tra giao diện

- Đã xác định cửa sổ bị che do Cài đặt và Android Photo Picker ở tiền cảnh. Sau khi trở lại ứng dụng và cuộn trong khung nội dung, PASS mở Cài đặt từ màn QR và quay lại, cấp quyền trên AVD thiếu ống kính có thông báo thử lại, giao diện tối 840×1680 chữ 180%, giao diện sáng 1600×2100. Đã trả 1080×2400 và chữ 100%. Không thấy am_crash/am_anr của ứng dụng trong bộ đệm sự kiện.
- Cloud Debug cài -r thành công, đối chiếu SHA khớp. NOT RUN luồng production. Bắt đầu kiểm thử Demo Android với Local Emulator Suite, ca từ chối thông báo riêng PASS 1/1.

## 24/12/2026 · 07:17 ICT · Guest trên AVD

- Thiết bị API 36 riêng chỉ đọc, Guest cài -r đúng SHA, mạng mặc định none trước/sau. PASS 19/19 trong 28,884 s. COLD 6072/6473/7598/4915/4745 ms, trung vị 6072 so với 2976 ban đầu. HOT 159, WARM 896, PSS 132105 kB. Quan sát trạng thái đang đọc 4377/3402 ms. Chưa thể quy chênh lệch cho thay đổi mã.
- PASS trên UI với SMS 80, URL 30 có nhãn lưu ý, dữ liệu trống, URL sai, 5000/5001 ký tự, tài khoản Guest, lịch sử lọc và hủy xóa, phản xạ, từ chối camera, hủy OCR và đối chiếu lệch 10000 đồng. Intent dòng lệnh đầu không đọc được ảnh, lần có cấp quyền đúng URI đạt. Trình chọn ảnh hệ thống đã mở, chưa chọn ảnh qua UI tự động. Một số lượt dò nhãn bị ảnh hưởng bởi cửa sổ Cài đặt và bộ chọn ảnh, tiếp tục xác minh từng ca. Chưa chạy Demo Android.

## 24/12/2026 · 07:07 ICT · Tiếp quản Nhóm 11 và APK

- Kiểm tra lại be3adfa trên completion/final-20261224. Còn tài liệu trình diễn đang soạn. Không có tiến trình build treo. Sao lưu 4/4 SHA-256 khớp. Đã sao chép khung UIT Nhóm 11 ra FINAL_SUBMISSION, giữ nguyên file nguồn, đủ 9 sơ đồ.
- Bộ build offline đã kết thúc thành công. XML tách theo cấu hình xác nhận 95/95 JVM, không skip ở mỗi Guest, Demo, Cloud Debug và Cloud Release. Lint 0 lỗi, 17 cảnh báo mỗi Debug, 3 Release. verify_apks.py đạt trên bốn APK 0.5 (4). Release chưa ký, metadata revision be3adfa. Đã tạo SHA256SUMS.txt cạnh APK.
- Không có điện thoại được cấp quyền. Đang đo AVD cùng thông số bản gốc. Chưa có kết quả cuối kiểm thử Android, Word và GitHub.

## 24/12/2026 · 01:49 ICT · Giao diện và OCR

- Commit trước 105e0ae. LOW có tín hiệu dùng nhãn riêng và cảnh báo bằng chữ. Nút phân tích phản ánh trạng thái, kiểm tra độ dài, ngăn dán quá dài rồi phân tích nhầm nội dung cũ. Thêm thông tin riêng tư của lịch sử, mở cài đặt sau khi từ chối camera. OCR có hủy và thời hạn coroutine 60 giây, cho nhập tay nếu quá hạn. Không cam kết dừng tức thời I/O chặn hoặc tác vụ native.
- Guest assembleDebug, assembleDebugAndroidTest, 95/95 JVM, lintDebug 0 lỗi và 17 cảnh báo phiên bản. Gồm kiểm thử nhãn và thời hạn bằng đồng hồ ảo. Rules 18/18 và mô phỏng backend 3/3 trên Auth + Firestore Emulator, không skip. Chưa chạy Android với APK mới, Demo và Cloud chờ build.

## 24/12/2026 · 01:46 ICT · Luật và đường cơ sở

- AVD API 36 chỉ đọc, 1080×2400, 420 dpi, 100%, không có mạng trước và sau. Guest gốc khớp SHA. am start -W cho COLD 3711, 3241, 2627, 2923, 2976 ms, trung vị 2976. HOT 109, WARM 759 ms. PSS 137329 kB. SharedImageTest thay ảnh 1/1, thời gian nhìn thấy đang đọc 5578/3728 ms, không ghi nhận am_crash hoặc am_anr của app trong bộ đệm sự kiện.
- Sửa nhận dạng yêu cầu mã xác nhận, đường dẫn đăng nhập đi cùng thương hiệu ngoài miền chính thức và STK có nhãn. Thêm 6 test. Không đổi TSV hoặc ngưỡng. Guest bỏ khởi tạo dịch vụ trực tuyến thủ công, bỏ đăng nhập không sử dụng được, phân biệt trạng thái lịch sử. Gradle trong sandbox không kết nối được daemon. Chạy lại có phê duyệt, Guest JVM 92/92. Bộ 48 mẫu TP/FP/TN/FN 22/2/22/2, chưa có tập độc lập đúng nhãn.
- 9 sơ đồ PNG và SVG đã tạo trong FINAL_SUBMISSION/So_do. Báo cáo đang soạn. Chưa nghiệm thu giao diện mới hoặc APK cuối.

## 24/12/2026 · Sprint hoàn thiện · 01:40 ICT

- Main và GitHub cùng 9a7909919585522b2ac0349c16f22c0104c928f6. PR #5 đã merge, lịch sử hai tác giả còn đủ. Nhánh mới completion/final-20261224. Cây sạch khi bắt đầu.
- Sao lưu 31 tệp handoff vào D:\ScamShieldVN\BACKUP_9a79099_20261224, 4/4 SHA-256 khớp cả hai bộ. Không chạy clean. Loại FINAL_SUBMISSION/ khỏi Git để bảo vệ tài liệu nộp và APK.
- ADB ban đầu không có máy thật. Khởi động AVD API 36 ở chế độ chỉ đọc, chưa tính kết quả. Bắt đầu đối chiếu nguồn, sơ đồ, đề xuất Word và báo cáo. Chưa chạy build mới, không gọi Gemini hoặc triển khai Firebase.

## 23/12/2026 18:48 ICT · khởi tạo

- integration/final-scamshield-vn tại 51ca2bd. Cây làm việc sạch trước khi tạo AGENTS.md, HANDOVER.md, NEXT_SESSION_PROMPT.md, PROGRESS.md và REMAINING_TASKS.md. Trạng thái PR #5 và main chờ kiểm tra lại.
- Kết quả lịch sử ở docs/TEST_REPORT.md. Lượt mới chưa chạy test, chưa xác minh APK. Đóng phạm vi Gemini, không gọi thật. Bước kế tiếp chạy git fetch origin, gh pr view 5, adb devices và kiểm tra Spark chỉ đọc.

## 18:52 ICT · kiểm tra cấu hình

- HEAD 51ca2bd, origin/main 8f11119, PR #5 đang nháp. Không có thay đổi mới của Sơn. GitHub cho phép merge commit, không tự xóa nhánh. Spark đúng (default), billingEnabled=false, Rules khớp. ADB chưa có thiết bị. Gradle tasks đã xác nhận.
- Đang sửa app/build.gradle.kts để chỉ Demo có host/port giả lập, QrScreen.kt giảm dữ liệu lỗi ghi log, RuleEngine.kt và UrlRules.kt nhận diện OTP có dấu chấm và nhiều ký tự dễ nhầm cùng lúc. Thêm ReleaseSignalsTest.kt. Chưa commit, chưa tính pass. Tiếp theo chạy Gradle testDebugUnitTest, assembleDebug, assembleDebugAndroidTest, lintDebug từng chế độ rồi assembleRelease, lintRelease cho cloud.

## 18:56 ICT · kiểm tra hồi quy

- HEAD 51ca2bd. Guest và Demo build thành công, 86/86 JVM mỗi cấu hình, 0 lỗi và 17 cảnh báo Lint về phiên bản. Không chỉnh TSV. TP 22, FP 2, TN 22, FN 2. Cloud đang build.
- Phát hiện lỗi cú pháp PowerShell có sẵn trong rules-tests/android.ps1, đã thay phần bị lặp, kiểm tra bộ phân tích PowerShell không lỗi. Thêm công cụ máy chủ tools/qa/cloud-pair.cjs có kiểm tra SHA, Spark và Rules. node --check đạt và chạy thiếu tham số bị chặn đúng. Chưa tính là E2E. Chưa có điện thoại, đã tạo PHYSICAL_DEVICE_TEST_GUIDE.md.
- Tiếp theo firebase.cmd emulators:exec cho Auth và Firestore demo-scamshield-vn, kiểm thử instrumentation trên AVD và rà APK. Tránh chạy Gradle cùng AVD để giảm áp lực bộ nhớ.

## 18:59 ICT · mã nguồn ứng dụng

- aa93efa sửa RuleEngine.kt, UrlRules.kt và thêm ReleaseSignalsTest.kt. fcaba0a tách host Emulator, giảm chi tiết Logcat camera và thêm tools/qa/verify_apks.py. Chưa merge. Thay đổi đang chờ ở script thiết bị và tài liệu.
- Đã build Guest, Demo, Cloud Debug, Cloud Release. Ba bộ testDebugUnitTest chạy lại 86/86, không bỏ qua ca nào. F1 91,7% không đổi. Lint 0 lỗi, mỗi Debug có 1 AndroidGradlePluginVersion, 12 GradleDependency và 4 NewerVersionAvailable, Release có 3 NewerVersionAvailable. Không tắt lint.
- Bốn APK ở app/build/outputs/final-qa/ đã qua verify_apks.py. Chưa ký Release. Lần thu kết quả Emulator đầu hỏng biểu thức lọc, không dùng làm bằng chứng. Tiếp tục chạy lại bộ Rules và mock, sau đó Guest ngoại tuyến, Demo rồi CloudPairTest.

## 19:04 ICT · kiểm thử Firebase cục bộ

- HEAD fcaba0a. Rules 18/18 và backend mock 3/3, mỗi bộ có 0 skip trên Emulator. AVD đã cài -r Guest, không wipe. Lượt đầu Guest AndroidJUnitRunner không hoàn tất startup. ActivityManager ghi ANR ở app và nhiều tiến trình hệ thống trong lúc máy ảo quá tải. Không tính pass. Đang chạy lại khi giảm tải. Công cụ kiểm tra Cloud chấp nhận cấu trúc đường dẫn APK AVD có tiền tố ~~.
- Đã soạn REPORT_INPUT_INDEX.md, điều chỉnh README, hướng dẫn thiết lập và demo để dừng AI. Không tạo báo cáo Word. Tiếp theo kiểm tra Demo bằng rules-tests/android.ps1, sau đó tools/qa/cloud-pair.cjs và đo Guest.

## 19:10 ICT · điều tra ca chia sẻ ảnh

- Ở fcaba0a trên API 36, sau sự cố startup, hai lượt Guest lần lượt 18/19 trong 61,911 s và 18/19 trong 61,367 s. Cùng lỗi chờ nhãn 100.000 ₫ ở SharedImageTest.kt dòng 85. Ảnh chụp từ fixture cho thấy vẫn trong trạng thái đọc. Ca coldImageAndWarmReplacementReachOcr chạy riêng đạt 1/1 trong 42,836 s (thời lượng toàn ca). Chưa đủ bằng chứng kết luận nguyên nhân.
- Đang kiểm tra lại AVD với cùng kích thước dp nhưng số pixel thấp hơn. Giữ nguyên ngưỡng điểm, dữ liệu, assertion và timeout. Sau thử nghiệm trả wm size và density về mặc định. Chưa merge.

## 19:13 ICT · Guest và thông báo

- fcaba0a. Guest toàn bộ 19/19 trong 67,510 giây khi không có mạng trước và sau. AVD 720×1600 px, 280 dpi cùng khung dp với 1080×2400 px ở 420 dpi. Không thay test. Chưa khẳng định nguyên nhân trễ ở độ phân giải gốc.
- rules-tests/android.ps1 đã cài hai APK Demo dưới Emulator, từ chối thông báo đạt 1/1 trong 3,072 s. Đang chạy đủ 25 ca. Đã bổ sung ghi chú security, release, thiết bị và kiểm toán ở docs/. Tiếp tục Cloud, phục hồi cấu hình và chạy lại diện kiểm thử cần thiết.

## 19:15 ICT · fba1720

- Commit fba1720 gồm rules-tests/android.ps1 và tools/qa/cloud-pair.cjs. Demo 25/25 (92,761 giây) và quyền thông báo bị từ chối riêng 1/1 (3,072 giây) trên AVD 36 sau sửa runner. Backend mô phỏng gửi, không dùng FCM thật.
- Cloud APK thường (AI tắt) cài -r trên AVD. CloudPairTest 1/1, CloudLogoutTest 1/1 trong tiến trình mới. Qua các bước người chưa xác minh bị từ chối, lookup .invalid, offline và reconnect, đồng ý hai chiều, HIGH, chặn trùng, thông báo, đọc, hủy và từ chối sau hủy. Đã thu hồi đúng 2 tài khoản tạm và 2 tài liệu còn lại. Không tạo báo cáo thử công khai.
- Đã khôi phục kích thước AVD, chạy lại Guest. Tiếp theo đo am start -W, kiểm tra UI và xem điều kiện hợp nhất bằng gh pr view 5. Chưa merge.

## 19:17 ICT · xác minh lại trên độ phân giải gốc

- HEAD fba1720. AVD 1080×2400 lần cuối trước điều chỉnh test vẫn 18/19 sau 59,511 s, cùng lỗi chờ số tiền. Đã giữ nguyên tất cả assertion và deadline tìm kiếm UI 20 giây trong SharedImageTest.kt. Chỉ khi quan sát thấy “Đang đọc ảnh…” tách tối đa 60 giây và không cuộn mất trạng thái tiến độ. Thêm log test chỉ gồm thời lượng. Cần chạy lại Guest và Demo. Không sửa APK ứng dụng hoặc nghiệp vụ.
- Guest Debug cùng AVD ở 1080×2400. am start -W báo COLD 5110/5619/5406 ms, trung vị 5406 ms, HOT 740 ms, WARM 1016 ms. Focus đều ở MainActivity. Trang chủ sau WARM có PSS 133715 kB và RSS 234416 kB. Chậm hơn mốc cũ ở cold/hot trên môi trường có ANR hệ thống, không thể quy nguyên nhân từ vài lượt đo hay suy rộng sang Release. Không khẳng định tối ưu tốc độ.

## 19:19 ICT · instrumentation và cấu hình JVM

- AVD 36 Guest qua kiểm tra cây trợ năng bằng UI Automator ở 840×1680, chữ 180%, nền tối và 1600×2100, chữ 100%, nền sáng. Có sáu nhãn gồm tên app, Tin nhắn và bốn mục điều hướng. Đã trả 1080×2400, 420 dpi, chữ 100%, nền sáng. Chưa có bằng chứng TalkBack trên điện thoại.
- :app:testReleaseUnitTest không tồn tại với mặc định AGP 9.4.1. Không tính là pass. Cần thử lại lệnh riêng với "-Pandroid.onlyEnableUnitTestForTheTestedBuildType=false" theo tài liệu Android, không đổi toolchain hoặc bỏ qua test. Đang biên dịch hai APK instrumentation với SharedImageTest mới. Chưa thay đổi mã đóng gói sau fcaba0a.

## 19:24 ICT · xác nhận nguyên nhân trượt deadline

- HEAD fba1720 và sửa test SharedImageTest.kt chưa commit. Cùng APK Guest đã qua 19/19 ở độ phân giải gốc trong 77,539 s, không mạng trước và sau. Lượt 1 từ lúc chờ nhãn đến khi thấy kết quả 21.413 ms, trong đó 21.406 ms quan sát thấy nhãn đang đọc. Lượt 2 là 13.389 ms và 12.632 ms tương ứng. Mốc 20 giây trước đây bao gồm cả chờ xử lý nên có thể hết trước khi tìm nhãn số tiền. Không đo riêng thời gian mô hình hoặc cam kết độ trễ trên máy thật. Chỉ sửa đồng bộ trong test, chưa cải thiện độ trễ sản phẩm.
- Đang chạy lại Demo ở cấu hình gốc. Bước tiếp theo xác minh cấu hình Cloud Release JVM, ghi bằng chứng, quét diff và kiểm tra GitHub.

## 19:26 ICT · a6eb735

- Đã commit riêng SharedImageTest.kt. Guest 19/19, Demo chạy lại ở độ phân giải gốc 25/25 trong 83,291 s, quyền bị từ chối 1/1 trong 2,945 s. Đã khôi phục cài đặt, kết thúc AVD giữ dữ liệu. Không có điện thoại vật lý. Cloud trước đó dùng cùng APK ứng dụng. Thay đổi chỉ trong test chia sẻ, không chạm CloudPairTest hay CloudLogoutTest.
- Đang chạy testReleaseUnitTest với cờ một lần. Còn kiểm tra GitHub, rà staged, push, kiểm tra CI, merge có điều kiện, xác minh main và tái đóng gói. Bốn tệp QA ở final-qa đã qua verify_apks.py. Tài liệu bàn giao đang sửa.

## 19:27 ICT · trước chuyển PR

- HEAD a6eb735, chưa thay đổi mã ứng dụng fcaba0a. Đã chạy được Cloud Release JVM với cờ AGP một lần, 86/86 không lỗi, không skip. Cập nhật toàn bộ tệp bàn giao ở gốc, README, docs/TEST_REPORT, SECURITY_REVIEW, PROGRESS, MANUAL_SETUP, FULL_PROJECT_AUDIT, IMPLEMENTATION_PLAN, DEMO_GUIDE, DEVICE_AND_INTEGRITY và RELEASE_GUIDE. Tất cả kết quả ở đây là trước merge. Chờ xác minh Git, quyền, CI và dựng lại mã main. Không tiếp tục Gemini.
- Tiếp theo chạy git diff --cached --check, git fetch origin, gh pr view 5, xác nhận cây merge và kiểm tra bắt buộc. Không ghi đè main hoặc tự xóa nhánh.

Các mốc trước merge nằm trong Git. Sau khi merge, xem khối kết quả cuối tại [PR #5](https://github.com/ThanhThiennn/ScamShieldVN/pull/5) và hai tệp máy build `app/build/outputs/handoff/PROGRESS.md`, `app/build/outputs/handoff/APK_MANIFEST.md`. Mốc source của ứng dụng là fcaba0a. Các thay đổi sau đó chỉ thuộc kiểm thử và bàn giao. Khi tiếp quản, chạy git status -sb, git fetch origin, gh pr view 5 --json state,mergedAt,mergeCommit và git log -1 origin/main trước khi quyết định làm tiếp.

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
