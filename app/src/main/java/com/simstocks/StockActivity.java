package com.simstocks;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

/**
 * StockActivity - מסך של מניה אחת.
 *
 * מביא את המחיר העדכני מהאינטרנט, מציג כמה מניות יש לי,
 * ומאפשר לקנות או למכור לפי הכמות שהמשתמש מקליד.
 */
public class StockActivity extends AppCompatActivity {

    /** השם של ה"חבילה" שבה מסכים אחרים מעבירים לנו את הסימול */
    public static final String EXTRA_SYMBOL = "symbol";

    private DatabaseHelper db;
    private String symbol;
    private double currentPrice = 0;   // יתמלא אחרי שהמחיר יגיע מהאינטרנט

    private TextView textPrice;
    private TextView textChange;
    private TextView textOwned;
    private EditText editQuantity;
    private Button buttonBuy;
    private Button buttonSell;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_stock);

        db = new DatabaseHelper(this);
        // מקבלים את הסימול שהמסך הקודם שלח לנו
        symbol = getIntent().getStringExtra(EXTRA_SYMBOL);

        TextView textSymbol = findViewById(R.id.textSymbol);
        textPrice = findViewById(R.id.textPrice);
        textChange = findViewById(R.id.textChange);
        textOwned = findViewById(R.id.textOwned);
        editQuantity = findViewById(R.id.editQuantity);
        buttonBuy = findViewById(R.id.buttonBuy);
        buttonSell = findViewById(R.id.buttonSell);

        textSymbol.setText(symbol);
        showOwned();

        buttonBuy.setOnClickListener(v -> onBuyClicked());
        buttonSell.setOnClickListener(v -> onSellClicked());

        loadPrice();
    }

    /**
     * מביאה את המחיר מהאינטרנט.
     *
     * בקשה לאינטרנט לוקחת זמן, ולכן מריצים אותה ב-Thread נפרד (תהליך שרץ ברקע).
     * אסור לשנות את המסך מתוך Thread ברקע, ולכן כשהתשובה מגיעה
     * משתמשים ב-runOnUiThread כדי לחזור לתהליך הראשי ולעדכן את המסך.
     */
    private void loadPrice() {
        new Thread(() -> {
            Quote quote;
            try {
                quote = StockApi.getQuote(symbol);
            } catch (Exception e) {
                quote = null;   // אין אינטרנט או שגיאה בשרת
            }

            final Quote result = quote;
            runOnUiThread(() -> showQuote(result));
        }).start();
    }

    /** מציגה את המחיר על המסך, או הודעת שגיאה אם לא הצלחנו להביא אותו. */
    private void showQuote(Quote quote) {
        if (quote == null) {
            textPrice.setText(R.string.error_price);
            return;
        }
        currentPrice = quote.getPrice();
        textPrice.setText(getString(R.string.price_label, quote.getPrice()));
        textChange.setText(getString(R.string.change_label, quote.getChangePercent()));

        // עכשיו שיש מחיר, אפשר להדליק את כפתורי הקנייה והמכירה
        buttonBuy.setEnabled(true);
        buttonSell.setEnabled(true);
    }

    /** מציגה כמה מניות מהסוג הזה יש לי בתיק. */
    private void showOwned() {
        Holding holding = db.getHolding(symbol);
        int owned = (holding == null) ? 0 : holding.getQuantity();
        textOwned.setText(getString(R.string.owned_label, owned));
    }

    /**
     * קוראת את הכמות מהשדה.
     *
     * @return הכמות, או 0 אם השדה ריק או לא תקין
     */
    private int readQuantity() {
        String text = editQuantity.getText().toString().trim();
        if (text.isEmpty()) {
            return 0;
        }
        try {
            return Integer.parseInt(text);
        } catch (NumberFormatException e) {
            return 0;   // למשל, אם הוקלד מספר ענק מדי
        }
    }

    private void onBuyClicked() {
        int quantity = readQuantity();
        if (quantity <= 0) {
            toast(getString(R.string.error_quantity));
            return;
        }
        if (db.buy(symbol, quantity, currentPrice)) {
            toast(getString(R.string.bought, quantity, symbol));
            editQuantity.setText("");
            showOwned();
        } else {
            toast(getString(R.string.error_no_cash));
        }
    }

    private void onSellClicked() {
        int quantity = readQuantity();
        if (quantity <= 0) {
            toast(getString(R.string.error_quantity));
            return;
        }
        if (db.sell(symbol, quantity, currentPrice)) {
            toast(getString(R.string.sold, quantity, symbol));
            editQuantity.setText("");
            showOwned();
        } else {
            toast(getString(R.string.error_no_shares));
        }
    }

    /** פונקציית קיצור להצגת הודעה קצרה. */
    private void toast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }
}
