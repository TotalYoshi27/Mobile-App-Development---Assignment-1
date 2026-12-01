package com.example.assignment1;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.util.Base64;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.SecretKeyFactory;

public class LoginScreen extends AppCompatActivity {

    private EditText usernameEdit, passwordEdit;
    private Button login;

    // Usernames and passwords are stored as salted PBKDF2 hashes, not plain text.
    // These hashes preserve the existing demonstration login details.
    // For a real application, use unique, strong passwords and server-side authentication.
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

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login_screen);

        // Link variable names declared on top with the UI controls
        usernameEdit = findViewById(R.id.usernameTxt);
        passwordEdit = findViewById(R.id.passwordTxt);
        login = findViewById(R.id.LoginBtn);

        login.setOnClickListener(view -> {
            String username = usernameEdit.getText().toString().trim();
            String password = passwordEdit.getText().toString();

            try {
                // Compare the entered credentials against their salted hashes.
                if (matchesHash(username, ADMIN_USERNAME_SALT, ADMIN_USERNAME_HASH)
                        && matchesHash(password, ADMIN_PASSWORD_SALT, ADMIN_PASSWORD_HASH)) {
                    Intent nextIntent = new Intent(LoginScreen.this, MainAdminScreen.class);
                    nextIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(nextIntent);
                } else if (matchesHash(username, CUSTOMER_USERNAME_SALT, CUSTOMER_USERNAME_HASH)
                        && matchesHash(password, CUSTOMER_PASSWORD_SALT, CUSTOMER_PASSWORD_HASH)) {
                    Intent nextIntent = new Intent(LoginScreen.this, MainCustomerScreen.class);
                    nextIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(nextIntent);
                } else {
                    // Toast appears to inform the user that the username or password is invalid.
                    Toast.makeText(LoginScreen.this,
                            "Username or Password is invalid, try again", Toast.LENGTH_SHORT).show();
                    passwordEdit.setText("");
                }
            } catch (Exception e) {
                Toast.makeText(LoginScreen.this,
                        "Unable to verify login details. Please try again.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    // Uses PBKDF2-HMAC-SHA256 with a unique salt for each stored value.
    private boolean matchesHash(String enteredValue, String saltBase64, String expectedHashBase64)
            throws Exception {
        byte[] salt = Base64.decode(saltBase64, Base64.DEFAULT);
        byte[] expectedHash = Base64.decode(expectedHashBase64, Base64.DEFAULT);

        PBEKeySpec spec = new PBEKeySpec(
                enteredValue.toCharArray(), salt, HASH_ITERATIONS, HASH_LENGTH_BITS);
        try {
            SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
            byte[] actualHash = factory.generateSecret(spec).getEncoded();
            return MessageDigest.isEqual(expectedHash, actualHash);
        } finally {
            spec.clearPassword();
        }
    }
}
