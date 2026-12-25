## Tiếp quản phát hiện v5 · 25/12/2026

Đọc AGENTS.md và [checkpoint](DETECTION_UPGRADE_CHECKPOINT.md) trước phần lịch sử bên dưới. Nhánh feature/detection-security-20261225, mã sản phẩm 261dbb7, báo cáo 5a9e115. Kiểm tra lại git status -sb, git rev-parse HEAD, git log --oneline HEAD --not --remotes. Không stage gradle.properties, docs/TEST_REPORT.md hay CHATGPT_HANDOVER.md cục bộ. Không push, merge hoặc triển khai dịch vụ.

Guest 0.8 (7) ở app/build/outputs/detection-guest-261dbb7, không dùng làm Cloud. 135 JVM, 23 + 1 Android đạt trên AVD API 36, Lint 0 lỗi 19 cảnh báo. Chưa chạy Release, Demo, Cloud hay điện thoại thật trong đợt này. Google và Facebook giữ kết quả đã nghiệm thu ở phiên trước. Không mở Gemini, liên kết thật, Shared Cache production hoặc LiteRT. Thêm -PgeminiReady=false vào lệnh Guest, giữ nguyên cấu hình cá nhân.

Ưu tiên [P1–P6 điện thoại](docs/PHYSICAL_QR_TEST_GUIDE.md) khi có thiết bị được cấp quyền. [Holdout nội bộ](docs/ERROR_ANALYSIS.md) cùng tác giả, F1 0,554 tại 35, bỏ sót 74/120, gồm 18/18 G4. Không dùng để chọn tham số hoặc tuyên bố kiểm chứng ngoài mẫu. Trước khi điều chỉnh vòng sau, cần dữ liệu đánh giá mới, gán nhãn độc lập và khóa trước. Chưa sửa UIT.

---

# Giới hạn và công việc còn lại · Nhóm 11

## 0.8 · Chốt phạm vi ba lỗi · 25/12/2026

Tại `feature/verified-services-20261224`, HEAD `0547407`, Cloud Lint PASS 0 lỗi, 17 cảnh báo. Demo/Emulator 3/3 PASS cho hàng đợi HIGH và chống trùng, OCR dấu âm và khóa STK. Không còn lỗi chặn trong ba ca đã chạy. Kế thừa JVM 49/49 và Room 3.600 dòng. Không chạy lại nếu đầu vào không đổi.

NOT RUN trong lượt này gồm bấm nút thử lại trên UI và thu hồi liên kết trong lúc chờ, thiết bị vật lý, Guest/Release, toàn bộ JVM và bộ Rules/Functions riêng. Chỉ tiếp tục khi có yêu cầu. Output Gradle hiện là Demo. Các mục dưới đây là lịch sử trước nghiệm thu.

## 0.8 · Sau sprint cốt lõi · 25/12/2026

Nhánh `feature/verified-services-20261224`, HEAD `0547407`, thay đổi chưa commit. Danh sách chính xác ở NEXT_SESSION_PROMPT.md. Build Cloud Debug, JVM 49/49 và truy vấn Room tổng hợp PASS. Các bước dưới đây chưa chạy trên bản mới.

1. P0. Trên Demo và Emulator riêng, thử HIGH liên tiếp khi đang gửi chậm. Kiểm tra nút thử lại không gửi trùng, chỉ áp dụng cho kết quả hiện tại và không gửi tới liên kết đã thu hồi. Kiểm tra báo cáo trùng, giới hạn 60 giây và cô lập UID nếu sửa phần liên quan. Không tạo dữ liệu thử trên production. Đã so Rules bằng GET, chưa đồng bộ production. Mọi triển khai cần phê duyệt riêng, cache production tiếp tục tắt.
2. P1. Kiểm tra giao diện OCR trên ảnh tổng hợp có dấu âm, phí và số tiền hợp lệ. Kiểm tra tra cứu SMS với STK bị ngắt và số hợp lệ. Dùng Guest/Demo cho QR, Share, lịch sử lọc nhiều trang, luyện tập và tình huống mất mạng.
3. P2. Chạy Lint khi đóng gói, thử camera, cài đặt quyền, xoay màn hình và TalkBack trên thiết bị được phép. Lưu APK riêng, kiểm tra lại SHA trước khi bàn giao. Chưa có Release ký.

Tạm dừng các ca đăng nhập mở rộng, Account Linking thật, Gemini, AI Shared Cache production và LiteRT. Chưa sửa báo cáo Word/PDF/slide. Các mục bên dưới lưu tiến độ trước sprint, không tự khởi động lại.

## 0.8 · Facebook Login và Account Linking · 25/12/2026

- Mục 02 đã xác nhận phiên Facebook thật và đăng xuất. Còn xác nhận đăng nhập lại từ trình chọn Meta. Email trong phiên đầu đang chờ xác minh.
- Mục 03 cần phiên Email/Password đã xác minh và danh tính Google hoặc Facebook được phép chưa gắn với UID khác. Hai danh tính đã dùng để đăng nhập riêng có thể thuộc hai UID khác nhau. Không tự gỡ hay hợp nhất. Ghi mốc UID trong bộ nhớ, kiểm tra lịch sử và trạng thái gia đình trước khi liên kết, sau liên kết và khi đăng nhập lại bằng phương thức mới. Chỉ chủ dự án nhập mật khẩu và chọn danh tính trên AVD.

## 0.8 · Google Login · Còn kiểm tra chuyển tài khoản · 25/12/2026

Đã kiểm tra hủy, đăng xuất, cô lập bản nháp với Khách và đăng nhập lại Google A trên AVD. UID MATCH. Còn chọn danh tính thử Google B được phép để xác minh đổi tài khoản và cô lập dữ liệu giữa hai UID. Chỉ chủ dự án chọn danh tính. Không ghi UID, email, token hoặc ảnh tài khoản vào bằng chứng.

## 0.8 · Chốt nghiệm thu cục bộ ngày 25/12/2026

Thực hiện MANUAL_SETUP_CHECKLIST.md theo điều kiện từng phần. Tại thời điểm đóng gói HANDOFF_0_8, cấu hình còn thiếu OAuth Android/Web và thiết lập Meta. BLOCKED_MANUAL với đăng nhập và liên kết thật, cấu hình và quyền quản trị, IAM, App Check Release, Rules và cache chung trên production, Safe Browsing thật, FCM nền, USB, một hoặc hai điện thoại, TalkBack và ký Release. Gemini thật do chủ dự án phụ trách. Cloud Functions production BLOCKED_BUDGET. Không deploy hoặc đổi gói.

Chưa có tập độc lập nhãn lừa đảo phù hợp. Không xuất LiteRT từ nhãn gộp. Cần đánh giá lại U10, U11, U18 và U20 với ngữ cảnh bổ sung. Chưa kiểm tra trace khởi động, bộ nhớ dài hạn, R8 hoặc SDK trên bản Release ký chính thức. Chỉ cập nhật Word, PDF và slide và xét merge sau nghiệm thu thật. Các phần cũ dưới đây dùng để đối chiếu lịch sử.


## 0.7 · Bàn giao 0.7 và tài liệu

Đây là bản kiểm thử nội bộ. Hướng dẫn tập trung tại docs/SOCIAL_AUTH_SETUP.md. Ưu tiên cấu hình nhà cung cấp và kiểm thử trên thiết bị được phép. Chưa có khóa Release, FCM thật, backend Safe Browsing thật, hoặc dữ liệu scam riêng cho LiteRT. Các mục bên dưới giữ lịch sử từng đợt, không thay thế kết quả 0.7.

## 0.7 · Nghiệm thu Android và cache

Chưa có thiết bị thật. Chưa đăng nhập Google hoặc Facebook thật. Cần quản trị viên thiết lập theo docs/SOCIAL_AUTH_SETUP.md và kiểm thử sau khi build lại Cloud. Không merge khi chưa nghiệm thu.

## 0.7 · Safe Browsing, LiteRT và kiểm thử hồi quy

Chưa nối API v5 thật hoặc triển khai UI Safe Browsing. Cần backend đủ điều kiện. LiteRT chờ nhãn scam riêng. Các mẫu U10, U11, U18, U20 vẫn phân loại sai.

## 0.7 · Firebase, dữ liệu và Node 22

Cần xét duyệt trước khi deploy. Chưa có môi trường FCM production. Kiểm thử đăng nhập email trên AVD cùng gói cuối.

## 0.7 · Xác thực và sao lưu

Google/Facebook thật BLOCKED chờ thiết lập Console. Tiếp tục backend, AVD và bộ bàn giao riêng. Gemini thật do chủ dự án thực hiện.

## 0.6 · Bàn giao 0.6 · kiểm tra cuối

Chỉ chạy Gemini thật khi đủ điều kiện trong docs/GEMINI_QA.md. Thử Android vật lý, kiểm tra Node 22, cấu hình IAM, ký chính thức khi có quyền. Giữ shared cache production và gửi nền tắt. Không dùng bản nội bộ thay cho gói 0.5 đã nghiệm thu.

## 0.6 · Chốt mã ứng dụng c2b0586, backend bda5050

Tiếp tục xác minh gói FEATURE_HANDOFF. Không đẩy nhánh khi Gemini thật và thiết bị thật chưa nghiệm thu. Bản 0.5 giữ nguyên. Không hạ cấp trên cơ sở dữ liệu Room v3.

## 0.6 · Nghiệm thu emulator, khởi động và nghiên cứu SMS

Tiếp tục xác minh Demo và Cloud, tài liệu và gói 0.6. Chưa có cơ sở đưa LiteRT vào app. Thử lại backend trên Node 22 trước khi cân nhắc phát hành. Gemini thật và FCM nền BLOCKED.

## 0.6 · Đo đối chứng, kiểm tra dịch vụ và luật URL

Đo 0.6, kiểm thử Functions và Rules, kiểm tra lại SMS nghiên cứu. Safe Browsing BLOCKED do API tắt và thiếu máy chủ giữ khóa phù hợp. Không bật billing.

## 0.6 · Cache hai tầng · 24/12

Shared cache Cloud và Gemini thật chưa nghiệm thu dịch vụ. Cần phê duyệt riêng trước triển khai. Không bật TTL trả phí. Tiếp theo đo A/B Guest và rà soát tính năng ngoài.

## 0.6 · Room v3 và truy vấn · 24/12

Chưa có Firestore cache production. Tiếp theo kiểm tra Rules và luồng cache trên Emulator. Không triển khai Rules.

## 0.6 · Tiếp quản Gemini · 24/12/2026

BLOCKED gọi thật do chưa có xác nhận điều kiện 18+, phạm vi chuyên môn, khu vực, điều khoản và phiên QA đã xác minh. Chưa xác nhận Play Integrity Release. Không mở billing. Các ghi chú 0.5 bên dưới thuộc bộ bàn giao cũ.

Mốc Android 0.5 (4) tại be3adfa ngày 24/12/2026. Bản Khách phục vụ trình diễn khi không có mạng. Các ca mô phỏng không thay thế kiểm tra dịch vụ thật và phần cứng.

| Mức ưu tiên | Trạng thái | Việc còn lại và tiêu chí |
|---|---|---|
| Trước khi nộp | Chờ nhóm | So tên thành viên trên bìa, kiểm tra quy định có yêu cầu Release ký hay không và diễn tập theo DEMO_GUIDE.md. So SHA-256 sau khi sao chép APK. |
| P0 nếu phát hành | BLOCKED | Chưa có keystore chính thức. Chỉ ký bằng khóa được nhóm cho phép, kiểm tra apksigner, chứng thư, SHA-256 và cài thử trên máy riêng. Không đưa khóa vào kho hay bộ nộp. |
| P1 phần cứng | BLOCKED | Chưa có điện thoại ADB. Chạy PHYSICAL_DEVICE_TEST_GUIDE.md với camera thật, ánh sáng yếu, Photo Picker, chia sẻ, TalkBack, quyền và hai thiết bị. Ghi từng kết quả cùng môi trường. |
| P1 hiệu năng | Cần xác minh | Mở lạnh AVD trung vị 6072 ms so với 2976 ms ở mốc gốc. Đo xen kẽ trên cùng thiết bị, ghi trace, PSS, ảnh lớn, khởi động và OCR. Cần đủ mẫu trước khi dùng p95. |
| P1 luồng trực tuyến | NOT RUN trên Cloud thật ở bản nộp | Phần tích hợp mới chỉ kiểm thử trên Auth và Firestore Emulator. Không ghi thử trên production. Cần kế hoạch riêng được duyệt nếu phải kiểm tra end-to-end trên dịch vụ thật. |
| P1 an toàn dữ liệu | Giới hạn thiết kế | Room tách theo chủ sở hữu nhưng lịch sử Guest dùng chung trong cùng bản cài, có lưu số tiền. Khóa băm đối tượng không bảo đảm ẩn danh tuyệt đối. Cảnh báo cũ không biến mất sau khi ngắt liên kết. |
| P2 thuật toán | Chưa có dữ liệu độc lập | Bộ 48 mẫu đã biết còn hai FP và hai FN. Cần phân tách theo chiến dịch và nhãn lừa đảo có xác minh. Nhãn spam gộp không dùng để suy ra độ chính xác thực tế. |
| P2 đóng gói | NOT RUN | Nếu bật R8, so kích thước và kiểm thử lại Room, Auth, ML Kit, CameraX, JSON, phản chiếu và migration trên bản ký. |
| Phạm vi ngân sách | Dừng | Giữ Spark, chi phí 0 đồng. Gemini tắt, chưa triển khai Functions hoặc FCM nền thật, chưa tích hợp Safe Browsing hay LiteRT. Không tự triển khai Rules. |

Điểm thấp có thể bỏ sót rủi ro. OCR đối chiếu hai số tiền, không xác nhận người nhận đã được chuyển tiền. Chỉ sử dụng dữ liệu tổng hợp khi thuyết trình.
