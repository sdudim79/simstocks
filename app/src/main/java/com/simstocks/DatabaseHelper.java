package com.simstocks;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * DatabaseHelper - המחלקה שאחראית על מסד הנתונים (SQLite) של האפליקציה.
 *
 * מסד הנתונים הוא קובץ שנשמר בטלפון, כך שהתיק נשאר גם אחרי שסוגרים את האפליקציה.
 * יש בו שלוש טבלאות (טבלה = כמו גיליון אקסל, עם עמודות ושורות):
 *
 *   wallet   - הארנק. שורה אחת בלבד, שמחזיקה כמה מזומן יש לי.
 *   holdings - המניות שבבעלותי. שורה לכל מניה: סימול, כמות, מחיר קנייה ממוצע.
 *   trades   - היסטוריית העסקאות. שורה לכל קנייה או מכירה.
 *
 * כל שאר הקוד באפליקציה לא כותב SQL בעצמו. הוא רק קורא לפונקציות של המחלקה הזו.
 */
public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "simstocks.db";
    // אם משנים את מבנה הטבלאות, מעלים את המספר ב-1 ואז onUpgrade נקראת
    private static final int DATABASE_VERSION = 1;

    /** הסכום שאיתו כל משתמש חדש מתחיל, בדולרים */
    public static final double STARTING_CASH = 10000.0;

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    /**
     * נקראת אוטומטית פעם אחת בלבד: בפעם הראשונה שהאפליקציה פותחת את מסד הנתונים.
     * כאן יוצרים את הטבלאות.
     */
    @Override
    public void onCreate(SQLiteDatabase db) {
        // SQL: "צור טבלה בשם wallet עם שתי עמודות: id (מספר שלם, מזהה ייחודי) ו-cash (מספר עשרוני)"
        db.execSQL("CREATE TABLE wallet (id INTEGER PRIMARY KEY, cash REAL)");

        // SQL: "הכנס לטבלה wallet שורה חדשה: מזהה 1, ומזומן התחלתי"
        // סימן השאלה (?) הוא מקום שמור לערך. הערך עצמו מגיע ברשימה שאחרי המחרוזת.
        db.execSQL("INSERT INTO wallet (id, cash) VALUES (1, ?)", new Object[]{STARTING_CASH});

        // SQL: "צור טבלה holdings. העמודה symbol היא המפתח, כלומר אין שתי שורות לאותה מניה"
        db.execSQL("CREATE TABLE holdings (symbol TEXT PRIMARY KEY, quantity INTEGER, avg_price REAL)");

        // SQL: "צור טבלה trades. ה-id מתמלא לבד במספר רץ (1, 2, 3...) בזכות AUTOINCREMENT"
        db.execSQL("CREATE TABLE trades (id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "symbol TEXT, type TEXT, quantity INTEGER, price REAL, date TEXT)");
    }

    /**
     * נקראת כשמעלים את DATABASE_VERSION. בגרסה הפשוטה שלנו פשוט מוחקים הכול ויוצרים מחדש.
     */
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // SQL: "מחק את הטבלה אם היא קיימת"
        db.execSQL("DROP TABLE IF EXISTS wallet");
        db.execSQL("DROP TABLE IF EXISTS holdings");
        db.execSQL("DROP TABLE IF EXISTS trades");
        onCreate(db);
    }

    // ------------------------------------------------------------------
    // קריאת נתונים
    // ------------------------------------------------------------------

    /**
     * מחזירה כמה מזומן יש לי כרגע בארנק.
     *
     * @return המזומן בדולרים
     */
    public double getCash() {
        SQLiteDatabase db = getReadableDatabase();
        // SQL: "תביא את העמודה cash מטבלת wallet, רק מהשורה שה-id שלה הוא 1"
        // התוצאה מגיעה כ-Cursor: מעין סמן שעובר על שורות התוצאה אחת אחרי השנייה.
        Cursor cursor = db.rawQuery("SELECT cash FROM wallet WHERE id = 1", null);
        double cash = 0;
        if (cursor.moveToFirst()) {          // עוברים לשורה הראשונה (אם יש)
            cash = cursor.getDouble(0);      // קוראים את העמודה הראשונה (מספר 0) בשורה
        }
        cursor.close();                      // תמיד סוגרים Cursor בסוף, כדי לשחרר זיכרון
        return cash;
    }

    /**
     * מחזירה את כל המניות שבבעלותי, מסודרות לפי הסימול (א-ב).
     *
     * @return רשימה של אחזקות. אם אין מניות, הרשימה ריקה.
     */
    public List<Holding> getHoldings() {
        List<Holding> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        // SQL: "תביא את שלוש העמודות מכל השורות בטבלה holdings, מסודרות לפי symbol"
        Cursor cursor = db.rawQuery(
                "SELECT symbol, quantity, avg_price FROM holdings ORDER BY symbol", null);
        // הלולאה רצה כל עוד יש שורה נוספת בתוצאה
        while (cursor.moveToNext()) {
            list.add(new Holding(cursor.getString(0), cursor.getInt(1), cursor.getDouble(2)));
        }
        cursor.close();
        return list;
    }

    /**
     * מחפשת מניה אחת בתיק.
     *
     * @param symbol סימול המניה, למשל "AAPL"
     * @return האחזקה, או null אם אין לי את המניה הזו
     */
    public Holding getHolding(String symbol) {
        SQLiteDatabase db = getReadableDatabase();
        // SQL: "תביא את השורה מ-holdings שבה symbol שווה לסימול שקיבלנו"
        Cursor cursor = db.rawQuery(
                "SELECT symbol, quantity, avg_price FROM holdings WHERE symbol = ?",
                new String[]{symbol});
        Holding holding = null;
        if (cursor.moveToFirst()) {
            holding = new Holding(cursor.getString(0), cursor.getInt(1), cursor.getDouble(2));
        }
        cursor.close();
        return holding;
    }

    /**
     * מחזירה את כל העסקאות, מהחדשה לישנה.
     *
     * @return רשימת העסקאות
     */
    public List<Trade> getTrades() {
        List<Trade> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        // SQL: "תביא את כל העסקאות. DESC פירושו בסדר יורד, כך שהעסקה האחרונה תהיה ראשונה"
        Cursor cursor = db.rawQuery(
                "SELECT symbol, type, quantity, price, date FROM trades ORDER BY id DESC", null);
        while (cursor.moveToNext()) {
            list.add(new Trade(cursor.getString(0), cursor.getString(1),
                    cursor.getInt(2), cursor.getDouble(3), cursor.getString(4)));
        }
        cursor.close();
        return list;
    }

    // ------------------------------------------------------------------
    // קנייה ומכירה
    // ------------------------------------------------------------------

    /**
     * קונה מניות: מוריד מזומן, מוסיף מניות לתיק ורושם את העסקה בהיסטוריה.
     *
     * @param symbol   סימול המניה
     * @param quantity כמה מניות לקנות
     * @param price    המחיר של מניה אחת
     * @return true אם הקנייה הצליחה, false אם אין מספיק מזומן
     */
    public boolean buy(String symbol, int quantity, double price) {
        double cost = quantity * price;
        double cash = getCash();
        if (cost > cash) {
            return false;   // אין מספיק כסף, לא עושים כלום
        }

        Holding existing = getHolding(symbol);
        SQLiteDatabase db = getWritableDatabase();

        // "טרנזקציה" במסד נתונים: או שכל הפעולות למטה מצליחות יחד, או שאף אחת לא נשמרת.
        // כך לא ייתכן מצב שהכסף ירד אבל המניות לא נוספו.
        db.beginTransaction();
        try {
            // SQL: "עדכן בטבלה wallet את cash לערך החדש, בשורה שה-id שלה הוא 1"
            db.execSQL("UPDATE wallet SET cash = ? WHERE id = 1", new Object[]{cash - cost});

            if (existing == null) {
                // אין לי עדיין את המניה הזו, אז מוסיפים שורה חדשה
                // SQL: "הכנס שורה חדשה לטבלה holdings עם הסימול, הכמות והמחיר"
                db.execSQL("INSERT INTO holdings (symbol, quantity, avg_price) VALUES (?, ?, ?)",
                        new Object[]{symbol, quantity, price});
            } else {
                // כבר יש לי את המניה, אז מחשבים מחיר ממוצע חדש:
                // (מה ששילמתי קודם + מה שאני משלם עכשיו) חלקי סך כל המניות
                int newQuantity = existing.getQuantity() + quantity;
                double newAvg = (existing.getTotalCost() + cost) / newQuantity;
                // SQL: "עדכן את הכמות ואת המחיר הממוצע בשורה של המניה הזו"
                db.execSQL("UPDATE holdings SET quantity = ?, avg_price = ? WHERE symbol = ?",
                        new Object[]{newQuantity, newAvg, symbol});
            }

            addTrade(db, symbol, Trade.BUY, quantity, price);
            db.setTransactionSuccessful();   // מסמנים שהכול עבר בהצלחה
        } finally {
            db.endTransaction();             // שומרים (או מבטלים, אם הייתה שגיאה)
        }
        return true;
    }

    /**
     * מוכר מניות: מוסיף מזומן, מוריד מניות מהתיק ורושם את העסקה בהיסטוריה.
     *
     * @param symbol   סימול המניה
     * @param quantity כמה מניות למכור
     * @param price    המחיר של מניה אחת
     * @return true אם המכירה הצליחה, false אם אין לי מספיק מניות
     */
    public boolean sell(String symbol, int quantity, double price) {
        Holding existing = getHolding(symbol);
        if (existing == null || existing.getQuantity() < quantity) {
            return false;   // אי אפשר למכור מניות שאין לי
        }

        double cash = getCash();
        SQLiteDatabase db = getWritableDatabase();
        db.beginTransaction();
        try {
            db.execSQL("UPDATE wallet SET cash = ? WHERE id = 1",
                    new Object[]{cash + quantity * price});

            int left = existing.getQuantity() - quantity;
            if (left == 0) {
                // מכרתי את כל המניות, אז מוחקים את השורה מהתיק
                // SQL: "מחק מטבלה holdings את השורה של המניה הזו"
                db.execSQL("DELETE FROM holdings WHERE symbol = ?", new Object[]{symbol});
            } else {
                // נשארו מניות. המחיר הממוצע לא משתנה במכירה, רק הכמות.
                db.execSQL("UPDATE holdings SET quantity = ? WHERE symbol = ?",
                        new Object[]{left, symbol});
            }

            addTrade(db, symbol, Trade.SELL, quantity, price);
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
        return true;
    }

    /**
     * רושמת עסקה אחת בטבלת ההיסטוריה. פונקציית עזר פרטית, נקראת רק מ-buy ומ-sell.
     */
    private void addTrade(SQLiteDatabase db, String symbol, String type, int quantity, double price) {
        // התאריך והשעה של עכשיו, בפורמט קריא
        String now = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(new Date());
        // SQL: "הכנס שורה חדשה לטבלה trades". את ה-id לא צריך לתת, הוא מתמלא לבד.
        db.execSQL("INSERT INTO trades (symbol, type, quantity, price, date) VALUES (?, ?, ?, ?, ?)",
                new Object[]{symbol, type, quantity, price, now});
    }
}
