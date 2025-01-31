package com.example.d308vacations.UI;

import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.EditText;
import android.widget.TextView;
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

import org.w3c.dom.Text;

public class ExcursionDetails extends AppCompatActivity {
    EditText ExcursionName;
    EditText ExcursionDate;
    int excursionID;
    int vacationID;
    Repository repository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_excursion_details);

        ExcursionName = findViewById(R.id.ExcursionName);
        ExcursionDate = findViewById(R.id.ExcursionDate);
        repository = new Repository(getApplication());

        vacationID = getIntent().getIntExtra("vacationID", -1);
        excursionID = getIntent().getIntExtra("excursionID", -1);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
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
            Excursion excursion;
            if (excursionID == -1) {
                if (repository.getmAllExcursions().size() == 0) excursionID = 1;
                else excursionID = repository.getmAllExcursions().get(repository.getmAllExcursions().size() -1).getExcursionID() + 1;
                excursion = new Excursion(excursionID, ExcursionName.getText().toString(), ExcursionDate.getText().toString(), vacationID);
                repository.insert(excursion);
                this.finish();
            }
            else {
                excursion = new Excursion(excursionID, ExcursionName.getText().toString(), ExcursionDate.getText().toString(), vacationID);
                repository.update(excursion);
                this.finish();
            }
            return  true;
        }
         if (item.getItemId() == R.id.deleteExcursion) {
             if (excursionID != -1) {
                 Excursion excursion = repository.getExcursionByID(excursionID);
                 if (excursion != null) {
                     repository.delete(excursion);
                     Toast.makeText(this, "Excursion has been deleted", Toast.LENGTH_SHORT).show();
                     finish();
                 }
             }
             return true;
         }
         return super.onOptionsItemSelected(item);
    }
}