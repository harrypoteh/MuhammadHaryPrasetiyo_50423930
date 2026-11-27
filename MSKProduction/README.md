# MSK Production - Sistem Produksi Roti

Aplikasi desktop untuk mengelola produksi roti pada **MSK Production**. Dibuat dengan
**Java Swing**, **MySQL**, **Hibernate**, **Spring Framework**, **JasperReports**, dan
**Maven**, serta dapat dibuka langsung melalui **NetBeans**.

Aplikasi mencakup pengelolaan produk jadi, pencatatan kegiatan produksi, hasil produksi,
serta **login admin** dan **laporan JasperReports**. Database sengaja dibuat sederhana:
hanya **tiga tabel** — `users`, `produk`, dan `produksi`.

![Dashboard MSK Production](docs/screenshots/01-dashboard.png)

## Daftar Fitur

| No | Menu | Fungsi |
|----|------|--------|
| 1 | **Dashboard** | Ringkasan jumlah produk, produksi berjalan, produksi selesai bulan ini, dan total hasil |
| 2 | **Produk Jadi** | CRUD produk jadi (kode, nama, harga jual, stok) |
| 3 | **Produksi** | Mulai produksi, catat hasil, pantau riwayat, dan hapus data produksi |
| 4 | **Laporan JasperReports** | Pratinjau, cetak, dan ekspor laporan (PDF, Excel, HTML) |

### Halaman awal dan login

1. **Halaman awal** menampilkan identitas aplikasi, daftar fitur, dan **status koneksi
   database** (diperiksa di thread latar).
2. **Login admin** memvalidasi username dan password terhadap tabel `users`. Password
   dicocokkan dalam bentuk hash **SHA-256**.
3. Setelah login berhasil, pengguna masuk ke **dashboard** dengan sidebar empat menu.
4. Tombol **Keluar** pada sidebar membersihkan sesi dan kembali ke halaman awal.

Seluruh alur berjalan di dalam **satu jendela** memakai `CardLayout`
(`Home -> Login -> Workspace`), sehingga tidak ada jendela baru yang dibuka atau ditutup
saat berpindah halaman.

### Alur logika produksi

1. Produk jadi didaftarkan pada menu **Produk Jadi** beserta harga jual dan stok awal.
2. Pada menu **Produksi**, tombol **+ Mulai Produksi** membuat satu kegiatan produksi
   berstatus **BERJALAN**. Kode produksi dibuat otomatis dengan pola `PRD-001`.
3. Tombol **Catat Hasil** menyelesaikan produksi: dalam satu transaksi database aplikasi
   menyimpan jumlah hasil, menandai produksi **SELESAI**, dan **menambah stok produk
   jadi** sebesar jumlah hasil tersebut.
4. Data produksi lama tetap tersimpan sebagai riwayat dan dapat difilter per rentang
   tanggal.

## Struktur Database

Hanya tiga tabel, tanpa tabel bahan baku, resep, pesanan, maupun pemakaian bahan.

| Tabel | Isi | Kolom penting |
|-------|-----|---------------|
| `users` | Akun admin untuk login | `username`, `password` (SHA-256), `nama`, `role` |
| `produk` | Produk jadi dan stoknya | `kode`, `nama`, `harga_jual`, `stok` |
| `produksi` | Kegiatan produksi | `kode`, `produk_id`, `jumlah_rencana`, `jumlah_hasil`, `tanggal_mulai`, `tanggal_selesai`, `status`, `catatan` |

Relasi: `produksi.produk_id` → `produk.id` (foreign key `ON DELETE RESTRICT`), sehingga
produk yang sudah dipakai pada data produksi tidak dapat dihapus.

Status produksi hanya dua: **BERJALAN** dan **SELESAI**.

## Laporan JasperReports

Lima desain `.jrxml` tersedia di `src/main/resources/report` dan dapat dipilih dari menu
**Laporan JasperReports**:

| No | Berkas desain | Isi laporan | Filter tanggal |
|----|---------------|-------------|----------------|
| 1 | `AkunReport.jrxml` | Daftar akun pengguna | - |
| 2 | `HakAksesReport.jrxml` | Rekap akun per hak akses (grup + subtotal) | - |
| 3 | `StatistikAkunReport.jrxml` | Statistik akun per hak akses beserta persentase | - |
| 4 | `LaporanHasilReport.jrxml` | Hasil produksi selesai beserta selisih rencana | Ya |
| 5 | `LaporanProduksiReport.jrxml` | Rekap kegiatan produksi per status (grup + subtotal) | Ya |

Tombol **Lihat Semua Laporan** menggabungkan kelima desain menjadi satu dokumen melalui
master report `GabunganReport.jrxml`. Karena header, footer, dan nomor halaman berada di
master, penomoran "Halaman X / Y" berlaku untuk seluruh dokumen gabungan.

Fitur halaman laporan:

- pratinjau di dalam panel memakai `JRViewer`, dan dapat dibuka juga di jendela
  `JasperViewer`;
- ekspor ke **PDF**, **Excel (.xlsx)**, dan **HTML**;
- cetak langsung melalui `JasperPrintManager`;
- membuka desain terpilih pada **Jaspersoft Studio** (lokasi diatur di
  `src/main/resources/studio/studio.properties` atau system property `msk.studio.path`);
- filter **periode** (rentang tanggal) untuk dua laporan produksi, dengan tombol pintas
  **Bulan Ini** dan **Tahun Ini**.

## Arsitektur Singkat

| Lapisan | Teknologi | Keterangan |
|---------|-----------|------------|
| Antarmuka | Java Swing + FlatLaf | `AppFrame` (CardLayout) berisi `HomePanel`, `LoginPanel`, `WorkspacePanel` |
| Container | Spring Framework 6 | `AnnotationConfigApplicationContext` + `@ComponentScan` + `@EnableAspectJAutoProxy` |
| Akses data produksi | JDBC | DAO produksi memakai koneksi langsung untuk transaksi stok yang eksplisit |
| Akses data akun | **Hibernate ORM 6** | `SessionFactory` programatik, entity `@Entity` (`User`, `Produk`, `Produksi`), `UserDAO` |
| Laporan | JasperReports 6 | `ReportGenerator` (bean Spring) + `LaporanLoggingAspect` (AOP) |
| Database | MySQL / MariaDB | Satu database `msk_production` untuk akun dan produksi |

> Proyek ini memakai **Spring Framework**, bukan Spring Boot: tidak ada
> auto-configuration maupun embedded server. Container dibuat manual di
> `MSKProduction.main()` lalu disimpan di `ApplicationContextHolder` agar komponen
> Swing dapat mengambil bean seperti `UserDAO` dan `ReportGenerator`.

Dialek Hibernate dipilih otomatis. Driver MySQL melaporkan MariaDB dengan versi
kompatibilitas `5.5.5-10.4.32-MariaDB`, sehingga `DialekMariaDbResolver` membaca versi
asli dan mengembalikan `MariaDBDialect` yang tepat. Aplikasi berjalan baik pada MySQL 8
maupun MariaDB bawaan XAMPP tanpa mengubah konfigurasi.

Aspek AOP `LaporanLoggingAspect` membungkus setiap method publik `ReportGenerator`,
sehingga jendela Output NetBeans menampilkan durasi pembuatan laporan:

```
INFO: [LAPORAN] mulai  buatGabungan(LocalDate, LocalDate)
INFO: [LAPORAN] selesai buatGabungan() dalam 412 ms
```

## Prasyarat

- **JDK 17** atau lebih baru (proyek diuji dengan Java 21).
- **NetBeans 17** atau lebih baru (opsional, untuk membuka proyek).
- **MySQL/MariaDB** yang berjalan, misalnya dari **XAMPP**.
- **Maven** (NetBeans sudah menyertakan Maven bawaan).

Dependensi utama:

- MySQL Connector/J 8.4.0
- Hibernate ORM 6.6.59.Final
- Spring Framework 6.2.0 (`spring-context`, `spring-jdbc`, `spring-aop`)
- AspectJ Weaver 1.9.22
- JasperReports 6.21.2 + `jasperreports-fonts`
- Apache POI 5.2.2 (ekspor XLSX; `log4j-api` dikecualikan karena proyek memakai
  `java.util.logging`)
- FlatLaf 3.5.4

## Menjalankan di NetBeans

1. Jalankan **Apache MySQL** dari XAMPP Control Panel.
2. Buka NetBeans, pilih **File > Open Project**.
3. Pilih folder proyek `MSKProduction`, lalu klik **Open Project**.
4. Klik **Run Project** (F6) atau **Run > Run Project**.
5. Aplikasi akan membuat database dan data contoh secara otomatis bila belum ada.
6. Pada halaman awal, klik **Masuk sebagai Admin**.

### Akun bawaan

| Username | Password |
|----------|----------|
| `admin`  | `admin123` |

> Password disimpan dalam bentuk hash SHA-256
> (`240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9`).

## Menjalankan dari Command Line

```bash
mvn clean package
java -jar target/MSKProduction.jar
```

Atau langsung melalui Maven:

```bash
mvn exec:java
```

## Pengaturan Database

Konfigurasi bawaan:

| Pengaturan | Nilai |
|------------|-------|
| Host | `localhost` |
| Port | `3306` |
| Database | `msk_production` |
| User | `root` |
| Password | *(kosong)* |

Konfigurasi dapat diubah dari tombol **Pengaturan Database** pada halaman awal.
Pengaturan akan disimpan di:

```
~/.mskproduction/database.properties
```

Pada Windows, lokasi tersebut biasanya:

```
C:\Users\<nama-user>\.mskproduction\database.properties
```

Nilai yang sama dipakai oleh JDBC (DAO produksi, laporan) maupun Hibernate
(`SessionFactory`), sehingga tidak ada dua konfigurasi terpisah.

### Opsi 1 - Otomatis (disarankan)

Cukup jalankan aplikasi. Saat start, aplikasi akan:

- membuat database `msk_production` bila belum ada,
- membuat ketiga tabel dari `schema.sql` (termasuk tabel `users`),
- mengisi akun admin dan data contoh dari `seed.sql` bila tabel masih kosong.

### Opsi 2 - Import manual

Jika ingin membuat database melalui phpMyAdmin atau MySQL CLI, import berkas:

```
database/msk_production.sql
```

Melalui MySQL CLI:

```bash
mysql -u root -p < database/msk_production.sql
```

Setelah import, jalankan aplikasi seperti biasa.

### Data contoh

Database awal berisi:

- 1 akun admin (`admin` / `admin123`),
- 3 produk jadi (Roti Tawar Gandum, Roti Manis Keju, Roti Sobek Cokelat),
- 3 kegiatan produksi: 2 selesai (riwayat) dan 1 berjalan.

### Database versi lama

Bila komputer Anda masih menyimpan database versi tujuh tabel (`bahan_baku`, `resep`,
`pesanan`, `pemakaian_bahan`), aplikasi akan menyesuaikannya otomatis saat dijalankan:
tabel-tabel lama dihapus dan tabel `produksi` dibuat ulang sesuai struktur tiga tabel.
Data produksi lama **tidak** dipindahkan karena jumlah produknya tercatat pada tabel
`pesanan` yang ikut dihapus. Buat cadangan lebih dulu bila data tersebut masih
diperlukan:

```bash
mysqldump -u root msk_production > cadangan.sql
```

## Struktur Proyek

```
MSKProduction/
├── pom.xml
├── nbactions.xml
├── README.md
├── database/
│   └── msk_production.sql          # Skrip import manual (3 tabel)
├── docs/
│   └── screenshots/                # Tangkapan layar aplikasi
└── src/main/
    ├── java/com/mycompany/mskproduction/
    │   ├── MSKProduction.java      # Entry point (tema, database, Spring, AppFrame)
    │   ├── config/                 # AppConfig, HibernateConfig, DialekMariaDbResolver,
    │   │                           # ApplicationContextHolder
    │   ├── dao/                    # UserDAO (Hibernate) + DAO produk & produksi (JDBC)
    │   ├── db/Database.java        # Koneksi, bootstrap, dan URL JDBC
    │   ├── model/                  # Produk, Produksi, User (entity @Entity) + Session
    │   ├── report/                 # ReportGenerator, AOP logging, StudioConnector
    │   ├── service/                # Logika produksi dan penambahan stok
    │   ├── ui/                     # AppFrame, BasePage, Ui, dialog
    │   │   └── panel/              # HomePanel, LoginPanel, WorkspacePanel, ReportPanel, modul
    │   └── util/                   # Format angka/tanggal & hash password
    └── resources/
        ├── db/
        │   ├── schema.sql          # Skema 3 tabel (users, produk, produksi)
        │   └── seed.sql            # Data contoh produk dan produksi
        ├── report/                 # 5 desain .jrxml + GabunganReport.jrxml
        └── studio/studio.properties# Lokasi Jaspersoft Studio
```

## Tangkapan Layar

| Halaman Awal | Login Admin |
|--------------|-------------|
| ![Halaman awal](docs/screenshots/00-halaman-awal.png) | ![Login](docs/screenshots/00-login.png) |

| Dashboard | Produk Jadi |
|-----------|-------------|
| ![Dashboard](docs/screenshots/01-dashboard.png) | ![Produk jadi](docs/screenshots/02-produk-jadi.png) |

| Produksi | Laporan JasperReports |
|----------|-----------------------|
| ![Produksi](docs/screenshots/03-produksi.png) | ![Jasper](docs/screenshots/04-laporan-jasperreports.png) |

## Catatan

- Aplikasi ini berfokus pada **proses produksi**. Penjualan, pembelian, keuangan,
  penggajian, pengelolaan bahan baku, dan resep tidak termasuk dalam ruang lingkup.
- Semua operasi yang mengubah stok dijalankan dalam transaksi database agar data tetap
  konsisten.
- Skema tabel dimiliki `schema.sql`; Hibernate dijalankan dengan `hbm2ddl.auto=none`
  sehingga tidak mengubah struktur tabel.
- Jika koneksi database gagal, periksa apakah MySQL sudah berjalan dan sesuaikan
  pengaturan melalui tombol **Pengaturan Database** pada halaman awal.
