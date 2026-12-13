!serve_patients.

// Reaksi saat resepsionis mengirim peringatan pasien darurat
+emergency_alert(Name)[source(Sender)]
    <- .print("!! ALERT DARURAT dari ", Sender, ": ", Name, " akan diprioritaskan berikutnya!");
       -emergency_alert(Name)[source(Sender)].

// Jika antrean masih ada, panggil dan periksa pasien
+!serve_patients : queue_size(N) & N > 0
    <- callNextPatient(Name, Prio);
       !examine(Name, Prio);
       !serve_patients.

// Kondisi berhenti: antrean kosong dan pendaftaran sudah ditutup
+!serve_patients : queue_size(0) & registration_closed & total_served(Total)
    <- .print("=== Semua pasien selesai ditangani (Total: ", Total, " pasien). Sesi klinik selesai. ===").

// Jika antrean sementara kosong tapi pendaftaran belum ditutup, tunggu
+!serve_patients
    <- .wait(500);
       !serve_patients.

// Plan pemeriksaan berbasis konteks prioritas (BDI)
+!examine(Name, "emergency")
    <- .print("[PRIORITAS TINGGI] Menangani pasien DARURAT: ", Name, "...");
       .wait(10000);
       .print("Selesai menangani pasien DARURAT: ", Name).

+!examine(Name, "normal")
    <- .print("[REGULER] Memeriksa pasien normal: ", Name, "...");
       .wait(5000);
       .print("Selesai memeriksa pasien normal: ", Name).

+!examine("NONE", _)
    <- .print("Tidak ada pasien yang dipanggil.").

{ include("$jacamo/templates/common-cartago.asl") }
{ include("$jacamo/templates/common-moise.asl") }
{ include("$moise/asl/org-obedient.asl") }