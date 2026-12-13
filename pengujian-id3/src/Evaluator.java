import java.util.*;

public class Evaluator {

    public static class SplitResult {
        public final List<ArrayList<String>> train;
        public final List<ArrayList<String>> test;

        public SplitResult(List<ArrayList<String>> train, List<ArrayList<String>> test) {
            this.train = train;
            this.test = test;
        }
    }

    // --- 1A. Train-Test Split ---
    public static SplitResult trainTestSplit(List<ArrayList<String>> data, double trainRatio, long seed) {
        ArrayList<String> header = data.get(0);
        List<ArrayList<String>> rows = new ArrayList<>(data.subList(1, data.size()));
        Collections.shuffle(rows, new Random(seed));

        int trainSize = (int) Math.round(rows.size() * trainRatio);

        List<ArrayList<String>> train = new ArrayList<>();
        train.add(header);
        train.addAll(rows.subList(0, trainSize));

        List<ArrayList<String>> test = new ArrayList<>();
        test.add(header);
        test.addAll(rows.subList(trainSize, rows.size()));

        return new SplitResult(train, test);
    }

    // --- 1B. Evaluasi: Akurasi, Confusion Matrix, Precision, Recall, F1 ---
    public static double evaluate(Tree tree, List<ArrayList<String>> testData, String fallbackClass, boolean verbose) {
        List<String> headers = testData.get(0);
        int targetCol = headers.size() - 1;

        List<String> actuals = new ArrayList<>();
        List<String> preds = new ArrayList<>();
        Set<String> labelSet = new TreeSet<>();

        int correct = 0;
        for (int i = 1; i < testData.size(); i++) {
            ArrayList<String> row = testData.get(i);
            Map<String, String> input = new HashMap<>();
            for (int col = 0; col < targetCol; col++) {
                input.put(headers.get(col), row.get(col));
            }
            String actual = row.get(targetCol);
            String pred = ID3.predict(tree.getRoot(), input, fallbackClass);

            actuals.add(actual);
            preds.add(pred);
            labelSet.add(actual);
            labelSet.add(pred);

            if (actual.equals(pred)) {
                correct++;
            }
        }

        int total = actuals.size();
        double accuracy = (double) correct / total;

        if (!verbose) {
            return accuracy;
        }

        List<String> labels = new ArrayList<>(labelSet);
        int k = labels.size();
        Map<String, Integer> idxMap = new HashMap<>();
        for (int i = 0; i < k; i++) {
            idxMap.put(labels.get(i), i);
        }

        int[][] matrix = new int[k][k];
        for (int i = 0; i < total; i++) {
            matrix[idxMap.get(actuals.get(i))][idxMap.get(preds.get(i))]++;
        }

        System.out.println("\n=== HASIL EVALUASI (TRAIN-TEST SPLIT) ===");
        System.out.printf("Total Data Uji : %d%n", total);
        System.out.printf("Prediksi Benar : %d | Salah : %d%n", correct, total - correct);
        System.out.printf("Akurasi        : %.2f%%%n", accuracy * 100.0);

        // Cetak Confusion Matrix (Baris = Aktual, Kolom = Prediksi)
        System.out.println("\n--- CONFUSION MATRIX (Baris = Aktual, Kolom = Prediksi) ---");
        System.out.printf("%-10s", "Actual\\Pred");
        for (String label : labels) {
            System.out.printf("%8s", label);
        }
        System.out.println();

        for (int i = 0; i < k; i++) {
            System.out.printf("%-10s", labels.get(i));
            for (int j = 0; j < k; j++) {
                System.out.printf("%8d", matrix[i][j]);
            }
            System.out.println();
        }

        // Cetak Precision, Recall, F1-Score per kelas
        System.out.println("\n--- CLASSIFICATION REPORT ---");
        System.out.printf("%-10s %10s %10s %10s %10s%n", "Class", "Precision", "Recall", "F1-Score", "Support");
        double macroF1 = 0.0;
        for (int i = 0; i < k; i++) {
            int tp = matrix[i][i];
            int rowSum = 0; // TP + FN (Actual)
            int colSum = 0; // TP + FP (Predicted)
            for (int j = 0; j < k; j++) {
                rowSum += matrix[i][j];
                colSum += matrix[j][i];
            }
            double precision = colSum == 0 ? 0.0 : (double) tp / colSum;
            double recall = rowSum == 0 ? 0.0 : (double) tp / rowSum;
            double f1 = (precision + recall) == 0 ? 0.0 : 2 * precision * recall / (precision + recall);
            macroF1 += f1;

            System.out.printf("%-10s %10.4f %10.4f %10.4f %10d%n",
                    labels.get(i), precision, recall, f1, rowSum);
        }
        System.out.printf("Macro F1-Score : %.4f%n", macroF1 / k);

        return accuracy;
    }

    // --- 1C. K-Fold Cross-Validation ---
    public static void kFoldCrossValidation(List<ArrayList<String>> data, int k, long seed) {
        ArrayList<String> header = data.get(0);
        List<ArrayList<String>> rows = new ArrayList<>(data.subList(1, data.size()));
        Collections.shuffle(rows, new Random(seed));

        int n = rows.size();
        double[] scores = new double[k];
        double sum = 0.0;

        System.out.printf("%n=== %d-FOLD CROSS-VALIDATION ===%n", k);
        for (int fold = 0; fold < k; fold++) {
            int start = fold * n / k;
            int end = (fold + 1) * n / k;

            List<ArrayList<String>> train = new ArrayList<>();
            List<ArrayList<String>> test = new ArrayList<>();
            train.add(header);
            test.add(header);

            for (int i = 0; i < n; i++) {
                if (i >= start && i < end) {
                    test.add(rows.get(i));
                } else {
                    train.add(rows.get(i));
                }
            }

            Tree foldTree = new Tree();
            foldTree.setRoot(ID3.buildTree(train));
            String fallback = ID3.getMajorityTarget(train);

            double acc = evaluate(foldTree, test, fallback, false);
            scores[fold] = acc;
            sum += acc;
            System.out.printf("Fold %d (test=%d) : %.2f%%%n", fold + 1, test.size() - 1, acc * 100.0);
        }

        double mean = sum / k;
        double variance = 0.0;
        for (double s : scores) {
            variance += Math.pow(s - mean, 2);
        }
        double stdDev = Math.sqrt(variance / k);

        System.out.printf("Rata-rata Akurasi : %.2f%% (+/- %.2f%%)%n", mean * 100.0, stdDev * 100.0);
    }
}