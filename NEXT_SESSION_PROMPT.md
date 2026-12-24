## Tiếp quản phát hiện v5 · 25/12/2026

Đọc AGENTS.md và [checkpoint](DETECTION_UPGRADE_CHECKPOINT.md) trước phần lịch sử bên dưới. Nhánh feature/detection-security-20261225, mã sản phẩm 261dbb7, báo cáo 5a9e115. Kiểm tra lại git status -sb, git rev-parse HEAD, git log --oneline HEAD --not --remotes. Không stage gradle.properties, docs/TEST_REPORT.md hay CHATGPT_HANDOVER.md cục bộ. Không push, merge hoặc triển khai dịch vụ.

Guest 0.8 (7) ở app/build/outputs/detection-guest-261dbb7, không dùng làm Cloud. 135 JVM, 23 + 1 Android đạt trên AVD API 36, Lint 0 lỗi 19 cảnh báo. Chưa chạy Release, Demo, Cloud hay điện thoại thật trong đợt này. Google và Facebook giữ kết quả đã nghiệm thu ở phiên trước. Không mở Gemini, liên kết thật, Shared Cache production hoặc LiteRT. Thêm -PgeminiReady=false vào lệnh Guest, giữ nguyên cấu hình cá nhân.

Ưu tiên [P1–P6 điện thoại](docs/PHYSICAL_QR_TEST_GUIDE.md) khi có thiết bị được cấp quyền. [Holdout nội bộ](docs/ERROR_ANALYSIS.md) cùng tác giả, F1 0,554 tại 35, bỏ sót 74/120, gồm 18/18 G4. Không dùng để chọn tham số hoặc tuyên bố kiểm chứng ngoài mẫu. Trước khi điều chỉnh vòng sau, cần dữ liệu đánh giá mới, gán nhãn độc lập và khóa trước. Chưa sửa UIT.

---

# Tiếp quản ScamShield VN 0.8 · Codex · 25/12/2026

Tiếp tục từ workspace `D:\ScamShieldVN\ScamShieldVN`, kho `https://github.com/ThanhThiennn/ScamShieldVN`. Làm việc bằng tiếng Việt, tuần tự và ưu tiên yêu cầu mới nhất của chủ dự án. Dùng workspace này, không clone lại. Bản mới nhất nằm trong working tree.

## Sau sprint cốt lõi

Nhánh `feature/verified-services-20261224`, HEAD `0547407f1f8aac68a3b0925dc61b453c0e2d78c1`, chưa có upstream. Main và origin/main cục bộ `6f4d620`. Có 19 commit chưa nằm trên các nhánh origin theo refs cục bộ. Không stage, commit, push hay merge trong sprint.

`git status -sb` có 15 tệp sửa và 1 tệp mới chưa theo dõi. Trạng thái dự kiến khi tiếp tục như sau.

```text
## feature/verified-services-20261224
 M NEXT_SESSION_PROMPT.md
 M PROGRESS.md
 M REMAINING_TASKS.md
 M app/src/androidTest/java/vn/scamshield/LocalFirebaseTest.kt
 M app/src/androidTest/java/vn/scamshield/data/local/BillOcrTest.kt
 M app/src/main/java/vn/scamshield/ScamShieldApp.kt
 M app/src/main/java/vn/scamshield/domain/BillParser.kt
 M app/src/main/java/vn/scamshield/domain/UrlReportTarget.kt
 M app/src/main/java/vn/scamshield/feature/ScanViewModel.kt
 M app/src/main/java/vn/scamshield/feature/scan/ScanScreens.kt
 M app/src/test/java/vn/scamshield/domain/BillParserTest.kt
 M app/src/test/java/vn/scamshield/domain/UrlReportTargetTest.kt
 M app/src/test/java/vn/scamshield/feature/ScanViewModelSafetyTest.kt
 M docs/TEST_REPORT.md
 M gradle.properties
?? CHATGPT_HANDOVER.md
```

Sprint và nghiệm thu gồm 5 tệp Kotlin sản phẩm, 3 tệp JVM, 2 tệp androidTest và 4 tệp bàn giao. Giữ nguyên thay đổi có sẵn trong `gradle.properties` của chủ dự án và `docs/TEST_REPORT.md` của đợt đăng nhập. Bản sao ở mốc HEAD không chứa các thay đổi mới chưa commit.

**Nghiệm thu 25/12/2026 · PASS 3/3 trên Demo API 36.** Cloud Debug Lint 0 lỗi, 17 cảnh báo. Không sửa mã sản phẩm. Kế thừa 49/49 JVM và Room 3.600 dòng vì đầu vào không đổi. Đã thêm ba ca Android trong hai tệp androidTest. Trên Medium_Phone_API_36 với Auth/Firestore Emulator cô lập, hàng đợi HIGH đầy cho phép thử lại, nhấn hai lần chỉ có một cảnh báo trong hộp nhận. STK bị ngắt không tạo khóa. ML Kit đọc ảnh tổng hợp có dấu âm và chỉ gợi ý số dương hợp lệ. Chi tiết trong PROGRESS.md.

APK Demo và test đã so SHA-256 bản cài. Thư mục `app/build/outputs/core-08-demo-1798141954182` chứa hai APK, SHA256SUMS.txt và bản sao Cloud trước khi đổi chế độ. Output Gradle hiện tại là **Demo**. Không dùng app-debug.apk hiện tại thay cho Cloud. Emulator Firebase đã dừng. Không chạy lại ba ca nếu đầu vào giữ nguyên.

Firestore Rules production đã đối chiếu chỉ đọc ở sprint trước, khớp main 6f4d620. Bản cục bộ khác ở kiểm tra email, kiểu mã sự kiện và quyền đọc cache. Không thay Rules.

Cloud Debug 0.8 (7) ở `app/build/outputs/core-08-1798140435301/ScamShieldVN-cloud-debug.apk`. SHA-256 `A9A74CA6ADB476ACE44323BD8D7BDA85EF1BE6448ED0DB7466FA7B4F002BD073`. Đã kiểm tra gói, chữ ký, chứng thư và cờ sẵn sàng Google/Facebook. Chưa cài lên AVD. Bộ `HANDOFF_0_8` giữ nguyên 4/4 SHA-256.

Google A → Khách → A đạt PRODUCTION AUTH PASS trên AVD, UID MATCH. Chưa xác nhận đổi sang Google B. Facebook đăng nhập thật và đăng xuất PASS, email chờ xác minh, chưa xác nhận đăng nhập lại. Account Linking thật NOT RUN. Đây là kết quả trên APK trước sprint.

## Thứ tự tiếp tục

1. Ba lỗi cốt lõi đã đạt ở mức kiểm thử đích. Chỉ khi cần nghiệm thu giao diện, kiểm tra thao tác bấm thử lại và thu hồi đồng thuận trong Demo cô lập. Không ghi mẫu production.
2. NOT RUN trong lượt này gồm kiểm thử UI toàn luồng, điện thoại thật, Guest/Release, bộ JVM đầy đủ và bộ Rules/Functions riêng. Không tự mở rộng phạm vi. Giữ các bộ đã bàn giao.

Tạm dừng kiểm thử đăng nhập mở rộng, Gemini, AI Shared Cache production và LiteRT. Không cập nhật Word/PDF/slide. Khi chủ dự án yêu cầu mở lại mục 03, dùng Email/Password đã xác minh và danh tính chưa gắn UID khác. Chủ dự án tự nhập mật khẩu và chọn danh tính.

Lệnh JVM đã chạy, chỉ dùng lại nếu đầu vào thay đổi. Sao lưu APK trước khi chuyển chế độ. Thư mục previous cạnh APK mới có các APK đầu vào trước sprint. Không sao chép cấu hình riêng vào bộ nộp.

```powershell
.\gradlew.bat --offline -PfirebaseMode=cloud :app:assembleDebug :app:testDebugUnitTest --tests "*ScanViewModelSafetyTest" --tests "*BillParserTest" --tests "*BillAmountsTest" --tests "*UrlReportTargetTest" --tests "*FinalSignalsTest" --tests "*IntegrationSignalsTest" --tests "*FamilyPolicyTest" --tests "*CommunityTargetTest"
```

## Đối chiếu trước khi làm

1. Đọc CHATGPT_HANDOVER.md, AGENTS.md, HANDOVER.md, các mục 0.8 đầu PROGRESS.md và REMAINING_TASKS.md, MANUAL_SETUP_CHECKLIST.md, docs/TEST_REPORT.md và tài liệu liên quan trong docs/. Các mục 0.5–0.7 là lịch sử. Kiểm tra bằng lệnh chỉ đọc.

```powershell
git status -sb
git branch -vv
git rev-parse HEAD main
git remote
git rev-list --left-right --count origin/main...HEAD
git log --oneline HEAD --not --remotes
```

2. Nhánh `feature/verified-services-20261224` chưa có upstream, HEAD `0547407f1f8aac68a3b0925dc61b453c0e2d78c1`. Main và origin/main tại `6f4d620cc7d69b558fabf3649619d82cefe779fb`. Lúc bàn giao có 19 commit chưa push, trong đó 6 thuộc 0.8. Không tự chuyển về main. Nếu trạng thái đã thay đổi, kiểm tra nguyên nhân trước khi tiếp tục. Không in URL có thông tin xác thực.
3. Giữ nguyên thay đổi cục bộ của chủ dự án trong `gradle.properties`. Không in nội dung, không stage. Không làm mất thay đổi khác. Không reset hard, force push, xóa nhánh, push, merge hoặc deploy theo chỉ dẫn lịch sử.
4. Bản dự phòng ở `D:\ScamShieldVN\BACKUP_0547407_v08`. Nếu workspace gốc vẫn còn, làm việc tại đó. Nếu mất kho, khôi phục bundle vào thư mục mới theo CHATGPT_HANDOVER.md. Tệp cấu hình riêng cần được chủ dự án khôi phục tại máy. Không lấy GitHub main làm bản thay thế 0.8.

## Giới hạn

- Chủ dự án thao tác Console và đăng nhập. Chỉ báo trạng thái cấu hình, không ghi định danh thật hoặc đọc nhật ký xác thực. Không giả lập thông tin nhà cung cấp.
- Giữ nguyên phần Gemini của chủ dự án. Không tự gọi thật, đổi model, prompt, cờ hoặc đọc nhật ký xác thực. Chỉ hồi quy bằng mock khi có thay đổi liên quan. Dùng dữ liệu tổng hợp, Demo chỉ dùng Emulator. Không đưa dữ liệu thật lên cloud.
- Không chạy lại bộ đã đạt khi đầu vào không đổi. Khi cần build mới, giữ APK của từng chế độ trước khi đổi cấu hình, theo AGENTS.md và HANDOVER.md. Không ghi đè HANDOFF_0_8 hay các bộ trước. Cập nhật PROGRESS.md và REMAINING_TASKS.md khi có kết quả mới. Phân biệt rõ mock, Emulator, thiết bị thật và production.
- Giữ Spark 0 đồng, không bật billing, không triển khai Rules hoặc Functions, không hạ App Check hoặc xác minh email. Bảo toàn Room v3, UID và đồng thuận, ngưỡng 35/70 và lịch sử Thiên, Sơn. Không gỡ ứng dụng có dữ liệu. Chưa dựng lại Word, PDF và slide trước khi hoàn tất nghiệm thu thật và nhận yêu cầu của chủ dự án.
