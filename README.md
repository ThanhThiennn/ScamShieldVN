# ScamShield VN - NHÓM 11 NT118.R11

## 0.8 · Bản kiểm thử nội bộ · versionCode 7

Bắt đầu bằng [hướng dẫn cấu hình và nghiệm thu](MANUAL_SETUP_CHECKLIST.md). [Báo cáo thử](docs/TEST_REPORT.md), [dữ liệu](docs/DATABASE_TEST_REPORT.md), [bảo mật](docs/SECURITY_TEST_REPORT.md) và [đóng gói](APK_MANIFEST.md) ghi phạm vi từng môi trường. Bản cài và ảnh AVD nằm trong HANDOFF_0_8 ở máy bàn giao. Cloud Release chưa ký. Tài liệu có nhãn 0.7 trở về trước chỉ dùng đối chiếu lịch sử.

## 0.7 · Bản kiểm thử nội bộ

Kế thừa af65c96, mã phiên bản 6. Đọc [kết quả](docs/TEST_REPORT.md), [thiết lập xã hội](docs/SOCIAL_AUTH_SETUP.md), [thiết kế xác thực](docs/AUTHENTICATION_DESIGN.md) và [backend kiểm tra URL](docs/SAFE_BROWSING.md). Cloud có mã Google và Meta nhưng chưa có cấu hình đăng nhập thật. Không triển khai Rules hoặc Functions. Không dùng bản Release chưa ký để cài đặt. Các mốc 0.6 trở về trước ở dưới là lịch sử.

> **Cập nhật 0.6 · 24/12/2026**. Đọc [nghiệm thu](docs/TEST_REPORT.md), [kiểm thử dữ liệu](docs/DATABASE_TEST_REPORT.md), [bảo mật](docs/SECURITY_TEST_REPORT.md), [thiết kế Room và Firestore](docs/DATABASE_DESIGN.md), [backend](docs/BACKEND_ARCHITECTURE.md), [từ điển](docs/DATA_DICTIONARY.md), [cache AI](docs/AI_CACHE_DESIGN.md) và [điều kiện Gemini](docs/GEMINI_QA.md). Nhánh feature/verified-services-20261224, mã ứng dụng c2b0586, kiểm thử 74d657d và 4efef5c. Gói FEATURE_HANDOFF dùng riêng. Chưa nghiệm thu Gemini thật. Không hạ cấp cơ sở dữ liệu v3, không triển khai dịch vụ hoặc ghi thử trên production. Nội dung về 0.5 dưới đây là lịch sử.

**Bản nộp 24/12/2026** · [Hướng dẫn tiếp tục](HANDOVER.md) · [Nghiệm thu](PROGRESS.md) · [APK và SHA-256](APK_MANIFEST.md) · [Điện thoại thật](PHYSICAL_DEVICE_TEST_GUIDE.md) · [Đối chiếu đề xuất](REPORT_INPUT_INDEX.md). Ưu tiên các tài liệu này trước các mốc lịch sử dưới đây.

**Bản tích hợp 0.5 · Nhóm 11** — [Đối chiếu yêu cầu và mã nguồn](docs/FULL_PROJECT_AUDIT.md) · [Demo 5 và 10 phút](docs/DEMO_GUIDE.md) · [Kết quả chạy](docs/TEST_REPORT.md).

Sơn phát triển phân tích, Share, QR, luyện tập và client Gemini. Thiên phụ trách OCR, lịch sử, cộng đồng, gia đình, Firebase và tích hợp. Nhánh `completion/final-20261224` kế thừa PR #5 và lịch sử cả hai nhánh. Mã ứng dụng tại `be3adfa`. Xem [kiểm tra luật](docs/SPRINT_RULES.md) và [câu hỏi phản biện](docs/DEFENSE_QA.md). Dùng [hướng dẫn thiết lập](docs/MANUAL_SETUP.md) cho phiên bản này.

Ứng dụng Android hỗ trợ kiểm tra tin nhắn, liên kết, mã QR và biên lai chuyển khoản. Bản Khách chạy trên thiết bị mà không cần đăng nhập Firebase.

[Firebase](docs/FIREBASE_SETUP.md) · [Demo 5 phút](docs/DEMO_GUIDE.md) · [Review bảo mật](docs/SECURITY_REVIEW.md) · [Tích hợp và PR](docs/INTEGRATION_GUIDE.md). [Kế hoạch kỹ thuật](docs/IMPLEMENTATION_PLAN.md) · [Tiến độ](docs/PROGRESS.md) · [Thiết lập và demo](docs/MANUAL_SETUP.md) · [Kiểm thử](docs/TEST_REPORT.md).

- Chế độ khách dùng phân tích, QR, lịch sử Room và đối chiếu biên lai cục bộ. Ảnh, tên, thời gian và mã giao dịch không gửi lên Firestore. Lịch sử khách trên cùng bản cài dùng chung, gồm hai số tiền nếu có.
- Sau khi xác minh email, người dùng có thể tra cứu và báo cáo qua Firestore, liên kết gia đình và nhận cảnh báo chung trong ứng dụng. Xem hướng dẫn chạy Local Emulator Suite trước khi thử. Code FCM được chuẩn bị riêng, mặc định tắt và chưa kiểm thử gửi nhận thật.
- Bản mặc định là Khách (vn.scamshield.guest). Dùng `-PfirebaseMode=demo` với Local Emulator Suite hoặc `-PfirebaseMode=cloud` cho vn.scamshield khi có JSON đúng dự án. Cloud dùng Auth và Firestore với Rules đã phát hành, có thể tắt riêng Firestore bằng -PfirestoreReady=false. Cờ FCM bị khóa trong bản Spark.

## Giải thích kết quả

Bốn bản dùng luật và giải thích ngoại tuyến. Gemini đã dừng ở mức thử nghiệm. Giữ mã và unit test, không gọi dịch vụ hoặc sử dụng APK QA cũ. Cảnh báo trong app và thông báo cục bộ không phụ thuộc AI.

## Nghiệm thu cuối PR #5

Đã build bốn APK từ mã ứng dụng fcaba0a. 86/86 JVM từng cấu hình Guest, Demo và Cloud Debug cùng 86/86 Cloud Release. AVD API 36 có Guest offline 19/19, Demo 25/25 và 1/1 từ chối thông báo. CloudPairTest và CloudLogoutTest mỗi bộ 1/1. Emulator có Rules 18/18, backend mock 3/3. Lint 0 lỗi, còn 17 cảnh báo phiên bản mỗi Debug và 3 Release. [Báo cáo](docs/TEST_REPORT.md) ghi riêng sự cố ANR và hết thời gian chờ khi chạy AVD. Chưa kiểm thử vật lý hoặc ký Release.

## Mốc trước đợt bàn giao · Tình trạng nghiệm thu 0.5 ngày 23/12/2026

Cloud QA trên AVD đã qua luồng Auth, Firestore và cảnh báo người thân bằng hai tài khoản tổng hợp, gồm kiểm tra phiên sau khi mở lại. Chỉ thử ghi báo cáo cộng đồng trên Emulator. Gemini thật không có phản hồi dùng được trong 3 lần đo mới, có dấu hiệu hạn chế gói. Giữ giải thích cục bộ cho cả bốn APK bàn giao.

Đã build Guest, Demo, Cloud Debug và Cloud Release chưa ký từ d296083. 82/82 JVM mỗi chế độ, Guest ngoại tuyến 19/19, Demo 25/25, từ chối thông báo 1/1, Rules 18/18 và backend mô phỏng gửi 3/3. Lint 0 lỗi, 17 cảnh báo Debug và 3 cảnh báo Release. [Kiểm tra điện thoại thật](docs/DEVICE_AND_INTEGRITY.md) còn chờ thiết bị. Xem [bảng checksum](docs/RELEASE_GUIDE.md).

Sau khi phân tích tin nhắn hoặc URL, có thể chủ động tra cứu tối đa ba khóa băm. Tín hiệu mạnh nhất cộng 10 điểm từ một phiếu hoặc 20 từ ba phiếu, một lần mỗi kết quả. Điểm được cập nhật cùng mục lịch sử. Báo cáo chưa xác minh, không phải kết luận. Không có Google Safe Browsing, gỡ link rút gọn hay mô hình LiteRT phân loại. Thử nghiệm [mô hình SMS tiếng Việt](docs/SMS_EXPERIMENT.md) ở máy phát triển gộp spam và lừa đảo, chưa dùng để chấm điểm. Chín tình huống luyện phản xạ và giải thích cục bộ chạy ngoại tuyến.

## Bản bàn giao Spark

Rules đã phát hành riêng cho (default) ngày 22/12/2026. Kiểm thử Android với Firebase thật đã xác nhận đăng ký, đăng nhập, tra cứu, liên kết hai chiều, HIGH, đánh dấu đã đọc, hủy liên kết và đăng xuất với hai danh tính thử tạm thời. Trạng thái email xác minh do quản trị viên thiết lập cho tài khoản tổng hợp. Không thử gửi email thật. Gửi phiếu, phân trang nhiều phiếu và chống trùng báo cáo chạy trên Emulator để tránh ảnh hưởng số liệu công khai.

Ngân sách 0 đồng. Firestore (default) tại asia-southeast1 đã có, Rules cloud đã phát hành với quyền theo từng hồ sơ. Dùng APK Demo cùng Auth và Firestore Emulator cho báo cáo, thống kê, lịch sử phiếu riêng và liên kết có đồng thuận. APK Khách dùng được ngoại tuyến. Không thử báo cáo trên dữ liệu thật.

Hộp thư trong ứng dụng nhận sự kiện HIGH qua Firestore. Có thể bật thông báo Android cục bộ ở Quản lý người thân khi app đang mở. Khi đã đóng app, xem hộp thư ở lần mở tiếp theo. Source backend FCM chỉ dùng minh họa và kiểm thử cục bộ. Không có push nền đã triển khai.

[Kiến trúc](docs/ARCHITECTURE.md) · [Spark và hạn mức](docs/FREE_TIER_LIMITATIONS.md) · [Diff Rules đã phát hành](docs/FIRESTORE_RULES_DIFF.md) · [APK và ký bản phát hành](docs/RELEASE_GUIDE.md).

## Tài liệu thực hành ban đầu và các mốc phát triển trước tích hợp

Các hướng dẫn tạo project dưới đây chỉ dùng để học. Trạng thái cuối nằm trong bảng kiểm toán và báo cáo kiểm thử ở đầu trang.

## 1. Mở project đã chuẩn bị

1. Mở Android Studio. Chọn **Open** ở màn hình chào hoặc **File → Open**.
2. Mở thư mục gốc chứa `settings.gradle.kts`, không chọn riêng `app`. Nếu IDE hỏi về độ tin cậy của dự án, xem lại mã và chọn Trust khi bạn đồng ý.
3. Chờ Gradle Sync. Nếu cần, chọn **File → Sync Project with Gradle Files**. Khi lỗi JDK, vào **Settings → Build, Execution, Deployment → Build Tools → Gradle** và chọn JDK đi kèm Android Studio (jbr).
4. Mở **Tools → Device Manager**, bấm ▶ bên cạnh Small_Phone. Nếu máy ảo chưa khởi động được, kiểm tra System Image đã cài hoặc tạo máy mới có API 26 trở lên.
5. Chọn cấu hình **app**, thiết bị **Small_Phone**, rồi nhấn Shift + F10. Màn đầu tiên phải là Trang chủ ở chế độ khách.
6. Chuyển cửa sổ Project bên trái sang chế độ **Project** để đường dẫn khớp với tài liệu này. Trong chế độ Android, mã nằm ở **app → kotlin+java → vn.scamshield**.

## 2. Tự tạo lại để học (tùy chọn)

Dùng thư mục khác, ví dụ `D:\Mobile\ScamShieldPractice`. Giữ nguyên dự án mẫu để so sánh.

1. Chọn **New Project → Phone and Tablet → Empty Activity** (Compose). Đặt tên ScamShieldVN, package vn.scamshield, Kotlin, Minimum SDK API 26, Kotlin DSL. Nhấn Finish. Chạy thử màn hình mặc định.
2. Để dùng cùng bộ phiên bản, đối chiếu lần lượt `gradle/wrapper/gradle-wrapper.properties`, `settings.gradle.kts`, `gradle/libs.versions.toml`, `build.gradle.kts`, `gradle.properties` và `app/build.gradle.kts`. Nếu sao chép cấu hình mẫu, dùng đồng bộ cả bộ. Giữ local.properties của mỗi máy.
3. Trong app/build.gradle.kts kiểm tra compose = true. Dùng cùng phiên bản Kotlin và plugin Compose Compiler. AGP 9 đã tích hợp Kotlin. Thư viện navigation-compose phụ trách NavHost, material3 cung cấp Scaffold, viewmodel-compose giữ trạng thái. Sync sau khi thay đổi.
4. Trong `app/src/main/java/vn/scamshield`, nhấp phải package gốc → **New → Package**, tạo core.theme, core.components, core.navigation, domain, feature, feature.home, feature.scan. Tạo file bằng **New → Kotlin Class/File → File**. Mỗi file phải có đúng dòng package ở đầu.
5. Đối chiếu AndroidManifest.xml, res/values/themes.xml và res/values-night/themes.xml với dự án mẫu. Activity chỉ có một launcher và sử dụng AppTheme không có ActionBar. Thay nội dung MainActivity do template sinh ra, tránh tạo hai lớp MainActivity cùng package.
6. Làm theo mục 3 để thêm từng phần. Nếu template tạo sẵn ui.theme, có thể giữ các tệp đó nhưng dùng đúng import vn.scamshield.core.theme.ScamShieldTheme.

## 3. Triển khai từng lớp

Tất cả đường dẫn Kotlin bên dưới tính từ `app/src/main/java/vn/scamshield/`.

### A. Theme trước

Mở core/theme/Theme.kt. Light và Dark khai báo bảng màu, ScamShieldTheme lấy chế độ hệ thống qua isSystemInDarkTheme(). MaterialTheme phân phối màu, kiểu chữ và góc bo xuống các composable con. Thử đổi Teal và quan sát nút chính trong chế độ sáng.

Để thử riêng theme trong MainActivity, đặt đoạn sau vào onCreate sau super.onCreate và enableEdgeToEdge. Dùng Alt + Enter để nhập các thành phần Material 3.

```kotlin
setContent {
    ScamShieldTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            Text("ScamShield VN", style = MaterialTheme.typography.headlineSmall)
        }
    }
}
```

### B. Các thành phần dùng chung và Home

1. Thêm core/navigation/Screen.kt trước. Mỗi giá trị enum có tên route ổn định trong mã và nhãn tiếng Việt riêng. Chỉ 4 mục trong tabs có thanh điều hướng dưới.
2. Thêm core/components/Components.kt. ShieldCard dùng lại cho thẻ quét và lịch sử. PrimaryButton đặt chiều cao tối thiểu 48dp. Page cho phép cuộn trên máy nhỏ.
3. Thêm domain/Contracts.kt, domain/RuleEngine.kt và feature/home/HomeScreen.kt. Mở HomeScreen.kt → **Split** hoặc **Design** → Build & Refresh để xem HomePreview.
4. Để thử riêng Home, thay Surface ở đoạn trên bằng `HomeScreen(null, {}, {})`. Hai callback trống nên các nút chưa chuyển trang.

### C. Trạng thái và điều hướng

1. Thêm feature/ScanViewModel.kt và feature/scan/ScanScreens.kt. ViewModel giữ bản nháp, kết quả được chọn và danh sách quan sát từ Room trong bộ nhớ. Room lưu bản tóm tắt kết quả trên máy, còn bản nháp mất khi tiến trình bị hủy.
2. Thêm ScamShieldApp.kt và dùng MainActivity.kt của mẫu. Cây giao diện cuối cùng là MainActivity → ScamShieldTheme → ScamShieldApp → Scaffold → NavHost.
3. Đọc luồng khi chạm thẻ Tin nhắn. HomeScreen gọi go(Screen.Message), NavHost chọn composable tương ứng và hiển thị InputScreen. Khi phân tích thành công, ViewModel giữ kết quả và ứng dụng gọi go(Screen.Result).
4. Nhấn Back ở Kết quả sẽ quay lại màn nhập. launchSingleTop tránh thêm trùng trang trên cùng. Khi chọn tab khác, popUpTo giữ Trang chủ làm gốc. Chuyển tab không giữ nhiều ngăn xếp riêng.
5. Muốn thêm màn hình, thêm giá trị vào Screen, đăng ký composable trong NavHost và gọi go từ nút tương ứng. Chỉ thêm vào tabs nếu cần một tab chính mới.

## 4. Kiểm tra các chức năng cơ bản

| Thao tác | Kết quả mong đợi |
|---|---|
| Mở app, bấm lần lượt 4 tab | Đúng tiêu đề, tab được chọn, không chồng màn hình |
| Trang chủ → Tin nhắn → Dùng mẫu → Phân tích | 80/100, Nguy hiểm, 3 tín hiệu |
| Back rồi xoay màn hình | Bản nháp còn nguyên khi Activity được tạo lại |
| Xóa → Phân tích | Báo lỗi, không thêm lịch sử |
| URL → Dùng mẫu → Phân tích | Hiện host trước khi bấm, kết quả 30/100, không mở trình duyệt |
| Về trang chủ → Xem tất cả → chọn một dòng | Hiện đúng kết quả đã chọn đã lưu |
| QR → Cấp quyền → quét URL → Kiểm tra URL | Xem trước nội dung, chuyển sang phân tích, không tự mở |
| Tài khoản → Đăng nhập → Quên mật khẩu | Hiển thị khung đặt lại mật khẩu |
| Bật Dark theme và tăng cỡ chữ trong Settings của máy ảo | Kiểm tra độ tương phản, khả năng cuộn và chữ có bị cắt |

Chạy kiểm thử Kotlin và tạo APK trong Terminal PowerShell ở thư mục dự án khi JDK đã được thiết lập.

```powershell
.\gradlew.bat :app:testDebugUnitTest :app:assembleDebug
```

Bản demo và bản khách tạo APK cùng đường dẫn khi build lần lượt. APK nằm tại app/build/outputs/apk/debug/app-debug.apk. Unit test thuộc app/src/test/java/vn/scamshield/domain. Các bài này kiểm tra luật Kotlin, chưa kiểm tra thao tác UI.

## Kết nối Firebase Authentication

1. Truy cập [Firebase Console](https://console.firebase.google.com/), chỉ chọn dự án có ID đã được nhóm xác nhận. Dự án đã xác nhận là scamshieldvn-mmb. Dùng ứng dụng Android đã đăng ký, xem [hướng dẫn](docs/FIREBASE_SETUP.md).
2. Đăng ký chính xác package `vn.scamshield`. Tải google-services.json và đặt vào `app/google-services.json`. Không dùng tệp khóa service account. Git đã bỏ qua cấu hình này.
3. Vào Build → Authentication → Get started → Sign-in method → Email/Password. Bật Email/Password, lưu lại.
4. Chỉ bản cloud đọc JSON. Kiểm tra chế độ build theo [hướng dẫn Firebase](docs/FIREBASE_SETUP.md). Bản khách không cần cấu hình.
5. Dùng email thử nghiệm do bạn quản lý. Trên tài khoản thử được duyệt, đăng ký → mở thư → bấm liên kết → quay lại ứng dụng → Kiểm tra xác minh. Kiểm tra đăng xuất, đăng nhập lại và quên mật khẩu. Kiểm tra UID trong Authentication → Users. Không chia sẻ mật khẩu, OTP hay liên kết xác minh.
6. Khi chưa có Firebase, vẫn có thể build và chạy kiểm thử cục bộ. Để tạo lại project, đối chiếu cả AndroidManifest.xml, app/build.gradle.kts và các package data/local, feature/history, feature/auth, feature/qr với mã nguồn hiện tại.

## Tiếng Việt và URL

Khi UniKey trên Windows không chuyển đúng ký tự sang máy ảo, thử bật Gboard tiếng Việt trên Android hoặc gõ vào Notepad, sao chép rồi nhấn Dán. Nút Dán thay thế toàn bộ ô nhập. Ứng dụng giữ trạng thái soạn thảo và chuẩn hóa NFC trên bản sao khi phân tích.

Nhập www.shoppe.vn để thử cảnh báo 45 điểm. URL thiếu giao thức được giả định là HTTPS. Với danh sách mẫu Shopee, Lazada và Vietcombank, luật LOOKALIKE tìm nhãn khác một ký tự hoặc tên miền đánh lạc hướng, có thể báo nhầm. Luật MISLEADING_USER cộng 45 khi thương hiệu xuất hiện trong phần định danh trước @, SHORT_LINK cộng 15 khi dùng dịch vụ rút gọn mẫu, APK cộng 35 khi đường dẫn kết thúc bằng .apk. Mỗi luật chỉ cộng một lần. Ứng dụng không truy cập URL, không xác minh chủ sở hữu hoặc danh tiếng trực tuyến.

## Giới hạn

CameraX và ML Kit đọc QR trên thiết bị. Nên thử trên điện thoại có camera thật. Lịch sử được lưu cục bộ bằng Room, tách theo khách và UID Firebase. Bill OCR dùng ML Kit để đọc ảnh trên thiết bị và lưu kết quả đối chiếu vào Room. Tra cứu, báo cáo và liên kết gia đình cần Firebase Auth và Firestore với Rules phù hợp. Điểm thấp không đảm bảo an toàn.

## Kiểm thử lịch sử Room

Cập nhật bằng Run trên cùng thiết bị. Không gỡ ứng dụng hoặc xóa dữ liệu khi kiểm tra khả năng lưu. Các lượt của phiên bản chỉ lưu RAM không chuyển sang Room. Dùng dữ liệu giả và tài khoản thử. Lịch sử khách được dùng chung bởi mọi người ở chế độ khách trên cùng bản cài đặt.

| ID | Thao tác | Kết quả mong đợi |
|---|---|---|
| H01 | Đăng xuất, mở Tin nhắn → Dùng mẫu → Phân tích | 80/100, Nguy hiểm. Gần đây hiển thị lượt mới |
| H02 | Kiểm tra www.shoppe.vn, sau đó https://example.org | 45/100 Đáng ngờ, 0/100 Thấp. Mới nhất ở đầu |
| H03 | Bấm Phân tích khi ô trống | Có lỗi, số bản ghi giữ nguyên |
| H04 | Mở Lịch sử, chọn URL và Đáng ngờ | Chỉ hiện URL 45 điểm trong ba mẫu trên. Mở chi tiết rồi Back, bộ lọc vẫn còn |
| H05 | Chọn Tin nhắn và Đáng ngờ, sau đó Đặt lại bộ lọc | Khi chỉ có ba mẫu thì thấy trạng thái không khớp, sau khi đặt lại thấy cả ba |
| H06 | Bật máy bay, buộc dừng app trong Cài đặt Android, mở lại và xem chi tiết | Vẫn có thời gian, điểm, mức, tín hiệu và lời khuyên. Quét mới vẫn lưu được |
| H07 | Chạm thùng rác → Hủy, sau đó thử lại → Xóa | Hủy giữ nguyên, xác nhận chỉ xóa đúng một dòng. Gần đây cập nhật |
| H08 | Bật lại mạng, đăng nhập A, quét mẫu, đăng xuất, đăng nhập B | Khách, A, B có danh sách riêng. Quay về A vẫn thấy lịch sử A |
| H09 | Trên hồ sơ thử, chọn bộ lọc rồi Xóa tất cả → Hủy. Thử lại và xác nhận nếu chấp nhận mất dữ liệu thử | Hộp thoại nêu số lượt của toàn hồ sơ, gồm cả dòng ngoài bộ lọc. Hủy không xóa. Sau xác nhận, hồ sơ khác giữ nguyên |
| H10 | Quét QR chứa URL hoặc văn bản rồi phân tích mà không sửa nội dung | Bộ lọc QR hiển thị đúng nguồn. Khi sửa nội dung, lượt mới được tính là nhập tay |
| H11 | Mở App Inspection → Database Inspector → scan-history.db → scans | Không có nội dung gốc, OTP, URL hay ảnh. Không đưa UID thật vào ảnh báo cáo |

Có thể chạy RoomHistoryTest trong app/src/androidTest trên máy ảo. Bộ test tạo cơ sở dữ liệu riêng với tên ngẫu nhiên, không xóa dữ liệu thật của app. Phiên bản schema ban đầu được lưu ở app/schemas. Khi đổi schema cần tăng version và viết migration.

## Kiểm thử QR và bill trên điện thoại Android

Chỉ kiểm tra cập nhật trên hồ sơ thử cùng applicationId và khóa ký. Không cài đè bản thật để demo. Bản Khách mới tách package, không chuyển dữ liệu giữa các package. Kiểm thử migration 1 lên 2 bằng RoomHistoryTest. Hồ sơ khách và từng UID Firebase giữ lịch sử riêng trên mỗi thiết bị.

| Ca | Thao tác | Kết quả mong đợi |
|---|---|---|
| QR URL | Mở ảnh qr-url.png trong test-fixtures trên máy tính. Trên điện thoại vào Quét QR, cấp quyền, hướng camera vào ảnh, chọn Kiểm tra URL rồi Phân tích | Xem trước https://example.org, không tự mở trình duyệt. Bộ lọc QR có lượt QR · URL |
| QR tin nhắn | Quét ảnh qr-tin-nhan.png, chọn Kiểm tra tin nhắn rồi Phân tích | Nội dung “Gửi mã OTP ngay” giữ đủ dấu, kết quả 60/100, có lượt QR · Tin nhắn |
| Bill khớp | Sao chép bill-mau-100000.png trong test-fixtures vào thư viện. Mở Đối chiếu bill, nhập dự kiến 100000, chọn ảnh, chọn gợi ý 100.000 ₫ rồi bấm Xác nhận và đối chiếu | Khớp số tiền |
| Bill lệch | Dùng lại ảnh trên và nhập dự kiến 90000 | Sai lệch số tiền, chênh lệch 10.000 ₫ |
| Bill thiếu dữ liệu | Chọn ảnh không có số tiền, nhập dự kiến 100000, để trống số trên ảnh rồi chọn Lưu là không đủ dữ liệu | Không đủ dữ liệu, lịch sử không có điểm rủi ro |
| Lịch sử | Lọc Bill, mở chi tiết. Buộc dừng app rồi mở lại và kiểm tra thêm lần nữa | Trạng thái và số tiền vẫn còn. Dữ liệu quét cũ giữ nguyên |

Nếu OCR đọc sai hoặc không gợi ý số tiền, hãy đối chiếu với ảnh và tự nhập vào ô Số tiền trên ảnh. OCR chỉ đọc ảnh người dùng chọn và Room lưu hai số tiền cùng bản tóm tắt kết quả. Ứng dụng không lưu ảnh hoặc văn bản OCR vào Room. Kết quả bill chỉ phản ánh số tiền trên ảnh. Hãy kiểm tra giao dịch trong ứng dụng ngân hàng.

## Kiểm thử bản 0.4

| Hạng mục | Thao tác | Kết quả mong đợi |
|---|---|---|
| Rule Engine | Nhập “Gui ma OTP gap. Dong phi de nhan thuong.” | Có dấu hiệu xin OTP, thúc giục và yêu cầu trả phí trước. Tổng 95/100 |
| Rule Engine | Nhập “Đừng gửi OTP ngay!” | 0/100 |
| QR | Mở hai ảnh QR trong test-fixtures trên máy tính. Quét từ điện thoại và cấp quyền camera | Xem trước URL hoặc tin nhắn còn đủ dấu. Sau khi xác nhận và phân tích, kết quả xuất hiện dưới bộ lọc QR |
| QR từ chối quyền | Tắt quyền camera của app trong Cài đặt Android rồi vào Quét QR | Hiện hướng dẫn cấp quyền, có thể quay lại |
| Chia sẻ URL | Trong Chrome, mở example.org → Chia sẻ → ScamShield VN | Mở ô Kiểm tra URL đã điền. Có thể sửa trước khi bấm Phân tích |
| Chia sẻ văn bản | Bôi đen tin nhắn mẫu rồi chọn Chia sẻ → ScamShield VN | Mở ô Tin nhắn và giữ dấu. Không tự tạo bản ghi trước khi nhấn Phân tích |
| Luyện phản xạ | Vào Trang chủ → Luyện phản xạ, trả lời 9 câu | Có phản hồi sau mỗi câu, tổng số câu đúng và nút Luyện lại |
| Gemini | Với bản Cloud thử nghiệm đã cấu hình, phân tích tin nhắn rồi nhấn Giải thích bằng Gemini | Sau khi cấu hình AI Logic và App Check, hiện lời giải thích tiếng Việt. Khi mất mạng, phần giải thích trên thiết bị vẫn có sẵn |

### Bật Gemini trong Firebase

Gemini tắt trên toàn bộ APK bàn giao. Không bật lại khi chạy thử. Demo dùng Auth và Firestore Emulator cục bộ.

Trên thiết bị QA đã đăng ký, chạy bản có cờ Gemini, dùng mẫu tin nhắn và nhấn Giải thích bằng Gemini. Thiết bị khác cần đăng ký riêng. Release dùng Play Integrity và chưa qua nghiệm thu.

Kết quả tin nhắn và URL luôn có mục **Giải thích trên thiết bị**. Bản Khách và Demo dùng mục này ngoại tuyến. Bản Cloud có cờ thử nghiệm chỉ gọi Gemini Developer API khi người dùng nhấn **Giải thích bằng Gemini**. Yêu cầu chỉ chứa loại kiểm tra, điểm, mức rủi ro và mã dấu hiệu từ danh sách cố định. App báo riêng mất mạng, chạm hạn mức và hết thời gian chờ, giữ giải thích trên thiết bị và điểm Rule Engine.

Kiểm thử quota bằng ngoại lệ giả lập trong `GeminiRequestTest`. Khi muốn thử Gemini thật, chỉ dùng dự án còn ở gói Spark và mô hình hỗ trợ hạn mức miễn phí. Nếu Console yêu cầu bật thanh toán hoặc hết hạn mức, dùng giải thích trên thiết bị.

## Kiểm thử bản 0.5

Xem [bộ dữ liệu và kết quả Rule Engine](docs/RULE_ENGINE_EVALUATION.md) và [checklist QR, chia sẻ ảnh và tra cứu URL](docs/P0_CHECKLIST.md).
