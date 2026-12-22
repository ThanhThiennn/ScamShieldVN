# Firebase Spark • kiểm tra lại ngày 22/12/2026

## Xác minh chỉ đọc

- Firebase CLI đã đăng nhập, trả về sáu dự án. Khớp duy nhất ScamShieldVN, ID **scamshieldvn-mmb**, trạng thái ACTIVE. Đã đối chiếu project number trong app/google-services.json và Android App ID qua Firebase API, package vn.scamshield. Không lưu khóa hoặc JSON vào Git.
- Email/password bật, yêu cầu mật khẩu. FCM API bật, Cloud Functions API tắt. Không gửi email hoặc đăng nhập bằng người dùng thật.
- Firestore API **đã bật**. API trả đúng một database, (default) trong scamshieldvn-mmb, FIRESTORE_NATIVE, asia-southeast1. freeTier=true, billingEnabled=false, PITR tắt. Trạng thái phù hợp với Spark. Không tự động chuyển gói hoặc bật thêm dịch vụ.
- Truy vấn tên collection cấp gốc và composite index trả về danh sách trống, không có trang kế tiếp. Không đọc document. Kết quả tại thời điểm kiểm tra, không dùng làm căn cứ xóa hoặc ghi đè dữ liệu.
- testIamPermissions xác nhận datastore.databases.get/list, datastore.entities.list, datastore.indexes.list, firebaserules.rulesets.get, firebaserules.releases.get/update và firebaseauth.configs.get. Chưa kiểm tra quyền ghi bằng thay đổi trên cloud.
- Đọc được release cloud.firestore. Quy tắc hiện tại từ chối toàn bộ đọc và ghi của client. [Diff đầy đủ](FIRESTORE_RULES_DIFF.md). File tải cục bộ ở build/qa/deployed.rules. Bản đề xuất nằm ở firestore.rules, chưa triển khai.

## Cấu hình Android

| Mục đích | Lệnh | applicationId |
|---|---|---|
| Offline | `.\gradlew.bat :app:assembleDebug` | vn.scamshield.guest |
| AVD và Emulator Suite | `.\gradlew.bat -PfirebaseMode=demo :app:assembleDebug :app:assembleDebugAndroidTest` | vn.scamshield.demo |
| Cloud Auth | `.\gradlew.bat -PfirebaseMode=cloud :app:assembleDebug` | vn.scamshield |
| Release cloud | `.\gradlew.bat -PfirebaseMode=cloud :app:assembleRelease` | vn.scamshield |

Chỉ cloud áp dụng plugin Google Services và bắt buộc JSON khớp dự án. Cờ cũ -PuseFirebaseEmulators=true vẫn dùng được. Chỉ debug demo có cấu hình cleartext tới gateway 10.0.2.2. Không cài đè ứng dụng cũ vn.scamshield. Khách có vùng dữ liệu riêng, không tự chuyển lịch sử cũ.

## Điều kiện trước khi mở cloud

1. Chưa cần tạo thêm database. Với Sơn, kiểm tra lại đúng ID, Spark, khu vực, Rules và danh sách collection hiện tại. Tải Rules hiện hành, chạy `git diff --no-index -- build/qa/deployed.rules firestore.rules`. Nếu bản phát hành đã đổi, giữ logic của Sơn, hợp nhất thủ công, kiểm tra các wildcard và tạo lại diff. Không triển khai trực tiếp bản cũ.
2. Duyệt riêng với chủ dự án sau khi xem diff và [báo cáo test](TEST_REPORT.md). Tài nguyên duy nhất đề nghị thay đổi là Firestore Security Rules của (default) trên scamshieldvn-mmb. Chưa đề xuất composite index. Tra cứu dùng get theo khóa, lịch sử theo at giảm dần với ID cùng chiều, hộp thư theo at và links theo array-contains cùng thứ tự ID mặc định. Dự kiến dùng index đơn. Emulator không chứng minh index production, cần xác nhận sau khi có quyền thử. Không chạy lệnh deploy chung.
3. Chỉ sau phê duyệt riêng, người triển khai kiểm tra đúng dự án rồi phát hành duy nhất firestore:rules. Đọc lại bản phát hành để so khớp. Khi đã xác nhận, thêm `-PfirestoreReady=true` vào build cloud và kiểm tra bằng tài khoản thử riêng trên thiết bị sạch. Chưa cấp quyền kiểm thử dữ liệu thật ở bước này. Không cài bản kết nối thật để demo.
4. Bộ đếm targets và trends dùng chung. Hai tài khoản thử riêng vẫn có thể thay đổi số liệu thật. Không gửi phiếu thử vào các đường dẫn đó. Trước khi thử cloud phải có phạm vi dữ liệu tách biệt được phê duyệt với Rules riêng, không dùng DB bổ sung. Trong thời gian chờ, dùng Emulator Suite cho toàn bộ lượt ghi thử.
5. Không triển khai Functions, không billing. Cờ enableFamilyPush=true bị từ chối ở bước cấu hình. Backend chỉ dùng để đọc mã và chạy test. Thông báo cục bộ không dùng token FCM.

## Chạy test cục bộ

```powershell
npm.cmd ci --prefix rules-tests --ignore-scripts
npm.cmd ci --prefix functions --ignore-scripts
firebase.cmd emulators:exec --project demo-scamshield-vn --only firestore,auth "npm.cmd --prefix rules-tests test && npm.cmd --prefix functions test"
```

Không dùng phiên Emulator có dữ liệu cần giữ. Không chạy kiểm thử cục bộ với ID dự án thật. Xem [hạn mức và thông báo](FREE_TIER_LIMITATIONS.md), [kiểm tra Android](MANUAL_SETUP.md).
