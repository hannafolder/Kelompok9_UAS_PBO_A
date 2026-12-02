-- =====================================================================
-- U-RIDE | PostgreSQL
-- =====================================================================

DROP TABLE IF EXISTS public.penjualan CASCADE;
DROP TABLE IF EXISTS public.orders CASCADE;
DROP TABLE IF EXISTS public.jenis_pembayaran CASCADE;
DROP TABLE IF EXISTS public.admin CASCADE;
DROP TABLE IF EXISTS public.driver CASCADE;
DROP TABLE IF EXISTS public.customer CASCADE;
DROP TABLE IF EXISTS public.pengguna CASCADE;

CREATE TABLE public.pengguna (
    id       integer GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    nama     varchar(50) NOT NULL,
    telp     varchar(15) NOT NULL,
    role     varchar(10) NOT NULL CHECK (role IN ('Customer', 'Driver', 'Admin')),
    username varchar(30) UNIQUE,
    password varchar(60)
);

CREATE TABLE public.customer (
    customer_id integer PRIMARY KEY REFERENCES public.pengguna(id) ON DELETE CASCADE
);

CREATE TABLE public.driver (
    driver_id       integer PRIMARY KEY REFERENCES public.pengguna(id) ON DELETE CASCADE,
    jenis_kendaraan varchar(30) NOT NULL,
    plat_nomor      varchar(15) NOT NULL
);

CREATE TABLE public.admin (
    admin_id integer PRIMARY KEY REFERENCES public.pengguna(id) ON DELETE CASCADE,
    jabatan  varchar(20) NOT NULL
             CHECK (jabatan IN ('Administrator', 'Owner', 'Manager'))
);

CREATE TABLE public.jenis_pembayaran (
    id    integer GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    jenis varchar(20) NOT NULL UNIQUE
);

INSERT INTO public.jenis_pembayaran (jenis) VALUES ('GoPay'), ('Cash');

CREATE TABLE public.orders (
    id            integer GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    order_id      varchar(30) NOT NULL UNIQUE,
    waktu         timestamp without time zone NOT NULL DEFAULT now(),
    customer      integer NOT NULL REFERENCES public.customer(customer_id),
    driver        integer NOT NULL REFERENCES public.driver(driver_id),
    pembayaran_id integer NOT NULL REFERENCES public.jenis_pembayaran(id),
    pickup        varchar(100) NOT NULL,
    dropoff       varchar(100) NOT NULL,
    rating        integer NOT NULL DEFAULT 0 CHECK (rating BETWEEN 0 AND 5),
    tip           numeric(12,0) NOT NULL DEFAULT 0 CHECK (tip >= 0),
    harga         numeric(12,0) NOT NULL DEFAULT 50000 CHECK (harga >= 0)
);

CREATE TABLE public.penjualan (
    id             integer GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    kode_penjualan varchar(20) NOT NULL UNIQUE,
    tanggal_waktu  timestamp without time zone NOT NULL DEFAULT now(),
    order_id       integer NOT NULL UNIQUE
                   REFERENCES public.orders(id) ON DELETE CASCADE
);

WITH p AS (
    INSERT INTO public.pengguna (nama, telp, role) VALUES
        ('Andi', '081298765432', 'Driver'),
        ('Budi', '081287654321', 'Driver'),
        ('Tristan', '081276543210', 'Driver')
    RETURNING id, nama
)
INSERT INTO public.driver (driver_id, jenis_kendaraan, plat_nomor)
SELECT p.id, v.jenis, v.plat
FROM p
JOIN (VALUES
    ('Andi', 'Motor', 'B 1234 UXR'),
    ('Budi', 'Honda Beat', 'B 7896 TXR'),
    ('Tristan', 'PCX', 'B 6789 BBB')
) AS v(nama, jenis, plat) ON v.nama = p.nama;

WITH a AS (
    INSERT INTO public.pengguna (nama, telp, role, username, password)
    VALUES ('Administrator', '-', 'Admin', 'admin',
            '$2a$12$TBTDYToCMCFnpwn9zquvEuQEFzuMZdKfVz7G.hOmZCNxqrBSp9832')
    RETURNING id
)
INSERT INTO public.admin (admin_id, jabatan)
SELECT id, 'Owner' FROM a;

-- SELECT * FROM public.pengguna ORDER BY id;
-- SELECT * FROM public.jenis_pembayaran;
-- SELECT * FROM public.orders;
-- SELECT * FROM public.penjualan;
