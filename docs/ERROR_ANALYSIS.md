# Sai số và giới hạn v1

So luật 4 với 5 tại ngưỡng chính 35. [Ma trận đầy đủ](EVALUATION_REPORT.md) và [từng lỗi](../benchmark/results/errors.csv) gắn với case_id, tín hiệu và ngưỡng. Tất cả mã kiểm tra chấm bằng cùng JVM Guest, ghép cặp theo ID. So lại đầu ra cũ với bản lưu trước phát triển khớp 528/528 về điểm và ID.

|Tập|TP/TN/FP/FN cũ|TP/TN/FP/FN mới|F1 cũ → mới|
|---|---|---|---|
|Hồi quy|22/22/2/2|22/24/0/2|0,917 → 0,957|
|Development|60/106/14/60|106/118/2/14|0,619 → 0,930|
|Giữ lại nội bộ|45/114/6/75|46/120/0/74|0,526 → 0,554|

**Khả năng khái quát còn yếu.** Khoảng bootstrap ghép cặp 95% cho ΔF1 trên holdout là [−0,034, 0,098]. Khoảng này chứa 0. Chưa đủ bằng chứng để kết luận cải thiện ngoài mẫu. Ở ngưỡng 70, cả hai luật bỏ sót toàn bộ 120 dương tính holdout. Không dùng chỉ số này thay cho đánh giá tác vụ thông báo gia đình.

- SMS giữ lại có 24 TP và 66 FN trên 90 tình huống dương tính. Cả ba TP tăng thêm là biến thể cùng cụm h067–069. h001 dùng cách nói chuyển tài sản, h025 dùng viện phí, h091 diễn đạt hoàn học bổng. Những lời đề nghị không trùng động từ của bộ luật dễ bị bỏ qua. G4 bỏ sót 18/18, gồm h145 với thuế nhận ngoại tệ. Đây là sáu mẫu gốc với biến thể. Phủ nhãn trong corpus không đảm bảo nhận diện đúng.
- URL giữ lại giảm FP từ 6 xuống 0 nhưng giảm TP từ 24 xuống 22. h233–234 có tên gần giống và đường dẫn auth, chỉ 15/30 điểm. Các URL mới và cũ có cấu trúc gần nhau hoặc cùng thương hiệu dù không trùng chuỗi. Một số đích giả định không có bằng chứng quan sát được. Không truy cập đích để kiểm tra.
- Development còn hai báo nhầm d084, d114 khi biến thể phá ngữ cảnh cảnh báo hoặc phủ định. Điểm trên development chịu ảnh hưởng trực tiếp của việc chọn luật và sự lặp lại trong nhóm. Phân bố 50/50 do thiết kế khiến precision không đại diện tần suất ngoài thực địa.
- Hồi quy giữ nguyên cả U10 (APK nội bộ, 35 → 15) và U11 (tên gần, 45 → 15). Hai mẫu hết báo nhầm. U18 (0 → 0) và U20 (15 → 15) vẫn bị bỏ sót. Liên kết rút gọn không cung cấp nội dung đích. QR vẫn chặn mở bốn mẫu này.

Không thay đổi điểm sau khi xem holdout. Nếu dùng các lỗi trên để phát triển phiên bản tiếp theo, xem toàn bộ v1 là dữ liệu phát triển và yêu cầu một tập độc lập mới, có đánh giá nhãn chéo và nguồn hợp pháp. Nên tách cả họ cách diễn đạt và mẫu cấu trúc URL, giữ các mẫu không đủ căn cứ trong nhóm chưa xác minh.
