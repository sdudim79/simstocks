package com.simstocks;

/**
 * Holding - "אחזקה": מניה אחת שנמצאת בתיק שלי.
 *
 * זו מחלקת נתונים פשוטה. אין בה לוגיקה, היא רק מחזיקה שלושה ערכים
 * שקראנו מטבלת holdings במסד הנתונים.
 */
public class Holding {

    private final String symbol;     // סימול המניה, למשל "AAPL"
    private final int quantity;      // כמה מניות יש לי
    private final double avgPrice;   // המחיר הממוצע ששילמתי על כל מניה

    public Holding(String symbol, int quantity, double avgPrice) {
        this.symbol = symbol;
        this.quantity = quantity;
        this.avgPrice = avgPrice;
    }

    public String getSymbol() {
        return symbol;
    }

    public int getQuantity() {
        return quantity;
    }

    public double getAvgPrice() {
        return avgPrice;
    }

    /** כמה כסף שילמתי בסך הכול על המניות האלה (כמות כפול מחיר ממוצע). */
    public double getTotalCost() {
        return quantity * avgPrice;
    }
}
