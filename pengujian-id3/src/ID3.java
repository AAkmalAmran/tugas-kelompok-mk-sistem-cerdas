import java.io.File;
import java.io.FileNotFoundException;
import java.util.*;

public class ID3 {

    private static final List<String> CAR_DEFAULT_HEADERS = Arrays.asList(
            "buying", "maint", "doors", "persons", "lug_boot", "safety", "decision"
    );

    public static void main(String[] args) {
        String filepath = "data/car_evaluation.csv";

        try {
            List<ArrayList<String>> data = loadCSV(filepath);

            // Preview 5 baris pertama + header
            System.out.println("Preview Dataset (Total baris data: " + (data.size() - 1) + "):");
            printArrayList(data.subList(0, Math.min(6, data.size())));

            // Bangun Decision Tree ID3
            Tree tree = new Tree();
            tree.setRoot(buildTree(data, true));

            System.out.println("\nID3 Decision Tree:");
            tree.print();

            // Contoh uji prediksi pada 1 data baru
            Map<String, String> testCar = new HashMap<>();
            testCar.put("buying", "low");
            testCar.put("maint", "low");
            testCar.put("doors", "4");
            testCar.put("persons", "4");
            testCar.put("lug_boot", "big");
            testCar.put("safety", "high");

            System.out.println("\nPrediksi " + testCar + " -> " + predict(tree.getRoot(), testCar));

        } catch (FileNotFoundException e) {
            System.err.println("File tidak ditemukan: " + filepath);
        }
    }

    public static List<ArrayList<String>> loadCSV(String filepath) throws FileNotFoundException {
        List<ArrayList<String>> data = new ArrayList<>();
        try (Scanner scan = new Scanner(new File(filepath))) {
            while (scan.hasNextLine()) {
                String line = scan.nextLine().trim();
                if (line.isEmpty()) continue;

                String[] parts = line.split(",");
                ArrayList<String> row = new ArrayList<>();
                for (String p : parts) {
                    row.add(p.trim());
                }
                data.add(row);
            }
        }

        if (data.isEmpty() || data.get(0).size() < 2) {
            throw new IllegalArgumentException("Dataset tidak valid atau kolom kurang dari 2.");
        }

        // Otomatis tambahkan header jika file car_evaluation.csv belum memiliki baris header
        List<String> firstRow = data.get(0);
        if (firstRow.size() == 7 && Arrays.asList("vhigh", "high", "med", "low").contains(firstRow.get(0).toLowerCase())) {
            data.add(0, new ArrayList<>(CAR_DEFAULT_HEADERS));
        }

        return data;
    }

    public static void printArrayList(List<ArrayList<String>> data) {
        List<Integer> maxColWidths = new ArrayList<>();
        for (ArrayList<String> row : data) {
            for (int col = 0; col < row.size(); col++) {
                int len = row.get(col).length();
                if (maxColWidths.size() <= col) {
                    maxColWidths.add(len);
                } else if (len > maxColWidths.get(col)) {
                    maxColWidths.set(col, len);
                }
            }
        }

        for (ArrayList<String> row : data) {
            for (int col = 0; col < row.size(); col++) {
                System.out.printf("| %-" + maxColWidths.get(col) + "s ", row.get(col));
            }
            System.out.println("|");
        }
    }

    private static Node buildTree(List<ArrayList<String>> data, boolean isRoot) {
        List<String> headers = data.get(0);
        int targetCol = headers.size() - 1;

        // Base case 1: semua baris memiliki target yang sama (pure node)
        Set<String> uniqueTargets = new HashSet<>();
        for (int i = 1; i < data.size(); i++) {
            uniqueTargets.add(data.get(i).get(targetCol));
        }
        if (uniqueTargets.size() == 1) {
            return new Node(uniqueTargets.iterator().next(), NodeType.LEAFNODE);
        }

        // Base case 2: tidak ada atribut tersisa, pilih target mayoritas
        if (headers.size() == 1) {
            return new Node(getMajorityTarget(data), NodeType.LEAFNODE);
        }

        // Pilih atribut dengan Information Gain tertinggi
        int bestCol = -1;
        double maxGain = -1.0;
        for (int col = 0; col < targetCol; col++) {
            double gain = calculateGain(data, col);
            if (gain > maxGain) {
                maxGain = gain;
                bestCol = col;
            }
        }

        if (bestCol == -1 || maxGain <= 0.0) {
            return new Node(getMajorityTarget(data), NodeType.LEAFNODE);
        }

        Node attrNode = new Node(headers.get(bestCol), isRoot ? NodeType.ROOTNODE : NodeType.BRANCH);

        // Kelompokkan nilai unik pada atribut terpilih
        Set<String> uniqueValues = new LinkedHashSet<>();
        for (int i = 1; i < data.size(); i++) {
            uniqueValues.add(data.get(i).get(bestCol));
        }

        for (String val : uniqueValues) {
            Node branchNode = new Node(val, NodeType.BRANCH);
            List<ArrayList<String>> subset = filterAndRemoveColumn(data, bestCol, val);
            branchNode.addChild(buildTree(subset, false));
            attrNode.addChild(branchNode);
        }

        return attrNode;
    }

    private static double calculateEntropy(List<ArrayList<String>> data) {
        int totalRows = data.size() - 1;
        if (totalRows <= 0) return 0.0;

        int targetCol = data.get(0).size() - 1;
        Map<String, Integer> counts = new HashMap<>();
        for (int i = 1; i < data.size(); i++) {
            String outcome = data.get(i).get(targetCol);
            counts.put(outcome, counts.getOrDefault(outcome, 0) + 1);
        }

        double entropy = 0.0;
        for (int count : counts.values()) {
            double p = (double) count / totalRows;
            entropy -= p * (Math.log(p) / Math.log(2));
        }
        return entropy;
    }

    private static double calculateGain(List<ArrayList<String>> data, int colIndex) {
        double baseEntropy = calculateEntropy(data);
        int totalRows = data.size() - 1;

        Map<String, List<ArrayList<String>>> partitions = new HashMap<>();
        for (int i = 1; i < data.size(); i++) {
            String key = data.get(i).get(colIndex);
            partitions.computeIfAbsent(key, k -> {
                List<ArrayList<String>> list = new ArrayList<>();
                list.add(data.get(0)); // sertakan header
                return list;
            }).add(data.get(i));
        }

        double weightedEntropy = 0.0;
        for (List<ArrayList<String>> subset : partitions.values()) {
            double weight = (double) (subset.size() - 1) / totalRows;
            weightedEntropy += weight * calculateEntropy(subset);
        }

        return baseEntropy - weightedEntropy;
    }

    private static List<ArrayList<String>> filterAndRemoveColumn(List<ArrayList<String>> data, int colIndex, String value) {
        List<ArrayList<String>> result = new ArrayList<>();

        // Header baru tanpa colIndex
        ArrayList<String> newHeader = new ArrayList<>(data.get(0));
        newHeader.remove(colIndex);
        result.add(newHeader);

        // Baris yang cocok tanpa colIndex
        for (int i = 1; i < data.size(); i++) {
            if (data.get(i).get(colIndex).equals(value)) {
                ArrayList<String> newRow = new ArrayList<>(data.get(i));
                newRow.remove(colIndex);
                result.add(newRow);
            }
        }
        return result;
    }

    private static String getMajorityTarget(List<ArrayList<String>> data) {
        int targetCol = data.get(0).size() - 1;
        Map<String, Integer> counts = new HashMap<>();
        for (int i = 1; i < data.size(); i++) {
            String outcome = data.get(i).get(targetCol);
            counts.put(outcome, counts.getOrDefault(outcome, 0) + 1);
        }
        return Collections.max(counts.entrySet(), Map.Entry.comparingByValue()).getKey();
    }

    public static String predict(Node node, Map<String, String> input) {
        if (node.getType() == NodeType.LEAFNODE || node.getChildren().isEmpty()) {
            return node.getData();
        }
        String val = input.get(node.getData());
        for (Node branch : node.getChildren()) {
            if (branch.getData().equalsIgnoreCase(val)) {
                return predict(branch.getChildren().get(0), input);
            }
        }
        return "Unknown";
    }
}