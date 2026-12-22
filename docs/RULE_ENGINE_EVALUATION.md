# Đánh giá Rule Engine trên 48 mẫu tổng hợp

[Bộ dữ liệu TSV](../app/src/test/resources/evaluation/rule-engine-v1.tsv) có 24 tin nhắn và 24 URL. Mỗi loại gồm 12 ca có nhãn SCAM và 12 ca BENIGN. Nhãn được đặt theo tình huống mô phỏng, gồm cả các trường hợp có dấu hiệu dễ gây nhầm hoặc thông tin bị thiếu. Các URL là chuỗi kiểm thử. Nhãn không xác nhận chủ sở hữu hoặc tình trạng của trang web thật.

Dùng ngưỡng cảnh báo hiện tại **35/100**. TP là cảnh báo đúng, FP là báo nhầm, TN là bỏ qua đúng và FN là bỏ sót. Không thay đổi luật hay ngưỡng để khớp bộ mẫu này.

| Nhóm | TP | FP | TN | FN | Accuracy | Precision | Recall | F1 |
|---|---:|---:|---:|---:|---:|---:|---:|---:|
| Tin nhắn | 9 | 1 | 11 | 3 | 83,3% | 90,0% | 75,0% | 81,8% |
| URL | 7 | 2 | 10 | 5 | 70,8% | 77,8% | 58,3% | 66,7% |
| Tổng | 16 | 3 | 21 | 8 | 77,1% | 84,2% | 66,7% | 74,4% |

Các ca báo nhầm là **M05, U10 và U11**. Các ca bỏ sót là **M16, M22, M24, U14, U18, U20, U21 và U23**. Điều này phản ánh giới hạn của luật dựa trên từ khóa và cú pháp. Ví dụ, yêu cầu nhập mã trong chính ứng dụng có thể bị chấm điểm, còn URL rút gọn hoặc IP riêng lẻ chỉ nhận 15 điểm. Tập mô phỏng nhỏ và cân bằng có chủ đích, nên các chỉ số chỉ mô tả bộ mẫu này.

## Chạy lại

```powershell
.\gradlew.bat :app:testDebugUnitTest --tests "vn.scamshield.domain.RuleEngineEvaluationTest"
```

Xem phần `system-out` trong `app/build/test-results/testDebugUnitTest/TEST-vn.scamshield.domain.RuleEngineEvaluationTest.xml`. Bài kiểm thử xác nhận định dạng, số lượng mẫu và phạm vi điểm. Kết quả tốt hay xấu đều được báo ra để so sánh với các lần chạy sau.
