# SEBLAK Kasir Pro — proyek baru

Versi dasar Android tanpa Jetpack Compose dan tanpa dependensi AndroidX.

Fitur: dashboard, kasir keranjang, level pedas 0–5, pembayaran tunai dan kembalian, ringkasan penjualan tersimpan lokal, tema merah-putih.

## Upload
Ekstrak ZIP, lalu unggah **isi folder** ke root repository GitHub. Jangan unggah folder pembungkusnya.
Di root repository harus terlihat `settings.gradle.kts`, `build.gradle.kts`, `gradle.properties`, folder `app`, dan folder `.github`.
Buka Actions dan jalankan workflow `Build SEBLAK Kasir Pro APK`.

Catatan: versi awal ini memakai menu bawaan; pengeditan menu, stok bahan rinci, printer struk, dan laporan per tanggal belum tersedia.
