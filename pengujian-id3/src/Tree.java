import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

public class Tree {
    private Node root;

    public Node getRoot() {
        return this.root;
    }

    public void setRoot(Node root) {
        this.root = root;
    }

    public boolean isEmpty() {
        return (root == null);
    }

    public void print() {
        if (!isEmpty()) {
            root.print("", true);
        }
    }

    // --- 3A. Ekstraksi Aturan IF-THEN ---
    public List<String> extractRules() {
        List<String> rules = new ArrayList<>();
        if (!isEmpty()) {
            collectRules(root, new ArrayList<>(), rules);
        }
        return rules;
    }

    private void collectRules(Node node, List<String> conditions, List<String> rules) {
        if (node.getType() == NodeType.LEAFNODE || node.getChildren().isEmpty()) {
            String cond = conditions.isEmpty() ? "TRUE" : String.join(" AND ", conditions);
            rules.add("IF " + cond + " THEN decision = " + node.getData());
            return;
        }
        for (Node branch : node.getChildren()) {
            conditions.add(node.getData() + " == " + branch.getData());
            collectRules(branch.getChildren().get(0), conditions, rules);
            conditions.remove(conditions.size() - 1);
        }
    }

    public void exportRules(String filepath) throws IOException {
        ensureParentDir(filepath);
        List<String> rules = extractRules();
        try (PrintWriter pw = new PrintWriter(new FileWriter(filepath))) {
            for (int i = 0; i < rules.size(); i++) {
                pw.printf("%d. %s%n", i + 1, rules.get(i));
            }
        }
    }

    // --- 3B. Ekspor Graphviz (.dot) ---
    public void exportDot(String filepath) throws IOException {
        ensureParentDir(filepath);
        StringBuilder sb = new StringBuilder();
        sb.append("digraph ID3Tree {\n");
        sb.append("    node [fontname=\"Arial\", fontsize=10];\n");
        sb.append("    edge [fontname=\"Arial\", fontsize=9];\n");
        if (!isEmpty()) {
            buildDot(root, new AtomicInteger(0), sb);
        }
        sb.append("}\n");

        try (PrintWriter pw = new PrintWriter(new FileWriter(filepath))) {
            pw.print(sb);
        }
    }

    private int buildDot(Node node, AtomicInteger counter, StringBuilder sb) {
        int id = counter.getAndIncrement();
        boolean isLeaf = (node.getType() == NodeType.LEAFNODE || node.getChildren().isEmpty());

        if (isLeaf) {
            sb.append(String.format("    n%d [label=\"%s\", shape=ellipse, style=filled, fillcolor=\"#c8e6c9\"];\n",
                    id, escape(node.getData())));
            return id;
        }

        sb.append(String.format("    n%d [label=\"%s\", shape=box, style=filled, fillcolor=\"#e3f2fd\"];\n",
                id, escape(node.getData())));

        for (Node branch : node.getChildren()) {
            int childId = buildDot(branch.getChildren().get(0), counter, sb);
            sb.append(String.format("    n%d -> n%d [label=\"%s\"];\n",
                    id, childId, escape(branch.getData())));
        }
        return id;
    }

    // --- 3C. Ekspor Mermaid (.mmd) ---
    public void exportMermaid(String filepath) throws IOException {
        ensureParentDir(filepath);
        StringBuilder sb = new StringBuilder();
        sb.append("flowchart TD\n");
        if (!isEmpty()) {
            buildMermaid(root, new AtomicInteger(0), sb);
        }

        try (PrintWriter pw = new PrintWriter(new FileWriter(filepath))) {
            pw.print(sb);
        }
    }

    private int buildMermaid(Node node, AtomicInteger counter, StringBuilder sb) {
        int id = counter.getAndIncrement();
        boolean isLeaf = (node.getType() == NodeType.LEAFNODE || node.getChildren().isEmpty());

        if (isLeaf) {
            sb.append(String.format("    n%d([\"%s\"])\n", id, escape(node.getData())));
            return id;
        }

        sb.append(String.format("    n%d[\"%s\"]\n", id, escape(node.getData())));

        for (Node branch : node.getChildren()) {
            int childId = buildMermaid(branch.getChildren().get(0), counter, sb);
            sb.append(String.format("    n%d -->|\"%s\"| n%d\n",
                    id, escape(branch.getData()), childId));
        }
        return id;
    }

    private void ensureParentDir(String filepath) {
        File parent = new File(filepath).getParentFile();
        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }
    }

    private String escape(String text) {
        return text.replace("\"", "\\\"");
    }
}