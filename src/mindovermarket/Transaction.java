package mindovermarket;

import java.time.LocalDate; //this it the java class for a calendar date (yr-month-day)

//one Transaction object is one buy or sell decision plus how the investor felt
public class Transaction {
    private final String ticker; //stock symbol such as AAPL, final means it never changes
    private final TradeType type; //BUY or SELL
    private final LocalDate date; //the day of the trade
    private final double shares; //how many shares were traded
    private final double price; //price of one share in dollars
    private final Emotion emotion; //how the investor felt at the moment
    private final String reason; //why the investor made the decision
    private Outcome outcome; //this is not final bc it gets updated during review

    //constructor: runs when we write "new Transaction(...)" and fills in every field
    public Transaction(String ticker, TradeType type, LocalDate date, double shares, double price, Emotion emotion, String reason){
        this.ticker = ticker.trim().toUpperCase(); //remove spaces and capitalize
        this.type = type; //this.type is the field, type is the value passed
        this.date = date; //save the date
        this.shares = shares; //save the share count
        this.price = price; //save the price
        this.emotion = emotion; //save the emotion
        this.reason= reason.trim(); //save reason without extra spaces
        this.outcome = Outcome.PENDING; //a brand new trade has not been reviewed yet

    }

    //getters let other classes read the private fields w/o being able to damage them
    public String getTicker() {return ticker;}
    public TradeType getType() {return type;}
    public LocalDate getDate() {return date;}
    public double getShares() {return shares;}
    public double getPrice() {return price;}
    public Emotion getEmotion() {return emotion;}
    public String getReason() {return reason;}
    public Outcome getOutcome() {return outcome;}

    //the total dollar val is calculated when needed, so it can never be out of date
    public double getAmount() {return shares*price;}
    //the one setter: used when the investor reviews the decision later
    public void setOutcome(Outcome outcome){this.outcome = outcome;}

    @Override //we are replacing javas default text version of an object (why?)
    public String toString(){
        return String.format("%s %s %s ($%.2f) feeling %s", date, type, ticker, getAmount(), emotion); // %s inserts text and %.2f inserts a number with 2 decimal places


    }

}
