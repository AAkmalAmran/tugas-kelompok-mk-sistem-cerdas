import java.util.ArrayList;
import java.util.List;

public class Node {
    private List<Node> children = new ArrayList<>();
    private Node parent;
    private String data;
    private NodeType type;
    private String majorityClass;

    public Node() {}

    public Node(String data, NodeType type) {
        this.data = data;
        this.type = type;
    }

    public Node(String data, NodeType type, String majorityClass) {
        this.data = data;
        this.type = type;
        this.majorityClass = majorityClass;
    }

    public void setData(String data) {
        this.data = data;
    }

    public String getData() {
        return data;
    }

    public NodeType getType() {
        return type;
    }

    public void setType(NodeType type) {
        this.type = type;
    }

    public String getMajorityClass() {
        return majorityClass;
    }

    public void setMajorityClass(String majorityClass) {
        this.majorityClass = majorityClass;
    }

    public List<Node> getChildren() {
        return children;
    }

    public void addChild(Node node) {
        node.parent = this;
        this.children.add(node);
    }

    public void removeChildren() {
        children = new ArrayList<>();
    }

    public Node getParent() {
        return parent;
    }

    public void print(String prefix, boolean isTail) {
        System.out.println(prefix + (isTail ? "\\-- " : "|-- ") + data);
        for (int i = 0; i < children.size() - 1; i++) {
            children.get(i).print(prefix + (isTail ? "    " : "|   "), false);
        }
        if (!children.isEmpty()) {
            children.get(children.size() - 1).print(prefix + (isTail ? "    " : "|   "), true);
        }
    }
}