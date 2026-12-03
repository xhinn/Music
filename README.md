# Musikt (Android, Kotlin + Jetpack Compose)

Pemutar musik **offline** untuk file di HP, dengan tampilan bergaya iPhone (kaca transparan, tab bar melayang).
Tidak ada internet, akun, atau streaming.

## Cara menjalankan
1. Buka folder `Musikt` di **Android Studio** (Koala/2024.1 atau lebih baru). Tunggu Gradle sync selesai.
2. Sambungkan HP (USB debugging) atau pakai emulator, lalu tekan **Run**.
3. Izinkan akses musik saat diminta. Lagu di HP akan terbaca otomatis.

Catatan: berkas `gradle-wrapper.jar`, `gradlew`, dan keystore debug sudah disertakan, jadi `./gradlew assembleDebug` bisa langsung jalan (Gradle 8.9 diunduh otomatis oleh wrapper).

## Isi
- **Beranda**: ringkasan perpustakaan, "Lanjutkan", "Baru Ditambahkan", "Paling Sering Diputar".
- **Sedang Diputar**: sampul, seek, acak, ulangi, favorit, equalizer, timer tidur, antrean.
- **Cari**: pencarian lagu, album, artis, folder di perangkat.
- **Pustaka**: tab Lagu / Album / Artis / Folder, indeks huruf A–Z, tombol pindai ulang.
- Notifikasi dan kontrol di layar kunci (Media3 `MediaSessionService`).

## Struktur
- `MusicViewModel.kt`: state pemutar, antrean, favorit, timer tidur, equalizer.
- `data/`: pembacaan MediaStore, sampul album, penyimpanan lokal.
- `player/`: ExoPlayer bersama + `MusicService`.
- `ui/`: layar Compose dan komponen.

## Keterbatasan yang perlu diketahui
- Chip dan kolom cari memakai efek "kaca" transparan tanpa blur latar sungguhan. Mini player dan tab bar sengaja dibuat padat supaya teks tidak tembus.
- Font memakai font sistem Android. Untuk tampilan lebih mirip iPhone, tambahkan font seperti Inter.
- Lirik belum ada. Equalizer memakai efek audio bawaan Android, jadi preset berbeda tiap perangkat.
- Proyek ini ditulis tanpa dikompilasi di lingkungan pembuatnya. Kalau ada error saat build, kirim pesan error-nya agar bisa diperbaiki.

## Perubahan tampilan terbaru
- Mini player dan tab bar kini padat (tidak tembus) dengan gradien pudar di belakangnya, jadi daftar tidak lagi bertumpuk dengan judul lagu.
- Judul file unduhan dirapikan otomatis (tag situs seperti `YTSave.to_`, garis bawah, dan sufiks `_128k` dibuang).
- Sampul pengganti punya ikon nada dan warna berbeda per lagu. Warna latar aplikasi mengikuti lagu yang sedang diputar.
- Beranda: sapaan sesuai waktu, kartu "Lanjutkan" baru, tombol Putar Acak / Putar Semua, daftar bernomor.
- Baris lagu: lagu aktif ditandai dengan batang equalizer animasi. Jika artis tidak ada, ditampilkan ukuran file, bukan "Artis tidak dikenal".
- Indeks A–Z di Pustaka tidak lagi tertutup bar bawah.
- Layar Sedang Diputar: sampul membesar/mengecil saat putar/jeda, penanda urutan antrean, dan tombol Equalizer, Timer tidur, Antrean berlabel.
- Ikon aplikasi: ikon adaptif (vektor) bergambar batang equalizer, termasuk versi monokrom untuk ikon bertema Android 13+. Versi 512 px untuk Play Store ada di folder `store/`.
