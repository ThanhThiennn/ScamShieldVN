# Câu hỏi phản biện kỹ thuật

## Phản biện 0.7

**Tại sao không lưu hồ sơ theo email?** Email có thể đổi hoặc thiếu. UID do Firebase cấp gắn với dữ liệu. Đọc lại FirebaseUser không tạo hồ sơ trùng.

**Nếu chọn tài khoản Google đã liên kết UID khác?** Dừng khi Firebase từ chối, giữ phiên đã xác thực lại. Không tự gộp hoặc sao chép dữ liệu.

**Tại sao xác thực rồi vẫn bị chặn?** Có phiên chưa đủ cho chức năng yêu cầu email đã xác minh. Phải có email hợp lệ và xác minh từ Firebase. Dữ liệu hồ sơ tự khai không cấp quyền.

**Đổi người dùng trên cùng điện thoại thì sao?** Backend chỉ gửi tới đăng ký còn khớp pushOwners. FCM vẫn có khoảng trễ trên đường giao nhận, vì vậy không gửi nội dung nhạy cảm lên màn hình khóa.

**Đã dùng Safe Browsing chưa?** Có backend v5 cục bộ với transport thay thế. Chưa gọi Google thật, chưa tích hợp cảnh báo sản phẩm. Không có kết quả trùng không chứng minh an toàn.

**F1 91,7% đại diện cho ai?** Chỉ 48 mẫu hồi quy. Bốn ca sai gồm cảnh báo nhầm APK và chuỗi giống thương hiệu, bỏ sót đường dẫn xác nhận và liên kết rút gọn.


Dùng cùng [kịch bản trình diễn](DEMO_GUIDE.md). Các câu trả lời đi từ cách hệ thống hoạt động đến giới hạn có thể kiểm tra. Khi được hỏi số liệu của bản nộp, mở đúng bảng nghiệm thu cùng phiên bản APK.

| Người trả lời chính | Phạm vi | Minh họa nên mở |
|---|---|---|
| Sơn | Bộ luật, URL, QR, chia sẻ, giải thích và luyện tập | Tin nhắn mẫu, hai URL khác mức, sơ đồ đánh giá rủi ro |
| Thiên | OCR, Room, Firebase, người thân, kiểm thử và đóng gói | Bill tổng hợp, lịch sử, sơ đồ Room và Firestore |
| Cả hai | Đánh đổi kỹ thuật, giới hạn dữ liệu và kế hoạch cải thiện | Bảng kiểm thử, ma trận nhầm lẫn, trạng thái thiết bị thật |

## Phát hiện và đánh giá

### 1. Ứng dụng giải quyết vấn đề gì?

Người nhận có thể dừng lại để kiểm tra dấu hiệu trước khi gửi thông tin, chuyển tiền hoặc giao hàng. Ứng dụng nêu dấu hiệu trong nội dung người dùng cung cấp, cho phép đối chiếu số tiền và hỗ trợ hỏi ý kiến người thân theo cơ chế đồng thuận. Người dùng vẫn phải xác minh qua kênh đáng tin cậy.

### 2. Có dùng trí tuệ nhân tạo để kết luận lừa đảo không?

`RuleEngine` và `UrlRules` áp dụng luật có trọng số. ML Kit nhận dạng chữ trên ảnh và giải mã QR. Phần giải thích tại máy chọn hướng dẫn theo mã tín hiệu. Bản Cloud Debug có đường gọi Gemini để ưu tiên các mã giải thích. Chưa ghi nhận phản hồi thật thành công trên 0.6. Mô hình phân loại SMS thử nghiệm ngoài ứng dụng chưa được tích hợp.

### 3. Vì sao SMS mẫu được 80 điểm?

Yêu cầu gửi OTP cộng 40, thúc giục cộng 20 và hứa thưởng cộng 20. Mỗi mã dấu hiệu chỉ được tính một lần. Tổng điểm giới hạn trong 0–100. Mốc 35 bắt đầu mức đáng ngờ và 70 bắt đầu mức nguy hiểm. Các trọng số và ngưỡng là lựa chọn thiết kế của nhóm, chưa hiệu chuẩn thành xác suất.

### 4. Dưới 35 điểm thì có an toàn không?

Điểm thấp vẫn có thể bỏ sót rủi ro. Nếu không khớp dấu hiệu, ứng dụng ghi “Chưa phát hiện bất thường”. Nếu còn dấu hiệu dưới ngưỡng 35, ứng dụng ghi “Mức thấp · Cần lưu ý”. Ví dụ URL mẫu có 15 điểm từ tên miền minh họa và 15 điểm từ HTTP.

### 5. Một câu nhắc “không gửi OTP” có bị cảnh báo không?

Bộ luật chuẩn hóa văn bản Unicode, tách mệnh đề và xét từ phủ định đứng trước yêu cầu. So sánh dòng 3 và 4 trong `SMS.txt` để minh họa. Câu viết tắt, mỉa mai hoặc phủ định cách xa cụm từ khóa vẫn có thể bị hiểu sai. Bộ luật không hiểu đầy đủ ngữ nghĩa hội thoại.

### 6. Tại sao không tự truy cập URL để kiểm tra?

Bản hiện tại phân tích cấu trúc URI, tên miền, ký tự dễ nhầm, địa chỉ IP và đường dẫn ngay tại máy. Cách này tránh tự kết nối đến địa chỉ người dùng chưa tin cậy. Đổi lại, bộ luật không thấy nội dung trang, chuyển hướng cuối hay hành vi phía máy chủ. Google Safe Browsing chưa được tích hợp.

### 7. Quét QR có làm mở liên kết nguy hiểm không?

Sau khi giải mã, người dùng kiểm tra nội dung rồi chọn phân tích. Luồng mở ngoài chỉ được đề nghị với URL QR ghi rõ HTTPS, đạt các bộ lọc đích, còn 0 điểm và không có tra cứu đang chờ. Khi người dùng xác nhận, ứng dụng đối chiếu lại đích với URI đã xem. Điểm 0 và HTTPS vẫn không chứng minh trang đáng tin.

### 8. F1 91,7% có ý nghĩa gì?

Trên bản 0.6 và các bản 0.5, bộ hồi quy gồm 24 SMS và 24 URL, cảnh báo dương tính từ 35 điểm. Trong 24 mẫu mang nhãn lừa đảo, bộ luật cảnh báo 22 và bỏ sót 2. Trong 24 mẫu còn lại, 2 mẫu bị cảnh báo nhầm. Precision = 22/24, recall = 22/24 và F1 = 2 × 22 / (2 × 22 + 2 + 2). Ba chỉ số cùng xấp xỉ 91,7% trên tập này. Tập đã được biết khi phát triển và có số mẫu hai nhãn bằng nhau. Không dùng con số này để dự báo hiệu quả ngoài thực tế.

### 9. Vì sao vẫn giữ bốn trường hợp sai trong bộ đánh giá?

U10 là tệp APK nội bộ hợp lệ theo kịch bản. U11 là cửa hàng có tên gần thương hiệu. Cả hai kích hoạt cảnh báo nhầm. U18 giả định trang mạo danh dù URL có vẻ bình thường. U20 che trang đích qua liên kết rút gọn nên chỉ có 15 điểm. Tạo ngoại lệ cho từng chuỗi có thể làm đẹp bảng điểm mà không giúp nhận diện mẫu mới. Bước tiếp theo cần một tập độc lập có nhãn được xác minh và tách các mẫu gần trùng.

### 10. Vì sao chưa dùng mô hình học máy trong thí nghiệm SMS?

Bộ SMS thí nghiệm gộp spam với lừa đảo. Tin quảng cáo không mong muốn và tin nhằm chiếm đoạt tài sản có thể khác nhau về mục tiêu và dấu hiệu. Không so trực tiếp kết quả của thí nghiệm đó với 48 mẫu hồi quy. Cần chuẩn hóa nhãn, có tập kiểm định riêng và đánh giá chi phí cảnh báo nhầm trước khi cân nhắc tích hợp.

## Kiến trúc và xử lý trên Android

### 11. Tại sao tách giao diện, ViewModel, nghiệp vụ và dữ liệu?

Compose nhận thao tác và hiển thị trạng thái. ViewModel điều phối công việc theo vòng đời. Các luật Kotlin thuần có thể kiểm thử bằng JVM. Repository giữ phạm vi dữ liệu và thực hiện truy vấn Room hoặc Firestore. Chẳng hạn `ScanViewModel` tạo kết quả bằng bộ luật rồi chuyển việc lưu cho `HistoryRepository`. Kiến trúc nằm trong một module Android, được chia theo gói.

### 12. Xử lý bất đồng bộ và chuyển tài khoản thế nào?

Các tác vụ dùng coroutine. Phân tích luật chạy trên `Dispatchers.Default`. Đọc và giải mã ảnh sử dụng `Dispatchers.IO`. Các luồng dữ liệu được quan sát theo vòng đời, còn listener Firestore được gỡ khi luồng đóng. Khi UID đổi, ứng dụng xóa các ViewModel gắn với hồ sơ cũ và tạo phạm vi mới. Chuyển tài khoản giữa tác vụ đang chạy vẫn là ca hồi quy quan trọng.

### 13. Có tự đọc SMS hoặc quét ảnh trong máy không?

Ứng dụng nhận văn bản người dùng nhập, dán hoặc chia sẻ bằng `ACTION_SEND`. Với ảnh, ứng dụng dùng bộ chọn ảnh hệ thống hoặc một URI `content` được cấp quyền đọc. Bản nháp văn bản phải được người dùng phân tích. Chia sẻ ảnh đưa ảnh sang luồng OCR. Ứng dụng không xin quyền đọc toàn bộ SMS.

### 14. OCR phát hiện biên lai giả được đến đâu?

ML Kit chuyển ảnh thành văn bản. `BillParser` tìm ứng viên số tiền và các trường liên quan. Người dùng xác nhận, sửa tay nếu cần rồi đối chiếu với số tiền dự kiến. Kết quả có thể khớp, lệch hoặc thiếu dữ liệu. Ảnh có thể bị chỉnh sửa và OCR có thể nhận sai. Ứng dụng không truy vấn giao dịch ngân hàng và không phát cảnh báo HIGH từ ảnh.

### 15. Làm sao hạn chế chi phí xử lý ảnh lớn?

Ứng dụng giới hạn tệp đầu vào 12 MiB, đọc từ một nguồn, lấy mẫu khi giải mã, hiệu chỉnh hướng EXIF và thu nhỏ ảnh xem trước. Khi chọn ảnh thay thế, ViewModel yêu cầu hủy tác vụ cũ. Giới hạn chờ của coroutine là 60 giây. Tác vụ native có thể còn chạy sau khi người dùng hủy. Hiệu năng còn phụ thuộc cấu hình máy và lần khởi tạo nhận dạng. Đo riêng bước đọc ảnh và bước tìm kết quả trên giao diện trước khi kết luận về độ trễ.

### 16. Room lưu gì và cập nhật phiên bản ra sao?

Bảng `scans` dùng khóa ghép `(owner, id)` và chỉ mục `(owner, createdAt)`. Bản ghi gồm thời điểm, loại, kết quả, mã dấu hiệu kèm mô tả, khuyến nghị và hai số tiền khi áp dụng. Bảng không chứa văn bản đầu vào hoặc ảnh gốc. Migration 1 → 2 thêm hai cột tiền cho phép NULL. Migration 2 → 3 tạo ai_cache với khóa (scope, cacheKey), chỉ mục expiresAt, không đổi scans. `RoomHistoryTest` có ca kiểm tra nâng cấp bảo toàn bản ghi cũ.

### 17. Người dùng khác có xem được lịch sử không?

Ứng dụng lọc theo hồ sơ lúc đọc, ghi và xóa. Khách cùng dùng một bản cài chia sẻ lịch sử khách, kể cả số tiền. Tài khoản đã đăng nhập có phạm vi theo UID. Đây là phân vùng ở tầng ứng dụng. Dự án chưa bổ sung lớp mã hóa riêng cho tệp Room. Xóa lịch sử tại máy không thu hồi phiếu đã ghi trên Firestore.

## Cộng đồng và bảo vệ người thân

### 18. Vì sao cần cả Room và Cloud Firestore?

Room lưu lịch sử ngay trên máy và phục vụ thao tác ngoại tuyến. Cloud Firestore chứa phiếu cộng đồng, bộ đếm, liên kết và cảnh báo cần chia sẻ giữa tài khoản. Firebase Authentication quản lý danh tính. Rules kiểm tra email xác minh, UID, quyền đối với tài liệu và điều kiện ghi.

### 19. Tra cứu cộng đồng có truyền nguyên văn tin nhắn không?

Người dùng chủ động yêu cầu tra cứu. Ứng dụng tạo khóa băm cho tối đa một URL, một số điện thoại và một số tài khoản tìm được. Khóa URL dùng tên miền và đường dẫn đã chuẩn hóa, giữ cổng khác mặc định, bỏ truy vấn và phần sau dấu #. Tập giá trị nhỏ như số điện thoại vẫn có nguy cơ bị suy đoán. Không nên gọi đây là ẩn danh tuyệt đối.

### 20. Làm sao hạn chế một người gửi nhiều phiếu?

Trong cùng một giao dịch, `FirestoreCommunity` ghi phiếu tại `reportLimits/{uid}/votes/{key}`, cập nhật mốc gửi của tài khoản và hai bộ đếm theo mục và lý do. Rules yêu cầu phiếu mới, đúng chủ, các tài liệu khớp nhau và tối thiểu 60 giây giữa hai lần gửi. Nhiều tài khoản thông đồng vẫn có thể ảnh hưởng số đếm. Thống kê hiển thị số cộng dồn.

### 21. Nhiều phiếu có khiến điểm tăng mãi không?

Chỉ lấy số phiếu lớn nhất trong các khóa được tra cứu. Một hoặc hai phiếu cộng 10 điểm. Từ ba phiếu cộng 20 điểm. Mỗi lượt phân tích chỉ nhận thêm một tín hiệu cộng đồng. Ví dụ URL 30 điểm có một phiếu thì thành 40. Nếu chỉ 1–2 phiếu làm kết quả vượt lên HIGH, người dùng cần xác nhận thêm trước khi gửi cảnh báo gia đình.

### 22. Người gửi có tự kích hoạt liên kết được không?

Người gửi tạo lời mời `pending`. Chỉ tài khoản được mời mới có thể đổi trạng thái thành `active`. Một trong hai bên có thể hủy. Khi đó Rules chặn gửi mới qua liên kết cũ. Lịch sử cảnh báo đã gửi vẫn còn. Hệ thống cần người dùng đối chiếu mã tài khoản qua kênh riêng trước khi đồng ý.

### 23. Người thân nhận gì và khi nào?

Sau khi liên kết, một kết quả HIGH mới đủ điều kiện có thể tạo cảnh báo gồm mã liên kết, UID người gửi, thời gian và cờ đã đọc. Không gửi nội dung SMS, URL hoặc biên lai. Mỗi chiều giữa hai người giới hạn một lần trong 60 giây. Hộp thư hiển thị tối đa 20 cảnh báo gần nhất. Việc mở lại kết quả cũ không phát HIGH mới.

### 24. Tại sao có cảnh báo trong hộp thư mà không thấy thông báo Android?

Ứng dụng chỉ hiện thông báo cục bộ cho sự kiện mới khi người nhận đang mở ứng dụng, đã bật thông báo trong phiên, được cấp quyền và liên kết vẫn hợp lệ. Khi đóng ứng dụng, người dùng xem hộp thư khi mở lại. FCM nền đang tắt. Kiểm thử backend dùng thao tác gửi mô phỏng.

### 25. Rules có chứng minh một sự kiện HIGH là thật không?

Rules có thể kiểm tra quyền, liên kết, nội dung trường và tần suất ghi. Điểm do thiết bị người gửi tính. Máy chủ không nhận nội dung gốc để chấm lại. Vì vậy, cảnh báo là lời nhắc người thân chủ động liên hệ và xác minh.

## Nghiệm thu và khả năng triển khai

### 26. Nếu mất Internet thì phần nào còn hoạt động?

Phân tích tin nhắn, URL, QR, đối chiếu ảnh, lịch sử và chín tình huống luyện tập chạy tại máy. Các thao tác cần dữ liệu trực tuyến mới phải đợi kết nối. Demo có thể chạy khi mất Internet nếu AVD vẫn truy cập được Auth và Firestore Emulator đã cài trên máy tính.

### 27. Tại sao không trình diễn ghi phiếu trên Cloud?

Phiếu thử có thể làm thay đổi thống kê dùng chung. Demo tách package và trỏ tới dự án giả lập `demo-scamshield-vn`. Khi trình diễn, chỉ ghi phiếu ở Demo. Cloud dùng Firebase Spark trong phạm vi ngân sách hiện có. Không triển khai Functions hoặc bật dịch vụ trả phí trong đợt này.

### 28. Các phép thử chứng minh được điều gì?

JVM kiểm tra thuật toán và xử lý trạng thái. Instrumentation kiểm tra những luồng Android đã chạy trên cấu hình ghi trong báo cáo. Firebase Emulator kiểm tra quyền, giao dịch và chuyển tài khoản trong môi trường cô lập. Giải mã ảnh QR tổng hợp chưa kiểm tra ống kính, lấy nét hoặc cấp quyền trên điện thoại thật. Chỉ nêu PASS cho đúng môi trường có bằng chứng.

### 29. Có thể khẳng định ứng dụng đã nhanh hơn không?

Trên Guest Debug AVD, trung vị mở lạnh từ 2.976 lên 6.072 ms qua hai phiên, mỗi phiên năm lượt. Đo lại với cài đặt xen kẽ cho hai bản cũ được 5.542 và 4.797 ms. Bản 0.6 đo sau được 4.848 ms. Chưa thể quy nguyên nhân hay tuyên bố nhanh hơn. Phân biệt khởi động nguội với ấm và nóng. Đối với OCR, phân biệt thời gian hiển thị trạng thái đang đọc với thời gian riêng mô hình xử lý. Việc chỉnh cách đồng bộ bài kiểm thử không chứng minh cải thiện tốc độ sản phẩm.

### 30. Có thể phát hành ngay APK hiện tại không?

Chỉ dùng Guest hoặc Demo khi trình diễn. Cloud Debug dành riêng cho thử nội bộ. Trước khi phát hành phải dùng khóa chính thức của nhóm, kiểm chứng chứng thư, tính lại SHA-256 và thử bản ký trên thiết bị được phép. Không cài trực tiếp APK ghi `unsigned`. Khi chuyển giữa Cloud Debug và Release, cần kiểm tra chữ ký vì hai bản dùng cùng package.

### 31. Vì sao không áp dụng ba dạng chuẩn của SQL cho Firestore?

Đường đọc quyết định cách chia tài liệu. Ví dụ, tổng phiếu cho một khóa được đọc trực tiếp mà không cho phép liệt kê danh tính người báo. Đổi lại phải ràng buộc phiếu, giới hạn thời gian và hai bộ đếm trong cùng lần ghi nguyên tử. Room vẫn dùng khóa ghép và chỉ mục SQLite. Không tự đồng bộ hai kho này.

### 32. Hai kết quả cùng điểm có dùng chung lời giải thích được không?

Chỉ khi biểu diễn chuẩn giống hệt. Điểm không nằm trong prompt. Hai URL cùng điểm nhưng khác mã tín hiệu dùng hai khóa. Máy tính lại SHA-256, đối chiếu chuỗi chuẩn, kế hoạch và hạn dùng. Thay từ điển hoặc luật phải tăng phiên bản trước khi phát hành.

### 33. Tại sao không cho ứng dụng tự xuất bản lời giải thích dùng chung?

Một client bị sửa có thể đầu độc dữ liệu của người khác. Rules chỉ cho đọc theo khóa hợp lệ, không liệt kê. Publisher dùng Admin SDK bị giới hạn tại Emulator. Vì Admin SDK bỏ qua Rules, server thật phải có IAM riêng và bước kiểm duyệt nguồn. Chưa có publisher production.

### 34. Một cảnh báo có chắc chắn đến đúng một lần không?

Không. Dấu claim trong giao dịch giúp ngăn lần gửi lặp. Tiến trình có thể dừng sau khi ghi claim. Cảnh báo vẫn nằm trong hộp thư. Thử trigger trên Emulator và mock FCM không xác nhận giao tin thật.

### 35. Đo được gì khi dùng cache?

Trên hai tài khoản Demo, đọc Room ngoại tuyến mất 1,868 và 2,989 ms. Đọc Firestore Emulator và ghi Room mất 71,022 và 24,903 ms. Mỗi trường hợp chỉ đo một lần. Test trượt cả hai tầng dùng hàm thay thế. Không suy ra thời gian của Google từ các phép đo đó.

### 36. Làm sao biết đây là phản hồi Gemini mới?

Giao diện phân biệt nguồn. Probe nội bộ chỉ đạt nếu trả FRESH, không chấp nhận ROOM hoặc SHARED. Mô phỏng trên Demo chỉ giúp kiểm tra cách trình bày. Hiện chưa có bằng chứng API thật thành công trên bản này.

## Bản đồ bằng chứng khi cần mở mã

| Chủ đề | Vị trí trong kho |
|---|---|
| Luật, URL và giải thích | `domain/RuleEngine.kt`, `domain/UrlRules.kt`, `feature/scan/OfflineExplanation.kt` |
| Ngưỡng, khóa và phiếu | `domain/UrlReportTarget.kt`, `feature/ScanViewModel.kt`, `data/remote/FirestoreCommunity.kt` |
| Ảnh và lưu trữ | `data/ocr/MlKitBillTextRecognizer.kt`, `domain/BillParser.kt`, `data/local/HistoryDatabase.kt` |
| Phân quyền và cảnh báo | `data/remote/FirestoreFamily.kt`, `feature/family/ForegroundFamilyNotifications.kt`, `firestore.rules` |
| Dữ liệu và phạm vi thử | `app/src/test/resources/evaluation/rule-engine-v1.tsv`, `docs/SPRINT_RULES.md`, `PHYSICAL_DEVICE_TEST_GUIDE.md`, báo cáo kiểm thử cuối |

Các đường dẫn Kotlin ở bảng này tính từ `app/src/main/java/vn/scamshield/`. Các đường dẫn còn lại tính từ thư mục gốc của kho.
