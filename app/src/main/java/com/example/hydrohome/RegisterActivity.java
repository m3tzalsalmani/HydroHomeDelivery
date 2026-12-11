package com.example.hydrohome;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

/**
 * RegisterActivity - lets a new admin create an account.
 * Validates the input, then saves the user in the "users" table.
 */
public class RegisterActivity extends AppCompatActivity {

    TextInputLayout layoutUser, layoutPass, layoutConfirm;
    TextInputEditText regUsername, regPassword, regConfirm;
    DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        // Back arrow in the header closes this screen
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        layoutUser = findViewById(R.id.layoutRegUsername);
        layoutPass = findViewById(R.id.layoutRegPassword);
        layoutConfirm = findViewById(R.id.layoutRegConfirm);
        regUsername = findViewById(R.id.regUsername);
        regPassword = findViewById(R.id.regPassword);
        regConfirm = findViewById(R.id.regConfirm);
        Button btnRegister = findViewById(R.id.btnRegister);
        TextView txtGoLogin = findViewById(R.id.txtGoLogin);

        db = new DatabaseHelper(this);

        // REGISTER button
        btnRegister.setOnClickListener(v -> {
            String user = getText(regUsername).trim();
            String pass = getText(regPassword);
            String confirm = getText(regConfirm);

            if (!validate(user, pass, confirm)) return;

            if (db.registerUser(user, pass)) {
                Toast.makeText(this, "Registration successful. Please log in.",
                        Toast.LENGTH_SHORT).show();
                finish(); // go back to the Login screen
            } else {
                layoutUser.setError("This username already exists");
            }
        });

        // "Already have an account? Login" link
        txtGoLogin.setOnClickListener(v -> finish());
    }

    /**
     * Input validation for the register form.
     * Returns true only if every field is correct.
     */
    private boolean validate(String user, String pass, String confirm) {
        // Clear old errors
        layoutUser.setError(null);
        layoutPass.setError(null);
        layoutConfirm.setError(null);

        boolean valid = true;

        // Username
        if (user.isEmpty()) {
            layoutUser.setError("Username is required");
            valid = false;
        } else if (!user.matches("[A-Za-z0-9_]{4,20}")) {
            layoutUser.setError("Use 4-20 letters, numbers or _");
            valid = false;
        }

        // Password:
        if (pass.isEmpty()) {
            layoutPass.setError("Password is required");
            valid = false;
        } else if (pass.length() < 6 || !pass.matches(".*\\d.*")) {
            layoutPass.setError("At least 6 characters, including a number");
            valid = false;
        }

        // Confirm password
        if (confirm.isEmpty()) {
            layoutConfirm.setError("Please confirm your password");
            valid = false;
        } else if (!confirm.equals(pass)) {
            layoutConfirm.setError("Passwords do not match");
            valid = false;
        }

        return valid;
    }


    private String getText(TextInputEditText field) {
        return field.getText() == null ? "" : field.getText().toString();
    }
}
