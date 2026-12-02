-- =====================================================================
-- MIGRASI: menambah fitur Manage Admin tanpa menghapus data lama.
-- =====================================================================
CREATE TABLE IF NOT EXISTS public.admin (
    admin_id integer PRIMARY KEY REFERENCES public.pengguna(id) ON DELETE CASCADE,
    jabatan  varchar(20) NOT NULL
             CHECK (jabatan IN ('Administrator', 'Owner', 'Manager'))
);

INSERT INTO public.admin (admin_id, jabatan)
SELECT id, 'Owner' FROM public.pengguna
WHERE role = 'Admin'
  AND id NOT IN (SELECT admin_id FROM public.admin);

-- SELECT p.id, p.nama, p.username, a.jabatan
-- FROM public.pengguna p JOIN public.admin a ON a.admin_id = p.id;