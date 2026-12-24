# Nhật ký nghiệm thu và bàn giao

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
