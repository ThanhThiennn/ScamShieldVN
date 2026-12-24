# Đăng nhập Google và Facebook · Tham chiếu cấu hình 0.7

Quy trình hiện hành cho 0.8 được gom tại [MANUAL_SETUP_CHECKLIST.md](../MANUAL_SETUP_CHECKLIST.md). Các giá trị chứng thư của bản Debug vẫn trùng. Phần sau ghi lại xuất phát điểm 0.7.

Lần đọc metadata ngày 24/12/2026 cho thấy billing tắt, danh sách SHA Android và cấu hình nhà cung cấp Google, Facebook trống. Cấu hình Android cục bộ chưa có OAuth client. Nhóm phải xác nhận tài khoản quản trị, điều khoản, thông tin hỗ trợ và cài đặt nhà cung cấp. Không gửi mã đăng nhập, token, khóa hoặc mật khẩu qua chat.

## 1. Đối chiếu bản cài

Dùng module app, variant debug, firebaseMode=cloud. Tên gói vn.scamshield, Activity vn.scamshield.MainActivity. Không cần cloudQa hoặc chỉnh Gemini. Không thử trên dữ liệu người dùng. Chứng thư dưới đây của bản Debug trên máy đóng gói, không dùng thay chứng thư Release hoặc Play App Signing.

- SHA-1 FF:43:A5:73:9D:13:05:44:D0:7B:8B:82:D1:FC:03:3F:57:16:23:72
- SHA-256 26:AB:97:FF:32:42:AD:8D:3A:77:91:92:40:DF:9F:4B:AD:F0:76:B1:88:A4:1A:B2:F8:81:3D:B7:FC:2D:1C:0C
- Meta Key Hash /0Olc50TBUTQe4uC0fwDP1cWI3I= (Base64 của 20 byte SHA-1 chứng thư, không phải của chuỗi hex hay checksum APK).

Trong PowerShell tại thư mục chứa APK, chạy lệnh kiểm tra công khai sau.

~~~powershell
& "$env:LOCALAPPDATA\Android\Sdk\build-tools\37.0.0\apksigner.bat" verify --print-certs .\ScamShieldVN-cloud-debug.apk
~~~

Nếu máy khác dùng chứng thư khác, đăng ký đúng dấu vân tay và Key Hash của máy đó. Khi chữ ký không khớp, dùng máy thử trống. Không gỡ cài đặt có dữ liệu.

## 2. Firebase và Google

1. Mở [Firebase Console](https://console.firebase.google.com/project/scamshieldvn-mmb/settings/general), chọn đúng dự án scamshieldvn-mmb, kiểm tra vẫn Spark. Trong Project settings → General → Your apps chọn Android vn.scamshield. Thêm hai dấu vân tay ở trên, lưu.
2. Vào Authentication → Sign-in method. Giữ Email/Password. Thêm Google, bật và chọn email hỗ trợ thực đã được nhóm cho phép. Lưu. Không tắt bảo vệ dò email. Nếu Google Auth Platform đang ở Testing, thêm đúng người thử và hoàn thành màn hình đồng ý theo yêu cầu.
3. Kiểm tra OAuth client Android có package và SHA-1 đúng. Web Client ID phải là loại Web application của cùng dự án. Tải lại google-services.json từ Project settings sau khi bật Google. Sao lưu tệp cũ riêng an toàn, đặt cấu hình mới ở app/google-services.json duy nhất, không commit. Không dán Web Client Secret hoặc ID token vào ứng dụng.
4. Sync Gradle, build lại Cloud Debug và cài trên máy có Google Play services và tài khoản thử. Ở Tài khoản → Đăng nhập chọn Tiếp tục với Google. Chọn tài khoản bằng hộp thoại hệ thống. Nếu không có lựa chọn, kiểm tra tài khoản Android, Play services, Web client và dấu vân tay. Xem [Firebase Google Sign-In](https://firebase.google.com/docs/auth/android/google-signin) và [Credential Manager](https://developer.android.com/identity/sign-in/credential-manager-siwg).

## 3. Meta và Facebook

1. Quản trị viên vào [Meta for Developers](https://developers.facebook.com/apps/), chọn hoặc tạo ứng dụng đúng tổ chức và mục đích Facebook Login. Giữ Development Mode trong thử nghiệm. Trong App roles thêm tester và yêu cầu người đó chấp nhận. Không tạo App ID giả.
2. Thêm nền tảng Android. Điền package, tên Activity và Key Hash ở mục 1. Lưu. App ID dạng số là định danh ứng dụng. Client Token là giá trị dành cho SDK được cung cấp trong cài đặt nâng cao của Meta. Nó có thể được trích xuất từ APK. Không dùng App Secret thay Client Token.
3. Trong Firebase Authentication → Sign-in method → Facebook, nhập App ID và App Secret trực tiếp trên Console. Sao chép chính xác OAuth redirect URI của Firebase, thông thường https://scamshieldvn-mmb.firebaseapp.com/__/auth/handler vào Facebook Login → Settings → Valid OAuth Redirect URIs. Lưu và bật provider. Không để App Secret trong mã, tệp Gradle, APK hoặc log.
4. Đặt hai thuộc tính riêng trên từng dòng trong local.properties của máy build, tên facebookAppId và facebookClientToken, mỗi tên theo sau bởi dấu bằng và giá trị thực. Giữ nguyên sdk.dir. Không commit, không chụp màn hình tệp. Gradle đọc chúng khi build Cloud. SDK cung cấp callback CustomTabActivity và FacebookActivity qua manifest merge. Không tự thêm Activity bắt toàn bộ HTTPS.
5. Đồng bộ, build và cài lại. Chọn Tiếp tục với Facebook. Thử hủy, từ chối email, cấp email, đăng xuất và đổi tài khoản. Không yêu cầu quyền bạn bè. Kiểm tra email bằng trạng thái của Firebase Auth. Khi thiếu email, màn hình hướng dẫn kiểm tra quyền, các tính năng cần xác minh vẫn bị khóa.
6. Trước khi cho người ngoài nhóm đăng nhập, hoàn tất các bước Meta yêu cầu về App Review, quyền truy cập, thông tin liên hệ, miền hợp lệ, chính sách quyền riêng tư công khai và hướng dẫn hoặc callback xóa dữ liệu thực sự hoạt động. Kiểm tra thêm yêu cầu xác minh tổ chức trong App Dashboard. Hiện chưa công bố các trang này nên không mở cho công chúng.

Nguồn [Facebook Login Android](https://developers.facebook.com/docs/facebook-login/android), [Firebase Facebook](https://firebase.google.com/docs/auth/android/facebook-login), [Meta App Review](https://developers.facebook.com/docs/app-review/) và [Data deletion](https://developers.facebook.com/docs/development/create-an-app/app-dashboard/data-deletion-callback/).

## 4. Kiểm tra liên kết an toàn

- Dùng tài khoản thử có quyền. Chụp số lượng mục lịch sử và trạng thái liên kết gia đình bằng dữ liệu tổng hợp, không chụp thông tin xác thực. Kiểm tra UID tại chỗ.
- Đăng nhập email, vào Tài khoản, nhập mật khẩu ScamShield hiện tại, chọn Liên kết Google hoặc Facebook. Đăng xuất và dùng phương thức vừa liên kết. Đối chiếu cùng UID và dữ liệu. Gỡ phương thức bổ sung chỉ sau khi xác thực mật khẩu lại, kiểm tra phương thức email còn hoạt động.
- Với credential đã thuộc tài khoản khác, giữ cả hai UID và đăng nhập theo phương thức cũ. Không xóa người dùng để xử lý xung đột. Firebase có [lưu ý về liên kết tài khoản](https://firebase.google.com/docs/auth/android/account-linking) cho một số dự án. Không sử dụng thủ thuật dò phương thức bằng email.
- Nếu cấu hình thay đổi, APK đã bàn giao không tự nhận giá trị mới. Cần build và nghiệm thu lại. Tệp kiểm thử và APK Guest/Demo không cần cấu hình tài khoản mạng xã hội.
