DROP TABLE IF EXISTS produk;
CREATE TABLE produk (
    id      INTEGER PRIMARY KEY AUTOINCREMENT,
    nama    TEXT    NOT NULL,
    harga   REAL    NOT NULL,
    stok    INTEGER NOT NULL
);

INSERT INTO produk (nama, harga, stok) VALUES
    ('Mouse Wireless Silent', 175000.0, 12),
    ('Keyboard Mechanical',   450000.0, 8),
    ('Monitor 24 inci',      1500000.0, 5);
