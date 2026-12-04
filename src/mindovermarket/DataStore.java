package mindovermarket;

import java.io.IOException;       // error type for file problems
import java.nio.file.Files;       // helper methods for reading and writing files
import java.nio.file.Path;        // the location of a file
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

// saves and loads the journal, so the investor can review decisions on a later day
public class DataStore {

    // write one line per item; the first letter says what kind of line it is
    public static void save(TransactionManager manager, Path file) throws IOException {
        List<String> lines = new ArrayList<>();               // the lines of the file
        for (Transaction t : manager.getTransactions()) {     // T = transaction
            lines.add(String.join("\t", "T", t.getTicker(), t.getType().name(),
                    t.getDate().toString(), String.valueOf(t.getShares()),
                    String.valueOf(t.getPrice()), t.getEmotion().name(),
                    t.getOutcome().name(), clean(t.getReason()))); // tabs separate the values
        }
        for (Reminder r : manager.getReminders()) {           // R = reminder, saved front first
            lines.add(String.join("\t", "R", r.getTicker(), clean(r.getNote())));
        }
        for (String h : manager.getHistory()) {               // H = history line
            lines.add("H\t" + clean(h));
        }
        Files.write(file, lines);                             // write everything at once
    }

    // read the file back and rebuild all the data structures
    public static void load(TransactionManager manager, Path file) throws IOException {
        List<String> lines = Files.readAllLines(file);        // read the whole file
        manager.clearAll();                                   // start from an empty journal
        for (String line : lines) {
            String[] p = line.split("\t", -1);                // ARRAY of the line's parts
            if (p[0].equals("T")) {
                Transaction t = new Transaction(p[1], TradeType.valueOf(p[2]), LocalDate.parse(p[3]),
                        Double.parseDouble(p[4]), Double.parseDouble(p[5]),
                        Emotion.valueOf(p[6]), p[8]);         // turn text back into real values
                t.setOutcome(Outcome.valueOf(p[7]));          // restore the review result
                manager.restoreTransaction(t);
            } else if (p[0].equals("R")) {
                manager.restoreReminder(new Reminder(p[1], p[2]));
            } else if (p[0].equals("H")) {
                manager.restoreHistory(p[1]);
            }
        }
    }

    // remove tabs and line breaks so they cannot break our file format
    private static String clean(String text) {
        return text.replace('\t', ' ').replace('\n', ' ').replace('\r', ' ');
    }
}