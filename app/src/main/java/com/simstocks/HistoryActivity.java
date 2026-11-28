package com.simstocks;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;

/**
 * HistoryActivity - מסך ההיסטוריה.
 *
 * מציג את כל הקניות והמכירות שביצעתי, מהחדשה לישנה.
 */
public class HistoryActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);
        setTitle(R.string.history_title);   // הכותרת בסרגל העליון

        DatabaseHelper db = new DatabaseHelper(this);
        List<Trade> trades = db.getTrades();

        // הופכים כל עסקה לשורת טקסט, למשל: "2026-11-28 13:05 | קנייה 5 × AAPL @ $189.50"
        List<String> rows = new ArrayList<>();
        for (Trade t : trades) {
            String type = t.getType().equals(Trade.BUY)
                    ? getString(R.string.trade_buy)
                    : getString(R.string.trade_sell);
            rows.add(getString(R.string.trade_row,
                    t.getDate(), type, t.getQuantity(), t.getSymbol(), t.getPrice()));
        }

        ListView listTrades = findViewById(R.id.listTrades);
        listTrades.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, rows));

        TextView textEmpty = findViewById(R.id.textEmpty);
        textEmpty.setVisibility(trades.isEmpty() ? View.VISIBLE : View.GONE);
    }
}
