# Rà soát bộ luật và tra cứu cộng đồng

Đối chiếu bản bàn giao `9a79099` với nhánh hoàn thiện ngày 24/12/2026. Các ví dụ dùng dữ liệu tổng hợp, không truy cập website hoặc gửi báo cáo cộng đồng.

## 1. Cách tính điểm

[RuleEngine.kt](../app/src/main/java/vn/scamshield/domain/RuleEngine.kt) xử lý văn bản dài tối đa 5.000 ký tự theo giới hạn của chuỗi Kotlin. Ứng dụng chuẩn hóa NFKC, bỏ ký tự định dạng, tách URL rồi phân tích các cụm từ sau khi đưa về chữ thường và bỏ dấu. Luật xét phủ định, ngữ cảnh nhập mã trong ứng dụng và yêu cầu chuyển tiếp. [UrlRules.kt](../app/src/main/java/vn/scamshield/domain/UrlRules.kt) phân tích địa chỉ HTTP(S), chuẩn hóa tên miền quốc tế hóa, xét tên miền, phần thông tin người dùng trước dấu @ và đường dẫn. Địa chỉ thiếu giao thức được phân tích với HTTPS mặc định.

| Điểm mỗi tín hiệu | Mã tín hiệu và điều kiện chính |
|---:|---|
| 45 | `LOOKALIKE` tên miền dễ nhầm với thương hiệu, `MISLEADING_USER` tên miền thương hiệu ở trước @ |
| 40 | `OTP_REQUEST` yêu cầu mã hoặc mật khẩu |
| 35 | `IDENTITY` xin giấy tờ, `NEW_ACCOUNT` đổi nơi chuyển tiền, `ADVANCE_PAYMENT` yêu cầu trả trước, `REMOTE_ACCESS` điều khiển từ xa hoặc chia sẻ màn hình, `APK` đường dẫn tệp cài đặt |
| 25 | `IP_LOGIN` địa chỉ IP kèm đường dẫn đăng nhập hoặc nhập mã |
| 20 | `PRESSURE` thúc giục, đe dọa, `REWARD` hứa thưởng hoặc lợi nhuận |
| 15 | `AUTHORITY` tự xưng đại diện kèm yêu cầu nhạy cảm hoặc thúc giục, `BRAND_LINK` tên miền mẫu, `SHORT_LINK` dịch vụ rút gọn, `URL_SIGNAL` nhóm dấu hiệu cấu trúc |
| 10 hoặc 20 | `COMMUNITY` chỉ sau khi người dùng yêu cầu tra cứu. Lấy số phiếu cao nhất trong tối đa ba khóa. Một hoặc hai phiếu cộng 10, từ ba phiếu cộng 20. Không có phiếu thì giữ nguyên. |

Mỗi loại tín hiệu chỉ cộng một lần trong một lượt quét. Nhiều lý do cấu trúc URL thuộc cùng nhóm `URL_SIGNAL` chỉ đóng góp tổng cộng 15 điểm. Tổng được giới hạn trong 0–100. Điểm dưới 35 thuộc LOW, từ 35 đến 69 thuộc SUSPICIOUS, từ 70 đến 100 thuộc HIGH. Ví dụ, lời hứa trúng thưởng kèm yêu cầu gửi OTP ngay cho 20 + 40 + 20 = 80 điểm. Các con số này là trọng số do nhóm quy định. Ứng dụng không ước lượng xác suất lừa đảo.

Kết quả đối chiếu bill không có điểm. Khi HIGH chỉ phát sinh do 1–2 phiếu nâng mức, [ScanViewModel.kt](../app/src/main/java/vn/scamshield/feature/ScanViewModel.kt) cần xác nhận bổ sung để gửi cảnh báo cho người thân. Việc gửi vẫn phụ thuộc liên kết đã được chấp thuận và điều kiện phía Firestore.

## 2. Lỗi tái hiện được và tiêu chí hồi quy

Kiểm tra ban đầu gọi các lớp JVM đã biên dịch của bản bàn giao tại máy. Cột cuối mô tả điều kiện kiểm thử trong [FinalSignalsTest.kt](../app/src/test/java/vn/scamshield/domain/FinalSignalsTest.kt). Kết quả thực thi được ghi theo đợt build trong [nhật ký nghiệm thu](../PROGRESS.md).

| Mức ảnh hưởng | Đầu vào và hành vi cũ | Điều kiện sau sửa |
|---|---|---|
| Cao | `https://vietcombank.example/dang-nhap` được phép chuyển sang bước xác nhận mở từ QR. Quy tắc đã xét từ khóa đăng nhập trên máy chủ nhưng chưa kết hợp tên thương hiệu trên máy chủ với đường dẫn đăng nhập. | Tên thương hiệu ở tên miền ngoài miền chuẩn kèm đường dẫn xác thực kích hoạt `LOOKALIKE` một lần, 45 điểm. QR không cung cấp thao tác mở ngoài. Không suy diễn từ query, fragment hoặc thương hiệu chỉ xuất hiện trong đường dẫn. |
| Cao | “Tôi là công an. Hãy đọc cho tôi mã xác nhận” được 0 điểm vì danh sách tên mã thiếu “mã xác nhận”. “Gửi cho tôi: mã OTP” cũng được 0 điểm do tách mệnh đề tại dấu hai chấm. | Lần lượt 55 và 40 điểm. Chỉ nối dấu hai chấm trong yêu cầu liền trước tên mã. Vẫn xét phủ định và hướng dẫn nhập mã tại ứng dụng đang mở. |
| Trung bình | Trên JVM, “SỐ TÀI KHOẢN” viết hoa và “STK” có số chia nhóm bằng dấu cách có thể tạo khóa PHONE cho số tài khoản có đầu số di động. Điều này có thể gắn phiếu của đối tượng khác vào kết quả quét. | [UrlReportTarget.kt](../app/src/main/java/vn/scamshield/domain/UrlReportTarget.kt) xử lý chữ hoa tiếng Việt và nhóm 2–4 chữ số phân cách bằng một khoảng trắng, giữ tổng 6–20 chữ số và số 0 đầu. Bỏ qua chuỗi số gắn nhãn có nhóm mơ hồ hoặc quá giới hạn. Phân biệt số di động riêng được ngăn cách rõ ràng. |

Không thay ngưỡng, trọng số, nhãn mẫu hay danh sách thương hiệu. Các tình huống mới chỉ là ca kiểm thử có chủ đích. Giới hạn còn lại gồm tên miền hợp pháp có thể mang tên trùng thương hiệu, cụm từ viết cách khác mẫu, số tài khoản có dấu phân cách khác và nội dung đích sau chuyển hướng.

## 3. Đối chiếu bộ hồi quy 48 mẫu

[Dữ liệu cố định](../app/src/test/resources/evaluation/rule-engine-v1.tsv) gồm 24 SMS và 24 URL. Mỗi nhóm có 12 mẫu nhãn SCAM và 12 mẫu nhãn BENIGN. [RuleEngineEvaluationTest.kt](../app/src/test/java/vn/scamshield/domain/RuleEngineEvaluationTest.kt) dùng ngưỡng 35, không tra cứu cộng đồng. Ma trận dưới đây là mốc bàn giao từ XML JVM Debug và Release, dùng để so sánh khi chạy lại.

| Nhãn theo kịch bản | Cảnh báo từ 35 điểm | Dưới 35 điểm |
|---|---:|---:|
| SCAM | TP = 22 | FN = 2 |
| BENIGN | FP = 2 | TN = 22 |

| Nhóm | TP | FP | TN | FN | Precision | Recall | F1 |
|---|---:|---:|---:|---:|---:|---:|---:|
| SMS | 12 | 0 | 12 | 0 | 100% | 100% | 100% |
| URL | 10 | 2 | 10 | 2 | 83,3% | 83,3% | 83,3% |
| Gộp theo số mẫu | 22 | 2 | 22 | 2 | 91,7% | 91,7% | 91,7% |

Precision = TP / (TP + FP). Recall = TP / (TP + FN). F1 = 2TP / (2TP + FP + FN). Ba chỉ số bằng nhau trong từng hàng do số FP bằng số FN. Đây là bộ hồi quy tổng hợp đã biết khi phát triển. Kết quả không cho phép suy rộng ra tỷ lệ phát hiện lừa đảo thực tế.

### Bốn trường hợp dự đoán sai ở mốc bàn giao

| Mẫu | Nhãn và điểm | Nguyên nhân | Quyết định |
|---|---|---|---|
| U10 | BENIGN, 35 | `internal-tools.apk` là tệp cài đặt nội bộ theo kịch bản. URL chỉ cung cấp đuôi APK, không chứng minh nguồn phân phối. | Giữ cảnh báo tệp cài đặt. Không miễn trừ theo tên tệp. |
| U11 | BENIGN, 45 | `lazad.example` được giả định là cửa hàng độc lập. Nhãn tên miền thiếu chữ a cuối so với lazada. | Giữ quy tắc khoảng cách một thao tác trên nhãn. Không tạo ngoại lệ riêng cho mẫu. |
| U18 | SCAM, 0 | `account-service.example/confirm` được giả định chứa trang mạo danh. Không có thương hiệu hoặc cấu trúc thuộc luật hiện tại. | Không chấm điểm chỉ vì từ “confirm”. Trang hợp lệ cũng có thể dùng đường dẫn này. |
| U20 | SCAM, 15 | `tinyurl.com` ẩn đích đến. Bộ luật chỉ thấy dấu hiệu rút gọn. U09 cũng là URL rút gọn nhưng được gán nhãn BENIGN. | Giữ cảnh báo riêng cho liên kết rút gọn và chặn thao tác mở từ QR. Không theo chuyển hướng. |

Để đánh giá độc lập cần tập kiểm định có nhãn lừa đảo được xác minh, tách nhóm mẫu gần trùng và giữ kín trong quá trình hiệu chỉnh. [Thí nghiệm SMS cũ](SMS_EXPERIMENT.md) gộp spam với lừa đảo nên không thể dùng thay tập kiểm định đó. Mô hình logistic của thí nghiệm chưa tích hợp vào ứng dụng.
