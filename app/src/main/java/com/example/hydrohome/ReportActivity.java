package com.example.hydrohome;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;

import java.util.Locale;

/**
 * ReportActivity - REPORT VIEW.
 * Reads every order from the database and shows it as a card.
 * Tapping a card opens that order so it can be updated or deleted.
 */
public class ReportActivity extends AppCompatActivity {

    DatabaseHelper db;
    LinearLayout listContainer;
    TextView txtSummary, txtEmpty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_report);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        db = new DatabaseHelper(this);
        listContainer = findViewById(R.id.listContainer);
        txtSummary = findViewById(R.id.txtSummary);
        txtEmpty = findViewById(R.id.txtEmpty);
    }

    // Reload the list every time the screen is shown (e.g. after an update or delete)
    @Override
    protected void onResume() {
        super.onResume();
        loadOrders();
    }

    private void loadOrders() {
        listContainer.removeAllViews();
        LayoutInflater inflater = LayoutInflater.from(this);
        int count = 0;
        double sum = 0;

        try (Cursor c = db.getAllOrders()) {
            while (c.moveToNext()) {
                int id = c.getInt(c.getColumnIndexOrThrow(DatabaseHelper.COL_ID));
                String name = c.getString(c.getColumnIndexOrThrow(DatabaseHelper.COL_NAME));
                String phone = c.getString(c.getColumnIndexOrThrow(DatabaseHelper.COL_PHONE));
                String area = c.getString(c.getColumnIndexOrThrow(DatabaseHelper.COL_AREA));
                String size = c.getString(c.getColumnIndexOrThrow(DatabaseHelper.COL_SIZE));
                int qty = c.getInt(c.getColumnIndexOrThrow(DatabaseHelper.COL_QTY));
                String delivery = c.getString(c.getColumnIndexOrThrow(DatabaseHelper.COL_DELIVERY));
                double total = c.getDouble(c.getColumnIndexOrThrow(DatabaseHelper.COL_TOTAL));

                // Create one card from item_order.xml and fill it
                View card = inflater.inflate(R.layout.item_order, listContainer, false);
                ((TextView) card.findViewById(R.id.itemName)).setText(name);
                ((TextView) card.findViewById(R.id.itemTotal))
                        .setText(String.format(Locale.US, "%.3f OMR", total));
                ((TextView) card.findViewById(R.id.itemDetails))
                        .setText(qty + " x " + size + "\n" + area + "  |  " + phone + "  |  " + delivery + " delivery");
                ((TextView) card.findViewById(R.id.itemId))
                        .setText("Order #" + id + "  -  tap to edit or delete");

                // Tap a card: open the Order screen with this order's ID
                card.setOnClickListener(v -> {
                    Intent intent = new Intent(this, OrderActivity.class);
                    intent.putExtra("order_id", id);
                    startActivity(intent);
                });

                listContainer.addView(card);
                count++;
                sum += total;
            }
        }

        txtSummary.setText(String.format(Locale.US,
                "%d order(s)  |  Total: %.3f OMR", count, sum));
        txtEmpty.setVisibility(count == 0 ? View.VISIBLE : View.GONE);
    }
}
