# Nhật ký prompt – Sinh Test Plan và Test Case bằng Gen AI + RAG

Mỗi lần dùng AI ghi đủ ba phần: **(1) Prompt**, **(2) Bản AI sinh ra (nguyên văn)**, **(3) Bản nhóm chỉnh sửa + lý do**.
Công cụ/mô hình: Claude (Anthropic) – ghi lại đúng phiên bản bạn dùng: `____________` · Ngày: `____/____/2026`

---
## Lần 1 – Sinh Test Plan ngắn gọn
### (1) Prompt (đã đính kèm RAG: docs/business_rules.md và mã nguồn controller)
```
Bạn là Test Lead. Dựa vào TRI THỨC NGHIỆP VỤ (file business_rules.md) và mã nguồn các servlet đính kèm,
hãy viết Test Plan NGẮN GỌN (tối đa 2 trang) cho ứng dụng MusicWeb gồm: mục tiêu, phạm vi (có/không kiểm thử),
chiến lược và mức kiểm thử, môi trường, công cụ, vai trò, tiêu chí vào/ra, rủi ro.
Chỉ dựa trên tri thức được cung cấp; điều gì không có trong tài liệu thì ghi "Cần xác nhận" thay vì tự bịa.
```
### (2) Bản AI sinh ra
> *(Dán nguyên văn câu trả lời của AI. Bản đầy đủ do AI sinh trong buổi làm việc nằm ở MusicWeb_KeHoachKiemThu.docx, phiên bản 1.0.)*

### (3) Bản nhóm chỉnh sửa
| Mục | AI viết | Nhóm sửa thành | Lý do |
|---|---|---|---|
| Môi trường DB | SQL Server (giả định) | `____` | Xác nhận lại DB thật của nhóm |
| Vai trò | 5 người | `____` | Theo số thành viên thực tế |
| Lịch | 4 tuần | `____` | Theo deadline môn học |

---
## Lần 2 – Sinh bộ Test Case chi tiết (kỹ thuật thiết kế: phân vùng tương đương, giá trị biên, bảng quyết định, chuyển trạng thái, error guessing)
### (1) Prompt
```
Với từng servlet trong mã nguồn đính kèm, sinh test case theo các kỹ thuật: phân vùng tương đương, giá trị biên,
bảng quyết định (phân quyền USER/ADMIN/khách), chuyển trạng thái (bài hát: chờ duyệt → đã duyệt/từ chối, mở ↔ khóa),
đoán lỗi (id không phải số, thiếu tham số).
Mỗi test case gồm: Mã, Module, Mô tả, Điều kiện, Các bước, Dữ liệu, Kết quả mong đợi (căn cứ business rule BR-xx).
Kết quả mong đợi phải lấy từ business_rules.md, KHÔNG suy ra từ hành vi hiện tại của code.
```
### (2) Bản AI sinh ra
> Bộ 133 test case trong `MusicWeb_TestCases.xlsx` (sheet TestCases), bản gốc trước khi nhóm sửa.

### (3) Bản nhóm chỉnh sửa
| Test case | AI viết | Nhóm sửa | Lý do |
|---|---|---|---|
| `____` | `____` | `____` | `____` |

---
## Lần 3 – Sinh test script JUnit từ test case
### (1) Prompt
```
Từ test case [LOG-01..LOG-07, REG-01..REG-09, ...] viết JUnit 5 + Mockito kiểm thử các phương thức doGet/doPost của servlet.
Mock DAO bằng reflection, mock HttpServletRequest/Response. Gắn @Tag("smoke") cho test luồng chính,
@Tag("knownBug") cho test mô tả hành vi ĐÚNG mà code hiện tại vi phạm. @DisplayName bắt đầu bằng mã test case.
```
### (2) Bản AI sinh ra → thư mục `src/test/java` (bản v1).
### (3) Bản nhóm chỉnh sửa
| File | AI viết | Nhóm sửa | Lý do |
|---|---|---|---|
| `____` | `____` | `____` | `____` |

---
## Đánh giá chất lượng đầu ra AI (nhóm tự điền)
- Số test case AI sinh sai/trùng/thiếu: `____`
- Lỗi nghiệp vụ AI bịa ra (không có trong RAG): `____`
- Kết luận: `____`
