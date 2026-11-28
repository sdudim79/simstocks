package com.simstocks;

/**
 * Quote - "ציטוט מחיר": המחיר של מניה ברגע מסוים, כפי שהגיע מהאינטרנט.
 */
public class Quote {

    private final String symbol;          // סימול המניה
    private final double price;           // המחיר הנוכחי בדולרים
    private final double changePercent;   // בכמה אחוזים המחיר השתנה היום

    public Quote(String symbol, double price, double changePercent) {
        this.symbol = symbol;
        this.price = price;
        this.changePercent = changePercent;
    }

    public String getSymbol() {
        return symbol;
    }

    public double getPrice() {
        return price;
    }

    public double getChangePercent() {
        return changePercent;
    }
}
