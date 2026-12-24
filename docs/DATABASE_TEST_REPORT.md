# Nghiệm thu dữ liệu 0.8

- PASS SQLite 3.53.4 trong bộ nhớ. Chạy python -B tools/qa/check_room.py từ gốc. So sánh lược đồ 1→2→3 với bản tạo mới, trùng timestamp, phân trang, xóa theo chủ, giới hạn 100 kế hoạch, TTL và phân vùng. Không kết nối cơ sở dữ liệu người dùng. Chi tiết truy vấn ở DATABASE_DESIGN.md.
- EMULATOR PASS 27/27 Firestore Rules. Dùng Node 22, demo-scamshield-vn và node --test --test-concurrency=1 rules-tests/*.test.js trong Auth và Firestore Emulator. Kiểm tra chéo hai UID, quyền sau đăng xuất, token, hồ sơ tự khai, email rỗng, phiên bản luật cũ và mới, mã ngoài tập, TTL, field dư, phiếu trùng, giới hạn và quan hệ. Tệp thử dọn dữ liệu Emulator của riêng nó, không chạy lệnh đó trên production.
- MOCK PASS 7/7 functions/test/push.test.js gồm giao dịch Firestore Emulator với bộ gửi thay thế, chuyển quyền sau thử thách, kết quả lỗi cũ, giao lại sự kiện và thu hồi trước lần thử thứ hai. Việc gọi Admin SDK không chứng minh quyền client. Quyền client được kiểm tra riêng.
- EMULATOR PASS Functions Node 22.24.0, 3/3 kiểm tra trong functions/emulator-smoke.js. Callable từ chối khi thiếu xác thực. Trigger tạo claim cho sự kiện đủ điều kiện. Với cảnh báo đã đọc, không thấy claim trong cửa sổ quan sát có đối chứng dương. Thử nghiệm này không xác minh chuyển phát FCM.
- EMULATOR PASS trên Demo API 36, 31/31 trong 48,646 giây với cả fixture cache và Functions, thêm một lượt riêng từ chối thông báo 1/1 trong 3,099 giây. Bao gồm repository cũ sau đổi UID, liên kết gia đình và thu hồi, offline, hồ sơ, cộng đồng, dữ liệu tổng hợp, thông báo và tra cứu qua Functions cục bộ.

### Đo đường đọc cache

Cùng bản ghi do functions/cache-admin.js xuất bản trong Emulator. Hai tài khoản liên tiếp trong reviewedPlanRoundTrip, một lần đo mỗi nhánh bằng đồng hồ đơn điệu. Đơn vị µs.

| Lượt | Firestore Emulator hit | Room hit | Miss với bộ sinh giả |
|---|---:|---:|---:|
| UID A | 87769 | 1571 | 26357 |
| UID B | 26866 | 3497 | 22735 |

Hai mẫu không đủ cho kết luận thống kê. Đường miss dùng phản hồi mô phỏng. Không gọi mô hình, không ngoại suy sang chi phí hoặc độ trễ production.

---

Các bằng chứng 0.6 và 0.7 dưới đây chỉ thuộc đợt trước.

---

# Kiểm thử dữ liệu 0.7

- PASS 25/25 Firestore Emulator khi chạy tuần tự. Lượt đầu 24/25 do các file test chạy song song trên cùng dữ liệu. Dùng node --test --test-concurrency=1 rules-tests/*.test.js bên trong Auth và Firestore Emulator. Không dùng kết quả đồng thời bị nhiễu.
- PASS 30/30 Demo Android sau khi thay đường gọi kiểm thử callable. Dùng demo-scamshield-vn với Auth 9099, Firestore 8080, Functions 5001. Xuất bản kế hoạch mẫu bằng node functions/cache-admin.js publish trong môi trường giả lập, sau đó dùng rules-tests/android.ps1 với -PublishedPlan và -LocalFunctions trên AVD thử riêng. Không chạy trên máy người dùng.
- Phiên email thử gồm đăng ký, đăng nhập, xác thực lại và đổi tài khoản. Đối chiếu quyền chia sẻ, hủy liên kết, lịch sử, báo cáo trùng, khôi phục kết nối và cache. Không thay schema Room v3. Không dùng dữ liệu của nhà cung cấp thật.
- PASS đọc chung hai tài khoản và dùng Room ngoại tuyến. Số đo đơn lẻ theo thứ tự hồ sơ A/B, đơn vị micro giây. Đọc shared 96370/21924, đọc Room 1340/2711, trượt hai tầng với hàm giả lập 38415/29543. Không đo độ trễ API Gemini.
- PASS 6/6 handler mô phỏng và 2/2 smoke test với Node 22.24.0. Không thử giao hàng thật. Không có bằng chứng đăng nhập OAuth hoặc liên kết hai phương thức thật cùng UID, cần kiểm thử sau cấu hình.

---

# Kiểm thử dữ liệu và backend 0.6 · 24/12/2026

Mã ứng dụng c2b0586. Kiểm thử cache trên AVD ở 74d657d. Guest và Demo dùng Android API 36. Tất cả dữ liệu ghi thử nằm trên AVD hoặc Firebase Emulator demo-scamshield-vn. Không xem kết quả của Emulator là bằng chứng đã triển khai trên dịch vụ thật.

## Bằng chứng

| Bộ kiểm tra | Trạng thái | Điều đã đối chiếu |
|---|---|---|
| RoomHistoryTest | PASS 6/6 trong Guest | SQLite thực trên AVD, giữ lịch sử cũ khi nâng v1 qua v3, giữ tiền khi v2 lên v3, tách hồ sơ, lọc và phân trang, hạn dùng và sức chứa cache |
| Android Guest | PASS 21/21, 28,452 s | Gồm Room, OCR, QR, chia sẻ và mẫu hồi quy |
| Android Demo | PASS 28/28, 39,282 s | Gồm 21 ca chung và 7 ca LocalFirebaseTest. Có xác thực, đổi tài khoản, mời và hủy liên kết, nhiều người thân, báo cáo, ngoại tuyến và nối lại, lỗi quyền và quota, thông báo và cache |
| Thông báo bị từ chối | PASS 1/1, 2,907 s | Chạy lại ca thông báo với quyền bị thu hồi, sau đó trả quyền như trước |
| Firestore Rules | PASS 24/24, không bỏ qua | 11 cộng đồng, 9 gia đình, 4 cache. Thử ghi đồng thời, dữ liệu sai kiểu, vượt chiều dài, cập nhật riêng bộ đếm, trùng phiếu, cùng timestamp qua trang, từ chối người ngoài, cảnh báo sau hủy, giả UID và quyền token |
| Handler FCM | PASS 5/5, không bỏ qua | Giao dịch Firestore Emulator, xác minh thiết bị và thu hồi, hai lần chuyển cùng sự kiện, lỗi token cũ, không ghi đè thử thách mới. Hàm gửi được thay thế |
| Functions Emulator | PASS 2 kiểm tra | Gọi callable không xác thực bị từ chối. Sự kiện tạo tài liệu thật trên Emulator kích hoạt familyPush ghi claim. Không gửi FCM. Node 26 thay Node 22 khai báo |
| Dịch vụ thật | BLOCKED | Chưa đủ điều kiện gọi Gemini. Chưa triển khai cache chung hoặc Functions. Không gửi dữ liệu thử lên production |
| Nâng cấp trên thiết bị vật lý | BLOCKED | Chưa có máy thật cấp quyền. Không xác nhận hiệu năng với lượng dữ liệu thực |

## Ma trận yêu cầu kiểm thử cache

| Ca | Phạm vi | Kết quả |
|---|---|---|
| 1–2 | Trượt cache gọi hàm thay thế một lần, đọc lại không gọi thêm | PASS JVM và Android |
| 3–7 | Sắp xếp tín hiệu ổn định, thay loại, mức, mã, model, prompt, luật, schema hoặc locale làm đổi khóa | PASS JVM |
| 8–10 | Từ chối hết hạn, thời điểm sai, kế hoạch sai định dạng hoặc không khớp ngữ cảnh | PASS JVM, Rules |
| 11–12 | Mất mạng có bản hợp lệ hoặc chưa có kết quả | PASS JVM, có kiểm tra đọc Room ngoại tuyến trên AVD |
| 13 | Mười bên chờ cùng khóa, một lần gọi. Hủy tác vụ chủ giải phóng khóa | PASS JVM |
| 14 | Lỗi, timeout, phản hồi rỗng hoặc sai không được lưu thành công | PASS JVM |
| 15–16 | Đổi UID và môi trường, không dùng dữ liệu nhập làm khóa, không đưa thông tin cá nhân vào prompt | PASS JVM, đăng xuất bị từ chối trên AVD |
| 17–19 | Từ chối client tạo, sửa, xóa, liệt kê hoặc đọc khi thiếu quyền. Hai tài khoản đọc cùng kế hoạch do Admin SDK tạo | PASS Emulator và Demo |
| 20 | Guest không có nút AI, Demo hiện mô phỏng. Repository Cloud chỉ cho phép dự án và phiên đã xác minh | PASS cấu hình và UI. Không phải kiểm định lưu lượng mạng toàn thiết bị |

## Thời gian đo bằng elapsedRealtimeNanos

| Phép đo toàn bộ repository | Tài khoản A | Tài khoản B |
|---|---:|---:|
| Room trượt, đọc Firestore Emulator và ghi Room | 71,022 ms | 24,903 ms |
| Room còn hạn, đọc khi giả lập mất mạng bằng callback | 1,868 ms | 2,989 ms |
| Cả hai trượt, nhà cung cấp tổng hợp và ghi Room | 17,770 ms | 17,310 ms |

Mỗi ô chỉ một lượt, theo thứ tự từ trên xuống. Gồm chi phí khởi tạo, giao dịch và lập lịch. Ca trượt dùng đầu vào thứ hai và hàm tạo JSON trong tiến trình. Không suy ra chi phí Google hay độ trễ trung bình. Không cộng thời gian này vào AndroidJUnitRunner lần thứ hai.

## Tái lập

Dùng bản sao thử, emulator rỗng riêng và đúng cổng mặc định. Cài dependency theo lockfile trong rules-tests và functions. Bộ Rules làm trống dữ liệu giả lập, không chạy khi cần giữ dữ liệu. Dự án luôn là demo-scamshield-vn. Không dùng phiên đang đăng nhập để tạo phiếu thật.

~~~powershell
firebase emulators:exec --project demo-scamshield-vn --only auth,firestore "npm.cmd --prefix rules-tests test && npm.cmd --prefix functions test"
firebase emulators:exec --project demo-scamshield-vn --config firebase.functions-local.json --only auth,firestore,functions "node functions/emulator-smoke.js"
.\gradlew.bat --offline -PfirebaseMode=demo :app:assembleDebug :app:assembleDebugAndroidTest
~~~

Để chạy ca cache hai tài khoản, dùng emulators:exec với Auth, Firestore và một script PowerShell chạy tuần tự hai lệnh dưới trong cùng tiến trình con được cấp biến môi trường. Thay SERIAL bằng AVD trống chuyên dụng có địa chỉ dạng emulator-xxxx. Cần khởi động AVD trước. Script thay đổi tạm quyền thông báo Demo rồi khôi phục.

~~~powershell
node functions/cache-admin.js publish
if ($LASTEXITCODE) { throw 'Fixture failed' }
.\rules-tests\android.ps1 -Serial SERIAL -PublishedPlan
~~~

Xem thêm AI_CACHE_DESIGN.md, SECURITY_TEST_REPORT.md và DATA_DICTIONARY.md. Không lưu nhật ký xác thực vào bộ nộp.
