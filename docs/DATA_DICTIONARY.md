# Từ điển dữ liệu 0.8

## Đối chiếu thay đổi 0.8

| Thành phần | Kiểu và nguồn | Ý nghĩa |
|---|---|---|
| FeedState.cursor | String? cục bộ trong ViewModel | ID sau cùng của trang trước, null ở đầu. Đổi trang làm mới trạng thái. Không phải field Firestore. |
| canonical, phần thứ ba | Số phiên bản luật ở dạng chữ số trong chuỗi | 4 cho 0.8. Phiên bản cache và prompt vẫn là 1. Khóa băm riêng cho mỗi phiên bản. Không có điểm hay dữ liệu cá nhân trong canonical. |
| email, email_verified | Chuỗi và boolean trong Firebase Auth token | Rules yêu cầu địa chỉ có phần trước và sau @, không khoảng trắng, đã xác minh. Đây là điều kiện bổ sung, quyền sở hữu đến từ UID. |
| pushClaims | Dấu xử lý backend | Một dấu theo event. Thử lại có điều kiện trong chính lần xử lý, không tạo sự kiện mới. |

Không thêm cột Room hoặc trường mới vào tài liệu Firestore. Không chuyển dữ liệu giữa UID.

## Bổ sung 0.7

| Đối tượng | Trường và kiểu | Quy tắc sử dụng |
|---|---|---|
| Account trong bộ nhớ | uid, email dạng chuỗi, verified boolean, displayName tùy chọn, tập phương thức, mốc thời gian từ metadata | FirebaseUser là nguồn chính. Email rỗng không mở quyền cần xác minh. Không có bản sao hồ sơ trong Firestore. |
| pushOwners/{digest} | digest là SHA-256 hex của mã đăng ký thiết bị | Chỉ Admin SDK dùng để tìm chủ thiết bị. Khóa băm vẫn là dữ liệu cần bảo vệ. |
| Giá trị pushOwners | uid, device dạng chuỗi, until dạng số mili giây từ epoch | Ghi khi chứng minh quyền thiết bị. Đối chiếu đủ ba trường với đăng ký trước khi gửi. Không có TTL tính phí. Bản ghi hết hạn có thể còn lưu, cần quy trình dọn riêng. |
| webRiskFixture | sample dạng chuỗi flag hoặc unlisted | Chỉ Emulator, kết quả mock. Không lưu URL hay kết quả vào Firestore. |

Không lưu mật khẩu hoặc OAuth credential. Mã đăng ký thiết bị phục vụ FCM là dữ liệu riêng backend, khác chứng thực đăng nhập.

Đối chiếu HistoryDatabase.kt, RoomHistory.kt, FirestoreCommunity.kt, FirestoreFamily.kt, firestore.rules, functions/handlers.js, functions/cache-admin.js và PlanCache.kt. Các trường dưới đây là bắt buộc, trừ mục có dấu ?. Thời điểm phía Android dùng mili giây Unix dạng Long. Firestore dùng Timestamp trừ các mốc nội bộ của đăng ký push.

## SQLite · HistoryDatabase v3

| Bảng | Cột | Kiểu SQLite | Ý nghĩa |
|---|---|---|---|
| scans | owner, id | TEXT, TEXT | PK kép. guest hoặc user:UID và mã lượt kiểm tra. |
| scans | type | TEXT | MESSAGE, URL, BILL. QR được phân loại theo nội dung. |
| scans | score | INTEGER? | 0–100 cho SMS và URL. Bill không có điểm. |
| scans | level | TEXT | LOW, SUSPICIOUS, HIGH, UNKNOWN. |
| scans | signalsJson | TEXT | Mảng các đối tượng có id, description dạng chuỗi và points dạng số. Không lưu văn bản được quét. |
| scans | advice, status | TEXT, TEXT | Lời khuyên của ứng dụng và COMPLETE, PARTIAL hoặc ERROR. |
| scans | createdAt, fromQr | INTEGER, INTEGER | Thời gian và cờ Boolean 0/1. |
| scans | billExpected, billActual | INTEGER?, INTEGER? | Số đồng dự kiến và đọc lại. Giá trị thiếu không tự chuyển thành 0. |
| ai_cache | scope, cacheKey | TEXT, TEXT | PK kép. Mã hồ sơ cục bộ theo môi trường và mã nội dung tổng quát. |
| ai_cache | canonical, plan | TEXT, TEXT | Tối đa 512 và 360 ký tự. Plan JSON chỉ gồm ba mã đã kiểm chuẩn. |
| ai_cache | createdAt, expiresAt | INTEGER, INTEGER | Kiểm tra hạn khi đọc, không dùng bản hết hạn. |

Không có khóa ngoại. Index index_scans_owner_createdAt và index_ai_cache_expiresAt. Signal nằm trong cùng bản kết quả, không có truy vấn JOIN theo mô tả. Giới hạn điểm và nghiệp vụ do Kotlin kiểm tra, không phải CHECK constraint của SQLite.

## Cloud Firestore · (default)

Ký hiệu {u} là UID người dùng. {k} gồm loại URL, PHONE hoặc BANK_ACCOUNT, dấu gạch dưới và 64 ký tự hex thường. {r} thuộc IMPERSONATION, PHISHING, ADVANCE_FEE, INVESTMENT, JOBS, OTHER. {event} có 20 chữ cái hoặc chữ số. Các đường dẫn dưới đây tính từ gốc documents.

| Đường dẫn | Trường và kiểu | Quyền hoặc liên hệ |
|---|---|---|
| reportLimits/{u} | target string, reason string, at timestamp | Đối tượng và lý do của phiếu gần nhất. Chủ đọc trực tiếp. Mốc ghi cách tối thiểu 60 giây. |
| reportLimits/{u}/votes/{k} | reason string, at timestamp | Một UID chỉ tạo một lần trên mỗi khóa. Không cho sửa hay xóa. Chủ đọc, list tối đa 10. |
| targets/{k} | count int | Tổng phiếu theo đối tượng. Tăng 1 theo giao dịch, chỉ cho get. |
| trends/{r} | count int | Tổng phiếu theo lý do, không phải số theo ngày. |
| links/{a}~{b} | members list[string,string], state string, at timestamp | a mời b, hai UID khác nhau dài 8–128 ký tự trong tập chữ, số, gạch dưới, gạch nối. pending → active. at là thời điểm tạo lời mời. Bên nhận chấp thuận, hai bên được gỡ. |
| inbox/{u}/alerts/{event} | link string, sender string, read bool, at timestamp | Người gửi phải nằm trong liên kết active. Người nhận được đọc và cập nhật read từ false thành true. Không có SMS, điểm, số tiền hay danh tính ngoài cặp UID. |
| inbox/{u}/limits/{sender} | event string, at timestamp | Chốt hạn gửi theo cặp và chiều. Chỉ ghi đồng thời với sự kiện, không cấp quyền đọc client. |
| inbox/{u}/pushClaims/{event} | at timestamp | Claim xử lý của Admin SDK. Giá trị sao từ thời gian sự kiện. |
| pushRegistrations/{u} | last number, entries map | Backend duy trì tối đa 5 thiết bị. Mốc last dùng mili giây. Không client nào được đọc hoặc ghi trực tiếp. |
| pushRegistrations/{u}.entries[device] | token string, until number, proof? string | Khóa thiết bị do app sinh. Token 32–4096 ký tự. Có proof khi chờ xác nhận trong 5 phút. Sau xác nhận bỏ proof, hạn 30 ngày. |
| ai_explanation_cache/{hash} | cacheKey string, canonical string, plan map, createdAt timestamp, expiresAt timestamp | Bản ghi tổng quát trên Emulator. Chỉ get trực tiếp bởi tài khoản xác minh, không list và không client write. |
| ai_explanation_cache/{hash}.plan | primary, secondary, action đều string | Mã chuẩn. Không có tác giả, UID, điểm hay văn bản phản hồi tự do. |

inbox/{u} là tiền tố đường dẫn, không yêu cầu có tài liệu cha. Các quan hệ logic dùng chuỗi ID thay vì tự động nối tài liệu. Không có collection hồ sơ để liệt kê email. Firebase Authentication quản lý danh tính, mật khẩu không được lưu trong Room hay Firestore. Token FCM khác ID token đăng nhập và chứng thực App Check.

## Dữ liệu ngoài cơ sở dữ liệu

- Session của Firebase Auth được SDK quản lý. Bộ nhớ đệm Firestore dùng MemoryCacheSettings. Đổi UID thay thế ViewModelStore của hồ sơ. Không gọi clearPersistence để xóa dữ liệu người dùng.
- SharedPreferences phục vụ ràng buộc thiết bị và các mã sự kiện đã nhận gần đây. Token do Firebase Messaging SDK quản lý. Đăng ký push nền hiện tắt.
- Ảnh và dữ liệu OCR tạm dùng cho màn đối chiếu. Chỉ số tiền sau xác nhận có thể vào scans. Không dùng ảnh để xác thực giao dịch.
- Khóa SHA-256 của số điện thoại hoặc STK có thể bị dò theo miền giá trị nhỏ. Không công khai khóa hay gọi dữ liệu này là vô danh tuyệt đối.
