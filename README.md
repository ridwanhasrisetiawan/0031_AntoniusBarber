# 0031_AntoniusBarber

Aplikasi mobile Android untuk reservasi dan manajemen barbershop **AntoniusBarber**.
Project Akhir mata kuliah Pengembangan Aplikasi Mobile 2026.

- **Nama** : Ridwan Hasri Setiawan
- **NIM** : 20240140031
- **Kelas** : A
- **Kampus** : Universitas Muhammadiyah Yogyakarta

---

## Teknologi

| Komponen | Teknologi |
| --- | --- |
| Bahasa | Kotlin |
| UI | Jetpack Compose (Material 3) |
| Navigasi | Navigation Compose |
| State management | MVVM, ViewModel + StateFlow |
| Klien HTTP | Retrofit, Gson, OkHttp |
| Penyimpanan lokal | DataStore, penyimpanan internal aplikasi |
| Database | MySQL (diakses melalui REST API, tanpa Room) |

---

## Status Fitur

Keterangan: **Selesai** = sudah ada di repository, **Sebagian** = sebagian file
sudah di-commit, **Belum** = belum masuk repository.

| No | Fitur | Status | Keterangan |
| --- | --- | --- | --- |
| 1 | Authentication | Sebagian | Layar login dan register, ViewModel, repository autentikasi |
| 2 | Authorization | Sebagian | Dua role (Admin dan Customer), route dan scaffold terpisah |
| 3 | Kelola Layanan | Sebagian | Repository, ViewModel, layar daftar dan kelola layanan |
| 4 | Kelola Barber | Sebagian | Repository, ViewModel, layar daftar, detail, dan kelola barber |
| 5 | Booking | Sebagian | ViewModel, form booking dengan pemilih tanggal dan jam, riwayat booking |
| 6 | Ulasan | Sebagian | Repository, ViewModel, form ulasan, kelola ulasan oleh Admin |
| 7 | Kelola Pelanggan | Sebagian | Repository, ViewModel, layar kelola pelanggan oleh Admin |
| 8 | Penyimpanan File Lokal | Selesai | `PhotoStorage` menyimpan, membaca, dan menghapus foto di penyimpanan internal |
| 9 | Navigasi dan Validasi | Sebagian | Routes, NavHost, komponen input, validasi form |

> Catatan: lapisan data (model, `ApiService`, `ApiClient`, `SessionManager`,
> `ApiResult`) belum masuk repository, sehingga aplikasi belum dapat dijalankan
> penuh dari commit terakhir. Bagian tersebut sedang dikerjakan.

---

## Progress Pengerjaan

### 6 Desember 2026

| Commit | Deskripsi |
| --- | --- |
| `Initialize Android project with Gradle configuration and dependencies` | Inisialisasi project, Gradle, dan dependency |
| `Add Android app manifest, resources, themes, and launcher icons` | Manifest, resource, ikon launcher |
| `Add Jetpack Compose theme, color schemes, and typography` | Tema Material 3 (`Color`, `Theme`, `Type`) |

### 9 Desember 2026

| Commit | Deskripsi |
| --- | --- |
| `Add Barber repository with CRUD operations` | Repository barber |
| `Add Account and Review repositories with CRUD operations` | Repository akun dan ulasan |
| `Add AuthViewModel with login, register, and session management` | ViewModel autentikasi |
| `Add BarberViewModel and ServiceViewModel with CRUD operations` | ViewModel barber dan layanan |

### 11 Desember 2026

| Commit | Deskripsi |
| --- | --- |
| `Add reusable UI components for text fields, search, dialogs, and loading states` | Komponen input, pencarian, dialog, loading |
| `Add DropdownPicker and Scaffold UI components` | Komponen pilihan dropdown dan scaffold |
| `Add Routes object for Jetpack Compose navigation` | Definisi route navigasi |
| `Add LoginScreen UI for user login` | Layar login |
| `Add RegisterScreen UI for user registration` | Layar register |

### 17 Desember 2026

| Commit | Deskripsi |
| --- | --- |
| `Add PhotoStorage for local photo storage management` | Penyimpanan foto lokal |
| `Add BarberListScreen and BarberDetailScreen UI for customer barber browsing` | Daftar dan detail barber |
| `Add ServiceListScreen UI for customer service list` | Daftar layanan |
| `Add BookingViewModel with CRUD operations` | ViewModel booking |
| `Add BookingFormScreen UI and date/time picker components` | Form booking dengan pemilih tanggal dan jam |
| `Add BookingHistoryScreen UI for customer booking history` | Riwayat booking |

### 19 Desember 2026

| Commit | Deskripsi |
| --- | --- |
| `Add AccountViewModel and ReviewViewModel for account and review management` | ViewModel akun dan ulasan |
| `Add ReviewFormScreen UI for customer reviews` | Form ulasan |
| `Add ProfileScreen UI and formatting utility functions` | Profil dan utilitas format |
| `Add CustomerHomeScreen UI for customer home screen` | Beranda Customer |
| `Add AdminHomeScreen UI for admin dashboard` | Dashboard Admin |
| `Add ManageBarberScreen and ManageServiceScreen UI for admin management` | Kelola barber dan layanan |
| `Add ManageBookingScreen, ManageCustomerScreen, and ManageReviewScreen UI for admin management` | Kelola booking, pelanggan, ulasan |
| `Add MainActivity, ServiceLocator, and AppNavHost navigation` | Entry point dan perakitan navigasi |

**Total commit sampai 19 Desember 2026: 26 commit.**

---

## Struktur Folder

```text
app/src/main/java/com/example/antoniusbarber/
├── AntoniusBarberApp.kt          # Application + ServiceLocator
├── MainActivity.kt               # Entry point
├── data/
│   ├── local/PhotoStorage.kt     # Simpan & baca foto lokal
│   └── repository/               # Barber, Account, Review
├── ui/
│   ├── components/               # AppComponents, DropdownPicker, Scaffolds, DateTimeFields
│   ├── navigation/               # Routes, AppNavHost
│   ├── theme/                    # Color, Theme, Type
│   └── view/
│       ├── auth/                 # LoginScreen, RegisterScreen
│       ├── customer/             # Beranda, layanan, barber, booking, ulasan
│       ├── profile/              # ProfileScreen
│       └── admin/                # Dashboard dan kelola data
├── util/Formatter.kt             # Format rupiah, tanggal, jam
└── viewmodel/                    # Auth, Service, Barber, Booking, Review, Account
```

---

## Cara Menjalankan

1. Buka folder project di Android Studio.
2. Tunggu Gradle sync selesai.
3. Jalankan pada emulator atau perangkat Android 7.0 (API 24) ke atas.

Backend REST API berada pada repository terpisah: `0031_API_AntoniusBarber`.

---

## Rencana Berikutnya

- Menyelesaikan dan meng-commit lapisan data (model, Retrofit, DataStore, ApiResult).
- Menghubungkan seluruh layar dengan REST API.
- Pengujian alur lengkap dan persiapan presentasi.
