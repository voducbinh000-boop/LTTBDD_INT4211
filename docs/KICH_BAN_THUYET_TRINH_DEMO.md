# Kịch Bản Thuyết Trình & Demo Sản Phẩm Cho Giảng Viên

**Đề tài:** Ứng dụng Quản Lý Chi Tiêu Cá Nhân (Android – Java, SQLite, Material Design 3)  
**Thời lượng dự kiến:** 7 – 10 phút (có phương án rút gọn 5 phút)

---

## Phần 1: Chuẩn bị trước giờ bảo vệ (Checklist 2 phút)

1. **Chuẩn bị dữ liệu mẫu (Mock Data) trước trên máy/emulator:**
   - Tạo sẵn ít nhất **1 tài khoản** đã đăng nhập (hoặc nhớ sẵn email/mật khẩu để demo đăng nhập nhanh).
   - Nhập sẵn vài giao dịch ở **tháng trước** và **tháng hiện tại** (cả Thu và Chi, nhiều danh mục khác nhau như *Ăn uống, Mua sắm, Đi lại, Tiền lương*) để:
     - Màn hình **Trang chủ** có số liệu đẹp.
     - Màn hình **Thống kê** hiển thị được **So sánh với tháng trước**, **Biểu đồ tròn** nhiều màu và **Biểu đồ cột 12 tháng**.
   - Đặt sẵn một mức **Ngân sách tháng** (ví dụ: `5.000.000 đ`) và chi khoảng `3.500.000 đ` (70%), để lát nữa khi demo thêm 1 khoản chi `1.000.000 đ` thì app lập tức nhảy lên **90% (Cảnh báo vàng)** hoặc **>100% (Cảnh báo đỏ)**.
2. **Kiểm tra quyền thông báo:** Nếu chạy Android 13+, mở sẵn màn hình *Thông báo & Nhắc nhở* một lần trước khi trình bày để cấp quyền `POST_NOTIFICATIONS`.
3. **Lưu ý về Gmail OTP & Google Sign-In:**
   - Nếu đã cấu hình `google-services.json` (SHA-1) và App Password trong `GMailSender.java`, có thể demo gửi thật.
   - Nếu chưa cấu hình trên máy mới, app đã có sẵn **Chế độ Thử nghiệm (Demo OTP)** tự động bật popup hiển thị mã OTP 6 số khi gửi mail thất bại — bạn có thể tự tin bấm thử chức năng *Quên mật khẩu* mà không sợ bị kẹt.

---

## Phần 2: Lộ trình các trang & chức năng cần show (7 Chặng)

### Chặng 1: Mở đầu & Xác thực tài khoản
**Màn hình cần mở:** `LoginActivity` → `RegisterActivity` → `ForgotPasswordActivity`
- **Thao tác demo:**
  1. Mở app từ màn hình chính (nếu đang đăng nhập sẵn thì *Đăng xuất* trước ở nhà để mở đầu từ `LoginActivity`).
  2. Chỉ vào nút **Đăng nhập Google** (giải thích tích hợp Firebase Auth & Google Sign-In, tự động đồng bộ user về SQLite cục bộ).
  3. Bấm **Quên mật khẩu?** → nhập email đã đăng ký → bấm **Gửi mã OTP qua Gmail** → show luồng 3 bước (Nhập Email → Xác thực OTP 6 chữ số có đếm ngược & hạn 5 phút → Đặt mật khẩu mới).
  4. Quay lại `LoginActivity`, đăng nhập bằng tài khoản chính để vào `MainActivity`.

- **Lời thoại gợi ý:**
  > *"Em xin chào thầy/cô. Hôm nay em xin trình bày đồ án môn Lập trình Thiết bị Di động: Ứng dụng **Quản Lý Chi Tiêu Cá Nhân** xây dựng bằng ngôn ngữ Java, giao diện Material Design 3 và cơ sở dữ liệu SQLite cục bộ gồm 6 bảng.*
  > *Đầu tiên là cụm màn hình xác thực. Ứng dụng hỗ trợ đăng ký, đăng nhập tài khoản cục bộ (mật khẩu được mã hóa SHA-256), đồng thời tích hợp **Firebase Authentication & Google Sign-In** để đồng bộ tài khoản Google vào SQLite.*
  > *Ngoài ra, em có xây dựng chức năng **Quên mật khẩu 3 bước** gửi mã OTP 6 chữ số qua Gmail SMTP bằng JavaMail API, có đếm ngược gửi lại mã và thời hạn OTP 5 phút. Bây giờ em xin phép đăng nhập vào màn hình chính."*

---

### Chặng 2: Trang chủ & Ghi chép giao dịch nhanh
**Màn hình cần mở:** `HomeFragment` → `AddTransactionActivity`
- **Thao tác demo:**
  1. Giới thiệu nhanh giao diện **Trang chủ**: Lời chào + Avatar, Thẻ tổng quan tháng (Số dư, Tổng thu, Tổng chi), Thanh tiến độ Ngân sách tháng, và danh sách 5 giao dịch gần đây.
  2. Bấm nút **+ Chi tiêu** → mở `AddTransactionActivity` (tab *Chi tiêu* được chọn sẵn).
  3. Nhập số tiền (ví dụ `1.000.000`), chọn danh mục (ví dụ *Ăn uống*), chọn ngày, nhập ghi chú (*"Liên hoan nhóm"*) → bấm **Lưu giao dịch**.
  4. Quay về `HomeFragment`: chỉ cho giảng viên thấy **Tổng chi tăng lên**, **Số dư giảm xuống**, giao dịch mới xuất hiện ở đầu danh sách, và **thanh ngân sách đổi màu cảnh báo** (kèm thông báo đẩy cảnh báo nếu vượt 80% hoặc 100%).

- **Lời thoại gợi ý:**
  > *"Sau khi đăng nhập, ứng dụng tự động quét các giao dịch định kỳ đến hạn và hiển thị **Trang chủ**. Ở đây người dùng nắm bắt ngay số dư, tổng thu/chi trong tháng và tiến độ ngân sách.*
  > *Để ghi chép nhanh, em bấm nút **+ Chi tiêu**, chọn danh mục, nhập số tiền và ghi chú. Khi lưu lại, dữ liệu được ghi vào SQLite, Trang chủ tự động cập nhật số dư và hệ thống cũng kiểm tra ngưỡng ngân sách ngay lập tức — như thầy/cô thấy thanh ngân sách đã chuyển sang trạng thái cảnh báo khi chi tiêu chạm ngưỡng."*

---

### Chặng 3: Lịch sử giao dịch, Tìm kiếm & Lọc nâng cao
**Màn hình cần mở:** Tab `Giao dịch` (`HistoryFragment`) → `TransactionActions` Dialog
- **Thao tác demo:**
  1. Chuyển sang tab **Giao dịch** (bấm *Xem tất cả* ở Trang chủ hoặc bấm icon dưới Bottom Navigation).
  2. Demo thanh tìm kiếm: gõ từ khóa ghi chú/tên danh mục để lọc realtime.
  3. Bấm các chip lọc: **Thu nhập / Chi tiêu**, bấm **Lọc theo danh mục**, bấm **Lọc theo ngày** (chọn Từ ngày – Đến ngày bằng `DatePickerDialog`).
  4. Chạm vào 1 giao dịch bất kỳ → mở hộp thoại **Chi tiết giao dịch** → bấm **Chỉnh sửa** (hoặc **Xóa**).

- **Lời thoại gợi ý:**
  > *"Tiếp theo là tab **Giao dịch**. Màn hình này cho phép xem toàn bộ lịch sử thu chi và lọc đa điều kiện: tìm kiếm theo từ khóa theo thời gian thực, lọc theo loại Thu/Chi, lọc theo từng danh mục và lọc theo khoảng ngày. Khi chạm vào một giao dịch, người dùng có thể xem chi tiết, chỉnh sửa hoặc xóa giao dịch đó."*

---

### Chặng 4: Quản lý Ngân sách tháng & Hạn mức danh mục
**Màn hình cần mở:** Tab `Ngân sách` (`BudgetFragment`)
- **Thao tác demo:**
  1. Chuyển sang tab **Ngân sách**.
  2. Chỉ vào nút chuyển tháng (`<` / `>`), thẻ **Tổng ngân sách tháng** và hộp **Cảnh báo trạng thái** (xanh: an toàn, vàng: ≥80%, đỏ: vượt 100%).
  3. Bấm icon chỉnh sửa tổng ngân sách (hoặc bấm **+ Thêm hạn mức danh mục**), chọn danh mục *Ăn uống*, nhập hạn mức (ví dụ `2.000.000`) → Lưu → show thanh tiến độ riêng của danh mục đó.

- **Lời thoại gợi ý:**
  > *"Sang tab **Ngân sách**, ngoài việc thiết lập tổng ngân sách cho từng tháng, ứng dụng còn cho phép đặt **hạn mức chi tiêu riêng cho từng danh mục** như Ăn uống hay Mua sắm. Hệ thống tự động tính phần trăm đã chi từ bảng `transactions` và hiển thị cảnh báo trực quan theo 3 mức: An toàn, Sắp chạm giới hạn (≥80%) và Vượt mức (>100%)."*

---

### Chặng 5: Thống kê trực quan & Xuất Báo cáo PDF / Excel
**Màn hình cần mở:** Tab `Thống kê` (`StatsFragment`) → Android Share Sheet
- **Thao tác demo:**
  1. Chuyển sang tab **Thống kê**.
  2. Bấm chuyển đổi chế độ **Ngày / Tháng / Năm** và nút `<` / `>`.
  3. Chỉ vào 4 điểm nổi bật trên màn hình:
     - Thẻ **So sánh với tháng trước** (tăng/giảm bao nhiêu %).
     - **Danh mục chi nhiều nhất**.
     - **Biểu đồ tròn (`PieChartView`)** & danh sách tỷ lệ % từng danh mục.
     - **Biểu đồ cột 12 tháng (`BarChartView`)** so sánh Thu – Chi cả năm.
  4. Bấm nút **Xuất PDF** hoặc **Xuất Excel (CSV)** → hộp thoại chia sẻ hệ thống (`FileProvider`) bật lên (có thể chọn xem/chia sẻ file).

- **Lời thoại gợi ý:**
  > *"Ở tab **Thống kê**, em tự vẽ hai biểu đồ bằng Custom View (`Canvas`) là **Biểu đồ tròn** cơ cấu chi tiêu và **Biểu đồ cột** xu hướng thu chi 12 tháng, hỗ trợ xem theo Ngày, Tháng hoặc Năm. Ngoài ra có tính năng so sánh chi tiêu với tháng trước và chỉ ra danh mục tốn kém nhất.*
  > *Đặc biệt, người dùng có thể bấm **Xuất báo cáo PDF** hoặc **Excel (CSV)**; file báo cáo được tạo ra và chia sẻ an toàn qua `FileProvider` của Android."*

---

### Chặng 6: Các tính năng nâng cao trong Cá nhân
**Màn hình cần mở:** Tab `Cá nhân` (`ProfileFragment`) → lần lượt 4 Activity con
- **Thao tác demo:**
  1. Chuyển sang tab **Cá nhân**.
  2. Mở **Mục tiêu tiết kiệm** (`SavingsGoalActivity`): Bấm **+** tạo mục tiêu mới (hoặc chọn mục tiêu sẵn có), bấm **Nạp tiền** sao cho đạt 100% → hiện popup **Chúc mừng hoàn thành mục tiêu**. Quay lại.
  3. Mở **Giao dịch định kỳ** (`RecurringTransactionsActivity`): Bấm **+** tạo một khoản định kỳ (ví dụ *Tiền nhà*, Hằng tháng). Giải thích khi đến hạn mở app, hệ thống tự tạo giao dịch thật và dời `next_date` sang kỳ sau. Quay lại.
  4. Mở **Quản lý danh mục** (`ManageCategoriesActivity`): Chuyển tab Thu/Chi, bấm **+** thêm 1 danh mục mới (chọn tên + icon). Thử bấm xóa 1 danh mục đã có giao dịch để show thông báo chặn xóa (bảo vệ toàn vẹn dữ liệu). Quay lại.
  5. Mở **Thông báo & Nhắc nhở** (`NotificationSettingsActivity`): Chỉ vào các công tắc (Nhắc hàng ngày + chọn giờ bằng `TimePickerDialog`, Cảnh báo ngân sách, Nhắc hóa đơn định kỳ) và bấm nút **"Gửi thông báo thử nghiệm"** → kéo thanh trạng thái xuống cho giảng viên thấy thông báo thật. Quay lại.

- **Lời thoại gợi ý:**
  > *"Trong tab **Cá nhân**, em phát triển thêm 4 phân hệ nâng cao:*
  > 1. ***Mục tiêu tiết kiệm**: Giúp người dùng đặt mục tiêu tích lũy và nạp tiền dần; khi đạt 100%, trạng thái tự động chuyển sang hoàn thành.*
  > 2. ***Giao dịch định kỳ**: Tự động quét và phát sinh giao dịch thật vào bảng `transactions` khi đến hạn theo chu kỳ ngày, tuần, tháng hoặc năm.*
  > 3. ***Quản lý danh mục**: Cho phép thêm/sửa/xóa danh mục cá nhân, có kiểm tra ràng buộc không cho xóa nếu danh mục đã phát sinh giao dịch.*
  > 4. ***Thông báo & Nhắc nhở**: Sử dụng `AlarmManager` và `BootReceiver` để nhắc ghi chép mỗi tối (giữ lịch kể cả khi khởi động lại máy). Em xin bấm nút thử nghiệm để thầy/cô xem thông báo hiển thị trực tiếp trên thanh trạng thái."*

---

### Chặng 7: Cá nhân hóa, Sao lưu SQLite & Kết thúc
**Màn hình cần mở:** `ProfileFragment`
- **Thao tác demo:**
  1. Chỉ vào dòng **Ảnh đại diện** (hỗ trợ chọn ảnh từ thư viện / xóa ảnh) và **Đổi mật khẩu**.
  2. Bấm **Chế độ giao diện** → chuyển nhanh sang **Chế độ tối (Dark Mode)** để giảng viên thấy toàn bộ giao diện đổi màu mượt mà, sau đó chuyển lại Sáng (hoặc giữ Tối).
  3. Bấm **Sao lưu & Khôi phục** → bấm **Sao lưu** để tạo file `QuanLyChiTieu_backup.db`.
  4. Bấm **Đăng xuất** → Xác nhận quay về màn hình `LoginActivity` để kết thúc tròn trịa.

- **Lời thoại gợi ý:**
  > *"Cuối cùng, ứng dụng hỗ trợ cá nhân hóa như đổi ảnh đại diện, đổi mật khẩu, chuyển đổi **Dark Mode**, và tính năng **Sao lưu / Khôi phục** toàn bộ tệp cơ sở dữ liệu SQLite để tránh mất dữ liệu. Em xin kết thúc phần demo sản phẩm tại đây, cảm ơn thầy/cô đã lắng nghe và rất mong nhận được góp ý của thầy/cô ạ."*

---

## Phần 3: Phương án rút gọn nếu giảng viên chỉ cho 5 phút

Nếu thời gian trên lớp gấp (~5 phút), giữ nguyên mạch nhưng rút gọn thao tác ở các điểm sau:
1. **Chặng 1 (30s):** Không cần nhập lại luồng Quên mật khẩu, chỉ giới thiệu nhanh màn hình Login (có Google Sign-In & Quên mật khẩu OTP) rồi đăng nhập luôn.
2. **Chặng 2 & 3 (1.5 phút):** Thêm 1 giao dịch ở Trang chủ → sang Lịch sử gõ 1 từ khóa tìm kiếm & chạm 1 giao dịch xem dialog Sửa/Xóa.
3. **Chặng 4 & 5 (1.5 phút):** Show nhanh Ngân sách (nhấn mạnh thanh cảnh báo) → sang Thống kê show Biểu đồ tròn, Biểu đồ cột & bấm Xuất PDF.
4. **Chặng 6 & 7 (1.5 phút):** Vào Cá nhân → mở nhanh 2 mục ấn tượng nhất là **Mục tiêu tiết kiệm (nạp đạt 100%)** và **Thông báo (bấm Gửi thông báo thử nghiệm)** + bật **Dark Mode**.

---

## Phần 4: Câu hỏi phản biện thường gặp & Gợi ý trả lời

1. **Hỏi:** *Tại sao em lưu dữ liệu bằng SQLite mà không đẩy hết lên Firebase Firestore/Realtime DB?*  
   **Trả lời:** Dạ ứng dụng quản lý chi tiêu cá nhân cần hoạt động nhanh, ổn định ngay cả khi người dùng không có mạng (offline-first). Do đó em dùng SQLite cục bộ gồm 6 bảng để lưu toàn bộ dữ liệu giao dịch và sao lưu ra file `.db`, còn Firebase Auth chỉ dùng để xác thực tài khoản và Google Sign-In cho tiện lợi và bảo mật.

2. **Hỏi:** *Biểu đồ tròn và biểu đồ cột em dùng thư viện ngoài hay tự viết?*  
   **Trả lời:** Dạ em tự viết Custom View kế thừa `View` bằng `Canvas` và `Paint` (`PieChartView.java` và `BarChartView.java`), giúp app nhẹ, không phụ thuộc thư viện bên thứ ba và dễ tùy biến màu sắc theo theme của ứng dụng.

3. **Hỏi:** *Nếu người dùng xóa một danh mục đang có nhiều giao dịch thì dữ liệu cũ có bị lỗi không?*  
   **Trả lời:** Dạ không ạ. Trong `DBHelper.deleteCategory()`, em đã kiểm tra `SELECT COUNT(*) FROM transactions WHERE category_id=?`; nếu đã có giao dịch phát sinh thì hệ thống chặn không cho xóa và thông báo cho người dùng, đồng thời các câu truy vấn đều dùng `LEFT JOIN` để đảm bảo an toàn hiển thị.

4. **Hỏi:** *Nhắc nhở hàng ngày hoạt động thế nào nếu người dùng tắt app hoặc khởi động lại điện thoại?*  
   **Trả lời:** Dạ em sử dụng `AlarmManager` kết hợp `DailyReminderReceiver` để phát thông báo đúng giờ cài đặt, và đăng ký `BootReceiver` lắng nghe sự kiện `ACTION_BOOT_COMPLETED` để tự động lên lịch lại mỗi khi thiết bị khởi động lại.
