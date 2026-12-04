package mindovermarket;

import javax.swing.*;                     // windows, buttons, tables (Swing)
import javax.swing.border.AbstractBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel; // holds the rows shown in a table
import javax.swing.table.JTableHeader;
import java.awt.*;                        // layouts, fonts, colors
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;                    // I name this one because java.awt also has a List

// the window: it collects input, calls the manager, and displays the answers
public class MindOverMarketGUI extends JFrame { // "extends JFrame" means this class IS a window

    //the pink theme
    private static final Color PINK_BG = new Color(255, 228, 238);      // window background
    private static final Color PINK_LIGHT = new Color(255, 245, 249);   // tables, lists, text areas
    private static final Color PINK_ACCENT = new Color(240, 98, 146);   // buttons, borders, headers
    private static final Color PINK_DARK = new Color(194, 24, 91);      // pressed buttons, text accents
    private static final Color PINK_HOVER = new Color(244, 126, 166);   // button when mouse is over it
    private static final Color PINK_SELECT = new Color(248, 187, 208);  // selected rows
    private static final Color TEXT = new Color(74, 20, 44);            // dark berry text
    private static final int ROUND = 18;                                // corner roundness in pixels

    static { applyTheme(); } // runs before any component

    // sets the default colors that Swing uses for every new component
    private static void applyTheme() {
        try {                                               // Metal obeys our colors on every operating system
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignored) {
            // if this fails the default look is used
        }
        String[] backgrounds = {"Panel", "OptionPane", "TabbedPane", "ScrollPane", "Viewport", "CheckBox",
                "MenuBar", "Menu", "MenuItem", "PopupMenu", "ComboBox", "Button", "SplitPane"};
        for (String name : backgrounds) {
            UIManager.put(name + ".background", PINK_BG);
        }
        String[] lights = {"TextField", "TextArea", "Table", "List", "ComboBox"};
        for (String name : lights) {
            UIManager.put(name + ".background", PINK_LIGHT);
        }
        String[] texts = {"Label", "CheckBox", "Menu", "MenuItem", "TextField", "TextArea", "Table", "List",
                "ComboBox", "OptionPane.messageForeground", "TabbedPane"};
        for (String name : texts) {
            UIManager.put(name + (name.contains(".") ? "" : ".foreground"), TEXT);
        }
        UIManager.put("OptionPane.messageForeground", TEXT);
        UIManager.put("TabbedPane.selected", PINK_LIGHT);           // the open tab
        UIManager.put("TabbedPane.contentAreaColor", PINK_BG);
        UIManager.put("TabbedPane.borderHightlightColor", PINK_ACCENT);
        UIManager.put("TabbedPane.light", PINK_BG);
        UIManager.put("TabbedPane.focus", PINK_BG);
        UIManager.put("Button.select", PINK_SELECT);
        UIManager.put("Button.focus", PINK_SELECT);
        UIManager.put("ComboBox.selectionBackground", PINK_SELECT);
        UIManager.put("ComboBox.selectionForeground", TEXT);
        UIManager.put("MenuItem.selectionBackground", PINK_SELECT);
        UIManager.put("MenuItem.selectionForeground", TEXT);
        UIManager.put("Menu.selectionBackground", PINK_SELECT);
        UIManager.put("Menu.selectionForeground", TEXT);
        UIManager.put("TextField.selectionBackground", PINK_SELECT);
        UIManager.put("TextField.selectionForeground", TEXT);
        UIManager.put("TextArea.selectionBackground", PINK_SELECT);
        UIManager.put("TextArea.selectionForeground", TEXT);
        UIManager.put("Table.selectionBackground", PINK_SELECT);
        UIManager.put("Table.selectionForeground", TEXT);
        UIManager.put("List.selectionBackground", PINK_SELECT);
        UIManager.put("List.selectionForeground", TEXT);
        UIManager.put("ScrollBar.thumb", PINK_ACCENT);              // scroll bars in pink too
        UIManager.put("ScrollBar.track", PINK_BG);
        UIManager.put("ScrollBar.thumbHighlight", PINK_HOVER);
        UIManager.put("ScrollBar.thumbShadow", PINK_DARK);
    }

    private final TransactionManager manager;               // the brain
    private final Path saveFile = Path.of("journal.txt");   // where Save and Load keep the data
    private final JTabbedPane tabs = new JTabbedPane();     // one tab per screen

    // Record Trade screen inputs
    private final JTextField tickerField = new RoundField(20);
    private final JComboBox<TradeType> typeBox = new JComboBox<>(TradeType.values()); // drop-down
    private final JTextField dateField = new RoundField(LocalDate.now().toString(), 20); // today by default
    private final JTextField sharesField = new RoundField(20);
    private final JTextField priceField = new RoundField(20);
    private final JComboBox<Emotion> emotionBox = new JComboBox<>(Emotion.values());
    private final JTextArea reasonArea = new JTextArea(4, 20);

    // Transactions screen
    private final DefaultTableModel tradeModel = readOnlyModel("Date", "Ticker", "Type", "Shares",
            "Price", "Amount", "Emotion", "Outcome", "Reason");
    private final JTable tradeTable = new JTable(tradeModel);
    private final JComboBox<String> sortBox = new JComboBox<>(new String[]{"Date", "Ticker", "Amount"});
    private final JCheckBox ascendingBox = new JCheckBox("Ascending", true);
    private List<Transaction> shown; // the trades in the same order as the table rows

    // Amount Search screen
    private final JTextField minField = new RoundField("0", 8);
    private final JTextField maxField = new RoundField("10000", 8);
    private final DefaultTableModel searchModel = readOnlyModel("Amount", "Date", "Ticker", "Type", "Emotion", "Outcome");
    private final JLabel searchLabel = new JLabel("Enter a range and press Search.");

    // Stock Summary, Patterns, Reminders and History screens
    private final JComboBox<String> stockBox = new JComboBox<>();
    private final JTextArea summaryArea = textArea();
    private final DefaultTableModel patternModel = readOnlyModel("Emotion", "Trades", "Good", "Bad", "Pending", "Success Rate");
    private final JTextField reminderTicker = new RoundField(6);
    private final JTextField reminderNote = new RoundField(24);
    private final JLabel nextLabel = new JLabel();
    private final DefaultListModel<String> reminderModel = new DefaultListModel<>();
    private final DefaultListModel<String> historyModel = new DefaultListModel<>();

    public MindOverMarketGUI(TransactionManager manager) {  // constructor builds the window
        super("Mind Over Market: Investor Decision Tracker - Team Adieu"); // window title
        this.manager = manager;                             // remember the brain
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);     // closing the window ends the program
        setSize(950, 580);                                  // width and height in pixels
        setLocationRelativeTo(null);                        // center on the screen
        getContentPane().setBackground(PINK_BG);            // pink behind everything
        setJMenuBar(buildMenu());                           // add the top menu
        styleTable(tradeTable);                             // pink table with rounded header look
        tabs.setBackground(PINK_BG);
        tabs.setFont(tabs.getFont().deriveFont(Font.BOLD));
        tabs.addTab("Record Trade", buildEntryScreen());    // add each screen as a tab
        tabs.addTab("Transactions", buildTableScreen());
        tabs.addTab("Amount Search", buildSearchScreen());
        tabs.addTab("Stock Summary", buildSummaryScreen());
        tabs.addTab("Emotion Patterns", scroll(styleTable(new JTable(patternModel))));
        tabs.addTab("Reminders", buildReminderScreen());
        tabs.addTab("Activity History", scroll(styleList(new JList<>(historyModel))));
        add(tabs);                                          // put the tabs inside the window
        ascendingBox.setOpaque(false);                      // let the pink show through
        refresh();                                          // fill every screen with current data
    }

    // menu bar with File and Help menus
    private JMenuBar buildMenu() {
        JMenuBar bar = new JMenuBar();
        bar.setBackground(PINK_ACCENT);                     // a stronger pink strip on top
        JMenu file = new JMenu("File");
        file.add(menuItem("Save Journal", this::saveJournal));   // this::name = "run this method"
        file.add(menuItem("Load Journal", this::loadJournal));
        file.add(menuItem("Load Sample Data", this::loadSample));
        file.addSeparator();                                     // a dividing line
        file.add(menuItem("Exit", () -> System.exit(0)));        // close the program
        JMenu help = new JMenu("Help");
        help.add(menuItem("About", () -> message("Mind Over Market\nTrack how your emotions\naffect "
                + "your investment decisions.\nThis is not financial advice.")));
        for (JMenu menu : new JMenu[]{file, help}) {
            menu.setForeground(Color.WHITE);                // white words on the pink strip
            menu.setFont(menu.getFont().deriveFont(Font.BOLD));
            bar.add(menu);
        }
        return bar;
    }

    // screen 1: the data entry form
    private JPanel buildEntryScreen() {
        JPanel form = new JPanel(new GridBagLayout());      // grid layout for label + input rows
        form.setBorder(new EmptyBorder(10, 10, 10, 10));
        addRow(form, 0, "Stock ticker (e.g. AAPL):", tickerField);
        addRow(form, 1, "Buy or sell:", typeBox);
        addRow(form, 2, "Date (YYYY-MM-DD):", dateField);
        addRow(form, 3, "Number of shares:", sharesField);
        addRow(form, 4, "Price per share ($):", priceField);
        addRow(form, 5, "How did you feel?", emotionBox);
        reasonArea.setLineWrap(true);                       // wrap long sentences
        reasonArea.setWrapStyleWord(true);                  // wrap between words
        reasonArea.setBorder(new EmptyBorder(4, 6, 4, 6));  // breathing room inside the box
        addRow(form, 6, "Why did you decide this?", scroll(reasonArea));
        addRow(form, 7, "", button("Save Transaction", this::recordTrade));
        return form;
    }

    // screen 2: the table with sorting, reviewing and undo
    private JPanel buildTableScreen() {
        JPanel top = new JPanel();                          // sorting controls
        top.add(new JLabel("Sort by:"));
        top.add(sortBox);
        top.add(ascendingBox);
        top.add(button("Merge Sort", this::refresh));       // refresh re-sorts with the chosen options
        JPanel bottom = new JPanel();// action buttons
        bottom.add(button("Mark Good", () -> review(Outcome.GOOD)));
        bottom.add(button("Mark Bad", () -> review(Outcome.BAD)));
        bottom.add(button("Mark Pending", () -> review(Outcome.PENDING)));
        bottom.add(button("Undo Last Entry", this::undo));
        tradeTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION); // one row at a time
        tradeTable.getColumnModel().getColumn(8).setPreferredWidth(220);  // wider Reason column
        return screen(top, scroll(tradeTable), bottom);
    }

    // screen 3: search by amount using the Binary Search Tree
    private JPanel buildSearchScreen() {
        JPanel top = new JPanel();
        top.add(new JLabel("Minimum $"));
        top.add(minField);
        top.add(new JLabel("Maximum $"));
        top.add(maxField);
        top.add(button("Search", this::search));
        return screen(top, scroll(styleTable(new JTable(searchModel))), searchLabel);
    }

    // screen 4: per-stock summary using the HashMap
    private JPanel buildSummaryScreen() {
        JPanel top = new JPanel();
        top.add(new JLabel("Choose a stock:"));
        top.add(stockBox);
        top.add(button("Show Summary", this::showSummary));
        return screen(top, scroll(summaryArea), new JPanel());
    }

    // screen 6: reminders using the Queue
    private JPanel buildReminderScreen() {
        JPanel top = new JPanel();
        top.add(new JLabel("Ticker:"));
        top.add(reminderTicker);
        top.add(new JLabel("Note:"));
        top.add(reminderNote);
        top.add(button("Add Reminder", this::addReminder));
        JPanel bottom = new JPanel();
        bottom.add(nextLabel);
        bottom.add(button("Complete Next", this::completeReminder));
        return screen(top, scroll(styleList(new JList<>(reminderModel))), bottom);
    }

    // read the form, check it, and save the trade
    private void recordTrade() {
        String ticker = tickerField.getText().trim();       // get what the user typed
        String reason = reasonArea.getText().trim();
        if (!ticker.matches("[A-Za-z]{1,5}")) {             // 1 to 5 letters only
            message("Ticker must be 1 to 5 letters.");
            return;                                         // stop so bad data is not saved
        }
        if (reason.isEmpty()) {
            message("Please explain why you made this decision.");
            return;
        }
        try {                                               // converting text can fail
            LocalDate date = LocalDate.parse(dateField.getText().trim());
            double shares = positiveNumber(sharesField.getText());
            double price = positiveNumber(priceField.getText());
            if (date.isAfter(LocalDate.now())) {            // a trade cannot happen in the future
                message("The date cannot be in the future.");
                return;
            }
            manager.addTransaction(new Transaction(ticker, (TradeType) typeBox.getSelectedItem(),
                    date, shares, price, (Emotion) emotionBox.getSelectedItem(), reason));
            tickerField.setText("");                        // clear the form for the next entry
            sharesField.setText("");
            priceField.setText("");
            reasonArea.setText("");
            refresh();                                      // update all screens
            message("Transaction saved.");
        } catch (DateTimeParseException e) {                // the date was typed wrong
            message("Date must look like 2026-12-03.");
        } catch (NumberFormatException e) {                 // not a valid positive number
            message("Shares and price must be numbers greater than 0.");
        }
    }

    // turn text into a number and reject zero, negatives, infinity and "NaN"
    private double positiveNumber(String text) {
        double value = Double.parseDouble(text.trim());
        if (!(value > 0) || Double.isInfinite(value)) {
            throw new NumberFormatException("not positive");
        }
        return value;
    }

    // mark the selected row as good, bad or pending
    private void review(Outcome outcome) {
        int row = tradeTable.getSelectedRow();              // -1 means nothing is selected
        if (row < 0) {
            message("Select a transaction in the table first.");
            return;
        }
        manager.reviewTransaction(shown.get(row), outcome); // the row number matches our sorted list
        refresh();
    }

    // undo the newest entry after asking the user to confirm
    private void undo() {
        int answer = JOptionPane.showConfirmDialog(this, "Remove your most recent entry?",
                "Confirm Undo", JOptionPane.YES_NO_OPTION);
        if (answer != JOptionPane.YES_OPTION) {             // user said no
            return;
        }
        Transaction removed = manager.undoLast();           // pop from the stack
        refresh();
        message(removed == null ? "Nothing to undo." : "Removed: " + removed);
    }

    // run a range search in the tree and show the matches
    private void search() {
        try {
            double min = Double.parseDouble(minField.getText().trim());
            double max = Double.parseDouble(maxField.getText().trim());
            if (min > max) {
                message("Minimum cannot be larger than maximum.");
                return;
            }
            List<Transaction> found = manager.searchByAmount(min, max);
            searchModel.setRowCount(0);                     // clear old results
            for (Transaction t : found) {                   // add one row per match
                searchModel.addRow(new Object[]{money(t.getAmount()), t.getDate(), t.getTicker(),
                        t.getType(), t.getEmotion(), t.getOutcome()});
            }
            searchLabel.setText("Found " + found.size() + " transaction(s). Tree height: " + manager.treeHeight());
        } catch (NumberFormatException e) {
            message("Please enter numbers for the range.");
        }
    }

    // show the HashMap summary for the chosen stock
    private void showSummary() {
        String ticker = (String) stockBox.getSelectedItem();
        summaryArea.setText(ticker == null ? "Record a transaction first." : manager.stockSummary(ticker));
    }

    // add a reminder to the queue
    private void addReminder() {
        if (!reminderTicker.getText().trim().matches("[A-Za-z]{1,5}") || reminderNote.getText().trim().isEmpty()) {
            message("Enter a ticker (1 to 5 letters) and a note.");
            return;
        }
        manager.addReminder(new Reminder(reminderTicker.getText(), reminderNote.getText()));
        reminderTicker.setText("");
        reminderNote.setText("");
        refresh();
    }

    // complete the reminder at the front of the queue
    private void completeReminder() {
        Reminder done = manager.completeNextReminder();
        refresh();
        message(done == null ? "No reminders waiting." : "Completed: " + done);
    }

    private void saveJournal() {
        try {
            DataStore.save(manager, saveFile);
            message("Journal saved to " + saveFile);
        } catch (IOException e) {                           // for example, no permission
            message("Could not save: " + e.getMessage());
        }
    }

    private void loadJournal() {
        if (!Files.exists(saveFile)) {                      // nothing has been saved yet
            message("No saved journal was found.");
            return;
        }
        try {
            DataStore.load(manager, saveFile);
            refresh();
            message("Journal loaded.");
        } catch (IOException | RuntimeException e) {        // unreadable or damaged file
            message("Could not load the journal: " + e.getMessage());
        }
    }

    private void loadSample() {
        SampleData.load(manager);
        refresh();
        message("Sample data added.");
    }

    // redraw every screen from the data in the manager
    private void refresh() {
        shown = manager.sortedBy((String) sortBox.getSelectedItem(), ascendingBox.isSelected());
        tradeModel.setRowCount(0);                          // clear the table
        for (Transaction t : shown) {
            tradeModel.addRow(new Object[]{t.getDate(), t.getTicker(), t.getType(), t.getShares(),
                    money(t.getPrice()), money(t.getAmount()), t.getEmotion(), t.getOutcome(), t.getReason()});
        }
        patternModel.setRowCount(0);
        List<Transaction> all = manager.getTransactions();
        for (Emotion e : Emotion.values()) {                // one row per emotion
            int[] c = TransactionManager.countEmotion(all, e);
            patternModel.addRow(new Object[]{e, c[0], c[1], c[2], c[3], TransactionManager.successRate(c[1], c[2])});
        }
        stockBox.removeAllItems();                          // refill the stock drop-down
        for (String ticker : manager.getTickers()) {
            stockBox.addItem(ticker);
        }
        searchModel.setRowCount(0);                         // old search results may be outdated
        searchLabel.setText("Enter a range and press Search.");
        summaryArea.setText("");
        reminderModel.clear();
        for (Reminder r : manager.getReminders()) {         // front of the queue is listed first
            reminderModel.addElement(r.toString());
        }
        Reminder next = manager.peekReminder();
        nextLabel.setText(next == null ? "No reminders waiting." : "Next up: " + next);
        historyModel.clear();
        for (String line : manager.getHistory()) {          // oldest activity first
            historyModel.addElement(line);
        }
    }

    // ----- small helpers so I do not repeat the same code -----
    private JButton button(String text, Runnable action) {
        JButton b = new RoundButton(text);                  // a pill-shaped pink button
        b.addActionListener(event -> action.run());         // run the method when clicked
        return b;
    }

    private JMenuItem menuItem(String text, Runnable action) {
        JMenuItem item = new JMenuItem(text);
        item.addActionListener(event -> action.run());
        return item;
    }

    private void addRow(JPanel panel, int row, String label, JComponent input) {
        GridBagConstraints c = new GridBagConstraints();    // describes where a component goes
        c.gridy = row;                                      // which row
        c.insets = new Insets(5, 8, 5, 8);                  // spacing around it
        c.anchor = GridBagConstraints.WEST;                 // line up on the left
        c.fill = GridBagConstraints.HORIZONTAL;             // stretch to the column width
        c.gridx = 0;                                        // column 0 = label
        panel.add(new JLabel(label), c);
        c.gridx = 1;                                        // column 1 = input
        panel.add(input, c);
    }

    private JPanel screen(JComponent top, JComponent center, JComponent bottom) {
        JPanel panel = new JPanel(new BorderLayout(8, 8));  // top, middle and bottom areas
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));   // space around the edge of the screen
        panel.add(top, BorderLayout.NORTH);
        panel.add(center, BorderLayout.CENTER);
        panel.add(bottom, BorderLayout.SOUTH);
        return panel;
    }

    // wrap something in a scroll pane with a rounded pink outline
    private static JScrollPane scroll(Component view) {
        JScrollPane pane = new JScrollPane(view);
        pane.setBorder(BorderFactory.createCompoundBorder(
                new RoundBorder(PINK_ACCENT, ROUND), new EmptyBorder(2, 2, 2, 2)));
        pane.getViewport().setBackground(PINK_LIGHT);
        return pane;
    }

    // soft pink table: light grid, pink header, taller rows
    private static JTable styleTable(JTable table) {
        table.setBackground(PINK_LIGHT);
        table.setForeground(TEXT);
        table.setGridColor(PINK_SELECT);
        table.setRowHeight(26);
        table.setSelectionBackground(PINK_SELECT);
        table.setSelectionForeground(TEXT);
        table.setFillsViewportHeight(true);                 // pink even when there are few rows
        JTableHeader header = table.getTableHeader();
        header.setBackground(PINK_ACCENT);
        header.setForeground(Color.WHITE);
        header.setFont(header.getFont().deriveFont(Font.BOLD));
        return table;
    }

    private static JList<String> styleList(JList<String> list) {
        list.setBackground(PINK_LIGHT);
        list.setForeground(TEXT);
        list.setSelectionBackground(PINK_SELECT);
        list.setSelectionForeground(TEXT);
        list.setFixedCellHeight(24);
        return list;
    }

    private static DefaultTableModel readOnlyModel(String... columns) {
        return new DefaultTableModel(columns, 0) {          // start with zero rows
            @Override
            public boolean isCellEditable(int row, int column) { return false; } // no typing in cells
        };
    }

    private static JTextArea textArea() {
        JTextArea area = new JTextArea();
        area.setEditable(false);                            // display only
        area.setBackground(PINK_LIGHT);
        area.setBorder(new EmptyBorder(6, 8, 6, 8));
        area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13)); // keeps columns lined up
        return area;
    }

    private String money(double value) { return String.format("$%.2f", value); }

    private void message(String text) { JOptionPane.showMessageDialog(this, text); } // pop-up box

    // ----- custom rounded components -----

    // a button drawn as a pink pill that darkens when pressed
    private static class RoundButton extends JButton {
        RoundButton(String text) {
            super(text);
            setContentAreaFilled(false);                    // we paint the background ourselves
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setRolloverEnabled(true);
            setForeground(Color.WHITE);
            setFont(getFont().deriveFont(Font.BOLD));
            setBorder(new EmptyBorder(8, 18, 8, 18));       // padding inside the button
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON); // smooth edges
            if (getModel().isPressed()) {
                g2.setColor(PINK_DARK);
            } else if (getModel().isRollover()) {
                g2.setColor(PINK_HOVER);
            } else {
                g2.setColor(PINK_ACCENT);
            }
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, ROUND + 8, ROUND + 8);
            g2.dispose();
            super.paintComponent(g);                        // draws the text on top
        }
    }

    // a text field with rounded corners and a pink outline
    private static class RoundField extends JTextField {
        RoundField(int columns) {
            super(columns);
            setup();
        }

        RoundField(String text, int columns) {
            super(text, columns);
            setup();
        }

        private void setup() {
            setOpaque(false);                               // so the square corners are not painted
            setBorder(BorderFactory.createCompoundBorder(
                    new RoundBorder(PINK_ACCENT, ROUND), new EmptyBorder(3, 8, 3, 8)));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(PINK_LIGHT);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, ROUND, ROUND);
            g2.dispose();
            super.paintComponent(g);                        // draws the text and cursor
        }
    }

    // a thin rounded outline used around fields and scroll panes
    private static class RoundBorder extends AbstractBorder {
        private final Color color;
        private final int radius;

        RoundBorder(Color color, int radius) {
            this.color = color;
            this.radius = radius;
        }

        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.setStroke(new BasicStroke(2f));
            g2.drawRoundRect(x + 1, y + 1, w - 3, h - 3, radius, radius);
            g2.dispose();
        }

        @Override
        public Insets getBorderInsets(Component c) {
            int pad = radius / 3 + 2;                       // keep content away from the curved corners
            return new Insets(pad, pad, pad, pad);
        }
    }
}