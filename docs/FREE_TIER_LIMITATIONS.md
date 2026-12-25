# Giới hạn vận hành với ngân sách 0 đồng

## Đợt 0.7

Đọc metadata xác nhận billing vẫn tắt. Không kích hoạt dịch vụ, không deploy, không yêu cầu Gemini thật. Functions Node 22 chạy ở Emulator. Safe Browsing dùng transport thay thế. Việc bật nhà cung cấp đăng nhập yêu cầu quản trị viên và tài khoản thử hợp lệ. Kiểm tra lại điều kiện áp dụng trước khi mở cho người dùng bên ngoài.

## Quyết định cho bản 0.6 · 24/12/2026

- Lần đọc cấu hình gần nhất cho thấy billingEnabled=false, freeTier=true, App Check được thực thi cho AI Logic, API Functions và Safe Browsing tắt. Không deploy, không bật TTL. Thông tin bên dưới là ảnh chụp lịch sử về quota, không bảo đảm còn lượt.
- Bản thử nội bộ chỉ dùng Gemini Developer API nếu đáp ứng [điều khoản](https://ai.google.dev/gemini-api/terms), bao gồm độ tuổi, mục đích chuyên môn, đối tượng và khu vực. Không dùng sự đồng ý trong ứng dụng để suy ra quyền phân phối cho công chúng. Dịch vụ miễn phí có thể sử dụng đầu vào và đầu ra để cải thiện sản phẩm, kể cả đánh giá bởi con người. Xem AI_CACHE_DESIGN.md. Kiểm thử gọi thật bản 0.6 bị chặn. Không suy ra thành công từ yêu cầu lịch sử.
- [hashes.search](https://developers.google.com/safe-browsing/reference/rest/v5/hashes/search) cần chuẩn hóa URL và biểu thức host/path, tiền tố bốn byte, đối chiếu toàn bộ hash trả về, tôn trọng cacheDuration cả khi rỗng và ghi nguồn theo điều khoản. Chưa có backend được duyệt để giữ khóa, giới hạn quota, kiểm tra điều khoản và chống lạm dụng. Không có lời gọi trong bản 0.6. Không tìm thấy kết quả cũng không chứng minh URL an toàn.
- Firestore shared cache chỉ bật trên Demo với máy chủ giả lập. Khi bật trên Cloud trong tương lai, một lần trượt Room có thể thêm một lần đọc tài liệu và chi phí đọc khi không có bản ghi. Không lắng nghe liên tục.

## Ghi nhận ngày 23/12

Chỉ dùng Spark. Ngày kiểm tra lại 23/12/2026, dự án scamshieldvn-mmb có billingEnabled=false và database mặc định freeTier=true. Không liên kết thanh toán, không tạo database khác, không bật PITR, backup, TTL, API tính phí hoặc triển khai Functions. Khi có lời mời nâng cấp hoặc không xác định được tình trạng ngân sách, dừng thao tác cloud. Dùng Demo hoặc Khách để tiếp tục.

## Hạn mức

Theo [bảng giá Firestore](https://firebase.google.com/docs/firestore/pricing), một database được hưởng 1 GiB lưu trữ, 50.000 lần đọc, 20.000 lần ghi, 20.000 lần xóa mỗi ngày và 10 GiB truyền ra mỗi tháng. Quota theo ngày đặt lại quanh nửa đêm giờ Thái Bình Dương. Xem [điều kiện Spark](https://firebase.google.com/docs/projects/billing/firebase-pricing-plans). Kiểm tra lại Console trước khi chạy thực tế. Quota dùng chung cho dự án và có thể cạn do lạm dụng. Không cam kết dịch vụ luôn sẵn sàng.

| Thao tác | Chi phí truy cập dự kiến ở tầng SDK khi thành công |
|---|---|
| Mở màn cộng đồng | Không tự đọc báo cáo và thống kê |
| Tra cứu | Một get theo khóa khi nhấn, đợi 350 ms, giữ một kết quả theo mã băm trong RAM tối đa 10 giây của màn hiện tại |
| Tra cứu từ kết quả | Tối đa 3 get khi nhấn, mỗi loại một khóa. Không đọc thêm sau khi thành công trên cùng kết quả. Không suy luận không có phiếu khi lỗi |
| Báo cáo | Giao dịch đọc phiếu rồi ghi phiếu, hạn mức, đếm mục tiêu và đếm loại. Giới hạn 60 giây ở giao diện và Rules. Nhớ tối đa 20 mã băm đã báo trong phiên màn hình để tránh truy vấn lặp. Không tự tải lại 6 bộ đếm |
| Thống kê | Sáu get khi người dùng yêu cầu. Chờ 30 giây sau thành công, 5 giây sau lỗi. Cho phép làm mới sau khi gửi |
| Lịch sử báo cáo cá nhân | Tối đa 10 mục/trang. Dùng con trỏ thời gian và ID tài liệu, không offset, không công khai người báo |
| Hộp thư | Một listener dùng chung cho hồ sơ đã xác minh khi có màn hình hoạt động, 20 cảnh báo gần nhất. Số chưa đọc chỉ tính trong cửa sổ này |
| Quản lý liên kết | Listener theo trang 25 liên kết khi mở quản lý. Quét HIGH đọc theo trang, có thời hạn chờ, chỉ gửi đến liên kết đang active. Mỗi người nhận có một lần đọc kiểm tra trạng thái và hai ghi trong giao dịch |
| Thông báo cục bộ | Mặc định tắt. Chỉ khi bật và có cảnh báo mới trong phiên đang mở mới đọc lại liên kết, gộp cập nhật đồng thời |
| Đánh dấu đã đọc | Một cập nhật, chỉ chủ hộp thư, không đổi ngược |

Đây là dự toán thao tác, chưa đo Usage thực. Rules get/exists/getAfter, index entries, truy vấn rỗng, cập nhật listener, kết nối lại và retry có thể làm số lượt tính quota khác bảng. Tắt listener khi không còn subscriber. Không polling. Giao dịch giới hạn ba lần thử theo SDK. Hết thời gian không bảo đảm ghi chưa thành công. Kiểm tra lại trước khi thử lại. Với RESOURCE_EXHAUSTED, ngừng thao tác và kiểm tra Usage, không tạo vòng lặp gửi.

## Ba cách thông báo

1. Hộp thư Firestore lưu sự kiện HIGH tối thiểu, hiển thị trong app. Demo dùng Auth và Firestore Emulator. Cloud sử dụng Rules phát hành ngày 22/12/2026.
2. Thông báo Android cục bộ là tùy chọn theo phiên trong Quản lý người thân. Cần ứng dụng đang mở, quyền thông báo, dữ liệu mới từ server và liên kết còn hiệu lực. Không phát bù cho dữ liệu cũ hoặc snapshot đầu tiên. Không bảo đảm hiện khi mất mạng, sau xoay hoặc khi Android chặn. Người dùng vẫn xem hộp thư.
3. FCM có source Android và backend để học kiến trúc. Client bị khóa trong bản Spark. [Triển khai Firebase Functions cần Blaze](https://firebase.google.com/docs/functions/get-started), nằm ngoài ngân sách. Không chạy backend thật, không gửi push nền, không có server key trong APK. Test gateway dùng hàm thay thế trong test cục bộ.

## AI, dịch vụ URL và mô hình

- [Firebase AI Logic](https://firebase.google.com/docs/ai-logic/pricing?api=dev) và [bản phát hành SDK](https://firebase.google.com/support/releases) cho phép dùng Gemini Developer API với model ổn định gemini-3.5-flash-lite trên Spark theo [bảng giá hiện hành](https://ai.google.dev/gemini-api/docs/pricing). Chỉ cân nhắc tạo văn bản. Phải kiểm tra lại tại thời điểm bật. Không tự chuyển provider hoặc model. Ngày 23/12, [App Check](https://firebase.google.com/docs/app-check) được thực thi cho AI Logic. Đã gọi Gemini Developer API thật trên bản QA Cloud Debug. Không dựa vào sự sẵn có của quota để trình diễn. Khi hết lượt, giữ giải thích cục bộ. Giữa hai lần bấm cần 15 giây, tối đa hai lần bấm cho mỗi kết quả trong một phút. Kể cả thử lại tự động, tối đa ba lần gọi cho mỗi kết quả và bốn lần tổng cộng trong một phút của tiến trình. Đây là giới hạn phía ứng dụng, không thay thế quota máy chủ.
- Đồ án phi thương mại phù hợp phạm vi xem xét [điều khoản Safe Browsing](https://developers.google.com/safe-browsing/terms). Chưa có backend miễn phí tin cậy để giữ credential, kiểm soát quota và đảm bảo thông báo nguồn, độ mới, quyền riêng tư. Không tích hợp hoặc gọi thử, không gỡ link ngắn. UI chỉ nêu dấu hiệu luật và phiếu cộng đồng.
- 48 mẫu hồi quy không đủ huấn luyện hay đánh giá độc lập LiteRT. Đã có [thí nghiệm CC BY 4.0](SMS_EXPERIMENT.md) với dữ liệu ngoài. Cần bộ nhãn phân biệt tin rác với lừa đảo. Chỉ xem xét khi đánh giá được sai số theo nhóm, độ trễ, RAM và kích thước APK trên thiết bị thật.

## Quyền truy cập và quota

[Quota Firebase AI Logic](https://firebase.google.com/docs/ai-logic/quotas) và quota Gemini Developer API là hai giới hạn riêng. Service Usage trả về 100 yêu cầu generate_content mỗi phút theo người dùng, project và vùng. Free tier 3.5 Flash-Lite là 15/phút, 500/ngày và 250.000 token đầu vào/phút. 3.8 Flash là 5/phút, 20/ngày và 250.000 token đầu vào/phút. Đây là giá trị cấu hình tại thời điểm đọc, không phải số lượt còn lại hoặc chứng nhận đủ điều kiện. Không chuyển sang 3.8 khi có dấu hiệu hạn chế gói. Xem [quy định quyền truy cập free tier](https://ai.google.dev/gemini-api/docs/troubleshooting#free-tier-unavailable).

[Safe Browsing v5](https://developers.google.com/safe-browsing/reference) miễn phí với mục đích phi thương mại theo điều khoản, cần tuân thủ cảnh báo và ghi nguồn. Lookup URL có thể làm lộ đường dẫn và chuỗi truy vấn. hashes.search dùng tiền tố băm bốn byte sau bước chuẩn hóa, vẫn cần bảo vệ credential và tuân thủ cache. Theo [khuyến nghị của Google](https://docs.cloud.google.com/docs/authentication/api-keys-best-practices), không đưa khóa vào mã client. Chưa có nơi giữ khóa đáp ứng ràng buộc chi phí và quyền riêng tư. Không gửi URL hoặc hash đến dịch vụ này.
