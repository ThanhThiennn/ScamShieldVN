# Cache giải thích · 0.8

## Tách phiên bản luật

Đường dẫn nhập thông tin bằng tiếng Việt có dấu và mã hóa phần trăm được kiểm tra theo cùng điều kiện thương hiệu đã có. Vì ngữ nghĩa nhận dạng thay đổi, CacheVersions.rules tăng 3 → 4. Không sửa model, prompt hoặc feature flag. Ứng dụng chỉ dùng đúng khóa phiên bản hiện hành. Rules cục bộ cho phép client cũ đọc đúng khóa phiên bản 3 và client mới đọc phiên bản 4 nếu hồ sơ thỏa toàn bộ kiểm tra. Điều này không cho phép lấy kết quả của luật cũ bằng khóa mới. Không chuyển dữ liệu cũ, không thay Room.

Công cụ quản trị xuất bản mẫu luật 4 chỉ trên Emulator, từ chối host ngoài loopback. Client không ghi. Chỉ nhà xuất bản được duyệt chịu trách nhiệm về thứ tự canonical chuẩn, Rules kiểm tra phần tử thuộc tập cho phép, không trùng và đối chiếu SHA-256. Android tự tạo chuỗi đã sắp xếp và so sánh chính xác. Không xem hash là bằng chứng nội dung đã được Google xác minh.

## Phạm vi

Bộ luật luôn phân tích đầu vào mới và gán mức trước. Cache chỉ lưu thứ tự giải thích. Cùng tổ hợp tín hiệu, điểm 40 và 60 cùng mức có thể dùng chung kế hoạch vì Gemini không nhận điểm. Thay đổi mức hoặc mã sẽ tạo khóa khác. Không dùng cache này làm bằng chứng an toàn của URL. Không lưu ảnh, nội dung SMS, OTP, địa chỉ, mô tả do người dùng cung cấp, tên tài khoản, ID lượt quét hay điểm vào giá trị dùng chung.

Cloud Debug nội bộ cần `-PfirebaseMode=cloud -PgeminiReady=true`, tài khoản xác minh và sự đồng ý cho từng yêu cầu. Cờ `-PsharedAiCache=true` chỉ dùng sau khi Rules tương thích đã được xét duyệt. Mặc định Cloud dùng Room và bỏ qua tầng dùng chung chưa triển khai. Release khóa Gemini, dùng provider Play Integrity. Guest không khởi tạo repository AI. Nút Demo dựng mô phỏng ngay trên máy, có nhãn và không ghi nhầm kết quả giả vào cache thật. Ca Android riêng trên Demo đi qua cả hai tầng với dữ liệu do Admin SDK xuất bản trên Emulator.

## Định danh và kiểm duyệt

`ExplanationPayload.from` chỉ nhận loại MESSAGE hoặc URL, mức hợp lệ và các hằng mã nằm trong từ điển lời khuyên. Không nội suy giá trị tùy ý. Mỗi mã xuất hiện một lần theo thứ tự sắp xếp. Bản ghi hóa đơn, mức chưa xác định và kết quả không có bằng chứng tương thích bị loại. Biểu diễn UTF-8 dưới đây dùng thứ tự schema, prompt, luật, model, locale, loại, mức, tập mã.

```text
1|1|4|gemini-3.5-flash-lite|vi-VN|MESSAGE|SUSPICIOUS|OTP_REQUEST,PRESSURE
```

Khóa chung là SHA-256 dạng hex chữ thường của chuỗi trên. Chuỗi canonical được so khớp lại ngoài mã băm. Mã tài khoản chỉ tham gia một phép băm riêng, có tiền tố môi trường để phân vùng Room. Đây là định danh giả cục bộ, không phải ẩn danh tuyệt đối. Khi đổi từ điển, prompt, model hoặc luật phải tăng phiên bản tương ứng, cập nhật publisher, Rules và fixture Android cùng lúc. Model là ID ổn định do Google công bố, không ghim được trọng số nội bộ của dịch vụ.

Kết quả mô hình chỉ được chọn primary, secondary và action trong tập mã đầu vào. Hai mã ưu tiên phải khác nhau khi có ít nhất hai tín hiệu. NONE chỉ hợp lệ khi thiếu vị trí. Action phải thuộc hai lựa chọn. Chuỗi tự do, trường thừa, JSON sai, mã lạ và lựa chọn ngoài tín hiệu đều bị loại. UI dựng bốn mục bằng lời khuyên tiếng Việt đã kiểm duyệt. Không dùng văn bản từ nhà cung cấp làm thông báo lỗi.

## Luồng đọc và ghi

1. Kiểm tra người dùng đã xác minh. Gom các yêu cầu cùng scope và khóa đang chạy vào một CompletableDeferred của tiến trình. Người gọi thứ hai chờ kết quả trước. Hủy tác vụ chính giải phóng khóa. Không chống trùng liên thiết bị.
2. Đọc một hàng Room theo khóa kép, kiểm tra schema, thời điểm tạo, hết hạn và kế hoạch. Thời hạn tối đa 7 ngày, có thể đặt ngắn hơn khi tạo repository. Nếu còn hợp lệ, đọc được khi mất mạng. Sai lệch đồng hồ thiết bị có thể làm giảm độ tin cậy của hạn cục bộ.
3. Nếu có mạng và tính năng được cấu hình, đọc đúng một tài liệu Firestore bằng Source.SERVER. Không dùng listener, không đọc danh sách. Kiểm lại UID trước và sau khi chờ. Bản dùng chung hợp lệ được đưa vào Room với hạn gốc.
4. Khi trượt cả hai tầng, mới kiểm giới hạn cục bộ, App Check và gọi model theo yêu cầu. Deadline dịch vụ 25 giây, thao tác cache có giới hạn riêng 2,5 giây. Chỉ thử lại lỗi dịch vụ tạm thời đã nhận diện, tối đa hai lần có giãn cách. Không thử lại tự động khi chạm quota, thiếu quyền, model không khả dụng, lỗi định dạng hay hủy.
5. Chỉ lưu phản hồi thành công đã qua kiểm tra. Mỗi mục kế hoạch tối đa 360 ký tự, canonical tối đa 512. Khi lưu, Room dọn mục hết hạn và giới hạn tổng 100 hàng. Hết hạn không đồng nghĩa xóa vật lý tức thì. Lỗi cache không chặn giải thích tại máy. Đăng xuất làm mất quyền đọc của hồ sơ cũ, không tự xóa lịch sử của họ.

## Quản trị chỉ trên Emulator

Trong phiên có FIRESTORE_EMULATOR_HOST trỏ 127.0.0.1 và dự án demo-scamshield-vn, chạy từng lệnh sau. Công cụ chỉ có một fixture tổng hợp đã duyệt, không nhận dữ liệu tùy ý hoặc thông tin tài khoản.

```powershell
node functions/cache-admin.js publish
node functions/cache-admin.js preview
node functions/cache-admin.js prune
```

Preview đếm tối đa 50 tài liệu hết hạn. Prune xóa theo lô với điều kiện lastUpdateTime để không xóa nhầm mục vừa được làm mới. Không bật TTL có phí, không có tác vụ xuất bản hay dọn dẹp production. Admin SDK vượt qua Rules, vì vậy một publisher thật cần IAM riêng và quyết định triển khai riêng. Không cấp quyền ghi cho Android.

Nguồn đối chiếu gồm [Firebase AI Logic](https://firebase.google.com/docs/ai-logic), [bảng giá](https://firebase.google.com/docs/ai-logic/pricing), [model](https://firebase.google.com/docs/ai-logic/models), [App Check](https://firebase.google.com/docs/ai-logic/production-checklist), [điều khoản Gemini](https://ai.google.dev/gemini-api/terms) và [quyền Admin SDK](https://firebase.google.com/docs/firestore/security/rules-conditions).
