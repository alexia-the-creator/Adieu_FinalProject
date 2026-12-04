package mindovermarket;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;
import java.util.ArrayDeque;
import java.util.Stack;

// the "brain" of the program: it owns every data structure and all the rules.
// The window never touches the structures directly, it asks this class.
public class TransactionManager {

    // ARRAYLIST: every transaction, in the order entered (fast access by row number)
    private final ArrayList<Transaction> transactions = new ArrayList<>();

    // LINKED LIST: running history of activity (cheap to keep adding to the end)
    private final LinkedList<String> history = new LinkedList<>();

    // STACK: last in, first out, so undo removes the newest entry first
    private final Stack<Transaction> undoStack = new Stack<>();

    // QUEUE: first in, first out, so the oldest reminder is handled first
    private final Queue<Reminder> reminders = new ArrayDeque<>();

    // HASHMAP: key = ticker, value = all transactions for that stock (fast lookup)
    private final HashMap<String, ArrayList<Transaction>> byTicker = new HashMap<>();

    // BINARY SEARCH TREE: transactions organized by dollar amount
    private final TransactionBST amountTree = new TransactionBST();

    // record a new trade in every structure that needs it
    public void addTransaction(Transaction t) {
        store(t);                           // ArrayList + HashMap + tree
        undoStack.push(t);                  // put it on top of the undo stack
        history.addLast("Recorded: " + t);  // note it at the end of the history
    }

    // shared helper so adding a trade is written in only one place
    private void store(Transaction t) {
        transactions.add(t);                // add to the end of the ArrayList
        // if this ticker is new, create its list first; then add the trade to that list
        byTicker.computeIfAbsent(t.getTicker(), key -> new ArrayList<>()).add(t);
        amountTree.insert(t);               // place it in the tree by amount
    }

    // remove the most recently entered trade; returns null if there is nothing to undo
    public Transaction undoLast() {
        if (undoStack.isEmpty()) {          // popping an empty stack would crash
            return null;
        }
        Transaction last = undoStack.pop(); // take the top item off the stack
        transactions.remove(last);          // remove it from the ArrayList
        ArrayList<Transaction> list = byTicker.get(last.getTicker()); // that stock's list
        list.remove(last);                  // remove it from the stock's list
        if (list.isEmpty()) {               // no trades left for this stock
            byTicker.remove(last.getTicker()); // so remove the key too
        }
        rebuildTree();                      // simplest safe way to remove it from the tree
        history.addLast("Undid: " + last);  // history keeps a record of the undo
        return last;                        // tell the window what was removed
    }

    // clear the tree and insert the remaining trades again
    private void rebuildTree() {
        amountTree.clear();
        for (int i = 0; i < transactions.size(); i++) { // go through every remaining trade
            amountTree.insert(transactions.get(i));
        }
    }

    // the investor reviews an older decision and marks it GOOD, BAD or PENDING
    public void reviewTransaction(Transaction t, Outcome outcome) {
        t.setOutcome(outcome);                               // update the object itself
        history.addLast("Reviewed as " + outcome + ": " + t); // log the review
    }

    // add a reminder to the back of the line
    public void addReminder(Reminder r) {
        reminders.offer(r);                      // offer = join the end of the queue
        history.addLast("Reminder added: " + r);
    }

    // finish the reminder at the front of the line; returns null if the queue is empty
    public Reminder completeNextReminder() {
        Reminder next = reminders.poll();        // poll = remove and return the front item
        if (next != null) {
            history.addLast("Check-in completed: " + next);
        }
        return next;
    }

    // merge sort the trades by "Date", "Ticker" or "Amount"
    public List<Transaction> sortedBy(String field, boolean ascending) {
        Comparator<Transaction> order;           // the rule used for comparing
        if (field.equals("Ticker")) {
            order = Comparator.comparing(Transaction::getTicker);       // A to Z
        } else if (field.equals("Amount")) {
            order = Comparator.comparingDouble(Transaction::getAmount); // low to high
        } else {
            order = Comparator.comparing(Transaction::getDate);         // old to new
        }
        if (!ascending) {                        // the user asked for the opposite order
            order = order.reversed();
        }
        return MergeSorter.sort(transactions, order);
    }

    // use the tree to find trades within a dollar range
    public List<Transaction> searchByAmount(double min, double max) {
        return amountTree.searchRange(min, max);
    }

    // count results for one emotion in a list: [total, good, bad, pending]
    public static int[] countEmotion(List<Transaction> list, Emotion emotion) {
        int[] counts = new int[4];               // ARRAY with four counters, all start at 0
        for (int i = 0; i < list.size(); i++) {  // look at every trade
            Transaction t = list.get(i);
            if (t.getEmotion() == emotion) {     // only count the emotion we asked about
                counts[0]++;                     // total
                if (t.getOutcome() == Outcome.GOOD) {
                    counts[1]++;                 // good
                } else if (t.getOutcome() == Outcome.BAD) {
                    counts[2]++;                 // bad
                } else {
                    counts[3]++;                 // pending
                }
            }
        }
        return counts;
    }

    // percentage of REVIEWED trades that were good, or "n/a" if none are reviewed
    public static String successRate(int good, int bad) {
        if (good + bad == 0) {                   // avoid dividing by zero
            return "n/a";
        }
        return Math.round(100.0 * good / (good + bad)) + "%";
    }

    // build the text summary for one stock using the HashMap
    public String stockSummary(String ticker) {
        ArrayList<Transaction> list = byTicker.get(ticker.trim().toUpperCase()); // direct lookup
        if (list == null) {                      // the key does not exist
            return "No transactions found for that ticker.";
        }
        StringBuilder text = new StringBuilder(); // efficient way to build a long String
        text.append("Stock: ").append(ticker.trim().toUpperCase()).append("\n");
        text.append("Transactions: ").append(list.size()).append("\n\nHistory:\n");
        for (int i = 0; i < list.size(); i++) {   // list each trade for this stock
            Transaction t = list.get(i);
            text.append("  ").append(t).append(" -> ").append(t.getOutcome()).append("\n");
        }
        text.append("\nEmotional pattern:\n");
        for (Emotion e : Emotion.values()) {      // check every possible emotion
            int[] c = countEmotion(list, e);
            if (c[0] > 0) {                       // only show emotions that happened
                text.append(String.format("  %-10s trades: %d, good: %d, bad: %d, pending: %d%n",
                        e, c[0], c[1], c[2], c[3]));
            }
        }
        return text.toString();
    }

    // all tickers in alphabetical order (a HashMap has no order of its own)
    public List<String> getTickers() {
        List<String> tickers = new ArrayList<>(byTicker.keySet()); // copy the keys
        tickers.sort(null);                       // null = normal alphabetical order
        return tickers;
    }

    // the methods below return COPIES so outside code cannot change our data
    public List<Transaction> getTransactions() { return new ArrayList<>(transactions); }
    public List<String> getHistory()           { return new ArrayList<>(history); }
    public List<Reminder> getReminders()       { return new ArrayList<>(reminders); }
    public Reminder peekReminder()             { return reminders.peek(); } // look without removing
    public int treeHeight()                    { return amountTree.height(); }

    // used when loading a saved file: restore data without writing new history lines
    public void restoreTransaction(Transaction t) { store(t); undoStack.push(t); }
    public void restoreReminder(Reminder r)       { reminders.offer(r); }
    public void restoreHistory(String line)       { history.addLast(line); }

    // empty everything (used before loading)
    public void clearAll() {
        transactions.clear();
        history.clear();
        undoStack.clear();
        reminders.clear();
        byTicker.clear();
        amountTree.clear();
    }
}