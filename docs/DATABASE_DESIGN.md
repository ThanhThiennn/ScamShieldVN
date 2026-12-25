# Thiết kế dữ liệu ScamShield VN 0.8

## Cơ sở kiểm toán 0.8

Không đổi version 3, bảng hoặc index. Lược đồ xuất đủ 1.json, 2.json và 3.json. Mỗi ScanRow lưu kết quả và tín hiệu được phép, không lưu SMS, URL hay ảnh đầu vào. UID dùng cho phân vùng nghiệp vụ. Guest dùng chung vùng khách trong cùng bản cài Android. Không có khóa ngoại giữa scan và plan vì kế hoạch có thể hết hạn, dùng lại cho nhiều lượt và không quyết định mức cảnh báo.

Chạy python -B tools/qa/check_room.py trên SQLite 3.53.4 trong bộ nhớ. Dùng DDL từ JSON và hai bước migration thực tế của HistoryDatabase.kt. Hàng cũ giữ nguyên, hai trường số tiền mới bằng null. Đối chiếu bảng và danh sách index với khởi tạo mới. Với 1.000 dòng mỗi chủ, 20 trang × 50 có 1.000 ID khác nhau cho chủ A kể cả khi trùng timestamp. Xóa một ID của A không xóa ID tương ứng của B. Plan thử được cắt còn 100 hàng, loại đúng hạn, không truy cập qua phạm vi khác. Đây là thử nghiệm SQL riêng, cần đọc cùng kiểm thử Room trên Android.

EXPLAIN QUERY PLAN dùng index_scans_owner_createdAt. SQLite vẫn dùng B-tree tạm cho khóa sắp xếp cuối là id khi timestamp trùng. Truy vấn cache tìm bằng PK kép. Chưa có số đo đủ để tăng chi phí ghi bằng một index mới. LIMIT 51 gồm một dòng báo còn trang. OFFSET trên dữ liệu thay đổi có thể dịch vị trí giữa hai trang, không bảo đảm snapshot xuyên nhiều lần tải.

## Đọc ghi từ xa

Kiểm tra từng truy vấn thực tế. Trang phiếu dùng con trỏ timestamp và ID, tối đa 10. Trang gia đình giới hạn 25, giữ ID con trỏ đi cùng kết quả để không áp dụng trang cũ khi quay về đầu. Cảnh báo đọc 20 bản mới nhất. Khi HIGH, duyệt trang có thời hạn, xử lý từng nhóm tối đa bốn tác vụ ghi song song. Mỗi người nhận cần xác nhận quan hệ trong giao dịch riêng. Số đọc/ghi tăng theo số quan hệ, không tuyên bố chi phí cố định. Thống kê đọc theo số loại lý do cố định. Tra cứu tự nguyện tối đa ba khóa phân biệt. Không thêm collection, listener, TTL hoặc index production.

Kiểm tra schema và truy vấn trong mã không thay thế kiểm tra index trên dự án thật. Chưa thay đổi chỉ mục production. Nếu cần quay về 0.7 thì dùng nhánh mã được duyệt và giữ dữ liệu v3. Bản cũ sẽ không tái sử dụng khóa luật 4. Không ép hạ phiên bản Android trên thiết bị có dữ liệu.

## Rà soát 0.7

Không thay cột, khóa hoặc truy vấn Room v3. Giữ migration không phá dữ liệu. Không tạo bảng cho phương thức đăng nhập. [Phân vùng](backend/20_uid.svg) gắn với UID bất biến khi liên kết thành công. Email và tên hiển thị có thể thiếu hoặc thay đổi. Hai phiên khác UID không đọc chung lịch sử hoặc kế hoạch AI trong Room. Phiên khách trên cùng hồ sơ Android vẫn dùng chung lịch sử khách.

Firestore sử dụng cache RAM, giới hạn truy vấn và phân quyền theo UID. Khi đổi tài khoản, UI phải hủy listener và không dùng kết quả cũ để cấp quyền. Không có thao tác chuyển dữ liệu theo email. Cache chung chỉ cho đọc đúng bản ghi còn hạn đã công bố, cấm ghi từ client. Không đổi thiết kế hai tầng.

Thay đổi backend là bổ sung pushOwners. Đăng ký cũ thiếu ánh xạ hợp lệ sẽ bị bỏ qua, cần đăng ký lại có thử thách. Không backfill theo dữ liệu client. Khi rollback cần tắt đường gửi trước khi quay lại handler cũ vì handler cũ không kiểm tra quyền sở hữu. Duy trì inbox, không xóa dữ liệu hàng loạt. Không có thay đổi production trong đợt này.

## Dữ liệu nào là nguồn chính?

| Nghiệp vụ | Nguồn chính | Phạm vi | Đồng bộ |
|---|---|---|---|
| Phiên, email xác minh | Firebase Authentication | Một tài khoản | ID token được làm mới sau xác minh. Quyền thực tế còn được Rules kiểm tra. |
| Kết quả phân tích | RuleEngine, UrlRules hoặc BillAmounts | Một lượt | Room lưu bản kết quả để xem lại. Không đồng bộ lịch sử lên Firestore. |
| Kế hoạch giải thích | Kế hoạch được kiểm tra với tín hiệu hiện tại | Tổng quát | Đọc Room rồi có thể đọc bản đã duyệt trên Firestore. Không ghi ngược từ Android. |
| Phiếu cộng đồng | Phiếu riêng và bộ đếm của Cloud Firestore | UID và khóa mục | Ghi nguyên tử bốn tài liệu khi trực tuyến. |
| Quan hệ và hộp cảnh báo | links và inbox trong Cloud Firestore | Các thành viên hoặc người nhận | Listener trong phiên. FCM chỉ là kênh báo có sự kiện. |
| Đăng ký push, claim | Admin SDK | Thiết bị, người nhận | Chỉ backend được ghi. Triển khai thật đang bị khóa. |

Room là lớp truy cập cơ sở dữ liệu SQLite quan hệ. Lợi ích là truy vấn lịch sử ngoại tuyến, ràng buộc khóa và migration có thể kiểm tra. Firestore là kho NoSQL theo tài liệu, thích hợp cho trạng thái chia sẻ giữa các tài khoản và cập nhật nguyên tử. Không có giao dịch phân tán giữa SQLite và Firestore. Xóa lịch sử không thu hồi phiếu hay xóa cảnh báo. Lỗi mạng không làm mất kết quả luật cục bộ.

## Room và migration

HistoryDatabase là singleton trên applicationContext, tệp scan-history.db. ScanDao, AiCacheDao, RoomHistory và AndroidPlanCache nằm sau các màn hình. Lược đồ xuất tại app/schemas/vn.scamshield.data.local.HistoryDatabase/{1,2,3}.json. V1 có scans, v2 thêm hai cột tiền nullable bằng ALTER TABLE. V3 thêm ai_cache và chỉ mục hạn dùng, giữ nguyên scans. Không có destructive migration. Kiểm thử nâng v1 qua cả hai bước và nâng riêng v2 có số tiền đã lưu.

- scans dùng PK (owner, id). Index (owner, createdAt) phục vụ lọc hồ sơ và sắp xếp. Hai dòng trùng thời điểm phân xử bằng id DESC. Không lập thêm index cho từng bộ lọc khi chưa có số đo về chi phí.
- Một truy vấn lấy kết quả mới nhất. Trang lịch sử lọc loại, QR và mức ở SQL, LIMIT 51 cho 50 dòng và một dòng báo còn trang sau. OFFSET = 50 × số trang từ 0. Danh sách thay đổi trong lúc chuyển trang có thể làm dịch biên. Sau khi xóa hết trang cuối, ViewModel quay lại trang đầu. Xóa tất cả áp dụng toàn hồ sơ, có bước xác nhận.
- ai_cache dùng PK (scope, cacheKey), index expiresAt. Cache là dữ liệu có thể dựng lại. Nhiều lượt quét có thể dùng chung một kế hoạch, bản ghi kế hoạch được phép hết hạn độc lập. Vì vậy không có FK giữa hai bảng và không tham chiếu SQL tới Firebase UID.
- Dùng tài khoản khác sẽ đổi owner và phạm vi ViewModel. Guest dùng chung một hồ sơ trong cùng bản cài. Room chưa mã hóa riêng, ứng dụng tắt Android backup. Không lưu ảnh hoặc SMS gốc. Số tiền trên biên lai có thể còn trên máy cho đến khi xóa.

## Mô hình Firestore và truy vấn

Tài liệu liên hệ qua ID dạng chuỗi và đường dẫn xác định được từ UID. Trường link là ID, không có kiểu DocumentReference được lưu. Không có FK hay xóa tầng tự động. Mô hình ưu tiên truy cập theo nghiệp vụ thay vì áp dụng 3NF. Số đếm được lưu lặp để cho phép đọc mà không liệt kê danh tính người bỏ phiếu.

| Truy vấn | Giới hạn | Đặc điểm index |
|---|---:|---|
| votes cá nhân | 10 | at DESC, documentId DESC. Cursor giữ giây, nano giây và khóa. |
| links | 25 | array-contains members, sắp theo documentId, startAfter. |
| alerts | 20 | at DESC, chỉ hộp thư của chủ sở hữu. |
| targets và trends | 1 mỗi get | Tra tối đa ba khóa phân biệt theo lượt, sáu lý do cố định khi xem thống kê. |
| Cache | 1 | get theo ID. Dọn trên Emulator lọc expiresAt và giới hạn 50. |

Kiểm kê API quản trị chỉ đọc ngày 24/12/2026 trên (default) trả 0 chỉ mục tổng hợp và 1 cấu hình trường ghi đè, không còn trang tiếp theo. Chưa xác minh tác động cấu hình đó bằng truy vấn production. Kho không khai báo firestore.indexes.json. Không phát hiện truy vấn buộc tạo composite index mới trong các đường chạy đã xem. Firestore Emulator không chứng minh cấu hình index của dự án thật. Trước khi phát hành cần kiểm tra riêng lỗi FAILED_PRECONDITION, danh sách index và cấu hình miễn lập chỉ mục. Không áp cấu hình index rỗng lên dự án.

## Điểm kiểm toán

Không có vòng truy vấn đọc tên hồ sơ cho từng dòng. Gửi HIGH duyệt từng trang liên kết rồi kiểm tra từng quan hệ trong transaction trước khi gửi. Đây là chi phí theo số người nhận, xử lý tối đa bốn đồng thời với deadline tổng. Đọc lại trước thông báo giúp loại trường hợp đã thu hồi quyền. Trends có sáu lượt đọc cố định. Lookup đã bỏ khóa trùng. Listener dùng callbackFlow, awaitClose, conflate và StateFlow theo vòng đời. Trạng thái từ cache được đánh dấu offline. Giao dịch không được xếp hàng gửi lại dưới UID khác.

Liên kết hủy chặn ghi mới, không thu hồi cảnh báo đã nhận. Phiếu, bộ đếm và cảnh báo chưa có thao tác tự xóa toàn bộ tài khoản. Xóa tài khoản Auth riêng không làm sạch subcollection. Quy trình quản trị tương lai cần khóa phiên, kiểm kê quyền và subcollection, xác định chính sách đếm và lưu giữ, sao lưu có kiểm soát rồi mới xử lý từng UID. Không có thao tác chuyển đổi hàng loạt trong phiên này.

## Tương thích và quay lui

Rules mới chỉ bổ sung phạm vi đọc cache và siết kiểu event. Không sửa tài liệu cũ. Dùng Emulator trước, kiểm tra cả client cũ và mới, duyệt thủ công trước khi deploy. Có thể tắt sharedAiCache, giữ Room, phục hồi bản Rules đã xét duyệt sau khi được phép. Không cài APK 0.5 lên tệp SQLite v3. Khi cần quay lui hãy giữ schema v3 và hoàn nguyên phần logic trên bản có versionCode mới, hoặc dùng thiết bị thử riêng chứa bản cũ.

Nguồn [Room migration](https://developer.android.com/training/data-storage/room/migrating-db-versions), [Firestore indexes](https://firebase.google.com/docs/firestore/query-data/index-overview), [Firestore transactions](https://firebase.google.com/docs/firestore/manage-data/transactions). Xem thêm DATA_DICTIONARY.md và AI_CACHE_DESIGN.md.
