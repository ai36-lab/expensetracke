package com.example.riyad;

//public class PrefHelper {
//}
import android.content.Context;
import android.content.SharedPreferences;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class PrefHelper {
    private static final String PREF_NAME = "ExpenseAppPrefs";
    private static final String KEY_DATA = "expense_list";

    public static void saveExpenses(Context context, List<Expense> list) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        Gson gson = new Gson();
        String json = gson.toJson(list);
        editor.putString(KEY_DATA, json);
        editor.apply();
    }

    public static List<Expense> getExpenses(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        String json = prefs.getString(KEY_DATA, null);
        Type type = new TypeToken<ArrayList<Expense>>() {}.getType();
        List<Expense> list = new Gson().fromJson(json, type);
        return list == null ? new ArrayList<>() : list;
    }
}