package com.simstocks;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

/**
 * StockApi - המחלקה שמביאה מחירי מניות מהאינטרנט.
 *
 * אנחנו משתמשים בשירות החינמי Finnhub (https://finnhub.io).
 * שולחים לו כתובת אינטרנט (URL) עם סימול המניה, והוא מחזיר תשובה בפורמט JSON, למשל:
 *
 *   {"c": 189.5, "d": 1.2, "dp": 0.64, "h": 190.1, "l": 187.9, "o": 188.0, "pc": 188.3}
 *
 * c  = המחיר הנוכחי (current)
 * dp = השינוי היום באחוזים (delta percent)
 *
 * חשוב: אסור להפעיל את getQuote על ה"תהליך הראשי" של המסך (UI thread),
 * כי בקשה לאינטרנט לוקחת זמן והמסך היה נתקע. לכן המסכים מפעילים אותה בתוך Thread נפרד.
 */
public class StockApi {

    private static final String BASE_URL = "https://finnhub.io/api/v1/quote";

    /**
     * מביאה את המחיר הנוכחי של מניה.
     *
     * @param symbol סימול המניה, למשל "AAPL"
     * @return אובייקט Quote עם המחיר, או null אם המניה לא נמצאה
     * @throws Exception אם אין אינטרנט או שהשרת החזיר שגיאה
     */
    public static Quote getQuote(String symbol) throws Exception {
        // בונים את הכתובת המלאה. המפתח (token) מזהה אותנו מול Finnhub.
        String address = BASE_URL + "?symbol=" + symbol + "&token=" + BuildConfig.FINNHUB_API_KEY;

        // פותחים חיבור לכתובת
        HttpURLConnection connection = (HttpURLConnection) new URL(address).openConnection();
        connection.setConnectTimeout(10000);   // מחכים עד 10 שניות לחיבור
        connection.setReadTimeout(10000);

        try {
            // קוד 200 פירושו "הכול תקין". כל קוד אחר הוא שגיאה (למשל 401 = מפתח לא תקין).
            if (connection.getResponseCode() != 200) {
                throw new Exception("Server error: " + connection.getResponseCode());
            }

            // קוראים את כל הטקסט שהשרת שלח, שורה אחרי שורה
            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(connection.getInputStream()));
            StringBuilder text = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                text.append(line);
            }
            reader.close();

            // הופכים את הטקסט לאובייקט JSON, ושולפים ממנו את השדות שאנחנו צריכים
            JSONObject json = new JSONObject(text.toString());
            double price = json.optDouble("c", 0);
            double changePercent = json.optDouble("dp", 0);

            // כש-Finnhub לא מכיר את הסימול, הוא מחזיר מחיר 0
            if (price == 0) {
                return null;
            }
            return new Quote(symbol, price, changePercent);
        } finally {
            connection.disconnect();   // סוגרים את החיבור תמיד, גם אם הייתה שגיאה
        }
    }
}
