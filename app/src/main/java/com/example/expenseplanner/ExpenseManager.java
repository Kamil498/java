package com.example.expenseplanner;

import android.content.Context;
import android.content.SharedPreferences;
import android.widget.Toast;
import org.json.JSONException;
import org.json.JSONObject;

public class ExpenseManager {

    private static final String PREF_NAME = "ExpensePrefs";
    private Context context;

    public ExpenseManager(Context context) {
        this.context = context;
    }

    private String getKey(String month, String year) {
        return "Expenses_" + year + "_" + month;
    }

    public void saveExpenses(String month, String year, ExpenseData data) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();

        try {
            JSONObject obj = new JSONObject();
            obj.put("restoration", data.getRestoration());
            obj.put("personal", data.getPersonal());
            obj.put("power", data.getPower());
            obj.put("car", data.getCar());
            obj.put("casino", data.getCasino());
            obj.put("saving", data.getSaving());

            editor.putString(getKey(month, year), obj.toString());
            editor.apply();
            Toast.makeText(context, "Wydatki zapisane w " + month + "/" + year, Toast.LENGTH_SHORT).show();

        } catch (JSONException e) {
            Toast.makeText(context, "Błąd zapisu!", Toast.LENGTH_SHORT).show();
        }
    }

    public ExpenseData loadExpenses(String month, String year) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        String key = getKey(month, year);
        String json = prefs.getString(key, null);

        if (json == null) {
            return null;
        }

        try {
            JSONObject obj = new JSONObject(json);
            ExpenseData data = new ExpenseData();
            data.setRestoration(obj.getDouble("restoration"));
            data.setPersonal(obj.getDouble("personal"));
            data.setPower(obj.getDouble("power"));
            data.setCar(obj.getDouble("car"));
            data.setCasino(obj.getDouble("casino"));
            data.setSaving(obj.getDouble("saving"));
            return data;

        } catch (JSONException e) {
            return null;
        }
    }

    public boolean exists(String month, String year) {
        return loadExpenses(month, year) != null;
    }

    public void deleteExpenses(String month, String year) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        editor.remove(getKey(month, year));
        editor.apply();
        Toast.makeText(context, "Usunięto wydatki za " + month + "/" + year, Toast.LENGTH_SHORT).show();
    }
}