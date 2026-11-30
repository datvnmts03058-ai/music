# Ánh xạ Test Case → Test script (50 test)

| STT | Mã | Mô tả | Phương thức | Nhóm |
|---|---|---|---|---|
| 1 | ENT-01 | Song.prePersist: đặt mặc định active=true, views=0, createdDate | `EntityDefaultsTest#songPrePersistDefaults` | smoke |
| 2 | ENT-02 | Song.prePersist: giữ nguyên giá trị đã đặt (active=false, views=5) | `EntityDefaultsTest#songPrePersistKeepsValues` | regression |
| 3 | ENT-03 | Mess: mặc định chưa đọc, prePersist đặt createdAt | `EntityDefaultsTest#messDefaults` | smoke |
| 4 | ENT-04 | Song mới có status mặc định PENDING; Share mới có sharedDate | `EntityDefaultsTest#defaultStatusAndShareDate` | regression |
| 5 | ADM-02 | User thường vào /AdminController -> chuyển /home | `AdminControllerTest#nonAdminGetRedirected` | smoke |
| 6 | ADM-03 | User thường POST -> 403 | `AdminControllerTest#nonAdminPostForbidden` | smoke |
| 7 | ADM-06 | Admin khóa bài hát | `AdminControllerTest#adminLocksSong` | smoke |
| 8 | ADM-10 | action không hợp lệ -> 400 | `AdminControllerTest#invalidAction` | regression |
| 9 | ADM-20 | User thường không được vào trang duyệt bài (BUG-35) | `ApprovalServletTest#nonAdminCannotOpenApproval` | knownBug |
| 10 | USR-02 | User thường vào /users -> chuyển /home | `UserServletTest#nonAdminRedirected` | smoke |
| 11 | USR-04 | Admin tạo user -> mật khẩu phải băm BCrypt (BUG-03) | `UserServletTest#createdUserPasswordHashed` | knownBug |
| 12 | USR-05 | Tạo user trùng username phải bị chặn (BUG-38) | `UserServletTest#duplicateUsernameBlocked` | knownBug |
| 13 | CHG-01 | Mật khẩu cũ đúng (BCrypt) -> đổi thành công (BUG-02) | `ChangePasswordServletTest#changeWithBcryptAccount` | knownBug |
| 14 | CHG-03 | Mật khẩu mới phải được băm BCrypt (BUG-02) | `ChangePasswordServletTest#newPasswordIsHashed` | knownBug |
| 15 | FGT-02 | Email không khớp -> báo lỗi | `ForgotPasswordServletTest#wrongEmail` | smoke |
| 16 | FGT-03 | Username không tồn tại -> báo lỗi | `ForgotPasswordServletTest#unknownUser` | smoke |
| 17 | FGT-01 | Không được hiển thị mật khẩu ra màn hình (BUG-05) | `ForgotPasswordServletTest#passwordNeverExposed` | knownBug |
| 18 | LOG-01 | Đăng nhập đúng -> lưu session và chuyển /home | `LoginServletTest#validLogin` | smoke |
| 19 | LOG-02 | Sai mật khẩu -> forward về trang đăng nhập (BUG-01) | `LoginServletTest#wrongPasswordForwardsToLoginPage` | knownBug |
| 20 | LOG-05 | Tài khoản mật khẩu thô (admin tạo) không được gây lỗi 500 (BUG-03) | `LoginServletTest#plainPasswordAccountDoesNotCrash` | knownBug |
| 21 | OUT-02 | Đăng xuất hủy session | `LogoutServletTest#invalidatesSession` | smoke |
| 22 | OUT-01 | Đăng xuất chuyển về /login (BUG-08) | `LogoutServletTest#redirectsToLogin` | knownBug |
| 23 | REG-01 | Đăng ký hợp lệ -> mật khẩu BCrypt, role USER, chuyển /login | `RegisterServletTest#validRegister` | smoke |
| 24 | REG-02 | Username đã tồn tại -> báo lỗi, không tạo | `RegisterServletTest#duplicateUsername` | smoke |
| 25 | REG-03 | Username rỗng phải bị từ chối (BUG-09) | `RegisterServletTest#emptyUsernameRejected` | knownBug |
| 26 | REG-09 | Tham số role=ADMIN bị bỏ qua, luôn là USER | `RegisterServletTest#roleParameterIgnored` | regression |
| 27 | RST-01 | Reset: username không tồn tại -> báo lỗi | `ResetServletsTest#resetUnknownUser` | smoke |
| 28 | RST-02 | Chỉ biết username không được mở form đặt lại (BUG-07) | `ResetServletsTest#resetNeedsVerification` | knownBug |
| 29 | MSG-01 | Xem danh sách thông báo | `MessServletsTest#listNotifications` | smoke |
| 30 | MSG-02 | Chưa đăng nhập xem thông báo -> không ném NPE (BUG-28) | `MessServletsTest#notificationsNotLoggedIn` | knownBug |
| 31 | MSG-03 | Đánh dấu đã đọc | `MessServletsTest#markRead` | smoke |
| 32 | MSG-07 | Gửi thông báo cho 1 user | `MessServletsTest#sendToOneUser` | smoke |
| 33 | MSG-09 | User thường không được gửi thông báo (BUG-31) | `MessServletsTest#sendRequiresAdmin` | knownBug |
| 34 | FAV-04 | Chưa đăng nhập -> chuyển /login | `FavoriteServletTest#requiresLogin` | smoke |
| 35 | FAV-01 | Bài chưa yêu thích -> thêm | `FavoriteServletTest#addFavorite` | smoke |
| 36 | FAV-02 | Bài đã yêu thích -> bỏ | `FavoriteServletTest#removeFavorite` | smoke |
| 37 | FAV-06 | songId không tồn tại -> không thêm yêu thích (BUG-20) | `FavoriteServletTest#unknownSongNotAdded` | knownBug |
| 38 | HOME-01 | Chưa đăng nhập vào /home -> chuyển /login | `HomeAndSearchServletTest#homeRequiresLogin` | smoke |
| 39 | HOME-05 | User thường không được xóa bài qua URL (BUG-12) | `HomeAndSearchServletTest#normalUserCannotDeleteSong` | knownBug |
| 40 | SRCH-01 | Tìm theo từ khóa -> gọi search và trả danh sách | `HomeAndSearchServletTest#searchByKeyword` | smoke |
| 41 | SRCH-05 | Từ khóa rỗng không được trả bài chưa duyệt/bị khóa (BUG-14) | `HomeAndSearchServletTest#blankKeywordMustNotListEverything` | knownBug |
| 42 | PLY-01 | Chưa có session -> chuyển /login | `PlaylistSongArtistTest#playlistNoSession` | smoke |
| 43 | PLY-02 | Có session nhưng chưa đăng nhập -> chuyển /login (BUG-21) | `PlaylistSongArtistTest#playlistSessionWithoutUser` | knownBug |
| 44 | PLY-03 | Đã đăng nhập -> hiển thị playlist | `PlaylistSongArtistTest#playlistShown` | smoke |
| 45 | VIEW-01 | POST /song tăng lượt nghe | `PlaylistSongArtistTest#increaseViews` | smoke |
| 46 | VIEW-03 | id không phải số -> không ném lỗi (BUG-27) | `PlaylistSongArtistTest#viewNonNumeric` | knownBug |
| 47 | SHR-03 | Bài hát không tồn tại -> báo lỗi | `ShareServletTest#songNotFound` | smoke |
| 48 | SHR-01 | Chia sẻ hợp lệ -> lưu Share và gửi mail | `ShareServletTest#shareSuccess` | smoke |
| 49 | PRF-01 | Xem hồ sơ của mình | `ProfileServletTest#ownProfile` | smoke |
| 50 | UT-TOKEN-01 | Token đúng độ dài và chỉ gồm chữ/số | `TokenUtilTest#tokenFormat` | smoke |

`smoke` = luồng chính (phải Passed); `regression` = hồi quy; `knownBug` = mô tả hành vi ĐÚNG, FAIL tới khi sửa lỗi BUG-xx.