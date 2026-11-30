# Business Rules – MusicWeb (tri thức cung cấp cho AI theo kỹ thuật RAG)

> File này là "kho tri thức" để dán/đính kèm vào prompt khi nhờ AI sinh Test Plan và Test Case.
> Mỗi quy tắc có mã BR-xx để test case truy vết về quy tắc (traceability).

## 1. Tài khoản và xác thực
- BR-01: Username là duy nhất, bắt buộc. Mật khẩu bắt buộc.
- BR-02: Tài khoản đăng ký mới luôn có role `USER`; không được tự chọn role.
- BR-03: Mật khẩu phải được lưu dạng băm BCrypt (tiền tố `$2a$`/`$2b$`), không lưu thô.
- BR-04: Đăng nhập đúng → lưu `user` vào session và chuyển `/home`. Sai tài khoản hoặc mật khẩu → ở lại trang đăng nhập kèm thông báo «Sai tài khoản hoặc mật khẩu».
- BR-05: Đăng xuất hủy session và chuyển về `/login`.
- BR-06: Quên mật khẩu yêu cầu username + email khớp; hệ thống không được hiển thị mật khẩu.
- BR-07: Đổi mật khẩu yêu cầu đã đăng nhập, mật khẩu cũ đúng, mật khẩu mới trùng với xác nhận.

## 2. Phân quyền
- BR-10: Chỉ `ADMIN` được truy cập: `/AdminController`, `/users`, `/approval`, `/send-mess`, `/report-favorite-users`.
- BR-11: User chưa đăng nhập bị chuyển `/login` khi vào `/home`, `/my-music`, `/favorites`, `/favorite`, `/playlist`, `/add-song`.
- BR-12: User thường chỉ xem/sửa dữ liệu của chính mình.

## 3. Bài hát
- BR-20: Bài do người dùng đăng có trạng thái chờ duyệt: `approved=false`, `active=false`.
- BR-21: Chỉ bài `approved=true` và `active=true` hiển thị ở trang chủ, tìm kiếm, bảng xếp hạng.
- BR-22: Admin duyệt → `approved=true`, `active=true`, status = APPROVED. Admin từ chối → bài bị loại và người đăng nhận thông báo kèm lý do.
- BR-23: Admin khóa → `active=false` (ẩn khỏi người dùng); mở khóa → `active=true`.
- BR-24: Đăng bài bắt buộc có tiêu đề, ca sĩ, file nhạc; ảnh bìa tùy chọn (dùng ảnh mặc định). File tối đa 10 MB, chỉ nhận nhạc (mp3…) và ảnh (jpg/png…).
- BR-25: Tìm kiếm không phân biệt hoa/thường theo tiêu đề, ca sĩ, thể loại; từ khóa rỗng hiển thị danh sách bài hợp lệ (BR-21).
- BR-26: Mỗi lần phát tăng `views` thêm 1.
- BR-27: Không xóa cứng bài/user còn dữ liệu liên quan nếu làm hỏng ràng buộc dữ liệu.

## 4. Yêu thích, chia sẻ, thông báo
- BR-30: Bấm tim lần 1 thêm yêu thích (ghi `likedDate`), lần 2 bỏ yêu thích. Mỗi (user, bài) tối đa một bản ghi.
- BR-31: Danh sách yêu thích/playlist chỉ gồm bài `active=true`.
- BR-32: Chia sẻ bài: yêu cầu đăng nhập, email người nhận hợp lệ, bài đang hoạt động; tạo token ngẫu nhiên 25 ký tự; gửi email có link `/listen?token=`. Chỉ báo thành công khi email gửi được.
- BR-33: Thông báo gửi cho một user hoặc cho tất cả; trạng thái đã đọc tính riêng từng người dùng. Chỉ ADMIN được gửi.

## 5. Báo cáo (ADMIN)
- BR-40: Hiển thị tổng bài, tổng user, tổng lượt nghe, trung bình bài/user (làm tròn 1 chữ số), top 10 người đăng nhiều nhất, 20 lượt upload mới nhất, top 10 bài nhiều view.
- BR-41: Thống kê yêu thích theo bài gồm số lượt, ngày thích gần nhất và sớm nhất.
