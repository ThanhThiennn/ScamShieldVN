# Việc còn lại

| Nhóm và ưu tiên | Trạng thái và lý do | Tệp | Bước tiếp và tiêu chí đạt |
|---|---|---|---|
| Nghiệm thu P0 | Đã chạy hồi quy chính, tra mốc merge và QA main | PROGRESS.md | Đọc trạng thái PR #5 và app/build/outputs/handoff/PROGRESS.md, xác nhận SHA của bản nộp khớp main |
| Phát hành P0 | Chưa có signingConfig hoặc keystore release cấu hình trong kho | docs/RELEASE_GUIDE.md | Chỉ ký bằng khóa release của nhóm. Kiểm tra chứng thư, SHA-256 và cài trên máy thử |
| Thủ công P1 | Không có thiết bị vật lý | PHYSICAL_DEVICE_TEST_GUIDE.md | Chạy QR camera, TalkBack, Share và thông báo. Lưu kết quả từng ca |
| Nghiên cứu P2 | Nhãn spam lẫn lừa đảo | docs/SMS_EXPERIMENT.md | Tìm dữ liệu đúng nhãn và độc lập, đo lại trước khi cân nhắc LiteRT |
| Ngân sách P2 | Tạm dừng | docs/FREE_TIER_LIMITATIONS.md | Không deploy FCM nền hoặc Safe Browsing khi chưa có backend miễn phí an toàn. Gemini đóng theo yêu cầu, chỉ mở lại khi có chỉ đạo mới |
| Báo cáo P1 | Chờ yêu cầu viết Word | REPORT_INPUT_INDEX.md | Dùng số liệu đã kiểm chứng, đối chiếu demo và phân công trước khi nộp |
| Kiểm thử hiệu năng P1 | Chưa đo bản ký, chờ phần cứng | PROGRESS.md, SharedImageTest.kt | Đo lại khởi động và OCR đầu tiên trên máy thật, ghi p50/p95 nếu đủ mẫu, xác minh luồng thay ảnh và ANR trước khi phát hành |
| Thu gọn Release P2 | Chưa có bản ký để đối chiếu | app/build.gradle.kts | So sánh kích thước và lỗi reflection với R8 trên nhánh riêng. Chỉ bật sau khi Room, Auth, ML Kit, CameraX, JSON đạt hồi quy |
| Chuẩn bị bảo vệ P1 | Chờ nhóm điền thông tin môn và ảnh | docs/DEMO_GUIDE.md, REPORT_INPUT_INDEX.md | Diễn tập 5 và 10 phút với dữ liệu tổng hợp, có phương án Guest và Demo, kiểm chứng nguồn cho từng số liệu |
