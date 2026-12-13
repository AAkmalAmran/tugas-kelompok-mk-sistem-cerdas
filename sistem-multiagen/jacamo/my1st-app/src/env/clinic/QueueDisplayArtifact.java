package clinic;

import cartago.*;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.LinkedList;

public class QueueDisplayArtifact extends Artifact {
    private LinkedList<String> emergencyQueue;
    private LinkedList<String> normalQueue;
    private int totalServed;
    private String currentPatient = "NONE";
    private boolean registrationClosed = false;

    void init() {
        emergencyQueue = new LinkedList<>();
        normalQueue = new LinkedList<>();
        totalServed = 0;

        defineObsProperty("queue_size", 0);
        defineObsProperty("emergency_waiting", 0);
        defineObsProperty("current_patient", "NONE");
        defineObsProperty("total_served", 0);

        startCliListener();
    }

    @INTERNAL_OPERATION
    void triggerCliRegister(String name, String priority) {
        if (registrationClosed || name == null || name.isBlank()) return;
        signal("cli_register", name.trim(), priority);
    }

    @INTERNAL_OPERATION
    void triggerCliClose() {
        if (registrationClosed) return;
        registrationClosed = true;
        signal("cli_close");
    }

    @OPERATION
    synchronized void registerPatient(String name, String priority) {
        if ("emergency".equalsIgnoreCase(priority)) {
            emergencyQueue.add(name);
            System.out.println("[QueueDisplay] + Pasien DARURAT masuk : " + name);
        } else {
            normalQueue.add(name);
            System.out.println("[QueueDisplay] + Pasien normal masuk  : " + name);
        }
        updateObsProps();
    }

    @OPERATION
    synchronized void callNextPatient(OpFeedbackParam<String> patientName, OpFeedbackParam<String> priorityOut) {
        String next = "NONE";
        String prio = "none";

        if (!emergencyQueue.isEmpty()) {
            next = emergencyQueue.poll();
            prio = "emergency";
        } else if (!normalQueue.isEmpty()) {
            next = normalQueue.poll();
            prio = "normal";
        }

        if (!"NONE".equals(next)) {
            totalServed++;
            currentPatient = next + " (" + prio.toUpperCase() + ")";
            getObsProperty("current_patient").updateValue(currentPatient);
            getObsProperty("total_served").updateValue(totalServed);
            System.out.println("[QueueDisplay] >>> Memanggil: " + next + " [" + prio.toUpperCase() + "]");
        } else {
            currentPatient = "NONE";
            getObsProperty("current_patient").updateValue("NONE");
        }

        updateObsProps();
        patientName.set(next);
        priorityOut.set(prio);
    }

    @OPERATION
    synchronized void finishExamination() {
        currentPatient = "NONE";
        getObsProperty("current_patient").updateValue("NONE");
    }

    private void updateObsProps() {
        getObsProperty("queue_size").updateValue(emergencyQueue.size() + normalQueue.size());
        getObsProperty("emergency_waiting").updateValue(emergencyQueue.size());
    }

    private synchronized void printStatus() {
        System.out.println("----------------------------------------");
        System.out.println("Sedang diperiksa : " + currentPatient);
        System.out.println("Antrean DARURAT  : " + emergencyQueue);
        System.out.println("Antrean normal   : " + normalQueue);
        System.out.println("Total dilayani   : " + totalServed);
        System.out.println("----------------------------------------");
    }

    private void startCliListener() {
        Thread t = new Thread(() -> {
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(System.in))) {
                System.out.println("\n=== INPUT TERMINAL KLINIK ===");
                System.out.println("Format: <nama> [e|darurat]  |  status  |  tutup");
                System.out.println("Contoh: Budi  |  Dina e  |  status  |  tutup\n");

                String line;
                while ((line = reader.readLine()) != null) {
                    line = line.trim();
                    if (line.isEmpty()) continue;

                    if (line.equalsIgnoreCase("status")) {
                        printStatus();
                        continue;
                    }
                    if (line.equalsIgnoreCase("tutup")) {
                        execInternalOp("triggerCliClose");
                        break;
                    }

                    String[] parts = line.split("\\s+");
                    String last = parts[parts.length - 1];
                    boolean isEmergency = parts.length > 1 && (
                        last.equalsIgnoreCase("e") ||
                        last.equalsIgnoreCase("emergency") ||
                        last.equalsIgnoreCase("darurat")
                    );

                    String name = isEmergency
                        ? line.substring(0, line.lastIndexOf(last)).trim()
                        : line;

                    if (!name.isEmpty()) {
                        execInternalOp("triggerCliRegister", name, isEmergency ? "emergency" : "normal");
                    }
                }
            } catch (Exception e) {
                System.out.println("[CLI] Input berhenti: " + e.getMessage());
            }
        });
        t.setDaemon(true);
        t.start();
    }
}