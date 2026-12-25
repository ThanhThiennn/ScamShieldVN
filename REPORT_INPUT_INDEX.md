# Chỉ mục dữ liệu báo cáo ScamShield VN

## Nguồn cho lần cập nhật sau 0.8

Chờ nghiệm thu dịch vụ thật trước khi cập nhật Word, PDF và slide. Dùng HANDOFF_0_8/JVM.csv, Hinh_anh, THAY_DOI.md, [kiểm thử](docs/TEST_REPORT.md), [dữ liệu](docs/DATABASE_TEST_REPORT.md), [bảo mật](docs/SECURITY_TEST_REPORT.md), [thí nghiệm SMS](docs/SMS_EXPERIMENT.md) và [checklist](MANUAL_SETUP_CHECKLIST.md). Đánh dấu rõ dữ liệu tổng hợp, bộ phát triển 48 dòng, Android Emulator, Firebase Emulator và dịch vụ bị chặn. Không gán kết quả kiểm thử 0.7 cho 0.8.

## Bổ sung 0.7

Bảng JVM và Lint lấy từ XML bốn cấu hình. Số đo Cloud so sánh APK 0.6 và 0.7 trên AVD riêng. Xem docs/TEST_REPORT.md, docs/SECURITY_TEST_REPORT.md và APK_MANIFEST.md. Sơ đồ 16–22 trong docs/backend bổ sung Google, Facebook, liên kết, phiên, UID, Safe Browsing và FCM. Ảnh cloud_login, dark_buttons, guest_score, guest_gate, demo_score, demo_gate dùng bản 0.7. Ảnh cloud_score và cloud_gate thuộc bản 0.6. Ảnh có số thứ tự thuộc mốc cũ, không đại diện cho biểu mẫu đăng nhập hiện tại.

> **Cập nhật 0.6 · 24/12/2026**. Đọc [nghiệm thu](docs/TEST_REPORT.md), [kiểm thử dữ liệu](docs/DATABASE_TEST_REPORT.md), [bảo mật](docs/SECURITY_TEST_REPORT.md), [thiết kế Room và Firestore](docs/DATABASE_DESIGN.md), [backend](docs/BACKEND_ARCHITECTURE.md), [từ điển](docs/DATA_DICTIONARY.md), [cache AI](docs/AI_CACHE_DESIGN.md) và [điều kiện Gemini](docs/GEMINI_QA.md). Nhánh feature/verified-services-20261224, mã ứng dụng c2b0586, kiểm thử 74d657d và 4efef5c. Gói FEATURE_HANDOFF dùng riêng. Chưa nghiệm thu Gemini thật. Không hạ cấp cơ sở dữ liệu v3, không triển khai dịch vụ hoặc ghi thử trên production. Nội dung về 0.5 dưới đây là lịch sử.

Bản nộp 24/12/2026 dùng khung UIT Nhóm 11, mã ứng dụng `be3adfa`, [kết quả mới](docs/TEST_REPORT.md), [phân tích bộ luật](docs/SPRINT_RULES.md) và [bảng APK](APK_MANIFEST.md). Tệp Word, PDF, ảnh AVD và sơ đồ trong FINAL_SUBMISSION được giữ cục bộ. Phần dưới đây ghi nguồn đầu vào lịch sử của đợt PR #5. Số ca, số đo và tên tài liệu cũ cần đối chiếu theo mốc.

## Nguồn bàn giao ban đầu
 Bản đề xuất gốc docs/ScamShield_VN (1).docx ở máy của nhóm, được .gitignore loại khỏi Git. Khi chuyển máy, xin bản gốc đúng phiên bản nếu cần trích nguyên văn. Không suy ra số liệu thực tế của Việt Nam từ bộ mẫu thử.

## Đối chiếu yêu cầu

Đường dẫn rút gọn tính từ app/src/main/java/vn/scamshield/. Cột kiểm thử chỉ ra nguồn bằng chứng. Đọc [nhật ký nghiệm thu](PROGRESS.md) cho kết quả mới và [báo cáo cũ](docs/TEST_REPORT.md) cho lịch sử. Ca bị chặn không tính đạt.

| Yêu cầu ban đầu | Trạng thái thực tế | Source code | Bằng chứng | Hạn chế còn lại |
|---|---|---|---|---|
| Nhập tin nhắn, đánh giá tiếng Việt | Có, luật ngoại tuyến | domain/RuleEngine.kt, Contracts.kt | RuleEngineTest, SignalContextTest, ReleaseSignalsTest | Phụ thuộc mẫu câu, không tự đọc SMS |
| Kiểm tra URL giả mạo | Có, URI, IP, IDN, ký tự tương tự, liên kết ngắn | domain/UrlRules.kt | UrlRulesTest, ReleaseSignalsTest, đánh giá 48 mẫu | Không truy cập đích, danh sách thương hiệu và ký tự hữu hạn |
| QR an toàn | CameraX, ML Kit, xem trước, sao chép và xác nhận | feature/qr/QrScreen.kt, feature/scan/ScanScreens.kt | QrDecodeTest với dữ liệu tổng hợp | Camera và từ chối quyền trên máy thật chưa nghiệm thu |
| Nhận chia sẻ chữ và ảnh | Có, ACTION_SEND và onNewIntent | MainActivity.kt, platform/SharedContent.kt | SharedImageTest | Chưa thử đủ app gửi và nhà cung cấp URI |
| Kiểm tra biên lai | Có, ML Kit trên thiết bị và cho sửa | feature/bill, data/ocr, domain/BillParser.kt | BillParserTest, BillOcrTest, ảnh EXIF | Không kiểm chứng giao dịch hay phát hiện mọi ảnh sửa |
| Room lưu lịch sử | Có, phân vùng theo chủ sở hữu | data/local/HistoryDatabase.kt, RoomHistory.kt | RoomHistoryTest có migration 1 → 2 | Lịch sử khách dùng chung trên cùng bản cài |
| Xác thực | Email, xác minh và chuyển phiên | feature/auth/AuthViewModel.kt, data/remote/Cloud.kt | LocalFirebaseTest, CloudPairTest, CloudLogoutTest | Nhóm thử dùng tài khoản tổng hợp, chưa kiểm thử giao thư thực |
| Báo cáo, tra cứu và thống kê | Có, transaction, thống kê cộng dồn | data/remote/FirestoreCommunity.kt, firestore.rules ở gốc | LocalFirebaseTest và rules-tests/community.test.js | Phiếu thử chỉ trên Emulator. Không suy ra xu hướng theo thời gian |
| Liên kết và cảnh báo HIGH | Có, đồng thuận, đọc, hủy và chống trùng | data/remote/FirestoreFamily.kt, feature/family | LocalFirebaseTest, CloudPairTest, rules-tests/family.test.js | Một AVD luân chuyển hai phiên, chưa thử đồng thời hai máy vật lý |
| Thông báo đẩy | Có cảnh báo trong app và thông báo cục bộ khi mở | feature/family/ForegroundFamilyNotifications.kt, data/push, functions/ | LocalFirebaseTest, NotificationChecks.kt, functions/test/push.test.js | Gửi FCM chỉ mock. Không deploy backend trả phí |
| Luyện phản xạ | Có chín tình huống biên soạn | feature/practice/PracticeScreen.kt | PracticeTest | Chưa có hội thoại AI nhiều lượt |
| Gemini giải thích | Đóng thử nghiệm, dùng giải thích cục bộ | feature/scan/OfflineExplanation.kt, GeminiRequest.kt | OfflineExplanationTest, GeminiRequestTest | Không gọi API ở đợt này, chưa nghiệm thu production |
| Google Safe Browsing | Hướng phát triển | domain/UrlRules.kt là phần phân tích tại máy | Rà điều khoản và cách giữ khóa | Không có client Google, không đưa khóa vào APK |
| LiteRT/TFLite | Thí nghiệm ngoài APK | tools/evaluation/evaluate_sms.py, Rules.java | [Báo cáo SMS](docs/SMS_EXPERIMENT.md) | Không dùng điểm mô hình cho HIGH |

## Bố cục và bằng chứng

- Bài toán, phân công, use case. Khách phân tích, chia sẻ, xem lịch sử và luyện tập. Người đã xác minh thêm báo cáo và bảo vệ người thân. Người được mời có quyền từ chối hoặc hủy liên kết. Dùng [kiến trúc](docs/ARCHITECTURE.md) và [bàn giao](HANDOVER.md) để vẽ sơ đồ, phân biệt ranh giới thiết bị, Auth và Firestore.
- Schema và bảo mật. Đối chiếu app/schemas, firestore.rules, [Security Review](docs/SECURITY_REVIEW.md), [đánh giá rủi ro](docs/FULL_PROJECT_AUDIT.md), manifest và app/src/main/res/xml. Mô tả cách giải thích điểm, hạn chế sao lưu, vùng dữ liệu khách, consent và quyền truy cập. Không đưa khóa, UID, log, mã đăng ký hay ảnh cá nhân vào bài.
- Đánh giá luật. Dùng [bộ hồi quy](docs/RULE_ENGINE_EVALUATION.md), ngưỡng 35. Lượt này TP=22, FP=2, TN=22, FN=2 trên 48 mẫu, F1=91,7%. SMS 12/0/12/0 và URL 10/2/10/2 theo cùng thứ tự. Mẫu được biết khi phát triển, không dùng làm tuyên bố độ chính xác tổng quát.
- Nghiên cứu ML cũ. Theo [tác giả và giấy phép CC BY 4.0](https://huggingface.co/datasets/trannguyenthaituan/vietnamese_sms_dataset/tree/a90e2bd7e8df2376939658075ba8094dcee488ad), kiểm tra lại điều khoản trước phân phối. Pipeline ghim SHA-256, lọc 178 mẫu train trùng nhóm test, chia 1.812/404/597, ngưỡng chọn trên validation. Trên test gộp spam và lừa đảo, logistic TP/FP/TN/FN = 100/20/419/58, F1 71,94%. Luật ở mốc cũ 2/26/413/156, F1 2,15%. Không chạy lại huấn luyện lần này. Nhãn gộp và trùng lặp nội bộ làm hạn chế suy rộng. Không nhập mô hình vào app.
- Chi phí. [Google Safe Browsing](https://developers.google.com/safe-browsing/reference) có phạm vi miễn phí phi thương mại và quy định hiển thị cảnh báo, ghi nguồn. Chưa có cách vận hành bảo vệ credential và quyền riêng tư theo [khuyến nghị Google](https://docs.cloud.google.com/docs/authentication/api-keys-best-practices) trong hạ tầng này. Xem [giới hạn Spark](docs/FREE_TIER_LIMITATIONS.md).
- Kết quả, hiệu năng, trạng thái merge. Xem PROGRESS.md, APK_MANIFEST.md và [PR #5](https://github.com/ThanhThiennn/ScamShieldVN/pull/5). Dùng git log và git shortlog để kiểm tra công việc Sơn, Thiên theo [lịch sử tích hợp](docs/INTEGRATION_GUIDE.md). Tránh gán tác giả theo người nhấn merge.
- Ảnh thật. Hai tệp build/qa/compact.png và build/qa/large.png trên máy QA từ lần kiểm tra giao diện trước là ảnh chụp Guest AVD, không nằm trong Git. Đối chiếu phiên bản trước khi sử dụng. test-fixtures/ là đầu vào tổng hợp. Ưu tiên tự chụp lại ảnh sạch khi [demo](docs/DEMO_GUIDE.md). Chưa có ảnh kiểm thử phần cứng.
- Bổ sung thủ công tên lớp, giảng viên, họ tên, mã sinh viên, ngày nộp, quy định trích dẫn, ảnh hai thành viên tự cho phép và nhận xét thiết bị thật. Không tự đặt tên người, số liệu, kết quả kiểm thử hay điểm đánh giá.

## Nâng cấp phát hiện · 25/12/2026

- [Taxonomy](docs/SCAM_TAXONOMY.md), [nguồn đã đối chiếu](docs/DATASET_SOURCES.md), [mô tả tập](docs/DATASET_CARD.md), [manifest](benchmark/manifest.json).
- [SMS](docs/RULE_ENGINE_DESIGN.md), [URL](docs/URL_SECURITY_DESIGN.md), [QR, sơ đồ, AVD và hiệu năng](docs/QR_SECURITY_DESIGN.md), [VietQR](docs/VIETQR_PARSER_DESIGN.md).
- [Giao thức](docs/EVALUATION_PROTOCOL.md), [bảng](docs/EVALUATION_REPORT.md), [lỗi](docs/ERROR_ANALYSIS.md), [biểu đồ SVG](benchmark/results/f1.svg), [kết quả JSON](benchmark/results/summary.json), [lệnh tái chạy](benchmark/run.ps1).
- [Hướng dẫn điện thoại và bằng chứng AVD riêng](docs/PHYSICAL_QR_TEST_GUIDE.md). Bộ Guest ở app/build/outputs/detection-guest-261dbb7. Đây là bằng chứng thử cục bộ, không dùng thay kết quả hiện trường.
