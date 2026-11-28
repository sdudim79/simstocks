package com.simstocks;

/**
 * Holding - ישות "אחזקה": מניה אחת שמשתמש מחזיק.
 * זו מחלקה פשוטה שרק מחזיקה נתונים (שורה אחת מהטבלה holdings).
 */
public class Holding {

    public final String symbol;     // סימול המניה, למשל AAPL
    public final int quantity;      // כמה מניות
    public final double avgPrice;   // המחיר הממוצע ששולם על כל מניה

    public Holding(String symbol, int quantity, double avgPrice) {
        this.symbol = symbol;
        this.quantity = quantity;
        this.avgPrice = avgPrice;
    }

    /**
     * כמה המשתמש שילם בסך הכול על המניות האלה (כמות × מחיר ממוצע).
     * בשלב מאוחר יותר נחשב גם את השווי לפי המחיר העדכני מהאינטרנט.
     */
    public double getCost() {
        return quantity * avgPrice;
    }
}
