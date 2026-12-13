# ID3 Decision Tree — Car Evaluation (Java)

Implementasi algoritma **ID3 (Iterative Dichotomiser 3)** menggunakan struktur pohon non-biner (*multi-child tree*) dalam bahasa Java untuk klasifikasi dataset **Car Evaluation** (Oracle Academy AIML 4-4).

## Struktur Proyek

```text
ID3CarEvaluation/
├── data/
│   └── car_evaluation.csv
├── src/
│   ├── NodeType.java
│   ├── Node.java
│   ├── Tree.java
│   └── ID3.java
├── .gitignore
└── README.md
```

## Prasyarat

* **Java Development Kit (JDK) 11** atau lebih baru (disarankan JDK 17 / 21 / 25).
* Dataset `car_evaluation.csv` di dalam folder `data/` (1.728 baris, 6 atribut kategorikal + 1 kolom target di posisi terakhir).

Cek versi Java aktif:

```bash
java -version
```

## Cara Menjalankan

### 1. Melalui Terminal (Linux / macOS / Windows)

```bash
# Kompilasi seluruh file sumber ke folder out/
javac -d out src/*.java

# Jalankan program utama
java -cp out ID3
```

### 2. Melalui IDE (IntelliJ IDEA / VS Code / Eclipse)

1. Buka folder root `ID3CarEvaluation`.
2. Pastikan folder `data/car_evaluation.csv` tersedia sejajar dengan `src/`.
3. Buka `src/ID3.java` dan jalankan method `main`.

## Cara Kerja Singkat

1. **`loadCSV`**: Membaca file CSV ke dalam `List<ArrayList<String>>` dan otomatis menyisipkan *header* (`buying,maint,doors,persons,lug_boot,safety,decision`) jika belum tersedia.
2. **`calculateEntropy` & `calculateGain**`: Menghitung *Entropy* dan *Information Gain* ($\log_2$) untuk memilih atribut pemecah terbaik pada setiap level rekursi.
3. **`Node` & `Tree**`: Menyimpan hierarki pohon keputusan dengan klasifikasi `ROOTNODE`, `BRANCH`, dan `LEAFNODE`, lalu mencetak visualisasi pohon ke konsol.



