# 0031_AntoniusBarber

Aplikasi mobile Android untuk reservasi dan manajemen barbershop AntoniusBarber.
Project Akhir mata kuliah Pengembangan Aplikasi Mobile.

- **Nama** : Ridwan Hasri Setiawan
- **NIM** : 20240140031
- **Kelas** : A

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

| No | Fitur | Status | Keterangan |
| --- | --- | --- | --- |
| 1 | Authentication | Selesai | Register, login, access token JWT, refresh token otomatis, logout |
| 2 | Authorization | Selesai | Role Admin dan Customer, tampilan dan hak akses terpisah |
| 3 | Kelola Layanan | Selesai | CRUDS layanan oleh Admin, pencarian, daftar untuk Customer |
| 4 | Kelola Barber | Selesai | CRUDS barber, foto barber dari galeri, detail barber dengan ulasan dan rata-rata rating |
| 5 | Booking | Selesai | Buat booking, riwayat, ubah jadwal dan catatan oleh Customer, batalkan, ubah status oleh Admin |
| 6 | Ulasan | Selesai | Buat ulasan untuk booking selesai, ubah ulasan milik Customer, hapus |
| 7 | Kelola Pelanggan | Selesai | CRUDS akun pelanggan oleh Admin, pencarian |
| 8 | Penyimpanan File Lokal | Selesai | `PhotoStorage` menyimpan, membaca, dan menghapus foto di penyimpanan internal |
| 9 | Navigasi dan Validasi | Selesai | Satu NavHost, route terdefinisi, validasi form, indikator loading dan pesan kesalahan |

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
| `docs: README progress project` | Dokumentasi README |
| `chore: abaikan folder konfigurasi IDE` | `.idea/` masuk `.gitignore` |
| `chore: tambahkan version catalog Gradle` | `gradle/libs.versions.toml` |
| `feat: model data user, layanan, barber, booking, ulasan` | Model data seluruh entitas |
| `feat: kontrak endpoint REST API dengan Retrofit` | `ApiService` |
| `feat: klien HTTP dengan token dan refresh otomatis` | `ApiClient`, `TokenHolder`, `TokenAuthenticator` |
| `feat: penanganan error jaringan dan hasil API` | `ApiResult`, `ApiCall`, `ErrorMapper` |
| `feat: penyimpanan sesi dengan DataStore` | `SessionManager` |
| `feat: repository autentikasi, layanan, dan booking` | `AuthRepository`, `ServiceRepository`, `BookingRepository` |
| `chore: lengkapi ikon launcher dan test bawaan` | Resource ikon dan test |
| `feat: tambah halaman ubah jadwal booking` | `BookingEditScreen`, `BookingViewModel` |
| `feat: tombol ubah jadwal dan ubah ulasan di riwayat booking` | `BookingHistoryScreen`, `Routes` |
| `feat: dukung mode ubah pada form ulasan` | `ReviewFormScreen` |
| `feat: daftarkan route ubah jadwal dan parameter ulasan` | `AppNavHost` |
| `feat: komponen tampilan foto barber` | `BarberPhoto` |
| `feat: pilih foto barber dari galeri pada kelola barber` | `ManageBarberScreen` |
| `feat: tampilkan foto barber di daftar dan detail` | `BarberListScreen`, `BarberDetailScreen` |

**Total commit sampai 19 Desember 2026: 45 commit** (commit pembaruan README ini tidak dihitung).

---

## Struktur Folder

```text
app/src/main/java/com/example/antoniusbarber/
├── AntoniusBarberApp.kt          # Application + ServiceLocator
├── MainActivity.kt               # Entry point
├── data/
│   ├── ApiResult.kt              # Pembungkus hasil API
│   ├── local/
│   │   ├── PhotoStorage.kt       # Simpan & baca foto lokal
│   │   └── SessionManager.kt     # Token & data pengguna (DataStore)
│   ├── model/                    # User, Service, Barber, Booking, Review, Requests, Responses
│   ├── remote/                   # ApiService, ApiClient, TokenHolder, TokenAuthenticator
│   └── repository/               # Auth, Service, Barber, Booking, Review, Account
├── ui/
│   ├── components/               # AppComponents, DropdownPicker, Scaffolds, DateTimeFields, BarberPhoto
│   ├── navigation/               # Routes, AppNavHost
│   ├── theme/                    # Color, Theme, Type
│   └── view/
│       ├── auth/                 # LoginScreen, RegisterScreen
│       ├── customer/             # Beranda, layanan, barber, booking, ubah jadwal, ulasan
│       ├── profile/              # ProfileScreen
│       └── admin/                # Dashboard dan kelola data
├── util/Formatter.kt             # Format rupiah, tanggal, jam
└── viewmodel/                    # Auth, Service, Barber, Booking, Review, Account
```

---

## Cara Menjalankan

1. Buka folder project di Android Studio.
2. Tunggu Gradle sync selesai.
3. Jalankan backend REST API pada repository `0031_API_AntoniusBarber`.
4. Jalankan aplikasi pada emulator atau perangkat Android 7.0 (API 24) ke atas.

---

## Sisa Pekerjaan

- Pengujian alur lengkap.
- Persiapan presentasi.
