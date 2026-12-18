-- =====================================================================
--  ỨNG DỤNG QUẢN LÝ NHÀ TRỌ - DỮ LIỆU MẪU
--  Khớp với CSDL ở mục 2.4 của báo cáo (PHONG, NGUOI_THUE, HOA_DON, CAU_HINH).
--
--  Dữ liệu gồm: 12 phòng (9 đang thuê, 3 trống), 13 người thuê (11 đang ở,
--  2 đã trả phòng), 26 hóa đơn (tháng 8 đến tháng 11/2026), 1 dòng cấu hình.
--
--  Các tình huống để thử ứng dụng:
--    * 3 phòng trống: 102, 301, 303.
--    * 2 người sắp hết hạn hợp đồng: Phạm Minh Đức (còn 6 ngày),
--      Bùi Thị Hạnh (còn 9 ngày)  -> dùng date('now', ...) nên luôn đúng.
--    * 1 người chưa đăng ký cư trú: Đỗ Thị Khánh (vào ở 9 ngày trước).
--      Phòng 304 chưa có hóa đơn nào -> thử nhập chỉ số cũ ban đầu.
--    * 4 hóa đơn tháng 11 chưa thu: phòng 104, 202, 203, 302.
--    * Phòng 101: chỉ số cuối tháng 11 là điện 1200, nước 85. Lập hóa đơn
--      tháng 12 với điện 1285, nước 92 sẽ ra 2.972.500 đồng (ví dụ trong báo cáo).
--    * Hóa đơn tháng 9, 10 dùng đơn giá cũ (điện 3.300, nước 14.000) để thấy
--      đổi giá không làm thay đổi hóa đơn cũ.
--    * Phòng 102 và 301 từng có người thuê đã trả phòng (dang_thue = 0).
--
--  Nếu dùng Room: bỏ dòng PRAGMA, chạy các lệnh INSERT sau khi Room đã tạo bảng
--  (ví dụ trong RoomDatabase.Callback.onCreate bằng db.execSQL).
-- =====================================================================
PRAGMA foreign_keys = ON;

-- ---------- CAU_HINH (1 dòng) ----------
INSERT INTO CAU_HINH (ma_cau_hinh, gia_dien, gia_nuoc, phi_rac, phi_internet, ngay_thu_tien, so_ngay_nhac_het_han, so_ngay_nhac_cu_tru)
VALUES (1, 3500, 15000, 20000, 50000, 5, 10, 7);

-- ---------- PHONG (12 phòng) ----------
INSERT INTO PHONG (ma_phong, ten_phong, gia_thue, dien_tich, trang_thai, ghi_chu) VALUES
  (1, 'Phòng 101', 2500000, 20.0, 1, 'Tầng 1'),
  (2, 'Phòng 102', 2300000, 18.0, 0, 'Tầng 1'),
  (3, 'Phòng 103', 2300000, 18.0, 1, 'Tầng 1'),
  (4, 'Phòng 104', 2500000, 22.0, 1, 'Tầng 1, phòng đôi'),
  (5, 'Phòng 201', 2800000, 24.0, 1, 'Tầng 2, có ban công'),
  (6, 'Phòng 202', 2800000, 24.0, 1, 'Tầng 2, phòng đôi'),
  (7, 'Phòng 203', 2800000, 24.0, 1, 'Tầng 2'),
  (8, 'Phòng 204', 2800000, 24.0, 1, 'Tầng 2, có ban công'),
  (9, 'Phòng 301', 3000000, 26.0, 0, 'Tầng 3, có máy lạnh'),
  (10, 'Phòng 302', 3000000, 26.0, 1, 'Tầng 3, có máy lạnh'),
  (11, 'Phòng 303', 3000000, 26.0, 0, 'Tầng 3, có máy lạnh'),
  (12, 'Phòng 304', 3000000, 26.0, 1, 'Tầng 3, có máy lạnh');

-- ---------- NGUOI_THUE (13 người) ----------
INSERT INTO NGUOI_THUE (ma_nguoi_thue, ho_ten, so_dien_thoai, ngay_vao_o, ngay_het_han_hd, tien_coc, dang_thue, da_dang_ky_cu_tru, ngay_dang_ky_cu_tru, ma_phong) VALUES
  (1, 'Nguyễn Văn An', '0900000101', '2026-03-01', '2027-03-01', 2500000, 1, 1, '2026-03-04', 1),
  (2, 'Trần Thị Bình', '0900000103', '2026-02-15', '2027-02-15', 2300000, 1, 1, '2026-02-18', 3),
  (3, 'Lê Hoàng Cường', '0900000104', '2026-04-01', '2027-04-01', 2500000, 1, 1, '2026-04-03', 4),  -- ở chung phòng 104
  (4, 'Phạm Thị Dung', '0900000114', '2026-04-01', '2027-04-01', 0, 1, 1, '2026-04-03', 4),  -- ở chung phòng 104, cọc tính chung
  (5, 'Phạm Minh Đức', '0900000201', date('now','+6 days','-12 months'), date('now','+6 days'), 2800000, 1, 1, date('now','+6 days','-12 months','+3 days'), 5),  -- SẮP HẾT HẠN: còn 6 ngày
  (6, 'Võ Thị Em', '0900000202', '2026-06-01', '2027-06-01', 2800000, 1, 1, '2026-06-03', 6),  -- ở chung phòng 202
  (7, 'Đặng Thị Phương', '0900000212', '2026-06-01', '2027-06-01', 0, 1, 1, '2026-06-03', 6),  -- ở chung phòng 202, cọc tính chung
  (8, 'Hoàng Văn Giang', '0900000203', '2026-05-10', '2027-05-10', 2800000, 1, 1, '2026-05-12', 7),
  (9, 'Bùi Thị Hạnh', '0900000204', date('now','+9 days','-12 months'), date('now','+9 days'), 2800000, 1, 1, date('now','+9 days','-12 months','+2 days'), 8),  -- SẮP HẾT HẠN: còn 9 ngày
  (10, 'Ngô Quang Huy', '0900000302', '2026-07-01', '2027-07-01', 3000000, 1, 1, '2026-07-03', 10),
  (11, 'Đỗ Thị Khánh', '0900000304', date('now','-9 days'), date('now','-9 days','+12 months'), 3000000, 1, 0, NULL, 12),  -- MỚI VÀO Ở 9 ngày, CHƯA ĐĂNG KÝ CƯ TRÚ, chưa có hóa đơn nào
  (12, 'Lý Văn Long', '0900000102', '2025-10-01', '2026-09-30', 2300000, 0, 1, '2025-10-03', 2),  -- ĐÃ TRẢ PHÒNG
  (13, 'Mai Thị Lan', '0900000301', '2025-12-01', '2026-05-31', 3000000, 0, 1, '2025-12-04', 9);  -- ĐÃ TRẢ PHÒNG

-- ---------- HOA_DON (26 hóa đơn) ----------
INSERT INTO HOA_DON (ma_hoa_don, ma_phong, thang, nam, dien_cu, dien_moi, nuoc_cu, nuoc_moi, gia_phong, gia_dien, gia_nuoc, phi_rac, phi_internet, phi_khac, tong_tien, da_thu, ngay_thu) VALUES
  (1, 2, 8, 2026, 1003, 1106, 75, 81, 2300000, 3300, 14000, 20000, 50000, 0, 2793900, 1, '2026-09-05'),
  (2, 1, 9, 2026, 892, 980, 70, 74, 2500000, 3300, 14000, 20000, 50000, 0, 2916400, 1, '2026-10-04'),
  (3, 2, 9, 2026, 1106, 1230, 81, 88, 2300000, 3300, 14000, 20000, 50000, 0, 2877200, 1, '2026-10-05'),
  (4, 3, 9, 2026, 1105, 1218, 122, 128, 2300000, 3300, 14000, 20000, 50000, 0, 2826900, 1, '2026-10-06'),
  (5, 4, 9, 2026, 2410, 2585, 151, 165, 2500000, 3300, 14000, 20000, 50000, 30000, 3373500, 1, '2026-10-07'),
  (6, 5, 9, 2026, 1067, 1141, 97, 103, 2800000, 3300, 14000, 20000, 50000, 0, 3198200, 1, '2026-10-08'),
  (7, 6, 9, 2026, 2139, 2305, 174, 185, 2800000, 3300, 14000, 20000, 50000, 0, 3571800, 1, '2026-10-03'),
  (8, 7, 9, 2026, 2596, 2720, 193, 199, 2800000, 3300, 14000, 20000, 50000, 0, 3363200, 1, '2026-10-04'),
  (9, 8, 9, 2026, 2381, 2476, 102, 110, 2800000, 3300, 14000, 20000, 50000, 0, 3295500, 1, '2026-10-05'),
  (10, 10, 9, 2026, 591, 688, 194, 202, 3000000, 3300, 14000, 20000, 50000, 30000, 3532100, 1, '2026-10-07'),
  (11, 1, 10, 2026, 980, 1078, 74, 78, 2500000, 3300, 14000, 20000, 50000, 0, 2949400, 1, '2026-11-04'),
  (12, 3, 10, 2026, 1218, 1301, 128, 135, 2300000, 3300, 14000, 20000, 50000, 0, 2741900, 1, '2026-11-06'),
  (13, 4, 10, 2026, 2585, 2763, 165, 178, 2500000, 3300, 14000, 20000, 50000, 30000, 3369400, 1, '2026-11-07'),
  (14, 5, 10, 2026, 1141, 1216, 103, 111, 2800000, 3300, 14000, 20000, 50000, 0, 3229500, 1, '2026-11-08'),
  (15, 6, 10, 2026, 2305, 2453, 185, 198, 2800000, 3300, 14000, 20000, 50000, 0, 3540400, 1, '2026-11-03'),
  (16, 7, 10, 2026, 2720, 2813, 199, 206, 2800000, 3300, 14000, 20000, 50000, 0, 3274900, 1, '2026-11-04'),
  (17, 8, 10, 2026, 2476, 2581, 110, 117, 2800000, 3300, 14000, 20000, 50000, 0, 3314500, 1, '2026-11-05'),
  (18, 10, 10, 2026, 688, 809, 202, 210, 3000000, 3300, 14000, 20000, 50000, 30000, 3611300, 1, '2026-11-07'),
  (19, 1, 11, 2026, 1078, 1200, 78, 85, 2500000, 3500, 15000, 20000, 50000, 0, 3102000, 1, '2026-12-04'),
  (20, 3, 11, 2026, 1301, 1387, 135, 141, 2300000, 3500, 15000, 20000, 50000, 0, 2761000, 1, '2026-12-06'),
  (21, 4, 11, 2026, 2763, 2958, 178, 191, 2500000, 3500, 15000, 20000, 50000, 30000, 3477500, 0, NULL),
  (22, 5, 11, 2026, 1216, 1320, 111, 117, 2800000, 3500, 15000, 20000, 50000, 0, 3324000, 1, '2026-12-08'),
  (23, 6, 11, 2026, 2453, 2622, 198, 206, 2800000, 3500, 15000, 20000, 50000, 0, 3581500, 0, NULL),
  (24, 7, 11, 2026, 2813, 2910, 206, 210, 2800000, 3500, 15000, 20000, 50000, 0, 3269500, 0, NULL),
  (25, 8, 11, 2026, 2581, 2706, 117, 121, 2800000, 3500, 15000, 20000, 50000, 0, 3367500, 1, '2026-12-05'),
  (26, 10, 11, 2026, 809, 910, 210, 217, 3000000, 3500, 15000, 20000, 50000, 30000, 3558500, 0, NULL);

-- =====================================================================
--  CÂU TRUY VẤN MẪU (dùng cho Trang chủ, Thống kê, nhắc nhở). Bỏ dấu -- để chạy.
-- =====================================================================
-- Số phòng trống:
--   SELECT COUNT(*) FROM PHONG WHERE trang_thai = 0;
-- Tổng tiền còn nợ và số hóa đơn chưa thu:
--   SELECT COUNT(*), SUM(tong_tien) FROM HOA_DON WHERE da_thu = 0;
-- Doanh thu (đã thu) theo tháng, cho biểu đồ cột:
--   SELECT nam, thang, SUM(tong_tien) AS doanh_thu FROM HOA_DON WHERE da_thu = 1 GROUP BY nam, thang ORDER BY nam, thang;
-- Người thuê có hợp đồng còn từ 10 ngày trở xuống (số âm là đã quá hạn):
--   SELECT n.ho_ten, p.ten_phong, CAST(julianday(n.ngay_het_han_hd) - julianday(date('now')) AS INTEGER) AS so_ngay_con_lai
--   FROM NGUOI_THUE n JOIN PHONG p ON p.ma_phong = n.ma_phong
--   WHERE n.dang_thue = 1 AND julianday(n.ngay_het_han_hd) - julianday(date('now')) <= 10
--   ORDER BY so_ngay_con_lai;
-- Người thuê chưa đăng ký cư trú sau 7 ngày kể từ ngày vào ở:
--   SELECT n.ho_ten, p.ten_phong FROM NGUOI_THUE n JOIN PHONG p ON p.ma_phong = n.ma_phong
--   WHERE n.dang_thue = 1 AND n.da_dang_ky_cu_tru = 0 AND julianday(date('now')) - julianday(n.ngay_vao_o) >= 7;
-- Chỉ số cũ để lập hóa đơn mới của một phòng (lấy từ hóa đơn gần nhất):
--   SELECT dien_moi, nuoc_moi FROM HOA_DON WHERE ma_phong = 1 ORDER BY nam DESC, thang DESC LIMIT 1;
