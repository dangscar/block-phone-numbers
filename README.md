# NumberBlockingApp - Ứng Dụng Chặn Cuộc Gọi Số Lạ

Ứng dụng Android giúp chặn tự động các cuộc gọi từ số lạ (không nằm trong danh bạ) hoặc chặn theo các đầu số tùy chọn, tích hợp cơ chế tắt chuông tức thì không làm phiền người dùng.

---

## 🌟 Tính Năng Chính

1. **Chặn tất cả số lạ**: Bật công tắc để chặn toàn bộ các số điện thoại không lưu trong Danh bạ (bao gồm cả số ẩn / No Caller ID).
2. **Chặn số lạ theo đầu số**: Chọn các đầu số cần chặn (`01`, `02`, `03`, `04`, `05`, `06`, `07`, `08`, `09`) khi không bật chế độ chặn tất cả.
3. **Tắt chuông & ẩn màn hình gọi tức thì**:
   - Tự động ngắt âm lượng chuông hệ thống ngay khi số lạ gọi đến.
   - Sử dụng `CallScreeningService` chuẩn Android 10+ để ngắt cuộc gọi ngầm.
4. **Giữ cuộc gọi hợp lệ**: Mọi số điện thoại đã lưu trong Danh bạ sẽ được cho phép gọi đến bình thường.
5. **Giao diện hiện đại**: Xây dựng bằng **Jetpack Compose (Material 3)**, hiển thị cảnh báo quyền trực quan.

---

## 📱 Hướng Dẫn Cài Đặt & Cấp Quyền

Để ứng dụng hoạt động chính xác và chặn cuộc gọi ngầm thành công, bạn cần hoàn thành các bước cấp quyền sau:

### Bước 1: Cài đặt ứng dụng
- Tải tệp `app-debug.apk` và cài đặt vào thiết bị Android.

### Bước 2: Cấp quyền Danh bạ
- Khi mở ứng dụng lần đầu, hệ thống sẽ hiển thị thông báo xin quyền:
  - **Đọc danh bạ (`READ_CONTACTS`)**: Để phân biệt số nào có trong danh bạ (cho phép gọi) và số ngoài danh bạ (chặn).
  - **Đọc trạng thái điện thoại (`READ_PHONE_STATE`)**: Để theo dõi cuộc gọi đến.
- Bấm **Cho phép (Allow)**.

### Bước 3: Cấp quyền Trợ lý Chặn cuộc gọi (Bắt buộc)
- Trên giao diện chính của ứng dụng, nếu thấy thẻ thông báo màu đỏ **"⚠️ Quyền hệ thống chưa được cấp"**:
  1. Nhấn nút **"Cấp quyền chặn cuộc gọi"**.
  2. Một hộp thoại hệ thống của Android sẽ hiện ra hỏi cài đặt Trợ lý chặn cuộc gọi & ID người gọi.
  3. Chọn ứng dụng **NumberBlockingApp** và bấm **Đặt làm mặc định (Set as default)**.
- Thẻ thông báo trên UI sẽ chuyển sang màu xanh **"✓ Trợ lý chặn cuộc gọi hệ thống đã kích hoạt"**.

---

## 🛠️ Hướng Dẫn Sử Dụng

1. **Chặn toàn bộ số ngoài danh bạ**:
   - Gạt công tắc **"Chặn tất cả số lạ"** sang trạng thái **Bật**.
   - Mọi số không nằm trong danh bạ khi gọi đến sẽ bị chặn âm thầm, điện thoại không đổ chuông.

2. **Chặn số lạ theo đầu số**:
   - Tắt công tắc **"Chặn tất cả số lạ"**.
   - Tích chọn các đầu số muốn chặn (ví dụ: `01`, `02`, `03`...). Các số lạ bắt đầu bằng đầu số đã chọn sẽ bị chặn, các số lạ khác vẫn đổ chuông bình thường.

---

## 🔧 Yêu Cầu Hệ Thống

- **Android OS**: Android 7.0 (API Level 24) trở lên.
- Khuyến nghị: Android 10 (API Level 29) trở lên để đạt hiệu quả tắt chuông ngầm tốt nhất.
