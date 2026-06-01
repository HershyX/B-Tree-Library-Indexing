import java.util.*;

// B+ Tree Node
class BPlusNode {
    boolean isLeaf;
    ArrayList<Integer> keys;
    ArrayList<BPlusNode> children;

    // Leaf node chaining
    BPlusNode next;

    BPlusNode(boolean isLeaf) {
        this.isLeaf = isLeaf;
        keys = new ArrayList<>();
        children = new ArrayList<>();
        next = null;
    }
}

// B+ Tree Implementation
class BPlusTree {

    private static final int ORDER = 4;
    private BPlusNode root;

    public BPlusTree() {
        root = new BPlusNode(true);
    }

    // Search Book ID
    public boolean search(int key) {
        BPlusNode leaf = findLeaf(key);
        return leaf.keys.contains(key);
    }

    // Find appropriate leaf node
    private BPlusNode findLeaf(int key) {
        BPlusNode current = root;

        while (!current.isLeaf) {
            int i = 0;

            while (i < current.keys.size() &&
                    key >= current.keys.get(i))
                i++;

            current = current.children.get(i);
        }

        return current;
    }

    // Insert Book ID
    public void insert(int key) {

        BPlusNode leaf = findLeaf(key);

        if (leaf.keys.contains(key)) {
            System.out.println("Duplicate Book ID not allowed.");
            return;
        }

        int pos = Collections.binarySearch(leaf.keys, key);

        if (pos < 0)
            pos = -(pos + 1);

        leaf.keys.add(pos, key);

        if (leaf.keys.size() >= ORDER)
            splitLeaf(leaf);
    }

    // Split overflowing leaf node
    private void splitLeaf(BPlusNode leaf) {

        int mid = ORDER / 2;

        BPlusNode newLeaf = new BPlusNode(true);

        while (leaf.keys.size() > mid) {
            newLeaf.keys.add(leaf.keys.remove(mid));
        }

        // Maintain leaf chaining
        newLeaf.next = leaf.next;
        leaf.next = newLeaf;

        int promoteKey = newLeaf.keys.get(0);

        if (leaf == root) {

            BPlusNode newRoot = new BPlusNode(false);

            newRoot.keys.add(promoteKey);
            newRoot.children.add(leaf);
            newRoot.children.add(newLeaf);

            root = newRoot;
        } else {
            insertIntoParent(root, leaf, promoteKey, newLeaf);
        }

        System.out.println("Leaf Split Occurred.");
    }

    // Insert promoted key into parent
    private void insertIntoParent(BPlusNode current,
                                  BPlusNode child,
                                  int key,
                                  BPlusNode newChild) {

        if (current.isLeaf)
            return;

        for (int i = 0; i < current.children.size(); i++) {

            if (current.children.get(i) == child) {

                current.keys.add(i, key);
                current.children.add(i + 1, newChild);

                if (current.keys.size() >= ORDER)
                    splitInternal(current);

                return;
            }

            insertIntoParent(current.children.get(i),
                    child, key, newChild);
        }
    }

    // Split internal node
    private void splitInternal(BPlusNode node) {

        int mid = ORDER / 2;

        int promoteKey = node.keys.get(mid);

        BPlusNode newInternal = new BPlusNode(false);

        for (int i = mid + 1; i < node.keys.size();) {
            newInternal.keys.add(node.keys.remove(i));
        }

        for (int i = mid + 1; i < node.children.size();) {
            newInternal.children.add(node.children.remove(i));
        }

        node.keys.remove(mid);

        if (node == root) {

            BPlusNode newRoot = new BPlusNode(false);

            newRoot.keys.add(promoteKey);
            newRoot.children.add(node);
            newRoot.children.add(newInternal);

            root = newRoot;
        } else {
            insertIntoParent(root, node,
                    promoteKey, newInternal);
        }

        System.out.println("Internal Node Split Occurred.");
    }

    // Delete Book ID
    public void delete(int key) {

        BPlusNode leaf = findLeaf(key);

        if (!leaf.keys.remove(Integer.valueOf(key))) {
            System.out.println("Book ID not found.");
            return;
        }

        // Simplified deletion.
        // Full B+ Tree deletion would perform:
        // 1. Redistribution
        // 2. Merge
        // 3. Parent key updates

        System.out.println("Book ID deleted.");
    }

    // Range Query
    public void rangeQuery(int start, int end) {

        BPlusNode leaf = findLeaf(start);

        System.out.print("Books in Range: ");

        while (leaf != null) {

            for (int key : leaf.keys) {

                if (key >= start && key <= end)
                    System.out.print(key + " ");

                if (key > end) {
                    System.out.println();
                    return;
                }
            }

            leaf = leaf.next;
        }

        System.out.println();
    }

    // Display All Book IDs
    public void displayAll() {

        BPlusNode current = root;

        while (!current.isLeaf)
            current = current.children.get(0);

        System.out.print("Book IDs: ");

        while (current != null) {

            for (int key : current.keys)
                System.out.print(key + " ");

            current = current.next;
        }

        System.out.println();
    }
}

// Main Class
public class LibraryIndexManager {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);
        BPlusTree tree = new BPlusTree();

        while (true) {

            System.out.println("\n===== Library Book Database Indexing System =====");
            System.out.println("1. Insert Book ID");
            System.out.println("2. Delete Book ID");
            System.out.println("3. Search Book ID");
            System.out.println("4. Range Query");
            System.out.println("5. Display All Book IDs");
            System.out.println("6. Exit");
            System.out.print("Enter Choice: ");

            int choice = sc.nextInt();

            switch (choice) {

                case 1:
                    System.out.print("Enter Book ID: ");
                    int insertId = sc.nextInt();
                    tree.insert(insertId);
                    break;

                case 2:
                    System.out.print("Enter Book ID to Delete: ");
                    int deleteId = sc.nextInt();
                    tree.delete(deleteId);
                    break;

                case 3:
                    System.out.print("Enter Book ID to Search: ");
                    int searchId = sc.nextInt();

                    if (tree.search(searchId))
                        System.out.println("Book ID Found.");
                    else
                        System.out.println("Book ID Not Found.");

                    break;

                case 4:
                    System.out.print("Enter Start ID: ");
                    int start = sc.nextInt();

                    System.out.print("Enter End ID: ");
                    int end = sc.nextInt();

                    tree.rangeQuery(start, end);
                    break;

                case 5:
                    tree.displayAll();
                    break;

                case 6:
                    System.out.println("Exiting...");
                    sc.close();
                    System.exit(0);

                default:
                    System.out.println("Invalid Choice!");
            }
        }
    }
}