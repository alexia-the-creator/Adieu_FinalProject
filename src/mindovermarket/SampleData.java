package mindovermarket;

import java.time.LocalDate;

// made-up practice trades so we can demo the program quickly (not real market data)
public class SampleData {

    public static void load(TransactionManager m) {
        add(m, "AAPL", TradeType.BUY,  "2026-09-08", 10, 200, Emotion.CALM,      "Researched earnings",        Outcome.GOOD);
        add(m, "TSLA", TradeType.BUY,  "2026-09-15",  5, 300, Emotion.FOMO,      "Everyone online was buying", Outcome.BAD);
        add(m, "NVDA", TradeType.BUY,  "2026-09-22",  8, 150, Emotion.CONFIDENT, "Long term plan",             Outcome.GOOD);
        add(m, "TSLA", TradeType.SELL, "2026-10-02",  5, 260, Emotion.REGRETFUL,   "Price dropped, panicked",    Outcome.BAD);
        add(m, "AAPL", TradeType.BUY,  "2026-10-20",  4, 210, Emotion.CALM,      "Added on schedule",          Outcome.GOOD);
        add(m, "NVDA", TradeType.SELL, "2026-11-05",  3, 180, Emotion.EXCITED,   "Quick profit after a jump",  Outcome.PENDING);
        m.addReminder(new Reminder("TSLA", "Re-read my reason for selling"));
        m.addReminder(new Reminder("NVDA", "Review the November sale"));
    }

    // helper that builds one trade, records it, and optionally reviews it
    private static void add(TransactionManager m, String ticker, TradeType type, String date,
                            double shares, double price, Emotion emotion, String reason, Outcome outcome) {
        Transaction t = new Transaction(ticker, type, LocalDate.parse(date), shares, price, emotion, reason);
        m.addTransaction(t);
        if (outcome != Outcome.PENDING) { // only review the ones that have a result
            m.reviewTransaction(t, outcome);
        }
    }
}
