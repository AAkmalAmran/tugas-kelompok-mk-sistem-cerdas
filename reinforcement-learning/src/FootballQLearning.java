import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Random;

/**
 * Tugas Kelompok Reinforcement Learning: Optimasi Pola Serangan Sepak Bola
 * Studi Kasus Grid-World 5x5: Eksploitasi Vitalitas Pertahanan Lawan
 *
 * Cara Menjalankan:
 *   javac -encoding UTF-8 -d bin src/FootballQLearning.java
 *   java -cp bin FootballQLearning              (Menjalankan skenario Baseline)
 *   java -cp bin FootballQLearning all          (Menjalankan seluruh skenario pengujian)
 *   java -cp bin FootballQLearning low_ep       (Uji episodes = 50)
 *   java -cp bin FootballQLearning low_gamma    (Uji gamma = 0.2)
 *   java -cp bin FootballQLearning flipped      (Uji adaptasi formasi: Bek Lelah di kiri)
 */
public class FootballQLearning {

    // Dimensi Grid 5x5 (Baris 0 = Area Gawang, Baris 4 = Lingkaran Tengah)
    static final int ROWS = 5;
    static final int COLS = 5;
    static final int START_R = 4, START_C = 2;
    static final int GOAL_R = 0, GOAL_C = 2;

    // Aksi: 0=Maju, 1=Serong Kiri, 2=Serong Kanan, 3=Geser Kiri, 4=Geser Kanan
    static final int[] DR = {-1, -1, -1, 0, 0};
    static final int[] DC = {0, -1, 1, -1, 1};
    static final String[] ARROWS = {"↑", "↖", "↗", "←", "→"};
    static final String[] ACTION_NAMES = {
        "Maju", "Serong Kiri", "Serong Kanan", "Geser Kiri", "Geser Kanan"
    };
    static final int ACTIONS = 5;

    // Hyperparameter Default (Baseline)
    static double alpha = 0.1;     // Learning rate
    static double gamma = 0.9;     // Discount factor
    static int episodes = 5000;    // Jumlah iterasi pelatihan

    // Matriks Reward Baseline:
    // +100 (GOAL), -1 (Kosong), -2 (Bek Lelah), -8 (Bek Sedang), -15 (Bek Bugar)
    static final int[][] R_BASELINE = {
        {-1,  -1, 100, -1, -1},  // Baris 0: GOAL di (0,2)
        {-15, -15, -8, -2, -2},  // Baris 1: Lini pertahanan 2
        {-15, -15, -8, -2, -2},  // Baris 2: Lini pertahanan 1
        {-1,  -1,  -1, -1, -2},  // Baris 3: Area tengah-depan
        {-1,  -1,  -1, -1, -1}   // Baris 4: START di (4,2)
    };

    // Matriks Reward Uji Adaptasi Formasi (Bek Lelah di kiri, Bek Bugar di kanan)
    static final int[][] R_FLIPPED = {
        {-1,  -1, 100, -1,  -1}, // Baris 0: GOAL di (0,2)
        {-2,  -2,  -8, -15, -15},// Baris 1: Lini pertahanan 2 (dibalik)
        {-2,  -2,  -8, -15, -15},// Baris 2: Lini pertahanan 1 (dibalik)
        {-2,  -1,  -1, -1,  -1}, // Baris 3: Area tengah-depan
        {-1,  -1,  -1, -1,  -1}  // Baris 4: START di (4,2)
    };

    static int[][] R = R_BASELINE;
    static double[][][] Q = new double[ROWS][COLS][ACTIONS];

    public static void main(String[] args) {
        // Pastikan output konsol mendukung karakter panah UTF-8
        System.setOut(new PrintStream(System.out, true, StandardCharsets.UTF_8));

        String mode = (args.length > 0) ? args[0].toLowerCase(Locale.ROOT) : "baseline";

        switch (mode) {
            case "all":
                runScenario("SKENARIO 1: BASELINE (Bek Lelah di Kanan)", R_BASELINE, 0.1, 0.9, 5000);
                runScenario("SKENARIO 2: UJI EPISODE KECIL (episodes = 50)", R_BASELINE, 0.1, 0.9, 50);
                runScenario("SKENARIO 3: UJI DISCOUNT FACTOR KECIL (gamma = 0.2)", R_BASELINE, 0.1, 0.2, 5000);
                runScenario("SKENARIO 4: UJI ADAPTASI FORMASI (Bek Lelah di Kiri)", R_FLIPPED, 0.1, 0.9, 5000);
                break;
            case "low_ep":
                runScenario("SKENARIO 2: UJI EPISODE KECIL (episodes = 50)", R_BASELINE, 0.1, 0.9, 50);
                break;
            case "low_gamma":
                runScenario("SKENARIO 3: UJI DISCOUNT FACTOR KECIL (gamma = 0.2)", R_BASELINE, 0.1, 0.2, 5000);
                break;
            case "flipped":
                runScenario("SKENARIO 4: UJI ADAPTASI FORMASI (Bek Lelah di Kiri)", R_FLIPPED, 0.1, 0.9, 5000);
                break;
            default:
                runScenario("SKENARIO 1: BASELINE (Bek Lelah di Kanan)", R_BASELINE, 0.1, 0.9, 5000);
                break;
        }
    }

    static void runScenario(String title, int[][] rewardMatrix, double a, double g, int ep) {
        R = rewardMatrix;
        alpha = a;
        gamma = g;
        episodes = ep;
        Q = new double[ROWS][COLS][ACTIONS];

        System.out.println("============================================================");
        System.out.println(title);
        System.out.printf(Locale.US, "Parameter -> alpha: %.2f | gamma: %.2f | episodes: %d%n", alpha, gamma, episodes);
        System.out.println("============================================================");

        train();
        printOptimalPath();
        printPolicyGrid();
        printHeatmapCSV();
    }

    static boolean isValid(int r, int c) {
        return r >= 0 && r < ROWS && c >= 0 && c < COLS;
    }

    static List<Integer> getValidActions(int r, int c) {
        List<Integer> valid = new ArrayList<>();
        for (int a = 0; a < ACTIONS; a++) {
            if (isValid(r + DR[a], c + DC[a])) {
                valid.add(a);
            }
        }
        return valid;
    }

    static double getMaxQ(int r, int c) {
        if (r == GOAL_R && c == GOAL_C) return 0.0;
        double max = Double.NEGATIVE_INFINITY;
        for (int a : getValidActions(r, c)) {
            if (Q[r][c][a] > max) {
                max = Q[r][c][a];
            }
        }
        return max;
    }

    static int getBestAction(int r, int c) {
        int bestA = -1;
        double max = Double.NEGATIVE_INFINITY;
        for (int a : getValidActions(r, c)) {
            if (Q[r][c][a] > max) {
                max = Q[r][c][a];
                bestA = a;
            }
        }
        return bestA;
    }

    static void train() {
        Random rand = new Random(42);
        for (int ep = 0; ep < episodes; ep++) {
            int r = rand.nextInt(ROWS);
            int c = rand.nextInt(COLS);
            int steps = 0;

            while (!(r == GOAL_R && c == GOAL_C) && steps < 200) {
                List<Integer> validActions = getValidActions(r, c);
                int a = validActions.get(rand.nextInt(validActions.size()));
                int nr = r + DR[a];
                int nc = c + DC[a];

                int reward = R[nr][nc];
                double maxNextQ = getMaxQ(nr, nc);

                Q[r][c][a] = Q[r][c][a] + alpha * (reward + gamma * maxNextQ - Q[r][c][a]);

                r = nr;
                c = nc;
                steps++;
            }
        }
    }

    // 1. Analisis Jalur Optimal dari START ke GOAL
    static void printOptimalPath() {
        System.out.println("\n=== OPTIMAL PATH (START -> GOAL) ===");
        int r = START_R, c = START_C;
        int totalReward = 0;
        int step = 0;
        boolean[][] visited = new boolean[ROWS][COLS];

        System.out.printf("Start: (%d,%d)%n", r, c);
        while (!(r == GOAL_R && c == GOAL_C) && step < 25) {
            if (visited[r][c]) {
                System.out.println("Peringatan: Jalur terjebak dalam loop (model belum konvergen).");
                break;
            }
            visited[r][c] = true;

            int a = getBestAction(r, c);
            r += DR[a];
            c += DC[a];
            totalReward += R[r][c];
            step++;

            System.out.printf("Step %d [%s %-12s]: (%d,%d) | Reward: %+d%n",
                    step, ARROWS[a], ACTION_NAMES[a], r, c, R[r][c]);
        }
        System.out.println("Total Langkah           : " + step);
        System.out.println("Total Cumulative Reward : " + totalReward + "\n");
    }

    // 2. Peta Arah Optimal Policy (pi*)
    static void printPolicyGrid() {
        System.out.println("=== OPTIMAL POLICY MAP (pi*) ===");
        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c < COLS; c++) {
                if (r == GOAL_R && c == GOAL_C) {
                    System.out.print("  [GOAL]  ");
                } else {
                    int bestA = getBestAction(r, c);
                    System.out.printf(" %s(%3d)   ", ARROWS[bestA], R[r][c]);
                }
            }
            System.out.println();
        }
        System.out.println();
    }

    // 3. Output CSV Max Q-Value untuk Policy Heatmap di Excel / Google Sheets
    static void printHeatmapCSV() {
        System.out.println("=== POLICY HEATMAP CSV (Copy ke Excel/Sheets) ===");
        for (int r = 0; r < ROWS; r++) {
            StringBuilder sb = new StringBuilder();
            for (int c = 0; c < COLS; c++) {
                double val = (r == GOAL_R && c == GOAL_C) ? 100.0 : getMaxQ(r, c);
                sb.append(String.format(Locale.US, "%.2f", val));
                if (c < COLS - 1) sb.append(",");
            }
            System.out.println(sb.toString());
        }
        System.out.println();
    }
}
