# TernakKU — konteks project untuk Claude Code

Bahasa komunikasi dengan user: **Bahasa Indonesia**. User adalah mahasiswa yang mengerjakan
UCP 2 mata kuliah Pemrograman Aplikasi Mobile (PAM). Jelaskan setiap perubahan dengan singkat
agar user bisa mempertanggungjawabkannya saat presentasi/tanya jawab.

## Soal (ringkas)
Aplikasi manajemen peternakan "TernakKU": RESTful API Node.js/Express + MySQL (sudah ada,
dari dosen) dan **aplikasi mobile Kotlin** (yang dikerjakan di repo ini).
- Semua fitur CRUDS katalog hewan hanya bisa diakses user yang sudah login (JWT).
- Wajib: arsitektur **MVVM**, **Jetpack Compose**, **Navigation Compose**.
- Penanganan error yang komprehensif, sinkronisasi data yang tepat.
- Deadline: 9/10 Desember 2026 pukul 21:00 WIB. Presentasi: 5 menit demo + 15 menit tanya jawab.

## Repository & struktur folder
- GitHub: `dfamrln/UCP2PAM_0078` (public)
- Folder lokal:
  ```
  UCP2.../
  ├── ternaku/          ← repo ini, branch `main`  (project Android, dibuka di Android Studio)
  └── ternakubackend/   ← git worktree, branch `backend` (Node.js, dijalankan dengan `npm run dev`)
  ```
- **Jangan pernah merge** branch `backend` ke `main` atau sebaliknya. Isi keduanya terpisah total.
- Syarat: minimal **15 commit di `main`**. Buat commit kecil per langkah, pesan gaya
  Conventional Commits (`feat:`, `fix:`, `chore:`, `refactor:`, `style:`).
  Commit/push hanya jika user meminta atau menyetujui.

## Backend API (sudah berjalan di laptop user)
Base URL dari emulator Android: `http://10.0.2.2:3000/api/v1/`
(dari HP fisik: IP laptop di jaringan yang sama, mis. `http://192.168.x.x:3000/api/v1/`).
Butuh `android:usesCleartextTraffic="true"` dan permission INTERNET di manifest.

| Method | Path | Body | Sukses |
|---|---|---|---|
| POST | `auth/register` | `{username, email, password}` | 201 `{message, data:{id, username, email, createdAt, updatedAt}}` |
| POST | `auth/login` | `{email, password}` | 200 `{message, token, user:{id, username}}` |
| GET | `hewan` | – | 200 `{success, message, data:[Hewan]}` |
| GET | `hewan/{id}` | – | 200 `{success, message, data:Hewan}` |
| POST | `hewan` | Hewan tanpa id | 201 `{success, message, data:Hewan}` |
| PUT | `hewan/{id}` | field yang diubah | 200 `{success, message, data:Hewan}` |
| DELETE | `hewan/{id}` | – | 200 `{success, message}` |

Semua endpoint `hewan` wajib header `Authorization: Bearer <token>`. Token berlaku 1 hari.
Login memakai **email**, bukan username. Username: min 3 karakter, tanpa spasi. Password: min 8 karakter.

**Model Hewan** (tabel `Hewans`, model Sequelize `Hewan`):
```
id: Int (auto increment)
nama: String (wajib)
jenis: String (wajib)
tanggal_lahir: String? "YYYY-MM-DD" (boleh null)
harga: Int (wajib, > 0)
status: "tersedia" | "terjual" (default "tersedia")
createdAt, updatedAt: String ISO
```
**Model Account** (tabel `Accounts`): id (UUID String), username, email, password (bcrypt).

**Error** — selalu JSON dengan field `message` (tampilkan langsung ke user):
- 400 validasi / JSON rusak (bisa juga ada `errors:[{field, message}]`)
- 401 token tidak ada, atau login gagal
- 403 token tidak valid/kedaluwarsa
- 404 hewan tidak ditemukan
- 409 email/username sudah dipakai (pada backend versi lama: 400)
- 500/503 server/database bermasalah
Aplikasi harus bekerja dengan backend versi asli maupun versi yang sudah diperbaiki,
jadi cukup andalkan HTTP status code + field `message`.

**Penting:** respons 401/403 pada endpoint `hewan` → hapus token, arahkan ke layar Login.
Tidak ada endpoint search: fitur **Search ("S" pada CRUDS) dilakukan di sisi klien**
dengan memfilter list di ViewModel (berdasarkan nama/jenis, plus filter status opsional).

## Rencana aplikasi Android
Package: `com.example.ternakku` (cek `namespace` di `app/build.gradle.kts`; jika berbeda, ikuti yang ada).

Library: Retrofit + Gson converter, OkHttp logging interceptor, Navigation Compose,
lifecycle-viewmodel-compose, DataStore Preferences (simpan token & username),
Coroutines. Kelola versi lewat `gradle/libs.versions.toml`.
DI manual (AppContainer di kelas Application) — tidak perlu Hilt.

Struktur paket:
```
data/
  remote/      ApiService, AuthInterceptor (menambah Bearer token), RetrofitClient
  model/       request/response DTO, Hewan
  local/       TokenManager (DataStore)
  repository/  AuthRepository, HewanRepository  → kembalikan Result/sealed class
ui/
  viewmodel/   AuthViewModel, HewanListViewModel, HewanDetailViewModel, HewanFormViewModel
               (UiState sealed: Loading / Success / Error), ViewModelFactory
  screen/      LoginScreen, RegisterScreen, HewanListScreen, HewanDetailScreen, HewanFormScreen
  component/   komponen yang dipakai ulang
  theme/
navigation/    Routes + NavGraph (start destination: Login jika token kosong, List jika ada)
```

Layar & alur:
1. Login (email, password) → simpan token → List. Link ke Register.
2. Register → sukses → kembali ke Login dengan pesan.
3. List hewan: search bar, filter status, pull-to-refresh/tombol refresh, FAB tambah,
   tombol logout di top bar, tampilan kosong & error dengan tombol coba lagi.
4. Detail hewan: semua field, harga format Rupiah, tombol Edit & Hapus (dialog konfirmasi).
5. Form (satu layar untuk Tambah & Edit): validasi input di klien sebelum kirim
   (nama/jenis wajib, harga angka > 0, tanggal YYYY-MM-DD via DatePicker, status dropdown).
6. Setelah tambah/edit/hapus → kembali dan list ter-refresh (sinkron dengan server).

Setiap layar wajib menangani: loading, error jaringan (server mati / tidak ada koneksi),
error dari server (tampilkan `message`), dan sesi habis (401/403 → Login).

## Catatan kerja
- Jelaskan alasan desain secara singkat; user harus memahami kodenya untuk tanya jawab.
- Jangan ubah file di luar folder `ternaku/` kecuali diminta.
- User wajib melampirkan riwayat prompting AI dalam dokumen Word — ingatkan sesekali
  agar prompt penting dicatat.
