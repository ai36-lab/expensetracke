package com.example.riyad;

//public class ExpenseAdapter {
//}
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ExpenseAdapter extends RecyclerView.Adapter<ExpenseAdapter.ViewHolder> {

    private List<Expense> originalList;
    private List<Expense> filteredList;
    private Context context;
    private OnItemClickListener listener;

    public interface OnItemClickListener {
        void onEdit(Expense expense, int position);
        void onDelete(Expense expense, int position);
    }

    public ExpenseAdapter(Context context, List<Expense> list, OnItemClickListener listener) {
        this.context = context;
        this.originalList = list;
        this.filteredList = new ArrayList<>(list);
        this.listener = listener;
    }

    // Filter Logic Updated for Time
    public void filter(String query, String category, String timeFilter) {
        List<Expense> temp = new ArrayList<>();
        Calendar cal = Calendar.getInstance();
        long currentTime = System.currentTimeMillis();

        for (Expense item : originalList) {
            boolean matchesSearch = item.getTitle().toLowerCase().contains(query.toLowerCase());
            boolean matchesCategory = category.equals("All") || item.getCategory().equals(category);
            boolean matchesTime = true;

            // Time Filter Logic
            long diff = currentTime - item.getDate();
            long daysDiff = diff / (1000 * 60 * 60 * 24);

            if (timeFilter.equals("Weekly")) {
                // Last 7 days
                matchesTime = daysDiff <= 7;
            } else if (timeFilter.equals("Monthly")) {
                // Last 30 days
                matchesTime = daysDiff <= 30;
            }

            if (matchesSearch && matchesCategory && matchesTime) {
                temp.add(item);
            }
        }
        filteredList = temp;
        notifyDataSetChanged();
    }

    public double getTotalAmount() {
        double total = 0;
        for (Expense e : filteredList) {
            total += e.getAmount();
        }
        return total;
    }

    public void updateList(List<Expense> list) {
        this.originalList = list;
        // Re-filter is usually handled by MainActivity calling filter(),
        // but simple reset here works for initial load
        this.filteredList = new ArrayList<>(list);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_expense, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Expense expense = filteredList.get(position);

        holder.tvTitle.setText(expense.getTitle());
        holder.tvAmount.setText(expense.getAmount() + " BDT");
        holder.tvCategory.setText(expense.getCategory());

        // Date Formatting with Day and Time (e.g., "Tue, 20 Jan | 10:30 AM")
        SimpleDateFormat sdf = new SimpleDateFormat("EEE, dd MMM | hh:mm a", Locale.getDefault());
        holder.tvDateTime.setText(sdf.format(new Date(expense.getDate())));

        // Delete Button Click
        holder.btnDelete.setOnClickListener(v -> listener.onDelete(expense, position));

        // Edit Click (Whole Item)
        holder.itemView.setOnClickListener(v -> listener.onEdit(expense, position));
    }

    @Override
    public int getItemCount() {
        return filteredList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvAmount, tvCategory, tvDateTime;
        ImageView btnDelete;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvAmount = itemView.findViewById(R.id.tvAmount);
            tvCategory = itemView.findViewById(R.id.tvCategory);
            tvDateTime = itemView.findViewById(R.id.tvDateTime);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}