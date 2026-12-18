-- =====================================================================
--  ỨNG DỤNG QUẢN LÝ NHÀ TRỌ - TẠO BẢNG (SQLite)
--  Khớp với mục 2.4 của báo cáo. Nếu dùng Room thì KHÔNG chạy file này,
--  Room tự tạo bảng từ các Entity; chỉ dùng file dữ liệu mẫu.
-- =====================================================================
PRAGMA foreign_keys = ON;

DROP TABLE IF EXISTS HOA_DON;
DROP TABLE IF EXISTS NGUOI_THUE;
DROP TABLE IF EXISTS PHONG;
DROP TABLE IF EXISTS CAU_HINH;

CREATE TABLE PHONG (
    ma_phong    INTEGER PRIMARY KEY AUTOINCREMENT,
    ten_phong   TEXT    NOT NULL UNIQUE,
    gia_thue    INTEGER NOT NULL CHECK (gia_thue >= 0),      -- đồng/tháng
    dien_tich   REAL,                                        -- m2
    trang_thai  INTEGER NOT NULL DEFAULT 0 CHECK (trang_thai IN (0, 1)),  -- 0: trống, 1: đang thuê
    ghi_chu     TEXT
);

CREATE TABLE NGUOI_THUE (
    ma_nguoi_thue       INTEGER PRIMARY KEY AUTOINCREMENT,
    ho_ten              TEXT    NOT NULL,
    so_dien_thoai       TEXT,
    ngay_vao_o          TEXT    NOT NULL,                    -- yyyy-MM-dd
    ngay_het_han_hd     TEXT    NOT NULL,                    -- yyyy-MM-dd
    tien_coc            INTEGER NOT NULL DEFAULT 0 CHECK (tien_coc >= 0),
    dang_thue           INTEGER NOT NULL DEFAULT 1 CHECK (dang_thue IN (0, 1)),            -- 1: đang ở, 0: đã trả phòng
    da_dang_ky_cu_tru   INTEGER NOT NULL DEFAULT 0 CHECK (da_dang_ky_cu_tru IN (0, 1)),    -- 0: chưa, 1: đã đăng ký
    ngay_dang_ky_cu_tru TEXT,                                -- yyyy-MM-dd, NULL nếu chưa đăng ký
    ma_phong            INTEGER NOT NULL REFERENCES PHONG (ma_phong),
    CHECK (ngay_het_han_hd >= ngay_vao_o)
);

CREATE TABLE HOA_DON (
    ma_hoa_don    INTEGER PRIMARY KEY AUTOINCREMENT,
    ma_phong      INTEGER NOT NULL REFERENCES PHONG (ma_phong),
    thang         INTEGER NOT NULL CHECK (thang BETWEEN 1 AND 12),
    nam           INTEGER NOT NULL,
    dien_cu       INTEGER NOT NULL,
    dien_moi      INTEGER NOT NULL,
    nuoc_cu       INTEGER NOT NULL,
    nuoc_moi      INTEGER NOT NULL,
    gia_phong     INTEGER NOT NULL,                          -- đơn giá tại thời điểm lập
    gia_dien      INTEGER NOT NULL,
    gia_nuoc      INTEGER NOT NULL,
    phi_rac       INTEGER NOT NULL DEFAULT 0,
    phi_internet  INTEGER NOT NULL DEFAULT 0,
    phi_khac      INTEGER NOT NULL DEFAULT 0,
    tong_tien     INTEGER NOT NULL,
    da_thu        INTEGER NOT NULL DEFAULT 0 CHECK (da_thu IN (0, 1)),   -- 0: chưa thu, 1: đã thu
    ngay_thu      TEXT,                                      -- yyyy-MM-dd, NULL nếu chưa thu
    UNIQUE (ma_phong, thang, nam),
    CHECK (dien_moi >= dien_cu),
    CHECK (nuoc_moi >= nuoc_cu)
);

CREATE TABLE CAU_HINH (
    ma_cau_hinh           INTEGER PRIMARY KEY CHECK (ma_cau_hinh = 1),   -- bảng chỉ có một dòng
    gia_dien              INTEGER NOT NULL CHECK (gia_dien >= 0),
    gia_nuoc              INTEGER NOT NULL CHECK (gia_nuoc >= 0),
    phi_rac               INTEGER NOT NULL CHECK (phi_rac >= 0),
    phi_internet          INTEGER NOT NULL CHECK (phi_internet >= 0),
    ngay_thu_tien         INTEGER NOT NULL DEFAULT 5  CHECK (ngay_thu_tien BETWEEN 1 AND 28),
    so_ngay_nhac_het_han  INTEGER NOT NULL DEFAULT 10 CHECK (so_ngay_nhac_het_han >= 0),
    so_ngay_nhac_cu_tru   INTEGER NOT NULL DEFAULT 7  CHECK (so_ngay_nhac_cu_tru >= 0)
);
