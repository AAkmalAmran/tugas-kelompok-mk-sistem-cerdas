# Yes/No Guessing Game

Aplikasi permainan tebak-tebakan (Yes/No Guessing Game) berbasis Java dengan tampilan GUI Swing (`GameGUI`) maupun CLI (`Game`).

## Prasyarat

- **Git**
- **Java Development Kit (JDK)** (pastikan `javac` dan `java` tersedia di terminal)

Cek instalasi Java:
```bash
java -version
javac -version
```

## Cara Menjalankan

1. **Clone repository**
   ```bash
   git clone https://github.com/AAkmalAmran/tugas-kelompok-mk-sistem-cerdas.git
   cd tugas-kelompok-mk-sistem-cerdas/YesNoGameSolution
   ```

2. **Compile source code**
   Buat folder `bin` (jika belum ada) lalu compile semua file `.java` di `src/`:
   ```bash
   mkdir -p bin
   javac -d bin src/*.java
   ```
   *(Di Windows PowerShell/CMD, `mkdir bin` bisa digunakan jika `mkdir -p` tidak tersedia).*

3. **Jalankan aplikasi**
   - **Mode GUI (Rekomendasi):**
     ```bash
     java -cp bin GameGUI
     ```
   - **Mode CLI / Terminal:**
     ```bash
     java -cp bin Game
     ```

## Catatan

- `Animal.ser` adalah *knowledge base* bawaan yang bisa langsung dimuat dari menu **Load Animal (`Animal.ser`)**.
- `game.ser` akan dibuat otomatis saat kamu menyimpan progres permainan (**Save**).
