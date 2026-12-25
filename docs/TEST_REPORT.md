# Kiểm thử ScamShield VN 0.8 · versionCode 7

Phạm vi từ 3600785 trên feature/verified-services-20261224. Chỉ kết quả được đánh dấu PRODUCTION PASS mới là bằng chứng thật. Không có mục nào trong đợt này đạt mức đó. Tệp JVM.csv trong bộ bàn giao gồm tên bộ thử, số ca, lỗi, bỏ qua và thời gian từ XML. Tổng theo cột không phải số bài độc lập giữa các biến thể.

| Cấu hình | Build offline | JVM | Lint lỗi / cảnh báo | Chữ ký |
|---|---|---|---|---|
| Guest Debug | PASS | 124/124 | 0 / 17 | Debug PASS |
| Demo Debug | PASS | 124/124 | 0 / 17 | Debug PASS |
| Cloud Debug | PASS | 124/124 | 0 / 17 | Debug PASS |
| Cloud Release | PASS | 124/124 | 0 / 3 | Unsigned đúng chủ đích |

Lượt đầu build và chạy JVM cả bốn cấu hình. Sau thay đổi riêng manifest Cloud, chạy lại Gradle Cloud Debug và Release. APK được đóng gói lại, kiểm tra mới, hai tác vụ JVM UP-TO-DATE do đầu vào test không đổi. Không đếm gấp đôi. Lint còn gợi ý phiên bản công cụ và thư viện, không nâng toolchain. Công cụ tools/qa/verify_apks.py kiểm tra package, version, SDK, chữ ký, cờ, quyền, mã provider và tệp cấu hình. Phiên bản trung gian Cloud bị từ chối bởi kiểm tra quyền quảng cáo. Bốn APK cuối PASS. So sánh SHA-256 tệp và thông tin chứng thư riêng.

## Đo trên AVD API 36

AVD riêng, 1080 × 2400, 420 dpi, font 100%, mạng tắt. Cài APK bằng adb install -r, so sánh SHA với tệp cài, mở một lần trước khi ghi số đo. am start -W -S, TotalTime, kiểm tra LaunchState COLD. PSS lấy từ dumpsys meminfo sau mỗi chuỗi. Đơn vị ms, kB và byte. Không trộn lần đo lịch sử với phép đối chiếu mới.

| Bản | Năm lượt | Trung vị | PSS | Kích thước APK |
|---|---|---:|---:|---:|
| Guest 0.8 | 5498, 4865, 4177, 3759, 3039 | 4177 | 138096 | 92808706 |
| Cloud 0.7 đo lại | 2987, 3549, 3048, 3434, 2915 | 3048 | 142446 | 94538187 |
| Cloud 0.8 | 3185, 3233, 3198, 3055, 3235 | 3198 | 142932 | 94554575 |

Mốc Cloud 0.7 đã bàn giao là 3184 ms, 143025 kB. Lượt mới thay đổi 150 ms, 486 kB và 16388 byte so với bản cũ đo trong cùng phiên. Độ phân tán của các lượt mở có giao nhau. Chưa đảo thứ tự cài và chỉ lấy một mẫu PSS, chưa đủ để xác định nguyên nhân hoặc kết luận có rò rỉ. WARM/HOT và trace luồng chính NOT RUN trong đợt này. Hai ca Guest OCR có resultMs 4969 và 4067, thời gian quan sát trạng thái tải 4967 và 3421. Không coi thời gian UI là latency thuần của mô hình.

Tệp native trong APK Cloud chiếm 61.481.604 byte theo tổng kích thước nén các tệp .so ở cả hai phiên bản. DEX Debug tăng 8.299 byte. Không loại ABI vì chưa xác định thiết bị đích. Chưa bật R8 và resource shrinking do chưa có kiểm thử Release đã ký, callback OAuth và các đường SDK động. Không tuyên bố lợi ích kích thước khi chưa đo bản tối ưu.

## Chất lượng phát hiện

Bộ hồi quy 48 dòng, 24 mẫu rủi ro. TP 22, FP 2, TN 22, FN 2. Precision 22/24, recall 22/24 và F1 91,7%. U10 báo nhầm ở 35 vì tín hiệu APK. U11 báo nhầm ở 45 vì tên miền gần thương hiệu. U18 ở 0, riêng đường dẫn confirm chưa chứng minh hành vi. U20 ở 15 vì rút gọn che đích. Không mở trang đích, thêm ngoại lệ theo mã mẫu hay đổi ngưỡng 35/70. Các kiểm thử mới xét đường dẫn tiếng Việt có và không dấu, phần trăm, tên miền chính thức và từ dài hơn. Không suy rộng sang dữ liệu người dùng. SMS_EXPERIMENT.md trình bày nhãn gộp và giới hạn đánh giá độc lập.

## Kết quả Android và máy chủ

| Hạng mục | Kết quả | Phạm vi thực hiện |
|---|---|---|
| Android Guest | EMULATOR PASS 21/21 | API 36, 32,447 giây. Share, ảnh, QR, OCR, Room, migration và phân vùng chủ sở hữu |
| Android Demo | EMULATOR PASS 31/31 | 48,646 giây, không bỏ qua. Thêm một lượt riêng từ chối quyền thông báo 1/1. SHA bản cài đúng với APK đã đóng gói |
| Firestore Rules | EMULATOR PASS 27/27 | Phiên, ownership, giới hạn, kiểu, cache, người thân và cộng đồng |
| Functions | EMULATOR PASS 3/3 | Node 22.24.0, chặn thiếu xác thực, nhận sự kiện, bỏ qua cảnh báo đã đọc |
| FCM | MOCK PASS 7/7 | Firestore Emulator, bộ gửi thay thế, kiểm tra lại quyền khi thử lại |
| Safe Browsing v5 | MOCK PASS 11/11 | Lượt đầu 9/11. Đã sửa phạm vi biến hạn chờ và kiểm tra lại. Ca Demo dùng phản hồi tổng hợp từ Functions cục bộ |
| SQLite | PASS | So sánh schema, 2 chủ × 1000 dòng, truy vấn phân trang và hết hạn. Xem DATABASE_TEST_REPORT.md |
| SMS nghiên cứu | PASS 5/5 kiểm thử Python | Đánh giá lại theo nhóm. Chưa đủ bằng chứng dùng cho nhận diện lừa đảo. LiteRT trên Android NOT RUN |

### Giao diện trên API 36

- EMULATOR PASS Guest ngoại tuyến. Mẫu SMS 80, URL 30, lịch sử, lời nhắc camera QR, chọn biên lai, giới hạn truy cập cộng đồng và người thân, luyện phản xạ. Demo hiển thị rõ mô phỏng, tại máy, không gọi API. Ảnh demo_gate.png trong Hinh_anh.
- EMULATOR PASS Cloud Debug ngoại tuyến. Google và Facebook hiển thị chưa khả dụng. Kiểm tra chế độ sáng và chế độ tối chữ 130%, vào Guest, nhãn hiện và ẩn mật khẩu, báo lỗi email trống, điều hướng quên mật khẩu và đăng ký. Lượt tự động đầu chọn nhầm tiêu đề, sau khi chọn đúng nút đã xác minh lại và chụp login_error.png, reset.png và signup.png. Không gửi thư thật. Kiểm tra nhãn qua UI Automator chưa thay thế đánh giá giọng đọc, thứ tự focus và thao tác TalkBack trực tiếp.
- Bộ đệm sự kiện trên AVD thử nghiệm không ghi nhận am_crash hoặc am_anr của vn.scamshield trong các lần kiểm tra. Chỉ kết luận theo cửa sổ quan sát. Không thu thập nhật ký chứa thông tin đăng nhập.

### Phạm vi chưa đạt

BLOCKED_MANUAL với Google, Facebook, liên kết thật, điện thoại, TalkBack, khóa nhóm, App Check Release, Safe Browsing thật, FCM nền, IAM, Rules và cache production. Cloud Functions production BLOCKED_BUDGET. Gemini thật NOT RUN theo phân công. Không đổi cấu hình, prompt, model hoặc cờ Gemini. Chưa kiểm tra lại trạng thái thanh toán trực tuyến. Không triển khai hay bật dịch vụ trả phí. Chi tiết và điều kiện thử lại trong MANUAL_SETUP_CHECKLIST.md.

---

# Nghiệm thu nội bộ 0.7 · 24/12/2026

Mã ứng dụng 347fe97 và 3811b8b. Backend bổ sung 090dc88. Cùng bộ JVM cho bốn cấu hình, không cộng số ca giữa các cấu hình. XML cho thấy không có ca bị bỏ qua. Các cảnh báo Lint chỉ thuộc AndroidGradlePluginVersion, GradleDependency và NewerVersionAvailable. Không nâng toolchain.

| Cấu hình | Build | JVM | Lint lỗi / cảnh báo | Cài đặt, chữ ký |
|---|---|---|---|---|
| Guest Debug | PASS | 118/118 | 0 / 17 | PASS AVD, Debug |
| Demo Debug | PASS | 118/118 | 0 / 17 | PASS AVD, Debug |
| Cloud Debug | PASS | 118/118 | 0 / 17 | PASS AVD, Debug |
| Cloud Release | PASS | 118/118 | 0 / 3 | Unsigned, BLOCKED cài đặt |

## Hồi quy 0.7

- Guest PASS 21/21 trong 41,425 giây, gồm Room, QR, OCR, chia sẻ và các mẫu luật. Mẫu SMS 80 điểm, giải thích cục bộ. Không có thao tác Gemini.
- Demo PASS 30/30 trong 66,225 giây gồm 21 ca chung và 9 ca LocalFirebaseTest. Từ chối thông báo PASS 1/1 riêng. Lượt đầu FAIL 29/30 vì Firebase Functions SDK đòi khóa hợp lệ. Chỉ đổi lớp kiểm thử sang giao thức HTTP callable của Firebase trên địa chỉ Emulator cố định, cấm chuyển hướng. Không dùng khóa production. Hàm demo trả 403 với yêu cầu không xác thực, 200 với hai mẫu và 400 khi sai mã. Màn hình mô phỏng SMS 80 điểm PASS.
- Cloud Debug PASS ngoại tuyến cho truy cập biểu mẫu, trạng thái chưa cấu hình, tiếp tục làm khách, giao diện tối và chữ 130%. Google, Facebook, liên kết thật, thử hủy trên trình chọn, tài khoản bị vô hiệu hóa và thu hồi phiên thật BLOCKED. Chỉ kiểm tra logic bằng đối tượng thay thế. TalkBack đầy đủ NOT RUN.
- Firestore Rules 25/25, handler 6/6, Functions Emulator 2/2, Safe Browsing dùng mạng giả lập 7/7 PASS. Python 3/3 PASS. Xem SECURITY_TEST_REPORT.md, DATABASE_TEST_REPORT.md và SMS_EXPERIMENT.md.
- Gemini thật NOT RUN theo phân công. Hồi quy bằng mock và cache. Gửi FCM thật, đánh giá phần cứng, ký phát hành và kiểm tra API Safe Browsing thật BLOCKED. Không thấy thiết bị vật lý có quyền ADB. Không quan sát sự kiện am_crash hoặc am_anr của ứng dụng trong bộ đệm AVD ở các mốc kiểm tra. Đây không phải cam kết không có lỗi ở mọi tình huống.

## Đo AVD

Android API 36, 1080 × 2400, 420 dpi, chữ 100%, ngoại tuyến. Kiểm tra SHA của bản cài. Sau một lần chạy trước, đo TotalTime của am start -W -S, chỉ lấy LaunchState COLD. Cloud đo 0.6 rồi đến 0.7, không đảo thứ tự, không mở hộp thoại nhà cung cấp. Lấy một mẫu PSS bằng dumpsys meminfo sau mỗi loạt.

| APK | 5 lần COLD (ms) | Trung vị (ms) | PSS (kB) | Byte |
|---|---|---:|---:|---:|
| Cloud 0.6 | 3104, 3056, 4395, 2974, 3081 | 3081 | 139578 | 92778430 |
| Cloud 0.7 | 3074, 3287, 3184, 3046, 3472 | 3184 | 143025 | 94538187 |
| Guest 0.7 | 5614, 5271, 3795, 3949, 3593 | 3949 | 138623 | 92808706 |

Cloud tăng 1.759.757 byte và trung vị quan sát tăng 103 ms. Chưa thể kết luận phần nào gây ra chênh lệch. Hai lượt Guest OCR có resultMs 7870 và 4727, observedLoadingMs 7861 và 4087. Chưa đo riêng chi phí giải mã hoặc suy luận, chưa có bằng chứng cải thiện. Kiểm tra mã cho thấy không thêm khởi tạo SDK đăng nhập vào luồng Guest, Facebook được khởi tạo theo thao tác. Chưa ghi trace main thread. Truy vấn Room và lược đồ giữ nguyên.

Bộ 48 mẫu ở ngưỡng 35 có TP 22, FP 2, TN 22, FN 2. Precision, recall và F1 đều 91,7%. U10 (35) và U11 (45) báo nhầm do tệp APK và tín hiệu thương hiệu. U18 (0) và U20 (15) bỏ sót vì đường dẫn xác nhận thiếu bối cảnh và URL rút gọn che đích. Không chỉnh ngưỡng 35/70 theo bộ hồi quy.

---

# Nghiệm thu nội bộ ScamShield VN 0.6 · 24/12/2026

Cơ sở 6f4d620, thay đổi ứng dụng đến c2b0586. Chỉ các kiểm tra đã quan sát mới có nhãn PASS. Bộ dữ liệu minh họa tổng hợp. Xem DATABASE_TEST_REPORT.md và SECURITY_TEST_REPORT.md để kiểm tra giới hạn từng phép thử.

| Hạng mục | Trạng thái | Kết quả |
|---|---|---|
| Gradle offline | PASS | Guest, Demo, Cloud Debug và Cloud Release. 111/111 JVM mỗi cấu hình, không cộng thành 444 ca khác nhau. XML tổng hợp trong JVM.csv của gói bàn giao. |
| Lint | PASS | 0 lỗi. 4 cảnh báo mỗi Debug và 3 ở Release. Không đổi thư viện chỉ để hết cảnh báo. |
| Đóng gói | PASS | APK 0.6 code 5, ba Debug cài đúng SHA-256. Release xác nhận chưa ký. Không có lớp probe Cloud trong APK chính. |
| Guest | PASS | Instrumentation 21/21. Mẫu 80 điểm, giải thích cục bộ và không có Gemini trên giao diện. |
| Demo | PASS | 28/28 và 1/1 ca chạy lại khi từ chối quyền. Mô phỏng AI được gắn nhãn. |
| Cloud Debug ngoại tuyến | PASS | Ca giao diện chấm 80 và yêu cầu xác minh. Không nhập tài khoản. |
| Firestore, FCM giả lập, Functions | PASS | 24/24 Rules, 5/5 handler, 2 kiểm tra Functions cục bộ. |
| Gemini thật | BLOCKED | Chưa xác nhận điều kiện và phiên thử. Chỉ công nhận nguồn FRESH, loại ROOM và SHARED. Probe đã biên dịch, chưa chạy. |
| Hai tài khoản Cloud thật, FCM nền | NOT RUN | Chỉ dùng Auth, Firestore và Functions Emulator để kiểm thử dịch vụ. Không có máy chủ FCM được duyệt. |
| Thiết bị vật lý, Release ký chính thức | BLOCKED | Thiếu phần cứng ADB được cấp quyền và khóa phát hành. |
| Safe Browsing và LiteRT trong APK | NOT RUN | Chưa tích hợp. Thiếu máy chủ giữ khóa phù hợp và bộ nhãn riêng cho gian lận. |
| TalkBack, chữ lớn, tối, camera vật lý | NOT RUN | Ảnh minh họa đánh số trong bộ cũ là chứng cứ 0.5. Không gọi đây là kết quả hồi quy trên 0.6. |

## Hiệu năng

AVD API 36, 1080 × 2400, 420 dpi, chữ 100%, không có mạng mặc định, Guest Debug. Cài lại giữ dữ liệu, kiểm tra SHA từng lượt rồi đọc LaunchState và TotalTime của am start -W -S. Hai bản 0.5 cài xen kẽ. Bản 0.6 đo sau bằng cùng thủ tục. Một lượt mở ấm, nóng, chia sẻ hai ảnh và một mẫu PSS mỗi bản.

| APK | COLD 5 lần (ms) | Trung vị | WARM | HOT | Chờ giao diện OCR lần đầu / thay ảnh (ms) | PSS (kB) |
|---|---|---:|---:|---:|---|---:|
| 9a79099 | 5747, 5542, 4558, 6301, 4732 | 5542 | 2549 | 3152 | 18497 / 11726 | 135090 |
| 6f4d620 | 4797, 4839, 4569, 5031, 4657 | 4797 | 1939 | 657 | 17560 / 12003 | 135830 |
| 0.6 | 4693, 4788, 4848, 5254, 4967 | 4848 | 1955 | 348 | 17895 / 11679 | 136752 |

Không tái hiện mức tăng cũ 2976 → 6072 ms. Chênh 51 ms không đủ chứng minh thay đổi hiệu năng. Guest không cần Firebase và không tải Gemini. Room chỉ đọc một bản ghi gần nhất cho trang chủ. Không quy độ trễ cho các thành phần này khi chưa có trace. Cần đo trên máy thật, cố định trạng thái biên dịch, tách thời gian giải mã ảnh, ML Kit và hiển thị. Ca chia sẻ và thay ảnh đạt ở từng bản. Không thấy am_anr hoặc am_crash của vn.scamshield trong các lần kiểm tra bộ đệm sự kiện. Có sự cố SystemUI khi khởi động AVD trước đợt thử, không gán cho ứng dụng.

## Bộ luật

Không thay ngưỡng 35 và 70. Đã bổ sung tình huống đăng nhập, QR và miền quốc tế. Trên 48 ca hồi quy phát triển, TP 22, FP 2, TN 22, FN 2. Precision, recall và F1 đều 91,7%. Không suy rộng ra tỷ lệ phát hiện thực tế hoặc xác suất. U10 báo nhầm vì tệp APK nội bộ giả định đạt 35. U11 báo nhầm vì tên gần thương hiệu đạt 45. U18 bỏ sót vì /confirm và tên miền trung tính đạt 0. U20 bỏ sót vì chỉ có dấu hiệu rút gọn đạt 15. Không mở trang đích để kiểm chứng. Xem SMS_EXPERIMENT.md để so sánh nghiên cứu riêng với nhãn gộp khác mục tiêu.

---

## Mốc trước · không cộng vào số liệu 0.6

# Nghiệm thu ScamShield VN 0.5 · Nhóm 11 · 24/12/2026

Mã ứng dụng `be3adfa9b2ed8752b7f2a8cf9ec8e8f2f80a72aa`, mốc đối chứng `9a79099`. Windows, JDK 25, Java đích 17, Gradle Wrapper 9.6.0 offline, AGP 9.4.1, minSdk 26, compileSdk và targetSdk 37. Dữ liệu tổng hợp. Không chạy Gemini, không thay đổi dịch vụ thật.

PASS dùng cho tiêu chí đã quan sát đạt. FAIL dùng khi kết quả trái tiêu chí. BLOCKED là thiếu điều kiện thực hiện. NOT RUN là chưa thực hiện trong đợt này. Các lượt thử lại không cộng thành ca mới.

## Vấn đề và kiểm chứng

| Ưu tiên | Vấn đề | Thay đổi và bằng chứng |
|---|---|---|
| Cao | Thiếu yêu cầu “mã xác nhận”, ngắt câu ở dấu hai chấm | Hồi quy JVM cho câu tự xưng công an 55 điểm, xin OTP sau dấu hai chấm 40 điểm và phủ định. |
| Cao | Tên miền ngoài miền chuẩn có thương hiệu, đường dẫn đăng nhập được qua bước xem trước QR | Kết hợp máy chủ và đường dẫn, ca mẫu đạt 45 và không đề nghị mở. Không tải trang đích. |
| Trung bình | Lẫn số tài khoản với số di động | Nhận nhãn STK, chữ hoa có dấu, nhóm số và loại trường hợp mơ hồ trước khi tạo khóa. Xem FinalSignalsTest. |
| Trung bình | Màn hình Guest gợi chức năng cần Firebase, LOW có tín hiệu dễ gây chủ quan | Tách Guest, ẩn thao tác không khả dụng, đổi nhãn theo tín hiệu. AVD với URL 30 điểm hiện “Mức thấp · Cần lưu ý”. |
| Trung bình | Ảnh chậm, thay ảnh hoặc hủy có thể để lại tác vụ cũ | Hủy từ giao diện, giới hạn 60 giây và nhập tay khi quá hạn. Kiểm tra JVM dùng đồng hồ ảo, AVD kiểm tra hủy và thay ảnh. Không đảm bảo dừng tức thời I/O hoặc tác vụ native. |
| Trung bình | Nhập quá dài, quyền đã từ chối và dữ liệu dùng chung khó nhận biết | Ngăn phân tích nhầm nội dung cũ, giải thích quyền camera và lịch sử. Kiểm tra AVD với cỡ chữ 100% và 180%. |
| Cần theo dõi | Mở lạnh chậm trên AVD ở đợt cuối | Số đo dưới đây. Chưa xác định nguyên nhân, chưa xác nhận đạt mục tiêu hiệu năng trên điện thoại. |

## Biên dịch và kiểm thử tự động

| Cấu hình | Build | JVM | Bỏ qua | Lint lỗi / cảnh báo | Kiểm tra APK |
|---|---|---|---:|---:|---|
| Guest Debug | PASS | PASS 95/95 | 0 | 0 / 17 | PASS ký Debug, cài và băm |
| Demo Debug | PASS | PASS 95/95 | 0 | 0 / 17 | PASS ký Debug, cài và băm |
| Cloud Debug | PASS | PASS 95/95 | 0 | 0 / 17 | PASS ký Debug, cài và băm |
| Cloud Release | PASS | PASS 95/95 | 0 | 0 / 3 | PASS kiểm tra tĩnh bản chưa ký, BLOCKED cài đặt |

Bốn cấu hình chạy cùng bộ 95 ca, không phải 380 kịch bản độc lập. Cảnh báo Lint liên quan phiên bản. Tệp JVM.csv trong bộ nộp tóm tắt XML theo lớp, không chứa output của bài thử. So tên gói và SHA-256 với APK_MANIFEST.md. Đã dùng aapt, apksigner, tools/qa/verify_apks.py và băm lại tệp cài trên AVD. Không có khóa ký phát hành chính thức.

Lệnh tái lập từ thư mục gốc với bộ nhớ đệm đủ phụ thuộc. Thay MODE lần lượt bằng guest, demo và cloud. Lưu APK và kết quả trước khi đổi chế độ. Cloud cần cấu hình cục bộ hợp lệ.

```powershell
.\gradlew.bat --offline -PfirebaseMode=MODE -PgeminiReady=false :app:assembleDebug :app:assembleDebugAndroidTest :app:testDebugUnitTest --rerun :app:lintDebug
.\gradlew.bat --offline -PfirebaseMode=cloud -PgeminiReady=false :app:assembleRelease :app:lintRelease
.\gradlew.bat --offline -PfirebaseMode=cloud -PgeminiReady=false -Pandroid.onlyEnableUnitTestForTheTestedBuildType=false :app:testReleaseUnitTest --rerun
```

## Android API 36 và Firebase Emulator

| Kiểm tra | Kết quả | Bằng chứng và phạm vi |
|---|---|---|
| Guest không mạng | PASS 19/19, 28,884 s | AndroidJUnitRunner. OCR 7, Room 4 gồm migration, chia sẻ 3, QR 3 và dữ liệu hồi quy 2. |
| Demo | PASS 25/25, 39,648 s | 19 ca chung và 6 ca Firebase cục bộ. Đăng nhập, thay phiên, kết nối lại, phiếu cộng đồng, liên kết và cảnh báo qua SDK, repository và ViewModel. |
| Từ chối thông báo | PASS 1/1, 2,048 s | Chạy riêng trên Demo. Không chứng minh FCM nền. |
| Firestore Rules | PASS 18/18 | Dự án demo-scamshield-vn. Phân quyền, giao dịch, chống trùng và đồng thuận. Không triển khai Rules. |
| FCM giả lập | PASS 3/3 | Hàm gửi thay thế, không gửi tới thiết bị thật. |
| Giao diện | PASS các thao tác đã liệt kê | SMS mẫu 80, URL 30, giải thích, Back, trường rỗng, URL sai, SMS 5.000/5.001 ký tự, Guest, email trống trong Demo, lọc lịch sử, hủy xóa, trả lời và chuyển câu luyện tập. |
| Chọn và chia sẻ ảnh | PASS khi có quyền | Photo Picker gợi ý 100.000 đ, đối chiếu 90.000 đ lệch 10.000 đ. Lượt ADB đầu không đọc được URI, gửi lại với quyền đọc đạt. Hủy OCR trở về màn chọn ảnh. |
| Camera và giao diện thích ứng | PASS giới hạn trên AVD | Từ chối, mở Cài đặt, quay lại, cấp quyền nhưng thiếu ống kính có trạng thái thử lại. Kiểm tra tối 840×1680 chữ 180% có cuộn và sáng 1600×2100. Dò nhãn khi cửa sổ hệ thống che ứng dụng được thực hiện lại sau khi trở về đúng màn hình. |
| Crash và ANR | PASS trong cửa sổ quan sát | Không thấy am_crash, am_anr hay dòng crash gắn với ứng dụng trong bộ đệm cuối phiên. Không có kiểm thử tải kéo dài. |
| Điện thoại, camera thật, hai máy và TalkBack trên máy thật | BLOCKED | ADB không có điện thoại được cấp quyền. Chưa kiểm tra tiêu cự, góc nghiêng, ánh sáng và thông báo của từng hãng. |
| Cloud thật, FCM nền, hết hạn OCR 60 giây trên máy và tải dài hạn | NOT RUN | Không chạy tài khoản production, không deploy hoặc ghi dữ liệu. Kết quả Cloud trước đây thuộc đợt PR #5. |

## Hiệu năng Guest Debug ngoại tuyến

Cùng cấu hình AVD API 36, 1080×2400, 420 dpi, chữ 100%. Dùng LaunchState và TotalTime của `adb shell am start -W`. Hai phiên cách nhau vài giờ, tải máy chủ không được kiểm soát hoàn toàn.

| Chỉ số | 9a79099 | be3adfa |
|---|---:|---:|
| COLD, 5 lượt (ms) | 3711, 3241, 2627, 2923, 2976 | 6072, 6473, 7598, 4915, 4745 |
| Trung vị COLD (ms) | 2976 | 6072 |
| WARM, 1 lượt (ms) | 759 | 896 |
| HOT, 1 lượt (ms) | 109 | 159 |
| PSS sau mở ấm (kB) | 137329 | 132105 |
| Quan sát trạng thái đọc ảnh đầu / thay ảnh (ms) | 5578 / 3728 | 4377 / 3402 |

Trung vị mở lạnh tăng 3096 ms. Không quy chênh lệch cho một sửa đổi cụ thể. Thời gian thấy nhãn đang đọc gồm cả giao diện, nạp thư viện và đồng bộ kiểm thử. Chưa chứng minh OCR nhanh hơn hoặc giảm tiêu thụ bộ nhớ. Cần đo xen kẽ hai APK và thu trace trên phần cứng trước khi phát hành.

## Bộ hồi quy 48 mẫu

Với `app/src/test/resources/evaluation/rule-engine-v1.tsv`, mỗi loại có 12 mẫu rủi ro và 12 mẫu lành tính. Dương tính khi điểm cục bộ từ 35. Mức HIGH từ 70. Mỗi mã tín hiệu cộng một lần và điểm tối đa 100. Không tra phiếu cộng đồng trong phép đo.

| Loại | TP | FP | TN | FN | Precision | Recall | F1 |
|---|---:|---:|---:|---:|---:|---:|---:|
| SMS | 12 | 0 | 12 | 0 | 100% | 100% | 100% |
| URL | 10 | 2 | 10 | 2 | 83,3% | 83,3% | 83,3% |
| Chung | 22 | 2 | 22 | 2 | 91,7% | 91,7% | 91,7% |

FAIL theo nhãn kịch bản ở bốn URL. U10 (35) là APK nội bộ giả định và U11 (45) là tên miền gần thương hiệu, bị cảnh báo nhầm. U18 (0) có đường dẫn /confirm chung chung và U20 (15) rút gọn che trang đích, bị bỏ sót. Các bài kiểm tra hồi quy xác nhận đúng hành vi đã biết. Không thêm ngoại lệ riêng cho bốn mẫu. Điểm luật không phải xác suất và F1 trên tập phát triển không đại diện cho tỷ lệ phát hiện ngoài thực tế.

---

## Nghiệm thu PR #5 trên nhánh tích hợp

| Bộ test | Baseline 51ca2bd | Đợt hiện tại | Môi trường |
|---|---|---|---|
| testDebugUnitTest | 82/82 | 86/86 mỗi Guest, Demo, Cloud, 0 skip | JVM, có giải thích cục bộ, kiểm tra hủy và fallback |
| testReleaseUnitTest | Chưa ghi nhận | Cloud Release 86/86, 0 skip, bật riêng thành phần test theo [AGP](https://developer.android.com/build/releases/agp-9-0-0-release-notes) | JVM, không phải bản ký trên máy thật |
| Rule Engine | F1 91,7% | F1 91,7%, không đổi bộ 48 mẫu | Hồi quy đã biết, không suy ra tỷ lệ thực tế |
| Guest Android | 19/19 | 19/19, 77,539 s ở kích thước gốc sau sửa đồng bộ test | AVD 36 offline, 7 OCR, 4 Room gồm migration, 3 QR, 3 Share, 2 fixture |
| Demo Android | 25/25 | 25/25 trong 83,291 s | AVD 36 và Auth + Firestore Emulator |
| Từ chối thông báo | 1/1 | 1/1 trong 2,945 s | Chạy riêng, khôi phục quyền |
| Rules | 18/18 | 18/18 | Emulator, 0 skip |
| Backend | 3/3 | 3/3 | Emulator, gửi FCM mock, 0 skip |
| CloudPairTest | 1/1 | 1/1 | Auth và Firestore thật, AVD, không ghi phiếu công khai |
| CloudLogoutTest | 1/1 | 1/1 | Tiến trình mới, phiên trống |
| Lint | 17 Debug, 3 Release | 0 lỗi, 17 Debug mỗi chế độ, 3 Cloud Release | Cảnh báo phiên bản, không tắt Lint |

Bản phát hành dùng nguồn ứng dụng fcaba0a. Xem [chi tiết các lần không đạt và chạy lại](../PROGRESS.md), [APK](../APK_MANIFEST.md), [ma trận yêu cầu](../REPORT_INPUT_INDEX.md). Không gửi yêu cầu Gemini, không deploy. Không có điện thoại được ADB cấp quyền. Kiểm tra nhãn UI Automator trên hai cấu hình không thay thế TalkBack. Chưa test trực tiếp ống kính, cold start Release, FCM nền hay Play Integrity trên APK sideload. Không có kiểm thử áp lực dài hạn.

Guest Debug trên AVD 36 1080×2400 báo COLD 5.110, 5.619, 5.406 ms, HOT 740 ms, WARM 1.016 ms. PSS sau WARM 133.715 kB. Đã có ANR lúc AVD khởi động và 3 lần hụt deadline chia sẻ ảnh ở độ phân giải gốc trước khi điều chỉnh test. Ca đầu đo được 21.406 ms quan sát thấy trạng thái đang đọc. Đây là độ trễ cần kiểm tra trên phần cứng, không phải kết quả tối ưu. Có ghi nhận tốc độ thấp hơn baseline, chưa kiểm soát được khác biệt tải máy. Các mốc còn lại dưới đây là lịch sử.

## Kiểm tra kỹ thuật sau f409ef7

### QA cục bộ và lint

Chạy Gradle trên Windows với cache riêng, một worker. Sau thay đổi EXIF, Guest, Demo và Cloud đều qua assembleDebug, assembleDebugAndroidTest, 82/82 testDebugUnitTest, lintDebug 0 lỗi và 17 cảnh báo. QA Cloud có cờ Gemini cũng build và qua 82/82 JVM. assembleRelease và lintRelease của Cloud thường thành công, 0 lỗi và 3 cảnh báo. Không cộng dồn số lần chạy lại. Ba cảnh báo Release là phiên bản Compose plugin, coroutines-play-services và serialization-json. Đã kiểm tra package, chữ ký, provider, tài nguyên Firebase, chính sách mạng và SHA-256, xem RELEASE_GUIDE.md.

- 18/18 Rules qua Auth và Firestore Emulator, gồm tranh chấp ghi, cooldown, mạo danh, báo cáo chéo tài khoản, giới hạn truy vấn, quyền đối với lời mời và cảnh báo sau hủy. Backend 3/3 dùng giao dịch Emulator và mô phỏng gửi. Không deploy Functions hoặc gửi FCM.
- JVM thêm 12 ca trong GeminiRequestTest, SignalContextTest và SessionLifecycleTest. Đo luật trên [48 mẫu cũ](RULE_ENGINE_EVALUATION.md) và [597 SMS được cấp phép](SMS_EXPERIMENT.md). Hai bộ khác nhãn và phạm vi, không cộng gộp.
- Lint ban đầu của đợt này có 18 cảnh báo Debug và 4 Release. ExifInterface 1.3.2 xử lý dữ liệu từ nguồn bên ngoài. [AndroidX](https://developer.android.com/jetpack/androidx/releases/exifinterface) ghi nhận sửa vòng lặp skipBytes từ 1.3.3 và tiếp tục đọc sau offset IFD lỗi từ 1.3.7. Đã nâng riêng lên 1.4.2 và thêm kiểm thử JPEG EXIF xoay 90 độ. Không khẳng định đã tái hiện lỗi treo trên 1.3.2.
- Cảnh báo còn lại liên quan AGP, Google Services, CameraX, Room, Compose, Activity, Navigation, Lifecycle, Firebase BoM, coroutine và JSON. Không thay phiên bản chỉ theo gợi ý Lint. Ưu tiên kiểm thử tương thích SDK, KSP, camera và Auth trong đợt nâng cấp riêng. Không tắt lint hoặc thêm baseline.

### Android sau cập nhật EXIF · mã ứng dụng d296083

| Môi trường | Kết quả | Phạm vi |
|---|---|---|
| Guest Debug, AVD 36, không có mạng mặc định trước và sau lượt chạy | 19/19 trong 48,828 s | 7 OCR, 4 Room gồm migration 1 → 2, 3 QR, 3 Share, 2 hồi quy fixture. Ca JPEG EXIF mới kiểm tra xoay 90°, đọc nguồn một lần và không tự suy ra tiền trên ảnh trống |
| Demo Debug, AVD 36, dự án demo-scamshield-vn | 25/25 trong 50,853 s | Gồm 6 ca Firebase trên Auth và Firestore Emulator. Không ghi báo cáo thử lên cloud |
| Demo từ chối quyền thông báo | 1/1 trong 2,203 s | Chạy riêng với trạng thái quyền khác |

Đối chiếu ảnh trang chủ Guest trước và sau chỉnh sửa. Với 840 × 1680 px, mật độ 420 dpi, chữ 180% và nền tối, tên ứng dụng đã nằm gọn một dòng, nút tài khoản xuống dòng riêng, các thẻ xếp dọc và nhãn điều hướng hai dòng căn giữa. Với 1600 × 2100 px, chữ 100% và nền sáng, hai cột thẻ thẳng hàng. Đã trả kích thước, cỡ chữ và chế độ sáng về cấu hình đầu. Chưa kiểm tra trực quan từng màn hình, TalkBack hay camera vật lý.

### Số đo khởi động Guest Debug

Trên ScamShield_AppCheck_API_36, Android báo RAM 2.532.304 kB. Dùng adb shell am start -W, lấy TotalTime theo LaunchState, kiểm tra focus ở MainActivity. Ba lần COLD với -S là 2.910, 2.590 và 2.603 ms, trung vị **2.603 ms**. Một lần HOT sau Home là 191 ms. Lệnh đầu định đo WARM không trả về thời gian và đang ở launcher nên loại. Tạo lại task bằng -f 0x10008000 cho một lần WARM 1.024 ms. Sau 3 giây, dumpsys meminfo ở trang chủ báo PSS 130.678 kB và RSS 149.952 kB. Có áp lực bộ nhớ và hoán trang trên AVD. Các số trên chỉ dùng làm mốc Debug, chưa có dữ liệu để kết luận tăng tốc, loại trừ rò bộ nhớ hay dự đoán Release trên điện thoại.

### Gemini và App Check

Xác minh đúng Android package, SDK Firebase AI 17.5.0 trong BoM 34.5.0, Debug App Check 19.0.1 và Gemini Developer API. Một đăng ký AVD còn tồn tại. AI Logic ENFORCED. So sánh 74c8be8 tới f409ef7 bằng git diff cho thấy mã khởi tạo, model, prompt, schema và provider không đổi. Gradle chỉ thêm coroutines-test cho unit test. 95d1f9f thay quyền mở QR và xác nhận HIGH, ae2c809 phân loại lỗi. Không có bằng chứng hai commit làm hỏng dịch vụ. Cũng không thể quy kết hai lần lỗi cũ cho thanh toán hay tình trạng quá tải.

Kiểm tra bytecode APIControllerKt.validateResponse trong AAR hiện tại bằng javap. Với nhánh lỗi máy chủ mặc định, SDK đưa GRpcError.message vào ServerException và không giữ mã HTTP trong ngoại lệ. Các nhãn dưới đây đến từ danh sách từ khóa cho phép, không phải bản ghi HTTP. Không gán 503 hay 403 khi không có bằng chứng. Không thu gói tin, in prompt, mã xác thực hay phản hồi. Phiên thử đầu bị gián đoạn trước khi có số đo, không tính là phản hồi. Các lần đo độc lập từ CloudGeminiProbeTest với gemini-3.5-flash-lite, sau khi qua bước lấy chứng thực trên AVD API 36, không dùng tự thử lại.

| Nội dung | Độ trễ đoạn gọi SDK | Kết quả |
|---|---:|---|
| Yêu cầu trả lời OK | 3.754 ms | ServerException, bộ lọc chỉ tìm mã số hoặc tên trạng thái in hoa, không thấy mã |
| Prompt từ luật và JSON bốn trường | 3.180 ms | ServerException, không có mã HTTP quan sát được |
| Tối giản, bổ sung bộ lọc từ khóa | 4.696 ms | ServerException, thông điệp chứa unavailable và billing, không phân biệt hoa thường |

**0/3 lần đo có phản hồi sử dụng được.** Dữ liệu không chứng minh mã HTTP, nguyên nhân chi tiết ở máy chủ hay trạng thái eligibility cụ thể. Cả yêu cầu tối giản cũng lỗi, trước giới hạn 25 giây và trước khi kiểm tra JSON. Giữ responseSchema bốn chuỗi, maxOutputTokens 1024. SDK có thinkingBudget và includeThoughts nhưng không có thinkingLevel phù hợp để tinh chỉnh dòng model này. Không đổi SDK hoặc đặt ngân sách suy luận bằng phỏng đoán. Xem [thinking](https://firebase.google.com/docs/ai-logic/thinking) và [mã lỗi](https://firebase.google.com/docs/ai-logic/error-codes).

Sau khi gặp dấu hiệu liên quan billing đã dừng yêu cầu ngoài. Không dùng model khác để tránh hạn chế. Kiểm tra [điều kiện free tier](https://ai.google.dev/gemini-api/docs/troubleshooting#free-tier-unavailable) trước khi chạy lại. Bản cuối kiểm thử xử lý điều kiện này bằng ngoại lệ tổng hợp trên JVM, chưa nghiệm thu lại với Gemini thật. Với lỗi tạm thời đủ rõ, mã mới chờ ngẫu nhiên, không quá hai lần thử lại, cho phép hủy và dùng chung deadline. Không tự thử lại khi gặp từ khóa hạn chế gói, quyền, quota, dữ liệu sai hoặc khi người dùng hủy. Tài liệu dưới đây về phiên đầu được giữ để đối chiếu.

### Cloud E2E

**Bản cuối** dùng APK ứng dụng Cloud QA d296083 và APK instrumentation 298a1ff. CloudPairTest **1/1** với Auth và Firestore thật trên AVD. Đã xác minh đủ các mốc phân quyền, tra cứu, kết nối lại, liên kết, HIGH, chống trùng, thông báo, đăng xuất, đánh dấu đã đọc, hủy liên kết và chặn truy cập sau hủy. Đã kiểm tra thu hồi hai tài khoản tạm và hai tài liệu còn lại của lượt này. CloudLogoutTest **1/1** trong tiến trình mới. Không chạy lại Gemini trong bộ này. Không ghi báo cáo cộng đồng lên production. Chỉ nghiệm thu luồng ghi báo cáo qua Emulator. Không cố tình làm cạn hạn mức.

Trong lần chạy lại ban đầu, điều kiện không có người đăng nhập chặn test trước khi đăng ký. Xác minh trên AVD chỉ thấy phiên QA tổng hợp đã thu hồi. Sau khi đăng xuất rồi chạy lại, CloudPairTest cũ qua nhưng mở app vẫn thấy phiên cũ. Đăng xuất từ UI, về Home và khởi động nguội cho kết quả đúng. Việc kết thúc tiến trình instrumentation ngay sau signOut có thể xảy ra trước khi ghi trạng thái xong. Chưa chứng minh nguyên nhân bên trong SDK. Đã bổ sung vòng đời Activity thực khi dọn test và kiểm tra riêng ở tiến trình kế tiếp. Không tự đăng xuất phiên lạ, không gỡ app hoặc xóa dữ liệu AVD. Sau lượt cuối, xác minh lại billingEnabled=false, freeTier=true, một đăng ký App Check và AI Logic ENFORCED.

**Lượt trước khi đóng gói** được giữ để đối chiếu.

CloudPairTest qua 1/1 trên bản có sửa vòng đời phiên. Hai tài khoản tạm độc lập, không phát thư thật. Tài khoản được đánh dấu verified bằng công cụ quản trị riêng. Đã kiểm tra guest và chưa xác minh bị từ chối, đăng ký và đổi phiên, tra cứu mục .invalid trống, offline rồi reconnect, liên kết hai chiều, HIGH, chặn trùng, thông báo cục bộ, đăng xuất và thu hồi thông báo, đọc và hủy liên kết, từ chối sau hủy. Xác minh đã thu hồi đúng hai tài khoản và hai tài liệu còn lại. Không gửi báo cáo vào cộng đồng thật. Chạy trước thay đổi bố cục, phân loại billing và chính sách mạng cuối.

## App Check và Gemini · 23/12/2026

Máy thử riêng ScamShield AppCheck API 36, vn.scamshield, không đăng nhập. Dùng tin nhắn mẫu, chỉ chuyển loại, điểm, mức và mã luật cho Gemini Developer API qua Firebase AI Logic. Model gemini-3.5-flash-lite. Không có dữ liệu tài chính. Chỉ lưu kết quả kiểm tra, không lưu giá trị mã debug hoặc văn bản AI.

| Phạm vi | Kết quả thực tế |
|---|---|
| Cấu hình | Spark, billingEnabled=false, freeTier=true, AI Logic ENFORCED. Một đăng ký debug qua API App Check. Không đổi Firestore Rules. Debug dùng Debug Provider, Release dùng Play Integrity |
| Mốc 74c8be8 | Một lần kiểm thử giao diện bằng ADB thành công với dịch vụ thật. Thấy Tóm tắt, Dấu hiệu, Lý do và Khuyến nghị. Điểm trước và sau là 80/100 |
| Mốc 95d1f9f của Sơn | 68/68 JVM ở Cloud QA. Lượt Android đầu thiếu nhãn. Sau bổ sung kiểm tra trạng thái lỗi, phát hiện ứng dụng về lời giải thích tại máy. Chẩn đoán có ServerException với UNAVAILABLE. Không suy diễn nguyên nhân từ lỗi đầu tiên. Đã bỏ mã chẩn đoán tạm |
| Bản sửa ae2c809 | Cloud Debug QA build thành công, 70/70 JVM, lint 0 lỗi và 18 cảnh báo. Hai ca mới kiểm tra lỗi SDK lồng nhau, không tự thử lại, không lộ nội dung lỗi. Thiết bị không có mạng mặc định hiển thị Mất kết nối, vẫn có giải thích tại máy, điểm 80/100 không đổi. Đã khôi phục mạng |
| Kiểm thử trực tuyến sau sửa | Lượt đầu CloudGeminiTest trên ae2c809 lấy được chứng thực App Check nhưng **không đạt** bước bốn mục. Thông báo mới đã chỉ đúng nhóm lỗi dịch vụ. Không xem việc ứng dụng giữ phần giải thích cục bộ là một lần Gemini trả lời thành công |
| Kiểm tra lại sau khởi động AVD | Vẫn đúng một đăng ký App Check. Lượt thử thứ hai trên ae2c809 qua bước lấy chứng thực và cũng gặp lỗi dịch vụ. Tổng CloudGeminiTest trên bản sửa **0/2**. Dừng yêu cầu trực tuyến. Giữ giải thích cục bộ làm phương án trình diễn chính |
| Local Emulator Suite | Chạy lại 18/18 Firestore Rules và 3/3 backend bằng demo-scamshield-vn. Không gửi FCM thật |

### Build chuẩn từ ae2c809

Trên AVD API 36 sau khi khởi động lại, Guest **18/18** trong 50,859 giây, không có mạng mặc định trước và sau. Demo **24/24** trong 47,852 giây với Auth và Firestore Emulator, thêm **1/1** trong 1,723 giây khi từ chối quyền thông báo. Các thời gian này là thời lượng bộ test, không phải tốc độ khởi động ứng dụng. Không cài đè APK Cloud chuẩn lên ứng dụng QA.

Guest, Demo và Cloud Debug đều build thành công, mỗi chế độ chạy 70/70 JVM, không bỏ qua ca nào. Không cộng gộp số lượt chạy lặp thành số ca độc lập. Cloud Release unsigned build thành công. Các APK chuẩn đều tắt Gemini, chỉ bản QA riêng có cờ geminiReady=true. Đã đối chiếu SHA-256 bản QA với APK trong máy ảo sau khi khởi động lại.

Lint của từng bản Debug có 0 lỗi và 18 cảnh báo phiên bản. Bản Cloud Debug gồm một AndroidGradlePluginVersion, 13 GradleDependency và bốn NewerVersionAvailable. Lint Release có 0 lỗi và bốn cảnh báo phiên bản. Giữ nguyên toolchain và dependency đã thử. Không tắt lint. Kiểm tra aapt, apksigner và [SHA-256](RELEASE_GUIDE.md) cho cả bốn APK. Chưa có benchmark mới trên điện thoại vật lý.

Chạy lại có chủ đích theo [hướng dẫn QA](MANUAL_SETUP.md), chỉ khi Spark, quota và enforcement còn phù hợp. Không chạy vòng lặp. [Hướng dẫn của Google về lỗi dịch vụ](https://ai.google.dev/gemini-api/docs/troubleshooting) khuyến nghị giãn thời gian giữa các lần thử lại. Chưa kiểm thử Play Integrity trên bản phát hành, điện thoại thật hay push nền. Không chạy lại kịch bản tạo hai tài khoản cloud trong phiên này. Kết quả của nó được lưu theo ngày bên dưới.

## Mốc cũ ngày 22/12/2026

Source **e66b8be** trên integration/final-scamshield-vn. Các con số dưới đây thay thế kết quả bản 0.3. Không thay đổi app hoặc Gradle sau khi kiểm thử.

| Phép thử | Kết quả cuối | Môi trường |
|---|---|---|
| :app:assembleDebug, :app:testDebugUnitTest và :app:lintDebug | Thành công, **63/63** JVM và 0 lỗi, 17 cảnh báo cho mỗi chế độ | Guest, Demo và Cloud, AGP 9.4.1, Gradle 9.6.0 |
| :app:assembleRelease và :app:lintRelease | Thành công, 0 lỗi, 17 cảnh báo. Release chưa ký | Cloud, cờ Gemini và push tắt |
| :app:assembleDebugAndroidTest và AndroidJUnitRunner | Guest 18/18 ngoại tuyến trong 34,46 giây. Demo **24/24** trong 40,692 giây, chạy riêng thêm 1/1 khi từ chối thông báo | Medium Phone API 36, Auth + Firestore Emulator cho Demo |
| CloudPairTest | **1/1** qua tất cả mốc, bỏ mạng SDK và kết nối lại, HIGH, quyền, chặn trùng, thông báo và hủy liên kết | Android SDK trên AVD với Auth và Firestore thật |
| Firestore Rules | **18/18** | Local Emulator Suite, không deploy |
| Backend push | **3/3** | Logic và giao dịch emulator, thay thế thao tác gửi FCM |

Các cảnh báo lint là 1 AndroidGradlePluginVersion, 13 GradleDependency, 3 NewerVersionAvailable. Máy có thêm metadata phiên bản kotlinx-serialization-json sau lần build online, nên số cảnh báo bản Guest và Demo cuối tăng từ 16 lên 17. Không đổi toolchain hoặc tắt kiểm tra. Không chạy testReleaseUnitTest.

Trong cloud, tạo mới hai danh tính @example.test và kiểm soát cờ xác minh bằng IAM cho đúng cặp mới. Guest bị từ chối. Đăng nhập lại, chuyển UID, kiểm tra tra cứu, chấp thuận hai chiều, gọi phân tích HIGH, từ chối gửi lặp, xác minh thông báo xuất hiện và bị gỡ lúc logout, đánh dấu đã đọc và chặn sau hủy liên kết. Hai tài khoản và hai tài liệu riêng còn lại đã được thu hồi, kiểm tra theo khóa. Không gửi email hay phiếu thử vào cộng đồng thật. LocalNotification.show được gọi trực tiếp với sự kiện đã kiểm tra, chưa xác minh luồng UI đồng thời hai máy.

## Hiệu năng và UI của bản tích hợp

Đo Cloud Debug trên AVD Medium Phone API 36 đã đăng xuất, 2 lõi và RAM 2.048 MiB, không chạy đồng thời Gradle. Dùng am start -W, trạng thái COLD với -S lần lượt 2.743, 2.841 và 2.768 ms. Trung vị 2.768 ms. HOT 115 ms và WARM 803 ms là một lần mỗi loại. dumpsys meminfo ghi nhận PSS 173.884 KB, RSS 294.732 KB trong một ảnh chụp. Không dùng để kết luận rò rỉ bộ nhớ, so sánh hiệu năng release hoặc dự đoán trên máy thật.

UI Automator trên Guest xác nhận Tin nhắn → Dùng mẫu → Phân tích 80/100 và giải thích cục bộ, Liên kết URL → Dùng mẫu 30/100, trả lời đúng câu đầu và sang câu 2/9. Script đầu không lấy được cây giao diện từ /dev/tty. Chuyển sang file XML riêng trên máy ảo và đọc lại thành công. Đã lặp lại ba luồng này với chế độ tối và font_scale 1.3, kiểm tra được các nhãn và chuyển bước. Đây không phải phép đo tỷ lệ tương phản. Không truy cập website. Chưa thử TalkBack hoặc toàn bộ tổ hợp kích thước màn hình.

## Ma trận nghiệm thu

Dấu — là chưa chạy hoặc không áp dụng. Không có kiểm thử điện thoại vật lý trong đợt tích hợp. Android dưới đây là AVD API 36, dùng thiết bị tạm, không có tài khoản cá nhân. Không cộng dồn số ca giữa các lần chạy lại.

| Chức năng và mã | Triển khai | JVM hoặc Guest ngoại tuyến | Demo và Emulator | Cloud thật | Việc còn lại |
|---|---|---|---|---|---|
| Rule Engine và URL · 789b26b | Có | 48 mẫu hồi quy, ngưỡng, Unicode, IDN, IPv4 | Fixture QR, HIGH | Kích hoạt HIGH qua ViewModel | Đo trên tập độc lập |
| QR · 789b26b | Có | ML Kit đọc URL, văn bản và từ chối payload sai | Fixture | — | Camera thật, kiểm tra quyền, sao chép và hộp thoại mở đích |
| SharedContent và MainActivity · e66b8be | Có | Gửi ảnh, text, URL, thay ảnh, tái tạo Activity | AndroidTest | — | Chia sẻ từ ứng dụng khác trên máy thật |
| OCR · 2f673bd, e66b8be | Có | Parser, ảnh hỏng/lớn/quá giới hạn, OCR thật, tiền và phí | AndroidTest | Không gửi | Kiểm tra thêm mẫu có quyền sử dụng |
| Room · 2f673bd | Có | Tách owner, lưu/mở lại, migration, bill | Cập nhật cùng ID sau tra cứu | — | Chưa có mã hóa DB riêng |
| Auth · b505c74 | Có | — | Đăng ký, xác minh giả lập, lỗi đăng nhập | Hai tài khoản, xác minh bằng IAM | Email thật, đặt lại mật khẩu |
| Community · b505c74, 789b26b | Có | Khóa băm, ngưỡng và chống cộng lặp | Ghi, trùng, đếm, nâng 60→70, Rules và phân trang | Tra cứu âm, đọc riêng, từ chối trái quyền | Không ghi thử vào thống kê thật |
| Family · b505c74, 47294f8 | Có | Policy | Đồng thuận, nhiều người nhận, đọc và hủy | Mời, chấp thuận, HIGH, đọc, hủy và chặn | Thử hai thiết bị vật lý |
| Cảnh báo cục bộ · 4db83f4 | Có | — | Kiểm tra quyền và logout | Đăng và gỡ khi logout qua hàm hiển thị | Không có FCM nền |
| Giải thích · 85c0492, 5a0578f | Offline có, SDK tùy chọn | Prompt, JSON, lỗi, fallback, quota và giới hạn | — | Chưa bật | Cần Console, App Check và QA với model |
| Luyện phản xạ · 198a631 | 9 câu | Chấm, khóa đáp án, khôi phục và tổng kết | — | — | Chưa có đối thoại AI |
| Safe Browsing, LiteRT và push nền | Hoãn | — | Chỉ kiểm tra backend push cục bộ | — | Xem FREE_TIER_LIMITATIONS.md |

## Nhật ký tích hợp theo trình tự mới nhất trước

### Tích hợp 0.5 · N · hồi quy sau sửa Share

Rules 18/18 và backend 3/3 trên Emulator. Lượt đầu Guest 16/18 và Demo 22/24 do hai ca lifecycle PRE_ON_CREATE. Sửa Intent xong Guest 17/18. Từ ảnh chụp AVD xác định test cuộn tới cuối trang, bỏ qua kết quả OCR. Đã cho phép cuộn ngược trong test, giữ các assertion. Guest cuối 18/18 trong 34,46 giây, không có mạng mặc định trước và sau. Gồm 6 OCR, 4 Room, 3 Share, 3 QR và 2 fixture. Guest và Demo JVM 63/63 mỗi chế độ. Lint sau build lại 0 lỗi, 17 cảnh báo phiên bản trên mỗi bản.

### Tích hợp 0.5 · G–M

Đã build Cloud Debug với geminiReady=true, 63/63 JVM. Các ca AI dùng dữ liệu giả lập và không gọi API. Kiểm tra Console và máy thật còn thiếu. Chờ ma trận APK mặc định và AVD.

### Tích hợp 0.5 · C–F

Guest ban đầu 55/55. Sau bổ sung 59/59, assembleDebug và assembleDebugAndroidTest thành công sau sửa normalizeMimeType nullable. Corpus 48 mẫu, TP 19, FP 3, TN 21, FN 5 ở ngưỡng 35. Chờ kiểm thử trên AVD.

### Tích hợp 0.5 · A–B

Đối chiếu API chỉ đọc. Android khớp, Email/Password bật, (default) asia-southeast1 freeTier true, billing false. Rules khớp SHA-256 DC7E507EC8BA7604CF25D3DE22428EFCBF1EE77E0AEAEC8A6EBEE5108913B579. AI Logic, Gemini Developer API, App Check và Functions đều tắt.

## Lưu trữ kết quả phiên 0.3 trước mã Sơn

Ngày 22/12/2026. Kiểm tra trên Windows với AGP 9.4.1, Gradle 9.6.0, compileSdk và targetSdk 37, minSdk 26. Môi trường Android là AVD Medium Phone API 36 tạm, không dùng tài khoản có sẵn. Các con số dưới đây là kết quả lần chạy riêng, không cộng dồn bản build hoặc các lần thử lại.

## Bản bàn giao

| Phạm vi | Kết quả |
|---|---|
| Guest Debug | assembleDebug, assembleDebugAndroidTest, 39/39 testDebugUnitTest, lintDebug 0 lỗi và 16 cảnh báo |
| Demo Debug | assembleDebug, assembleDebugAndroidTest, 39/39 testDebugUnitTest, lintDebug 0 lỗi và 16 cảnh báo |
| Cloud | assembleDebug và assembleRelease qua. 39/39 testDebugUnitTest. lintDebug và lintRelease mỗi bản 0 lỗi và 16 cảnh báo. Release chưa ký |
| Firestore Rules | 18/18 nhóm trên Local Emulator Suite trước deploy, gồm thêm hai báo cáo đồng thời, bộ đếm sai, truy vấn gia đình không đăng nhập và hủy liên kết cùng giao dịch với gửi cảnh báo |
| Backend | 3/3 với Firestore Emulator và hàm gửi thay thế. Không dùng FCM thật hoặc deploy Functions |
| Android Demo | 17/17 trong 73,569 giây trên API 36 với 6 LocalFirebaseTest, 2 QR, 5 OCR và 4 Room. Kiểm tra riêng quyền thông báo bị từ chối 1/1, sau đó cấp quyền rồi chạy đủ bộ |
| Android Guest | 9/9 OCR và Room trong 11,68 giây, xác minh Active default network none cả trước và sau rồi khôi phục mạng |
| Android Cloud | 1/1 CloudPairTest trên SDK Android với Firebase thật sau sửa đăng xuất. Kiểm thử giới hạn trong cặp tạm và tra cứu tổng hợp, không tạo phiếu công khai |

Task đã kiểm tra với :app:tasks --all. Mỗi chế độ chạy qua -PfirebaseMode tương ứng và cache Gradle offline. Bài riêng cloud nằm ngoài source test mặc định. Cần -PcloudQa=true để tạo APK kiểm thử riêng và mã phiên mới để chạy đúng lớp. Lần cấu hình đầu dùng thư mục Java, Kotlin tích hợp của AGP không biên dịch CloudPairTest. Đã đổi sang thư mục Kotlin và kiểm tra DEX. Kiểm tra aapt và apksigner, cờ build, checksum của các APK tại [RELEASE_GUIDE.md](RELEASE_GUIDE.md).

JVM gồm 3 BillAmounts, 9 BillParser, 5 CommunityTarget, 4 FamilyPolicy, 2 PushPolicy, 5 RuleEngine, 6 SparkTest và 5 UrlRules. Hai bài mới bao phủ giới hạn giữ các khóa đã báo, điểm biên 0/34/35/69/70/100, dữ liệu đầu vào giải thích và chặn bill. Không có đánh giá độ chính xác ML. Còn 13 GradleDependency, 2 NewerVersionAvailable, 1 AndroidGradlePluginVersion. Không tắt detector hay đổi toolchain.

ADB và UI Automator trên bản khách cuối mở hai màn phân tích, chọn mẫu và kiểm tra kết quả 80/100 cho tin nhắn và 30/100 cho URL. Đã thấy nút chọn ảnh bill. Action mở Family khi chưa đăng nhập dẫn đến yêu cầu xác minh. Lượt này không lặp lại toàn bộ thao tác Photo Picker, xem kết quả bản trước phía dưới.

## Bằng chứng cloud và phạm vi cách ly

- Chỉ phát hành Rules cho (default) tại asia-southeast1 trên scamshieldvn-mmb sau khi so khớp bản trước và diff. Tải lại và kiểm tra từng byte. Xem [sao lưu và rollback](FIREBASE_SETUP.md).
- Dùng SDK Android trên AVD mới với hai tài khoản ngẫu nhiên mỗi lượt. Đăng ký bằng SDK, kiểm tra không đăng nhập và email chưa xác minh bị từ chối. Quản trị viên chỉ đặt trạng thái email đã xác minh cho đúng cặp mới của phiên qua IAM. Không thử gửi thư, đường dẫn xác minh email thực, đặt lại mật khẩu hay tài khoản người dùng thật.
- Sau đăng nhập, tra cứu khóa ngẫu nhiên không có phiếu, đọc trang cá nhân rỗng, kiểm tra đọc chéo bị từ chối, thử ngắt và mở lại kết nối Firestore SDK. Không tạo phiếu thật vì sẽ thay đổi thống kê công khai. Tạo báo cáo, chống trùng phiếu, tăng bộ đếm, tranh chấp và lịch sử nhiều trang chỉ xác nhận bằng emulator. Không làm cạn quota thật. Kiểm tra thông báo RESOURCE_EXHAUSTED bằng lỗi SDK tạo trong test.
- A gửi lời mời, tự kích hoạt bị từ chối. B xác nhận. Cả hai thấy liên kết. ScanViewModel dùng mẫu tổng hợp và RuleEngine thật với Room trong RAM, phát HIGH qua FamilyViewModel. Quan hệ được kiểm tra trên server. Gửi trùng bị từ chối. B đánh dấu đã đọc rồi hủy. A không đọc được hộp thư của B, không thể gửi theo liên kết cũ.
- Lượt cloud đầu đã tới bước kiểm tra sau hủy nhưng hết thời gian khi kiểm tra thông báo và đăng xuất. Hai lần chờ ban đầu chưa tách nhãn nên không kết luận chính xác lần chờ nào bị trễ. Review phát hiện hai nơi cập nhật account có thể làm mất tín hiệu đổi UID. Đã giao collector cập nhật hồ sơ, gọi hủy thông báo trực tiếp sau đăng xuất và kiểm tra riêng từng mốc trong NotificationChecks.kt. Lần thử mới dùng người nhận B khi liên kết còn hiệu lực. Chỉ mô phỏng phần gọi hiển thị sau khi đã nhận sự kiện và xác minh quan hệ, chưa phải luồng click xuyên suốt hai máy.
- Lượt cuối báo đủ các mốc thông báo xuất hiện, UID đã đăng xuất, thông báo bị xóa, không hiện lại khi đã đăng xuất, chuyển lại tài khoản B, đánh dấu đã đọc và hủy liên kết. Đã dọn mỗi lượt hai tài khoản thử và hai document còn lại gồm cảnh báo và stamp của cặp. Chính ứng dụng đã xóa liên kết trong luồng hủy. Kiểm tra lại đúng các khóa của phiên và metadata dự án sau khi dọn. Billing vẫn tắt, một database freeTier=true và nội dung Rules đúng bản đã duyệt. Không gửi FCM thật.

## Hiệu năng và giới hạn

Bản Cloud Debug sau sửa (47294f8), AVD API 36 2 CPU và 2 GB RAM, sau khi đăng xuất. Ba lần am start -S -W trả COLD với TotalTime 2.930, 3.074 và 3.388 ms, trung vị 3.074 ms. Sau khi bấm Home rồi mở lại, LaunchState HOT là 138 ms. Đóng Activity bằng Back rồi mở lại cho WARM 805 ms. Khoảng 2 giây sau lượt mở lạnh thứ ba, dumpsys meminfo ghi TOTAL PSS 169.114 KB và RSS 293.344 KB. Đây là quan sát debug, không phải số liệu máy vật lý, peak RAM hay thước đo mức cải thiện. Phiên trước sửa từng ghi nhận trung vị mở lạnh 5.637 ms, HOT 197 và WARM 1.340 ms trên AVD khác trạng thái tải. Không suy luận tốc độ tăng từ chênh lệch này.

Rà soát tĩnh cho thấy Room truy vấn gần nhất có LIMIT, ML Kit giải mã ảnh có giới hạn và đóng recognizer, CameraX giải phóng khung và tháo analyzer khi dispose, listener dùng StateFlow và awaitClose. Giới hạn còn lại gồm truy vấn đầy đủ lịch sử nếu mở màn danh sách, kết quả khi hoạt động bị hủy giữa lần quét, bộ nhớ dài hạn, lời mời không giới hạn theo nhiều tài khoản và việc không thể chứng minh một sự kiện HIGH do máy khách tạo. Không dùng đánh giá tĩnh thay cho thử nghiệm bộ nhớ.

Chưa thử điện thoại thật, camera vật lý, TalkBack, release đã ký, stress test hoặc profiler tìm leak dài hạn. Không có FCM nền, chưa có Share Intent, Gemini, luyện phản xạ, Safe Browsing hay LiteRT trên nhánh. Không dùng dữ liệu tài chính cá nhân khi thử.

---

## Lịch sử trước khi mở Firestore

Các kết quả và ghi chú khóa Firestore bên dưới thuộc các bản cũ, không phải trạng thái của bản bàn giao hiện tại.

### Kiểm thử bản Spark ngày 22/12/2026

Áp dụng cho source đến commit 4db83f4. Chạy lại sau thay đổi Firestore, quyền và thông báo. Các số liệu QA ở cuối là lịch sử của bản cũ. Không cộng chung số test giữa các chế độ hoặc lần chạy.

### Kết quả trước phát hành Rules

| Chế độ | Task và kết quả |
|---|---|
| Khách | assembleDebug, assembleDebugAndroidTest, testDebugUnitTest 37/37 và lintDebug 0 lỗi 16 cảnh báo |
| Demo | assembleDebug, assembleDebugAndroidTest, testDebugUnitTest 37/37 và lintDebug 0 lỗi 16 cảnh báo |
| Cloud | assembleDebug, testDebugUnitTest 37/37, lintDebug 0 lỗi 16 cảnh báo. assembleRelease và lintRelease qua, 0 lỗi 16 cảnh báo. Release chưa ký |
| Khách API 36 | AndroidJUnitRunner lọc vn.scamshield.data.local, 9/9 trong 11,283 giây. Xác nhận Active default network none trước và sau, khôi phục kết nối |
| Demo API 36 | 17/17 trong 16,531 giây, gồm 2 QR, 6 LocalFirebaseTest, 5 OCR, 4 Room. Chạy thêm riêng localNotificationHonorsSessionAndPermission khi chưa cấp quyền, 1/1 trong 1,778 giây |
| Rules | 14/14 trên demo-scamshield-vn. Phiếu chỉ chủ xem, thiếu hoặc quá limit bị chặn. 12 mẫu cùng thời điểm trả 10 + 2 mục khác nhau. Hạn chế truy vấn hộp thư và liên kết, chống giả UID, sửa dữ liệu, ghi bộ đếm sai, liên kết trái phép và gửi sau hủy |
| Backend | 3/3 bài test Node với Firestore Emulator, kiểm tra xác nhận thiết bị và quyền gửi, hàm gửi giả lập. Không gửi FCM thật |
| Cloud thật | Chỉ kiểm tra metadata, ứng dụng Android, billing và Rules qua CLI và API đọc. Không thử tài khoản hoặc dữ liệu cloud. Không triển khai |

Đã xác minh task bằng :app:tasks --all. Lệnh Android theo [hướng dẫn](MANUAL_SETUP.md), Rules và backend theo [Firebase](FIREBASE_SETUP.md). Bốn HTML lint, APK cùng SHA256SUMS.txt ở app/build/outputs/handoff/. Kết quả aapt và apksigner tại [RELEASE_GUIDE.md](RELEASE_GUIDE.md). Còn 13 GradleDependency, 2 NewerVersionAvailable, 1 AndroidGradlePluginVersion cho từng chế độ, không bỏ qua detector. Không đổi toolchain.

### Phạm vi tự động

- JVM gồm 3 BillAmounts, 9 BillParser, 5 CommunityTarget, 4 FamilyPolicy, 2 PushPolicy, 5 RuleEngine, 5 UrlRules và 4 SparkTest. Các test mới gồm hết hạn cache, giới hạn gửi sau thành công, ngăn phát lại backlog, trùng và offline.
- Android dùng AVD Medium Phone API 36 tạm thời, chỉ đọc. Kiểm thử đăng ký, email xác minh qua Auth Emulator, đăng nhập sai, đăng xuất, chuyển UID, tra cứu, phiếu riêng, gửi trùng, ngắt mạng Firestore SDK, liên kết, từ chối, thu hồi, HIGH qua ViewModel, hai người nhận, đánh dấu đã đọc, kiểm tra quyền sau hủy và truy vấn theo con trỏ.
- Thông báo cục bộ chạy trên Android với POST_NOTIFICATIONS lần lượt bị từ chối và được cấp. Kiểm tra trực tiếp hàm tạo thông báo với UID khác, tài khoản đúng và gửi trùng. Các phần listener, chính sách sự kiện và hiển thị hệ thống được thử riêng. Chưa chạy xuyên suốt hai máy qua UI từ lúc quét đến lúc bấm thông báo. RESOURCE_EXHAUSTED và PERMISSION_DENIED được kiểm tra bằng đối tượng lỗi SDK, không làm cạn quota thật.
- ADB và UI Automator trên APK khách xác nhận mẫu tin nhắn 80/100, mẫu URL 30/100, điều hướng tới nút chọn ảnh và action mở Family bị chặn khi chưa đăng nhập. Lần đầu bị che bởi hộp thoại System UI isn't responding của máy ảo. Chọn Wait và chạy lại thành công. Không thấy lỗi ANR của ứng dụng trong lần kiểm tra này. Luồng chọn ảnh đến kết quả đối chiếu được kiểm tra ở bản trước, không lặp lại toàn bộ trên APK Spark.

### Lỗi gặp khi chạy và giới hạn

- Khi chạy Gradle và AVD đồng thời, Windows có lúc còn dưới 500 MB RAM trống. Chạy build trước rồi dừng daemon của cache QA riêng, mở lại AVD để kiểm thử. Không đo benchmark mới.
- Script PowerShell tạm ban đầu kiểm tra nhầm cả dòng OK sau tên AVD và chỉ khớp dạng số nhiều của kết quả runner. Sửa cách đọc dòng tên và chấp nhận cả 1 test lẫn nhiều tests, chạy lại đủ bộ. Không sửa kết quả hoặc loại bài test.
- Chưa kiểm tra Firestore cloud vì Rules đang đóng, chưa phê duyệt cách ly dữ liệu. Chưa thử FCM thật, điện thoại vật lý, camera thật, TalkBack, mọi kích thước màn hình, vòng đời kéo dài hoặc bản release đã ký. Không suy ra độ chính xác từ mẫu tổng hợp.

---

## Lịch sử QA trước bản Spark ngày 22/12/2026

Kết quả cho working tree trên nhánh feat/thien-bill-community-family, gốc e32d948. Chạy từng chế độ riêng, kiểm tra applicationId rồi lưu bản sao tại `app/build/outputs/handoff/`. Gradle dùng chung thư mục đầu ra nên lần build sau có thể thay sản phẩm lần trước. Các bài giống nhau giữa các chế độ được tính riêng theo từng lần chạy.

| Bản | Build | JVM | Lint | Thiết bị |
|---|---|---|---|---|
| Khách, vn.scamshield.guest | debug và APK androidTest thành công | 33/33 | 0 lỗi, 16 cảnh báo | 9/9 OCR và Room ngoại tuyến, kiểm tra giao diện bên dưới |
| Demo, vn.scamshield.demo | debug và APK androidTest thành công | 33/33 | 0 lỗi, 16 cảnh báo | 14/14 trên API 36 với Auth và Firestore Emulator, 16,649 giây |
| Cloud, vn.scamshield | debug thành công | 33/33 | 0 lỗi, 16 cảnh báo | Chưa cài, chưa đăng nhập thật |
| Cloud, vn.scamshield | release chưa ký thành công | Không có task testReleaseUnitTest trong cấu hình này | lintRelease 0 lỗi, 16 cảnh báo | Chưa ký, chưa cài |

- Chạy :app:assembleDebug, :app:testDebugUnitTest, :app:lintDebug với từng -PfirebaseMode=guest, demo, cloud và :app:assembleDebugAndroidTest trên guest, demo. Bản cloud dùng :app:assembleRelease và :app:lintRelease. Lần gọi có thêm testReleaseUnitTest thất bại ở bước chọn task, sau đó chạy lại các task hợp lệ. Không bỏ test bị lỗi. Google Services sinh đúng project ID ở debug và release cloud. Bản cloud bàn giao chỉ bật kết nối Auth, chưa bật cờ Firestore và push.
- JVM gồm 3 BillAmounts, 9 BillParser, 5 CommunityTarget, 4 FamilyPolicy, 2 PushPolicy, 5 RuleEngine và 5 UrlRules. Kiểm tra tiền, ký tự tiếng Việt, phí và số dư, nhiều ứng viên, dữ liệu thiếu, logic rủi ro, đầu vào cộng đồng, quyền liên kết, push và hồi quy bộ luật. Không đo độ chính xác nhận diện trên tập người dùng thực.
- Demo gồm 5 BillOcrTest, 4 RoomHistoryTest, 3 LocalFirebaseTest và 2 FixtureRegressionTest. Bao gồm URI không hợp lệ, dữ liệu ảnh lỗi, ảnh trống 4800×1200, đọc nhiều lần, giới hạn preview, PNG mẫu, phân vùng lịch sử, mở lại, truy vấn mới nhất, xóa và migration. QR dùng hai PNG qua ML Kit rồi kiểm tra kết quả phân tích. Không thử camera vật lý.
- Auth Emulator với dữ liệu tổng hợp, đăng ký và xác minh email, giao dịch cộng đồng, báo cáo lặp, thống kê, liên kết, HIGH, trạng thái đọc, hủy, hai người nhận, chuyển tài khoản và ngắt mạng Firestore SDK. Kiểm tra ở tầng SDK, repository và ViewModel. Chưa chạy tự động toàn bộ chuỗi thao tác tài khoản bằng Compose.
- Guest lọc đúng package vn.scamshield.data.local. Lần đầu bật chế độ máy bay nhưng AVD còn mạng. Tắt thêm Wi-Fi rồi xác nhận `Active default network: none` trước và sau lượt chạy 9/9 trong 11,454 giây. Đã khôi phục cấu hình. Hai bài QR bổ sung sau đó chạy trong bộ demo.
- UI Automator và ADB trên APK khách. Mở màn bill, qua Photo Picker hệ thống chọn PNG tổng hợp, thấy gợi ý 100.000 ₫. Chọn gợi ý, nhập 90000, kiểm tra cả hai ô, bấm xác nhận. Màn kết quả hiển thị sai lệch 10.000 ₫ và khuyến cáo kiểm tra số dư, lịch sử giao dịch trong ứng dụng ngân hàng. Kiểm tra riêng khi cỡ chữ 1,5 lần, nền tối, xoay ngang, đưa nền rồi mở lại vẫn thấy tiêu đề. Mẫu SMS đạt 80 điểm và URL 30 điểm, có cả hai trong lịch sử. QR hiện màn quyền camera. Action mở Family vẫn yêu cầu đăng nhập khi là khách.
- Auth và Firestore Emulator dùng demo-scamshield-vn. 11/11 nhóm Rules qua, gồm từ chối UID giả, cập nhật sai bộ đếm, báo cáo trùng, sai chủ, sửa liên kết, truy cập hộp thư ngoài quyền và truy cập dữ liệu push. Backend 3/3 qua với Admin SDK kết nối Firestore Emulator và hàm gửi giả lập trong test. Không chạy dịch vụ FCM thật hay Functions Emulator. Node cục bộ 26.15.1 báo khác engines 22 của functions khi cài. Cần chạy lại trên Node 22 trước khi triển khai. Xem [lệnh kiểm thử](FIREBASE_SETUP.md).
- Báo cáo Lint ở lint-guest.html, lint-demo.html, lint-cloud.html và lint-cloud-release.html trong thư mục handoff. Từ 30 cảnh báo đã xử lý 14 UseTomlInstead bằng catalog và MissingApplicationIcon bằng icon ứng dụng. Đã xử lý cả 5 UseKtx xuất hiện giữa quá trình sửa. Còn 13 GradleDependency (thêm khai báo lifecycle runtime), 2 NewerVersionAvailable và 1 AndroidGradlePluginVersion. Đây là thông báo phiên bản, giữ nguyên toolchain và các phiên bản đã dùng, tách đánh giá nâng cấp sang lần riêng. Không tắt lint.

### Quan sát hiệu năng và môi trường

AVD Medium_Phone_API_36, 2 CPU và 2048 MB, phiên chỉ đọc tạm. Đo debug demo khi máy chủ còn chạy build guest. Ba lượt mở lạnh qua adb shell am start -W -S có TotalTime 4.567, 4.802 và 3.688 ms, trung vị 4.567 ms. Một lượt mở nóng từ Home là 105 ms. Khoảng 2 giây sau lần mở lạnh thứ ba, dumpsys meminfo ghi TOTAL PSS 142.894 KB và RSS 231.888 KB. Chưa đo đỉnh bộ nhớ khi OCR hay dùng profiler phát hiện leak. Không dùng số liệu AVD này để kết luận hiệu năng thiết bị thật hoặc mức cải thiện.

Đã khắc phục thiếu dung lượng cache trên C bằng cache Gradle tạm trong .gradle trên D và chạy với 2 worker. AVD Pixel ban đầu không khởi động ổn định, dùng Medium Phone. Các lượt Firebase chạy tuần tự để tránh trùng cổng. Không đổi phiên bản công cụ.

### Phần chưa xác minh

Chưa kiểm tra Auth hoặc giao dịch cloud thật, Rules đang phát hành, triển khai backend, push thật, thiết bị vật lý, TalkBack, camera thực, mạng chập chờn kéo dài, mọi thời điểm đăng xuất giữa tác vụ, xoay khi đang OCR, bộ nhớ dài hạn hoặc release đã ký. Chưa tích hợp các thay đổi chưa xuất hiện trên remote của Sơn. Xem [checklist](MANUAL_SETUP.md) và [đánh giá bảo mật](SECURITY_REVIEW.md).

---

## Nhật ký các mốc trước QA

Các số liệu và giới hạn bên dưới thuộc từng phiên cũ. Dùng bảng QA đầu tài liệu cho APK bàn giao hiện tại.

Baseline e32d948 đã có 13 test JVM và 5 test instrumented. Các kết quả bản mới được ghi riêng theo từng mốc.

## M1

- Đầu tiên 1/19 test thất bại do parser nhận 1,000,00. Đã sửa xử lý dấu thập phân trùng dấu phân nhóm. Lint từng dừng với lỗi nội bộ AsyncExecutionService khi đang sửa file. Chạy lại thành công, không tắt detector.
- assembleDebug, assembleDebugAndroidTest, testDebugUnitTest và lintDebug thành công. 19/19 JVM. Lint 0 lỗi và 30 cảnh báo sau khi đổi sang AndroidX EXIF.
- API 36, emulator-5554, install -r và AndroidJUnitRunner qua 6/6 gồm OCR bitmap, ảnh PNG tiếng Việt trong test-fixtures và 4 test Room. Các test ảnh dùng InputImage từ bitmap, chưa đi qua Photo Picker.
- Chưa đo peak RAM hay kiểm tra độ chính xác trên dữ liệu ngân hàng thực. Chỉ kiểm tra EXIF Software cho một số tên trình chỉnh sửa. Không suy luận gian lận từ thông tin này.

## M2

- Build demo, 24/24 test JVM. Lint phát hiện thiếu includeSubdomains, đã sửa và chạy lại thành công với 0 lỗi và 31 cảnh báo.
- 4/4 nhóm Rules trên Auth và Firestore Emulator, có kiểm tra ghi riêng lẻ, tăng sai số đếm, tài khoản chưa xác minh, giả mạo UID, trùng, gửi nhanh và đọc phiếu người khác.
- 7/7 test Android API 36 trong vn.scamshield.demo. Test mới tạo người dùng tổng hợp, xác minh qua Auth Emulator, gửi báo cáo, kiểm tra số lượt, thống kê và gửi trùng qua Android SDK. Không sử dụng cloud.

## M3 và lần kiểm tra tích hợp cuối

- Build debug demo, assembleDebugAndroidTest, lintDebug và testDebugUnitTest thành công. Lint demo 0 lỗi và 31 cảnh báo. M3 ban đầu 28 test JVM, sau bổ sung trường hợp không nhận số tài khoản làm tên người nhận có 29/29 qua (3 BillAmounts, 7 BillParser, 5 CommunityTarget, 4 FamilyPolicy, 5 RuleEngine, 5 UrlRules).
- 8/8 nhóm test Rules chạy qua emulators:exec trên demo-scamshield-vn. Ngoài 4 nhóm M2, có mời sai UID/tự mời/tự kích hoạt, từ chối truy cập ngoài liên kết, thay thành viên, đọc hoặc sửa cảnh báo của người khác, giả sender, gửi kèm text, lặp gửi nhanh, cặp ngược, hủy và từ chối.
- 8/8 Android instrumentation trên API 36 bản .demo. Mở rộng bài gia đình để nối ScanViewModel và FamilyViewModel thật với Room in-memory, xác nhận quét thường và bill không phát sự kiện trước lượt HIGH. Hai người dùng Auth Emulator mời và xác nhận, nhận một cảnh báo từ lượt quét HIGH, đánh dấu đã đọc, hủy liên kết, thử gửi lại thất bại. Runner báo OK (8 tests), 7,267 giây trong lần kiểm tra cuối sau cập nhật backup. Đây là test ở tầng ViewModel, repository và Android SDK. Chưa phải test click xuyên suốt Compose.
- Không thay đổi RuleEngine, UrlRules, các màn SMS/URL/QR, schema Room hoặc bộ công cụ Gradle. Không xóa bài test có sẵn. Kiểm tra git diff --check sạch.
- Còn thiếu đánh giá trên điện thoại thật, TalkBack, thiết bị RAM thấp, offline kéo dài, hai thiết bị vật lý, chi phí/quy mô dịch vụ, Firebase thật, build release và FCM. Chưa thể suy ra tỷ lệ nhận dạng đúng từ các mẫu này.

## Bản bàn giao

- Sau khi thêm android:fullBackupContent cho thiết bị trước Android 12, cả hai biến thể chạy thành công assembleDebug, testDebugUnitTest, lintDebug và assembleDebugAndroidTest. Mỗi biến thể có 29 test JVM qua. Lint mỗi bản còn 0 lỗi, 30 cảnh báo gồm 14 UseTomlInstead, 12 GradleDependency, 2 NewerVersionAvailable, 1 AndroidGradlePluginVersion, 1 MissingApplicationIcon. Không nâng toolchain hoặc bỏ qua lint.
- Bản khách chạy 6 bài OCR và Room. Hai bài LocalFirebaseTest có assumeTrue giới hạn cho .demo nên bị bỏ qua ở bản khách dù runner liệt kê tổng cộng 8. Bản .demo chạy đủ 8/8 khi có hai dịch vụ local.
- UI Automator trên AVD API 36 mở thành công bản .demo. Nhấn Đối chiếu bill thấy nút Chọn ảnh bill. Khi đang là khách, chọn Bảo vệ người thân hoặc Cộng đồng đều dẫn tới hướng dẫn đăng nhập và xác minh email.
- Báo cáo HTML ở app/build/outputs/handoff/lint-guest.html và lint-demo.html. Xem thêm app/build/reports/tests/testDebugUnitTest/index.html. Bản build sau cùng trong outputs/apk/debug là .demo, bản khách được tách sẵn trong handoff.

### Kiểm tra giao diện Photo Picker trên APK cuối của M3

UI Automator trên API 36, bản vn.scamshield.demo. Đã kiểm tra thư viện trống, chép test-fixtures/bill-mau-100000.png vào Pictures/scamshield-demo-bill-mau-100000.png của máy ảo. Mở Đối chiếu bill, nhấn Chọn ảnh bill, chọn đúng ảnh duy nhất trong Photo Picker hệ thống. Preview xuất hiện và ML Kit gợi ý 100.000 ₫. Chọn gợi ý, nhập 90000, xác minh hai ô 90000 và 100000 trước khi bấm Xác nhận và đối chiếu. Màn kết quả hiển thị Sai lệch số tiền, 90.000 ₫, 100.000 ₫, chênh lệch 10.000 ₫ và khuyến cáo ngân hàng. Đã giữ lại ảnh và lượt thử tổng hợp trên máy ảo cho demo. Không kiểm tra giao dịch thật.
