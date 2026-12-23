# Tiến độ 0.5 · nhánh integration/final-scamshield-vn

## Kiểm tra kỹ thuật sau f409ef7

- Checkpoint mã ứng dụng d296083, thay đổi cuối 298a1ff chỉ thuộc cloudQa. Tám mốc gồm e829d37 điều phối Gemini, 864e3cf ngữ cảnh SMS và URL, b9e2c4d so sánh mô hình, 10fd2da phiên và giao diện, b25ab43 mạng và release, d296083 EXIF, 298a1ff đăng xuất và bản ghi tài liệu ở đầu nhánh. Xem [đối chiếu chức năng](FULL_PROJECT_AUDIT.md) và [kết quả chi tiết](TEST_REPORT.md).
- Đã kiểm tra checksum bốn APK chuẩn và bản QA riêng. JVM 82/82 mỗi cấu hình. Lint 0 lỗi, 17 cảnh báo Debug và 3 Release. Guest 19/19, Demo 25/25 và 1/1 từ chối thông báo, Rules 18/18, backend giả lập 3/3. CloudPairTest 1/1 và CloudLogoutTest 1/1 trong tiến trình khác sau khi sửa dọn phiên QA. Đã đóng AVD, giữ dữ liệu và đăng ký. Trang chủ đã thử hai kích thước, có mốc thời gian mở ứng dụng Guest Debug.
- Còn chặn Gemini thật, 0/3 lần đo dùng được. Dừng vì có chỉ dấu billing. Không đổi gói. [Kiểm tra điều kiện miễn phí](MANUAL_SETUP.md) trước mọi yêu cầu tiếp theo. Giữ AI tắt trên bốn APK bàn giao. Safe Browsing, LiteRT và FCM nền chưa tích hợp chạy thật. Cần điện thoại để thử camera, TalkBack và bản ký. Chưa merge main.
- PR #5 còn mở dạng nháp. Không có mã mới của Sơn sau 95d1f9f. Đã đọc lại đề xuất Word, không chỉnh sửa tệp.
- Spark và App Check còn hiệu lực, một đăng ký debug. Không bật billing hoặc sửa Rules. Hạn mức miễn phí khác nhau theo model, xem TEST_REPORT.md.
- P0 đã thêm giới hạn số lượt, nút hủy, thời hạn tổng và khoảng chờ ngẫu nhiên cho lỗi dịch vụ tạm thời. Lượt build đầu 74/74 JVM. Lượt đo tối giản và JSON riêng trên 3.5 Flash-Lite đều lỗi dịch vụ. Không coi thời gian chạy instrumentation là độ trễ Gemini.
- P1 giữ bộ mẫu đánh giá cũ, thêm quy tắc theo ngữ cảnh và thí nghiệm SMS độc lập ở tools/evaluation. P2 thu hồi ViewModel theo phiên, bảo toàn lựa chọn thông báo khi đổi cấu hình. P3 khóa cờ AI cho Release.

## App Check và Gemini · 23/12/2026

- Đã đồng bộ nhánh tích hợp với 95d1f9f của Sơn. Nội dung trùng main ở 8f11119, PR #4 đã hợp nhất.
- Kiểm tra App Check Debug Provider và dependency, tạo AVD API 36 tách riêng, cài Cloud Debug QA. Đăng ký một mã bằng API chính thức sau khi xác minh app, dự án, Spark và enforcement.
- Tin nhắn mẫu đã nhận đủ bốn phần qua Gemini thật trên 74c8be8. Khi chạy lại trên 95d1f9f có lần dịch vụ trả UNAVAILABLE. Đã tách lỗi SDK trong GeminiRequest.kt, thêm test hồi quy và CloudGeminiTest chỉ chạy khi chỉ định. Không thay đổi provider, model, Rules, quyền truy cập hoặc billing.

### Hồi quy và bàn giao ae2c809

Đã build bốn APK chuẩn và một APK QA riêng. 70/70 JVM ở mỗi chế độ, lint không có lỗi. Đã kiểm tra package, chữ ký và SHA-256. Guest 18/18 ngoại tuyến, Demo 24/24 và từ chối quyền thông báo 1/1. Rules 18/18 và backend giả lập gửi 3/3. Xem [kết quả Gemini](TEST_REPORT.md), [đăng ký AVD](MANUAL_SETUP.md) và [bảng APK](RELEASE_GUIDE.md). Tiếp theo cần kiểm tra thiết bị thật, TalkBack, camera, ký Release và nghiệm thu Play Integrity trước khi cân nhắc bật Gemini cho phát hành. FCM nền tiếp tục tắt.

## Lịch sử ngày 22/12/2026

### Q · bàn giao review

Đã cập nhật README, FULL_PROJECT_AUDIT, tài liệu kiến trúc, kiểm thử, cấu hình, phát hành và demo 5/10 phút. Nhánh đích review là integration/final-scamshield-vn vào main, giữ nguyên PR #2 và #3. Xác định commit tài liệu và URL PR bằng git log -1 và gh pr view integration/final-scamshield-vn. Chưa có phê duyệt merge. Chưa thử máy thật, email thật, Gemini, FCM nền, Safe Browsing hoặc LiteRT. Không có khóa ký release trong Git.

## N–P · mốc e66b8be

Đóng gói lại cả bốn APK sau sửa Intent. JVM 63/63 từng chế độ, lint 0 lỗi và 17 cảnh báo phiên bản mỗi bản. Guest ngoại tuyến 18/18, Demo 24/24 và 1/1 khi từ chối thông báo, CloudPairTest 1/1. Đã thu hồi đúng hai tài khoản tổng hợp và hai tài liệu còn lại. Không ghi báo cáo vào cộng đồng thật. SHA-256 cuối ở RELEASE_GUIDE.md. Xem TEST_REPORT.md để phân biệt cloud và emulator.

### Tích hợp 0.5 · N · hồi quy sau sửa Share

Mốc source e66b8be gồm 198a631, 5a0578f, 789b26b và e66b8be. Giữ action và MIME khi xóa extras và ClipData sau khi đọc. Kiểm thử accessibility có thể cuộn hai chiều để tìm nội dung xuất hiện sau xử lý OCR. Chờ chạy lại Demo và Cloud trước đóng gói.

### Tích hợp 0.5 · G–M

Đã xác minh model bằng tài liệu Firebase và sửa API Schema.string() theo Kotlin SDK. Gemini tắt mặc định, muốn thử cần hoàn tất wizard và App Check. Luyện phản xạ có 9 câu. Bổ sung thao tác mở HTTPS từ QR có xác nhận sau phân tích. Không dùng Safe Browsing, LiteRT hoặc push nền. Xem FULL_PROJECT_AUDIT.md.

### Tích hợp 0.5 · C–F

Thêm tín hiệu định danh, giả danh, tài khoản mới, URL IPv4 và tên miền dễ nhầm. Nối tín hiệu cộng đồng theo yêu cầu, cập nhật cùng ID Room, chặn cộng lặp. Đọc ảnh một lần, chặn quá 12 MiB. QR hiển thị máy chủ và cho phép sao chép. Chưa mở liên kết ngoài.

### Tích hợp 0.5 · A–B

Từ 85c0492 (Sơn), tạo integration/final-scamshield-vn. Đã chứa 1524230 và ac9cc8b theo rev-list. PR #2 và #3 giữ nguyên. Đối chiếu đề xuất Word. Tiếp theo là Rule Engine, QR, chia sẻ và AI.

## Lịch sử phiên 0.3 trước khi nhận code Sơn

- A. Đã đối chiếu dự án, quyền IAM, config, billing và nội dung diff. Sao lưu deny-all trước triển khai. Chạy Emulator 18/18 nhóm Rules và 3/3 test backend. Chỉ phát hành firestore:rules vào (default) của scamshieldvn-mmb. Đọc lại lúc release 07:08:41 UTC, nội dung khớp file, billing vẫn tắt, freeTier=true, không thay đổi Functions hay index.
- B–C. Chế độ cloud bật Firestore mặc định, có cờ tắt khẩn cấp. Đã tách source kiểm thử hai tài khoản tổng hợp khỏi APK phân phối. Không gửi báo cáo thử lên thống kê chung. Lần đầu trên AVD sạch, SDK đã qua đăng ký hai tài khoản tổng hợp, kiểm tra từ chối, đăng nhập, tra cứu và khôi phục mạng, liên kết, HIGH, chống trùng, đọc rồi hủy. Lượt chạy thất bại ở bước thông báo cuối. Đã thu hồi đúng hai tài khoản và hai document còn lại của phiên, xác nhận không còn theo khóa.
- D–F. Giới hạn bộ nhớ phiếu đã gửi, kiểm tra quyền thông báo trước truy vấn, hủy thông báo khi UID đổi. Thêm hợp đồng giải thích giới hạn đầu vào và bước duyệt bản nháp văn bản trước phân tích. Không có nhánh mới của Sơn tại lần fetch đầu.

- G. Commit c297153 lưu kiểm thử Rules mới và thông tin phát hành. Chưa phát hiện module mới của Sơn trên origin.
- H–I. Khắc phục nguy cơ thay đổi UID bị bỏ lỡ trong AuthViewModel. NotificationChecks.kt xác minh riêng lúc hiện, đăng xuất, xóa và chặn phát lại. Đã chạy lại sau khi sửa. Bản QA riêng cần cấu hình source Kotlin của AGP 9. Đã sửa cấu hình sau khi phát hiện APK test thiếu CloudPairTest và kiểm tra DEX trước khi chạy.
- J–L. Bản cloud đã có đúng cờ, bốn APK được đóng gói lại sau sửa lỗi. Kịch bản demo 5 và 9 phút nằm ở DEMO_GUIDE.md. Ký phát hành, TalkBack, camera thật và hai điện thoại vẫn chờ thử thủ công.

## Nghiệm thu source 47294f8

- B–C. Lượt mới qua CloudPairTest trên AVD API 36 với cặp QA mới. Đã thử kiểm tra email chưa xác minh, đăng nhập sau khi thiết lập tài khoản thử qua IAM, chuyển tài khoản, tra cứu khóa trống, kết nối lại, phân quyền, tạo và hủy liên kết, HIGH và đã đọc. Không kiểm tra thư xác minh thực hoặc ghi phiếu chung trên cloud.
- D–E. Thông báo được đăng, đăng xuất qua AuthViewModel, Android xác nhận không còn thông báo và không hiện lại khi không có phiên. Đã dọn và kiểm tra tài khoản, sự kiện và stamp của cả hai lượt cloud. Sau thử API trả về billingEnabled=false, một database freeTier=true, Rules khớp, Functions tắt.
- F–G. Hợp đồng bản nháp, ngưỡng điểm và dữ liệu giải thích được ghi ở ARCHITECTURE.md và INTEGRATION_GUIDE.md. Không có thay đổi module mới của Sơn trên GitHub, main ở ac9cc8b. Giữ [Draft PR #2](https://github.com/ThanhThiennn/ScamShieldVN/pull/2). Không merge. Danh sách 78 file trong INTEGRATION_GUIDE.md.
- H–J. Đã build và kiểm tra lại 4 APK, 39/39 JVM mỗi chế độ debug, 0 lỗi/16 cảnh báo lint mỗi bản, demo 17/17 và ca từ chối quyền riêng, khách 9/9 khi không có mạng. Đã dừng phiên AVD tạm và Emulator Suite. Các con số và phạm vi mới nhất xem TEST_REPORT.md. Đã cập nhật SHA-256 sau khi sửa lỗi.
- K–L. Có kịch bản demo 5 và 9 phút, hướng dẫn rollback và ký APK. Cần máy vật lý để kết luận về camera, trợ năng và hiệu năng release. Cần nhóm xác nhận trước khi merge. Không deploy FCM.

## Lịch sử trước khi triển khai

### Bàn giao Spark • ngân sách 0 đồng

**[Draft PR #2](https://github.com/ThanhThiennn/ScamShieldVN/pull/2)** từ feat/thien-bill-community-family vào main. Đã đẩy 6 commit đầu đến c5825a9. GitHub báo OPEN, isDraft=true và MERGEABLE khi so với main ở ac9cc8b. Không merge, không force push. Commit ghi nhận PR chỉ sửa tài liệu. Trước khi review lại, kiểm tra đầu nhánh nếu main đã thay đổi.

- Kiểm tra trước push gồm diff --check, 76 đường dẫn, 99 tệp văn bản và phần thay đổi của các commit. Không phát hiện mẫu credential được kiểm tra. Không đưa JSON Firebase, local.properties, file DOCX riêng hoặc APK lên Git. Xác nhận lại metadata cloud và Rules sau QA, bản hiện hành vẫn khớp bản deny-all dùng để tạo diff.
- Đã dừng Local Emulator Suite và AVD tạm. Để chạy lại, xem [kịch bản demo](DEMO_GUIDE.md). APK ở app/build/outputs/handoff/ trên máy build. Không cần dịch vụ trả phí.
- Bước tiếp theo là nhóm review PR và [diff Rules](FIRESTORE_RULES_DIFF.md) riêng biệt. Chưa có phê duyệt deploy. Không mở Firestore cho bản cloud trước khi đối chiếu release Rules. Không dùng dữ liệu người thật để demo.

- A. CLI xác nhận đúng một dự án khớp trong 6 dự án. Đúng package và app. API Firestore đã bật, (default) ở asia-southeast1, freeTier=true, billingEnabled=false. Không thấy collection hoặc composite index, Rules hiện hành từ chối toàn bộ. Không thay đổi cloud. Đã tải Rules vào build/qa để tạo diff. Cần duyệt trước deploy.
- H. Kiểm tra origin, quyền GitHub và fetch. main ban đầu ở e32d948, sau đó có ac9cc8b chỉ sửa tiêu đề README. Lưu mã nguồn theo nhóm, loại file cấu hình riêng và DOCX. Không merge.

- B và C. FirestoreCommunity, CommunityViewModel và firestore.rules chuyển phiếu vào reportLimits/{uid}/votes/{target}, chỉ chủ xem, phân trang 10 mục. Không tự lấy thống kê, giảm nhấn lặp và thêm lỗi quota. Không phát sinh thao tác cloud. Bộ test trước ca phân trang trùng thời gian qua 13/13 Rules và 3/3 backend.
- D và E. FirestoreFamily và FamilyViewModel giới hạn liên kết 25 mục/trang, cảnh báo 20 mục. ForegroundFamilyNotifications sử dụng cùng luồng hộp thư và kiểm tra liên kết trên server. Chỉ có hiệu lực trong phiên khi app đang mở. Khóa cấu hình push trong app/build.gradle.kts, giữ mã nguồn FCM tham khảo.
- F và G. Đã biên dịch Kotlin demo. Bổ sung SparkTest, LocalFirebaseTest, rules-tests/community.test.js. Kiểm thử xong ba debug 37/37 JVM mỗi chế độ, cloud release chưa ký, lint 0 lỗi và 16 cảnh báo phiên bản cho từng bản. AVD API 36 demo 17/17, thêm lượt quyền từ chối, khách ngoại tuyến 9/9. Rules cuối cùng 14/14, backend 3/3. Chưa xác nhận trên điện thoại thật.
- I. Đối chiếu DOCX gốc, commit mới và source nhánh. Giữ nguyên tiêu đề README của main. Chưa thấy Share Intent, Gemini, luyện phản xạ, Safe Browsing hay LiteRT trong source hiện có. Xem INTEGRATION_GUIDE.md để ghép với Sơn.
- J và K. Đã kiểm tra manifest, package, resource Firebase, chữ ký và SHA-256 của 4 APK cục bộ. Đã ghi kiến trúc, hạn mức, diff Rules, kịch bản và hướng dẫn ký trong docs. Chỉ guest và demo đã cài lên AVD. Còn chờ duyệt riêng Rules và môi trường thử cloud, kiểm tra máy thật, ký release. Không triển khai Functions hoặc thay đổi gói.
- Các commit 2f673bd, b505c74, 8b51a1e, eaca165 và 4db83f4 đã lưu toàn bộ source trên nhánh riêng. Xem INTEGRATION_GUIDE.md để đối chiếu 76 file, TEST_REPORT.md để phân biệt từng môi trường. Xác nhận đầu nhánh trước khi review bằng git log và git ls-remote origin refs/heads/feat/thien-bill-community-family.

## QA trước khi mở Firestore

Các mục bên dưới là lịch sử của phiên trước, kể cả số lượng test và trạng thái cloud.

### Tiến độ QA 22/12/2026

- Xác minh CLI và app/google-services.json cùng trỏ đến scamshieldvn-mmb, đúng tên, số dự án, app và package. Email/password đã bật. API Firestore và Functions tắt. Billing tắt. Chưa tạo hoặc deploy tài nguyên cloud.
- Tách build guest, demo và cloud. Dùng -PfirebaseMode=demo cho máy ảo và -PfirebaseMode=cloud để kiểm tra cấu hình Auth thật. Không bật firestoreReady trước khi có database và Rules được duyệt.
- Hoàn thành rà soát OCR, truy vấn gần nhất, listener, luồng tài khoản và thông báo. Rules 11 nhóm, backend 3 nhóm qua trên emulator, FCM thật chưa xác minh. Chi tiết xem FIREBASE_SETUP.md và TEST_REPORT.md.
- Git đang ở feat/thien-bill-community-family, gốc e32d948. Không tự commit/push. Không thêm file DOCX có sẵn của người dùng.

## Bàn giao hiện tại

- A và B. Sửa xử lý ảnh, định dạng tiền, ứng viên có phí và số dư, giao diện xác nhận, truy vấn Room và vòng đời listener. Camera thật, TalkBack, thiết bị RAM thấp và profiler còn chờ. Kiểm tra Photo Picker trên APK khách khớp mức chênh lệch 10.000 ₫.
- C và D. Build cloud đúng cấu hình Google Services. Bản demo qua Auth, Community và Family trên emulator, gồm chuyển tài khoản, cảnh báo HIGH, đọc và hủy liên kết. Chờ Sơn xác nhận dịch vụ, khu vực và môi trường thử riêng. Phải lấy Rules hiện hành và duyệt diff trước deploy.
- E. Đã viết Android client và backend, xác nhận thiết bị và kiểm tra liên kết. Test dùng hàm gửi giả lập. Chờ duyệt riêng Functions, chi phí, triển khai và thử hai thiết bị trước khi bật push.
- F và G. Guest, demo, cloud debug qua 33/33 JVM mỗi chế độ. Lint mỗi chế độ và cloud release còn 16 cảnh báo phiên bản, 0 lỗi. Android API 36 demo qua 14/14, guest ngoại tuyến qua 9/9 trong nhóm OCR và Room. Có 4 APK tại app/build/outputs/handoff, gồm release cloud chưa ký. Đã dừng AVD thử và Firebase Emulator.
- H. [Danh sách 70 file, nhóm commit và PR](INTEGRATION_GUIDE.md). Không thấy commit mới trên origin/main tại lúc fetch. Chờ Sơn cung cấp nhánh mới nếu có. Giữ nguyên toàn bộ thay đổi chưa commit.

Xem [kết quả và giới hạn](TEST_REPORT.md), [bảo mật](SECURITY_REVIEW.md), [Firebase](FIREBASE_SETUP.md), [kiểm tra máy thật](MANUAL_SETUP.md) và [demo](DEMO_GUIDE.md).

## Lịch sử triển khai trước QA

Các ghi chú bên dưới phản ánh trạng thái cũ trước khi có cấu hình Firebase thật.

- Bắt đầu từ feat/bill-ocr, đọc tài liệu DOCX chưa track và giữ nguyên. GitHub CLI đã xác thực. Chưa có app/google-services.json. Dùng demo-scamshield-vn khi thử cục bộ.
- M1 hoàn thành trên nhánh. M2 đã qua 4 nhóm Rules và test tích hợp Auth, Firestore trên Android. M3 đã qua 8 nhóm Rules toàn dự án và luồng 2 tài khoản trên API 36. Xem TEST_REPORT.md và MANUAL_SETUP.md trước khi bàn giao.

### Bàn giao lần trước

- OCR có ảnh xem trước, biểu mẫu 5 trường, đọc EXIF, đối chiếu có giải thích và lịch sử theo schema 2. Giữ kết quả chi tiết riêng tư trong phiên xử lý.
- Cộng đồng có tra cứu, phân loại và tổng hợp lũy kế. Người thân có liên kết qua mã, đồng thuận hai bên, thông báo khi HIGH và danh sách 50 cảnh báo mới nhất. Giới hạn tần suất do Firestore Rules thực thi.
- Bản demo dùng cờ Gradle riêng và cài song song bản khách. Không có kết nối production. CLI cần xác thực lại, đang chờ project ID của Sơn. Không triển khai FCM, Cloud Functions hoặc billing.
- Điểm kiểm tra tiếp theo là Photo Picker trên điện thoại, TalkBack, kết nối yếu và rà soát Rules trước khi đưa lên dự án thật. Chưa commit, push hay merge. Các bước kiểm thử và PR nằm trong MANUAL_SETUP.md.

## Bản đồ source để tiếp tục

Các đường dẫn sau tính từ app/src/main/java/vn/scamshield/.

| Phần | File chính |
|---|---|
| Bill | domain/BillAmounts.kt, domain/BillParser.kt, data/ocr/MlKitBillTextRecognizer.kt, feature/bill/BillScreen.kt, feature/bill/BillOcrViewModel.kt |
| Firebase | ShieldApplication.kt, data/remote/Cloud.kt, feature/auth/AuthViewModel.kt |
| Cộng đồng | domain/Community.kt, domain/Contracts.kt, data/remote/FirestoreCommunity.kt, feature/community/CommunityScreen.kt, feature/community/CommunityViewModel.kt |
| Người thân | domain/Family.kt, data/remote/FirestoreFamily.kt, feature/family/FamilyScreen.kt, feature/family/FamilyViewModel.kt |
| Gắn vào luồng ứng dụng | ScamShieldApp.kt, core/navigation/Screen.kt, feature/home/HomeScreen.kt, feature/ScanViewModel.kt |

Ở gốc dự án có firestore.rules, firebase.json, rules-tests/community.test.js, rules-tests/family.test.js, rules-tests/android.ps1. Cấu hình mạng cục bộ ở app/src/localFirebase/. Test Kotlin ở app/src/test/java/vn/scamshield/domain/. Test tích hợp ở app/src/androidTest/java/vn/scamshield/LocalFirebaseTest.kt và app/src/androidTest/java/vn/scamshield/data/local/.

## Bàn giao cuối PR #5

Các mốc trước merge nằm trong Git. Sau khi merge, xem khối kết quả cuối tại [PR #5](https://github.com/ThanhThiennn/ScamShieldVN/pull/5) và hai tệp máy build `app/build/outputs/handoff/PROGRESS.md`, `app/build/outputs/handoff/APK_MANIFEST.md`. Mốc source của ứng dụng là fcaba0a. Các thay đổi sau đó chỉ thuộc kiểm thử và bàn giao. Khi tiếp quản, chạy git status -sb, git fetch origin, gh pr view 5 --json state,mergedAt,mergeCommit và git log -1 origin/main trước khi quyết định làm tiếp.

Ưu tiên [nhật ký gốc](../PROGRESS.md), [tóm tắt kỹ thuật](../HANDOVER.md) và [hạng mục chưa hoàn tất](../REMAINING_TASKS.md). Mọi hướng dẫn cũ về thử nghiệm Gemini đã dừng.
