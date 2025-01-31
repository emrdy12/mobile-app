package com.example.d308vacations.UI;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.d308vacations.R;
import com.example.d308vacations.database.Repository;
import com.example.d308vacations.entities.Excursion;
import com.example.d308vacations.entities.Vacation;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public class VacationDetails extends AppCompatActivity {
    String name;
    String hotelName;
    int vacationID;
    EditText editName;
    EditText editHotelName;
    Vacation vacation;
    int associatedExcursions;
    private String startDate;
    private String endDate;
    private Button StartDateButton;
    private Button EndDateButton;
    Repository repository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_vacation_details);

        vacationID = getIntent().getIntExtra("vacationID", -1);
        String vacationName = getIntent().getStringExtra("vacationName");
        String hotelName = getIntent().getStringExtra("hotelName");
        startDate = getIntent().getStringExtra("startDate");
        endDate = getIntent().getStringExtra("endDate");

        editName = findViewById(R.id.VacationName);
        editHotelName = findViewById(R.id.HotelName);
        editName.setText(vacationName);
        editHotelName.setText(hotelName);
        StartDateButton = findViewById(R.id.StartDateButton);
        EndDateButton = findViewById(R.id.EndDateButton);

        StartDateButton.setOnClickListener(v -> showDatePicker(StartDateButton, true));
        EndDateButton.setOnClickListener(v -> showDatePicker(EndDateButton, false));

        FloatingActionButton fab = findViewById(R.id.floatingActionButton3);

        fab.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(VacationDetails.this, ExcursionDetails.class);
                startActivity(intent);

            }
        });

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        RecyclerView recyclerView = findViewById(R.id.excursionRecyclerView);
        repository = new Repository(getApplication());
        final ExcursionAdapter excursionAdapter = new ExcursionAdapter(this);
        recyclerView.setAdapter(excursionAdapter);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        List<Excursion> allExcursions = repository.getmAllExcursions();

        List<Excursion> filteredExcursions = new ArrayList<>();
        for (Excursion exc : allExcursions){
            if (exc.getVacationID() == vacationID ) {
                filteredExcursions.add(exc);
            }
        }
        excursionAdapter.setExcursions(filteredExcursions);
    }

    public void showDatePicker(Button button, boolean isStartDate) {
        Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(this,
                (view, selectedYear, selectedMonth, selectedDay) -> {
                    String selectedDate = (selectedMonth + 1) + "/" + selectedDay + "/" + selectedYear;
                    button.setText(isStartDate ? "Start Date:" + selectedDate : "End Date: " + selectedDate);
                    if (isStartDate) {
                        startDate = selectedDate;
                    } else {
                        endDate = selectedDate;
                    }
                }, year, month, day
        );
        datePickerDialog.show();
    }
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_vacation_details, menu);
        return true;
    }
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            onBackPressed();
            return true;
        }
        if (item.getItemId() == R.id.vacationsave) {
            Vacation vacation;
            if (vacationID == -1) {
                if (repository.getmAllVacations().size() == 0) vacationID = 1;
                else
                    vacationID = repository.getmAllVacations().get(repository.getmAllVacations().size() - 1).getVacationID() + 1;
                vacation = new Vacation(vacationID, editName.getText().toString(), editHotelName.getText().toString(), startDate, endDate);
                repository.insert(vacation);
                this.finish();
            } else {
                vacation = new Vacation(vacationID, editName.getText().toString(), editHotelName.getText().toString(), startDate, endDate);
                repository.update(vacation);
                this.finish();
            }
            return true;
        }
        if (item.getItemId() == R.id.vacationdelete) {
            for (Vacation v: repository.getmAllVacations()) {
                if (v.getVacationID() == vacationID) {
                    vacation = v;
                }
            }
            associatedExcursions = 0;
            for (Excursion e: repository.getmAllExcursions()) {
                if (e.getVacationID() == vacationID) ++ associatedExcursions;
                }

            if (associatedExcursions == 0) {
                repository.delete(vacation);
                Toast.makeText(VacationDetails.this, "Vacation has been deleted", Toast.LENGTH_SHORT)
                        .show();

                Intent intent = new Intent(VacationDetails.this, VacationList.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(intent);
                finish();
            }
            else {
                Toast.makeText(VacationDetails.this, "Vacation with excursions cannot be deleted", Toast.LENGTH_SHORT).show();
            }
            return true;
        }
        return true;
    }

}