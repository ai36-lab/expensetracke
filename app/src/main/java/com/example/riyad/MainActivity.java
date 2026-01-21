package com.example.riyad;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class MainActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private ExpenseAdapter adapter;
    private List<Expense> expenseList;
    private TextView tvTotalSummary;
    private EditText etSearch;
    private Spinner spinnerFilter, spinnerTimeFilter;

    private final String[] categories = {"All", "Food", "Transport", "Bills", "Shopping", "Others"};
    private final String[] timeFilters = {"All Time", "Weekly", "Monthly"}; // নতুন ফিল্টার অপশন

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Init Views
        recyclerView = findViewById(R.id.recyclerView);
        tvTotalSummary = findViewById(R.id.tvTotalSummary);
        etSearch = findViewById(R.id.etSearch);
        spinnerFilter = findViewById(R.id.spinnerFilter);
        spinnerTimeFilter = findViewById(R.id.spinnerTimeFilter); // নতুন স্পিনার
        FloatingActionButton fab = findViewById(R.id.fabAdd);

        expenseList = PrefHelper.getExpenses(this);

        // Setup Spinners
        setupSpinner(spinnerFilter, categories);
        setupSpinner(spinnerTimeFilter, timeFilters);

        // Setup Adapter
        adapter = new ExpenseAdapter(this, expenseList, new ExpenseAdapter.OnItemClickListener() {
            @Override
            public void onEdit(Expense expense, int position) {
                showAddEditDialog(expense);
            }

            @Override
            public void onDelete(Expense expense, int position) {
                // Confirm Delete Dialog
                new AlertDialog.Builder(MainActivity.this)
                        .setTitle("Delete Expense")
                        .setMessage("Are you sure you want to delete this expense?")
                        .setPositiveButton("Delete", (dialog, which) -> {
                            expenseList.remove(expense);
                            saveAndRefresh();
                            Toast.makeText(MainActivity.this, "Deleted", Toast.LENGTH_SHORT).show();
                        })
                        .setNegativeButton("Cancel", null)
                        .show();
            }
        });

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);
        updateSummary();

        // Listeners
        fab.setOnClickListener(v -> showAddEditDialog(null));

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) { applyFilter(); }
            @Override
            public void afterTextChanged(Editable s) {}
        });

        // Filter Listeners
        AdapterView.OnItemSelectedListener filterListener = new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) { applyFilter(); }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        };

        spinnerFilter.setOnItemSelectedListener(filterListener);
        spinnerTimeFilter.setOnItemSelectedListener(filterListener);
    }

    private void setupSpinner(Spinner spinner, String[] items) {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, items);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(adapter);
    }

    private void applyFilter() {
        String query = etSearch.getText().toString();
        String category = spinnerFilter.getSelectedItem().toString();
        String timeFilter = spinnerTimeFilter.getSelectedItem().toString();

        adapter.filter(query, category, timeFilter);

        // Update summary based on visible items
        tvTotalSummary.setText(String.format("%.2f BDT", adapter.getTotalAmount()));
    }

    private void saveAndRefresh() {
        PrefHelper.saveExpenses(this, expenseList);
        // We need to update the original list in adapter before re-filtering
        adapter.updateList(expenseList);
        applyFilter();
    }

    private void updateSummary() {
        tvTotalSummary.setText(String.format("%.2f BDT", adapter.getTotalAmount()));
    }

    // showAddEditDialog method remains SAME as before...
    private void showAddEditDialog(Expense expenseToEdit) {
        // ... (পূর্বের ডায়ালগ কোডটি এখানে ব্যবহার করো)
        // শুধু মনে রেখো, নতুন Expense তৈরি করার সময় System.currentTimeMillis()
        // দিয়েই আমরা ডেট, টাইম, বার সব পেয়ে যাচ্ছি।

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View view = getLayoutInflater().inflate(R.layout.dialog_add_expense, null);
        builder.setView(view);

        EditText etTitle = view.findViewById(R.id.etDialogTitle);
        EditText etAmount = view.findViewById(R.id.etDialogAmount);
        Spinner spinner = view.findViewById(R.id.spinnerDialogCategory);

        String[] dialogCats = {"Food", "Transport", "Bills", "Shopping", "Others"};
        ArrayAdapter<String> catAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, dialogCats);
        spinner.setAdapter(catAdapter);

        if (expenseToEdit != null) {
            etTitle.setText(expenseToEdit.getTitle());
            etAmount.setText(String.valueOf(expenseToEdit.getAmount()));
            for(int i=0; i<dialogCats.length; i++) {
                if(dialogCats[i].equals(expenseToEdit.getCategory())) {
                    spinner.setSelection(i);
                    break;
                }
            }
        }

        builder.setPositiveButton(expenseToEdit == null ? "Add" : "Update", (dialog, which) -> {
            String title = etTitle.getText().toString();
            String amountStr = etAmount.getText().toString();
            String category = spinner.getSelectedItem().toString();

            if (title.isEmpty() || amountStr.isEmpty()) return;

            double amount = Double.parseDouble(amountStr);

            if (expenseToEdit == null) {
                String id = UUID.randomUUID().toString();
                // Saving current time stores Date, Time, and Day implicitly
                expenseList.add(0, new Expense(id, title, amount, category, System.currentTimeMillis()));
            } else {
                expenseToEdit.setTitle(title);
                expenseToEdit.setAmount(amount);
                expenseToEdit.setCategory(category);
            }
            saveAndRefresh();
        });
        builder.setNegativeButton("Cancel", null);
        builder.create().show();
    }
}