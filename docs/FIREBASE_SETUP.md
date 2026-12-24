# Firebase Spark • kiểm tra lại ngày 23/12/2026

> **Cập nhật 0.6 · 24/12/2026**. Đọc [nghiệm thu](TEST_REPORT.md), [kiểm thử dữ liệu](DATABASE_TEST_REPORT.md), [bảo mật](SECURITY_TEST_REPORT.md), [thiết kế Room và Firestore](DATABASE_DESIGN.md), [backend](BACKEND_ARCHITECTURE.md), [từ điển](DATA_DICTIONARY.md), [cache AI](AI_CACHE_DESIGN.md) và [điều kiện Gemini](GEMINI_QA.md). Nhánh feature/verified-services-20261224, mã ứng dụng c2b0586, kiểm thử 74d657d và 4efef5c. Gói FEATURE_HANDOFF dùng riêng. Chưa nghiệm thu Gemini thật. Không hạ cấp cơ sở dữ liệu v3, không triển khai dịch vụ hoặc ghi thử trên production. Nội dung về 0.5 dưới đây là lịch sử.

## Sau f409ef7

API bật và quota có giá trị không bảo đảm quyền dùng Gemini miễn phí. Chẩn đoán chỉ ra thông điệp có cả unavailable và billing. Tạm ngừng thử model, xem [điều kiện tiếp tục](MANUAL_SETUP.md) và [giới hạn](FREE_TIER_LIMITATIONS.md). Không tạo project, dùng API key Gemini trực tiếp, chuyển sang Vertex AI hoặc thêm thanh toán. Không deploy lại Rules.

## Đối chiếu 0.5

Kiểm tra chỉ đọc xác nhận project và Android app khớp, một database Native (default) asia-southeast1, freeTier=true, billingEnabled=false. Email/Password và Firestore bật. Rules phát hành lúc 07:08:41 UTC ngày 22/12/2026 khớp từng byte. Không cần đổi Rules, index hay deploy lại. Ngày 23/12/2026, Firebase AI Logic, Generative Language và App Check đã ENABLED. Cloud Functions vẫn DISABLED. AI Logic hiển thị dưới service firebaseml.googleapis.com trong API quản lý App Check và có enforcement ENFORCED. Không thay đổi chính sách Auth hay Firestore. Đã dùng [API đăng ký debug token](https://firebase.google.com/docs/reference/appcheck/rest/v1/projects.apps.debugTokens/create) và xác nhận một đăng ký cho AVD QA. Chỉ có quyền sử dụng trên thiết bị được kiểm soát. FCM API có sẵn nhưng không gửi push. Xem [các bước Console](MANUAL_SETUP.md). Cờ geminiReady độc lập với firestoreReady, mặc định false. Sau lần chạy CloudPairTest của 0.5, kiểm tra lại billing vẫn false, freeTier true và Rules không đổi. Đã thu hồi hai tài khoản cùng dữ liệu riêng của lượt thử.

## Xác minh metadata và phát hành

- Firebase CLI đã đăng nhập, trả về sáu dự án. Khớp duy nhất ScamShieldVN, ID **scamshieldvn-mmb**, trạng thái ACTIVE. Đã đối chiếu project number trong app/google-services.json và Android App ID qua Firebase API, package vn.scamshield. Không lưu khóa hoặc JSON vào Git.
- Email/password bật, yêu cầu mật khẩu. FCM API bật, Cloud Functions API tắt. Không gửi email hoặc đăng nhập bằng người dùng thật.
- Firestore API **đã bật**. API trả đúng một database, (default) trong scamshieldvn-mmb, FIRESTORE_NATIVE, asia-southeast1. freeTier=true, billingEnabled=false, PITR tắt. Trạng thái phù hợp với Spark. Không tự động chuyển gói hoặc bật thêm dịch vụ.
- Truy vấn tên collection cấp gốc và composite index trả về danh sách trống, không có trang kế tiếp. Không đọc document trong bước đối chiếu metadata. Kết quả tại thời điểm kiểm tra, không dùng làm căn cứ xóa hoặc ghi đè dữ liệu.
- testIamPermissions xác nhận datastore.databases.get/list, datastore.entities.list, datastore.indexes.list, firebaserules.rulesets.get, firebaserules.releases.get/update và firebaseauth.configs.get. Đã xác nhận quyền tạo ruleset và cập nhật release qua lần triển khai.
- Đã đọc release cloud.firestore và đối chiếu bản deny-all với [diff đầy đủ](FIRESTORE_RULES_DIFF.md). Sau khi có phê duyệt, chạy 18 nhóm Rules và 3 bài backend, triển khai riêng Rules. Release mới có thời điểm 2026-12-22T07:08:41.616759Z. Đọc lại qua API, SHA-256 của nội dung khớp file được kiểm thử là `dc7e507ec8ba7604cf25d3de22428efcbf1ee77e0aeaec8a6ebee5108913b579`. Sau phát hành vẫn chỉ có một database, billing=false và freeTier=true. Không deploy indexes, Functions, Hosting, Storage hay Auth.

## Cấu hình Android

| Mục đích | Lệnh | applicationId |
|---|---|---|
| Offline | `.\gradlew.bat :app:assembleDebug` | vn.scamshield.guest |
| AVD và Emulator Suite | `.\gradlew.bat -PfirebaseMode=demo :app:assembleDebug :app:assembleDebugAndroidTest` | vn.scamshield.demo |
| Cloud Auth và Firestore | `.\gradlew.bat -PfirebaseMode=cloud :app:assembleDebug` | vn.scamshield |
| Release cloud | `.\gradlew.bat -PfirebaseMode=cloud :app:assembleRelease` | vn.scamshield |

Chỉ cloud áp dụng plugin Google Services và bắt buộc JSON khớp dự án. Cờ cũ -PuseFirebaseEmulators=true vẫn dùng được. Chỉ debug demo cho phép kết nối HTTP tới gateway 10.0.2.2 hoặc loopback 127.0.0.1. Không cài đè ứng dụng cũ vn.scamshield. Khách có vùng dữ liệu riêng, không tự chuyển lịch sử cũ.

## Triển khai và rollback

1. Cấu hình firestore trong firebase.json chỉ có một đường dẫn firestore.rules. Firebase CLI chọn (default) khi không khai báo tên. Lệnh đã chạy là `firebase.cmd deploy --only firestore:rules --project scamshieldvn-mmb --non-interactive`. Chỉ duyệt cho lần phát hành này. Không chạy lại tự động trong build hoặc CI.
2. Bản trước triển khai tại `.firebase/rollback/scamshieldvn-mmb/20261222T030326Z/firestore.rules` trên máy triển khai và trong lịch sử Rules của Console. SHA-256 `ecf30f940747dcc3c5ba4993093e9a11ac9fc5df7e14b2a1512d2446923d84eb`. File riêng không đưa vào Git. Bản dự phòng từ chối toàn bộ đọc và ghi phía client.
3. Khi phát hiện lỗi nghiêm trọng, dừng test, kiểm tra đúng project, (default), thời điểm và nội dung release hiện hành. Nếu bản đang chạy đã khác, không ghi đè thay đổi của thành viên khác. Khi được phép rollback, chọn bản 03:03:26 UTC trong Firestore → Rules ở Console, đối chiếu với backup, khôi phục và phát hành lại riêng Rules. Tải lại và so sánh nội dung, thử quyền khách và người dùng tổng hợp. Khôi phục deny-all chặn cả người dùng hợp lệ. Thao tác này không xóa hoặc khôi phục dữ liệu.
4. Chế độ cloud bật Firestore mặc định. Dùng thêm `-PfirestoreReady=false` khi cần build chỉ Auth. Cờ này chỉ ảnh hưởng APK được build lại. Chế độ demo chỉ dùng dự án demo-scamshield-vn qua gateway AVD. Cờ enableFamilyPush=true bị từ chối.
5. Không tạo phiếu cộng đồng tổng hợp trên cloud vì trends dùng chung. Dùng emulator để kiểm tra ghi phiếu, điểm tổng hợp, dữ liệu sai và tranh chấp. Không cài APK cloud trên thiết bị đang chứa ứng dụng cũ. Kiểm tra quota trước thử. Không dùng database thứ hai.
6. `-PcloudQa=true` chỉ thêm bài kiểm thử vào APK androidTest của chế độ cloud. Kiểm thử cần AVD tạm sạch, kiểm soát riêng cặp tài khoản dùng một lần, xác minh và thu hồi trên máy quản trị. Không có bí mật quản trị trong Android, không mặc định chạy cloud trong CI. Xem TEST_REPORT.md. Tham khảo [quản lý Rules](https://firebase.google.com/docs/rules/manage-deploy) và [quản lý tài khoản kiểm thử](https://firebase.google.com/docs/auth/admin/manage-users).

## Kiểm tra sau triển khai

Đã xác minh hai cặp dùng một lần trong hai lượt. Bài đầu dừng ở bước kiểm tra thông báo cuối. Lượt sau dùng source 47294f8 và hoàn tất, bao gồm hủy thông báo khi đăng xuất. Đã kiểm tra việc dọn từng phiên, đọc lại Rules, billing và database. Ngoài Rules không thay đổi cấu hình dịch vụ. Không giữ tài khoản thử để trình diễn. Chuẩn bị tài khoản do nhóm quản lý nếu cần kiểm tra UI đăng nhập thật.

## Chạy test cục bộ

Nếu cổng mặc định đang bận, dùng bản sao `firebase.json` và `firestore.rules` trong thư mục thử riêng. Đổi cổng trong bản sao cấu hình, rồi truyền đúng hai cổng cho Gradle bằng `-PdemoAuthPort=19099 -PdemoFirestorePort=18080` cùng `-PfirebaseMode=demo`. Giữ hostname là loopback và dùng ID `demo-scamshield-vn`. Nếu Android Emulator không truy cập được qua `10.0.2.2`, thêm `"-PdemoHost=127.0.0.1"` khi build Demo và chạy `adb -s SERIAL reverse tcp:19099 tcp:19099` cùng `adb -s SERIAL reverse tcp:18080 tcp:18080`. Dùng đúng số cổng của cấu hình thử.

```powershell
npm.cmd ci --prefix rules-tests --ignore-scripts
npm.cmd ci --prefix functions --ignore-scripts
firebase.cmd emulators:exec --project demo-scamshield-vn --only firestore,auth "npm.cmd --prefix rules-tests test && npm.cmd --prefix functions test"
```

Không dùng phiên Emulator có dữ liệu cần giữ. Không chạy kiểm thử cục bộ với ID dự án thật. Xem [hạn mức và thông báo](FREE_TIER_LIMITATIONS.md), [kiểm tra Android](MANUAL_SETUP.md).

## Quy trình lặp lại phép thử cặp tài khoản

Chỉ dùng nếu có phạm vi kiểm thử mới được phép, trên AVD dùng một lần và project đã xác nhận Spark, quota còn đủ. Source Android ở app/src/cloudQa/java/vn/scamshield/CloudPairTest.kt. Phần quản trị tạm không đặt trong repo công khai. Đây không phải lệnh test CI.

- Build riêng bằng `.\gradlew.bat -PfirebaseMode=cloud -PcloudQa=true :app:assembleDebug :app:assembleDebugAndroidTest`. Cài đúng hai APK vừa tạo trên AVD sạch. Cấp quyền POST_NOTIFICATIONS cho vn.scamshield. Không cài đè hồ sơ sẵn có.
- Người điều phối tạo mã phiên ngẫu nhiên mới gồm 32 chữ số thập lục phân viết thường, kiểm tra hai địa chỉ ssqa-{mã}-a@example.test và ssqa-{mã}-b@example.test chưa tồn tại. Chạy đúng lớp vn.scamshield.CloudPairTest qua AndroidJUnitRunner với tham số pairRun. Android tự sinh mật khẩu ngẫu nhiên trong RAM. Không đưa mật khẩu vào dòng lệnh.
- Sau trạng thái REGISTERED, dùng quyền quản trị đã được cấp kiểm tra chính xác hai bản ghi mới tạo trong khoảng thời gian của phiên, chỉ đặt emailVerified cho hai tài khoản thử đó. Không gửi email. Xác nhận lại cả hai và tạo tệp rỗng files/verified-{mã} trong vùng riêng của bản debug trên thiết bị thử bằng run-as. Đây là tín hiệu cục bộ. Quyền truy cập vẫn do token Auth và Rules quyết định.
- Tất cả thao tác nghiệp vụ dùng Firebase client Android. Không thay đổi bộ đếm, không tạo báo cáo. Nếu lỗi dừng thử, không chạy lặp vô hạn. Sau khi chạy, dù thành công hay thất bại, kiểm tra UID, cặp thành viên, sender, thời điểm và event trong stamp. Chỉ dọn đúng liên kết tạm nếu còn, sự kiện và giới hạn của cặp thử, với điều kiện updateTime khớp. Thu hồi hai tài khoản thử, xác nhận lại đúng các khóa đó. Nếu không xác nhận được nguồn gốc, dừng dọn và báo chủ dự án. Không liệt kê người dùng thật.
- Phép thử này xác nhận logic qua SDK và token đã xác minh. Không kiểm tra email thực sự được gửi hoặc nhận. Không phát hành APK test.
