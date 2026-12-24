# Thí nghiệm phân loại SMS tiếng Việt trên máy phát triển

## Kiểm tra độ nhạy 0.7

Chia 1.812 mẫu học, 404 mẫu xác thực và 597 mẫu kiểm tra. Ở ngưỡng 0,55 chọn trên tập xác thực, logistic có TP 100, FP 20, TN 419, FN 58. Precision 83,33%, recall 63,29%, F1 71,94%. Trên 562 mẫu câu chuẩn hóa khác nhau, loại một nhóm có nhãn mâu thuẫn khỏi thống kê phụ. Với 561 nhóm còn lại, TP 85, FP 20, TN 409, FN 47, precision 80,95%, recall 64,39% và F1 71,73%. Luật trên cùng nhóm có TP 2, FP 23, TN 406, FN 130. Bộ nhãn gộp quảng cáo và lừa đảo nên không dùng để hiệu chỉnh ngưỡng scam.

Đo Python trên máy phát triển được 0,16 ms trung bình, 68.724 byte cấp phát tạm cực đại theo phép đo Python và 32.772 byte trọng số float32. Không suy ra độ trễ hay bộ nhớ Android. Chưa xuất LiteRT. Cần nhãn riêng quảng cáo, lừa đảo và tin hợp lệ, kiểm soát quyền phân phối và tập kiểm tra mới ngoài nguồn trước khi cân nhắc tích hợp.

## Mục tiêu và phạm vi

So sánh hai cách phân biệt nhãn 0 và 1 của bộ dữ liệu bên ngoài. Nhãn 1 gộp **tin rác và lừa đảo**. Tin quảng cáo có thể thuộc nhãn 1 dù không có yêu cầu OTP, thanh toán trước hoặc đường dẫn bất thường. Không dùng kết quả này làm bằng chứng ứng dụng nhận biết được từng ấy phần trăm vụ lừa đảo.

Nguồn [Trần Nguyễn Thái Tuấn và cộng sự, Vietnamese SMS Dataset with Quality Assurance](https://github.com/trannguyenthaituan251209/vietnamese_sms_dataset), [bản lưu cụ thể](https://huggingface.co/datasets/trannguyenthaituan/vietnamese_sms_dataset/tree/a90e2bd7e8df2376939658075ba8094dcee488ad), [CC BY 4.0](https://creativecommons.org/licenses/by/4.0/). Tác giả mô tả sự đồng ý và quy trình ẩn danh. Chỉ dùng hai CSV đã ẩn danh có checksum cố định. Chuẩn hóa NFKC, khoảng trắng, che thêm chuỗi dạng email và dãy số dài. Không ghi mẫu vào Git, tệp tạm, APK, Firestore, Gemini hay log.

## Tái lập

Từ gốc kho mã, đặt GRADLE_USER_HOME đúng cache của bản build. Cần JDK hỗ trợ Java source-file mode và Python 3.10 trở lên. Không cần cài gói Python. Chỉ tải hai CSV công khai, không mở địa chỉ nào có trong SMS.

```powershell
.\gradlew.bat -PfirebaseMode=guest :app:compileDebugKotlin
python tools/evaluation/evaluate_sms.py
```

- Tệp train gốc có 2.394 dòng. Giữ nguyên 597 dòng test do tác giả tách. Nhóm mẫu theo Jaccard của tập chuỗi năm ký tự trên khuôn văn bản đã ẩn URL, số và ký hiệu. Hợp nhất nhóm giao nhau từ 0,80. Bỏ 178 dòng train có nhóm trùng với test, dùng 1.812 dòng học và 404 dòng validation không giao nhóm. Không dùng nhãn test để chọn đặc trưng hay ngưỡng. Bộ lọc có thể bỏ sót mẫu diễn đạt lại.
- Hồi quy logistic với 8.192 đặc trưng băm ba ký tự, chuẩn hóa L2, SGD 18 epoch và seed cố định. Chọn ngưỡng 0,55 bằng F1 trên validation. Làm tròn tham số đến float32 trước đánh giá. Rule Engine dùng ngưỡng 35, lớp Java chuyển tiếp vào Kotlin đã biên dịch qua stdin, không sao chép công thức chấm điểm.

| Phương pháp | TP | FP | TN | FN | Accuracy | Precision | Recall | F1 |
|---|---:|---:|---:|---:|---:|---:|---:|---:|
| Rule Engine | 2 | 26 | 413 | 156 | 69,51% | 7,14% | 1,27% | 2,15% |
| Logistic | 100 | 20 | 419 | 58 | 86,93% | 83,33% | 63,29% | 71,94% |

Dung lượng lý thuyết phần trọng số là 32.772 byte. Thời gian trung bình lần đầu trên Python desktop gồm cả trích đặc trưng là 0,267 ms/SMS. Chạy lại cùng dữ liệu và thuật toán sau khi thêm đo RAM được cùng ma trận nhầm lẫn, 0,307 ms/SMS. tracemalloc đo đỉnh 70.244 byte cấp phát tạm trong vòng suy luận Python sau khi đã nạp tập và tham số. Không bao gồm trình thông dịch, mô hình đã nạp hay bộ nhớ native. Chưa có số đo LiteRT hay Android. Tập test có thể lặp mẫu nội bộ và chứa dấu vết từ quy trình ẩn danh. Cần đánh giá thêm trên tập có nhãn lừa đảo tách khỏi quảng cáo, kiểm tra độ lệch do token ẩn danh rồi kiểm chứng tương đương tiền xử lý, RAM, tốc độ và kích thước trên thiết bị. Chưa xuất tệp .tflite và chưa cộng điểm mô hình vào cảnh báo người thân.


## Lặp lại với 0.6 ngày 24/12/2026

Hai ca kiểm tra chia tập và chỉ số đạt. Loại 178 tin khỏi phần học do trùng nhóm với test. Số mẫu âm/dương và số mẫu câu chuẩn hóa khác nhau lần lượt là 1.409/403/1.320 ở train, 306/98/313 ở validation, 439/158/562 ở test. Ngưỡng học chọn ở validation là 0,55. Không dùng test để chọn lại ngưỡng.

| Phương pháp | TP | FP | TN | FN | Precision | Recall | F1 |
|---|---:|---:|---:|---:|---:|---:|---:|
| Luật trên nhãn gộp | 2 | 26 | 413 | 156 | 7,14% | 1,27% | 2,15% |
| Logistic trên nhãn gộp | 100 | 20 | 419 | 58 | 83,33% | 63,29% | 71,94% |

Trọng số float32 chiếm 32.772 byte. Trên Python máy phát triển, trung bình 0,142 ms mỗi mẫu, đỉnh cấp phát tạm được tracemalloc ghi nhận là 68.724 byte. Không dùng các giá trị này làm độ trễ hoặc bộ nhớ LiteRT trên Android. Không phát hành trọng số và chưa chuyển đổi vì nhãn gộp không đáp ứng mục tiêu. Bước tiếp theo cần nhãn lừa đảo riêng và tập giữ kín theo chiến dịch, thời điểm. Nếu đạt, đối chiếu đầu ra sau chuyển đổi, chạy ngoài luồng UI và đo trên máy đích ở chế độ quan sát trước khi cho phép ảnh hưởng đến bất kỳ cảnh báo nào.
