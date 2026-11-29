# Calon Arang: Bayang-Bayang Girah

Game RPG naratif **turn-based** bergaya **pixel art 2.5D** yang dibuat untuk proyek mata kuliah **Pemrograman Berorientasi Objek (PBO)**. Cerita diadaptasi secara bebas dari *Cerita Calon Arang* karya Pramoedya Ananta Toer dengan latar Kerajaan Daha (Jawa Timur kuno abad ke-11 bernuansa Majapahit–Bali).

| Hutan Beringin (Malam) | Alun-Alun Desa Girah (Senja) | Pemakaman Candi Durga (Malam) |
|---|---|---|
| ![](prototype-2.5d/screenshots/hutan-malam.png) | ![](prototype-2.5d/screenshots/girah-battle.png) | ![](prototype-2.5d/screenshots/pemakaman-malam.png) |

---

## Fitur Utama

- **Cerita 5 Babak, 3 Ending, dan Epilog:** pilihan dialog memengaruhi kepercayaan Ratna Manggali, warga Desa Girah, warga Desa Tapak Wangi, serta penentuan ending (*Pengadilan Kerajaan*, *Jalan Pemulihan*, atau *Akhir Tragis*).
- **Pertarungan Turn-Based 4 vs Lawan:** empat Pengelana (*Pendekar*, *Juru Mantra*, *Peramu*, *Pengintai*) menghadapi pasukan Girah (*Leak*, *Pengikut*, *Pemimpin Pengikut*, *Calon Arang* dengan perubahan wujud ritual, dan *Sumber Ritual* berbatas ronde di Babak 5).
- **Sistem Pusaka:** `Tirta Suci` (pemulihan nyawa) dan `Kembang Kantil` (pemulihan energi batin) yang dibawa lintas pertarungan di `TasPusaka`.
- **AI Musuh Asinkron:** berjalan pada thread terpisah (`PengendaliMusuh`) dan menunggu animasi serta narasi selesai sebelum bertindak.
- **Visual Pixel Art 2.5D:** lapisan *parallax*, pencahayaan dinamis dengan *normal map*, bayangan jatuh, *bloom*, *depth-of-field blur*, *color grading*, dan sistem partikel.
- **Audio Lengkap (48 file):** musik latar gamelan/ambient (BGM), suara suasana (*ambience*) per lokasi, jingle menang/kalah, efek suara serangan, jurus, pusaka, UI, dan adegan cerita.
- **Simpan & Lanjut Progres:** progres cerita, status kepercayaan, dan isi `TasPusaka` disimpan otomatis ke `assets/save/progres.json` (`PenyimpanProgres`) dan dapat dilanjutkan lewat tombol **Lanjut** di layar judul.
- **Ekspor Babad Pertarungan:** catatan jalannya pertarungan otomatis diekspor ke `assets/babad/babad_<tanggal>_<jam>.txt`.

---

## Penerapan Konsep PBO

| Konsep PBO | Implementasi di Proyek |
|---|---|
| **Abstract Class & Inheritance** | `KarakterMitos` → `Pengelana` (`Senopati`, `Wiku`, `Balian`, `TelikSandi`) dan `MakhlukGirah` (`Leak`, `Pengikut`, `PemimpinPengikut`, `CalonArang`, `SumberRitual`); `Pusaka` → `TirtaSuci`, `KembangKantil`. |
| **Polymorphism** | Satu daftar `KarakterMitos` di `BattleManager` memanggil `serang()` dan `gunakanJurus()` sesuai perilaku tiap kelas turunan. |
| **Interface & Design Pattern** | `BattleListener` (Observer/Event untuk menyambungkan back end ke tampilan) dan `StrategiMusuh` / `StrategiDasar` (Strategy untuk AI musuh). |
| **Custom Exception** | `EnergiBatinHabisException`, `NaskahTidakValidException`, `PertarunganTidakValidException`. |
| **Enum** | `Faksi`, `JarakAksi`, `JenisSasaran`, `JenisAksi`, `StatusBattle`, `NilaiCerita`, `PenandaCerita`, `Ending`. |
| **Multithreading** | `PengendaliMusuh` menjalankan perhitungan AI di thread terpisah lalu mengirim aksi ke render thread melalui `Gdx.app::postRunnable`. |
| **File I/O & Data-Driven** | `BabadExporter` (ekspor log `.txt`), `PenyimpanProgres` (simpan/muat progres `.json`), `PembacaNaskah` & `PembacaPertarungan` (membaca alur cerita dan pertarungan dari JSON di `assets/`). |
| **Unit & Integration Testing** | 25 kelas test JUnit 5 (`core/src/test/java`) termasuk simulasi penuh alur Babak 1–5 dan validasi seluruh aset cerita. |

---

## Cara Menjalankan

### Prasyarat
- **Java 17** atau lebih baru (JDK 17+).
- Koneksi internet saat pertama kali menjalankan Gradle untuk mengunduh dependensi LibGDX (`1.14.2`) dan JUnit (`5.13.4`).

### Menjalankan Game
Jalankan dari folder root repositori:

**Windows (PowerShell):**
```powershell
.\gradlew.bat :lwjgl3:run
```

**Windows (Command Prompt):**
```cmd
gradlew.bat :lwjgl3:run
```

**Linux / macOS:**
```bash
./gradlew :lwjgl3:run
```

### Build & Menjalankan Seluruh Test
```powershell
.\gradlew.bat build
```

### Argumen Uji Opsional
```powershell
.\gradlew.bat :lwjgl3:run --args="--pertarungan babak4_desa"
.\gradlew.bat :lwjgl3:run --args="--arena pemakaman --demo --cepat"
```

---

## Kontrol Permainan

| Konteks | Tombol | Fungsi |
|---|---|---|
| **Menu & Pilihan** | `Panah Atas/Bawah/Kiri/Kanan` | Pindah pilihan / sasaran |
| **Konfirmasi** | `Enter` atau `Z` | Pilih aksi / lanjut dialog / percepat narasi |
| **Batal / Kembali** | `ESC`, `Backspace`, atau `X` | Kembali dari pilih sasaran / daftar Pusaka / Pengaturan |
| **Audio** | `M` | Matikan / nyalakan seluruh suara (juga tersedia di Pengaturan) |
| **Bantuan & Tampilan** | `F12` · `H` · `P` | Tampilkan daftar tombol · sembunyikan HUD · simpan screenshot |
| **Efek 2.5D** | `F1` – `F6` | Nyalakan/matikan normal map, blur, bloom, kamera, grading, bayangan |
| **Keluar** | `ESC` | Keluar dari game (saat tidak sedang di submenu) |

---

## Struktur Proyek

```text
pixel-game-PBO/
├── assets/                     Aset final game (working directory lwjgl3:run)
│   ├── arena/                  Latar 2.5D (balai_daha, tapak_wangi, girah, girah_battle, hutan, pemakaman)
│   ├── audio/                  48 file audio (bgm/, ambience/, sfx/)
│   ├── cerita/                 19 file naskah JSON (Babak 1–5, 3 ending, epilog)
│   ├── pertarungan/            6 file rencana pertarungan JSON
│   ├── potret/                 25 potret dialog (128x192 PNG)
│   ├── sprites/  fx/  ui/  fonts/  shaders/
├── core/
│   ├── src/main/java/id/girah/
│   │   ├── ai/  alur/  battle/  cerita/  io/  karakter/  pusaka/   Logika back end (PBO)
│   │   └── proto/              Tampilan 2.5D, HUD, StoryLayer, TitleLayer, AudioManager
│   └── src/test/java/id/girah/ 25 kelas unit & integration test (JUnit 5)
├── lwjgl3/                     Launcher desktop LibGDX (LWJGL3)
├── docs/                       Dokumen desain, format naskah, panduan integrasi, daftar audio
├── prototype-2.5d/             Alat bantu Python pemrosesan aset & screenshot
├── CREDITS.md                  Daftar sumber dan lisensi aset
└── README.md                   Dokumentasi proyek ini
```

---

## Anggota Kelompok

| Nama | NIM | Peran |
|---|---|---|
| *Rolland William Yohanes George* | *L0125113* | Back End / Logika PBO (`Rowill26`) |
| *Syifa Kaila Putri* | *L0125068* | Front End / Aset Visual & Back End (`seasaltlatte`) |
| *Khalisah Nur Ihsaniyah* | *L0125048* | Alur Cerita & Audio |

---

## Kredit & Lisensi

Daftar lengkap sumber cerita, font, audio, dan alat bantu yang digunakan tercatat di [CREDITS.md](CREDITS.md).
