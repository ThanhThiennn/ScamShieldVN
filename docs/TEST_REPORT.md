# Kiểm thử bản Spark ngày 22/12/2026

Áp dụng cho source đến commit 4db83f4. Chạy lại sau thay đổi Firestore, quyền và thông báo. Các số liệu QA ở cuối là lịch sử của bản cũ. Không cộng chung số test giữa các chế độ hoặc lần chạy.

## Kết quả hiện tại

| Chế độ | Task và kết quả |
|---|---|
| Khách | assembleDebug, assembleDebugAndroidTest, testDebugUnitTest 37/37 và lintDebug 0 lỗi 16 cảnh báo |
| Demo | assembleDebug, assembleDebugAndroidTest, testDebugUnitTest 37/37 và lintDebug 0 lỗi 16 cảnh báo |
| Cloud | assembleDebug, testDebugUnitTest 37/37, lintDebug 0 lỗi 16 cảnh báo. assembleRelease và lintRelease qua, 0 lỗi 16 cảnh báo. Release chưa ký |
| Khách API 36 | AndroidJUnitRunner lọc vn.scamshield.data.local, 9/9 trong 11,283 giây. Xác nhận Active default network none trước và sau, khôi phục kết nối |
| Demo API 36 | 17/17 trong 16,531 giây, gồm 2 QR, 6 LocalFirebaseTest, 5 OCR, 4 Room. Chạy thêm riêng localNotificationHonorsSessionAndPermission khi chưa cấp quyền, 1/1 trong 1,778 giây |
| Rules | 14/14 trên demo-scamshield-vn. Phiếu chỉ chủ xem, thiếu hoặc quá limit bị chặn. 12 mẫu cùng thời điểm trả 10 + 2 mục khác nhau. Hạn chế truy vấn hộp thư và liên kết, chống giả UID, sửa dữ liệu, ghi bộ đếm sai, liên kết trái phép và gửi sau hủy |
| Backend | 3/3 bài test Node với Firestore Emulator, kiểm tra xác nhận thiết bị và quyền gửi, hàm gửi giả lập. Không gửi FCM thật |
| Cloud thật | Chỉ kiểm tra metadata, ứng dụng Android, billing và Rules qua CLI và API đọc. Không thử tài khoản hoặc dữ liệu cloud. Không triển khai |

Đã xác minh task bằng :app:tasks --all. Lệnh Android theo [hướng dẫn](MANUAL_SETUP.md), Rules và backend theo [Firebase](FIREBASE_SETUP.md). Bốn HTML lint, APK cùng SHA256SUMS.txt ở app/build/outputs/handoff/. Kết quả aapt và apksigner tại [RELEASE_GUIDE.md](RELEASE_GUIDE.md). Còn 13 GradleDependency, 2 NewerVersionAvailable, 1 AndroidGradlePluginVersion cho từng chế độ, không bỏ qua detector. Không đổi toolchain.

### Phạm vi tự động

- JVM gồm 3 BillAmounts, 9 BillParser, 5 CommunityTarget, 4 FamilyPolicy, 2 PushPolicy, 5 RuleEngine, 5 UrlRules và 4 SparkTest. Các test mới gồm hết hạn cache, giới hạn gửi sau thành công, ngăn phát lại backlog, trùng và offline.
- Android dùng AVD Medium Phone API 36 tạm thời, chỉ đọc. Kiểm thử đăng ký, email xác minh qua Auth Emulator, đăng nhập sai, đăng xuất, chuyển UID, tra cứu, phiếu riêng, gửi trùng, ngắt mạng Firestore SDK, liên kết, từ chối, thu hồi, HIGH qua ViewModel, hai người nhận, đánh dấu đã đọc, kiểm tra quyền sau hủy và truy vấn theo con trỏ.
- Thông báo cục bộ chạy trên Android với POST_NOTIFICATIONS lần lượt bị từ chối và được cấp. Kiểm tra trực tiếp hàm tạo thông báo với UID khác, tài khoản đúng và gửi trùng. Các phần listener, chính sách sự kiện và hiển thị hệ thống được thử riêng. Chưa chạy xuyên suốt hai máy qua UI từ lúc quét đến lúc bấm thông báo. RESOURCE_EXHAUSTED và PERMISSION_DENIED được kiểm tra bằng đối tượng lỗi SDK, không làm cạn quota thật.
- ADB và UI Automator trên APK khách xác nhận mẫu tin nhắn 80/100, mẫu URL 30/100, điều hướng tới nút chọn ảnh và action mở Family bị chặn khi chưa đăng nhập. Lần đầu bị che bởi hộp thoại System UI isn't responding của máy ảo. Chọn Wait và chạy lại thành công. Không thấy lỗi ANR của ứng dụng trong lần kiểm tra này. Luồng chọn ảnh đến kết quả đối chiếu được kiểm tra ở bản trước, không lặp lại toàn bộ trên APK Spark.

### Lỗi gặp khi chạy và giới hạn

- Khi chạy Gradle và AVD đồng thời, Windows có lúc còn dưới 500 MB RAM trống. Chạy build trước rồi dừng daemon của cache QA riêng, mở lại AVD để kiểm thử. Không đo benchmark mới.
- Script PowerShell tạm ban đầu kiểm tra nhầm cả dòng OK sau tên AVD và chỉ khớp dạng số nhiều của kết quả runner. Sửa cách đọc dòng tên và chấp nhận cả 1 test lẫn nhiều tests, chạy lại đủ bộ. Không sửa kết quả hoặc loại bài test.
- Chưa kiểm tra Firestore cloud vì Rules đang đóng, chưa phê duyệt cách ly dữ liệu. Chưa thử FCM thật, điện thoại vật lý, camera thật, TalkBack, mọi kích thước màn hình, vòng đời kéo dài hoặc bản release đã ký. Không suy ra độ chính xác từ mẫu tổng hợp.

---

## Lịch sử QA trước bản Spark ngày 22/12/2026

Kết quả cho working tree trên nhánh feat/thien-bill-community-family, gốc e32d948. Chạy từng chế độ riêng, kiểm tra applicationId rồi lưu bản sao tại `app/build/outputs/handoff/`. Gradle dùng chung thư mục đầu ra nên lần build sau có thể thay sản phẩm lần trước. Các bài giống nhau giữa các chế độ được tính riêng theo từng lần chạy.

| Bản | Build | JVM | Lint | Thiết bị |
|---|---|---|---|---|
| Khách, vn.scamshield.guest | debug và APK androidTest thành công | 33/33 | 0 lỗi, 16 cảnh báo | 9/9 OCR và Room ngoại tuyến, kiểm tra giao diện bên dưới |
| Demo, vn.scamshield.demo | debug và APK androidTest thành công | 33/33 | 0 lỗi, 16 cảnh báo | 14/14 trên API 36 với Auth và Firestore Emulator, 16,649 giây |
| Cloud, vn.scamshield | debug thành công | 33/33 | 0 lỗi, 16 cảnh báo | Chưa cài, chưa đăng nhập thật |
| Cloud, vn.scamshield | release chưa ký thành công | Không có task testReleaseUnitTest trong cấu hình này | lintRelease 0 lỗi, 16 cảnh báo | Chưa ký, chưa cài |

- Chạy :app:assembleDebug, :app:testDebugUnitTest, :app:lintDebug với từng -PfirebaseMode=guest, demo, cloud và :app:assembleDebugAndroidTest trên guest, demo. Bản cloud dùng :app:assembleRelease và :app:lintRelease. Lần gọi có thêm testReleaseUnitTest thất bại ở bước chọn task, sau đó chạy lại các task hợp lệ. Không bỏ test bị lỗi. Google Services sinh đúng project ID ở debug và release cloud. Bản cloud bàn giao chỉ bật kết nối Auth, chưa bật cờ Firestore và push.
- JVM gồm 3 BillAmounts, 9 BillParser, 5 CommunityTarget, 4 FamilyPolicy, 2 PushPolicy, 5 RuleEngine và 5 UrlRules. Kiểm tra tiền, ký tự tiếng Việt, phí và số dư, nhiều ứng viên, dữ liệu thiếu, logic rủi ro, đầu vào cộng đồng, quyền liên kết, push và hồi quy bộ luật. Không đo độ chính xác nhận diện trên tập người dùng thực.
- Demo gồm 5 BillOcrTest, 4 RoomHistoryTest, 3 LocalFirebaseTest và 2 FixtureRegressionTest. Bao gồm URI không hợp lệ, dữ liệu ảnh lỗi, ảnh trống 4800×1200, đọc nhiều lần, giới hạn preview, PNG mẫu, phân vùng lịch sử, mở lại, truy vấn mới nhất, xóa và migration. QR dùng hai PNG qua ML Kit rồi kiểm tra kết quả phân tích. Không thử camera vật lý.
- Auth Emulator với dữ liệu tổng hợp, đăng ký và xác minh email, giao dịch cộng đồng, báo cáo lặp, thống kê, liên kết, HIGH, trạng thái đọc, hủy, hai người nhận, chuyển tài khoản và ngắt mạng Firestore SDK. Kiểm tra ở tầng SDK, repository và ViewModel. Chưa chạy tự động toàn bộ chuỗi thao tác tài khoản bằng Compose.
- Guest lọc đúng package vn.scamshield.data.local. Lần đầu bật chế độ máy bay nhưng AVD còn mạng. Tắt thêm Wi-Fi rồi xác nhận `Active default network: none` trước và sau lượt chạy 9/9 trong 11,454 giây. Đã khôi phục cấu hình. Hai bài QR bổ sung sau đó chạy trong bộ demo.
- UI Automator và ADB trên APK khách. Mở màn bill, qua Photo Picker hệ thống chọn PNG tổng hợp, thấy gợi ý 100.000 ₫. Chọn gợi ý, nhập 90000, kiểm tra cả hai ô, bấm xác nhận. Màn kết quả hiển thị sai lệch 10.000 ₫ và khuyến cáo kiểm tra số dư, lịch sử giao dịch trong ứng dụng ngân hàng. Kiểm tra riêng khi cỡ chữ 1,5 lần, nền tối, xoay ngang, đưa nền rồi mở lại vẫn thấy tiêu đề. Mẫu SMS đạt 80 điểm và URL 30 điểm, có cả hai trong lịch sử. QR hiện màn quyền camera. Action mở Family vẫn yêu cầu đăng nhập khi là khách.
- Auth và Firestore Emulator dùng demo-scamshield-vn. 11/11 nhóm Rules qua, gồm từ chối UID giả, cập nhật sai bộ đếm, báo cáo trùng, sai chủ, sửa liên kết, truy cập hộp thư ngoài quyền và truy cập dữ liệu push. Backend 3/3 qua với Admin SDK kết nối Firestore Emulator và hàm gửi giả lập trong test. Không chạy dịch vụ FCM thật hay Functions Emulator. Node cục bộ 26.15.1 báo khác engines 22 của functions khi cài. Cần chạy lại trên Node 22 trước khi triển khai. Xem [lệnh kiểm thử](FIREBASE_SETUP.md).
- Báo cáo Lint ở lint-guest.html, lint-demo.html, lint-cloud.html và lint-cloud-release.html trong thư mục handoff. Từ 30 cảnh báo đã xử lý 14 UseTomlInstead bằng catalog và MissingApplicationIcon bằng icon ứng dụng. Đã xử lý cả 5 UseKtx xuất hiện giữa quá trình sửa. Còn 13 GradleDependency (thêm khai báo lifecycle runtime), 2 NewerVersionAvailable và 1 AndroidGradlePluginVersion. Đây là thông báo phiên bản, giữ nguyên toolchain và các phiên bản đã dùng, tách đánh giá nâng cấp sang lần riêng. Không tắt lint.

### Quan sát hiệu năng và môi trường

AVD Medium_Phone_API_36, 2 CPU và 2048 MB, phiên chỉ đọc tạm. Đo debug demo khi máy chủ còn chạy build guest. Ba lượt mở lạnh qua adb shell am start -W -S có TotalTime 4.567, 4.802 và 3.688 ms, trung vị 4.567 ms. Một lượt mở nóng từ Home là 105 ms. Khoảng 2 giây sau lần mở lạnh thứ ba, dumpsys meminfo ghi TOTAL PSS 142.894 KB và RSS 231.888 KB. Chưa đo đỉnh bộ nhớ khi OCR hay dùng profiler phát hiện leak. Không dùng số liệu AVD này để kết luận hiệu năng thiết bị thật hoặc mức cải thiện.

Đã khắc phục thiếu dung lượng cache trên C bằng cache Gradle tạm trong .gradle trên D và chạy với 2 worker. AVD Pixel ban đầu không khởi động ổn định, dùng Medium Phone. Các lượt Firebase chạy tuần tự để tránh trùng cổng. Không đổi phiên bản công cụ.

### Phần chưa xác minh

Chưa kiểm tra Auth hoặc giao dịch cloud thật, Rules đang phát hành, triển khai backend, push thật, thiết bị vật lý, TalkBack, camera thực, mạng chập chờn kéo dài, mọi thời điểm đăng xuất giữa tác vụ, xoay khi đang OCR, bộ nhớ dài hạn hoặc release đã ký. Chưa tích hợp các thay đổi chưa xuất hiện trên remote của Sơn. Xem [checklist](MANUAL_SETUP.md) và [đánh giá bảo mật](SECURITY_REVIEW.md).

---

## Nhật ký các mốc trước QA

Các số liệu và giới hạn bên dưới thuộc từng phiên cũ. Dùng bảng QA đầu tài liệu cho APK bàn giao hiện tại.

Baseline e32d948 đã có 13 test JVM và 5 test instrumented. Các kết quả bản mới được ghi riêng theo từng mốc.

## M1

- Đầu tiên 1/19 test thất bại do parser nhận 1,000,00. Đã sửa xử lý dấu thập phân trùng dấu phân nhóm. Lint từng dừng với lỗi nội bộ AsyncExecutionService khi đang sửa file. Chạy lại thành công, không tắt detector.
- assembleDebug, assembleDebugAndroidTest, testDebugUnitTest và lintDebug thành công. 19/19 JVM. Lint 0 lỗi và 30 cảnh báo sau khi đổi sang AndroidX EXIF.
- API 36, emulator-5554, install -r và AndroidJUnitRunner qua 6/6 gồm OCR bitmap, ảnh PNG tiếng Việt trong test-fixtures và 4 test Room. Các test ảnh dùng InputImage từ bitmap, chưa đi qua Photo Picker.
- Chưa đo peak RAM hay kiểm tra độ chính xác trên dữ liệu ngân hàng thực. Chỉ kiểm tra EXIF Software cho một số tên trình chỉnh sửa. Không suy luận gian lận từ thông tin này.

## M2

- Build demo, 24/24 test JVM. Lint phát hiện thiếu includeSubdomains, đã sửa và chạy lại thành công với 0 lỗi và 31 cảnh báo.
- 4/4 nhóm Rules trên Auth và Firestore Emulator, có kiểm tra ghi riêng lẻ, tăng sai số đếm, tài khoản chưa xác minh, giả mạo UID, trùng, gửi nhanh và đọc phiếu người khác.
- 7/7 test Android API 36 trong vn.scamshield.demo. Test mới tạo người dùng tổng hợp, xác minh qua Auth Emulator, gửi báo cáo, kiểm tra số lượt, thống kê và gửi trùng qua Android SDK. Không sử dụng cloud.

## M3 và lần kiểm tra tích hợp cuối

- Build debug demo, assembleDebugAndroidTest, lintDebug và testDebugUnitTest thành công. Lint demo 0 lỗi và 31 cảnh báo. M3 ban đầu 28 test JVM, sau bổ sung trường hợp không nhận số tài khoản làm tên người nhận có 29/29 qua (3 BillAmounts, 7 BillParser, 5 CommunityTarget, 4 FamilyPolicy, 5 RuleEngine, 5 UrlRules).
- 8/8 nhóm test Rules chạy qua emulators:exec trên demo-scamshield-vn. Ngoài 4 nhóm M2, có mời sai UID/tự mời/tự kích hoạt, từ chối truy cập ngoài liên kết, thay thành viên, đọc hoặc sửa cảnh báo của người khác, giả sender, gửi kèm text, lặp gửi nhanh, cặp ngược, hủy và từ chối.
- 8/8 Android instrumentation trên API 36 bản .demo. Mở rộng bài gia đình để nối ScanViewModel và FamilyViewModel thật với Room in-memory, xác nhận quét thường và bill không phát sự kiện trước lượt HIGH. Hai người dùng Auth Emulator mời và xác nhận, nhận một cảnh báo từ lượt quét HIGH, đánh dấu đã đọc, hủy liên kết, thử gửi lại thất bại. Runner báo OK (8 tests), 7,267 giây trong lần kiểm tra cuối sau cập nhật backup. Đây là test ở tầng ViewModel, repository và Android SDK. Chưa phải test click xuyên suốt Compose.
- Không thay đổi RuleEngine, UrlRules, các màn SMS/URL/QR, schema Room hoặc bộ công cụ Gradle. Không xóa bài test có sẵn. Kiểm tra git diff --check sạch.
- Còn thiếu đánh giá trên điện thoại thật, TalkBack, thiết bị RAM thấp, offline kéo dài, hai thiết bị vật lý, chi phí/quy mô dịch vụ, Firebase thật, build release và FCM. Chưa thể suy ra tỷ lệ nhận dạng đúng từ các mẫu này.

## Bản bàn giao

- Sau khi thêm android:fullBackupContent cho thiết bị trước Android 12, cả hai biến thể chạy thành công assembleDebug, testDebugUnitTest, lintDebug và assembleDebugAndroidTest. Mỗi biến thể có 29 test JVM qua. Lint mỗi bản còn 0 lỗi, 30 cảnh báo gồm 14 UseTomlInstead, 12 GradleDependency, 2 NewerVersionAvailable, 1 AndroidGradlePluginVersion, 1 MissingApplicationIcon. Không nâng toolchain hoặc bỏ qua lint.
- Bản khách chạy 6 bài OCR và Room. Hai bài LocalFirebaseTest có assumeTrue giới hạn cho .demo nên bị bỏ qua ở bản khách dù runner liệt kê tổng cộng 8. Bản .demo chạy đủ 8/8 khi có hai dịch vụ local.
- UI Automator trên AVD API 36 mở thành công bản .demo. Nhấn Đối chiếu bill thấy nút Chọn ảnh bill. Khi đang là khách, chọn Bảo vệ người thân hoặc Cộng đồng đều dẫn tới hướng dẫn đăng nhập và xác minh email.
- Báo cáo HTML ở app/build/outputs/handoff/lint-guest.html và lint-demo.html. Xem thêm app/build/reports/tests/testDebugUnitTest/index.html. Bản build sau cùng trong outputs/apk/debug là .demo, bản khách được tách sẵn trong handoff.

### Kiểm tra giao diện Photo Picker trên APK cuối của M3

UI Automator trên API 36, bản vn.scamshield.demo. Đã kiểm tra thư viện trống, chép test-fixtures/bill-mau-100000.png vào Pictures/scamshield-demo-bill-mau-100000.png của máy ảo. Mở Đối chiếu bill, nhấn Chọn ảnh bill, chọn đúng ảnh duy nhất trong Photo Picker hệ thống. Preview xuất hiện và ML Kit gợi ý 100.000 ₫. Chọn gợi ý, nhập 90000, xác minh hai ô 90000 và 100000 trước khi bấm Xác nhận và đối chiếu. Màn kết quả hiển thị Sai lệch số tiền, 90.000 ₫, 100.000 ₫, chênh lệch 10.000 ₫ và khuyến cáo ngân hàng. Đã giữ lại ảnh và lượt thử tổng hợp trên máy ảo cho demo. Không kiểm tra giao dịch thật.
