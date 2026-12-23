# Thiết lập thủ công

[Điện thoại, ADB, ký APK và Play Integrity](DEVICE_AND_INTEGRITY.md). Không có thiết bị vật lý kết nối ở đầu phiên này.

## Kiểm tra lại phiên sau Cloud E2E

Chỉ dùng bộ Cloud QA trên AVD của nhóm. CloudPairTest yêu cầu bộ điều phối xác minh tài khoản và dọn riêng dữ liệu tổng hợp. Không chạy trực tiếp với địa chỉ thật hay tự thêm tham số pairRun. Sau khi bộ điều phối hoàn tất, chạy lệnh sau trong tiến trình mới. Đây là phép kiểm tra chỉ đọc, không tạo tài khoản.

```powershell
adb -s SERIAL shell am instrument -w -e class vn.scamshield.CloudLogoutTest -e verifyPairLogout true vn.scamshield.test/androidx.test.runner.AndroidJUnitRunner
```

Cần thấy OK (1 test). Nếu còn phiên, dừng kiểm thử ghi. Kiểm tra mục Tài khoản trên máy thử. Chỉ đăng xuất tài khoản QA đã xác nhận thuộc đợt thử. Không xóa dữ liệu, không gỡ ứng dụng và không thu thập địa chỉ hoặc mã đăng nhập.

## Gemini Cloud Debug · đã đăng ký AVD QA

**Tạm dừng gọi Gemini thật.** Phép đo gần nhất đã qua App Check và nhận lỗi có cả từ khóa unavailable và billing. Không đăng ký lại token hoặc thử thêm model để vượt hạn chế. Xem [chẩn đoán](TEST_REPORT.md).

1. Nếu cần tiếp tục thử AI, vào [Google AI Studio](https://aistudio.google.com/) bằng tài khoản đang có quyền. Mở Dashboard → Projects, đối chiếu đúng ID scamshieldvn-mmb. Không tạo project mới, không tạo key, không chọn Upgrade, Set up billing hoặc trả trước.
2. Nếu thấy Restricted, Free tier unavailable, yêu cầu thanh toán hoặc không thấy project, giữ AI tắt. Nếu thấy Verification needed, chỉ xác minh tài khoản qua giao diện chính thức khi chủ tài khoản đồng ý và không yêu cầu thanh toán. Thiếu quyền thì nhờ Owner kiểm tra. Không gửi thông tin xác thực trong chat.
3. Nếu hiện Free tier hợp lệ, kiểm tra Dashboard → Usage / Rate limits, chọn đúng model và xác nhận còn quota. Đối chiếu Firebase Console → Project settings → Usage and billing, Spark, App Check → APIs → Firebase AI Logic vẫn Enforced. Không kết luận đủ điều kiện chỉ từ bảng quota.
4. Chỉ khi đủ điều kiện, sau khi cài bộ QA dưới đây, chạy một lần với `adb -s SERIAL shell am instrument -w -e probe minimal -e class vn.scamshield.CloudGeminiProbeTest vn.scamshield.test/androidx.test.runner.AndroidJUnitRunner`. Xem tag ShieldQaProbe cho nhóm lỗi và thời lượng. Nếu OK, đợi ít nhất 15 giây rồi thay minimal bằng structured. Dừng khi có lỗi về quyền, hạn mức hoặc gói. Không trình chiếu Logcat.

### Cách mở và quản lý thiết bị thử

Ngày 23/12/2026 đã xác minh Spark, AI Logic và Gemini Developer API đang bật. App Check cho AI Logic phải luôn ở trạng thái **Enforced**. Máy thử **ScamShield AppCheck API 36** dùng package vn.scamshield. Chỉ bản Cloud Debug thử riêng có cờ `-PgeminiReady=true`. Dùng đúng APK ở `app/build/outputs/appcheck-qa/ScamShieldVN-cloud-gemini-debug.apk`. APK Cloud Debug thông thường có cùng package nhưng tắt Gemini. Không cài bản này đè lên bản QA khi cần trình diễn AI.

1. Trong Android Studio → Device Manager, mở **ScamShield AppCheck API 36** nếu thiết bị chưa chạy. Nếu đã chạy không cửa sổ, chọn đúng thiết bị trong Logcat hoặc dùng Device Mirroring khi khả dụng. Phiên chạy ẩn đã đóng sau QA. Bản QA đã cài sẵn. Không cần chạy lại Gradle để xem ứng dụng trên máy này.
2. Firebase Console → **ScamShieldVN** (scamshieldvn-mmb) → **Security → App Check → Apps → vn.scamshield → ⋮ → Manage debug tokens**. Đã có đăng ký **ScamShield AVD API 36 QA 2026-12-23**. Không cần thêm lại trên cùng bản cài. Dùng cài đặt cập nhật `adb -s SERIAL install -r` cùng chữ ký. Gỡ app, xóa dữ liệu hoặc Wipe Data có thể làm đổi mã.
3. Chỉ khi có thiết bị mới, mở **View → Tool Windows → Logcat**, chọn đúng máy, lọc `package:vn.scamshield tag:DebugAppCheckProvider level:DEBUG` hoặc tìm theo `message:"debug secret"`. Tag đầy đủ ở SDK hiện tại là `com.google.firebase.appcheck.debug.internal.DebugAppCheckProvider`. Đóng hẳn rồi chạy lại APK QA nếu chưa thấy. Sao chép riêng UUID ở cuối thông báo vào **Add debug token** trên Console, đặt tên riêng rồi **Save**. Không chép cả dòng, không đưa vào tài liệu, Git, ảnh màn hình hoặc chat. Xóa clipboard và lịch sử clipboard sau khi dùng. Console không cho đọc lại giá trị bí mật.
4. Mở **Tin nhắn → Dùng mẫu → Phân tích**. Xác nhận 80/100, đọc thông báo về dữ liệu rồi nhấn **Giải thích bằng Gemini** một lần. Xem bốn mục, trở lại đầu trang để xác nhận điểm giữ nguyên. Khi thấy “Dịch vụ Gemini chưa thể trả lời”, dùng phần giải thích tại máy. Đây là lỗi phía dịch vụ, không cần cấp lại mã debug vì thông báo này. Mất mạng hoặc hết quota cũng dùng giải thích tại máy. Không dùng tài khoản hoặc nội dung riêng tư để thử.
5. Khi kết thúc QA vào **Manage debug tokens** và thu hồi đúng đăng ký không còn sử dụng. Không tắt enforcement. Không đưa Debug Provider vào Release. Release cần kiểm chứng [Play Integrity](https://firebase.google.com/docs/app-check/android/play-integrity-provider) với đúng chứng chỉ và phương thức phân phối trước khi bật AI.

### Chạy lại trên máy phát triển

Kiểm tra Project settings, gói Spark, billing=false, quota và trạng thái Enforced trước mỗi phiên có gọi dịch vụ. Không bật thanh toán, không dùng Vertex AI. Chạy trong thư mục gốc, thay SERIAL bằng thiết bị QA đã đăng ký và đã đăng xuất. Không chạy ca live trong CI mặc định.

```powershell
.\gradlew.bat -PfirebaseMode=cloud -PgeminiReady=true -PcloudQa=true :app:assembleDebug :app:assembleDebugAndroidTest
adb -s SERIAL install -r app/build/outputs/apk/debug/app-debug.apk
adb -s SERIAL install -r app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk
adb -s SERIAL shell am instrument -w -e liveGemini synthetic-once -e class vn.scamshield.CloudGeminiTest vn.scamshield.test/androidx.test.runner.AndroidJUnitRunner
```

[Hướng dẫn Debug Provider](https://firebase.google.com/docs/app-check/android/debug-provider) · [Thiết lập AI Logic](https://firebase.google.com/docs/ai-logic/get-started?api=dev) · [Điều kiện miễn phí](https://firebase.google.com/docs/ai-logic/pricing?api=dev).

## Nghiệm thu thiết bị

- [Checklist P0](P0_CHECKLIST.md) gồm quyền camera, hai QR, chia sẻ ảnh và đổi ảnh. Kiểm tra thêm Hủy ở hộp thoại mở đích. Không bấm mở URL không rõ nguồn.
- Bật chữ lớn, TalkBack, giao diện tối và xoay máy ở màn hình kết quả, OCR, câu hỏi đang trả lời. Thử từ chối quyền thông báo, đăng xuất rồi đăng nhập người thứ hai. Không được thấy ảnh, lịch sử riêng hoặc cảnh báo của người trước.
- Thử Guest khi tắt mạng, Demo với dữ liệu tổng hợp và hai máy cùng kết nối Emulator. Thiết bị USB dùng `adb reverse tcp:8080 tcp:8080` và `adb reverse tcp:9099 tcp:9099` cùng bản tự build `-PfirebaseMode=demo -PdemoHost=127.0.0.1`. APK Demo bàn giao dùng 10.0.2.2 trên AVD.
- Ghi lại model máy, API, checksum APK và kết quả từng bước. Dùng [kịch bản hiện hành](DEMO_GUIDE.md) và [ký APK](RELEASE_GUIDE.md).

## Tham khảo quy trình trước tích hợp

Đã xác nhận dự án scamshieldvn-mmb. Đã xác minh database (default) miễn phí ở asia-southeast1. Đã phát hành và xác minh Rules riêng cho database này. Functions và billing tắt. Xem [cấu hình mới](FIREBASE_SETUP.md) trước khi build. Không đưa cấu hình riêng hoặc liên kết xác minh vào Git.

## Chạy thử cục bộ trên Windows

Dùng PowerShell ở thư mục gốc, JDK 25, Android SDK 37, Firebase CLI, Node và npm. Nếu PATH của terminal chưa được cập nhật, mở lại terminal hoặc chạy lệnh đầu tiên.

```powershell
$env:Path += ";C:\Program Files\nodejs;$env:APPDATA\npm;$env:LOCALAPPDATA\Android\Sdk\platform-tools"
npm.cmd ci --prefix rules-tests --ignore-scripts
firebase.cmd emulators:exec --project demo-scamshield-vn --only firestore,auth "npm.cmd --prefix rules-tests test"
.\gradlew.bat -PuseFirebaseEmulators=true :app:assembleDebug :app:testDebugUnitTest :app:lintDebug :app:assembleDebugAndroidTest
```

Test Rules xóa dữ liệu Firestore **trong emulator demo tạm thời** ở đầu từng bộ test. Không chạy trên phiên có dữ liệu cần giữ. Script kiểm tra host localhost. Tài khoản trong test là giả lập.

Để dùng giao diện, chạy phiên mới trong terminal riêng và giữ cửa sổ này mở.

```powershell
firebase.cmd emulators:start --project demo-scamshield-vn --only firestore,auth
```

Cài APK bằng adb install -r trên máy ảo Android Studio. Bản demo có applicationId vn.scamshield.demo, kết nối 10.0.2.2 cổng 9099 và 8080. Chỉ bản debug bật thuộc tính trên mới nạp manifest cho phép HTTP tới địa chỉ đó. Chọn Tài khoản, đăng ký bằng email tổng hợp, mở liên kết xác minh do Auth Emulator in tại terminal, quay lại bấm Kiểm tra xác minh. Không chia sẻ liên kết này. Sau khi emulator khởi động lại, đăng xuất và đăng ký lại nếu dữ liệu test đã mất.

## Tích hợp thật

Thực hiện theo [FIREBASE_SETUP.md](FIREBASE_SETUP.md). Chỉ cài bản cloud trên thiết bị kiểm thử sau khi xác nhận phạm vi. Không đưa dữ liệu kiểm thử vào thống kê thật.

## Test tự động Android với dịch vụ local

Dừng phiên emulator thủ công trước. Mở AVD emulator-5554, kiểm tra adb devices. Build cả hai APK demo như phần trên rồi chạy ở thư mục gốc.

```powershell
firebase.cmd emulators:exec --only auth,firestore --project demo-scamshield-vn "powershell.exe -NoProfile -File rules-tests/android.ps1"
```

Script kiểm tra đúng package .demo trước khi cài. Bài test sử dụng đăng ký email tổng hợp, mã xác minh do Auth Emulator cấp, không cần API key thật. Không chia sẻ đầu ra chứa liên kết xác minh hoặc log Firebase. Kết thúc emulators:exec thì Auth và Firestore cục bộ cũng dừng.

## Điện thoại Android thật

1. Build bản khách bằng `.\gradlew.bat :app:assembleDebug :app:testDebugUnitTest :app:lintDebug` kể cả khi đã có JSON. Bật USB debugging trên điện thoại thử nghiệm và xác nhận kết nối với máy tính. Xem serial bằng adb devices. Thay SERIAL bằng đúng thiết bị trong lệnh sau.
2. `adb -s SERIAL install -r app/build/outputs/apk/debug/app-debug.apk`. Nếu chữ ký không khớp, không gỡ ứng dụng chứa dữ liệu cần giữ. Dùng máy thử khác hoặc đúng khóa debug.
3. Chép ảnh test-fixtures/bill-mau-100000.png vào thư mục Pictures trên điện thoại. Chọn Đối chiếu bill, nhập 100000, chọn ảnh, kiểm tra gợi ý và xác nhận. Lặp lại với 90000 để thấy chênh lệch 10.000 ₫. Thử ảnh tối, xoay máy, chọn lại ảnh, hủy picker và nhập tay. Chọn ảnh thiếu số tiền để lưu trạng thái không đủ dữ liệu.
4. Thử ngoại tuyến, bật cỡ chữ lớn và TalkBack. Kiểm tra lịch sử sau khi đóng/mở app, xóa một mục. Không dùng thông tin tài chính thật khi demo. Nếu dùng máy chung, lưu ý khách sau có thể xem số tiền trong lịch sử khách.
5. Bản .demo hiện trỏ tới gateway của Android Emulator, không trỏ tới máy tính từ điện thoại thật. Dùng máy ảo để thử tính năng mạng trước khi có dự án staging được đồng ý. Không mở cổng emulator ra Internet.

## Kịch bản demo 5 phút

- 0–1 phút. Chọn ảnh mẫu, xác nhận số tiền, cho thấy kết quả lệch và lời nhắc kiểm tra ngân hàng. Sửa thời gian sang ngày mai để thấy cảnh báo riêng, sau đó sửa về đúng thời gian.
- 1–2 phút. Tài khoản A đã xác minh tra cứu example.org/demo-test, chọn hình thức và gửi. Tra lại để thấy số đếm và thống kê. Thử gửi trùng, không đưa dữ liệu thật vào demo.
- 2–3 phút. A mời B bằng mã hiển thị ở Bảo vệ người thân → Quản lý người thân. So mã trên hai màn hình. B mở Quản lý người thân và đồng ý. Có thể dùng hai AVD cùng máy hoặc lần lượt đăng nhập hai tài khoản trong cùng bản cài, giữ emulator Firebase chạy liên tục.
- 3–4 phút. A vào Tin nhắn, chọn Dùng mẫu và Phân tích. B xem số chưa đọc ở Trang chủ, mở cảnh báo và đánh dấu đã đọc. Không có nội dung tin nhắn hoặc số tiền trong cảnh báo.
- 4–5 phút. B hủy liên kết. Chờ qua giới hạn 60 giây nếu vừa gửi rồi A phân tích lại. Không có cảnh báo mới. Phân biệt kết quả cục bộ, báo cáo do cộng đồng cung cấp và phạm vi kiểm thử emulator.

## Đề xuất bàn giao Git

Xem [danh sách file, nhóm commit và nội dung PR](INTEGRATION_GUIDE.md). Giữ nguyên DOCX chưa track. Không đưa log, file cấu hình thật, node_modules, APK hoặc dữ liệu cá nhân lên Git.

## APK đã build trong workspace

- app/build/outputs/handoff/ScamShieldVN-guest-debug.apk dùng trên điện thoại và máy ảo cho phần cục bộ.
- app/build/outputs/handoff/ScamShieldVN-demo-debug.apk dành cho máy ảo kết nối Auth và Firestore Emulator.
- app/build/outputs/handoff/ScamShieldVN-cloud-debug.apk dùng Auth và Firestore thật, push tắt. Không cài đè vn.scamshield trên máy đang dùng.
- app/build/outputs/handoff/ScamShieldVN-cloud-release-unsigned.apk chưa ký. Chỉ dùng để kiểm tra đóng gói.
- Các bản đã có nhãn riêng. Có thể mở chính xác bản demo bằng `adb -s emulator-5554 shell am start -n vn.scamshield.demo/vn.scamshield.MainActivity` hoặc bản khách bằng `adb -s emulator-5554 shell am start -n vn.scamshield.guest/vn.scamshield.MainActivity`.
- APK trong handoff là bản sao lúc bàn giao. Gradle clean có thể xóa chúng. Mỗi lần tự build, lấy file mới ở app/build/outputs/apk/debug/app-debug.apk, xem applicationId ở output-metadata.json cùng thư mục để phân biệt.

## Checklist thiết bị thật

- [ ] Xác nhận package, phiên bản Android, mạng, RAM, cài mới hay cập nhật và quyền truy cập của tài khoản thử. Không xóa dữ liệu hoặc cài đè vn.scamshield nếu chưa sao lưu và chưa được đồng ý.
- [ ] Bản Khách. Tắt Wi-Fi và dữ liệu di động, khởi động lại ứng dụng. Chọn ảnh cục bộ còn nguyên trên máy, đối chiếu đúng, sai và thiếu dữ liệu. Chọn ảnh mới liên tiếp, ảnh rất lớn, ảnh hỏng, ảnh không có chữ, hủy picker. Xoay máy ở lúc nhận dạng và ở lúc sửa. Chuyển nền rồi mở lại. Nhấn nhanh nút xác nhận, kiểm tra chỉ có một bản ghi.
- [ ] Bật TalkBack, giao diện tối, cỡ chữ 1,5–2 lần, xoay ngang. Kiểm tra nội dung cảnh báo, vùng bấm tối thiểu 48 dp, khả năng cuộn khi bàn phím mở và tương phản. Thử QR với hai ảnh test-fixtures, từ chối rồi cấp lại quyền camera. Thử mẫu SMS, URL và xóa lịch sử từng dòng.
- [ ] Sau khi có staging cách ly. Thử đăng nhập sai, xác minh, đặt lại mật khẩu, đăng xuất giữa lúc xử lý, chuyển A → B → khách, không còn dữ liệu tài khoản trước. Thử tra cứu và gửi với link, điện thoại và số tài khoản tổng hợp, gửi trùng, mất mạng, timeout, kết nối lại và lỗi quyền.
- [ ] Mời, từ chối, thu hồi, liên kết với hai người thân, thử lời mời ngược, quét HIGH, kiểm tra thời gian và đã đọc. Hủy liên kết ở hai phía rồi thử lại. Không chia sẻ nội dung scan hoặc ảnh.
- [ ] Trên hai AVD cùng kết nối emulator, B mở Quản lý người thân, bật thông báo cục bộ. Từ chối quyền rồi thử cấp lại. B giữ app đang mở, chờ hộp thư đồng bộ. A quét HIGH. Kiểm tra nội dung chung, tap vào Family, không có thông báo lặp khi xoay. Đăng xuất và đổi tài khoản. Khi app đã đóng, chỉ kiểm tra lại hộp thư lần mở sau. Backend FCM không triển khai.
- [ ] Ghi kết quả từng ca, không đánh dấu đạt trước khi thao tác. Xem [demo](DEMO_GUIDE.md) và [PR](INTEGRATION_GUIDE.md).

## Sau khi mở Firestore

1. Rules đã triển khai đúng (default). Không chạy deploy lại. Thông tin sao lưu và khôi phục trong [Firebase](FIREBASE_SETUP.md). Kiểm tra project và Spark trước mọi buổi thử.
2. Dùng AVD sạch hoặc máy thử riêng. Không cài đè vn.scamshield chứa dữ liệu cần giữ. Đối chiếu [SHA-256 và cách ký](RELEASE_GUIDE.md). Với thiết bị sạch, cài bằng `adb -s SERIAL install app/build/outputs/handoff/ScamShieldVN-cloud-debug.apk`. Dùng APK Cloud để thử với tài khoản do nhóm kiểm soát. Không nhập thông tin ngân hàng thật, không gửi báo cáo thử làm đổi thống kê. Dùng Demo để trình diễn trọn vẹn.
3. Kiểm tra đăng xuất và chuyển tài khoản, tắt quyền thông báo, mở lại khi đã hủy quan hệ, tắt mạng khi tra cứu rồi kết nối lại. Không cố làm cạn hạn mức. Kiểm tra TalkBack, camera và pin trên máy vật lý. Chưa kiểm tra ký release, xem [hướng dẫn](RELEASE_GUIDE.md).
4. Không chạy cloudQa như test thông thường. Kiểm thử này cần quy trình tạo, quản lý và dọn hai tài khoản test do người có IAM điều phối, quyền POST_NOTIFICATIONS và thiết bị tạm. Không dùng email cá nhân hoặc tài khoản sẵn có. Chạy suite mặc định với project demo-scamshield-vn theo lệnh ở trên.
