# Dokumen Resmi: ERD, Use Case & Titik Koordinat Tilok Geofencing
## Sistem Informasi & Presensi Pegawai (SIAP) RS Jiwa Tampan Provinsi Riau

---

## 1. Titik Koordinat Resmi Tilok Geofencing

Titik acuan validasi kehadiran biometrik pegawai Rumah Sakit Jiwa Tampan berbasis geofencing GPS:

| Parameter Geofencing | Nilai / Spesifikasi Teknis | Keterangan |
| :--- | :--- | :--- |
| **Latitude (Garis Lintang)** | `0.465791` | `0°27'56.8" N` (Derajat Menit Detik) |
| **Longitude (Garis Bujur)** | `101.381957` | `101°22'55.0" E` (Derajat Menit Detik) |
| **Radius Geofence Sah** | `200 Meter` | Batas keliling area sah presensi |
| **Nama Fasilitas** | **Rumah Sakit Jiwa Tampan** | Pemerintah Provinsi Riau |
| **Alamat Fisik** | **Jl. HR. Soebrantas Km. 12.5, Panam** | Kel. Simpang Baru, Kec. Bina Widya (Tampan), Kota Pekanbaru, Riau 28293 |
| **Zona Waktu** | `WIB (UTC+7)` | Sinkronisasi jam server SIMRS |
| **Formula Perhitungan Jarak** | **Haversine Formula** | \( d = 2R \cdot \arcsin\left(\sqrt{\sin^2\left(\frac{\Delta\phi}{2}\right) + \cos\phi_1\cos\phi_2\sin^2\left(\frac{\Delta\lambda}{2}\right)}\right) \) |

> [!IMPORTANT]
> - Pegawai dengan jarak GPS **\(\le 200\text{ meter}\)** dari titik pusat dikategorikan **"Dalam Radius Tilok (Sah)"** dan dapat melakukan **Presensi Reguler** dan **Presensi Dording**.
> - Pegawai dengan jarak GPS **\(> 200\text{ meter}\)** dikategorikan **"Luar Tilok"** dan wajib menggunakan alur **Presensi Luar Tilok (PDT)** dengan melampirkan nomor Surat Tugas dan foto bukti kegiatan.

---

## 2. Entity Relationship Diagram (ERD)

Berikut adalah struktur hubungan antar entitas basis data relasional pada SIAP RSJ Tampan:

```mermaid
erDiagram
    PEGAWAI ||--o{ PRESENSI : "melakukan"
    PEGAWAI ||--o{ PRESENSI_PDT : "mengajukan"
    PEGAWAI ||--o{ JADWAL_DINAS : "memiliki"
    PEGAWAI ||--o{ JADWAL_DORDING : "memiliki"
    PEGAWAI }o--|| UNIT_KERJA : "bernaung di"
    PRESENSI }o--|| SHIFT : "mengacu pada"
    PRESENSI }o--|| TITIK_LOKASI : "terverifikasi di"
    PRESENSI ||--o| FOTO_BIOMETRIK : "dilengkapi"
    PRESENSI_PDT ||--o| FOTO_BIOMETRIK : "dilengkapi"
    PRESENSI_PDT }o--|| TITIK_LOKASI : "di luar radius"
    SHIFT ||--|| KONFIGURASI_JAM : "memiliki aturan"

    PEGAWAI {
        string nip PK "NIP Pegawai (Unique)"
        string nama "Nama Lengkap + Gelar"
        string role "Jabatan (Perawat, Dokter, dll)"
        string roleType "pegawai, katim, admin, superadmin"
        string badge "Label Tugas (Ners, Dokter Jaga)"
        string unit "Instalasi Penugasan"
        string status "Aktif / Nonaktif"
    }

    UNIT_KERJA {
        string kode_unit PK "Kode Instalasi"
        string nama_unit "Nama Unit (Rawat Inap, IGD, NAPZA)"
        string kepala_instalasi "NIP Kepala Instalasi"
    }

    SHIFT {
        string kode_shift PK "P, S, M, D, C, L"
        string nama_shift "Pagi, Sore, Malam, Dording, Cuti, Libur"
        string jam_masuk "07:00 / 13:00 / 20:30"
        string jam_pulang "16:00 / 21:00 / 07:30"
        string warna "Kode Warna Label HEX"
    }

    KONFIGURASI_JAM {
        string kode_shift PK, FK "Relasi ke SHIFT"
        string batas_masuk "07:00 WIB"
        string batas_pulang "16:00 WIB"
        int toleransi_menit "15 Menit"
    }

    TITIK_LOKASI {
        string kode_tilok PK "TILOK-RSJT-01"
        float latitude "0.465791"
        float longitude "101.381957"
        int radius_meter "200"
        string nama_fasilitas "RS Jiwa Tampan"
    }

    PRESENSI {
        string id_presensi PK "UUID / Transaksi"
        string nip FK "NIP Pegawai"
        date tanggal "YYYY-MM-DD"
        string jenis_presensi "sekarang / dording"
        time jam_masuk "Waktu Scan Masuk"
        time jam_pulang "Waktu Scan Pulang"
        float jarak_meter "Jarak dari Pusat RSJ"
        string status "Hadir Tepat Waktu / Terlambat"
        string kode_status "SWM (Tepat), TL (Terlambat)"
    }

    PRESENSI_PDT {
        string id_pdt PK "PDT-001"
        string nip FK "NIP Pegawai"
        date tanggal "Tanggal Dinas"
        time jam_pengajuan "Waktu Submit"
        string lokasi_tujuan "Instansi Tujuan Dinas"
        string surat_tugas "Nomor Surat Tugas (ST)"
        string alasan "Diklat, Rujukan, dll"
        string status_approval "Pending / Disetujui / Ditolak"
        string approved_by "NIP Pejabat Penyetuju"
    }

    FOTO_BIOMETRIK {
        string id_foto PK "UUID"
        string id_presensi FK "Relasi Transaksi"
        string foto_url "Base64 / File Path"
        string tipe_absen "masuk / pulang"
        string watermark_info "Tanggal, Jam, Lat, Long"
    }
```

### Kamus Data Entitas Utama:
1. **PEGAWAI (`nip` PK):** Menyimpan identitas pegawai, gelar, jabatan, unit tugas, dan hak akses.
2. **PRESENSI (`id_presensi` PK, `nip` FK):** Menyimpan log transaksi harian absensi reguler & dording.
3. **PRESENSI_PDT (`id_pdt` PK, `nip` FK):** Menyimpan berkas pengajuan absensi dinas luar tilok beserta alur verifikasi (Pending / Disetujui / Ditolak).
4. **TITIK_LOKASI (`kode_tilok` PK):** Menyimpan koordinat pusat geofence RSJ Tampan dan toleransi radius meter.
5. **SHIFT (`kode_shift` PK):** Definisi kode dinas: `P` (Pagi: 07:00-16:00), `S` (Sore: 13:00-21:00), `M` (Malam: 20:30-07:30), `D` (Dording: 13:00-21:00), `C` (Cuti Resmi), `L` (Libur/Off).

---

## 3. Use Case Diagram

Sistem SIAP RSJ Tampan membagi wewenang ke dalam 4 Aktor utama:

```mermaid
flowchart LR
    subgraph Aktor ["Aktor Pengguna"]
        P["Pegawai / Ners / Dokter"]
        K["Kepala Instalasi / Katim"]
        A["Admin Kepegawaian"]
        S["Super Admin SIMRS"]
    end

    subgraph SIAP ["Sistem Informasi & Absensi Pegawai (SIAP RSJ Tampan)"]
        UC1(["UC-01: Presensi Reguler (Masuk & Pulang)"])
        UC2(["UC-02: Presensi Dording (Shift 2)"])
        UC3(["UC-03: Pengajuan Presensi Luar Tilok (PDT)"])
        UC4(["UC-04: Lihat Jadwal Dinas & Kalender Roster"])
        UC5(["UC-05: Verifikasi & Approval PDT"])
        UC6(["UC-06: Penetapan Jadwal Dinas Unit (Roster)"])
        UC7(["UC-07: Kelola Master Data Pegawai"])
        UC8(["UC-08: Konfigurasi Tilok Geofence & Jam"])
        UC9(["UC-09: Rekap & Audit Log Kehadiran"])
    end

    P --> UC1
    P --> UC2
    P --> UC3
    P --> UC4
    P --> UC9

    K --> UC4
    K --> UC5
    K --> UC6
    K --> UC9

    A --> UC5
    A --> UC7
    A --> UC9

    S --> UC5
    S --> UC6
    S --> UC7
    S --> UC8
    S --> UC9
```

### Tabel Matriks Hak Akses Use Case:

| Kode Use Case | Nama Fitur | Pegawai / Medis | Ka. Instalasi / Katim | Admin Kepegawaian | Super Admin SIMRS |
| :--- | :--- | :---: | :---: | :---: | :---: |
| **UC-01** | Presensi Reguler (Masuk & Pulang) | ✅ | ✅ | ✅ | ✅ |
| **UC-02** | Presensi Dording (Dinas Sambung) | ✅ | ✅ | ✅ | ✅ |
| **UC-03** | Pengajuan Presensi Luar Tilok (PDT) | ✅ | ✅ | ✅ | ✅ |
| **UC-04** | Lihat Jadwal & Kalender Roster Pribadi | ✅ | ✅ | ✅ | ✅ |
| **UC-05** | Verifikasi & Approval Berkas PDT | ❌ | ✅ | ✅ | ✅ |
| **UC-06** | Penetapan Jadwal Dinas Staf Ruangan | ❌ | ✅ | ❌ | ✅ |
| **UC-07** | Kelola Master Pegawai (Tambah/Edit/Nonaktif) | ❌ | ❌ | ✅ | ✅ |
| **UC-08** | Konfigurasi Tilok Geofence & Jam Kerja | ❌ | ❌ | ❌ | ✅ |
| **UC-09** | Rekap Absensi & Ekspor Laporan (Excel/PDF) | ✅ (Pribadi) | ✅ (Unit) | ✅ (Semua) | ✅ (Semua) |

---

## 4. Lokasi File Download yang Tersedia

File-file berikut telah disiapkan di direktori proyek dan siap Anda buka di browser maupun diunduh langsung:

1. **File Interaktif HTML (Bisa Dibuka di Browser & Ada Tombol Download SVG/PDF):**
   - Jalur File: [siap-rsj-tampan-erd-usecase-download.html](file:///d:/Absen/siap-rsj-tampan-erd-usecase-download.html)
   - Fitur: Tombol *"Cetak / Simpan sebagai PDF"*, *"Download File ERD (SVG)"*, *"Download File Use Case (SVG)"*, serta Peta Leaflet interaktif koordinat RSJ Tampan.
2. **File Markdown Dokumentasi Lengkap:**
   - Jalur File: [DOKUMEN_ERD_USECASE_KOORDINAT.md](file:///d:/Absen/DOKUMEN_ERD_USECASE_KOORDINAT.md)
