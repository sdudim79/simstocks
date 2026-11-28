package com.simstocks;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

/**
 * SearchActivity - מסך החיפוש.
 *
 * המשתמש מקליד סימול של מניה (למשל AAPL של אפל או TSLA של טסלה),
 * ואנחנו פותחים את מסך המניה עם הסימול הזה.
 */
public class SearchActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search);

        EditText editSymbol = findViewById(R.id.editSymbol);
        Button buttonGo = findViewById(R.id.buttonGo);

        buttonGo.setOnClickListener(v -> {
            // trim מוריד רווחים מההתחלה ומהסוף, toUpperCase הופך לאותיות גדולות
            String symbol = editSymbol.getText().toString().trim().toUpperCase(Locale.US);

            if (symbol.isEmpty()) {
                // Toast היא הודעה קטנה שקופצת לרגע בתחתית המסך
                Toast.makeText(this, R.string.search_empty, Toast.LENGTH_SHORT).show();
                return;
            }

            Intent intent = new Intent(this, StockActivity.class);
            intent.putExtra(StockActivity.EXTRA_SYMBOL, symbol);
            startActivity(intent);
            finish();   // סוגרים את מסך החיפוש, כך שכפתור "חזור" יחזיר למסך הראשי
        });
    }
}
