package mindovermarket;

import java.util.ArrayList; // used to collect the search results
import java.util.List;      // the general "list" type

// Binary Search Tree that organizes transactions by dollar amount.
// Rule: smaller amounts go LEFT, equal or larger amounts go RIGHT.
public class TransactionBST {

    // a Node is one spot in the tree: it holds data and up to two children
    private static class Node {
        Transaction data; // the transaction stored here
        Node left;        // subtree with smaller amounts
        Node right;       // subtree with equal or larger amounts
        Node(Transaction data) { this.data = data; } // new nodes start with no children
    }

    private Node root; // the top of the tree (null means the tree is empty)

    // public method: other classes call this to add a transaction
    public void insert(Transaction t) {
        root = insert(root, t); // start at the top and save the (possibly new) root
    }

    // private recursive helper: walks down until it finds an empty spot
    private Node insert(Node current, Transaction t) {
        if (current == null) {            // base case: we found an empty spot
            return new Node(t);           // so put the new node here
        }
        if (t.getAmount() < current.data.getAmount()) { // smaller amount
            current.left = insert(current.left, t);     // goes into the left side
        } else {                                        // equal or bigger amount
            current.right = insert(current.right, t);   // goes into the right side
        }
        return current;                   // return this node so the links stay connected
    }

    // erase the whole tree (used before rebuilding after an undo)
    public void clear() {
        root = null; // with no root, Java automatically frees all the nodes
    }

    // return every transaction with min <= amount <= max, smallest first
    public List<Transaction> searchRange(double min, double max) {
        List<Transaction> results = new ArrayList<>(); // empty list to fill
        searchRange(root, min, max, results);          // start searching at the top
        return results;                                // hand back what we found
    }

    // recursive in-order traversal that skips branches that cannot contain a match
    private void searchRange(Node current, double min, double max, List<Transaction> results) {
        if (current == null) {  // base case: nothing here
            return;
        }
        double amount = current.data.getAmount(); // the value at this node
        if (amount > min) {     // only then can the left side hold values >= min
            searchRange(current.left, min, max, results);
        }
        if (amount >= min && amount <= max) {     // this node itself is in range
            results.add(current.data);            // so keep it
        }
        if (amount <= max) {    // only then can the right side hold values <= max
            searchRange(current.right, min, max, results);
        }
    }

    // height = number of levels, shown on screen to describe the tree's shape
    public int height() {
        return height(root);
    }

    private int height(Node current) {
        if (current == null) { // an empty tree has no levels
            return 0;
        }
        // one level for this node plus the taller of its two sides
        return 1 + Math.max(height(current.left), height(current.right));
    }
}
