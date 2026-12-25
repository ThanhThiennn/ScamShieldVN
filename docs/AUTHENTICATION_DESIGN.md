# Thiết kế xác thực 0.8

## Chờ, hủy và chuyển phiên

AuthViewModel loại yêu cầu khi đang bận. Chờ tối đa 25 giây cho thao tác thông thường, 120 giây cho quy trình cần bộ chọn danh tính, tối đa 5 giây để dọn phiên phụ. authDeadline phân biệt timeout do chính nó đặt và hủy của scope cha. Giao diện báo cần kiểm tra phiên sau timeout. Đổi UID xóa mật khẩu và trạng thái hiển thị. Ô xác nhận mật khẩu khóa khi đang gửi.

Các lệnh đăng ký, đăng nhập, xác thực lại, liên kết, gỡ và gửi thư đi qua cổng thao tác của FirebaseAccounts. Chấm dứt coroutine chờ không hủy một Task đã gửi cho Firebase. Cổng vẫn giữ đến khi SDK báo xong. Không chấp nhận gửi lặp khi kết quả cũ chưa rõ. AuthStateListener vẫn là nguồn phiên, kết quả muộn có thể cập nhật phiên thực. Cổng nằm trong đối tượng repository của phiên ứng dụng, không điều phối nhiều thiết bị. Lỗi vô hiệu hóa từ thao tác cũ không tự đăng xuất UID mới.

AuthRepository giữ hợp đồng email hiện có. FirebaseAccounts triển khai các thao tác cần AuthCredential trong data.remote. socialAction dùng hàm truyền vào để kiểm tra trình tự với dữ liệu giả. Không lưu credential trong trạng thái UI hoặc hồ sơ. Credential Manager và LoginManager được gọi ở src/cloud sau thao tác chủ động. Chọn bản thử và kiểm thử nhà cung cấp theo MANUAL_SETUP_CHECKLIST.md.

## Chủ thể và hồ sơ

Firebase Authentication là nguồn chính của phiên và định danh. FirebaseAccounts ánh xạ FirebaseUser sang Account gồm uid, email (chuỗi trống khi thiếu), verified, displayName tùy chọn giới hạn 100 ký tự, tập phương thức không trùng, createdAt và lastLoginAt tính theo mili giây từ metadata. Không tải ảnh đại diện, không lưu bản sao thông tin cá nhân hay tự tạo updatedAt khi SDK không cung cấp. Không có kho hồ sơ tùy chỉnh cần đồng bộ. Đăng nhập lặp lại đọc cùng UID, không tạo thêm tài liệu, không ghi đè tên do người dùng đặt. Không cho phép ghi users/{uid} từ Android.

Mỗi lần thay UID, AuthViewModel dọn ViewModelStore của hồ sơ, thông báo và bộ đếm gửi lại thư. Compose khóa theo owner. Bản nháp, trường nhập mật khẩu và hiệu ứng đăng nhập không được lưu qua rememberSaveable. AuthStateListener theo dõi trạng thái của Firebase SDK và được hủy trong onCleared. Phiên được SDK phục hồi theo chính sách của Firebase. Ứng dụng không tự lưu mật khẩu, OAuth credential hoặc ID token trong Room, Firestore hay nhật ký. Không bảo đảm xóa tức thì mọi bộ nhớ do SDK quản lý.

## Đăng nhập và bảo vệ dữ liệu

- Email và mật khẩu vẫn dùng Firebase Authentication. Đặt lại mật khẩu trả thông báo trung tính. Tài khoản mới cần xác minh và tải lại ID token. Ánh xạ lỗi không hiển thị chuỗi lỗi của SDK.
- Cloud dùng Credential Manager 1.6.0 và googleid 1.1.1. Người dùng bấm nút trước khi yêu cầu GetSignInWithGoogleOption. Chỉ nhận GoogleIdTokenCredential đúng kiểu. Firebase nhận GoogleAuthProvider credential. Google ID 1.2.1 đòi Kotlin metadata 2.4 nên không dùng với toolchain hiện tại.
- Facebook Login 19.1.0 sử dụng ActivityResultRegistry, callback SDK và FacebookAuthProvider. Loại FacebookInitProvider, tắt auto-init, sự kiện tự động và thu thập mã quảng cáo. Chỉ khởi tạo khi bấm. Đóng phiên SDK phụ sau khi nhận credential. Chưa thử các luồng native app, trình duyệt và khôi phục khi hệ thống hủy Activity với ứng dụng Meta thật.
- Các nút bị khóa khi chưa có dữ liệu cấu hình cục bộ. Phát hiện cấu hình tại build không bảo đảm provider đã bật trên Console. Dùng tài nguyên logo đóng gói trong SDK khi khả dụng. Không có trang điều khoản hoặc xóa dữ liệu được công bố, chưa phát hành đại trà.
- Guest không tạo FirebaseAccounts. Guest và Demo dùng mã thay thế từ src/offline không thực hiện OAuth. Demo chỉ cho đăng nhập email thông qua Auth Emulator. Các ca giả lập socialAction xác minh điều phối, không chứng minh SDK trả credential thực.

## Liên kết an toàn

Đăng nhập và liên kết có hai đường riêng. socialAction không tra cứu danh sách tài khoản theo email. Người dùng đang đăng nhập xác thực lại bằng mật khẩu ScamShield hoặc phương thức xã hội hiện tại, chọn nhà cung cấp mới, sau đó gọi linkWithCredential trên chính FirebaseUser. Kiểm tra UID trước và sau thao tác. Không tự chuyển sang tài khoản vừa chọn nếu có xung đột. Chính sách xử lý trùng email tại Firebase còn phụ thuộc cấu hình liên kết và mức tin cậy nhà cung cấp. Không tự thực hiện hợp nhất trong ứng dụng.

Chỉ hiển thị thao tác gỡ phương thức xã hội khi có email đã xác minh và phương thức mật khẩu. Yêu cầu xác nhận và xác thực mật khẩu, reload trước unlink. Không gỡ mật khẩu. Chưa hỗ trợ gỡ giữa hai tài khoản chỉ có phương thức xã hội. Firebase không cung cấp giao dịch xuyên suốt thao tác mở hộp thoại, gọi SDK và cập nhật dữ liệu Android. Nếu bị gián đoạn thì tải lại hồ sơ, không lặp mù yêu cầu liên kết.

Hủy trình chọn không thay đổi điểm, lịch sử hay tài khoản. Lỗi quyền, thiếu tài khoản, lỗi mạng và cần xác thực lại có thông báo riêng. Khi Firebase trả mã phiên hết hạn, bị vô hiệu hoặc ID token sai trong thao tác tài khoản, ứng dụng đăng xuất. Không cam kết phát hiện vô hiệu hóa tức thì khi ngoại tuyến. Đăng xuất thu hồi ràng buộc push nếu dùng, signOut, yêu cầu Credential Manager xóa trạng thái lựa chọn và gọi logOut của SDK Meta nếu đã khởi tạo. Không xóa tài khoản hệ thống.

## Nguồn và sơ đồ

Xem [cấu hình và nguồn nhà cung cấp](SOCIAL_AUTH_SETUP.md), [Google](backend/16_google.svg), [Facebook](backend/17_facebook.svg), [liên kết](backend/18_link.svg), [vòng đời](backend/19_session.svg) và [UID](backend/20_uid.svg).
