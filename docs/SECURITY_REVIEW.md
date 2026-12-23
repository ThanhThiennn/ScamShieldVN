# Rà soát bảo mật

## Sau f409ef7

Kiểm tra cả sau khi khởi động lại. Trên AVD, Auth báo phiên trống trong instrumentation nhưng có lần app mở lại vẫn hiển thị tài khoản QA đã thu hồi. Không có bằng chứng đọc được dữ liệu máy chủ sau thu hồi. Đăng xuất từ giao diện rồi mở lại cho kết quả đúng. Đã sửa dọn phiên test và xác minh ở tiến trình mới qua CloudLogoutTest. Vẫn cần kiểm tra ứng dụng bị đóng đột ngột khi đang đổi phiên trên điện thoại thật.

Đã đối chiếu năm APK sau cập nhật EXIF. Tất cả chứa ExifInterface 1.4.2 theo META-INF. Cloud Release chỉ có PlayIntegrityAppCheckProviderFactory trong hai provider đã kiểm tra. Các bản debug có DebugAppCheckProviderFactory trong dependency, chỉ khởi tạo khi GEMINI_ENABLED. Không có lớp CloudGeminiProbeTest trong APK ứng dụng. Quét tên tệp nhạy cảm và chuỗi DEX phát hiện một tiêu đề PEM kết thúc ngay bằng byte 0, không có nội dung khóa. Tìm thấy cùng hằng định dạng trong io/grpc/util/CertificateUtils của thư viện gRPC. Không đưa mã Debug Provider tạo lúc chạy vào mã nguồn hay APK. Cấu hình Google Services của ứng dụng Firebase có mặt trong Cloud như dự kiến, không phải khóa Gemini Developer API riêng.

- Từ API 26 dùng network_security.xml cấm HTTP rõ cho Guest và Cloud. Manifest riêng của Demo thay bằng local_firebase_network.xml, chỉ chấp nhận HTTP đến 10.0.2.2 và 127.0.0.1. Trình duyệt ngoài ứng dụng có chính sách riêng. Không mở URL thử.
- Khi UID thay đổi, hủy ViewModel cũ và các scope qua ViewModelStore. Vẫn cần kiểm tra UID tại giao dịch và Rules vì hủy coroutine không đảm bảo hủy tác vụ Firebase đã gửi. Không dựa vào giao diện để kiểm soát quyền. Cấu hình Auth và Firestore App Check vẫn UNENFORCED như trước, AI Logic ENFORCED. Không thay đổi chính sách trên cloud.
- Không tự thử lại lỗi có dấu hiệu billing, hạn mức hoặc phân quyền. CloudGeminiProbeTest chỉ thuộc androidTest tùy chọn, nhận mẫu cố định và ghi thống kê với mã cho phép. Không có dữ liệu SDK nguyên bản trong báo cáo. Mã Debug App Check do SDK tạo vẫn có thể đọc qua Logcat trên máy thử, cần bảo vệ quyền ADB.
- Backup tắt ở manifest. data_extraction_rules.xml loại database, file, root và shared preferences khỏi sao lưu và chuyển máy. Room vẫn lưu hai số tiền khi cần đối chiếu, chưa mã hóa riêng. Lịch sử theo owner trong sandbox, người dùng chung chế độ Khách vẫn xem chung lịch sử Khách. Không coi quét secret theo mẫu là kiểm chứng toàn diện.
- Ảnh giới hạn 12 MiB, lấy mẫu khoảng 2,5 triệu pixel, đọc qua stream đóng bằng use, scale preview 1.200 px. QR có KEEP_ONLY_LATEST, đóng frame khi tác vụ xong và giải phóng khi rời màn hình. Chưa đo rò rỉ dài hạn. Room observeHistory vẫn đọc mọi hàng của owner khi có người xem, cần kiểm tra tập lớn trước khi bổ sung phân trang cùng bộ lọc.

## Các mốc trước

## App Check trên AVD QA ngày 23/12/2026

Đã kiểm tra đúng app Android và dự án trước khi tạo duy nhất một đăng ký debug qua REST. Bí mật được trích từ Logcat chỉ trong bộ nhớ thao tác, không lưu tệp hoặc chèn vào APK. SDK Debug tự ghi bí mật vào Logcat. Không chia sẻ đầu ra Logcat nguyên bản, bản sao dữ liệu máy ảo hoặc bản sao lưu thiết bị. Token debug cho phép vượt qua kiểm định thiết bị cho app nên chỉ giữ trong thời gian thử và thu hồi khi không còn dùng. App Check của AI Logic vẫn ENFORCED. Xác minh trên AVD không kiểm chứng Play Integrity ở bản release. CloudGeminiTest kiểm tra đúng project, đúng package, không đăng nhập và cờ bật rõ ràng trước khi dùng mẫu tổng hợp. Khi lỗi, test chỉ hiện nhãn tĩnh. Bản ae2c809 không log ngoại lệ Gemini, không gửi lại tự động.

Từ 95d1f9f, phải xác nhận thêm khi 1–2 phiếu làm tăng mức lên HIGH. Chặn mở QR khi đang tra cứu hoặc khi địa chỉ xác nhận cũ. Quyền người thân và Rules không thay đổi.

## Rà soát tích hợp 0.5

- Không ghi nội dung dán, QR, URI, mã người nhận hay ảnh vào signal. Room vẫn lưu hai số tiền đã xác nhận. Hạn chế chia sẻ thiết bị và xóa lịch sử sau demo. Room không có mã hóa cấp ứng dụng. SHA-256 của số điện thoại có thể bị dò theo miền giá trị nhỏ. Chỉ tra cứu khi nhấn và có tài khoản đã xác minh.
- ACTION_SEND chấp nhận một URI content có cờ đọc, từ chối file, ClipData mâu thuẫn và nhiều ảnh. Thử giải mã thật, không tin kích thước tự khai báo, đọc lại từ bản chụp trong RAM. Không xin READ_SMS. Provider vẫn có thể treo luồng I/O, cần thử thêm với bộ sưu tập ảnh và thiết bị thật. Clipboard QR là hành động chủ động, đánh dấu nhạy cảm trên Android 13+.
- Không điều hướng QR tự động. Không có kiểm tra nội dung web hoặc chuỗi redirect. Ngay cả khi điểm 0, mở trình duyệt ngoài vẫn có rủi ro. Không nhập thông tin bí mật.
- AI tắt mặc định. Debug/Play Integrity tách theo source set. Cần token App Check, project đúng, thao tác người dùng và cờ build riêng. Không đưa đầu vào thô, ID phiên, danh tính, mô tả hoặc bill vào prompt. JSON sai, thừa trường, có số, liên kết hoặc ký tự điều khiển bị loại theo bộ lọc. Bộ lọc không bảo đảm tính đúng đắn ngữ nghĩa. Không dùng AI để thực hiện hành động.
- Quyền truy cập và giao dịch giữ Rules hiện hành. Không có thay đổi hạn mức server. Không thể loại bỏ hoàn toàn báo cáo sai hoặc nhiều tài khoản phối hợp. Tránh dùng điểm làm kết luận. Chưa kiểm định độc lập hoặc kiểm thử xâm nhập.

## Phạm vi và giới hạn

Đọc mã nguồn Android, manifest, tài nguyên build, dependency, Rules, backend và cấu hình dự án ở mức metadata. Không đọc dữ liệu cá nhân của người dùng thật. Kiểm thử cloud giới hạn ở cặp tài khoản QA và khóa tổng hợp. Dữ liệu trong bộ kiểm thử được tổng hợp. Quy tắc mặc định từ chối toàn bộ đã được bổ sung quyền hẹp tại lần phát hành 07:08 UTC. Xem [diff](FIRESTORE_RULES_DIFF.md). Tài liệu này không thay thế kiểm tra môi trường vận hành.

## Dữ liệu và quyền

| Dữ liệu | Nơi xử lý và thời gian giữ | Kiểm soát |
|---|---|---|
| Ảnh, EXIF, mã giao dịch, người nhận, ngân hàng | Trong phiên màn bill | Photo Picker, URI content, OCR cục bộ, không lấy quyền truy cập dài hạn, không truyền cho backend |
| Tiền dự kiến, số tiền xác nhận | Room trên thiết bị cho đến khi xóa lịch sử | Phân tách owner, thao tác đọc và xóa theo hồ sơ, tắt backup. Không mã hóa bổ sung ở tầng ứng dụng. Khách cùng bản cài chia sẻ dữ liệu |
| Mục tiêu cộng đồng | Loại, mã băm, lý do, thời điểm và UID người báo trong Firestore | Email xác minh, không cho list mục tiêu, chỉ chủ đọc phiếu. Băm không giấu được dữ liệu ít biến thể khỏi suy đoán. Trùng số tài khoản giữa các ngân hàng có thể báo nhầm |
| Liên kết | UID của hai phía, trạng thái và thời điểm | Chỉ hai thành viên có quyền đọc hoặc xóa. Chỉ người nhận chấp nhận. Không có tra cứu danh bạ. Đối chiếu mã cá nhân qua kênh riêng |
| Cảnh báo | Mã liên kết, người gửi, thời gian, đã đọc | Chỉ khi đang active. Người nhận đọc, chỉ được đổi false thành true. Cảnh báo cũ vẫn còn sau khi hủy |
| Push tham khảo, không chạy trên Spark | Mã cài đặt ngẫu nhiên và UID lưu cục bộ, token do FCM SDK quản lý, bản đăng ký phía Admin SDK | Chủ động bật. Xác minh nhận mã dùng một lần trên chính thiết bị. Rules cấm client truy cập trực tiếp pushRegistrations, pushClaims. FCM chỉ chở mã sự kiện, mã cài đặt và loại thông báo chung |

## Bổ sung bản Spark

Bản Cloud bật Firestore. Rules đã triển khai giữ từ chối mặc định và chỉ cấp quyền cụ thể. Không bật API trả phí. Phiếu mới thuộc reportLimits/{uid}/votes/{target}, giới hạn 10 phiếu của người gửi mỗi truy vấn, cấm sửa và xóa. Không list targets. Danh sách báo cáo được tải theo yêu cầu, không ghi lại vào Room. Phiếu trên Firestore chưa có thời hạn xóa. Hai truy vấn danh sách gia đình giới hạn lần lượt 25 và 20 document và kiểm tra chủ thể. Dữ liệu từ cache SDK có thể cũ, hiển thị tình trạng kết nối. Client bỏ qua snapshot chờ ghi đối với hộp thư.

Thông báo cục bộ mặc định tắt, giới hạn phiên đang mở có đồng ý và tài khoản đã xác minh. Bỏ qua lịch sử ban đầu, dữ liệu ngoại tuyến, sự kiện đã đọc và lặp lại. Đọc lại liên kết từ server trước khi hiện thông báo chung. Vẫn có khoảng thời gian giữa kiểm tra và hiển thị. Không tin UID, token hoặc dữ liệu trong intent. Tắt và hủy thông báo khi rời hồ sơ. Cờ bật FCM bị chặn ngay trong Gradle. Các mô tả push bên dưới dành cho mã tham khảo.

## So sánh Rules nội bộ của lần QA trước

Bản gốc là Rules local của ba milestone chưa commit. Không phải bản Rules trên cloud. Không có cơ sở nói rằng có thể ghi đè Rules của Sơn.

| Vùng | Trước QA | Bản đề xuất |
|---|---|---|
| verified | chỉ kiểm tra email_verified | thêm điều kiện email có kiểu string |
| targets, trends, reportLimits | kiểm định biểu thức ID, lý do và ghi đồng thời | ép kiểu rõ ràng, giữ getAfter, chỉ tăng 1 gắn với phiếu mới và giới hạn 60 giây |
| links | hai thành viên, pending sang active | giữ nguyên hợp đồng, thử thêm truy cập trái phép |
| inbox/.../alerts | kiểm tra thành viên qua getAfter | kiểm tra chuỗi ID khớp chính xác cặp UID trước khi đọc liên kết |
| pushRegistrations, inbox/.../pushClaims | không định nghĩa | từ chối tất cả quyền đọc và ghi của client. Chỉ Admin SDK kiểm soát |

Không có quy tắc wildcard mở trong file cục bộ. Khi ghép Rules thật, một allow rộng trùng đường dẫn có thể vô hiệu hóa giới hạn. Cần rà soát toàn bộ tập Rules của dự án ở thời điểm deploy. Không tin dữ liệu đếm do client khai báo. Rules bảo đảm tính nhất quán của lượt báo, không xác minh được đối tượng thực sự lừa đảo, tính hợp lệ ngữ nghĩa của hash hoặc một lượt quét HIGH có thật. Tài khoản liên kết vẫn có thể tự tạo cảnh báo trong giới hạn. Thiếu kiểm duyệt, kiểm soát lạm dụng nhiều tài khoản, giới hạn lời mời từ nhiều UID, quy trình xóa dữ liệu và thời hạn lưu hộp thư cho môi trường công khai.

## Push tham khảo, chưa triển khai

- Backend không sử dụng token trong dữ liệu cảnh báo. Gọi familyDevice với người dùng đã xác minh, xác nhận thử thách qua FCM trước khi dùng token. Chỉ cho phép 5 đăng ký còn hạn mỗi UID, 30 giây giữa hai lần bắt đầu. Mã xác nhận hết hạn sau 5 phút. Khi đăng xuất, vô hiệu hóa binding trên máy rồi cố gắng xóa trên server. Mất mạng có thể để lại bản đăng ký trên server đến khi hết hiệu lực.
- Backend đọc lại quan hệ, thời gian liên kết, sự kiện mới nhất, trạng thái đọc, người nhận và thời hạn 5 phút trước khi giữ chỗ gửi. Chỉ gửi nếu quan hệ còn khớp. Không gửi SMS, URL, bill, lý do, UID hay token trong payload. Một yêu cầu đồng thời với hủy liên kết vẫn có thể đến FCM. Máy nhận kiểm tra lại quyền và sự kiện trên server trước khi hiển thị, từ chối khi lỗi hoặc timeout.
- Ưu tiên không gửi trùng. Ghi claim trước khi gửi nên lỗi sau bước này có thể mất push. Firestore vẫn là nguồn cảnh báo. Chỉ hiện nội dung chung, kiểm tra quyền Android 13+, dùng PendingIntent immutable và định tuyến cố định vào màn Family. Không dùng extras làm bằng chứng quyền truy cập.
- Đăng ký có hiệu lực 30 ngày, làm mới khi mở phiên sau 7 ngày. Chưa có tác vụ xóa vật lý claim và token quá hạn. Không bật TTL trên Spark. Trước khi đưa vào sử dụng cần chính sách lưu giữ, quy trình thu hồi, kiểm tra App Check, vùng lưu dữ liệu, IAM và giám sát tỷ lệ lỗi. Không nhúng server key hay service account vào ứng dụng.

## Tệp và bí mật

Kiểm tra theo mẫu API key, private key, token và password trong file văn bản thuộc Git hoặc chuẩn bị commit, không in giá trị phù hợp. Không thấy credential thật. Đây là kiểm tra theo mẫu, chưa quét toàn bộ lịch sử Git. app/google-services.json, local.properties, .env, khóa ký, .gradle, node_modules, APK và log phải ở ngoài commit. APK cloud có thông tin ứng dụng Firebase tiêu chuẩn do plugin tạo. Giới hạn key theo app/API phù hợp và không dùng key client để phân quyền. Không công bố APK cloud hoặc liên kết xác minh của emulator.

## Kiểm soát thử nghiệm cloud

Bài test thiết bị chỉ nằm trong APK androidTest khi chọn cloudQa=true và đúng cấu hình build. Cần phiên sạch, không có người dùng hiện hành, đúng ID, host Firestore chính thức và mã phiên ngẫu nhiên. Mật khẩu một lần trong bộ nhớ. Không ghi thông tin đăng nhập, mã phiên hay khóa vào Git. Tài khoản tổng hợp dùng miền thử nghiệm, xác lập cờ emailVerified qua IAM cho đúng hai tài khoản mới, không sử dụng hộp thư của người thật. Kiểm tra gửi thư, bấm liên kết email và đặt lại mật khẩu thật nằm ngoài bằng chứng này.

Ứng dụng thử đọc khóa tổng hợp ngẫu nhiên, không tạo phiếu chung. Liên kết và cảnh báo chỉ có hai thành viên của phiên. Kiểm tra quyền người nhận, giới hạn gửi và trạng thái sau khi hủy. Thu hồi dữ liệu thử bằng cách kiểm tra tài khoản theo tên ngẫu nhiên, thời điểm tạo, hai UID, ID sự kiện và updateTime. Không xóa theo collection. Không ghi đè thông tin xác thực hiện hành. Không dùng Admin SDK thay cho thao tác đọc và ghi của client khi đánh giá Rules.

Phát hiện rủi ro khi gán account từ cả khối finally lẫn collector, khiến việc dọn thông báo có thể mất tín hiệu chuyển UID. Chuyển về một nguồn cập nhật, hủy trực tiếp sau đăng xuất. Cơ chế hủy khi dispose vẫn giữ lại. Đã bổ sung bài test đăng xuất sử dụng AuthViewModel và kiểm tra Android NotificationManager, gồm thao tác thử hiện lại sau khi thoát.


## Cổng kiểm tra PR #5 · mã ứng dụng fcaba0a

- Chỉ Demo có địa chỉ 10.0.2.2 trong DEX. Guest/Cloud có DEMO_HOST rỗng, hai port bằng 0. Release kiểm tra DEBUG=false, LOCAL_FIREBASE=false, GEMINI_ENABLED=false, PUSH_ENABLED=false. Không có DebugAppCheckProviderFactory, có PlayIntegrityAppCheckProviderFactory. Không coi sự có mặt của lớp là bằng chứng attestation đã thành công.
- Manifest Release đã hợp nhất. MainActivity được xuất để mở app và chia sẻ. Hai activity đăng nhập GenericIdpActivity và RecaptchaActivity do Firebase Auth thêm. Receiver của Firebase giới hạn quyền SEND, dịch vụ thu hồi Google yêu cầu REVOCATION_NOTIFICATION, ProfileInstallReceiver yêu cầu DUMP. Backup tắt, chính sách network_security áp dụng. Không có quyền SMS hoặc đọc toàn bộ bộ sưu tập. Cảnh báo camera chỉ ghi tên lớp lỗi. Tệp google-services.json và khóa ký nằm ngoài Git, ứng dụng Cloud chứa cấu hình Firebase công khai cần cho SDK, không có khóa Gemini riêng.
- Xem xét trường hợp chữ Cyrillic và Hy Lạp giống chữ Latin. Chỉ so hình dạng với một số thương hiệu để giải thích, không dùng kết quả thay thế địa chỉ đích hay chuẩn hóa khóa báo cáo. Không mở URL trong thử nghiệm. Không cam kết phát hiện mọi tên miền quốc tế.
- Lint không báo lỗi kỹ thuật khác ngoài gợi ý phiên bản. Không nâng toolchain. Không suy diễn Lint là quét CVE toàn bộ dependency. R8 và thu gọn resource đang tắt vì chưa có kênh kiểm thử bản ký, giữ rủi ro kích thước APK. Không có bằng chứng loại trừ mọi memory leak, ANR hoặc lỗi thiết bị cụ thể.
- Đọc tools/qa/verify_apks.py để biết phạm vi kiểm tra tĩnh. Đã đối chiếu riêng mã nguồn, manifest và tệp đóng gói theo mẫu. Không thay đổi enforcement, quyền dịch vụ hay Rules. Không dùng mật khẩu hay khóa riêng trong script E2E. Script máy chủ yêu cầu đúng hai APK trên máy thử, Spark và bản Rules đã duyệt trước mọi ghi. Xem [quy trình](../HANDOVER.md).
