package com.example.hydrohome;

import android.database.Cursor;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.RadioButton;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.Arrays;
import java.util.Locale;

/**
 * OrderActivity - the Transaction screen of HydroHome Delivery.
 * Buttons: CALCULATE, RESET, INSERT, UPDATE, DELETE (+ SEARCH by Order ID).
 *
 * Two modes:
 *   - New order:      fields are enabled, only INSERT can save.
 *   - Existing order: fields are LOCKED when the order opens. Tapping UPDATE
 *                     unlocks them; tapping it again ("Save Changes") saves.
 */
public class OrderActivity extends AppCompatActivity {

    // Delivery areas in Muscat (dropdown values)
    private static final String[] AREAS = {
            "Al Khuwair", "Al Ghubrah", "Bawshar", "Qurum",
            "Ruwi", "Muttrah", "Seeb", "Al Amerat"
    };

    DatabaseHelper db;
    MaterialToolbar toolbar;

    TextInputLayout layoutSearchId, layoutName, layoutPhone, layoutQty;
    TextInputEditText etSearchId, etName, etPhone, etQty;
    Spinner spinnerArea, spinnerSize;
    RadioButton rbStandard, rbExpress;
    TextView txtTotal, txtBreakdown;
    Button btnSearch, btnCalculate, btnReset, btnInsert, btnUpdate, btnDelete;

    int currentId = -1;      // -1 means "new order"; otherwise the loaded order's ID
    boolean editing = false; // true after UPDATE has unlocked the fields

    // Values read from the form by validateForm()
    String name, phone, area, size, delivery;
    int sizeIndex, qty;
    double total;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order);

        toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        db = new DatabaseHelper(this);

        // Link Java variables to the XML views
        layoutSearchId = findViewById(R.id.layoutSearchId);
        layoutName = findViewById(R.id.layoutName);
        layoutPhone = findViewById(R.id.layoutPhone);
        layoutQty = findViewById(R.id.layoutQty);
        etSearchId = findViewById(R.id.etSearchId);
        etName = findViewById(R.id.etName);
        etPhone = findViewById(R.id.etPhone);
        etQty = findViewById(R.id.etQty);
        spinnerArea = findViewById(R.id.spinnerArea);
        spinnerSize = findViewById(R.id.spinnerSize);
        rbStandard = findViewById(R.id.rbStandard);
        rbExpress = findViewById(R.id.rbExpress);
        txtTotal = findViewById(R.id.txtTotal);
        txtBreakdown = findViewById(R.id.txtBreakdown);
        btnSearch = findViewById(R.id.btnSearch);
        btnCalculate = findViewById(R.id.btnCalculate);
        btnReset = findViewById(R.id.btnReset);
        btnInsert = findViewById(R.id.btnInsert);
        btnUpdate = findViewById(R.id.btnUpdate);
        btnDelete = findViewById(R.id.btnDelete);

        // Fill the dropdowns
        spinnerArea.setAdapter(makeAdapter(AREAS));
        String[] sizeLabels = new String[PriceCalculator.SIZES.length];
        for (int i = 0; i < sizeLabels.length; i++) {
            sizeLabels[i] = String.format(Locale.US, "%s - %.3f OMR",
                    PriceCalculator.SIZES[i], PriceCalculator.PRICES[i]);
        }
        spinnerSize.setAdapter(makeAdapter(sizeLabels));

        // Button click events (trigger events)
        btnSearch.setOnClickListener(v -> searchOrder());
        btnCalculate.setOnClickListener(v -> calculate());
        btnReset.setOnClickListener(v -> resetForm());
        btnInsert.setOnClickListener(v -> insertOrder());
        btnUpdate.setOnClickListener(v -> updateOrder());
        btnDelete.setOnClickListener(v -> confirmDelete());

        // Opened from the Report screen? Then load that order (locked).
        int idFromReport = getIntent().getIntExtra("order_id", -1);
        if (idFromReport != -1) {
            loadOrder(idFromReport);
        } else {
            resetForm();
        }
    }

    // ===================== BUTTON ACTIONS =====================

    // SEARCH: load an order by the ID typed in the search box
    private void searchOrder() {
        layoutSearchId.setError(null);
        String text = getText(etSearchId).trim();
        if (text.isEmpty()) {
            layoutSearchId.setError("Enter an ID");
            return;
        }
        int id = Integer.parseInt(text);
        if (!loadOrder(id)) {
            layoutSearchId.setError("Order #" + id + " not found");
        }
    }

    // CALCULATE: validate the form and show the total with a breakdown
    private void calculate() {
        if (!validateForm()) return;
        showTotal();
        show("Total: " + formatOmr(total));
    }

    // INSERT: save a new order in the database
    private void insertOrder() {
        if (currentId != -1) {
            show("This order is already saved. Press Reset to create a new one.");
            return;
        }
        if (!validateForm()) return;
        showTotal();

        long newId = db.insertOrder(name, phone, area, size, qty, delivery, total);
        if (newId != -1) {
            show("Order #" + newId + " saved (" + formatOmr(total) + ")");
            resetForm();
        } else {
            show("Error: order could not be saved");
        }
    }

    // UPDATE: first tap unlocks the fields, second tap saves the changes
    private void updateOrder() {
        if (currentId == -1) {
            show("Search for an order first, or open one from the Report");
            return;
        }
        if (!editing) {
            editing = true;
            setFieldsEnabled(true);
            btnUpdate.setText("Save Changes");
            show("Fields unlocked. Make your changes, then tap Save Changes.");
            return;
        }
        if (!validateForm()) return;
        showTotal();

        if (db.updateOrder(currentId, name, phone, area, size, qty, delivery, total)) {
            show("Order #" + currentId + " updated");
            editing = false;
            setFieldsEnabled(false);
            btnUpdate.setText("Update");
        } else {
            show("Error: order could not be updated");
        }
    }

    // DELETE: ask for confirmation, then delete the order from the database
    private void confirmDelete() {
        if (currentId == -1) {
            show("Search for an order first, or open one from the Report");
            return;
        }
        new AlertDialog.Builder(this)
                .setTitle("Delete Order #" + currentId)
                .setMessage("This order will be permanently deleted. Continue?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    if (db.deleteOrder(currentId)) {
                        show("Order #" + currentId + " deleted");
                        resetForm();
                    } else {
                        show("Error: order could not be deleted");
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    // RESET: remove all contents from the fields and go back to "new order" mode
    private void resetForm() {
        etSearchId.setText("");
        etName.setText("");
        etPhone.setText("");
        etQty.setText("");
        layoutSearchId.setError(null);
        layoutName.setError(null);
        layoutPhone.setError(null);
        layoutQty.setError(null);
        spinnerArea.setSelection(0);
        spinnerSize.setSelection(0);
        rbStandard.setChecked(true);
        txtTotal.setText(formatOmr(0));
        txtBreakdown.setText("Tap Calculate to see the price");

        currentId = -1;
        editing = false;
        btnUpdate.setText("Update");
        setFieldsEnabled(true);
        updateButtons();
        etName.requestFocus();
    }

    // ===================== HELPERS =====================

    // Load one order from the database into the form (fields locked).
    // Returns false if no order has that ID.
    private boolean loadOrder(int id) {
        try (Cursor c = db.getOrderById(id)) {
            if (!c.moveToFirst()) return false;

            etName.setText(c.getString(c.getColumnIndexOrThrow(DatabaseHelper.COL_NAME)));
            etPhone.setText(c.getString(c.getColumnIndexOrThrow(DatabaseHelper.COL_PHONE)));
            etQty.setText(String.valueOf(c.getInt(c.getColumnIndexOrThrow(DatabaseHelper.COL_QTY))));

            String savedArea = c.getString(c.getColumnIndexOrThrow(DatabaseHelper.COL_AREA));
            String savedSize = c.getString(c.getColumnIndexOrThrow(DatabaseHelper.COL_SIZE));
            String savedDelivery = c.getString(c.getColumnIndexOrThrow(DatabaseHelper.COL_DELIVERY));
            double savedTotal = c.getDouble(c.getColumnIndexOrThrow(DatabaseHelper.COL_TOTAL));

            spinnerArea.setSelection(Math.max(0, Arrays.asList(AREAS).indexOf(savedArea)));
            spinnerSize.setSelection(Math.max(0,
                    Arrays.asList(PriceCalculator.SIZES).indexOf(savedSize)));
            if (PriceCalculator.EXPRESS.equals(savedDelivery)) {
                rbExpress.setChecked(true);
            } else {
                rbStandard.setChecked(true);
            }
            txtTotal.setText(formatOmr(savedTotal));
            txtBreakdown.setText("Saved order - tap Update to edit");

            layoutName.setError(null);
            layoutPhone.setError(null);
            layoutQty.setError(null);
            etSearchId.setText(String.valueOf(id));

            currentId = id;
            editing = false;
            btnUpdate.setText("Update");
            setFieldsEnabled(false); // locked until Update is tapped
            updateButtons();
            return true;
        }
    }

    /**
     * Input validation. Reads every field, shows red errors under wrong fields,
     * and returns true only when all fields are correct.
     * Also works out the total using PriceCalculator.
     */
    private boolean validateForm() {
        layoutName.setError(null);
        layoutPhone.setError(null);
        layoutQty.setError(null);
        boolean valid = true;

        // Customer name: letters and spaces, 3-40 characters
        name = getText(etName).trim();
        if (name.isEmpty()) {
            layoutName.setError("Customer name is required");
            valid = false;
        } else if (!name.matches("[\\p{L} ]{3,40}")) {
            layoutName.setError("Letters and spaces only (3-40)");
            valid = false;
        }

        // Phone: Omani mobile number, 8 digits starting with 7 or 9
        phone = getText(etPhone).trim();
        if (phone.isEmpty()) {
            layoutPhone.setError("Phone number is required");
            valid = false;
        } else if (!phone.matches("[79]\\d{7}")) {
            layoutPhone.setError("Must be 8 digits starting with 7 or 9");
            valid = false;
        }

        // Quantity: whole number from 1 to 100
        String qtyText = getText(etQty).trim();
        qty = 0;
        if (qtyText.isEmpty()) {
            layoutQty.setError("Quantity is required");
            valid = false;
        } else {
            qty = Integer.parseInt(qtyText); // safe: inputType="number", maxLength 3
            if (qty < 1 || qty > 100) {
                layoutQty.setError("Quantity must be between 1 and 100");
                valid = false;
            }
        }

        if (!valid) {
            show("Please correct the highlighted fields");
            return false;
        }

        // Dropdowns and radio buttons always have a value
        area = AREAS[spinnerArea.getSelectedItemPosition()];
        sizeIndex = spinnerSize.getSelectedItemPosition();
        size = PriceCalculator.SIZES[sizeIndex];
        boolean express = rbExpress.isChecked();
        delivery = express ? PriceCalculator.EXPRESS : PriceCalculator.STANDARD;

        total = PriceCalculator.total(sizeIndex, qty, express);
        return true;
    }

    // Show the total and how it was worked out
    private void showTotal() {
        boolean express = rbExpress.isChecked();
        double subtotal = PriceCalculator.subtotal(sizeIndex, qty);
        double fee = PriceCalculator.deliveryFee(qty, express);

        String feeText = fee == 0 ? "FREE delivery (10+ items)" : formatOmr(fee) + " delivery";
        txtTotal.setText(formatOmr(total));
        txtBreakdown.setText(String.format(Locale.US, "%d x %.3f = %s  +  %s",
                qty, PriceCalculator.PRICES[sizeIndex], formatOmr(subtotal), feeText));
    }

    // Lock or unlock all order fields
    private void setFieldsEnabled(boolean enabled) {
        layoutName.setEnabled(enabled);
        layoutPhone.setEnabled(enabled);
        layoutQty.setEnabled(enabled);
        spinnerArea.setEnabled(enabled);
        spinnerSize.setEnabled(enabled);
        rbStandard.setEnabled(enabled);
        rbExpress.setEnabled(enabled);
    }

    // Enable only the buttons that make sense for the current mode
    private void updateButtons() {
        boolean isNew = (currentId == -1);
        setButton(btnInsert, isNew);
        setButton(btnUpdate, !isNew);
        setButton(btnDelete, !isNew);
        toolbar.setSubtitle(isNew ? "New Order" : "Order #" + currentId);
    }

    private void setButton(Button button, boolean enabled) {
        button.setEnabled(enabled);
        button.setAlpha(enabled ? 1f : 0.4f); // faded look when disabled
    }

    private ArrayAdapter<String> makeAdapter(String[] items) {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, items);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        return adapter;
    }

    private String formatOmr(double amount) {
        return String.format(Locale.US, "%.3f OMR", amount);
    }

    private String getText(TextInputEditText field) {
        return field.getText() == null ? "" : field.getText().toString();
    }

    private void show(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }
}
