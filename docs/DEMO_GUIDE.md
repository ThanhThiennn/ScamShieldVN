# Trình diễn ScamShield VN trong 5 hoặc 10 phút

## Trình diễn 0.8 ngoại tuyến

Dùng Guest Debug trong HANDOFF_0_8. Mở Tin nhắn, dùng mẫu và phân tích. Giải thích mức CAO ở 80 điểm từ tín hiệu tại máy. Kiểm tra Lịch sử và Luyện phản xạ. Ở Quét QR có thể minh họa từ chối quyền. OCR chỉ đọc chữ. Không dùng ảnh thật của người khác. Nếu máy chiếu gặp sự cố, dùng ảnh AVD trong Hinh_anh và nói rõ đó là ảnh đã chụp.

Demo Debug dùng Firebase Emulator và giải thích mô phỏng. Cloud Debug chưa có cấu hình OAuth hoàn chỉnh. Dùng [checklist](../MANUAL_SETUP_CHECKLIST.md) để xác định phần có thể trình diễn thật. Phần dưới đây là kịch bản 0.7.

## Kịch bản 0.7 trong 90 giây

1. Guest → Tin nhắn → Dùng mẫu → Phân tích. Nêu lý do 80 điểm và cách xác minh qua kênh chính thức. Không nhấn liên kết mẫu.
2. Cloud trên AVD riêng, tắt mạng → Khách → Đăng nhập. Chỉ hai nút chưa cấu hình, giải thích điều kiện OAuth. Đổi chủ đề tối và cỡ chữ 130% hoặc dùng ảnh cloud_login và dark_buttons. Tiếp tục không cần tài khoản.
3. Dùng sơ đồ 18 và 20 để minh họa xác thực lại và giữ UID. Không mô phỏng đăng nhập thành công trước lớp. Khi không có Emulator, dùng sơ đồ 21 và 22 thay cho việc gửi thông báo thật.
4. Nếu Demo đã nối Emulator, chạy lại SMS mẫu, chỉ rõ nhãn mô phỏng. Không yêu cầu Gemini thật.


> “Một người mua gửi ảnh đã chuyển khoản và giục giao hàng. Một người khác yêu cầu đọc mã OTP ngay để nhận quà. Trước khi hành động, chúng ta có thể kiểm tra được gì ngay trên điện thoại?”

**Sơn** phụ trách tin nhắn, URL, QR, chia sẻ, giải thích và luyện tập. **Thiên** phụ trách đối chiếu bill, lịch sử, Firebase, cộng đồng và người thân. Khi trình diễn hai máy, Thiên điều khiển máy A và Sơn điều khiển máy B ở đoạn liên kết. Mọi ví dụ dưới đây là dữ liệu tổng hợp.

## Điểm bổ sung ở bản 0.6

Trên Demo, mở Tin nhắn → Dùng mẫu → Phân tích. Sau khi thấy 80 điểm, cuộn đến phần giải thích tại máy rồi chọn **Xem giải thích mô phỏng**. Chỉ rõ nhãn mô phỏng. Điểm vẫn là 80. Không trình diễn bằng Cloud Debug nội bộ.

Nếu được hỏi về backend, mở DATABASE_TEST_REPORT.md và sơ đồ 13, 14. Hai tài khoản tổng hợp đã đọc một kế hoạch chung, mỗi tài khoản lưu đúng vùng của mình rồi đọc lại ngoại tuyến. Đây là phép thử instrumentation riêng. Bấm nút mô phỏng trên UI không ghi vào cache sản phẩm. Khi không có emulator, dùng Guest để kiểm tra nội dung và mở ảnh demo_gate.png làm minh chứng có chú thích.

## Chọn môi trường trước khi chiếu

| Bản | Cách nhận biết | Dùng trong buổi bảo vệ |
|---|---|---|
| Demo | Trang chủ có dòng **Bản Demo**, package `vn.scamshield.demo` | Kịch bản chính. Auth và Firestore chạy trên máy tính. **Chỉ ghi phiếu mẫu tại đây.** |
| Guest | Trang chủ có dòng **Bản Khách**, package `vn.scamshield.guest` | Dự phòng ngoại tuyến. Không có biểu mẫu đăng nhập. Mục Cộng đồng và Người thân giải thích giới hạn và dẫn về kiểm tra cục bộ. |
| Cloud | Package `vn.scamshield`, kết nối dịch vụ thật | Để đóng trong cả hai kịch bản. Không dùng làm môi trường thử hoặc nơi ghi phiếu. |

**Chữ “Khách” trên nút tài khoản chưa đủ để nhận biết bản cài.** Người chưa đăng nhập trên Demo hoặc Cloud cũng có thể thấy nút này. Kiểm tra dòng mô tả ngay dưới tiêu đề Trang chủ trước khi thao tác.

## Chuẩn bị trước 15 phút

1. Kiểm tra tên gói và SHA-256 theo `APK_MANIFEST.md` cùng thư mục APK. Cài `ScamShieldVN-demo-debug.apk` và `ScamShieldVN-guest-debug.apk` trên máy trình diễn Android 8.0 trở lên. Ưu tiên AVD API 36 riêng cho Demo. Khi cập nhật qua ADB, dùng `install -r` với đúng máy. Gặp lỗi khác chữ ký thì chuyển sang máy thử phù hợp, không gỡ bản đang chứa dữ liệu. Không cài bản Release chưa ký.
2. Chép `Du_lieu_demo/bill-mau-100000.png` vào Pictures. Mở sẵn `Du_lieu_demo/SMS.txt` và `Du_lieu_demo/URL.txt` trên máy tính. Đặt hai ảnh QR trên màn hình khác nếu camera đã được thử trước. Trong kho mã, ba ảnh gốc nằm trong `test-fixtures/`.
3. Trên máy tính đã cài Firebase CLI, Java và các bộ giả lập, kiểm tra cổng 9099, 8080 rồi chạy lệnh dưới đây từ **gốc mã nguồn** có `firebase.json` và `firestore.rules`. Nếu cổng đã có dịch vụ khác, xác định phiên của nhóm trước khi dùng. Không dừng dịch vụ của người khác. Giữ terminal chạy và không chiếu cửa sổ này.

```powershell
firebase.cmd emulators:start --project demo-scamshield-vn --only auth,firestore
```

4. APK Demo dùng `10.0.2.2` trên AVD để đến Auth 9099 và Firestore 8080 của máy tính. Dùng cùng phiên giả lập cho A và B. Không chạy bộ test Rules trên phiên trình diễn vì bộ test làm trống dữ liệu thử. Khi chỉ có bộ APK và thiếu môi trường này, chọn kịch bản Guest.
5. Trong bản Demo, chọn **Tài khoản → Tạo tài khoản** cho hai danh tính tổng hợp của nhóm. Mở liên kết xác minh do Auth Emulator in trên máy tính, trở lại ứng dụng và bấm **Kiểm tra xác minh**. Nếu trình giả lập vừa khởi động lại với dữ liệu trống, đăng xuất phiên thử cũ rồi tạo lại tài khoản thử. Không đưa mật khẩu, email, liên kết xác minh hay mã người dùng vào ảnh, slide hoặc hồ sơ nộp.
6. Chuẩn bị liên kết tại **Trang chủ → Bảo vệ người thân → Quản lý người thân**. Đối chiếu mã riêng giữa hai máy ngoài màn chiếu. A nhập mã B, chọn **Mời liên kết → Xác nhận**. B đối chiếu mã A rồi chọn **Đồng ý liên kết → Xác nhận**. Kiểm tra cả hai cùng thấy **Đang bảo vệ lẫn nhau**. Với bản 5 phút làm sẵn bước này. Với bản 10 phút chỉ chuẩn bị mã trước rồi thực hiện lời mời ở phút thứ sáu.
7. Trên B, vào **Quản lý người thân → Bật thông báo cục bộ**, cho phép nếu Android hỏi, chọn **Xem cảnh báo** và chờ tải xong. Giữ B ở tiền cảnh trong phiên này. Đợi ít nhất 60 giây kể từ cảnh báo thử trước cùng chiều. Nếu máy không đủ RAM để chạy hai AVD, dùng phương án một máy dưới đây.
8. Chọn URL dòng 2 chưa có phiếu trên Emulator. Nếu đã dùng `/bv01` khi diễn tập, thay phần đường dẫn bằng `/bv02`. Dùng chính xác cùng địa chỉ khi gửi và phân tích. Không chỉ đổi phần sau dấu `?` hoặc `#` vì khóa đối chiếu bỏ qua các phần này.

## Kịch bản 5 phút

| Phút | Người trình bày | Thao tác và ý chính |
|---|---|---|
| 0:00–0:30 | Thiên | Nêu hai tình huống mở đầu, chỉ dòng **Bản Demo**. Nêu rõ tài khoản và dữ liệu trực tuyến đang chạy trên máy tính. |
| 0:30–1:35 | Thiên | A mở **Đối chiếu bill**, nhập `90000`, chọn ảnh mẫu. Trong lúc đọc ảnh, giải thích xử lý tại máy. Chọn gợi ý **100.000 ₫**, phân biệt phí 2.000 ₫. Chọn **Xác nhận và đối chiếu**. Kết quả kỳ vọng **Sai lệch số tiền** với chênh lệch 10.000 ₫. Vẫn cần tự kiểm tra số dư ngân hàng. |
| 1:35–2:25 | Sơn | Trên A chọn **Tin nhắn → Dùng mẫu → Phân tích**. Chỉ ba dấu hiệu cộng 40 + 20 + 20 = 80 điểm và phần **Giải thích trên thiết bị**. Đọc một khuyến nghị cụ thể. |
| 2:25–3:10 | Thiên và Sơn | Cho xem hộp cảnh báo của B sau khi đã liên kết. Chỉ thời gian và lời cảnh báo chung, che mã tài khoản. B chọn **Đánh dấu đã đọc**. Giải thích điều kiện hiện thông báo cục bộ và việc không có FCM nền. |
| 3:10–4:15 | Thiên | Trên A kiểm tra lại nhãn Demo, mở **Cộng đồng → Liên kết**, dán URL mẫu đã chuẩn bị, **Tra cứu**, chọn lý do **Giả danh**, bấm **Báo cáo cho cộng đồng → Xác nhận gửi**. Thử gửi lặp cùng đối tượng để minh họa chống trùng. |
| 4:15–5:00 | Sơn | Vào **Liên kết URL**, dán đúng URL vừa dùng, **Phân tích** rồi **Tra cứu báo cáo**. Khi có đúng một phiếu, điểm từ 30 lên 40. Nêu giới hạn của phiếu chưa xác minh và chốt lời khuyên kiểm tra độc lập. |

## Kịch bản 10 phút

| Phút | Người trình bày | Thao tác và ý chính |
|---|---|---|
| 0–1 | Thiên | Đặt tình huống và chỉ ranh giới dữ liệu trên sơ đồ kiến trúc. Thông tin đầu vào do người dùng cung cấp. Room nằm trên thiết bị. Auth và Firestore của bản Demo đang được giả lập. |
| 1–2 | Sơn | Chọn **Tin nhắn → Dùng mẫu → Phân tích** rồi so với dòng 4 của `SMS.txt`. Giải thích phủ định và ba mức điểm. 80 điểm là tổng trọng số. Với câu nhắc không gửi mã, 0 điểm chỉ cho biết chưa khớp luật. |
| 2–3 | Sơn | Mở **Liên kết URL → Dùng mẫu**. Điểm 30 có hai dấu hiệu, nhãn **Mức thấp · Cần lưu ý**. Nếu đã thử được camera, quét `qr-url.png`, kiểm tra máy chủ, chọn **Kiểm tra URL → Phân tích** rồi hủy ở hộp xem trước nếu có. Nếu chưa thử được camera, chia sẻ dòng 3 của `URL.txt` từ ghi chú vào Demo và chỉ ra bản nháp trước khi phân tích. |
| 3–4 | Thiên | Chạy đối chiếu 90.000 và 100.000 đồng như trên. Giải thích gợi ý có thể sai, các trường được sửa tay và tùy chọn **Lưu là không đủ dữ liệu** khi bỏ trống số tiền trên ảnh. |
| 4–5 | Thiên | Chỉ trên Demo, gửi một phiếu theo bước của bản 5 phút. Chọn **Xem thống kê** và **Xem báo cáo của tôi**. Nêu một phiếu mỗi tài khoản cho mỗi mục, tối thiểu 60 giây giữa hai lần gửi thành công. |
| 5–6 | Thiên và Sơn | A mời B, B đọc nội dung đồng thuận rồi xác nhận. Dừng chia sẻ màn hình khi hiển thị mã. B kiểm tra quyền, bật thông báo cục bộ, quay về **Xem cảnh báo** và chờ đồng bộ. |
| 6–7 | Sơn và Thiên | A **phân tích mới** SMS mẫu mức HIGH. B kiểm tra hộp cảnh báo, đánh dấu đã đọc rồi **Quản lý người thân → Hủy liên kết → Xác nhận**. Chỉ ra rằng cảnh báo cũ vẫn còn. |
| 7–8 | Sơn | A phân tích URL đã báo cáo rồi chủ động tra cứu. Điểm kỳ vọng 30 → 40 với một phiếu. Mở **Lịch sử**, lọc **URL** rồi **Bill**. Giải thích cập nhật điểm trên cùng lượt và sự khác nhau giữa xóa lịch sử với phiếu cộng đồng. Không xóa dữ liệu trên máy trình diễn. |
| 8–9 | Thiên | Chỉ khi cả hai máy đã đồng bộ, xác nhận đã hủy và đã qua ít nhất 60 giây từ lần gửi HIGH trước, A quét mới SMS mẫu. Kiểm tra B không có cảnh báo mới. Đối chiếu với kiểm thử Rules, tránh suy luận chỉ từ việc thiếu thông báo hệ thống. |
| 9–10 | Sơn và Thiên | Trả lời câu đầu trong **Luyện phản xạ**. Tóm tắt các phép thử đã có bằng chứng trong báo cáo cuối, phân biệt AVD với phần cứng. Nêu giới hạn của bộ 48 mẫu và kết thúc bằng cách xác minh giao dịch qua kênh độc lập. |

## Xử lý trục trặc

| Tình huống | Cách chuyển kịch bản |
|---|---|
| Chỉ có một AVD | Liên kết A và B trước buổi trình diễn bằng cách chuyển tài khoản. Phân tích HIGH trên A, đăng xuất rồi đăng nhập B ngoài màn chiếu, mở hộp cảnh báo. Bỏ phần thông báo đồng thời. |
| Mạng Internet mất nhưng AVD còn kết nối máy chủ cục bộ | Tiếp tục Demo nếu Auth và Firestore Emulator vẫn phản hồi. Nếu mất cả kết nối cục bộ, chuyển Guest và nói rõ phần đã bỏ qua. |
| Camera không khả dụng | Dán đúng nội dung giải mã trong `Du_lieu_demo/README.md`. Phân biệt thao tác này với kiểm thử ống kính. |
| OCR chậm hoặc không đọc được | Khi còn **Đang đọc ảnh…**, chuyển lời thuyết minh sang sơ đồ OCR. Nếu ứng dụng báo lỗi và hiện ô nhập, nhập tay rồi nói rõ. Nếu chưa có kết quả, dùng ảnh minh chứng sẵn có và nêu đó là lượt trước. |
| Không có thông báo trên B | Xem hộp cảnh báo trước, sau đó kiểm tra trạng thái liên kết, phiên đăng nhập, thời gian gửi, kết nối, công tắc và quyền Android. Nếu hộp thư cũng trống, ghi nhận chưa trình diễn được. |
| Emulator không sẵn sàng hoặc máy yếu | Dùng **Bản Khách**. Thực hiện kịch bản ngoại tuyến sau đây. |

## Phương án ngoại tuyến trong 5 phút

1. **Sơn, 90 giây.** Chỉ dòng **Bản Khách**. Phân tích SMS mẫu rồi câu phủ định. Đọc dấu hiệu và khuyến nghị.
2. **Sơn, 60 giây.** So URL mẫu 30 điểm với URL dòng 3 có dấu hiệu nhái thương hiệu. Giải thích ứng dụng không tải trang đích.
3. **Thiên, 90 giây.** Chạy OCR và mở lại kết quả ở **Lịch sử → Mọi loại → Bill**. Nhắc rằng lịch sử khách dùng chung trên bản cài.
4. **Cả hai, 60 giây.** Chọn một câu **Luyện phản xạ**, giải thích đáp án. Dùng sơ đồ Firestore và bằng chứng kiểm thử trước đó cho phần trực tuyến, nói rõ chưa chạy phần ấy trong lượt này.

Sau buổi trình diễn, đăng xuất đúng tài khoản thử, trả lại thiết lập đã thay đổi và kết thúc phiên giả lập của nhóm khi không còn cần dữ liệu tạm. Không chiếu Logcat, terminal xác thực hoặc thông tin riêng tư. Xem thêm [câu hỏi phản biện](DEFENSE_QA.md).


## Dữ liệu mẫu dán trực tiếp

Khi chưa có thư mục Du_lieu_demo, dùng một dòng mỗi lần. Không truy cập URL. Chỉ ghi phiếu trong Demo với Emulator.

**SMS.txt**

```text
Bạn đã trúng thưởng 5 triệu đồng! Gửi mã OTP ngay để nhận quà.
Gửi mã OTP ngay
Gửi cho tôi: mã OTP
Không bao giờ gửi cho tôi: mã OTP.
Tôi là công an. Hãy đọc cho tôi mã xác nhận
```

**URL.txt**

```text
http://vietbank-login.example
http://vietbank-login.example/bv01
https://vietcombank.example/dang-nhap
https://example.org
https://
```
