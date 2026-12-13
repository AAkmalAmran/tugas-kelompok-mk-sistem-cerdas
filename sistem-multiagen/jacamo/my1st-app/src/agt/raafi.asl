!init_reception.

+!init_reception
    <- .wait(queue_size(_));
       .wait(play(Doc, doctor, _));
       .print("Klinik dibuka. Dokter bertugas: ", Doc, ". Silakan ketik input pasien di terminal.").

+cli_register(Name, "emergency")
    <- .wait(play(Doc, doctor, _));
       .print("Mendaftarkan pasien DARURAT: ", Name, " & mengirim alert ke ", Doc);
       registerPatient(Name, "emergency");
       .send(Doc, tell, emergency_alert(Name)).

+cli_register(Name, "normal")
    <- .print("Mendaftarkan pasien reguler: ", Name);
       registerPatient(Name, "normal").

+cli_close
    <- .wait(play(Doc, doctor, _));
       .print("Pendaftaran ditutup. Menunggu dokter menyelesaikan sisa antrean.");
       .send(Doc, tell, registration_closed).

{ include("$jacamo/templates/common-cartago.asl") }
{ include("$jacamo/templates/common-moise.asl") }
{ include("$moise/asl/org-obedient.asl") }