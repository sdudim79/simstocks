package com.simstocks;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

/**
 * LoginActivity - מסך הכניסה וההרשמה (מסך 1).
 * זה המסך הראשון שנפתח כשמפעילים את האפליקציה.
 *
 * התפקיד שלו:
 *   - "כניסה": לבדוק במסד הנתונים שהשם והסיסמה נכונים.
 *   - "הרשמה": ליצור משתמש חדש עם 10,000$.
 * בשני המקרים, אם הכול תקין, עוברים למסך "התיק שלי" (MainActivity)
 * ושולחים אליו את ה-id של המשתמש, כדי שהוא יידע של מי התיק.
 */
public class LoginActivity extends AppCompatActivity {

    /**
     * המפתח (השם) שתחתיו שולחים את ה-id של המשתמש למסך הבא.
     * public כדי שגם MainActivity יוכל להשתמש באותו שם.
     */
    public static final String EXTRA_USER_ID = "user_id";

    // אורכים מינימליים לשם משתמש ולסיסמה
    private static final int MIN_USERNAME_LENGTH = 3;
    private static final int MIN_PASSWORD_LENGTH = 4;

    // הרכיבים מהעיצוב, שנצטרך לקרוא מהם
    private EditText editUsername;
    private EditText editPassword;

    // החיבור למסד הנתונים (ה-backend)
    private DatabaseHelper db;

    /**
     * onCreate נקראת אוטומטית פעם אחת, כשהמסך נוצר.
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // מחברים את המסך לקובץ העיצוב activity_login.xml
        setContentView(R.layout.activity_login);

        // יוצרים את החיבור למסד הנתונים
        db = new DatabaseHelper(this);

        // מוצאים את הרכיבים בעיצוב לפי ה-id שנתנו להם ב-XML
        editUsername = findViewById(R.id.editUsername);
        editPassword = findViewById(R.id.editPassword);
        Button buttonLogin = findViewById(R.id.buttonLogin);
        Button buttonRegister = findViewById(R.id.buttonRegister);

        // אומרים לכל כפתור איזו פונקציה להפעיל כשלוחצים עליו.
        // v -> onLoginClick() פירושו: "כשלוחצים, תפעיל את onLoginClick"
        buttonLogin.setOnClickListener(v -> onLoginClick());
        buttonRegister.setOnClickListener(v -> onRegisterClick());
    }

    /**
     * מה קורה כשלוחצים על "כניסה".
     */
    private void onLoginClick() {
        // קוראים את מה שהמשתמש הקליד. trim() מוחק רווחים מיותרים בהתחלה ובסוף
        String username = editUsername.getText().toString().trim();
        String password = editPassword.getText().toString();

        // אם הקלט לא תקין, עוצרים כאן (validateInput כבר הציגה הודעה)
        if (!validateInput(username, password)) {
            return;
        }

        // שואלים את מסד הנתונים: האם השם והסיסמה נכונים?
        long userId = db.checkLogin(username, password);

        if (userId == -1) {
            // -1 פירושו שהפרטים לא נכונים
            showMessage(getString(R.string.error_login_failed));
        } else {
            openPortfolio(userId);
        }
    }

    /**
     * מה קורה כשלוחצים על "הרשמה".
     */
    private void onRegisterClick() {
        String username = editUsername.getText().toString().trim();
        String password = editPassword.getText().toString();

        if (!validateInput(username, password)) {
            return;
        }

        // קודם בודקים שהשם פנוי
        if (db.usernameExists(username)) {
            showMessage(getString(R.string.error_username_taken));
            return;
        }

        // יוצרים משתמש חדש במסד הנתונים ומקבלים את ה-id שלו
        long userId = db.registerUser(username, password);

        if (userId == -1) {
            // לא אמור לקרות, אבל ליתר ביטחון
            showMessage(getString(R.string.error_username_taken));
        } else {
            showMessage(getString(R.string.register_success));
            openPortfolio(userId);
        }
    }

    /**
     * בודקת שהשם והסיסמה ארוכים מספיק.
     * @return true אם הקלט תקין, false אם לא (ואז מוצגת הודעת שגיאה)
     */
    private boolean validateInput(String username, String password) {
        if (username.length() < MIN_USERNAME_LENGTH) {
            showMessage(getString(R.string.error_username_short));
            return false;
        }
        if (password.length() < MIN_PASSWORD_LENGTH) {
            showMessage(getString(R.string.error_password_short));
            return false;
        }
        return true;
    }

    /**
     * עוברת למסך "התיק שלי" ושולחת אליו את ה-id של המשתמש.
     */
    private void openPortfolio(long userId) {
        // Intent = "בקשה" לאנדרואיד לפתוח מסך אחר.
        // putExtra מצרף לבקשה מידע: כאן, ה-id של המשתמש.
        Intent intent = new Intent(this, MainActivity.class);
        intent.putExtra(EXTRA_USER_ID, userId);
        startActivity(intent);

        // finish() סוגרת את מסך הכניסה, כדי שלחיצה על "חזור" לא תחזיר אליו
        finish();
    }

    /**
     * מציגה הודעה קצרה בתחתית המסך (Toast) שנעלמת לבד.
     */
    private void showMessage(String text) {
        Toast.makeText(this, text, Toast.LENGTH_SHORT).show();
    }
}
