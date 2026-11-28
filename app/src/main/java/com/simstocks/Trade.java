package com.simstocks;

/**
 * Trade - "עסקה": קנייה או מכירה אחת שביצעתי.
 *
 * כל פעם שאני קונה או מוכר, נשמרת שורה אחת בטבלת trades.
 * המחלקה הזו מייצגת שורה כזו, ומשמשת את מסך ההיסטוריה.
 */
public class Trade {

    /** סוגי העסקאות האפשריים. שומרים אותם כקבועים כדי לא לטעות באיות. */
    public static final String BUY = "BUY";
    public static final String SELL = "SELL";

    private final String symbol;    // סימול המניה
    private final String type;      // BUY (קנייה) או SELL (מכירה)
    private final int quantity;     // כמה מניות
    private final double price;     // המחיר של מניה אחת ברגע העסקה
    private final String date;      // תאריך ושעה, למשל "2026-11-28 13:05"

    public Trade(String symbol, String type, int quantity, double price, String date) {
        this.symbol = symbol;
        this.type = type;
        this.quantity = quantity;
        this.price = price;
        this.date = date;
    }

    public String getSymbol() {
        return symbol;
    }

    public String getType() {
        return type;
    }

    public int getQuantity() {
        return quantity;
    }

    public double getPrice() {
        return price;
    }

    public String getDate() {
        return date;
    }
}
