import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.*;

public class ID3 {

    private static final List<String> CAR_DEFAULT_HEADERS = Arrays.asList(
            "buying", "maint", "doors", "persons", "lug_boot", "safety", "decision"
    );

    public static void main(String[] args) {
        String filepath = "data/car_evaluation.csv";
        long seed = 42L;

        try {
            List<ArrayList<String>> data = loadCSV(filepath);
            System.out.println("Total baris dataset: " + (data.size() - 1));

            // 1. Train-Test Split (80% Train / 20% Test) + Confusion Matrix + Classification Report
            Evaluator.SplitResult split = Evaluator.trainTestSplit(data, 0.8, seed);
            Tree trainTree = new Tree();
            trainTree.setRoot(buildTree(split.train));
            String globalFallback = getMajorityTarget(split.train);

            Evaluator.evaluate(trainTree, split.test, globalFallback, true);

            // 2. 5-Fold Cross-Validation
            Evaluator.kFoldCrossValidation(data, 5, seed);

            // 3. Latih model penuh untuk cetak pohon, ekspor aturan, & visualisasi diagram
            Tree fullTree = new Tree();
            fullTree.setRoot(buildTree(data));

            System.out.println("\n=== STRUKTUR ID3 DECISION TREE ===");
            fullTree.print(); // <-- Ditambahkan kembali untuk mencetak pohon ke terminal

            List<String> rules = fullTree.extractRules();
            System.out.println("\n=== RULE EXTRACTION (Total: " + rules.size() + " aturan) ===");
            for (int i = 0; i < Math.min(10, rules.size()); i++) {
                System.out.printf("%d. %s%n", i + 1, rules.get(i));
            }
            if (rules.size() > 10) {
                System.out.println("... (lihat seluruh aturan di output/rules.txt)");
            }

            fullTree.exportRules("output/rules.txt");
            fullTree.exportDot("output/tree.dot");
            fullTree.exportMermaid("output/tree.mmd");
            System.out.println("\nEkspor selesai: output/rules.txt, output/tree.dot, output/tree.mmd");

        } catch (FileNotFoundException e) {
            System.err.println("File tidak ditemukan: " + filepath);
        } catch (IOException e) {
            System.err.println("Gagal menulis file ekspor: " + e.getMessage());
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

        List<String> firstRow = data.get(0);
        if (firstRow.size() == 7 && Arrays.asList("vhigh", "high", "med", "low").contains(firstRow.get(0).toLowerCase())) {
            data.add(0, new ArrayList<>(CAR_DEFAULT_HEADERS));
        }

        return data;
    }

    public static Node buildTree(List<ArrayList<String>> data) {
        return buildTree(data, true);
    }

    private static Node buildTree(List<ArrayList<String>> data, boolean isRoot) {
        List<String> headers = data.get(0);
        int targetCol = headers.size() - 1;
        String localMajority = getMajorityTarget(data);

        Set<String> uniqueTargets = new HashSet<>();
        for (int i = 1; i < data.size(); i++) {
            uniqueTargets.add(data.get(i).get(targetCol));
        }
        if (uniqueTargets.size() == 1) {
            String leafVal = uniqueTargets.iterator().next();
            return new Node(leafVal, NodeType.LEAFNODE, leafVal);
        }

        if (headers.size() == 1) {
            return new Node(localMajority, NodeType.LEAFNODE, localMajority);
        }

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
            return new Node(localMajority, NodeType.LEAFNODE, localMajority);
        }

        Node attrNode = new Node(
                headers.get(bestCol),
                isRoot ? NodeType.ROOTNODE : NodeType.BRANCH,
                localMajority
        );

        Set<String> uniqueValues = new LinkedHashSet<>();
        for (int i = 1; i < data.size(); i++) {
            uniqueValues.add(data.get(i).get(bestCol));
        }

        for (String val : uniqueValues) {
            List<ArrayList<String>> subset = filterAndRemoveColumn(data, bestCol, val);
            String branchMajority = getMajorityTarget(subset);
            Node branchNode = new Node(val, NodeType.BRANCH, branchMajority);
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
                list.add(data.get(0));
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

        ArrayList<String> newHeader = new ArrayList<>(data.get(0));
        newHeader.remove(colIndex);
        result.add(newHeader);

        for (int i = 1; i < data.size(); i++) {
            if (data.get(i).get(colIndex).equals(value)) {
                ArrayList<String> newRow = new ArrayList<>(data.get(i));
                newRow.remove(colIndex);
                result.add(newRow);
            }
        }
        return result;
    }

    public static String getMajorityTarget(List<ArrayList<String>> data) {
        int targetCol = data.get(0).size() - 1;
        Map<String, Integer> counts = new HashMap<>();
        for (int i = 1; i < data.size(); i++) {
            String outcome = data.get(i).get(targetCol);
            counts.put(outcome, counts.getOrDefault(outcome, 0) + 1);
        }
        return Collections.max(counts.entrySet(), Map.Entry.comparingByValue()).getKey();
    }

    public static String predict(Node node, Map<String, String> input, String globalFallback) {
        if (node.getType() == NodeType.LEAFNODE || node.getChildren().isEmpty()) {
            return node.getData();
        }
        String val = input.get(node.getData());
        for (Node branch : node.getChildren()) {
            if (branch.getData().equalsIgnoreCase(val)) {
                return predict(branch.getChildren().get(0), input, globalFallback);
            }
        }
        return node.getMajorityClass() != null ? node.getMajorityClass() : globalFallback;
    }
}