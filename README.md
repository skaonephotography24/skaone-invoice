# SkaOne Invoice

Aplikasi kasir & invoice SkaOne Photography.

- **Web**: HTML/CSS/JS statis di Cloudflare Pages + Pages Functions (sudah selesai, dipertahankan).
- **Android**: native Kotlin + Jetpack Compose, tema glass ala iOS, **berjalan lokal tanpa backend Cloudflare**.
- **Telegram**: PDF invoice dapat dikirim langsung dari app Android ke Telegram Bot API saat Download PDF (butuh internet saat pengiriman).

---

## Struktur

```
.
├── index.html              # Aplikasi kasir (web, existing)
├── login.html              # Halaman login (web, existing)
├── barang.json             # Katalog paket & harga
├── functions/              # Cloudflare Pages Functions (web, existing)
└── android/                # Proyek Android (Kotlin + Compose, fokus aktif)
    ├── gradlew             # Gradle wrapper (JDK 17 dibutuhkan)
    ├── telegram.properties.example
    └── app/src/main/       # Sumber aplikasi + assets/barang.json
```

---

## Android (fokus aktif)

### Konfigurasi Telegram sebelum build

1. Salin contoh config:
   ```bash
   cp android/telegram.properties.example android/telegram.properties
   ```
2. Isi `android/telegram.properties`:
   ```properties
   TELEGRAM_BOT_TOKEN=...
   TELEGRAM_CHAT_ID=...
   TELEGRAM_TOPIC_ID=   # opsional
   ```
3. `android/telegram.properties` di-ignore git. Nilai dibaca saat build dan di-seed ke `EncryptedSharedPreferences` saat first run app, sehingga tidak perlu setting ulang setelah install.

> Catatan keamanan: penyimpanan di perangkat dienkripsi (at-rest). Namun nilai yang diinject ke APK tetap berpotensi diekstrak jika APK dibongkar; gunakan distribusi internal yang terpercaya.

### Build

1. Butuh **JDK 17** dan Android SDK.
2. Pastikan `android/local.properties` menunjuk `sdk.dir` yang benar.
3. Build debug:
   ```bash
   cd android
   ./gradlew assembleDebug
   ```
4. Output: `android/app/build/outputs/apk/debug/app-debug.apk`

### Perilaku app

- Tidak ada login; perangkat dianggap internal dan app langsung membuka layar invoice.
- Katalog barang lokal dari `android/app/src/main/assets/barang.json`.
- PDF dibuat lokal (A4 native).
- Toggle **Auto-kirim setelah PDF** default ON. Jika aktif, app mengirim PDF langsung ke Telegram Bot API.
- Jika offline/token belum dikonfigurasi, PDF tetap tersimpan dan app menampilkan pesan error.

---

## Web (existing, tidak fokus)

Web tetap ada di root repo dan deploy Cloudflare Pages. Konfigurasi/env web mengikuti setup Cloudflare yang sudah ada (`.dev.vars.example`, `functions/`).

---

## Status

- ✅ Web produksi existing: `https://skainvoice.pages.dev`
- ✅ Android: alur lokal tanpa Cloudflare, login dihapus, Telegram direct via Bot API
- ✅ Config Telegram: build-time `telegram.properties` + seed ke `EncryptedSharedPreferences`
- ⚠️ Perlu build ulang APK dan uji perangkat: buka app → invoice → PDF → auto-kirim Telegram