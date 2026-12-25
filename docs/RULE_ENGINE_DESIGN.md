# Bộ luật 5 · giải thích cục bộ

Tín hiệu được chọn theo [taxonomy](SCAM_TAXONOMY.md) và chỉ dùng development để xem lỗi. Mô hình cộng điểm là heuristic hỗ trợ sàng lọc, không ước lượng xác suất. Từ đơn như ngân hàng, công an hoặc chuyển khoản thiếu ngữ cảnh để suy ra ý định.

1. Kiểm tra độ dài trước và sau NFKC. Bỏ format, trích URL, tách khỏi phần tìm từ khóa. Chuẩn hóa O.T.P, dấu thanh, đ và khoảng trắng.
2. Tách mệnh đề, kiểm tra yêu cầu, phủ định, cảnh báo hoặc nhập mã cục bộ. Giới hạn cửa sổ và độ lặp. Ví dụ d016 và d082 cho thấy thông báo phòng tránh dễ bị tính như yêu cầu.
3. Giữ một lý do trả trước, ưu tiên phục hồi tiền → nhiệm vụ → vay → quà → cọc → chung. Loại đề nghị chuyển đã tính khi đổi tài khoản hoặc ứng tiền. Không cộng PRESSURE lần nữa chỉ vì giục chuyển. D037–060 gợi ý thiếu phí thu hồi và CTV, d061 cho thấy cam kết lãi kèm đầu tư cần được ưu tiên hơn lời hứa chung.
4. Gộp tín hiệu URL theo ID, cộng điểm và giới hạn 100. LOW dưới 35, SUSPICIOUS 35–69, HIGH từ 70. Cộng đồng tùy chọn một lần, ngoài benchmark. Trả ScanResult với mô tả tĩnh và hành động. Không lưu nội dung vào evidence.

|ID|Điểm|Bằng chứng quan sát và hướng xử lý|
|---|---:|---|
|OTP_REQUEST, IDENTITY|40, 35|Đòi mã bí mật hoặc giấy tờ. Dừng chia sẻ|
|AUTHORITY, PRESSURE|15, 20|Tự xưng kèm yêu cầu hoặc thúc giục. Gọi kênh chính thức|
|NEW_ACCOUNT, TRANSFER_REQUEST|35|Đổi nơi nhận, hoàn tiền lạ, lý do cuộc gọi, từ thiện riêng hoặc giục chuyển. Xác minh độc lập|
|REWARD|20 hoặc 35|Hứa thưởng hoặc đầu tư kèm bảo đảm. Kiểm tra bên mời|
|ADVANCE_PAYMENT|35|Thu phí hoặc đặt cọc có điều kiện. Dừng nạp|
|SIDELOAD, REMOTE_ACCESS|35|Cài ngoài kho, điều khiển máy. Từ chối cấp quyền|
|RECEIPT_PRESSURE|35|Thúc giao khi chưa báo có. Kiểm tra biến động trong ngân hàng|
|COMMUNITY|10 hoặc 20|Phiếu chưa xác minh. Đối chiếu thêm|

Xem [luật URL](URL_SECURITY_DESIGN.md). Tín hiệu là bằng chứng mẫu khớp, taxonomy là nhãn theo bối cảnh, không tự gán mọi nhóm từ tín hiệu. Có thể sót lỗi gõ, câu xa nhau, phủ định nhiều tầng, thương hiệu lạ. Chưa phân tích âm thanh, ảnh giả hay mã máy. Room v3 lưu tín hiệu JSON id/description/points, score và level không đổi. Không đổi schema, giữ UID và lịch sử, cache tăng rules từ 4 lên 5, không sửa model, mẫu prompt hoặc bật dịch vụ.
