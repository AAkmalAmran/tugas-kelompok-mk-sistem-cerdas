# Sistem Multi-Agen: Antrean & Triase Klinik (JaCaMo)

Implementasi **Multi-Agent System (MAS)** menggunakan framework **JaCaMo** (Jason, CArtAgO, Moise) untuk mensimulasikan sistem antrean klinik dengan mekanisme prioritas dinamis bagi pasien darurat.

## Komponen Arsitektur
- **Jason (`src/agt/`)**:
  - `raafi.asl` — Agen Resepsionis yang mendaftarkan pasien (`normal` dan `emergency`) serta mengirim peringatan darurat ke dokter.
  - `akmal.asl` — Agen Dokter yang memanggil dan memeriksa pasien berdasarkan prioritas (*emergency* didahulukan) hingga seluruh sesi selesai.
- **CArtAgO (`src/env/clinic/`)**:
  - `QueueDisplayArtifact.java` — Artefak papan antrean klinik yang mengelola daftar antrean darurat/reguler dan memperbarui *observable properties* secara *real-time*.
- **Moise (`src/org/`)**:
  - `org.xml` — Spesifikasi organisasi `clinic_group` dengan peran `receptionist` (`raafi`) dan `doctor` (`akmal`).
- **Konfigurasi Utama (`my1st_app.jcm`)**:
  - Menghubungkan agen, *workspace* `clinic_ws`, artefak `queue_board`, dan organisasi `clinic_org`.

---

## Prasyarat
- **Java Development Kit (JDK) 21** atau lebih baru (sesuai konfigurasi *Gradle Toolchain* proyek).
- Koneksi internet pada eksekusi pertama (untuk mengunduh distribusi Gradle dan dependensi JaCaMo).

Cek versi Java aktif di terminal:
```bash
java -version

```

---

## Cara Menjalankan

### 1. Clone & Masuk ke Direktori Proyek

```bash
git clone https://github.com/AAkmalAmran/tugas-kelompok-mk-sistem-cerdas.git
cd sistem-multiagen/jacamo

```

*(Catatan: jika struktur proyek masih berada di dalam subfolder `my1st-app`, jalankan `cd my1st-app` terlebih dahulu).*

### 2. Opsi A — Windows (PowerShell / CMD)

Jika `java -version` di sistem Anda mengarah ke versi lain (misalnya JDK 8), arahkan sementara `JAVA_HOME` ke JDK 21+:

```powershell
$env:JAVA_HOME = "C:\Program Files\Java\jdk-21"
$env:PATH = "$env:JAVA_HOME\bin;$env:PATH"

```

Jalankan aplikasi menggunakan Gradle Wrapper:

```powershell
.\gradlew.bat -q --console=plain

```

### 3. Opsi B — Linux / macOS (Bash / Zsh)

Jika menggunakan **SDKMAN!** dan default Java masih versi lain, aktifkan JDK 21 terlebih dahulu:

```bash
sdk use java 21.0.5-tem

```

Beri izin eksekusi pada `gradlew` (jika belum aktif setelah *clone*), lalu jalankan aplikasi:

```bash
chmod +x gradlew
./gradlew -q --console=plain

```

*(Jika muncul error `/bin/sh^M: bad interpreter` akibat format baris Windows, jalankan `sed -i 's/\r$//' gradlew` sekali sebelum menjalankan `./gradlew`).*

---

## Web Inspector (Saat Aplikasi Berjalan)

Buka alamat berikut di browser untuk memantau kondisi sistem secara langsung:

| Komponen | URL | Fungsi |
| --- | --- | --- |
| **Moise (Organisation)** | `http://127.0.0.1:3271` | Memantau grup `klinik_sehat` serta peran `receptionist` dan `doctor` |
| **Jason (Mind Inspector)** | `http://127.0.0.1:3272` | Memantau *belief*, *goal*, dan pesan antar-agen (`raafi` & `akmal`) |
| **CArtAgO (Environment)** | `http://127.0.0.1:3273` | Memantau *workspace* `clinic_ws` dan status artefak `queue_board` |

Tekan **`Ctrl + C`** di terminal untuk menghentikan server JaCaMo setelah selesai dijalankan.

