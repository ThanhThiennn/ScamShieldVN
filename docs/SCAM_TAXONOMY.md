# Phân loại nghiệp vụ v1

Đề xuất của nhóm tổng hợp các cảnh báo A–D trong [sổ nguồn](DATASET_SOURCES.md). A mô tả ba nhóm, ở đây tái tổ chức theo bốn bối cảnh xử lý. Một kịch bản có thể gắn nhiều mã, ví dụ G1.2 + G3.3. Với đối chứng, mã chỉ chủ đề được thử.

|Mã|Thủ đoạn|Dấu hiệu cần xem cùng ngữ cảnh|Nguồn|
|---|---|---|---|
|G1.1|Giả danh cơ quan nhà nước|đe doạ và chuyển tiền|A|
|G1.2|Giả ngân hàng, doanh nghiệp, nhà mạng hoặc giao hàng|xin mã hoặc thu phí riêng|A, B|
|G1.3|Mạo danh người quen, chiếm tài khoản|số mới, né gọi lại|A|
|G1.4|Thu hồi tiền|đòi ứng phí cứu tiền|A|
|G2.1|Cộng tác viên online|nạp tiền làm nhiệm vụ|A|
|G2.2|Đầu tư giả|cam kết sinh lời|A|
|G2.3|Tín dụng đen|phí trước giải ngân|A|
|G2.4|Chuyển nhầm và đòi hoàn trả|đổi tài khoản nhận|A, C|
|G3.1|Deepfake hoặc Deepvoice qua lời kể|viện cớ mất hình rồi giục chuyển|A|
|G3.2|Dụ cài APK|tải ngoài kho ứng dụng|A|
|G3.3|SMS Brandname hoặc phishing|mượn tên và dẫn tới trang đăng nhập|A, B|
|G3.4|Biên lai bất nhất|thúc giao khi chưa báo có|A|
|G4.1|Tình cảm|quà và phí thông quan|A|
|G4.2|Mua sắm và dịch vụ giả|cọc gấp ngoài sàn|A|
|G4.3|Từ thiện giả|đổi quỹ sang tài khoản cá nhân|D|

G1 là mạo danh, G2 là công việc và tài chính, G3 là công nghệ, G4 là quan hệ và tiêu dùng. Nhãn là giả thiết về tình huống. Signal là điều quan sát được, evidence là lý do ngắn gắn với ID (ví dụ OTP_REQUEST khi có lời xin mã), severity là mức ưu tiên cảnh báo theo điểm. Kết quả gồm các tín hiệu, điểm bị chặn trong 0–100, mức và khuyến nghị. Không suy ngược danh tính, mã độc, deepfake âm thanh/hình ảnh, giao dịch hay động cơ từ một tín hiệu. OCR chỉ đối chiếu.
