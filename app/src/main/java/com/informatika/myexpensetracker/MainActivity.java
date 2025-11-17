package com.informatika.myexpensetracker;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private RecyclerView rvExpenses;
    private TextView tvTotalAmount;
    private FloatingActionButton fabAdd;
    private ExpenseAdapter adapter;
    private ExpenseManager expenseManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialize views
        rvExpenses = findViewById(R.id.rvExpenses);
        tvTotalAmount = findViewById(R.id.tvTotalAmount);
        fabAdd = findViewById(R.id.fabAdd);

        // Initialize manager
        expenseManager = new ExpenseManager(this);

        // Setup RecyclerView
        setupRecyclerView();

        // Load data
        loadExpenses();

        // FAB click listener
        fabAdd.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AddEditExpenseActivity.class);
            startActivity(intent);
        });
    }

    private void setupRecyclerView() {
        rvExpenses.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ExpenseAdapter(expenseManager.getExpenses(),
                new ExpenseAdapter.OnItemClickListener() {
                    @Override
                    public void onEditClick(Expense expense, int position) {
                        Intent intent = new Intent(MainActivity.this, AddEditExpenseActivity.class);
                        intent.putExtra("EXPENSE_ID", expense.getId());
                        intent.putExtra("EXPENSE_NAME", expense.getName());
                        intent.putExtra("EXPENSE_AMOUNT", expense.getAmount());
                        intent.putExtra("EXPENSE_CATEGORY", expense.getCategory());
                        intent.putExtra("EXPENSE_DATE", expense.getDate());
                        startActivity(intent);
                    }

                    @Override
                    public void onDeleteClick(Expense expense, int position) {
                        showDeleteConfirmation(expense);
                    }
                });
        rvExpenses.setAdapter(adapter);
    }

    private void loadExpenses() {
        List<Expense> expenses = expenseManager.getExpenses();
        adapter.updateData(expenses);
        updateTotalAmount();
    }

    private void updateTotalAmount() {
        double total = expenseManager.getTotalExpenses();
        NumberFormat formatter = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));
        tvTotalAmount.setText(formatter.format(total));
    }

    private void showDeleteConfirmation(Expense expense) {
        new AlertDialog.Builder(this)
                .setTitle("Hapus Transaksi")
                .setMessage("Yakin ingin menghapus transaksi ini?")
                .setPositiveButton("Hapus", (dialog, which) -> {
                    expenseManager.deleteExpense(expense.getId());
                    loadExpenses();
                })
                .setNegativeButton("Batal", null)
                .show();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadExpenses();
    }
}