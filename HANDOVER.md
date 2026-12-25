# Bàn giao ScamShield VN

## Mốc tiếp quản 0.8

Nhánh feature/verified-services-20261224, gốc 3600785. Giữ gradle.properties của chủ dự án ngoài các commit đợt này. Không sao chép cấu hình cục bộ, nhật ký xác thực hay keystore. Xem HANDOFF_0_8/THAY_DOI.md trên máy bàn giao để tra SHA. Bộ 0.7 được đối chiếu với bản sao ngoài repository.

Đọc [các bước thủ công](MANUAL_SETUP_CHECKLIST.md) trước khi thử Cloud. Kiểm tra [kết quả theo môi trường](docs/TEST_REPORT.md) và [giới hạn](REMAINING_TASKS.md). Không dùng hướng dẫn thử với dữ liệu tổng hợp trên dự án thật. Chưa cập nhật báo cáo UIT, slide hoặc triển khai dịch vụ thật. Các mốc dưới đây thuộc lịch sử.

## Mốc tiếp quản 0.7

Tiếp tục feature/verified-services-20261224, giữ bộ FEATURE_HANDOFF 0.6 riêng. HANDOFF_0_7 chứa bản thử nghiệm tiếp theo. Đọc PROGRESS.md, REMAINING_TASKS.md và docs/TEST_REPORT.md mới nhất. Thiết lập chính thức theo docs/SOCIAL_AUTH_SETUP.md trước khi thử Google hoặc Facebook. Gemini thật do chủ dự án phụ trách. Không deploy Functions hoặc Rules. Xem phần dưới như quy trình và bằng chứng của các mốc trước.

> **Cập nhật 0.6 · 24/12/2026**. Đọc [nghiệm thu](docs/TEST_REPORT.md), [kiểm thử dữ liệu](docs/DATABASE_TEST_REPORT.md), [bảo mật](docs/SECURITY_TEST_REPORT.md), [thiết kế Room và Firestore](docs/DATABASE_DESIGN.md), [backend](docs/BACKEND_ARCHITECTURE.md), [từ điển](docs/DATA_DICTIONARY.md), [cache AI](docs/AI_CACHE_DESIGN.md) và [điều kiện Gemini](docs/GEMINI_QA.md). Nhánh feature/verified-services-20261224, mã ứng dụng c2b0586, kiểm thử 74d657d và 4efef5c. Gói FEATURE_HANDOFF dùng riêng. Chưa nghiệm thu Gemini thật. Không hạ cấp cơ sở dữ liệu v3, không triển khai dịch vụ hoặc ghi thử trên production. Nội dung về 0.5 dưới đây là lịch sử.

**Cập nhật 24/12/2026.** Dùng mã ứng dụng `be3adfa` trên `completion/final-20261224`, [bảng SHA mới](APK_MANIFEST.md), [ca đã chạy](docs/TEST_REPORT.md) và [việc chưa kiểm chứng](REMAINING_TASKS.md). Bộ nộp Nhóm 11 ở FINAL_SUBMISSION ngoài Git. Bản handoff và các số liệu dưới đây thuộc đợt PR #5, giữ để đối chiếu.

## Mốc tích hợp PR #5

Đồ án Android hỗ trợ nhận diện dấu hiệu lừa đảo tại Việt Nam của Thiên và Sơn. Kho https://github.com/ThanhThiennn/ScamShieldVN, workspace D:\ScamShieldVN\ScamShieldVN. Đọc [nhật ký](PROGRESS.md) để biết HEAD, trạng thái kiểm thử và PR #5. Mốc đầu lượt nghiệm thu là 51ca2bd trên integration/final-scamshield-vn, mã ứng dụng d296083.

Ứng dụng dùng Kotlin, Compose, MVVM, Room và ML Kit cục bộ. Phần trực tuyến gồm Firebase Authentication và Firestore cộng đồng, bảo vệ người thân. Đọc [kiến trúc](docs/ARCHITECTURE.md), [kiểm toán](docs/FULL_PROJECT_AUDIT.md), [QA cũ](docs/TEST_REPORT.md), [thiết lập](docs/MANUAL_SETUP.md), [demo](docs/DEMO_GUIDE.md) và [phát hành](docs/RELEASE_GUIDE.md).

Ưu tiên ngân sách 0 đồng. Không chạy lại các bước Gemini trong tài liệu lịch sử, kể cả trên AVD đã đăng ký. Giữ mã và giải thích cục bộ. Không gỡ app hoặc Wipe Data. Các đầu việc tiếp theo trong REMAINING_TASKS.md.

## Phạm vi và trách nhiệm

Sơn xây dựng luật, SMS, URL, QR, Share, phần giải thích và luyện tập. Thiên xây dựng OCR, lưu lịch sử, cộng đồng, người thân, Firebase và tích hợp QA. Kiểm chứng đóng góp bằng git log --graph --all --oneline và git shortlog -sn HEAD. Các mốc 1524230 và 95d1f9f đều cần nằm trong lịch sử tích hợp. Tên đường dẫn Kotlin sau đây tính từ app/src/main/java/vn/scamshield/.

- MainActivity nhận ACTION_SEND text/plain, image/* và onNewIntent. platform/SharedContent.kt kiểm tra kiểu, nguồn content và quyền đọc. ScamShieldApp.kt và core/navigation/Screen.kt chuyển đến bản nháp tin nhắn, URL, trang đối chiếu hoặc hộp thư. Quét QR bằng feature/qr/QrScreen.kt, CameraX và ML Kit, yêu cầu xác nhận trước khi chuyển sang trình duyệt. Không cho phép mở URL khi có tín hiệu.
- feature/ScanViewModel.kt nhận nội dung → domain/RuleEngine.kt và UrlRules.kt → ScanResult trong domain/Contracts.kt → Room và trang kết quả. Chuẩn hóa NFKC, bỏ ký tự định dạng, xử lý ngữ cảnh và phủ định. Gộp dấu hiệu cùng loại, giới hạn 0–100. 0–34 chưa phát hiện bất thường, 35–69 đáng ngờ, 70–100 nguy hiểm. Tra cứu do người dùng chủ động, tối đa ba khóa, cộng một lần theo số phiếu cao nhất. Điểm có giải thích, không phải xác suất. Không mở website để lấy điểm.
- feature/bill → data/ocr/MlKitBillTextRecognizer.kt → domain/BillParser.kt. Photo Picker, giới hạn 12 MiB, giải mã có lấy mẫu, EXIF và xem trước. Cho sửa năm trường và đối chiếu. Không đưa ảnh hoặc chi tiết nhận dạng vào Firestore. Người dùng cần kiểm tra ứng dụng ngân hàng. feature/practice có chín tình huống ngoại tuyến.
- data/local/HistoryDatabase.kt, RoomHistory.kt, app/schemas. Room 2 có bảng scans, khóa (owner,id), chỉ mục (owner,createdAt), type, score, level, signalsJson, advice, status, createdAt, fromQr, billExpected và billActual. MIGRATION_1_2 thêm hai cột tiền nullable. Lịch sử khách dùng chung bản cài. Xóa lịch sử không xóa phiếu cộng đồng.
- ShieldApplication, data/remote/Cloud.kt và feature/auth/AuthViewModel.kt tách đăng nhập, xác minh email, phiên và thay đổi UID. Firestore cache trong RAM, hủy ViewModel theo hồ sơ. FirestoreCommunity.kt cập nhật reportLimits/{uid}, votes/{key} bên dưới, targets/{key} và trends/{reason} cùng giao dịch. Khóa băm có thể bị dò từ tập giá trị nhỏ. Không coi số phiếu là kết luận về một cá nhân.
- FirestoreFamily.kt và feature/family quản lý links/{sender~recipient} theo pending/active. Chỉ người nhận chấp thuận. Hủy bằng xóa liên kết. HIGH chỉ gửi tham chiếu, người gửi, thời gian và trạng thái đọc vào inbox/{uid}/alerts/{event}, kiểm soát bằng limits/{sender}. Giới hạn 25 liên kết/trang và 20 cảnh báo gần nhất. Listener có awaitClose. Khi đang mở ứng dụng và được cho phép, kiểm tra lại liên kết trước thông báo cục bộ. Không xóa lịch sử cảnh báo cũ khi hủy.
- firebase.json, firestore.rules, rules-tests/ và functions/test. Rules kiểm tra email xác minh, UID, trường hợp lệ, quyền sở hữu, các tài liệu đi kèm, chống trùng và giới hạn truy vấn. Không deploy trong nghiệm thu. functions/ chỉ dùng mô phỏng logic backend. Đọc docs/SECURITY_REVIEW.md và docs/FIRESTORE_RULES_DIFF.md khi đánh giá thay đổi riêng.

## Build và kiểm thử trên Windows

Mở gốc kho bằng Android Studio, dùng Gradle Wrapper, SDK 37, Build Tools 37.0.0, Java target 17, JDK tương thích Gradle và Emulator Suite (máy QA dùng JDK 25). Cần Node.js, Firebase CLI và Android SDK Platform Tools trên PATH. Để Git bỏ qua local.properties và app/google-services.json do chủ dự án cấp. Cloud kiểm tra project scamshieldvn-mmb và vn.scamshield. Không đưa tệp này lên Git. Chỉ kiểm thử miễn phí. Không chạy clean trước khi sao lưu APK và báo cáo cục bộ.

Ba cấu hình dùng thuộc tính Gradle, không phải ba flavor. Guest vn.scamshield.guest chạy offline. Demo vn.scamshield.demo kết nối 10.0.2.2 cổng 9099/8080 cho AVD. Cloud vn.scamshield dùng Auth email và Firestore (default) ở asia-southeast1. Cờ cloudQa chỉ bổ sung lớp instrumentation. Sao chép output ngay sau mỗi lần build. Nếu cache đủ thì thêm --offline. Không bật cờ AI.

```powershell
.\gradlew.bat :app:tasks --all
$dir = "app/build/outputs/final-qa"
New-Item -ItemType Directory -Force "$dir/tests" | Out-Null
foreach ($mode in 'guest','demo','cloud') {
  $extra = @()
  if ($mode -eq 'cloud') { $extra = @('-PcloudQa=true',':app:assembleRelease',':app:lintRelease') }
  .\gradlew.bat "-PfirebaseMode=$mode" -PgeminiReady=false :app:assembleDebug :app:assembleDebugAndroidTest :app:testDebugUnitTest --rerun :app:lintDebug @extra
  if ($LASTEXITCODE) { throw "Build failed" }
  Copy-Item app/build/outputs/apk/debug/app-debug.apk "$dir/ScamShieldVN-$mode-debug.apk"
  Copy-Item app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk "$dir/tests/$mode-androidTest.apk"
}
Copy-Item app/build/outputs/apk/release/app-release-unsigned.apk "$dir/ScamShieldVN-cloud-release-unsigned.apk"
python tools/qa/verify_apks.py $dir
```

Công cụ xác minh dùng Python, aapt và apksigner cho 0.5 (code 4). Dừng nếu bất cứ lệnh nào lỗi. Chỉ phát hành APK theo APK_MANIFEST.md. Gradle XML ở app/build/test-results/testDebugUnitTest và app/build/reports/ bị ghi lại theo từng cấu hình.

### Kiểm thử không ghi cloud

Sử dụng AVD thử riêng. Thay emulator-5556 bằng serial AVD đúng. Khi chưa có packages, chạy npm.cmd --prefix rules-tests ci và npm.cmd --prefix functions ci với lockfile. Không chạy test Rules trên emulator chứa dữ liệu cần giữ vì suite làm trống dữ liệu thử. Không chia sẻ stdout chứa liên kết Auth Emulator.

```powershell
adb devices -l
$serial = "emulator-5556"
adb -s $serial install -r "$dir/ScamShieldVN-guest-debug.apk"
adb -s $serial install -r "$dir/tests/guest-androidTest.apk"
# Ngắt mạng trên AVD trước khi đo Guest, xác minh mạng trước và sau.
adb -s $serial shell am instrument -w -e notClass vn.scamshield.LocalFirebaseTest vn.scamshield.guest.test/androidx.test.runner.AndroidJUnitRunner
# Khôi phục mạng, kiểm tra cổng 8080 và 9099 đang trống.
firebase.cmd emulators:exec --only auth,firestore --project demo-scamshield-vn "npm.cmd --prefix rules-tests test && npm.cmd --prefix functions test"
firebase.cmd emulators:exec --only auth,firestore --project demo-scamshield-vn "powershell.exe -NoProfile -File rules-tests/android.ps1 -Serial $serial -ArtifactDirectory $dir"
```

### Nghiệm thu Cloud có kiểm soát

Chỉ dành cho người được phép kiểm thử production với hai tài khoản tổng hợp, trên ScamShield_AppCheck_API_36 đã đăng xuất. Không chạy trên điện thoại cá nhân. Dùng đúng Firebase CLI cài bằng npm trên Windows với quyền đọc billing, Rules, quản lý fixture Auth và thu hồi dữ liệu thử. Công cụ dùng API nội bộ của CLI nên cần kiểm tra lại khi đổi phiên bản. Không cấp thêm quyền nếu chưa có phê duyệt. Cài đè bằng -r, cấp quyền thông báo qua Settings và trả về trạng thái cũ sau kiểm thử. Không chạy toàn bộ test package Cloud.

```powershell
adb -s $serial install -r "$dir/ScamShieldVN-cloud-debug.apk"
adb -s $serial install -r "$dir/tests/cloud-androidTest.apk"
node tools/qa/cloud-pair.cjs --isolated-cloud-pair $serial
```

Công cụ so SHA hai APK, đối chiếu project, thiết bị, Rules, Spark, xác nhận không có lượt dở rồi mới tạo cặp mới. Chỉ xác minh và thu hồi đúng tài khoản thử, kèm tài liệu cảnh báo của cặp. Không gửi thư hoặc báo cáo. Nếu có build/qa/active-pair.json, dừng và để quản trị viên đối chiếu phạm vi, thời gian và tình trạng dọn dẹp. Không xóa dấu vết hay chạy lặp để bỏ qua kiểm tra. Không chép file này vào Git.

## Tiếp quản và phát hành

1. Đọc [PROGRESS.md](PROGRESS.md) và [công việc còn lại](REMAINING_TASKS.md). Kiểm tra git status -sb, git fetch origin, git log -5 --oneline --decorate và gh pr view 5 --json state,mergedAt,mergeCommit,headRefOid. Không suy ra PR đã merge chỉ vì nhánh có thể merge. Sau khi merge, chứng cứ theo SHA main cụ thể nằm trong app/build/outputs/handoff/PROGRESS.md và APK_MANIFEST.md bên cạnh tệp APK, cùng bản tổng kết ở [PR #5](https://github.com/ThanhThiennn/ScamShieldVN/pull/5). Không đưa khoá, build output hoặc bản chép dữ liệu QA vào Git.
2. [Quy trình kiểm thử thiết bị](PHYSICAL_DEVICE_TEST_GUIDE.md) có cách cài -r, xử lý RSA, xung đột chữ ký, camera, thông báo và TalkBack. [Hướng dẫn ký](docs/DEVICE_AND_INTEGRITY.md) dùng keystore của chủ ứng dụng, fingerprint của chứng thư, tính lại checksum sau ký. Bản unsigned không cài trực tiếp. Chưa bật R8 hoặc shrinkResources, chưa có bản ký để kiểm nghiệm ứng dụng thu gọn với SDK, serializer và Room. Không tự tạo tài khoản trả phí.
3. Demo 5 hoặc 10 phút theo [kịch bản](docs/DEMO_GUIDE.md). Chuẩn bị ảnh bill và QR tổng hợp, kiểm thử đường truyền. Có Internet và tài khoản trình diễn đã xác minh thì dùng Cloud cho liên kết gia đình. Chỉ tạo phiếu trên Demo với Emulator. Guest là dự phòng cho SMS, URL, QR, ảnh, luyện tập và Room khi mất mạng. Không dùng tài khoản QA đã thu hồi, không vào màn AI thử nghiệm. Khi báo cáo, nói rõ quyền camera và thông báo, giới hạn phân tích cú pháp, tác động của OCR nhận nhầm và thông báo chỉ trong phiên.
4. Nếu gặp lỗi nghiêm trọng sau merge, dừng phân phối, ghi hash APK và bước tái hiện đã lọc. Kiểm tra cha thứ nhất của merge là main cũ bằng git show --no-patch --pretty=raw SHA. Khi được chủ dự án cho phép, tạo nhánh khắc phục từ origin/main rồi git revert -m 1 SHA trên nhánh đó, chạy lại QA, gửi PR qua quy trình bảo vệ. Khi xung đột dừng hoặc git revert --abort. Không reset/force push, không tự động hạ schema, xóa ứng dụng hay thay Rules. Khi cần khôi phục thiết bị, ưu tiên phát hành bản sửa cùng chữ ký, versionCode phù hợp và migration có kiểm thử. Bản cũ có thể không đọc được dữ liệu mới. Sao lưu trước và xác nhận riêng mọi bước có nguy cơ mất dữ liệu.
5. Không lặp lại đăng ký App Check, cài bản Gemini QA, tạo database, đổi Firebase project, tái tạo dữ liệu thử hoặc deploy vì thấy hướng dẫn cũ. Không cần audit lại mọi module nếu git diff và bằng chứng còn nguyên. Các tài liệu docs/ mô tả nhiều giai đoạn. Nhật ký gốc và SHA bên cạnh APK quyết định bản nào đang bàn giao.
6. Viết báo cáo sau với [chỉ mục bằng chứng](REPORT_INPUT_INDEX.md). Cần nhóm bổ sung thông tin môn học, sinh viên, tài khoản trình diễn có quyền, ảnh trải nghiệm thiết bị thật và quy định nộp. Chưa có khóa phát hành trong kho. Lưu khóa và mật khẩu ngoài máy làm việc chung.

## Ghi chú JVM Release

Theo [thay đổi cấu hình AGP](https://developer.android.com/build/releases/agp-9-0-0-release-notes), bản mặc định chỉ tạo unit test cho build type được chọn để test. Muốn kiểm tra thêm Release với đúng bộ test, chạy riêng lệnh sau mà không thay gradle.properties.

```powershell
.\gradlew.bat -PfirebaseMode=cloud -PgeminiReady=false "-Pandroid.onlyEnableUnitTestForTheTestedBuildType=false" :app:testReleaseUnitTest --rerun
```

Xem kết quả chạy thực tế trong PROGRESS.md. Việc chạy JVM theo cấu hình release không thay thế kiểm thử APK ký trên thiết bị.
