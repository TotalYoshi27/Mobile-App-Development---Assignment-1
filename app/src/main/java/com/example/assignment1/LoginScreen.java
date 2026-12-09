package com.example.assignment1;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.util.Base64;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import java.security.MessageDigest;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.SecretKeyFactory;

public class LoginScreen extends AppCompatActivity {

    // UI controls: the username box, the password box and the Login button.
    private EditText usernameEdit, passwordEdit;
    private Button login;

    // Usernames and passwords are stored as salted PBKDF2 hashes, not plain text.
    // PBKDF2 settings: how many hashing rounds to run and how long the resulting hash is (in bits).
    private static final int HASH_ITERATIONS = 120000;
    private static final int HASH_LENGTH_BITS = 256;

    // Admin username hash
    private static final String ADMIN_USERNAME_SALT = "1nNJOjMAj1ycAOk8QA3Iiw==";
    private static final String ADMIN_USERNAME_HASH = "InaCRWod8AdmXiBRm3eAp8DCcHpZ6hCbXC9hyfJPh2k=";

    // Admin password hash
    private static final String ADMIN_PASSWORD_SALT = "4v6jUmbuPUzra97tsr/Q0g==";
    private static final String ADMIN_PASSWORD_HASH = "5u7LLJAt6TwTSGczjZ3SZi7SPJOvNNkc63PdpP7HPBQ=";

    // Customer username hash
    private static final String CUSTOMER_USERNAME_SALT = "Ovbz/1473hKOM5vvkI2ehQ==";
    private static final String CUSTOMER_USERNAME_HASH = "CmX8ZoiWReH7rCdpx3ki/PFQzyD7qLwfZJ4s7HjuaMc=";

    // Customer password hash
    private static final String CUSTOMER_PASSWORD_SALT = "Tc91uINANCfYScfMsvAmcg==";
    private static final String CUSTOMER_PASSWORD_HASH = "NfddhMw8nK5KojAEmaKsEhNWAi+YTL9jn0ZRY40hZwQ=";

    // Setup layout and login button of screen
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login_screen);

        // Link variable names with the UI controls above (line 18 - 20)
        usernameEdit = findViewById(R.id.usernameTxt);
        passwordEdit = findViewById(R.id.passwordTxt);
        login = findViewById(R.id.LoginBtn);

        // when Login is tapped, read the inputs and decide where to send the user.
        login.setOnClickListener(view -> {
            // read the typed username (trimmed) and the password (exactly as typed).
            String username = usernameEdit.getText().toString().trim();
            String password = passwordEdit.getText().toString();

            try {
                /*
                    If entered admin credentials match against salted hashes.
                    Direct to admin main screen
                 */
                if (matchesHash(username, ADMIN_USERNAME_SALT, ADMIN_USERNAME_HASH)
                        && matchesHash(password, ADMIN_PASSWORD_SALT, ADMIN_PASSWORD_HASH)) {
                    Intent nextIntent = new Intent(LoginScreen.this, AdminMainScreen.class);
                    nextIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(nextIntent);
                }
                /*
                    If entered customer credentials match against salted hashes.
                    Direct to customer main screen.
                 */
                else if (matchesHash(username, CUSTOMER_USERNAME_SALT, CUSTOMER_USERNAME_HASH)
                        && matchesHash(password, CUSTOMER_PASSWORD_SALT, CUSTOMER_PASSWORD_HASH)) {
                    Intent nextIntent = new Intent(LoginScreen.this, CustomerMainScreen.class);
                    nextIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(nextIntent);
                }
                else {
                    // Toast appears to inform the user that the username or password is invalid.
                    Toast.makeText(LoginScreen.this,
                            "Username or Password is invalid, try again", Toast.LENGTH_SHORT).show();
                    passwordEdit.setText("");
                }
            } catch (Exception e) {
                // Hashing failed unexpectedly: tell the user to try again.
                Toast.makeText(LoginScreen.this,
                        "Unable to verify login details. Please try again.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    // Uses PBKDF2-HMAC-SHA256 with a unique salt for each stored value.
    private boolean matchesHash(String enteredValue, String saltBase64, String expectedHashBase64)
            throws Exception {
        // Convert the stored salt and expected hash from Base64 text back into raw bytes.
        byte[] salt = Base64.decode(saltBase64, Base64.DEFAULT);
        byte[] expectedHash = Base64.decode(expectedHashBase64, Base64.DEFAULT);

        // Describe the hashing job: the typed value, the salt, the iteration count and the output length.
        PBEKeySpec spec = new PBEKeySpec(
                enteredValue.toCharArray(), salt, HASH_ITERATIONS, HASH_LENGTH_BITS);
        try {
            // hash the typed value using PBKDF2 with HMAC-SHA256.
            SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
            byte[] actualHash = factory.generateSecret(spec).getEncoded();
            // compare the hashes in constant time and return true only if they match.
            return MessageDigest.isEqual(expectedHash, actualHash);
        } finally {
            // wipe the typed value from memory whether or not hashing succeeded.
            spec.clearPassword();
        }
    }
}
