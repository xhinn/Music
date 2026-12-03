# Aturan ProGuard/R8 untuk Musikt — dibuat saat mengaktifkan R8 (2026-12-03).
# Prinsip: keep hanya yang benar-benar butuh nama asli saat jalan.
# Media3 membawa aturan consumer-nya sendiri, jadi JANGAN keep seluruh
# androidx.media3.** — itu membatalkan sebagian pemangkasan R8.
#
# Pemeriksaan kode: tidak ada Serializable/Parcelable/Gson/Moshi/serialisasi,
# tidak ada refleksi (Class.forName / ::class dipakai hanya untuk Intent dan
# ComponentName ke kelas di bawah), rememberSaveable hanya menyimpan
# Int/String/Boolean. Jadi tidak ada keep untuk model data (Song dsb.).

# Titik masuk aplikasi — sudah dijaga otomatis karena terdaftar di
# AndroidManifest, ditulis eksplisit supaya jelas dan aman:
-keep class com.example.musikt.MainActivity { *; }
-keep class com.example.musikt.player.MusicService { *; }
