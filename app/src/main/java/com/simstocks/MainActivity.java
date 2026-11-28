package com.simstocks;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;

/**
 * MainActivity - מסך 2: "התיק שלי" (המסך הראשי).
 *
 * המסך מקבל ממסך הכניסה את ה-id של המשתמש, ואז קורא ממסד הנתונים:
 *   - את שם המשתמש (בשביל הברכה)
 *   - כמה מזומן יש לו
 *   - אילו מניות הוא מחזיק
 * ומציג את הכול על המסך.
 */
public class MainActivity extends AppCompatActivity {

    // ה-id של המשתמש שנכנס. -1 = לא ידוע
    private long userId = -1;

    private DatabaseHelper db;

    // הרכיבים מהעיצוב שנמלא בנתונים
    private TextView textGreeting;
    private TextView textTotal;
    private TextView textCash;
    private TextView textInvested;
    private TextView textNoStocks;
    private ListView listHoldings;

    /**
     * onCreate נקראת אוטומטית פעם אחת, כשהמסך נוצר.
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // מוציאים מה-Intent את ה-id שמסך הכניסה שלח. אם אין, מקבלים -1
        userId = getIntent().getLongExtra(LoginActivity.EXTRA_USER_ID, -1);

        // אם משום מה אין משתמש, חוזרים למסך הכניסה
        if (userId == -1) {
            goToLogin();
            return;
        }

        db = new DatabaseHelper(this);

        // מוצאים את הרכיבים בעיצוב לפי ה-id שלהם
        textGreeting = findViewById(R.id.textGreeting);
        textTotal = findViewById(R.id.textTotal);
        textCash = findViewById(R.id.textCash);
        textInvested = findViewById(R.id.textInvested);
        textNoStocks = findViewById(R.id.textNoStocks);
        listHoldings = findViewById(R.id.listHoldings);

        Button buttonLogout = findViewById(R.id.buttonLogout);
        buttonLogout.setOnClickListener(v -> goToLogin());
    }

    /**
     * onResume נקראת בכל פעם שהמסך חוזר להופיע (גם בפעם הראשונה).
     * לכן טוענים כאן את הנתונים: כשנחזור מקנייה או ממכירה, המסך יתעדכן לבד.
     */
    @Override
    protected void onResume() {
        super.onResume();
        if (userId != -1) {
            loadPortfolio();
        }
    }

    /**
     * קוראת את כל הנתונים ממסד הנתונים ומציגה אותם.
     */
    private void loadPortfolio() {
        String username = db.getUsername(userId);
        double cash = db.getCash(userId);
        List<Holding> holdings = db.getHoldings(userId);

        // מחברים את כל המניות לשורות טקסט, ובדרך סוכמים כמה הן שוות
        List<String> rows = new ArrayList<>();
        double invested = 0;
        for (Holding h : holdings) {
            invested += h.getCost();
            rows.add(getString(R.string.holding_row, h.symbol, h.quantity, h.getCost()));
        }

        // ממלאים את הטקסטים במסך
        textGreeting.setText(getString(R.string.greeting, username));
        textCash.setText(getString(R.string.cash_label, cash));
        textInvested.setText(getString(R.string.invested_label, invested));
        textTotal.setText(getString(R.string.total_label, cash + invested));

        // ArrayAdapter = "מתווך" שלוקח רשימה של טקסטים ומציג כל אחד כשורה ב-ListView.
        // simple_list_item_1 = עיצוב שורה מוכן של אנדרואיד (שורת טקסט אחת)
        ArrayAdapter<String> adapter =
                new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, rows);
        listHoldings.setAdapter(adapter);

        // אם אין מניות, מציגים את ההודעה "עדיין אין לך מניות"
        textNoStocks.setVisibility(holdings.isEmpty() ? View.VISIBLE : View.GONE);
    }

    /**
     * חוזרת למסך הכניסה וסוגרת את המסך הזה.
     */
    private void goToLogin() {
        startActivity(new Intent(this, LoginActivity.class));
        finish();
    }
}
