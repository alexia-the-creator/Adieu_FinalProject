package mindovermarket;
//a scheduled stock check-in that waits in line in the queue
public class Reminder {
    private final String ticker; //which stock to check
    private final String note; //what the investor wants to remember

    public Reminder(String ticker, String note){//constructor
        this.ticker=ticker.trim().toUpperCase();//store the symbol in capital letters
        this.note = note.trim();//store note w/o extra space
    }
    public String getTicker(){
        return ticker;}
    public String getNote(){
        return note;}

    @Override
    public String toString(){//how reminder will appear on screen
        return ticker + " - "+ note;
    }
}
