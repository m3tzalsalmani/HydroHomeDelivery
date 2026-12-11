package com.example.hydrohome;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;

import java.util.Locale;

/**
 * AdminActivity - the admin dashboard of HydroHome Delivery.
 * Shows summary cards (total orders, total revenue), quick action buttons,
 * and an options menu (three dots in the header).
 */
public class AdminActivity extends AppCompatActivity {

    DatabaseHelper db;
    TextView txtOrderCount, txtRevenue;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin);

        // Use the toolbar as the action bar so the options menu appears in it
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        db = new DatabaseHelper(this);

        // Show the logged-in username sent from the Login screen
        String user = getIntent().getStringExtra("username");
        TextView txtWelcome = findViewById(R.id.txtWelcome);
        txtWelcome.setText("Welcome, " + (user == null ? "Admin" : user));

        txtOrderCount = findViewById(R.id.txtOrderCount);
        txtRevenue = findViewById(R.id.txtRevenue);


        Button btnNewOrder = findViewById(R.id.btnNewOrder);
        Button btnReport = findViewById(R.id.btnReport);
        Button btnLogout = findViewById(R.id.btnLogout);
        Button btnClose = findViewById(R.id.btnClose);

        btnNewOrder.setOnClickListener(v -> openNewOrder());
        btnReport.setOnClickListener(v -> openReport());
        btnLogout.setOnClickListener(v -> logout());
        btnClose.setOnClickListener(v -> confirmClose());
    }


    @Override
    protected void onResume() {
        super.onResume();
        txtOrderCount.setText(String.valueOf(db.getOrderCount()));
        txtRevenue.setText(String.format(Locale.US, "%.3f OMR", db.getTotalRevenue()));
    }



    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.admin_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        Toast.makeText(this, "Selected Item: " + item.getTitle(), Toast.LENGTH_SHORT).show();
        int id = item.getItemId();

        if (id == R.id.menu_new_order) {
            openNewOrder();
        } else if (id == R.id.menu_report) {
            openReport();
        } else if (id == R.id.menu_logout) {
            logout();
        } else if (id == R.id.menu_close) {
            confirmClose();
        } else {
            return super.onOptionsItemSelected(item);
        }
        return true;
    }

    // ---------------- ACTIONS ----------------

    private void openNewOrder() {
        startActivity(new Intent(this, OrderActivity.class));
    }

    private void openReport() {
        startActivity(new Intent(this, ReportActivity.class));
    }

    // Logout: go back to the Login screen and clear the screen history
    private void logout() {
        Intent intent = new Intent(this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        Toast.makeText(this, "Logged out", Toast.LENGTH_SHORT).show();
    }

    // CLOSE: ask for confirmation, then exit the application
    private void confirmClose() {
        new AlertDialog.Builder(this)
                .setTitle("Close HydroHome Delivery")
                .setMessage("Are you sure you want to exit the application?")
                .setPositiveButton("Yes", (dialog, which) -> finishAffinity())
                .setNegativeButton("No", null)
                .show();
    }
}
