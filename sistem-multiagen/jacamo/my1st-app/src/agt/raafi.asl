!start_registration.

+!start_registration
    <- .wait(queue_size(_));         // tunggu hingga focus ke artifact aktif
       .wait(play(Doc, doctor, _));  // cari agen pemegang role doctor via Moise
       .print("Klinik dibuka. Dokter bertugas: ", Doc);

       .wait(500);
       registerPatient("Andi", "normal");

       .wait(600);
       registerPatient("Budi", "normal");

       .wait(600);
       registerPatient("Citra", "normal");

       .wait(500);
       registerPatient("Dina", "emergency");
       .send(Doc, tell, emergency_alert("Dina"));

       .wait(1000);
       registerPatient("Eko", "normal");

       .wait(700);
       registerPatient("Fajar", "emergency");
       .send(Doc, tell, emergency_alert("Fajar"));

       .wait(1000);
       .print("Pendaftaran ditutup. Menunggu dokter menyelesaikan sisa antrean.");
       .send(Doc, tell, registration_closed).

{ include("$jacamo/templates/common-cartago.asl") }
{ include("$jacamo/templates/common-moise.asl") }
{ include("$moise/asl/org-obedient.asl") }