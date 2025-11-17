package com.informatika.myexpensetracker;

import androidx.appcompat.app.AppCompatActivity;
import android.app.DatePickerDialog;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.Toast;
import com.google.android.material.textfield.TextInputEditText;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;
import java.util.UUID;

public class AddEditExpenseActivity extends AppCompatActivity {

    private TextInputEditText etName, etAmount, etDate;
    private Spinner spinnerCategory;
    private Button btnSave;
    private ExpenseManager expenseManager;
    private boolean isEditMode = false;
    private String expenseId;
    private Calendar calendar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_expense);

        // Initialize views
        etName = findViewById(R.id.etName);
        etAmount = findViewById(R.id.etAmount);
        etDate = findViewById(R.id.etDate);
        spinnerCategory = findViewById(R.id.spinnerCategory);
        btnSave = findViewById(R.id.btnSave);

        expenseManager = new ExpenseManager(this);
        calendar = Calendar.getInstance();

        // Setup kategori spinner
        setupCategorySpinner();

        // Setup date picker
        setupDatePicker();

        // Check if edit mode
        checkEditMode();

        // Save button
        btnSave.setOnClickListener(v -> saveExpense());
    }

    private void setupCategorySpinner() {
        String[] categories = {"Makanan", "Transportasi", "Hiburan", "Belanja", "Kesehatan", "Lainnya"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, categories);
        spinnerCategory.setAdapter(adapter);
    }

    private void setupDatePicker() {
        etDate.setOnClickListener(v -> {
            DatePickerDialog datePickerDialog = new DatePickerDialog(
                    AddEditExpenseActivity.this,
                    (view, year, month, dayOfMonth) -> {
                        calendar.set(Calendar.YEAR, year);
                        calendar.set(Calendar.MONTH, month);
                        calendar.set(Calendar.DAY_OF_MONTH, dayOfMonth);
                        updateDateField();
                    },
                    calendar.get(Calendar.YEAR),
                    calendar.get(Calendar.MONTH),
                    calendar.get(Calendar.DAY_OF_MONTH)
            );
            datePickerDialog.show();
        });

        // Set tanggal hari ini
        updateDateField();
    }

    private void updateDateField() {
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
        etDate.setText(sdf.format(calendar.getTime()));
    }

    private void checkEditMode() {
        if (getIntent().hasExtra("EXPENSE_ID")) {
            isEditMode = true;
            setTitle("Edit Transaksi");

            expenseId = getIntent().getStringExtra("EXPENSE_ID");
            etName.setText(getIntent().getStringExtra("EXPENSE_NAME"));
            etAmount.setText(String.valueOf(getIntent().getDoubleExtra("EXPENSE_AMOUNT", 0)));
            etDate.setText(getIntent().getStringExtra("EXPENSE_DATE"));

            String category = getIntent().getStringExtra("EXPENSE_CATEGORY");
            String[] categories = {"Makanan", "Transportasi", "Hiburan", "Belanja", "Kesehatan", "Lainnya"};
            for (int i = 0; i < categories.length; i++) {
                if (categories[i].equals(category)) {
                    spinnerCategory.setSelection(i);
                    break;
                }
            }
        } else {
            setTitle("Tambah Transaksi");
        }
    }

    private void saveExpense() {
        String name = etName.getText().toString().trim();
        String amountStr = etAmount.getText().toString().trim();
        String category = spinnerCategory.getSelectedItem().toString();
        String date = etDate.getText().toString().trim();

        // Validasi
        if (name.isEmpty()) {
            etName.setError("Nama transaksi harus diisi");
            return;
        }

        if (amountStr.isEmpty()) {
            etAmount.setError("Nominal harus diisi");
            return;
        }

        double amount;
        try {
            amount = Double.parseDouble(amountStr);
            if (amount <= 0) {
                etAmount.setError("Nominal harus lebih dari 0");
                return;
            }
        } catch (NumberFormatException e) {
            etAmount.setError("Nominal tidak valid");
            return;
        }

        // Simpan atau update
        if (isEditMode) {
            Expense updatedExpense = new Expense(expenseId, name, amount, category, date);
            expenseManager.updateExpense(expenseId, updatedExpense);
            Toast.makeText(this, "Transaksi berhasil diupdate", Toast.LENGTH_SHORT).show();
        } else {
            String id = UUID.randomUUID().toString();
            Expense newExpense = new Expense(id, name, amount, category, date);
            expenseManager.addExpense(newExpense);
            Toast.makeText(this, "Transaksi berhasil ditambahkan", Toast.LENGTH_SHORT).show();
        }

        finish();
    }
}