package com.example.d308vacations.UI;

import android.app.AlarmManager;
import android.app.DatePickerDialog;
import android.app.PendingIntent;
import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.d308vacations.R;
import com.example.d308vacations.database.Repository;
import com.example.d308vacations.entities.Excursion;
import com.example.d308vacations.entities.Vacation;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class ExcursionDetails extends AppCompatActivity {
    EditText ExcursionName;
    Button ExcursionDateButton;
    String excursionName;
    String excursionDate;
    int excursionID;
    int vacationID;
    Excursion thisExcursion;
    Vacation existingVacation;
    Repository repository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_excursion_details);

        repository = new Repository(getApplication());

        Intent intent = getIntent();
        vacationID = getIntent().getIntExtra("vacationID", -1);
        excursionID = getIntent().getIntExtra("excursionID", -1);
        excursionName = getIntent().getStringExtra("excursionName");
        excursionDate = getIntent().getStringExtra("excursionDate");

        ExcursionName = findViewById(R.id.ExcursionName);
        ExcursionDateButton = findViewById(R.id.ExcursionDateButton);

        if (excursionName != null) {
            ExcursionName.setText(excursionName);
        }

        if (excursionDate != null) {
            ExcursionDateButton.setText(excursionDate);
        }
        existingVacation = repository.getVacationByID(vacationID);

        ExcursionDateButton.setOnClickListener(v -> showExcursionDate());

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    private void showExcursionDate() {
        Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(this,
                (view, selectedYear, selectedMonth, selectedDay) -> {
            String selectedDate = (selectedMonth + 1) + "/" + selectedDay + "/" + selectedYear;
            ExcursionDateButton.setText(selectedDate);
                }, year, month, day
        );
        datePickerDialog.show();
    }

    private boolean isValidExcursion (String selectedDate) {
        if (existingVacation == null) {
            return true;
        }
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("MM/dd/yyyy", Locale.US);
        try {
            Date excursionDate = simpleDateFormat.parse(selectedDate);
            Date startDate = simpleDateFormat.parse(existingVacation.getStartDate());
            Date endDate = simpleDateFormat.parse(existingVacation.getEndDate());

            return !excursionDate.before(startDate) && !excursionDate.after(endDate);
        } catch (ParseException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_excursion_details, menu);
        return true;
    }

    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home){
            onBackPressed();
            return true;
        }
        if(item.getItemId()== R.id.excursionSave){
            String name = ExcursionName.getText().toString();
            String date = ExcursionDateButton.getText().toString();

            if (date.equals("Select")) {
                Toast.makeText(this,"Please select a date", Toast.LENGTH_SHORT).show();
                return true;
            }

            if (!isValidExcursion(date)) {
                Toast.makeText(this,"Excursion must occur during vacation dates",
                        Toast.LENGTH_SHORT).show();
                return true;
            }
            Excursion excursion;
            if (excursionID == -1) {
                if (repository.getmAllExcursions().size() == 0) excursionID = 1;
                else excursionID = repository.getmAllExcursions().get(repository.getmAllExcursions().size() -1).getExcursionID() + 1;
                excursion = new Excursion(excursionID, ExcursionName.getText().toString(), ExcursionDateButton.getText().toString(), vacationID);
                repository.insert(excursion);
                this.finish();
            }
            else {
                excursion = new Excursion(excursionID, ExcursionName.getText().toString(), ExcursionDateButton.getText().toString(), vacationID);
                repository.update(excursion);
                this.finish();
            }
            return  true;
        }
         if (item.getItemId() == R.id.deleteExcursion) {
             for (Excursion e : repository.getmAllExcursions()) {
                 if (e.getExcursionID() == excursionID) {
                     thisExcursion = e;
                     repository.delete(thisExcursion);
                     Toast.makeText(ExcursionDetails.this, thisExcursion.getExcursionName() + " has been deleted", Toast.LENGTH_SHORT).show();
                 }
             } finish();
         }

        if (item.getItemId() == R.id.setExcursionAlert) {
            String excursionDate = ExcursionDateButton.getText().toString();
            SimpleDateFormat simpleDateFormat = new SimpleDateFormat(excursionDate, Locale.US);
            Date excursionAlarm = null;
            try {
                excursionAlarm = simpleDateFormat.parse(excursionDate);

                Long startTriggerTime = excursionAlarm.getTime();

                Intent intent = new Intent(ExcursionDetails.this, MyReceiver.class);
                intent.setAction("ACTION_START_EXCURSION");
                intent.putExtra("alertMessage", excursionName + " excursion starts today!");
                PendingIntent excursionIntent = PendingIntent.getBroadcast(ExcursionDetails.this, ++MainActivity.numAlert, intent, PendingIntent.FLAG_IMMUTABLE);
                AlarmManager alarmManager = (AlarmManager) getSystemService(ALARM_SERVICE);
                alarmManager.set(AlarmManager.RTC_WAKEUP, startTriggerTime, excursionIntent);

                Toast.makeText(this,"You will be notified when your excursion begins", Toast.LENGTH_LONG).show();

            } catch (Exception e) {
                e.printStackTrace();
            }
            finish();
        }
        return super.onOptionsItemSelected(item);
    }
}