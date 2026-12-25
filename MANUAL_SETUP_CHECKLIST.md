# Checklist thao tác thủ công · ScamShield VN 0.8

Dành cho chủ dự án và người thử được ủy quyền. Mọi bước chưa có bằng chứng được giữ nguyên trạng thái. Không gửi mật khẩu, tệp cấu hình riêng, mã xác minh, mã App Check hoặc khóa qua chat. Không nhập bí mật vào dòng lệnh, Git, ảnh chụp hay báo cáo. Không gỡ bản cài trên máy có dữ liệu. Không đổi gói hoặc gắn tài khoản thanh toán. Gặp yêu cầu thanh toán thì dừng riêng hạng mục đó.

## Dùng chung một lần

| Tham số | Giá trị |
|---|---|
| Firebase / Google Cloud | scamshieldvn-mmb · Spark · xác nhận billing tắt trước mỗi thay đổi cloud |
| Firestore | (default), asia-southeast1. Không tạo cơ sở dữ liệu khác |
| Android Studio | Module app, Build Variants → debug. firebaseMode là thuộc tính Gradle, không có flavor cloudDebug |
| APK Cloud | vn.scamshield · vn.scamshield.MainActivity · 0.8 (7) |
| SHA-1 chứng thư Debug máy đóng gói | FF:43:A5:73:9D:13:05:44:D0:7B:8B:82:D1:FC:03:3F:57:16:23:72 |
| SHA-256 chứng thư Debug | 26:AB:97:FF:32:42:AD:8D:3A:77:91:92:40:DF:9F:4B:AD:F0:76:B1:88:A4:1A:B2:F8:81:3D:B7:FC:2D:1C:0C |
| Android Key Hash Meta | /0Olc50TBUTQe4uC0fwDP1cWI3I= |
| Thử ngoại tuyến | vn.scamshield.guest |
| Demo | vn.scamshield.demo · demo-scamshield-vn · Auth 9099, Firestore 8080, Functions 5001. Không nhập tài khoản thật. |

Dấu vân tay trên là của chứng thư ký Debug. SHA256SUMS.txt dùng kiểm tra tệp APK. Nếu đổi máy ký hoặc phát hành, lấy lại dấu vân tay từ đúng APK và tính lại Key Hash từ 20 byte SHA-1. Khi dùng Play App Signing, dùng chứng thư phân phối của Play cho bản tải từ Play.

Tại thư mục bàn giao mở PowerShell và đối chiếu bằng công cụ SDK hiện có.

```powershell
$tools = "$env:LOCALAPPDATA\Android\Sdk\build-tools\37.0.0"
$apk = ".\ScamShieldVN-cloud-debug.apk"
& "$tools\aapt.exe" dump badging $apk | Select-String '^package:'
$cert = & "$tools\apksigner.bat" verify --print-certs $apk
if ($LASTEXITCODE) {throw "Invalid signature"}
$cert | Select-String 'SHA-1 digest|SHA-256 digest'
$sha = [regex]::Match(($cert -join " "), 'certificate SHA-1 digest: ([0-9A-Fa-f]{40})').Groups[1].Value
if ($sha.Length -ne 40) {throw "Check SHA-1"}
[byte[]]$digest = 0..19 | ForEach-Object {[Convert]::ToByte($sha.Substring(2*$_,2),16)}
[Convert]::ToBase64String($digest)
Get-FileHash -Algorithm SHA256 $apk
```

Sau khi cấu hình, APK cũ không tự đổi. Trong thư mục repository dùng Gradle Sync rồi build lại Cloud với cấu hình Gemini của chủ dự án được giữ nguyên.

```powershell
.\gradlew.bat --offline -PfirebaseMode=cloud :app:assembleDebug :app:testDebugUnitTest :app:lintDebug
```

cloudQa chỉ bổ sung nguồn androidTest cho QA Cloud, không cần để đăng nhập thủ công. Không tự chạy test Cloud thật. Lưu bản mới ở thư mục riêng, đối chiếu lại chữ ký, package và checksum.

**Thứ tự gợi ý** — 10 → 11 cho máy thử. 1 và 2 có thể làm riêng → 3. Mục 4 do chủ dự án tự quyết định. 6 và máy chủ tin cậy ở 8 là điều kiện của 5. Mục 7 cần máy chủ riêng được duyệt. Mục 9 cần 8 và máy thử. Mục 12 → 13 chỉ khi nhóm thực sự cần bản phát hành.

## 01 · Google Login — BLOCKED_MANUAL

**Mục đích và phụ thuộc.** Xác thực qua Credential Manager. Cần quản trị viên Firebase, email hỗ trợ và tài khoản Google được phép. Cấu hình Android hiện có đúng dự án nhưng không có OAuth client Android/Web. Codex không thay mặt nhóm chọn danh tính hoặc chấp nhận điều khoản. [Firebase Google](https://firebase.google.com/docs/auth/android/google-signin) · [Credential Manager](https://developer.android.com/identity/sign-in/credential-manager-siwg).

1. Mở [Project settings](https://console.firebase.google.com/project/scamshieldvn-mmb/settings/general) → General → Your apps → Android vn.scamshield → Add fingerprint. Lưu lần lượt hai giá trị Debug ở bảng chung nếu còn thiếu.
2. Authentication → Sign-in method → Add new provider → Google → Enable. Chọn email hỗ trợ được ủy quyền, Save. Giữ Email/Password và bảo vệ dò email.
3. Tại [Google Auth Platform](https://console.cloud.google.com/auth/overview?project=scamshieldvn-mmb) kiểm tra Clients. Android phải khớp package và SHA-1. Client cho máy chủ phải thuộc loại Web application trong cùng dự án. Nếu đang Testing, vào Audience → Test users, thêm tài khoản thử được phép.
4. Quay lại Project settings, tải google-services.json mới. Sao lưu bản cũ ở nơi riêng, đặt tệp mới tại app/google-services.json. Không đặt nhiều bản trong src. Build theo phần chung, cài trên máy thử có Google Play services.
5. Khách → Đăng nhập → Tiếp tục với Google. Hủy một lần rồi chọn tài khoản. Kiểm tra Firebase Authentication → Users và UID tại chỗ. Đăng xuất, chọn lại tài khoản. Phải vào đúng hồ sơ và có thể chuyển tài khoản.

**Nếu lỗi.** Nút khóa thường do thiếu client Web loại 3 hoặc Android loại 1. Nếu cấu hình không hợp lệ, kiểm tra SHA của chính APK đang chạy, tài khoản thử và Play services. Không nhập mật khẩu Google vào ứng dụng.

**Giao Codex sau đó** — “Kiểm tra metadata OAuth không in giá trị riêng, build lại Cloud và xác nhận nút Google đã khả dụng. Tôi tự chọn tài khoản.”

## 02 · Facebook Login và Meta Developer — BLOCKED_MANUAL

**Mục đích và phụ thuộc.** Cần chủ Meta App, vai trò thử nghiệm và quyền cấu hình Firebase. Máy build chưa có hai thuộc tính Meta. [SDK Android](https://developers.facebook.com/docs/facebook-login/android) · [Firebase Facebook](https://firebase.google.com/docs/auth/android/facebook-login) · [App Review](https://developers.facebook.com/docs/app-review/) · [Xóa dữ liệu](https://developers.facebook.com/docs/development/create-an-app/app-dashboard/data-deletion-callback/).

1. Mở [Meta Apps](https://developers.facebook.com/apps/) → chọn ứng dụng chính thức hoặc Create App → chọn use case có Facebook Login. Chỉ dùng thông tin thật đã được nhóm duyệt. Giữ Development Mode. Vào App roles, thêm tester và yêu cầu chấp nhận lời mời.
2. App Settings → Basic → Add Platform → Android. Điền package, Activity và Key Hash ở bảng chung. Lưu. Lấy App ID và Client Token dành cho SDK trong cài đặt ứng dụng. Client Token có thể trích xuất từ APK. App Secret chỉ nhập ở Console quản trị.
3. Firebase → Authentication → Sign-in method → Facebook → Enable. Nhập các giá trị chính thức trực tiếp tại Console. Sao chép OAuth redirect URI Firebase hiển thị sang Facebook Login → Settings → Valid OAuth Redirect URIs. Dự kiến https://scamshieldvn-mmb.firebaseapp.com/__/auth/handler. Dùng đúng giá trị Console nếu khác. Lưu cả hai nơi.
4. Mở local.properties ở gốc repository trên máy cá nhân. Giữ nguyên sdk.dir. Thêm facebookAppId và facebookClientToken, mỗi tên trên một dòng, dấu bằng và giá trị tương ứng. Chỉ nhập App ID dạng số, không tự thêm tiền tố fb. Không commit. Build lại.
5. Dùng tester chọn Facebook, thử hủy rồi đăng nhập. Chỉ đề nghị public_profile và email. Nếu thiếu email, màn hình phải thông báo thiếu và khóa chức năng yêu cầu xác minh.
6. Trước khi mở ngoài nhóm, đăng Privacy Policy và hướng dẫn hoặc callback xóa dữ liệu có hiệu lực, hoàn thành các yêu cầu kiểm tra, quyền truy cập và App Review do Meta hiển thị. Không dùng URL trang giả hoặc mở công khai khi chưa được duyệt.

**Nếu lỗi.** Invalid key hash cần chứng thư đúng máy và đúng loại APK. Redirect mismatch cần URI chính xác. App unavailable cần kiểm tra vai trò và trạng thái ứng dụng. Không thay Client Token bằng bí mật quản trị.

**Giao Codex sau đó** — “Kiểm tra cờ sẵn sàng Meta và manifest hợp nhất, không in thông tin cấu hình, build lại và kiểm tra luồng hủy.”

## 03 · Liên kết tài khoản thật — BLOCKED_MANUAL

**Mục đích và phụ thuộc.** Cần tài khoản email đã xác minh, ít nhất một provider từ 01 hoặc 02, chủ sở hữu tự xác thực lại. Dùng hai danh tính thử do nhóm kiểm soát. [Liên kết Firebase](https://firebase.google.com/docs/auth/android/account-linking).

1. Đăng nhập bằng email. Ghi nhận UID, số mục lịch sử tổng hợp và trạng thái gia đình tại chỗ. Không chép định danh vào báo cáo.
2. Tài khoản → nhập mật khẩu ScamShield hiện tại → Liên kết Google hoặc Facebook → hủy. Kiểm tra chưa có thay đổi. Lặp lại, chọn danh tính chưa gắn với tài khoản khác.
3. Firebase Authentication → Users → kiểm tra phương thức trên cùng UID. Đăng xuất và đăng nhập bằng phương thức mới, mở lại lịch sử và liên kết. Thử chuyển sang tài khoản B rồi quay lại A.
4. Thử liên kết danh tính đã gắn B khi đang ở A. Phải từ chối, không tự chuyển UID. Gỡ phương thức thử chỉ khi chính chủ xác nhận còn mật khẩu hoạt động, email đã xác minh và đã đăng nhập thử thành công bằng mật khẩu. Không gỡ phương thức cuối.

**Nếu lỗi.** Khi credential đã dùng, đăng nhập lại bằng phương thức cũ. Nếu timeout, kiểm tra trạng thái hiện tại trước khi thử lại. Không xóa tài khoản, hợp nhất thủ công hoặc tắt bảo vệ dò email.

**Giao Codex sau đó** — “Đối chiếu kết quả đã ẩn danh về UID, liên kết, gỡ, chuyển phiên và dữ liệu, ghi riêng bằng chứng từng provider.”

## 04 · Gemini thật do chủ dự án phụ trách — BLOCKED_MANUAL

**Mục đích và phụ thuộc.** Chủ dự án tự kiểm tra quyền, độ tuổi, địa bàn, điều khoản và hạn mức. Cần Cloud Debug của mình, tài khoản xác minh và App Check đã đăng ký đúng máy. [Điều khoản](https://ai.google.dev/gemini-api/terms) · [Giá và hạn mức](https://firebase.google.com/docs/ai-logic/pricing) · [App Check Debug](https://firebase.google.com/docs/app-check/android/debug-provider).

1. Tự đối chiếu điều kiện sử dụng, Spark, billing tắt và model còn đáp ứng miễn phí. Nếu không đủ điều kiện hoặc cần thanh toán, dừng. Không đổi model, prompt, cờ hoặc gỡ enforcement.
2. Firebase Console → App Check → Apps → Android vn.scamshield. Kiểm tra thiết bị Debug của bạn đã đăng ký. Nếu cần, chỉ chủ dự án quản lý đăng ký trực tiếp. Không chia sẻ mã trên chat.
3. Đăng nhập email đã xác minh. Tin nhắn → Dùng mẫu → Phân tích → 80 điểm. Đọc thông báo dữ liệu, tự quyết định có yêu cầu giải thích hay không. Chỉ dùng mẫu, không đưa tin nhắn thật, OTP hay ảnh vào thử nghiệm.
4. Đối chiếu nhãn nguồn mới với bản đã lưu và fallback. Điểm phải giữ nguyên. Kiểm tra trạng thái dịch vụ và ngân sách. Chỉ ghi thời điểm, nhãn nguồn, trạng thái và mã lỗi đã ẩn danh.

**Nếu lỗi.** Cache hit không chứng minh API thật đã trả lời. Với 429 chờ hạn mức, với lỗi xác thực kiểm tra đúng phiên và App Check. Không bật thanh toán. Codex không gọi thay.

**Giao Codex sau đó** — “Chỉ cập nhật bằng chứng Gemini do tôi cung cấp đã ẩn danh. Không gọi API hoặc thay đổi Gemini.”

## 05 · Firestore Shared Cache trên môi trường thật — BLOCKED_MANUAL

**Mục đích và phụ thuộc.** Tái sử dụng kế hoạch giải thích đã kiểm duyệt. Cần duyệt 06, 08, quyền IAM tối thiểu và chủ dự án cho phép. Công cụ có sẵn chỉ nhận Emulator. Không có quyền tự xuất bản production. [Firebase Admin](https://firebase.google.com/docs/admin/setup) · [Chi phí Firestore](https://firebase.google.com/docs/firestore/pricing).

1. Ở mã nguồn, kiểm tra functions/cache-admin.js và docs/AI_CACHE_DESIGN.md. Chỉ chạy publish, preview, prune trong Emulator của demo-scamshield-vn. Không bỏ kiểm tra host. Không nhập tay canonical hoặc dùng SMS thật.
2. Firebase → Firestore Database → (default) → Rules. Đối chiếu mục 06. Trong Google Cloud → IAM, yêu cầu chủ hệ thống duyệt danh tính dịch vụ riêng cho công cụ tin cậy, không cấp quyền quản trị cho ứng dụng Android.
3. Trước khi xuất bản cần bổ sung công cụ production được duyệt riêng. Ràng buộc đúng project và collection ai_explanation_cache, ghi theo SHA-256 canonical dùng ruleVersion 4, chỉ plan hợp lệ, createdAt và expiresAt tối đa bảy ngày, không UID, không nội dung gốc. Bắt buộc preview, giới hạn số lượng và kiểm soát thay đổi đồng thời. Không bật TTL tính phí.
4. Sau phê duyệt riêng mới kiểm tra với hai phiên được phép. Firebase → Firestore → Data chỉ xem đúng tài liệu mẫu đã duyệt. Khách không được đọc, Android không được ghi. Phiên mới đọc chung rồi đọc Room khi ngoại tuyến. Cấu hình sharedAiCache hiện không được tự thay đổi.

**Nếu lỗi.** Cache miss khi phiên bản, hạn dùng hoặc khóa sai là đúng. PERMISSION_DENIED cần đối chiếu danh tính, Rules và dữ liệu. Không chuyển thành allow read, write chung.

**Giao Codex sau đó** — “Kiểm tra quyền và thiết kế công cụ xuất bản dưới dạng dry-run, không ghi production hoặc đổi cờ Gemini.”

## 06 · Firestore Security Rules — BLOCKED_MANUAL

**Mục đích và phụ thuộc.** Đưa kiểm tra email và quyền cache vào môi trường thật nếu được duyệt. Cần chủ dự án xác nhận thay đổi quyền, bản sao Rules đang chạy, kiểm tra tương thích bản cũ và kết quả Emulator. [Quy tắc Firestore](https://firebase.google.com/docs/firestore/security/get-started).

1. Firebase → Firestore Database → chọn (default) trong scamshieldvn-mmb → Rules. Lưu bản đang dùng và mốc thời gian ngoài Git. So sánh với firestore.rules toàn bộ, kể cả thay đổi chưa có trong repository.
2. Xem báo cáo kiểm thử. Xác nhận quyền UID, yêu cầu email đã xác minh, cấm client ghi cache và truy cập pushOwners, pushRegistrations, pushClaims. Kiểm tra đọc tương thích ruleVersion 3 và 4. Không thêm index khi không có truy vấn cần.
3. Chủ quản hệ thống chỉ thực hiện Publish sau phê duyệt rõ ràng và trong thời điểm có thể quay lui. Không dùng lệnh deploy toàn dự án. Nếu chỉ bảo vệ với Emulator, không cần Publish.
4. Dùng Rules Playground mô phỏng đọc được phép và từ chối người lạ. Kiểm tra đọc dữ liệu thử đã có bằng client có quyền. Khi có hồi quy, khôi phục đúng nội dung đã lưu sau phê duyệt. Không sửa hoặc xóa hàng loạt tài liệu.

**Nếu lỗi.** Kiểm tra đường dẫn, yêu cầu limit, token sau xác minh và trạng thái đồng thuận. Admin SDK bỏ qua Rules nên không dùng nó làm bằng chứng cho quyền Android.

**Giao Codex sau đó** — “So sánh Rules mới nhất ở chế độ chỉ đọc, chạy bộ âm tính Emulator rồi báo chênh lệch, không triển khai.”

## 07 · Google Safe Browsing v5 — BLOCKED_MANUAL

**Mục đích và phụ thuộc.** Tra tiền tố băm phi thương mại chỉ sau đồng thuận. Chủ dự án kiểm tra điều khoản, nguồn IP máy chủ, quyền API và ngân sách. [Tổng quan](https://developers.google.com/safe-browsing/reference) · [hashes.search](https://developers.google.com/safe-browsing/reference/rest/v5/hashes/search) · [Quy định cảnh báo](https://developers.google.com/safe-browsing/reference/Appropriate.Usage).

1. Tại [Google Cloud](https://console.cloud.google.com/apis/library/safebrowsing.googleapis.com?project=scamshieldvn-mmb) xác nhận đúng project → APIs & Services → Library → Safe Browsing API. Kiểm tra điều kiện phi thương mại. Chỉ Enable khi chủ dự án duyệt và Console không yêu cầu thanh toán. Không chọn Web Risk trả phí.
2. Credentials → Create credentials → API key. Restrict key → chỉ Safe Browsing API. Giới hạn IP máy chủ được phép khi có IP cố định. Đặt giới hạn quota phù hợp và theo dõi Usage. Không cấp khóa cho Android.
3. Trên máy tin cậy, quản trị viên cấp thông tin qua kho bí mật của máy chủ cho biến SAFE_BROWSING_KEY và SCAMSHIELD_ANDROID_APP_ID (Android App ID trong Firebase Project settings). Dùng danh tính ADC ít quyền. Không lưu vào repository, lệnh shell history, APK hoặc báo cáo.
4. Chỉ chạy node functions/local-browsing.js trên máy tin cậy sau khi được phép. Endpoint nội bộ POST /v1/check tại 127.0.0.1:8787, ứng dụng khách thử phải có ID token và App Check hợp lệ. Không mở ra Internet, không bỏ kiểm tra. Chưa có nút tra cứu thật trong bản 0.8.
5. Dùng chuỗi đầu vào thử chính thức trong tài liệu Google qua bộ kiểm thử, không mở trang. Xác nhận ba trường hợp MATCH, NO_MATCH và không tra cứu được. Chỉ với cảnh báo thật có nguồn Google mới hiển thị “Advisory provided by Google” liên kết [Safe Browsing Advisory](https://developers.google.com/safe-browsing/v4/advisory). Dùng từ có nguy cơ. NO_MATCH không bảo đảm an toàn.

**Nếu lỗi.** 403 cần kiểm tra App Check, danh tính, API và giới hạn khóa. 429 chờ chỉ dẫn dịch vụ. Timeout giữ kết quả tại máy. Không chuyển sang tải trang đích.

**Giao Codex sau đó** — “Kiểm tra cấu hình máy chủ mà không đọc khóa ra màn hình, đối chiếu điều kiện miễn phí và chuẩn bị thử v5 có xác thực với dữ liệu chính thức.”

## 08 · Backend thực tế — BLOCKED_BUDGET cho Cloud Functions

**Mục đích và phụ thuộc.** Cần máy chủ tin cậy để bảo vệ quyền quản trị. [Cloud Functions yêu cầu Blaze](https://firebase.google.com/docs/functions/quotas). Dự án giữ Spark. Không bấm Upgrade hoặc liên kết billing. Một máy chủ độc lập chỉ được cân nhắc khi nhóm có hạ tầng miễn phí, người chịu trách nhiệm vận hành và quyền rõ ràng.

1. Firebase Console → Project settings → Usage and billing, xác nhận Spark. Functions → chỉ xem trạng thái. Nếu yêu cầu nâng cấp, dừng tại đây.
2. Để trình diễn cục bộ dùng Node 22, chạy từ gốc repository với dependencies đã cài. [Emulator Suite](https://firebase.google.com/docs/functions/local-emulator).

```powershell
node --version
firebase emulators:exec --config firebase.functions-local.json --only auth,firestore,functions --project demo-scamshield-vn "node functions/emulator-smoke.js"
```

3. Chỉ sử dụng các cổng loopback. Kỳ vọng callable thiếu quyền bị từ chối, trigger hợp lệ tạo dấu xử lý và cảnh báo đã đọc không tạo dấu trong khoảng quan sát. Emulator không gửi FCM ra mạng.
4. Nếu có máy chủ khác được cấp quyền, quản trị viên phải duyệt IAM, TLS, nhật ký đã ẩn dữ liệu, App Check, kiểm tra Firebase ID, giới hạn yêu cầu, chống gửi lặp và cơ chế thu hồi trước khi triển khai riêng. Máy chủ thử loopback không đáp ứng đầy đủ điều kiện vận hành production.

**Nếu lỗi.** Nếu Node sai major, chọn lại Node 22. Khi cổng do tiến trình khác sử dụng, xác minh chủ sở hữu trước khi thao tác. Không tắt bảo vệ hoặc chuyển sang project thật để chạy smoke test.

**Giao Codex sau đó** — “Chỉ đánh giá máy chủ đã cấp quyền và chạy Emulator, tuyệt đối không deploy hoặc bật billing.”

## 09 · FCM nền thật — BLOCKED_MANUAL và phụ thuộc 08

**Mục đích và phụ thuộc.** Cần thiết bị 10–11 có Play services, hai tài khoản thử, máy chủ được duyệt và bản ứng dụng hỗ trợ đường gửi. 0.8 khóa PUSH_ENABLED trên Spark. Không thể bật bằng một thao tác Console. FCM là dịch vụ riêng, chi phí bị chặn ở phương án Functions. [Android FCM](https://firebase.google.com/docs/cloud-messaging/android/get-started) · [Nhận thông báo](https://firebase.google.com/docs/cloud-messaging/android/receive-messages) · [Gửi từ máy chủ](https://firebase.google.com/docs/cloud-messaging/send/v1-api).

1. Firebase → Project settings → Cloud Messaging. Chỉ kiểm tra cấu hình dự án và danh tính máy chủ. Không tải khóa dịch vụ về thiết bị. Không dùng chiến dịch thông báo hàng loạt để thử.
2. Sau khi có bản thử được duyệt cho backend đúng môi trường, trên máy B vào Cài đặt → Ứng dụng → ScamShield VN → Thông báo → cho phép. Trên Android 13 trở lên thử cả nhánh từ chối POST_NOTIFICATIONS. Kiểm tra kênh family_alerts và ẩn nội dung nhạy cảm trên màn hình khóa.
3. Đăng ký thiết bị bằng UI đã được duyệt. Máy chủ gửi thử thách tới chính thiết bị, kiểm tra hoàn tất và ánh xạ chủ sở hữu. Không chép mã đăng ký. Thử người nhận ở foreground, background và màn hình khóa, không force-stop trong ca nhận bình thường.
4. Chỉ sau đồng thuận hai chiều, dùng một SMS tổng hợp HIGH. Kiểm tra inbox, đúng người nhận và không lặp. Kiểm tra vô hiệu hóa token, đăng xuất, đổi UID, thu hồi liên kết, đọc trước khi gửi lại và quyền bị từ chối. Không dùng nội dung thật.

**Nếu lỗi.** Kiểm tra quyền, chế độ pin, dịch vụ Play, liên kết, hạn đăng ký và dấu giao dịch. Không suy ra FCM thành công từ thông báo cục bộ. Không gửi lặp khi chưa rõ kết quả.

**Giao Codex sau đó** — “Xác nhận điều kiện sử dụng backend và tài khoản thử, chạy kiểm thử FCM có giới hạn chỉ khi đã được cho phép, không ghi token.”

## 10 · USB Debugging — BLOCKED_MANUAL

**Mục đích và phụ thuộc.** Chỉ chủ điện thoại có thể chấp nhận kết nối tin cậy. Cần cáp dữ liệu, máy thử riêng và Android Platform Tools. [Android trên phần cứng](https://developer.android.com/studio/run/device).

1. Điện thoại → Cài đặt → Giới thiệu → Số bản dựng, chạm bảy lần nếu chưa bật tùy chọn nhà phát triển. Tên mục có thể thay đổi theo hãng. Tự nhập mã mở máy trên điện thoại.
2. Tùy chọn nhà phát triển → Gỡ lỗi USB. Cắm cáp, mở khóa và chấp nhận dấu vân tay RSA của chính máy phát triển. Không xác nhận máy lạ.
3. Mở PowerShell tại thư mục bàn giao và chạy các lệnh dưới đây. Chỉ xem mã thiết bị tại chỗ.

```powershell
$adb = "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe"
& $adb devices -l
```

**Kết quả và lỗi.** Phải hiện device. Với unauthorized, kiểm tra hộp thoại RSA. Với offline, đổi cáp hoặc cổng, kiểm tra trình điều khiển hãng. Không dùng mạng công cộng để mở ADB. Tắt gỡ lỗi khi xong.

**Giao Codex sau đó** — “Tôi đã cấp quyền ADB cho máy thử. Chỉ kiểm tra thiết bị được chọn, không xóa dữ liệu hay thu log chứa mã xác thực.”

## 11 · Một hoặc hai điện thoại thật — BLOCKED_MANUAL

**Mục đích và phụ thuộc.** Cần 10, chủ thiết bị cho phép cài đặt, máy ảnh thật và dữ liệu tổng hợp. Máy thứ hai cần khi thử gia đình. [ADB](https://developer.android.com/tools/adb) · [Quyền thông báo](https://developer.android.com/develop/ui/views/notifications/notification-permission).

1. Đối chiếu SHA-256, chữ ký và phiên bản. Trong PowerShell đã khai báo $adb ở mục 10, chọn đúng một máy đã đồng ý. Kiểm tra trước khi cài.

```powershell
$serial = Read-Host 'Ma may thu cuc bo'
& $adb -s $serial shell pm list packages vn.scamshield
```

2. Nếu chưa có Guest, cài bằng Android Studio hoặc lệnh dưới đây. Nếu đã cài, kiểm tra chữ ký, phiên bản, quyền sở hữu và tình trạng dữ liệu trước. Không ép hạ phiên bản hoặc tự gỡ ứng dụng.

```powershell
& $adb -s $serial install .\ScamShieldVN-guest-debug.apk
```

3. Tin nhắn → Dùng mẫu → Phân tích. Kỳ vọng 80 điểm. URL → Dùng mẫu, kiểm tra 30 điểm. QR → từ chối camera rồi cấp lại, quét mã tổng hợp. Không mở URL lạ. Đối chiếu bill, thử xoay ảnh, hủy, ảnh mờ. Chia sẻ một ảnh, URL và văn bản. Thử lịch sử, Back, mất mạng và mở lại.
4. Cài đặt Android → Trợ năng → TalkBack. Tự kiểm tra đọc nhãn, thứ tự focus, lỗi email, mắt mật khẩu và nút không khả dụng. Thử chữ lớn, chế độ tối và khổ màn hình nhỏ. Tắt TalkBack và khôi phục cài đặt theo mong muốn sau khi thử.
5. Trên hai máy thử riêng dùng Demo với Emulator và cổng USB được chuyển tiếp, hoặc Cloud chỉ sau khi được phép ghi dữ liệu thử. APK Demo cho AVD dùng 10.0.2.2 nên điện thoại thật cần bản build với demoHost=127.0.0.1. Không dùng APK Demo AVD trên máy thật để suy ra lỗi server. Chỉ chuyển tiếp 9099, 8080 và 5001 tới localhost của máy thử, kiểm tra cổng cũ trước khi thay đổi.
6. Tài khoản A và B xác minh → Bảo vệ người thân → gửi lời mời. Thử HIGH trước đồng ý, sau Đồng ý liên kết và sau Hủy liên kết. Đợi qua hạn một phút để tách kiểm tra thu hồi khỏi giới hạn tần suất. Kỳ vọng chỉ lần có đồng thuận tạo cảnh báo mới. Kiểm tra phiên A/B, hộp thư, không lộ nội dung riêng, ghi mẫu máy, API và trạng thái. Không đưa mã tài khoản hoặc ảnh cá nhân vào biên bản.

**Nếu lỗi.** Dừng khi khác chứng thư. Kiểm tra quyền camera, ánh sáng và định tuyến khi dùng Demo. Không dùng ảnh OCR để kết luận giao dịch thành công.

**Giao Codex sau đó** — “Chuẩn bị bản Demo loopback riêng nếu cần, kiểm tra cổng, hướng dẫn hoặc chạy ADB trên máy đã chỉ định và lưu biên bản ẩn danh.”

## 12 · Quản lý keystore Release — BLOCKED_MANUAL

**Mục đích và phụ thuộc.** Khóa ký đại diện chủ sở hữu ứng dụng, cần nhóm chỉ định người giữ khóa và quy trình khôi phục. [Ký Android](https://developer.android.com/studio/publish/app-signing).

1. Kiểm tra người giữ bản phát hành trước và trạng thái Play App Signing nếu đã phân phối. Với ứng dụng đã ký, phải chọn đúng khóa hoặc quy trình phục hồi chính thức.
2. Nếu nhóm chỉ nộp bản thử nghiệm, giữ Release unsigned và trình diễn bằng Debug. Nếu nhóm chính thức phê duyệt tạo khóa đầu tiên, chủ khóa tự dùng Android Studio → Build → Generate Signed Bundle or APK → APK → Next → Create new.
3. Chọn vị trí riêng ngoài repository và thư mục nộp. Chủ khóa tự nhập thông tin thật, alias, thời hạn phù hợp, mật khẩu mới và lưu trong kho bảo mật. Không đưa thông tin vào Gradle được Git theo dõi. Sao lưu mã hóa và kiểm tra phục hồi riêng.
4. Ghi nhận duy nhất dấu vân tay chứng thư công khai đã được duyệt. Không gửi keystore, alias riêng hoặc mật khẩu cho Codex.

**Nếu lỗi.** Chưa rõ nguồn khóa hoặc mất mật khẩu thì dừng và hỏi người giữ khóa. Không tạo khóa mới để thay bản đã phát hành.

**Giao Codex sau đó** — “Nhóm đã xác nhận quyền sở hữu chứng thư, chỉ đối chiếu dấu vân tay công khai với APK tôi ký.”

## 13 · Ký và kiểm tra Cloud Release — BLOCKED_MANUAL

**Mục đích và phụ thuộc.** Cần 12, kiểm tra 01–03 cho chứng thư Release, máy thử 11 và cấu hình attestation phù hợp. [Play Integrity cho App Check](https://firebase.google.com/docs/app-check/android/play-integrity-provider) · [apksigner](https://developer.android.com/tools/apksigner).

1. Android Studio → Build → Generate Signed Bundle or APK → APK → module app. Xác nhận firebaseMode=cloud. Chọn keystore đã được phê duyệt và tự nhập thông tin tại máy. Chọn release, xuất ngoài tất cả thư mục bàn giao cũ. Không dùng khóa Debug.
2. Đặt lại biến $apk đến tệp vừa xuất, chạy kiểm tra chứng thư ở bảng đầu. Kỳ vọng apksigner verify thành công, vn.scamshield đúng version và chữ ký. Không dùng checksum của bản unsigned.
3. Thực hiện lại phần chứng thư cho Google và Meta. Firebase → App Check → Apps → kiểm tra Play Integrity và khả năng phân phối phù hợp, đặc biệt khi sideload. Không đưa Debug Provider vào Release. Nếu thêm cấu hình SDK, build và ký lại, kiểm tra lại SHA-256.
4. Kiểm tra cài mới và cập nhật từ bản thử có cùng chữ ký trên thiết bị riêng. Kiểm thử đăng nhập, liên kết, QR, OCR, lịch sử và quyền. Ghi kết quả vào thư mục mới. Không phát hành công khai trước khi kiểm tra chính sách nền tảng.

**Nếu lỗi.** Nếu INSTALL_FAILED_UPDATE_INCOMPATIBLE hoặc VERSION_DOWNGRADE, dừng cài, dùng thiết bị sạch được ủy quyền. Không gỡ bản có dữ liệu. Nếu App Check từ chối, rà soát chứng thư và kênh cài, không hạ enforcement.

**Giao Codex sau đó** — “Kiểm tra APK đã ký và lập manifest, không mở khóa ký. Chỉ cập nhật Word, PDF và slide khi tôi đã hoàn tất cấu hình và có bằng chứng nghiệm thu thật.”

## Biên bản sau mỗi hạng mục

Ghi số mục, phiên bản, kênh cài, ngày giờ, loại môi trường, kết quả mong đợi và quan sát, mã lỗi đã ẩn danh, đường dẫn ảnh không chứa thông tin cá nhân. Phân biệt MOCK PASS, EMULATOR PASS và PRODUCTION PASS. Không dùng kết quả một môi trường thay cho môi trường khác.
