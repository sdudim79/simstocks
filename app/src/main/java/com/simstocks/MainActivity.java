package com.simstocks;

import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

/**
 * MainActivity - המסך הראשי של האפליקציה.
 *
 * Activity = מסך אחד באפליקציה. לכל Activity יש שני חלקים:
 *   1. קובץ XML שמתאר איך המסך נראה (res/layout/activity_main.xml)
 *   2. מחלקת Java (הקובץ הזה) שמתארת מה המסך עושה
 *
 * בשלב 1 המסך רק מציג יתרה. בינתיים היא כתובה ישירות בקוד,
 * ובשלב 3 נקרא אותה ממסד הנתונים.
 */
public class MainActivity extends AppCompatActivity {

    /** הסכום שאיתו כל משתמש מתחיל, בדולרים. final = קבוע שלא משתנה. */
    private static final double STARTING_CASH = 10000.0;

    /**
     * onCreate נקראת אוטומטית פעם אחת, כשהמסך נוצר.
     * זה המקום להכין את המסך: לטעון את העיצוב ולמלא בו נתונים.
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);   // קודם נותנים לאנדרואיד לעשות את ההכנות שלו

        // מחברים את המסך לקובץ העיצוב activity_main.xml.
        // R הוא מחלקה שאנדרואיד יוצר לבד, ובה יש מספר מזהה לכל קובץ ולכל id.
        setContentView(R.layout.activity_main);

        // findViewById מוצאת בעיצוב את הרכיב שה-id שלו textCash
        TextView textCash = findViewById(R.id.textCash);

        // getString לוקחת את הטקסט "מזומן פנוי: $%1$.2f" ושמה את המספר במקום השמור.
        // התוצאה: "מזומן פנוי: $10000.00"
        textCash.setText(getString(R.string.cash_label, STARTING_CASH));
    }
}
