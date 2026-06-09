package com.example.expenseplanner;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.myapplication.R;

public class MainActivity extends AppCompatActivity {

    private Spinner spinnerMonth;
    private EditText editTextYear;
    private EditText editRestoration, editPersonal, editPower, editCar, editCasino, editSaving;
    private Button buttonAdd, buttonEdit, buttonDelete;
    private TextView textViewStatus;

    private ExpenseManager expenseManager;

    private final String[] MONTHS = {
            "01", "02", "03", "04", "05", "06",
            "07", "08", "09", "10", "11", "12"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        expenseManager = new ExpenseManager(this);

        spinnerMonth = findViewById(R.id.spinnerMonth);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                MONTHS
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerMonth.setAdapter(adapter);

        editTextYear = findViewById(R.id.editTextYear);

        editRestoration = findViewById(R.id.editRestoration);
        editPersonal = findViewById(R.id.editPersonal);
        editPower = findViewById(R.id.editPower);
        editCar = findViewById(R.id.editCar);
        editCasino = findViewById(R.id.editCasino);
        editSaving = findViewById(R.id.editSaving);

        buttonAdd = findViewById(R.id.buttonAdd);
        buttonEdit = findViewById(R.id.buttonEdit);
        buttonDelete = findViewById(R.id.buttonDelete);
        textViewStatus = findViewById(R.id.textViewStatus);

        buttonAdd.setOnClickListener(v -> addExpenses());
        buttonEdit.setOnClickListener(v -> editExpensesDialog());
        buttonDelete.setOnClickListener(v -> deleteExpenses());

        // Kiedy zmienisz miesiąc na spinnerze – próbujemy załadować dane
        spinnerMonth.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(android.widget.AdapterView<?> parent, android.view.View view, int position, long id) {
                loadExistingExpenses();
            }

            @Override
            public void onNothingSelected(android.widget.AdapterView<?> parent) {
                // nic
            }
        });

        // Kiedy zmienisz rok – też spróbujemy odświeżyć dane
        editTextYear.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) { }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) { }

            @Override
            public void afterTextChanged(Editable s) {
                loadExistingExpenses();
            }
        });

        // Startowo – jeśli rok wpisany, spróbuj załadować
        loadExistingExpenses();
    }

    private void loadExistingExpenses() {
        if (spinnerMonth.getSelectedItemPosition() == android.widget.AdapterView.INVALID_POSITION) {
            return;
        }

        String month = getSelectedMonth();
        String year = editTextYear.getText().toString().trim();

        if (year.isEmpty()) {
            textViewStatus.setText("Podaj rok (YYYY).");
            return;
        }

        if (!isValidYear(year)) return;

        ExpenseData data = expenseManager.loadExpenses(month, year);
        if (data != null) {
            setFields(data);
            textViewStatus.setText("Załadowano wydatki za " + month + "/" + year);
        } else {
            resetFields();
            textViewStatus.setText("Brak wydatków za " + month + "/" + year);
        }
    }

    private String getSelectedMonth() {
        return MONTHS[spinnerMonth.getSelectedItemPosition()];
    }

    private boolean isValidYear(String year) {
        if (year.length() != 4) {
            textViewStatus.setText("Rok musi mieć 4 cyfry!");
            return false;
        }
        try {
            Integer.parseInt(year);
        } catch (NumberFormatException e) {
            textViewStatus.setText("Rok musi być liczbą!");
            return false;
        }
        return true;
    }

    private Boolean validateFields() {
        try {
            double r = parseDouble(editRestoration.getText().toString());
            double p = parseDouble(editPersonal.getText().toString());
            double w = parseDouble(editPower.getText().toString());
            double c = parseDouble(editCar.getText().toString());
            double cas = parseDouble(editCasino.getText().toString());
            double s = parseDouble(editSaving.getText().toString());

            if (r < 0 || p < 0 || w < 0 || c < 0 || cas < 0 || s < 0) {
                textViewStatus.setText("Wpisz tylko nieujemne liczby!");
                return false;
            }
        } catch (NumberFormatException e) {
            textViewStatus.setText("Wpisz tylko liczby w polach!");
            return false;
        }
        return true;
    }

    private double parseDouble(String s) {
        if (s.isEmpty()) return 0.0;
        return Double.parseDouble(s);
    }

    private void addExpenses() {
        String month = getSelectedMonth();
        String year = editTextYear.getText().toString().trim();

        if (!isValidYear(year)) return;
        if (!validateFields()) return;

        ExpenseData data = new ExpenseData();
        data.setRestoration(parseDouble(editRestoration.getText().toString()));
        data.setPersonal(parseDouble(editPersonal.getText().toString()));
        data.setPower(parseDouble(editPower.getText().toString()));
        data.setCar(parseDouble(editCar.getText().toString()));
        data.setCasino(parseDouble(editCasino.getText().toString()));
        data.setSaving(parseDouble(editSaving.getText().toString()));

        expenseManager.saveExpenses(month, year, data);
        loadExistingExpenses();
    }

    private void editExpensesDialog() {
        String month = getSelectedMonth();
        String year = editTextYear.getText().toString().trim();

        if (!isValidYear(year)) return;
        if (!expenseManager.exists(month, year)) {
            textViewStatus.setText("Nie ma wydatków w tym miesiącu!");
            return;
        }

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Edycja wydatków")
                .setItems(new String[]{"Edytuj pola", "Usuń miesiąc"}, (dialog, which) -> {
                    if (which == 0) {
                        loadExistingExpenses();
                    } else if (which == 1) {
                        deleteExpenses();
                        resetFields();
                    }
                    dialog.dismiss();
                });
        builder.show();
    }

    private void deleteExpenses() {
        String month = getSelectedMonth();
        String year = editTextYear.getText().toString().trim();

        if (!isValidYear(year)) return;
        if (expenseManager.exists(month, year)) {
            expenseManager.deleteExpenses(month, year);
            resetFields();
            textViewStatus.setText("Usunięto wydatki za " + month + "/" + year);
        } else {
            textViewStatus.setText("W tym miesiącu nie ma wydatków!");
        }
    }

    private void setFields(ExpenseData data) {
        editRestoration.setText(String.format("%.2f", data.getRestoration()));
        editPersonal.setText(String.format("%.2f", data.getPersonal()));
        editPower.setText(String.format("%.2f", data.getPower()));
        editCar.setText(String.format("%.2f", data.getCar()));
        editCasino.setText(String.format("%.2f", data.getCasino()));
        editSaving.setText(String.format("%.2f", data.getSaving()));
    }

    private void resetFields() {
        editRestoration.setText("");
        editPersonal.setText("");
        editPower.setText("");
        editCar.setText("");
        editCasino.setText("");
        editSaving.setText("");
    }
}