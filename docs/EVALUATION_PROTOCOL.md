# Giao thức v1 · chốt trước nâng cấp

Đơn vị là một đầu vào được chấm offline, không cộng phiếu cộng đồng hoặc AI. Hồi quy bất biến 48 dòng v1. Development để khảo sát lỗi. Holdout cùng tác giả đã biết nhãn, chỉ mở kết quả sau khi chốt mã. Không có blind test độc lập. Tách theo tình huống trước biến đổi bề mặt. Soát trùng Unicode, khoảng trắng và nhóm, kiểm tra phủ mã và cân bằng. Cố định cả nhãn lẫn nội dung bằng SHA-256. Chỉ thay bằng phiên bản mới. Giữ mã cũ ở bb8dff3 và bản sao tương đương trong test. Chạy hai phiên bản trên cùng JVM, cùng tệp. Dừng nếu engine từ chối mẫu phân loại hợp lệ. Không bỏ hàng khó.

Dương tính khi điểm ≥35 (SUSPICIOUS hoặc HIGH). Phân tích phụ ≥70. TP là SCAM được cảnh báo, TN là BENIGN không báo, FP báo nhầm, FN bỏ sót. Accuracy = (TP+TN)/N, precision = TP/(TP+FP), recall = TP/(TP+FN), F1 = 2TP/(2TP+FP+FN), FPR = FP/(FP+TN), FNR = FN/(FN+TP). Mẫu số 0 ghi NA. Micro gộp số đếm một lần, macro lấy trung bình F1 nhóm có định nghĩa. Tách kênh, nguồn và nhóm chủ đề (có thể chồng lấn). Bootstrap theo cụm tình huống, mô tả biến thiên nội bộ, không suy ra dân số. ambiguous/unverified và verified_real chưa có, chỉ chấm nhị phân đã gán theo kịch bản.

Chạy riêng ca URL parser, điều hướng, QR decode theo ảnh, phân loại theo payload và đối chiếu trường/CRC. Ghi số thực chạy và số bị chặn theo từng loại. Không cộng vào ma trận lừa đảo.
