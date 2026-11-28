package com.simstocks;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

/**
 * DatabaseHelper - ה"backend" של האפליקציה.
 * המחלקה הזו אחראית על מסד הנתונים (SQLite) שנשמר בתוך הטלפון.
 * יש בה שתי טבלאות:
 *   users    - המשתמשים (שם, סיסמה, כמה מזומן יש לכל אחד)
 *   holdings - המניות שכל משתמש מחזיק (איזו מניה, כמה, ובאיזה מחיר ממוצע קנה)
 */
public class DatabaseHelper extends SQLiteOpenHelper {

    // שם הקובץ של מסד הנתונים בטלפון, ומספר הגרסה שלו
    private static final String DB_NAME = "simstocks.db";
    // גרסה 2: הוספנו את הטבלה holdings. כשמעלים את המספר, אנדרואיד מריץ את onUpgrade
    private static final int DB_VERSION = 2;

    // שמות הטבלה והעמודות. שומרים אותם בקבועים כדי לא לטעות בכתיב
    public static final String TABLE_USERS = "users";
    public static final String COL_ID = "id";
    public static final String COL_USERNAME = "username";
    public static final String COL_PASSWORD = "password";
    public static final String COL_CASH = "cash";

    // הטבלה holdings: כל שורה = מניה אחת שמשתמש אחד מחזיק
    public static final String TABLE_HOLDINGS = "holdings";
    public static final String COL_USER_ID = "user_id";     // של מי המניה (ה-id מטבלת users)
    public static final String COL_SYMBOL = "symbol";       // סימול המניה, למשל AAPL
    public static final String COL_QUANTITY = "quantity";   // כמה מניות יש לו
    public static final String COL_AVG_PRICE = "avg_price"; // המחיר הממוצע ששילם על כל מניה

    // כמה כסף וירטואלי מקבל משתמש חדש
    public static final double START_CASH = 10000.0;

    public DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    /**
     * רצה פעם אחת בלבד: בפעם הראשונה שהאפליקציה פותחת את מסד הנתונים.
     * כאן יוצרים את הטבלה.
     */
    @Override
    public void onCreate(SQLiteDatabase db) {
        // פקודת SQL שאומרת: "צור טבלה בשם users עם 4 עמודות":
        // id       - מספר שלם, מזהה ייחודי שגדל לבד (1, 2, 3...)
        // username - טקסט, חובה (NOT NULL), ואסור ששני משתמשים יקבלו אותו שם (UNIQUE)
        // password - טקסט, חובה
        // cash     - מספר עשרוני (REAL), הכסף של המשתמש
        String sql = "CREATE TABLE " + TABLE_USERS + " ("
                + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_USERNAME + " TEXT NOT NULL UNIQUE, "
                + COL_PASSWORD + " TEXT NOT NULL, "
                + COL_CASH + " REAL NOT NULL)";
        db.execSQL(sql);

        // פקודת SQL שאומרת: "צור טבלה בשם holdings":
        // user_id   - מספר שלם: לאיזה משתמש שייכת השורה. כך מחברים בין שתי הטבלאות
        // symbol    - טקסט: סימול המניה
        // quantity  - מספר שלם: כמה מניות
        // avg_price - מספר עשרוני: המחיר הממוצע לקנייה
        // UNIQUE(user_id, symbol) - לכל משתמש יש לכל היותר שורה אחת לכל מניה
        String sqlHoldings = "CREATE TABLE " + TABLE_HOLDINGS + " ("
                + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_USER_ID + " INTEGER NOT NULL, "
                + COL_SYMBOL + " TEXT NOT NULL, "
                + COL_QUANTITY + " INTEGER NOT NULL, "
                + COL_AVG_PRICE + " REAL NOT NULL, "
                + "UNIQUE(" + COL_USER_ID + ", " + COL_SYMBOL + "))";
        db.execSQL(sqlHoldings);
    }

    /**
     * רצה רק אם נעלה את DB_VERSION בעתיד (למשל כשנוסיף טבלאות).
     * בפרויקט שלנו פשוט מוחקים ובונים מחדש.
     */
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // שימו לב: זה מוחק את כל המשתמשים שנרשמו בבדיקות. זה בסדר בזמן פיתוח
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_HOLDINGS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        onCreate(db);
    }

    /**
     * בודקת אם שם משתמש כבר תפוס.
     * @return true אם השם כבר קיים בטבלה
     */
    public boolean usernameExists(String username) {
        SQLiteDatabase db = getReadableDatabase();
        // SQL: "תביא את ה-id של כל שורה שה-username שלה שווה לשם שקיבלנו"
        // סימן השאלה ? מוחלף בבטחה בערך מתוך המערך (מונע באגים ופריצות)
        Cursor cursor = db.rawQuery(
                "SELECT " + COL_ID + " FROM " + TABLE_USERS + " WHERE " + COL_USERNAME + " = ?",
                new String[]{username});
        // Cursor הוא כמו "סמן" שעובר על התוצאות. אם יש לפחות שורה אחת, השם תפוס
        boolean exists = cursor.getCount() > 0;
        cursor.close(); // תמיד סוגרים את ה-Cursor בסוף
        return exists;
    }

    /**
     * רושמת משתמש חדש עם 10,000$.
     * @return ה-id של המשתמש החדש, או -1 אם ההרשמה נכשלה (למשל השם תפוס)
     */
    public long registerUser(String username, String password) {
        if (usernameExists(username)) {
            return -1;
        }
        SQLiteDatabase db = getWritableDatabase();
        // ContentValues הוא כמו "שורה חדשה" שממלאים: שם עמודה -> ערך
        ContentValues values = new ContentValues();
        values.put(COL_USERNAME, username);
        values.put(COL_PASSWORD, password);
        values.put(COL_CASH, START_CASH);
        // insert מוסיף את השורה לטבלה ומחזיר את ה-id החדש (או -1 אם נכשל)
        return db.insert(TABLE_USERS, null, values);
    }

    /**
     * בודקת אם שם המשתמש והסיסמה נכונים.
     * @return ה-id של המשתמש אם הפרטים נכונים, אחרת -1
     */
    public long checkLogin(String username, String password) {
        SQLiteDatabase db = getReadableDatabase();
        // SQL: "תביא את ה-id של השורה שגם השם וגם הסיסמה שלה מתאימים"
        Cursor cursor = db.rawQuery(
                "SELECT " + COL_ID + " FROM " + TABLE_USERS
                        + " WHERE " + COL_USERNAME + " = ? AND " + COL_PASSWORD + " = ?",
                new String[]{username, password});
        long userId = -1;
        // moveToFirst מזיז את הסמן לשורה הראשונה. אם יש כזו, הפרטים נכונים
        if (cursor.moveToFirst()) {
            userId = cursor.getLong(0); // עמודה מספר 0 בתוצאה היא ה-id
        }
        cursor.close();
        return userId;
    }

    /**
     * מחזירה את שם המשתמש לפי ה-id שלו (בשביל "שלום, עומר").
     */
    public String getUsername(long userId) {
        SQLiteDatabase db = getReadableDatabase();
        // SQL: "תביא את ה-username של המשתמש שה-id שלו הוא..."
        Cursor cursor = db.rawQuery(
                "SELECT " + COL_USERNAME + " FROM " + TABLE_USERS + " WHERE " + COL_ID + " = ?",
                new String[]{String.valueOf(userId)});
        String name = "";
        if (cursor.moveToFirst()) {
            name = cursor.getString(0);
        }
        cursor.close();
        return name;
    }

    /**
     * מחזירה כמה מזומן יש למשתמש.
     */
    public double getCash(long userId) {
        SQLiteDatabase db = getReadableDatabase();
        // SQL: "תביא את ה-cash של המשתמש שה-id שלו הוא..."
        Cursor cursor = db.rawQuery(
                "SELECT " + COL_CASH + " FROM " + TABLE_USERS + " WHERE " + COL_ID + " = ?",
                new String[]{String.valueOf(userId)});
        double cash = 0;
        if (cursor.moveToFirst()) {
            cash = cursor.getDouble(0);
        }
        cursor.close();
        return cash;
    }

    /**
     * מחזירה רשימה של כל המניות שהמשתמש מחזיק.
     * כל פריט ברשימה הוא אובייקט Holding (מניה + כמות + מחיר ממוצע).
     */
    public List<Holding> getHoldings(long userId) {
        List<Holding> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        // SQL: "תביא את הסימול, הכמות והמחיר הממוצע של כל המניות של המשתמש הזה,
        //       מסודרות לפי הסימול (ORDER BY) בסדר אלפביתי"
        Cursor cursor = db.rawQuery(
                "SELECT " + COL_SYMBOL + ", " + COL_QUANTITY + ", " + COL_AVG_PRICE
                        + " FROM " + TABLE_HOLDINGS
                        + " WHERE " + COL_USER_ID + " = ?"
                        + " ORDER BY " + COL_SYMBOL,
                new String[]{String.valueOf(userId)});
        // moveToNext מזיז את הסמן לשורה הבאה, ומחזיר false כשנגמרו השורות
        while (cursor.moveToNext()) {
            String symbol = cursor.getString(0);
            int quantity = cursor.getInt(1);
            double avgPrice = cursor.getDouble(2);
            list.add(new Holding(symbol, quantity, avgPrice));
        }
        cursor.close();
        return list;
    }
}
