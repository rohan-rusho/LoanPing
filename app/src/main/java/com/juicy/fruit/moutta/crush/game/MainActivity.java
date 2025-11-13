package com.juicy.fruit.moutta.crush.game;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.appcompat.widget.AppCompatButton;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    private EditText inputPerson, inputAmount;
    private AppCompatButton btnAddReminder, btnResetReminders;
    private RecyclerView listReminders;
    private ReminderAdapter reminderAdapter;
    private ArrayList<Reminder> reminders;

    private static final String PREFS_NAME = "LoanPingPrefs";
    private static final String KEY_REMINDERS = "reminders";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        inputPerson = findViewById(R.id.inputPerson);
        inputAmount = findViewById(R.id.inputAmount);
        btnAddReminder = findViewById(R.id.btnAddReminder);
        btnResetReminders = findViewById(R.id.btnResetReminders);
        listReminders = findViewById(R.id.listReminders);

        reminders = loadReminders();
        reminderAdapter = new ReminderAdapter(reminders);

        listReminders.setLayoutManager(new LinearLayoutManager(this));
        listReminders.setAdapter(reminderAdapter);

        btnAddReminder.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                addReminder();
            }
        });

        btnResetReminders.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                confirmDeletion();
            }
        });
    }

    private void addReminder() {
        String person = inputPerson.getText().toString().trim();
        String amountStr = inputAmount.getText().toString().trim();

        if (TextUtils.isEmpty(person) || TextUtils.isEmpty(amountStr)) {
            Toast.makeText(this, "Please enter name and amount.", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            double amount = Double.parseDouble(amountStr);
            reminders.add(new Reminder(person, amount));
            reminderAdapter.notifyItemInserted(reminders.size() - 1);
            inputPerson.setText("");
            inputAmount.setText("");
            saveReminders();
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Invalid amount entered.", Toast.LENGTH_SHORT).show();
        }
    }

    private void confirmDeletion() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Confirm Delete")
                .setMessage("Delete all reminders?")
                .setPositiveButton("Yes", (dialog, which) -> {
                    reminders.clear();
                    reminderAdapter.notifyDataSetChanged();
                    saveReminders();
                })
                .setNegativeButton("No", null)
                .show();
    }

    private void saveReminders() {
        JSONArray array = new JSONArray();
        for (Reminder r : reminders) {
            JSONObject obj = new JSONObject();
            try {
                obj.put("person", r.person);
                obj.put("amount", r.amount);
                array.put(obj);
            } catch (JSONException e) { /* ignore */ }
        }
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        prefs.edit().putString(KEY_REMINDERS, array.toString()).apply();
    }

    private ArrayList<Reminder> loadReminders() {
        ArrayList<Reminder> loaded = new ArrayList<>();
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        String str = prefs.getString(KEY_REMINDERS, null);
        if (str != null) {
            try {
                JSONArray array = new JSONArray(str);
                for (int i = 0; i < array.length(); i++) {
                    JSONObject obj = array.getJSONObject(i);
                    loaded.add(new Reminder(obj.getString("person"), obj.getDouble("amount")));
                }
            } catch (JSONException e) { /* ignore */ }
        }
        return loaded;
    }

    // Reminder model
    static class Reminder {
        String person;
        double amount;
        Reminder(String person, double amount) {
            this.person = person;
            this.amount = amount;
        }
    }

    // Adapter for RecyclerView
    class ReminderAdapter extends RecyclerView.Adapter<ReminderViewHolder> {
        private ArrayList<Reminder> reminders;

        ReminderAdapter(ArrayList<Reminder> reminders) {
            this.reminders = reminders;
        }

        @Override
        public ReminderViewHolder onCreateViewHolder(android.view.ViewGroup parent, int viewType) {
            View itemView = getLayoutInflater().inflate(android.R.layout.simple_list_item_2, parent, false);
            return new ReminderViewHolder(itemView);
        }

        @Override
        public void onBindViewHolder(ReminderViewHolder holder, int position) {
            Reminder reminder = reminders.get(position);
            holder.title.setText(reminder.person);
            holder.sub.setText("₹" + String.format("%.2f", reminder.amount));
        }

        @Override
        public int getItemCount() {
            return reminders.size();
        }
    }

    class ReminderViewHolder extends RecyclerView.ViewHolder {
        android.widget.TextView title, sub;
        ReminderViewHolder(View itemView) {
            super(itemView);
            title = itemView.findViewById(android.R.id.text1);
            sub = itemView.findViewById(android.R.id.text2);
        }
    }
}