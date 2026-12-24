# QR · ranh giới giữa nhận dạng và thao tác

Đối chiếu 25/12/2026 với [About the photo picker](https://developer.android.com/training/data-storage/shared/photopicker) cập nhật 22/12/2026, [Scan barcodes with ML Kit on Android](https://developers.google.com/ml-kit/vision/barcode-scanning/android) không xác định ngày công bố. Dùng PickVisualMedia ImageOnly với fallback của AndroidX và model com.google.mlkit:barcode-scanning 17.3.0 đóng gói cùng ứng dụng. Không yêu cầu quyền truy cập toàn bộ thư viện.

~~~mermaid
flowchart TD
    A[CameraX] --> D[ML Kit QR rawValue]
    B[Photo Picker] --> C[Ảnh có giới hạn và EXIF]
    S[Chia sẻ một ảnh] --> Q{Lựa chọn}
    Q --> O[OCR biên lai]
    Q --> C
    C --> D
    D --> M{Số mã khác nhau}
    M -->|0| E[Chọn lại]
    M -->|Nhiều| P[Chọn một mã]
    P --> R{Loại dữ liệu}
    M -->|1| R
    R --> V[Thanh toán chỉ xem tại máy]
    R --> W[Wi-Fi SMS TEL khác chỉ thông báo]
    R --> T[Văn bản chờ người dùng]
    R --> U[URL dùng chung UrlRules]
    U --> H{Được xem xét mở}
    H -->|Không| X[Chặn]
    H -->|Có| F[Xác nhận và kiểm tra lại kết quả]
~~~

Đọc content URI một lần dưới 12 MiB hoặc bằng ngưỡng. Dùng cùng snapshot cho bounds, EXIF và bitmap. Lấy mẫu lũy thừa hai tới xấp xỉ 4,5 MP, cạnh tối đa 4096. OCR giữ 2,5 MP. IO ngoài main, timeout hợp tác 15 giây. Hủy job cũ khi chọn lại, chờ ML Kit hoàn thành trước recycle nếu đã chuyển bitmap. Provider chặn đọc có thể trì hoãn hủy, không bảo đảm thời gian cứng. ViewModel theo route, UI thu StateFlow theo vòng đời. Camera giữ frame gần nhất, đóng sau khi xử lý. Ảnh quá lớn có mã rất nhỏ vẫn có thể bị bỏ sót.

Chỉ cho phép chuyển văn bản và URL vào màn hình phân tích qua thao tác chủ động. Cách ly chuỗi thanh toán nghi vấn, xem [VietQR](VIETQR_PARSER_DESIGN.md). Không hiển thị bí mật Wi-Fi hoặc chi tiết tài khoản. Không chạy scheme. [Máy phân tích URL](URL_SECURITY_DESIGN.md) xuất canonical ASCII, host và miền đăng ký. Chỉ hiện bước xác nhận mở khi URL đạt điều kiện, điểm 0 và không kiểm tra cộng đồng. So lại ID và URI sau khi xác nhận. Lọc handler HTTPS BROWSABLE không ràng buộc authority, yêu cầu mặc định phù hợp hoặc một ứng viên duy nhất. Nếu không có trình duyệt phù hợp, báo lỗi. Không xác minh nội dung tại đích.

## Số đo 25/12/2026

|Đại lượng|Kết quả|Phạm vi|
|---|---|---|
|URL parser và quyết định|120/120 cho mỗi tiêu chí|30 authority × 4 path/query, JVM|
|Phân loại QR|40/40|QrSecurityTest trên rawValue|
|Chặn mở|38/38 chặn, 2/2 chỉ cho xác nhận|Cùng 40 ca, không mở mạng|
|VietQR|38/38 và check 29B1|Oracle Python riêng, gồm trường lỗi và ngoài phạm vi|
|Giải mã ảnh có mã|14/14|Năm biến thể URL, một ảnh hai mã, tám ảnh bổ sung qua scanImage. Thành công nếu đọc đủ để đạt oracle tương ứng|
|Ảnh trống|1/1 không phát hiện|Tách riêng khỏi tỷ lệ giải mã|
|Picker và chia sẻ|Đạt trên AVD|Chọn và hủy, OCR và QR, lỗi quyền mô phỏng, hủy coroutine. Camera thật chưa thử|
|Rủi ro lừa đảo|Đo riêng|[Báo cáo](EVALUATION_REPORT.md), không cộng các tỷ lệ kỹ thuật|

AVD sdk_gphone64_x86_64 Android 16 API 36. Guest Debug 0.8 (7), mã 261dbb7. 23 ca Android gồm 3 SharedImage, 3 QrDecode, 3 QrPhoto, 8 BillOcr, 6 RoomHistory. Chạy bổ sung 1 QrPhotoTest.offlinePayloadFixtures sau khi thêm ảnh, tổng 24. Hộp xác nhận 0 điểm được kiểm tra bằng UI và hủy. Không thử chuyển sang trình duyệt thật. Ảnh và video AVD đặt ngoài Git theo [hướng dẫn](PHYSICAL_QR_TEST_GUIDE.md).

## Chi phí Guava và ICU4J

So cùng mã trước nâng cấp, Guest Debug trước và sau chỉ thêm hai dependency. Kích thước 92.808.706 → 105.721.173 byte (+12.912.467). Bản cuối 105.805.455 byte. Đo lại đúng gói vn.scamshield.guest trên AVD dữ liệu riêng bằng am start -W -S, sau ba giây đọc dumpsys meminfo. Loại thử nghiệm ban đầu chạy nhầm gói. Bốn lần COLD theo thứ tự cố định.

|Bản|TotalTime ms|TOTAL PSS KiB|Trung vị ms / KiB|
|---|---|---|---|
|Trước|3478, 3021, 3081, 2875|134782, 134639, 136657, 137424|3051 / 135719,5|
|Chỉ thêm thư viện|3692, 4128, 3900, 3237|134663, 137448, 138646, 138920|3796 / 138047|

Đây là chi phí quan sát chung trước lần phân tích đầu, chưa tách từng thư viện hoặc đỉnh bộ nhớ khi khởi tạo ICU. Cỡ mẫu rất nhỏ, ảnh hưởng cache, tải máy và swap, không quy toàn bộ chênh lệch cho dependency. Không suy sang điện thoại. Độ trễ ấm của luật đo riêng trong báo cáo.
