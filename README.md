# SkaOne Invoice

Aplikasi kasir & invoice SkaOne Photography.

- **Web**: HTML/CSS/JS statis di Cloudflare Pages + Pages Functions (login & Telegram)
- **Android**: native Kotlin + Jetpack Compose, tema glass ala iOS
- **Telegram**: PDF invoice otomatis terkirim saat Download PDF (bisa dimatikan lewat toggle)

> Catatan: rencana & log pengembangan disimpan dalam dokumentasi lokal (tidak di repo).
> File tersebut wajib diupdate setiap ada perubahan rencana maupun implementasi.

---

## Struktur

```
.
├── index.html              # Aplikasi kasir (web)
├── login.html              # Halaman login (web)
├── barang.json             # Katalog paket & harga
├── functions/              # Cloudflare Pages Functions
│   ├── _lib/auth.js        # Helper auth bersama (bukan route)
│   ├── _middleware.js      # Proteksi halaman kasir
│   └── api/                # login, logout, session, telegram
└── android/                # Proyek Android (Kotlin + Compose)
    ├── gradlew             # Gradle wrapper (JDK 17 dibutuhkan)
    └── app/src/main/       # Sumber aplikasi + assets/barang.json
```

---

## 1. Backend (Cloudflare Pages)

Salin contoh env dan isi nilainya:

```bash
cp .dev.vars.example .dev.vars
```

Variabel yang diperlukan:

| Variabel | Keterangan |
|---|---|
| `ADMIN_USER` | Username admin |
| `ADMIN_PASSWORD_HASH` | `salt:hash` PBKDF2-SHA256 (cara buat ada di `.dev.vars.example`) |
| `SESSION_SECRET` | Kunci HMAC sesi (`openssl rand -hex 32`) |
| `TELEGRAM_BOT_TOKEN` | Token bot dari `@BotFather` |
| `TELEGRAM_CHAT_ID` | Chat/group/channel tujuan |
| `TELEGRAM_TOPIC_ID` | Opsional, untuk forum topic |

Untuk produksi, set di **Cloudflare Pages → Settings → Environment Variables and Secrets**.

Endpoint:

| Endpoint | Fungsi |
|---|---|
| `POST /api/login` | Login. Mengembalikan cookie (web) **dan** `token` (app) |
| `GET /api/session` | Cek sesi via cookie **atau** `Authorization: Bearer <token>` |
| `POST /api/logout` | Hapus cookie |
| `POST /api/telegram` | Kirim PDF + metadata ke Telegram (multipart) |

---

## 2. Web

Deploy folder ini ke Cloudflare Pages. Halaman kasir dilindungi middleware; yang belum login diarahkan ke `/login.html`.

Fitur: form invoice, katalog + input manual, DP, preview, download PDF, toggle auto-kirim ke Telegram (tersimpan di `localStorage`).

---

## 3. Android

1. Buka folder **`android/`** di Android Studio (Butuh **JDK 17** & Android SDK).
   - Bisa juga: `cd android && ./gradlew assembleDebug`
2. `api_base_url` di `android/app/src/main/res/values/strings.xml` sudah diisi ke URL produksi. Ganti hanya jika memakai domain lain:
   ```xml
   <string name="api_base_url" translatable="false">https://domain-anda.pages.dev/</string>
   ```
3. Gradle sync → jalankan di emulator/perangkat.
4. Build internal: **Build → Generate Signed Bundle/APK** atau `./gradlew assembleDebug` untuk sideload.

Ikon aplikasi berasal dari `icon.png` di root: kamera sebagai foreground adaptive icon di atas latar hitam, artwork lengkap untuk ikon legacy.

---

## 4. Alur Telegram

1. Buat bot via `@BotFather`, catat tokennya.
2. Dapatkan `chat_id` (undang bot ke grup bila perlu).
3. Set secret di Cloudflare.
4. Di web/app: buat invoice → **Download PDF** → PDF otomatis terkirim bila toggle **Auto-kirim** aktif (default ON). Tidak ada tombol kirim manual; jika toggle dimatikan, PDF tidak dikirim.

Caption disusun di server agar format web dan app identik.

---

## 5. Status pengerjaan

- ✅ **Backend**: login/session + endpoint `/api/telegram` (sudah diuji lokal)
- ✅ **Web**: reorder preview, dark mode, auto-send PDF ke Telegram, nama file PDF = nomor invoice
- ✅ **Android**: seluruh source Kotlin, design system glass, ikon dari `icon.png`, nama **SkaOne Invoice**
- ✅ **Deploy**: web produksi aktif di `https://skainvoice.pages.dev` dengan secret ter-set
- ✅ **Build APK debug berhasil** via `./gradlew assembleDebug` (wrapper Gradle 8.9, 2026-11-30): `android/app/build/outputs/apk/debug/app-debug.apk` (~18 MB)
- ⚠️ **2026-12-01**: uji di LDPlayer 14 menemukan crash setelah splash → sudah diperbaiki (`HazeStyle.backgroundColor` wajib diisi di API ≥ 32, splash tanpa network call, `TokenManager` hardened). **APK harus di-build ulang** sebelum diuji lagi.
- ⚠️ **Yang tersisa**: uji ulang di perangkat (install + alur login → invoice → PDF → auto-kirim Telegram) — dilakukan pengguna

Server lokal untuk web: `npx wrangler pages dev . --port 8788 --compatibility-date=2026-11-18`
