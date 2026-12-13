package clinic;

import cartago.*;
import java.util.LinkedList;

public class QueueDisplayArtifact extends Artifact {
    private LinkedList<String> emergencyQueue;
    private LinkedList<String> normalQueue;
    private int totalServed;

    void init() {
        emergencyQueue = new LinkedList<>();
        normalQueue = new LinkedList<>();
        totalServed = 0;

        defineObsProperty("queue_size", 0);
        defineObsProperty("emergency_waiting", 0);
        defineObsProperty("current_patient", "NONE");
        defineObsProperty("total_served", 0);
    }

    @OPERATION
    void registerPatient(String name, String priority) {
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
    void callNextPatient(OpFeedbackParam<String> patientName, OpFeedbackParam<String> priorityOut) {
        String next = "NONE";
        String prio = "none";

        // Prioritaskan antrean darurat terlebih dahulu
        if (!emergencyQueue.isEmpty()) {
            next = emergencyQueue.poll();
            prio = "emergency";
        } else if (!normalQueue.isEmpty()) {
            next = normalQueue.poll();
            prio = "normal";
        }

        if (!"NONE".equals(next)) {
            totalServed++;
            getObsProperty("current_patient").updateValue(next + " (" + prio.toUpperCase() + ")");
            getObsProperty("total_served").updateValue(totalServed);
            System.out.println("[QueueDisplay] >>> Memanggil: " + next + " [" + prio.toUpperCase() + "]");
        } else {
            getObsProperty("current_patient").updateValue("NONE");
        }

        updateObsProps();
        patientName.set(next);
        priorityOut.set(prio);
    }

    private void updateObsProps() {
        getObsProperty("queue_size").updateValue(emergencyQueue.size() + normalQueue.size());
        getObsProperty("emergency_waiting").updateValue(emergencyQueue.size());
    }
}