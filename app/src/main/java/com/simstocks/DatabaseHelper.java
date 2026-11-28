package com.simstocks;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

/**
 * DatabaseHelper - ה"backend" של האפליקציה.
 * המחלקה הזו אחראית על מסד הנתונים (SQLite) שנשמר בתוך הטלפון.
 * כרגע יש בה טבלה אחת: users (משתמשים).
 */
public class DatabaseHelper extends SQLiteOpenHelper {

    // שם הקובץ של מסד הנתונים בטלפון, ומספר הגרסה שלו
    private static final String DB_NAME = "simstocks.db";
    private static final int DB_VERSION = 1;

    // שמות הטבלה והעמודות. שומרים אותם בקבועים כדי לא לטעות בכתיב
    public static final String TABLE_USERS = "users";
    public static final String COL_ID = "id";
    public static final String COL_USERNAME = "username";
    public static final String COL_PASSWORD = "password";
    public static final String COL_CASH = "cash";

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
    }

    /**
     * רצה רק אם נעלה את DB_VERSION בעתיד (למשל כשנוסיף טבלאות).
     * בפרויקט שלנו פשוט מוחקים ובונים מחדש.
     */
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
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
}
