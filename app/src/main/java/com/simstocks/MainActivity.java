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
 * MainActivity - המסך הראשי של האפליקציה.
 *
 * מציג כמה מזומן יש לי, כמה הושקע במניות, ואת רשימת המניות שבתיק.
 * ממנו עוברים למסך החיפוש, למסך ההיסטוריה, או למסך של מניה מסוימת.
 */
public class MainActivity extends AppCompatActivity {

    private DatabaseHelper db;
    private TextView textCash;
    private TextView textInvested;
    private TextView textEmpty;
    private ListView listHoldings;
    private List<Holding> holdings = new ArrayList<>();

    /**
     * onCreate נקראת פעם אחת, כשהמסך נוצר.
     * כאן מחברים את קובץ העיצוב (XML) לקוד, ומגדירים מה קורה בלחיצה על כל כפתור.
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);   // טוענים את העיצוב מ-activity_main.xml

        db = new DatabaseHelper(this);

        // findViewById מוצאת רכיב בעיצוב לפי ה-id שנתנו לו ב-XML
        textCash = findViewById(R.id.textCash);
        textInvested = findViewById(R.id.textInvested);
        textEmpty = findViewById(R.id.textEmpty);
        listHoldings = findViewById(R.id.listHoldings);
        Button buttonSearch = findViewById(R.id.buttonSearch);
        Button buttonHistory = findViewById(R.id.buttonHistory);

        // Intent הוא "בקשה לפתוח מסך אחר"
        buttonSearch.setOnClickListener(v ->
                startActivity(new Intent(this, SearchActivity.class)));
        buttonHistory.setOnClickListener(v ->
                startActivity(new Intent(this, HistoryActivity.class)));

        // לחיצה על מניה ברשימה פותחת את מסך המניה, ומעבירה אליו את הסימול
        listHoldings.setOnItemClickListener((parent, view, position, id) -> {
            Intent intent = new Intent(this, StockActivity.class);
            intent.putExtra(StockActivity.EXTRA_SYMBOL, holdings.get(position).getSymbol());
            startActivity(intent);
        });
    }

    /**
     * onResume נקראת בכל פעם שהמסך חוזר להיות גלוי, למשל אחרי שחזרנו ממסך קנייה.
     * לכן מרעננים כאן את הנתונים, כדי שהיתרה והרשימה יהיו מעודכנות.
     */
    @Override
    protected void onResume() {
        super.onResume();
        refresh();
    }

    /** קוראת את הנתונים העדכניים ממסד הנתונים ומציגה אותם על המסך. */
    private void refresh() {
        textCash.setText(getString(R.string.cash_label, db.getCash()));

        holdings = db.getHoldings();

        // הופכים כל מניה לשורת טקסט אחת, ובדרך סוכמים כמה הושקע בסך הכול
        List<String> rows = new ArrayList<>();
        double invested = 0;
        for (Holding h : holdings) {
            rows.add(getString(R.string.holding_row,
                    h.getSymbol(), h.getQuantity(), h.getAvgPrice()));
            invested += h.getTotalCost();
        }
        textInvested.setText(getString(R.string.invested_label, invested));

        // ArrayAdapter מחבר בין רשימת הטקסטים לבין ה-ListView שמציג אותם
        listHoldings.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_list_item_1, rows));

        // אם אין מניות, מציגים הודעה במקום רשימה ריקה
        textEmpty.setVisibility(holdings.isEmpty() ? View.VISIBLE : View.GONE);
    }
}
