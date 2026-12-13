# ID3 Decision Tree — Car Evaluation (Java)

Implementasi algoritma **ID3 (Iterative Dichotomiser 3)** berbasis struktur pohon non-biner (*multi-child tree*) di Java untuk klasifikasi dataset **Car Evaluation** (Oracle Academy AIML 4-4). Dilengkapi modul evaluasi kuantitatif (*Train-Test Split*, *5-Fold Cross-Validation*, *Confusion Matrix*, *Classification Report*) serta ekspor aturan dan diagram pohon keputusan.

## Struktur Proyek

```text
ID3CarEvaluation/
├── data/
│   └── car_evaluation.csv
├── output/                  # Dihasilkan otomatis saat program dijalankan
│   ├── rules.txt            # Daftar lengkap aturan IF-THEN (296 aturan)
│   ├── tree.dot             # Representasi grafis Graphviz
│   └── tree.mmd             # Representasi diagram Mermaid
├── src/
│   ├── NodeType.java        # Enum tipe simpul (ROOTNODE, BRANCH, LEAFNODE)
│   ├── Node.java            # Struktur node non-biner + local majority fallback
│   ├── Tree.java            # Manajemen pohon, rule extraction, & ekspor diagram
│   ├── Evaluator.java       # Train-Test Split, K-Fold CV, Confusion Matrix & metrik
│   └── ID3.java             # Algoritma utama ID3 (Entropy, Information Gain, Predict)
├── .gitignore
└── README.md

## Prasyarat

* **Java Development Kit (JDK) 11** atau lebih baru (disarankan JDK 17 / 21 / 25).
* Dataset `car_evaluation.csv` di dalam folder `data/` (1.728 baris, 6 atribut kategorikal + 1 kolom target di posisi terakhir).
* (Opsional) Graphviz (dot) untuk merender output/tree.dot menjadi gambar SVG/PNG.

Cek versi Java aktif:

```bash
java -version
```

## Cara Menjalankan

### 1. Melalui Terminal (Linux / macOS / Windows)

```bash
# 1. Kompilasi seluruh file sumber ke folder out/
javac -d out src/*.java

# 2. Jalankan program utama
java -cp out ID3

# 3. (Opsional) Render diagram pohon ke SVG/PNG
dot -Tsvg output/tree.dot -o output/tree.svg
dot -Tpng output/tree.dot -o output/tree.png
```

### 2. Melalui IDE (IntelliJ IDEA / VS Code / Eclipse)

1. Buka folder root `ID3CarEvaluation`.
2. Pastikan folder `data/car_evaluation.csv` tersedia sejajar dengan `src/`.
3. Buka `src/ID3.java` dan jalankan method `main`.

## Cara Kerja Singkat

1. **`loadCSV`**: Membaca file CSV ke dalam `List<ArrayList<String>>` dan otomatis menyisipkan *header* (`buying,maint,doors,persons,lug_boot,safety,decision`) jika belum tersedia.
2. **`calculateEntropy` & `calculateGain**`: Menghitung *Entropy* dan *Information Gain* ($\log_2$) untuk memilih atribut pemecah terbaik pada setiap level rekursi.
3. **`Node` & `Tree**`: Menyimpan hierarki pohon keputusan dengan klasifikasi `ROOTNODE`, `BRANCH`, dan `LEAFNODE`, lalu mencetak visualisasi pohon ke konsol.

## Output ID3

```mermaid
flowchart TD
    n0["safety"]
    n1(["unacc"])
    n0 -->|"low"| n1
    n2["persons"]
    n3(["unacc"])
    n2 -->|"2"| n3
    n4["buying"]
    n5["maint"]
    n6(["unacc"])
    n5 -->|"vhigh"| n6
    n7(["unacc"])
    n5 -->|"high"| n7
    n8["lug_boot"]
    n9(["unacc"])
    n8 -->|"small"| n9
    n10["doors"]
    n11(["unacc"])
    n10 -->|"2"| n11
    n12(["unacc"])
    n10 -->|"3"| n12
    n13(["acc"])
    n10 -->|"4"| n13
    n14(["acc"])
    n10 -->|"5more"| n14
    n8 -->|"med"| n10
    n15(["acc"])
    n8 -->|"big"| n15
    n5 -->|"med"| n8
    n16["lug_boot"]
    n17(["unacc"])
    n16 -->|"small"| n17
    n18["doors"]
    n19(["unacc"])
    n18 -->|"2"| n19
    n20(["unacc"])
    n18 -->|"3"| n20
    n21(["acc"])
    n18 -->|"4"| n21
    n22(["acc"])
    n18 -->|"5more"| n22
    n16 -->|"med"| n18
    n23(["acc"])
    n16 -->|"big"| n23
    n5 -->|"low"| n16
    n4 -->|"vhigh"| n5
    n24["lug_boot"]
    n25(["unacc"])
    n24 -->|"small"| n25
    n26["doors"]
    n27(["unacc"])
    n26 -->|"2"| n27
    n28(["unacc"])
    n26 -->|"3"| n28
    n29["maint"]
    n30(["unacc"])
    n29 -->|"vhigh"| n30
    n31(["acc"])
    n29 -->|"high"| n31
    n32(["acc"])
    n29 -->|"med"| n32
    n33(["acc"])
    n29 -->|"low"| n33
    n26 -->|"4"| n29
    n34["maint"]
    n35(["unacc"])
    n34 -->|"vhigh"| n35
    n36(["acc"])
    n34 -->|"high"| n36
    n37(["acc"])
    n34 -->|"med"| n37
    n38(["acc"])
    n34 -->|"low"| n38
    n26 -->|"5more"| n34
    n24 -->|"med"| n26
    n39["maint"]
    n40(["unacc"])
    n39 -->|"vhigh"| n40
    n41(["acc"])
    n39 -->|"high"| n41
    n42(["acc"])
    n39 -->|"med"| n42
    n43(["acc"])
    n39 -->|"low"| n43
    n24 -->|"big"| n39
    n4 -->|"high"| n24
    n44["maint"]
    n45["lug_boot"]
    n46(["unacc"])
    n45 -->|"small"| n46
    n47["doors"]
    n48(["unacc"])
    n47 -->|"2"| n48
    n49(["unacc"])
    n47 -->|"3"| n49
    n50(["acc"])
    n47 -->|"4"| n50
    n51(["acc"])
    n47 -->|"5more"| n51
    n45 -->|"med"| n47
    n52(["acc"])
    n45 -->|"big"| n52
    n44 -->|"vhigh"| n45
    n53["lug_boot"]
    n54(["unacc"])
    n53 -->|"small"| n54
    n55["doors"]
    n56(["unacc"])
    n55 -->|"2"| n56
    n57(["unacc"])
    n55 -->|"3"| n57
    n58(["acc"])
    n55 -->|"4"| n58
    n59(["acc"])
    n55 -->|"5more"| n59
    n53 -->|"med"| n55
    n60(["acc"])
    n53 -->|"big"| n60
    n44 -->|"high"| n53
    n61(["acc"])
    n44 -->|"med"| n61
    n62["lug_boot"]
    n63(["acc"])
    n62 -->|"small"| n63
    n64["doors"]
    n65(["acc"])
    n64 -->|"2"| n65
    n66(["acc"])
    n64 -->|"3"| n66
    n67(["good"])
    n64 -->|"4"| n67
    n68(["good"])
    n64 -->|"5more"| n68
    n62 -->|"med"| n64
    n69(["good"])
    n62 -->|"big"| n69
    n44 -->|"low"| n62
    n4 -->|"med"| n44
    n70["maint"]
    n71["lug_boot"]
    n72(["unacc"])
    n71 -->|"small"| n72
    n73["doors"]
    n74(["unacc"])
    n73 -->|"2"| n74
    n75(["unacc"])
    n73 -->|"3"| n75
    n76(["acc"])
    n73 -->|"4"| n76
    n77(["acc"])
    n73 -->|"5more"| n77
    n71 -->|"med"| n73
    n78(["acc"])
    n71 -->|"big"| n78
    n70 -->|"vhigh"| n71
    n79(["acc"])
    n70 -->|"high"| n79
    n80["lug_boot"]
    n81(["acc"])
    n80 -->|"small"| n81
    n82["doors"]
    n83(["acc"])
    n82 -->|"2"| n83
    n84(["acc"])
    n82 -->|"3"| n84
    n85(["good"])
    n82 -->|"4"| n85
    n86(["good"])
    n82 -->|"5more"| n86
    n80 -->|"med"| n82
    n87(["good"])
    n80 -->|"big"| n87
    n70 -->|"med"| n80
    n88["lug_boot"]
    n89(["acc"])
    n88 -->|"small"| n89
    n90["doors"]
    n91(["acc"])
    n90 -->|"2"| n91
    n92(["acc"])
    n90 -->|"3"| n92
    n93(["good"])
    n90 -->|"4"| n93
    n94(["good"])
    n90 -->|"5more"| n94
    n88 -->|"med"| n90
    n95(["good"])
    n88 -->|"big"| n95
    n70 -->|"low"| n88
    n4 -->|"low"| n70
    n2 -->|"4"| n4
    n96["buying"]
    n97["maint"]
    n98(["unacc"])
    n97 -->|"vhigh"| n98
    n99(["unacc"])
    n97 -->|"high"| n99
    n100["lug_boot"]
    n101(["unacc"])
    n100 -->|"small"| n101
    n102["doors"]
    n103(["unacc"])
    n102 -->|"2"| n103
    n104(["acc"])
    n102 -->|"3"| n104
    n105(["acc"])
    n102 -->|"4"| n105
    n106(["acc"])
    n102 -->|"5more"| n106
    n100 -->|"med"| n102
    n107(["acc"])
    n100 -->|"big"| n107
    n97 -->|"med"| n100
    n108["lug_boot"]
    n109(["unacc"])
    n108 -->|"small"| n109
    n110["doors"]
    n111(["unacc"])
    n110 -->|"2"| n111
    n112(["acc"])
    n110 -->|"3"| n112
    n113(["acc"])
    n110 -->|"4"| n113
    n114(["acc"])
    n110 -->|"5more"| n114
    n108 -->|"med"| n110
    n115(["acc"])
    n108 -->|"big"| n115
    n97 -->|"low"| n108
    n96 -->|"vhigh"| n97
    n116["lug_boot"]
    n117(["unacc"])
    n116 -->|"small"| n117
    n118["maint"]
    n119(["unacc"])
    n118 -->|"vhigh"| n119
    n120["doors"]
    n121(["unacc"])
    n120 -->|"2"| n121
    n122(["acc"])
    n120 -->|"3"| n122
    n123(["acc"])
    n120 -->|"4"| n123
    n124(["acc"])
    n120 -->|"5more"| n124
    n118 -->|"high"| n120
    n125["doors"]
    n126(["unacc"])
    n125 -->|"2"| n126
    n127(["acc"])
    n125 -->|"3"| n127
    n128(["acc"])
    n125 -->|"4"| n128
    n129(["acc"])
    n125 -->|"5more"| n129
    n118 -->|"med"| n125
    n130["doors"]
    n131(["unacc"])
    n130 -->|"2"| n131
    n132(["acc"])
    n130 -->|"3"| n132
    n133(["acc"])
    n130 -->|"4"| n133
    n134(["acc"])
    n130 -->|"5more"| n134
    n118 -->|"low"| n130
    n116 -->|"med"| n118
    n135["maint"]
    n136(["unacc"])
    n135 -->|"vhigh"| n136
    n137(["acc"])
    n135 -->|"high"| n137
    n138(["acc"])
    n135 -->|"med"| n138
    n139(["acc"])
    n135 -->|"low"| n139
    n116 -->|"big"| n135
    n96 -->|"high"| n116
    n140["maint"]
    n141["lug_boot"]
    n142(["unacc"])
    n141 -->|"small"| n142
    n143["doors"]
    n144(["unacc"])
    n143 -->|"2"| n144
    n145(["acc"])
    n143 -->|"3"| n145
    n146(["acc"])
    n143 -->|"4"| n146
    n147(["acc"])
    n143 -->|"5more"| n147
    n141 -->|"med"| n143
    n148(["acc"])
    n141 -->|"big"| n148
    n140 -->|"vhigh"| n141
    n149["lug_boot"]
    n150(["unacc"])
    n149 -->|"small"| n150
    n151["doors"]
    n152(["unacc"])
    n151 -->|"2"| n152
    n153(["acc"])
    n151 -->|"3"| n153
    n154(["acc"])
    n151 -->|"4"| n154
    n155(["acc"])
    n151 -->|"5more"| n155
    n149 -->|"med"| n151
    n156(["acc"])
    n149 -->|"big"| n156
    n140 -->|"high"| n149
    n157["doors"]
    n158["lug_boot"]
    n159(["unacc"])
    n158 -->|"small"| n159
    n160(["acc"])
    n158 -->|"med"| n160
    n161(["acc"])
    n158 -->|"big"| n161
    n157 -->|"2"| n158
    n162(["acc"])
    n157 -->|"3"| n162
    n163(["acc"])
    n157 -->|"4"| n163
    n164(["acc"])
    n157 -->|"5more"| n164
    n140 -->|"med"| n157
    n165["lug_boot"]
    n166["doors"]
    n167(["unacc"])
    n166 -->|"2"| n167
    n168(["acc"])
    n166 -->|"3"| n168
    n169(["acc"])
    n166 -->|"4"| n169
    n170(["acc"])
    n166 -->|"5more"| n170
    n165 -->|"small"| n166
    n171["doors"]
    n172(["acc"])
    n171 -->|"2"| n172
    n173(["good"])
    n171 -->|"3"| n173
    n174(["good"])
    n171 -->|"4"| n174
    n175(["good"])
    n171 -->|"5more"| n175
    n165 -->|"med"| n171
    n176(["good"])
    n165 -->|"big"| n176
    n140 -->|"low"| n165
    n96 -->|"med"| n140
    n177["maint"]
    n178["lug_boot"]
    n179(["unacc"])
    n178 -->|"small"| n179
    n180["doors"]
    n181(["unacc"])
    n180 -->|"2"| n181
    n182(["acc"])
    n180 -->|"3"| n182
    n183(["acc"])
    n180 -->|"4"| n183
    n184(["acc"])
    n180 -->|"5more"| n184
    n178 -->|"med"| n180
    n185(["acc"])
    n178 -->|"big"| n185
    n177 -->|"vhigh"| n178
    n186["doors"]
    n187["lug_boot"]
    n188(["unacc"])
    n187 -->|"small"| n188
    n189(["acc"])
    n187 -->|"med"| n189
    n190(["acc"])
    n187 -->|"big"| n190
    n186 -->|"2"| n187
    n191(["acc"])
    n186 -->|"3"| n191
    n192(["acc"])
    n186 -->|"4"| n192
    n193(["acc"])
    n186 -->|"5more"| n193
    n177 -->|"high"| n186
    n194["lug_boot"]
    n195["doors"]
    n196(["unacc"])
    n195 -->|"2"| n196
    n197(["acc"])
    n195 -->|"3"| n197
    n198(["acc"])
    n195 -->|"4"| n198
    n199(["acc"])
    n195 -->|"5more"| n199
    n194 -->|"small"| n195
    n200["doors"]
    n201(["acc"])
    n200 -->|"2"| n201
    n202(["good"])
    n200 -->|"3"| n202
    n203(["good"])
    n200 -->|"4"| n203
    n204(["good"])
    n200 -->|"5more"| n204
    n194 -->|"med"| n200
    n205(["good"])
    n194 -->|"big"| n205
    n177 -->|"med"| n194
    n206["lug_boot"]
    n207["doors"]
    n208(["unacc"])
    n207 -->|"2"| n208
    n209(["acc"])
    n207 -->|"3"| n209
    n210(["acc"])
    n207 -->|"4"| n210
    n211(["acc"])
    n207 -->|"5more"| n211
    n206 -->|"small"| n207
    n212["doors"]
    n213(["acc"])
    n212 -->|"2"| n213
    n214(["good"])
    n212 -->|"3"| n214
    n215(["good"])
    n212 -->|"4"| n215
    n216(["good"])
    n212 -->|"5more"| n216
    n206 -->|"med"| n212
    n217(["good"])
    n206 -->|"big"| n217
    n177 -->|"low"| n206
    n96 -->|"low"| n177
    n2 -->|"more"| n96
    n0 -->|"med"| n2
    n218["persons"]
    n219(["unacc"])
    n218 -->|"2"| n219
    n220["buying"]
    n221["maint"]
    n222(["unacc"])
    n221 -->|"vhigh"| n222
    n223(["unacc"])
    n221 -->|"high"| n223
    n224(["acc"])
    n221 -->|"med"| n224
    n225(["acc"])
    n221 -->|"low"| n225
    n220 -->|"vhigh"| n221
    n226["maint"]
    n227(["unacc"])
    n226 -->|"vhigh"| n227
    n228(["acc"])
    n226 -->|"high"| n228
    n229(["acc"])
    n226 -->|"med"| n229
    n230(["acc"])
    n226 -->|"low"| n230
    n220 -->|"high"| n226
    n231["maint"]
    n232(["acc"])
    n231 -->|"vhigh"| n232
    n233(["acc"])
    n231 -->|"high"| n233
    n234["lug_boot"]
    n235(["acc"])
    n234 -->|"small"| n235
    n236["doors"]
    n237(["acc"])
    n236 -->|"2"| n237
    n238(["acc"])
    n236 -->|"3"| n238
    n239(["vgood"])
    n236 -->|"4"| n239
    n240(["vgood"])
    n236 -->|"5more"| n240
    n234 -->|"med"| n236
    n241(["vgood"])
    n234 -->|"big"| n241
    n231 -->|"med"| n234
    n242["lug_boot"]
    n243(["good"])
    n242 -->|"small"| n243
    n244["doors"]
    n245(["good"])
    n244 -->|"2"| n245
    n246(["good"])
    n244 -->|"3"| n246
    n247(["vgood"])
    n244 -->|"4"| n247
    n248(["vgood"])
    n244 -->|"5more"| n248
    n242 -->|"med"| n244
    n249(["vgood"])
    n242 -->|"big"| n249
    n231 -->|"low"| n242
    n220 -->|"med"| n231
    n250["maint"]
    n251(["acc"])
    n250 -->|"vhigh"| n251
    n252["lug_boot"]
    n253(["acc"])
    n252 -->|"small"| n253
    n254["doors"]
    n255(["acc"])
    n254 -->|"2"| n255
    n256(["acc"])
    n254 -->|"3"| n256
    n257(["vgood"])
    n254 -->|"4"| n257
    n258(["vgood"])
    n254 -->|"5more"| n258
    n252 -->|"med"| n254
    n259(["vgood"])
    n252 -->|"big"| n259
    n250 -->|"high"| n252
    n260["lug_boot"]
    n261(["good"])
    n260 -->|"small"| n261
    n262["doors"]
    n263(["good"])
    n262 -->|"2"| n263
    n264(["good"])
    n262 -->|"3"| n264
    n265(["vgood"])
    n262 -->|"4"| n265
    n266(["vgood"])
    n262 -->|"5more"| n266
    n260 -->|"med"| n262
    n267(["vgood"])
    n260 -->|"big"| n267
    n250 -->|"med"| n260
    n268["lug_boot"]
    n269(["good"])
    n268 -->|"small"| n269
    n270["doors"]
    n271(["good"])
    n270 -->|"2"| n271
    n272(["good"])
    n270 -->|"3"| n272
    n273(["vgood"])
    n270 -->|"4"| n273
    n274(["vgood"])
    n270 -->|"5more"| n274
    n268 -->|"med"| n270
    n275(["vgood"])
    n268 -->|"big"| n275
    n250 -->|"low"| n268
    n220 -->|"low"| n250
    n218 -->|"4"| n220
    n276["buying"]
    n277["maint"]
    n278(["unacc"])
    n277 -->|"vhigh"| n278
    n279(["unacc"])
    n277 -->|"high"| n279
    n280["doors"]
    n281["lug_boot"]
    n282(["unacc"])
    n281 -->|"small"| n282
    n283(["acc"])
    n281 -->|"med"| n283
    n284(["acc"])
    n281 -->|"big"| n284
    n280 -->|"2"| n281
    n285(["acc"])
    n280 -->|"3"| n285
    n286(["acc"])
    n280 -->|"4"| n286
    n287(["acc"])
    n280 -->|"5more"| n287
    n277 -->|"med"| n280
    n288["doors"]
    n289["lug_boot"]
    n290(["unacc"])
    n289 -->|"small"| n290
    n291(["acc"])
    n289 -->|"med"| n291
    n292(["acc"])
    n289 -->|"big"| n292
    n288 -->|"2"| n289
    n293(["acc"])
    n288 -->|"3"| n293
    n294(["acc"])
    n288 -->|"4"| n294
    n295(["acc"])
    n288 -->|"5more"| n295
    n277 -->|"low"| n288
    n276 -->|"vhigh"| n277
    n296["maint"]
    n297(["unacc"])
    n296 -->|"vhigh"| n297
    n298["doors"]
    n299["lug_boot"]
    n300(["unacc"])
    n299 -->|"small"| n300
    n301(["acc"])
    n299 -->|"med"| n301
    n302(["acc"])
    n299 -->|"big"| n302
    n298 -->|"2"| n299
    n303(["acc"])
    n298 -->|"3"| n303
    n304(["acc"])
    n298 -->|"4"| n304
    n305(["acc"])
    n298 -->|"5more"| n305
    n296 -->|"high"| n298
    n306["doors"]
    n307["lug_boot"]
    n308(["unacc"])
    n307 -->|"small"| n308
    n309(["acc"])
    n307 -->|"med"| n309
    n310(["acc"])
    n307 -->|"big"| n310
    n306 -->|"2"| n307
    n311(["acc"])
    n306 -->|"3"| n311
    n312(["acc"])
    n306 -->|"4"| n312
    n313(["acc"])
    n306 -->|"5more"| n313
    n296 -->|"med"| n306
    n314["doors"]
    n315["lug_boot"]
    n316(["unacc"])
    n315 -->|"small"| n316
    n317(["acc"])
    n315 -->|"med"| n317
    n318(["acc"])
    n315 -->|"big"| n318
    n314 -->|"2"| n315
    n319(["acc"])
    n314 -->|"3"| n319
    n320(["acc"])
    n314 -->|"4"| n320
    n321(["acc"])
    n314 -->|"5more"| n321
    n296 -->|"low"| n314
    n276 -->|"high"| n296
    n322["maint"]
    n323["doors"]
    n324["lug_boot"]
    n325(["unacc"])
    n324 -->|"small"| n325
    n326(["acc"])
    n324 -->|"med"| n326
    n327(["acc"])
    n324 -->|"big"| n327
    n323 -->|"2"| n324
    n328(["acc"])
    n323 -->|"3"| n328
    n329(["acc"])
    n323 -->|"4"| n329
    n330(["acc"])
    n323 -->|"5more"| n330
    n322 -->|"vhigh"| n323
    n331["doors"]
    n332["lug_boot"]
    n333(["unacc"])
    n332 -->|"small"| n333
    n334(["acc"])
    n332 -->|"med"| n334
    n335(["acc"])
    n332 -->|"big"| n335
    n331 -->|"2"| n332
    n336(["acc"])
    n331 -->|"3"| n336
    n337(["acc"])
    n331 -->|"4"| n337
    n338(["acc"])
    n331 -->|"5more"| n338
    n322 -->|"high"| n331
    n339["lug_boot"]
    n340["doors"]
    n341(["unacc"])
    n340 -->|"2"| n341
    n342(["acc"])
    n340 -->|"3"| n342
    n343(["acc"])
    n340 -->|"4"| n343
    n344(["acc"])
    n340 -->|"5more"| n344
    n339 -->|"small"| n340
    n345["doors"]
    n346(["acc"])
    n345 -->|"2"| n346
    n347(["vgood"])
    n345 -->|"3"| n347
    n348(["vgood"])
    n345 -->|"4"| n348
    n349(["vgood"])
    n345 -->|"5more"| n349
    n339 -->|"med"| n345
    n350(["vgood"])
    n339 -->|"big"| n350
    n322 -->|"med"| n339
    n351["lug_boot"]
    n352["doors"]
    n353(["unacc"])
    n352 -->|"2"| n353
    n354(["good"])
    n352 -->|"3"| n354
    n355(["good"])
    n352 -->|"4"| n355
    n356(["good"])
    n352 -->|"5more"| n356
    n351 -->|"small"| n352
    n357["doors"]
    n358(["good"])
    n357 -->|"2"| n358
    n359(["vgood"])
    n357 -->|"3"| n359
    n360(["vgood"])
    n357 -->|"4"| n360
    n361(["vgood"])
    n357 -->|"5more"| n361
    n351 -->|"med"| n357
    n362(["vgood"])
    n351 -->|"big"| n362
    n322 -->|"low"| n351
    n276 -->|"med"| n322
    n363["maint"]
    n364["doors"]
    n365["lug_boot"]
    n366(["unacc"])
    n365 -->|"small"| n366
    n367(["acc"])
    n365 -->|"med"| n367
    n368(["acc"])
    n365 -->|"big"| n368
    n364 -->|"2"| n365
    n369(["acc"])
    n364 -->|"3"| n369
    n370(["acc"])
    n364 -->|"4"| n370
    n371(["acc"])
    n364 -->|"5more"| n371
    n363 -->|"vhigh"| n364
    n372["lug_boot"]
    n373["doors"]
    n374(["unacc"])
    n373 -->|"2"| n374
    n375(["acc"])
    n373 -->|"3"| n375
    n376(["acc"])
    n373 -->|"4"| n376
    n377(["acc"])
    n373 -->|"5more"| n377
    n372 -->|"small"| n373
    n378["doors"]
    n379(["acc"])
    n378 -->|"2"| n379
    n380(["vgood"])
    n378 -->|"3"| n380
    n381(["vgood"])
    n378 -->|"4"| n381
    n382(["vgood"])
    n378 -->|"5more"| n382
    n372 -->|"med"| n378
    n383(["vgood"])
    n372 -->|"big"| n383
    n363 -->|"high"| n372
    n384["lug_boot"]
    n385["doors"]
    n386(["unacc"])
    n385 -->|"2"| n386
    n387(["good"])
    n385 -->|"3"| n387
    n388(["good"])
    n385 -->|"4"| n388
    n389(["good"])
    n385 -->|"5more"| n389
    n384 -->|"small"| n385
    n390["doors"]
    n391(["good"])
    n390 -->|"2"| n391
    n392(["vgood"])
    n390 -->|"3"| n392
    n393(["vgood"])
    n390 -->|"4"| n393
    n394(["vgood"])
    n390 -->|"5more"| n394
    n384 -->|"med"| n390
    n395(["vgood"])
    n384 -->|"big"| n395
    n363 -->|"med"| n384
    n396["lug_boot"]
    n397["doors"]
    n398(["unacc"])
    n397 -->|"2"| n398
    n399(["good"])
    n397 -->|"3"| n399
    n400(["good"])
    n397 -->|"4"| n400
    n401(["good"])
    n397 -->|"5more"| n401
    n396 -->|"small"| n397
    n402["doors"]
    n403(["good"])
    n402 -->|"2"| n403
    n404(["vgood"])
    n402 -->|"3"| n404
    n405(["vgood"])
    n402 -->|"4"| n405
    n406(["vgood"])
    n402 -->|"5more"| n406
    n396 -->|"med"| n402
    n407(["vgood"])
    n396 -->|"big"| n407
    n363 -->|"low"| n396
    n276 -->|"low"| n363
    n218 -->|"more"| n276
    n0 -->|"high"| n218
```

