package com.example.hydrohome;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

/**
 * MainActivity - the Login screen of HydroHome Delivery.
 * Checks the username and password against the "users" table.
 * On success it opens the Admin screen.
 */
public class MainActivity extends AppCompatActivity {

    TextInputLayout layoutUsername, layoutPassword;
    TextInputEditText username, password;
    DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Link Java variables to the views in the XML layout
        layoutUsername = findViewById(R.id.layoutUsername);
        layoutPassword = findViewById(R.id.layoutPassword);
        username = findViewById(R.id.username);
        password = findViewById(R.id.password);
        Button btnLogin = findViewById(R.id.btnLogin);
        TextView txtGoRegister = findViewById(R.id.txtGoRegister);

        db = new DatabaseHelper(this);

        // LOGIN button
        btnLogin.setOnClickListener(v -> {
            String user = getText(username).trim();
            String pass = getText(password);

            // Clear old error messages
            layoutUsername.setError(null);
            layoutPassword.setError(null);

            // Validation: fields must not be empty
            boolean valid = true;
            if (user.isEmpty()) {
                layoutUsername.setError("Username is required");
                valid = false;
            }
            if (pass.isEmpty()) {
                layoutPassword.setError("Password is required");
                valid = false;
            }
            if (!valid) return;

            // Check the details in the database
            if (db.checkLogin(user, pass)) {
                show("Welcome, " + user + "!");
                Intent intent = new Intent(MainActivity.this, AdminActivity.class);
                intent.putExtra("username", user);
                startActivity(intent);
                password.setText("");
            } else {
                layoutPassword.setError("Invalid username or password");
            }
        });


        txtGoRegister.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, RegisterActivity.class)));
    }


    private String getText(TextInputEditText field) {
        return field.getText() == null ? "" : field.getText().toString();
    }


    private void show(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }
}
