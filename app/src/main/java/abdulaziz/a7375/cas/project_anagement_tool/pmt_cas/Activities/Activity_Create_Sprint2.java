package abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Activities;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.vivekkaushik.datepicker.DatePickerTimeline;
import com.vivekkaushik.datepicker.OnDateSelectedListener;

import java.util.Calendar;
import java.util.Date;

import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBase.MyFireBase;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBaseModels.Model_Sprint;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.R;

public class Activity_Create_Sprint2 extends AppCompatActivity {
    Button btn_next2;
    boolean isStartDateSelected, isEndDateSelected;
    TextView tvStartDate, tvEndDate;
    Date date;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity__create__sprint2);

        isStartDateSelected = isEndDateSelected = false;

        tvEndDate = findViewById(R.id.textView14);
        tvStartDate = findViewById(R.id.textView13);
        date = Calendar.getInstance().getTime();



        btn_next2 = findViewById(R.id.btn_next2);
        btn_next2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (Activity_Create_Sprint1.sprintToCreate.getStartDate() != null) {
                    if (Activity_Create_Sprint1.sprintToCreate.getEndDate() != null) {

                        Intent intent  = new Intent(Activity_Create_Sprint2.this, Activity_Create_Sprint_3.class);
                        startActivity(intent);
                        Log.d("zzzzzzzzzzzz","Finishing second activity");
                        finish();

                    } else {
                        Toast.makeText(Activity_Create_Sprint2.this, "Select End Date", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(Activity_Create_Sprint2.this, "Select Start Date", Toast.LENGTH_SHORT).show();
                }

            }
        });

        DatePickerTimeline start_date_picker = findViewById(R.id.start_date_picker);

        // Set a Start date (Default, 1 Jan 1970)
        start_date_picker.setInitialDate(date.getYear(), date.getMonth(), date.getDay());

        // Set a date Selected Listener
        start_date_picker.setOnDateSelectedListener(new OnDateSelectedListener() {
            @Override
            public void onDateSelected(int year, int month, int day, int dayOfWeek) {
                tvStartDate.setText(day + "/" + month + "/" + year);
                Activity_Create_Sprint1.sprintToCreate.setStartDate(day + "/" + month + "/" + year);
            }

            @Override
            public void onDisabledDateSelected(int year, int month, int day, int dayOfWeek, boolean isDisabled) {
                // Do Something
            }
        });


        DatePickerTimeline end_date_picker = findViewById(R.id.end_date_picker);

        // Set a Start date (Default, 1 Jan 1970)
        end_date_picker.setInitialDate(date.getYear(), date.getMonth(), date.getDay());

        // Set a date Selected Listener
        end_date_picker.setOnDateSelectedListener(new OnDateSelectedListener() {
            @Override
            public void onDateSelected(int year, int month, int day, int dayOfWeek) {
                // Do Something
                tvEndDate.setText(day + "/" + month + "/" + year);
                Activity_Create_Sprint1.sprintToCreate.setEndDate(day + "/" + month + "/" + year);
            }

            @Override
            public void onDisabledDateSelected(int year, int month, int day, int dayOfWeek, boolean isDisabled) {
                // Do Something
            }
        });


// Disable date
        //Date[] dates = {Calendar.getInstance().getTime()};
        //end_date_picker.deactivateDates(dates);
    }
}
