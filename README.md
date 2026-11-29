# Quản Lý Chi Tiêu Cá Nhân (`QuanLyChiTieu`)

Ứng dụng Android quản lý thu chi cá nhân được phát triển bằng **Java** và **SQLite**, kết hợp **Firebase Authentication / Google Sign-In** và **Material Design 3** (đồ án môn học Lập trình Thiết bị Di động — `LTTBDD_INT4211`).

Ứng dụng hỗ trợ người dùng ghi chép giao dịch thu/chi hằng ngày, kiểm soát ngân sách theo tháng và theo từng danh mục, theo dõi mục tiêu tiết kiệm, tự động hóa giao dịch định kỳ, thống kê trực quan bằng biểu đồ và xuất báo cáo PDF / Excel (CSV).

---

## Mục lục

1. [Công nghệ & Cấu hình Build](#1-công-nghệ--cấu-hình-build)
2. [Tính năng chính](#2-tính-năng-chính)
3. [Kiến trúc & Cấu trúc mã nguồn](#3-kiến-trúc--cấu-trúc-mã-nguồn)
4. [Thiết kế Cơ sở dữ liệu (SQLite)](#4-thiết-kế-cơ-sở-dữ-liệu-sqlite)
5. [Các luồng kỹ thuật nổi bật](#5-các-luồng-kỹ-thuật-nổi-bật)
6. [Hướng dẫn cài đặt & Cấu hình](#6-hướng-dẫn-cài-đặt--cấu-hình)
7. [Lưu ý vận hành & Bảo mật](#7-lưu-ý-vận-hành--bảo-mật)

---

## 1. Công nghệ & Cấu hình Build

| Thành phần | Thông số trong dự án |
|---|---|
| **Tên dự án / Application ID** | `QuanLyChiTieu` / `com.example.quanlychitieu` |
| **Ngôn ngữ & JDK** | Java 8 (`sourceCompatibility` & `targetCompatibility` `1.8`) |
| **Android SDK** | `minSdk 24` (Android 7.0) — `targetSdk 34` / `compileSdk 34` |
| **Build Tool** | Android Gradle Plugin `8.5.2`, Gradle `8.7`, Google Services plugin `4.4.2` |
| **Giao diện (UI)** | AndroidX (`appcompat:1.7.0`, `constraintlayout:2.1.4`, `recyclerview:1.3.2`), Material Components `1.12.0`, Custom Canvas Views (`PieChartView`, `BarChartView`) |
| **Lưu trữ cục bộ** | SQLite (`quanlychitieu.db`, version `3`) qua `DBHelper` + `SharedPreferences` (`Session`, `NotificationHelper`) |
| **Xác thực & Cloud** | Firebase BoM `33.1.2` (`firebase-auth`), Google Play Services Auth (`play-services-auth:21.2.0`) |
| **Gửi Email OTP** | JavaMail API (`android-mail:1.6.7`, `android-activation:1.6.7`) qua SMTP Gmail (`GMailSender`) |
| **Xuất báo cáo** | `android.graphics.pdf.PdfDocument` (`PdfExporter`), CSV UTF-8 BOM (`ExcelExporter`), chia sẻ qua `FileProvider` |

---

## 2. Tính năng chính

### Tài khoản & Xác thực
- **Đăng ký & Đăng nhập truyền thống (Offline)**: Lưu tài khoản trong SQLite với mật khẩu băm `SHA-256` (`Utils.hash`), hoạt động hoàn toàn độc lập không cần Internet.
- **Đăng nhập Google (Firebase Auth + Google Sign-In)**: Xác thực qua Google/Firebase và tự động đồng bộ người dùng vào bảng `users` trong SQLite (`DBHelper.syncFirebaseUser`). Có chế độ tương thích khi thiếu `idToken` trên môi trường thử nghiệm.
- **Quên mật khẩu 3 bước với OTP qua Gmail**: Nhập email → gửi mã OTP 6 chữ số có hiệu lực 5 phút qua `GMailSender` (kèm đếm ngược gửi lại 60 giây và hộp thoại OTP Demo nếu chưa cấu hình SMTP) → đặt mật khẩu mới.
- **Hồ sơ cá nhân (`ProfileFragment`)**: Đổi ảnh đại diện (resize tối đa `512x512` lưu cục bộ trong `files/avatars/`), đổi mật khẩu, chuyển chế độ giao diện (**Theo hệ thống / Sáng / Tối**), sao lưu & khôi phục tệp CSDL (`QuanLyChiTieu_backup.db`).

### Quản lý Giao dịch & Danh mục
- **Tổng quan trang chủ (`HomeFragment`)**: Hiển thị số dư, tổng thu, tổng chi tháng hiện tại, thanh tiến độ ngân sách tháng và danh sách giao dịch gần đây; hỗ trợ thao tác nhanh thêm Thu / Chi.
- **Thêm / Sửa / Xóa giao dịch (`AddTransactionActivity`, `TransactionActions`)**: Phân loại `income` (thu) và `expense` (chi), chọn danh mục, ngày giao dịch và ghi chú; tự động kiểm tra ngưỡng cảnh báo ngân sách khi có chi tiêu mới.
- **Lịch sử & Bộ lọc nâng cao (`HistoryFragment`)**: Tìm kiếm theo từ khóa, lọc theo loại (`Tất cả` / `Thu` / `Chi`), lọc theo danh mục và lọc theo khoảng ngày (`fromDate` – `toDate`).
- **Quản lý danh mục (`ManageCategoriesActivity`)**: Khởi tạo sẵn 12 danh mục mặc định (`user_id = 0`: 8 danh mục chi tiêu, 4 danh mục thu nhập) và cho phép mỗi người dùng thêm, sửa, xóa danh mục riêng.

### Ngân sách, Tiết kiệm & Giao dịch định kỳ
- **Ngân sách tháng (`BudgetFragment`)**: Thiết lập tổng ngân sách tháng (`category_id = 0`) và hạn mức chi tiết cho từng danh mục chi tiêu; hiển thị cảnh báo trực quan khi đạt **80%–99%** (`isWarning`) hoặc **>= 100%** (`isExceeded` / `isFull`).
- **Mục tiêu tiết kiệm (`SavingsGoalActivity`)**: Tạo mục tiêu với số tiền đích, ngày bắt đầu/kết thúc, nạp thêm tiền tích lũy và theo dõi phần trăm hoàn thành (`active` / `completed`).
- **Giao dịch định kỳ (`RecurringTransactionsActivity`)**: Hỗ trợ chu kỳ `daily` (hằng ngày), `weekly` (hằng tuần), `monthly` (hằng tháng), `yearly` (hằng năm). Khi mở `MainActivity`, `HomeFragment` hoặc `RecurringTransactionsActivity`, hệ thống gọi `DBHelper.processDueRecurringTransactions(userId)` để tự động sinh giao dịch đến hạn và tính ngày kỳ tiếp theo.

### Thống kê, Thông báo & Xuất báo cáo
- **Thống kê trực quan (`StatsFragment`)**:
  - Xem theo **Ngày / Tháng / Năm** với điều hướng lùi/tiến kỳ.
  - So sánh chi tiêu tháng hiện tại với tháng trước và chỉ ra danh mục chi tiêu lớn nhất.
  - **Biểu đồ tròn (`PieChartView`)** phân bổ chi tiêu theo danh mục và **Biểu đồ cột (`BarChartView`)** xu hướng thu – chi 12 tháng trong năm.
- **Xuất & Chia sẻ báo cáo**:
  - **PDF (`PdfExporter`)**: Tạo báo cáo khổ A4 (`595 x 842 pt`), tự phân trang (tối đa 25 giao dịch/trang), lưu tại `getExternalFilesDir(null)/reports/BaoCao_ChiTieu_yyyyMMdd_HHmmss.pdf`.
  - **Excel / CSV (`ExcelExporter`)**: Xuất file `.csv` kèm UTF-8 BOM (`0xEF 0xBB 0xBF`) để Microsoft Excel hiển thị đúng tiếng Việt có dấu.
  - Chia sẻ tệp trực tiếp qua Android `Intent.ACTION_SEND` sử dụng `FileProvider`.
- **Hệ thống thông báo (`NotificationHelper`, `NotificationSettingsActivity`)**:
  - 3 Notification Channel: nhắc nhở ghi chép hằng ngày (`channel_daily_reminder`), cảnh báo hạn mức ngân sách 80% / 100% (`channel_budget_alert`), nhắc hóa đơn định kỳ (`channel_recurring_bill`).
  - Lên lịch hằng ngày bằng `AlarmManager` (mặc định `20:00`) qua `DailyReminderReceiver` và tự đặt lại lịch sau khi khởi động lại thiết bị qua `BootReceiver`.

---

## 3. Kiến trúc & Cấu trúc mã nguồn

Ứng dụng tổ chức theo mô hình phân tầng theo package trong `app/src/main/java/com/example/quanlychitieu/`:

```text
app/src/main/java/com/example/quanlychitieu/
├── data/
│   ├── db/
│   │   └── DBHelper.java                 # SQLiteOpenHelper (CRUD, thống kê, migration v1->v3, recurring)
│   └── model/                            # POJO models: User, Category, CategorySum, Transaction,
│                                         # Budget, SavingsGoal, RecurringTransaction
├── export/
│   ├── ExcelExporter.java                # Xuất báo cáo CSV (UTF-8 BOM)
│   └── PdfExporter.java                  # Xuất báo cáo PDF khổ A4 bằng PdfDocument
├── receiver/
│   ├── BootReceiver.java                 # Khôi phục lịch nhắc sau BOOT_COMPLETED
│   └── DailyReminderReceiver.java        # Gửi nhắc nhở hằng ngày & cảnh báo hóa đơn định kỳ đến hạn
├── ui/
│   ├── auth/                             # LoginActivity, RegisterActivity, ForgotPasswordActivity
│   ├── activity/                         # MainActivity, AddTransactionActivity, ManageCategoriesActivity,
│   │                                     # SavingsGoalActivity, RecurringTransactionsActivity,
│   │                                     # NotificationSettingsActivity
│   ├── fragment/                         # HomeFragment, HistoryFragment, BudgetFragment,
│   │                                     # StatsFragment, ProfileFragment
│   ├── adapter/                          # TransactionAdapter
│   └── widget/                           # BarChartView, PieChartView (Custom View vẽ bằng Canvas)
└── util/
    ├── GMailSender.java                  # Gửi email OTP qua SMTP (smtp.gmail.com:587)
    ├── NotificationHelper.java           # Quản lý NotificationChannel, AlarmManager & cảnh báo ngân sách
    ├── Session.java                      # SharedPreferences lưu uid, ngân sách mặc định, Dark/Light mode
    ├── TransactionActions.java           # Hộp thoại thao tác Sửa / Xóa giao dịch dùng chung
    └── Utils.java                        # Format tiền VNĐ, ngày ISO, SHA-256, xử lý ảnh avatar
```

### Luồng điều hướng chính

```mermaid
flowchart TD
    Login["LoginActivity (LAUNCHER)"] -->|Dang nhap thanh cong| Main["MainActivity"]
    Login --> Register["RegisterActivity"]
    Login --> Forgot["ForgotPasswordActivity (OTP 3 buoc)"]

    Main --> Home["HomeFragment"]
    Main --> History["HistoryFragment"]
    Main --> Budget["BudgetFragment"]
    Main --> Stats["StatsFragment"]
    Main --> Profile["ProfileFragment"]

    Home -->|Them Thu / Chi| AddTx["AddTransactionActivity"]
    History -->|Sua giao dich| AddTx
    Stats -->|Xuat PDF / CSV| Share["FileProvider + ACTION_SEND"]

    Profile --> Savings["SavingsGoalActivity"]
    Profile --> Recurring["RecurringTransactionsActivity"]
    Profile --> Notif["NotificationSettingsActivity"]
    Profile --> Categories["ManageCategoriesActivity"]
```

---

## 4. Thiết kế Cơ sở dữ liệu (SQLite)

Cơ sở dữ liệu cục bộ tên `quanlychitieu.db` (`DB_VERSION = 3`) được quản lý bởi `DBHelper`. Mọi dữ liệu nghiệp vụ đều gắn với `user_id` để cô lập dữ liệu giữa các tài khoản trên cùng thiết bị.

```mermaid
erDiagram
    users ||--o{ categories : "user_id (0 = mac dinh)"
    users ||--o{ transactions : "user_id"
    users ||--o{ budgets : "user_id"
    users ||--o{ savings_goals : "user_id"
    users ||--o{ recurring_transactions : "user_id"
    categories ||--o{ transactions : "category_id"
    categories ||--o{ budgets : "category_id (0 = tong thang)"
    categories ||--o{ recurring_transactions : "category_id"

    users {
        INTEGER id PK
        TEXT name
        TEXT email UK
        TEXT password
        TEXT firebase_uid
        TEXT avatar
    }
    categories {
        INTEGER id PK
        INTEGER user_id
        TEXT name
        TEXT type
        TEXT icon
    }
    transactions {
        INTEGER id PK
        INTEGER user_id
        TEXT type
        INTEGER category_id
        INTEGER amount
        TEXT note
        TEXT date
    }
    budgets {
        INTEGER id PK
        INTEGER user_id
        TEXT month
        INTEGER amount
        INTEGER category_id
    }
    savings_goals {
        INTEGER id PK
        INTEGER user_id
        TEXT name
        INTEGER target_amount
        INTEGER current_amount
        TEXT start_date
        TEXT end_date
        TEXT status
    }
    recurring_transactions {
        INTEGER id PK
        INTEGER user_id
        TEXT type
        INTEGER category_id
        INTEGER amount
        TEXT note
        TEXT start_date
        TEXT frequency
        TEXT next_date
        INTEGER is_active
    }
```

### Chi tiết các bảng & Quy ước dữ liệu
- **`users`**: Lưu tài khoản đăng ký cục bộ (`password` lưu dạng chuỗi `SHA-256`) và tài khoản đồng bộ từ Google/Firebase (`firebase_uid`, `avatar` lưu đường dẫn file ảnh cục bộ).
- **`categories`**: `user_id = 0` là 12 danh mục hệ thống mặc định (`Ăn uống`, `Mua sắm`, `Đi lại`, `Hóa đơn`, `Tiết kiệm`, `Học tập`, `Sức khỏe`, `Khác`, `Tiền lương`, `Tiền thưởng`, `Đầu tư`, `Thu nhập khác`). `type` nhận `"expense"` hoặc `"income"`.
- **`transactions`**: `date` lưu theo chuẩn ISO `yyyy-MM-dd` để hỗ trợ lọc/so sánh chuỗi theo khoảng thời gian.
- **`budgets`**: `month` lưu định dạng `yyyy-MM`. Quy ước `category_id = 0` là tổng ngân sách tháng; `category_id > 0` là hạn mức riêng cho từng danh mục.
- **`savings_goals`**: Theo dõi `target_amount`, `current_amount`, `status` (`"active"` hoặc `"completed"`).
- **`recurring_transactions`**: `frequency` gồm `"daily"`, `"weekly"`, `"monthly"`, `"yearly"`; `is_active` (`1` = bật, `0` = tắt); `next_date` tự động tịnh tiến mỗi khi phát sinh giao dịch.
- **Migration**: `DBHelper.onUpgrade` hỗ trợ nâng cấp từ v1 → v2 (thêm `categories.user_id`, `users.firebase_uid`, tạo `budgets`, `savings_goals`, `recurring_transactions`) và v2 → v3 (thêm `users.avatar`).

---

## 5. Các luồng kỹ thuật nổi bật

### 5.1. Tự động ghi nhận Giao dịch định kỳ & Cảnh báo Ngân sách
1. Khi người dùng vào `MainActivity`, `HomeFragment` hoặc `RecurringTransactionsActivity`, ứng dụng gọi `DBHelper.processDueRecurringTransactions(userId)`.
2. Các bản ghi `is_active = 1` có `next_date <= today` được tự động chèn vào bảng `transactions` (kèm hậu tố `" (Tự động)"` trong ghi chú) và cập nhật `next_date` sang kỳ kế tiếp.
3. Khi phát sinh chi tiêu mới hoặc vào màn hình chính, `NotificationHelper.checkAndNotifyBudget(context, userId)` tính tỷ lệ `expense * 100 / totalBudget` và bắn thông báo một lần cho mỗi mốc `>= 80%` và `>= 100%` trong tháng (trạng thái đã gửi lưu trong `SharedPreferences`).

### 5.2. Lịch nhắc hằng ngày & Khởi động lại thiết bị
- `NotificationHelper.scheduleDailyReminder` dùng `AlarmManager.setInexactRepeating` kích hoạt `DailyReminderReceiver` (mặc định `20:00`, có thể chỉnh trong `NotificationSettingsActivity`).
- `DailyReminderReceiver` vừa gửi thông báo nhắc ghi chép, vừa kiểm tra danh sách `recurring_transactions` có `next_date` trùng ngày hôm nay để nhắc hóa đơn đến hạn.
- `BootReceiver` lắng nghe `android.intent.action.BOOT_COMPLETED` (khai báo trong `AndroidManifest.xml`) để đặt lại lịch nhắc sau khi thiết bị khởi động lại.

### 5.3. Xuất & Chia sẻ tệp qua `FileProvider`
- `PdfExporter` và `ExcelExporter` lưu báo cáo vào `context.getExternalFilesDir(null)/reports/`.
- `AndroidManifest.xml` cấu hình `androidx.core.content.FileProvider` với authority `${applicationId}.fileprovider` và `res/xml/file_paths.xml`, cho phép chia sẻ file an toàn trên Android 7.0+ (`minSdk 24`) mà không cần cấp quyền bộ nhớ ngoài diện rộng.

---

## 6. Hướng dẫn cài đặt & Cấu hình

### Bước 1: Yêu cầu môi trường
- **Android Studio** hỗ trợ Android Gradle Plugin `8.5.2` và **Gradle 8.7** (JDK 17+ để chạy Gradle, target Java 8 cho app).
- Android SDK Platform **API 34** (`compileSdk 34`), thiết bị/Emulator chạy Android **7.0 (API 24)** trở lên.

### Bước 2: Clone & Mở dự án
1. Clone repository về máy:
   ```bash
   git clone https://github.com/voducbinh000-boop/LTTBDD_INT4211.git
   ```
2. Mở thư mục `LTTBDD_INT4211` trong Android Studio.
3. Chờ Gradle đồng bộ các dependency từ Google Maven & Maven Central (lưu ý `settings.gradle` dùng `RepositoriesMode.FAIL_ON_PROJECT_REPOS`).

### Bước 3: Cấu hình Firebase Authentication & Google Sign-In
- Dự án sử dụng plugin `com.google.gms.google-services`. Để bật đăng nhập Google thực tế, cần thêm mã **SHA-1** của máy build lên Firebase Console và đặt tệp `google-services.json` vào:
  ```text
  app/google-services.json
  ```
- Xem hướng dẫn chi tiết từng bước tại: [`HUONG_DAN_CAU_HINH_FIREBASE.md`](HUONG_DAN_CAU_HINH_FIREBASE.md).
- *(Lưu ý: Đăng ký/đăng nhập cục bộ qua SQLite vẫn hoạt động bình thường ngay cả khi ngoại tuyến.)*

### Bước 4: Cấu hình gửi OTP qua Gmail SMTP (tùy chọn)
- Trong `app/src/main/java/com/example/quanlychitieu/util/GMailSender.java`, cập nhật `SENDER_EMAIL` và `SENDER_APP_PASSWORD` (App Password 16 ký tự từ tài khoản Google đã bật Xác minh 2 bước).
- Nếu chưa cấu hình hoặc gửi thất bại (`NO_CONFIG` / `AuthenticationFailed`), màn hình `ForgotPasswordActivity` tự động cung cấp chế độ hiển thị mã OTP thử nghiệm (Demo) để kiểm thử luồng khôi phục mật khẩu.

### Bước 5: Chạy ứng dụng & Cấp quyền Runtime
- Các quyền khai báo trong `AndroidManifest.xml`:
  - `INTERNET`: Dùng cho Firebase Auth, Google Sign-In và gửi email SMTP.
  - `POST_NOTIFICATIONS`: Trên Android 13 (API 33+), ứng dụng sẽ yêu cầu quyền hiển thị thông báo khi vào `NotificationSettingsActivity`.
  - `SCHEDULE_EXACT_ALARM` & `RECEIVE_BOOT_COMPLETED`: Phục vụ hẹn giờ nhắc nhở và khôi phục lịch sau khi khởi động lại máy.

---

## 7. Lưu ý vận hành & Bảo mật

- **Không đưa thông tin nhạy cảm lên Git công khai**: Tránh commit `app/google-services.json` thật hoặc App Password thật trong `GMailSender.java` lên repository công khai.
- **`android:allowBackup="false"`**: Đã tắt tự động sao lưu hệ thống trong `AndroidManifest.xml`; người dùng chủ động sao lưu/khôi phục dữ liệu SQLite trong mục **Sao lưu dữ liệu** ở tab `ProfileFragment`.
- **Chi tiết tính năng Sao lưu**: Tệp sao lưu được lưu nội bộ ứng dụng tại `getExternalFilesDir(null)/QuanLyChiTieu_backup.db`. Nếu khôi phục bản sao lưu không chứa tài khoản đang đăng nhập, ứng dụng sẽ tự đăng xuất về `LoginActivity`.
