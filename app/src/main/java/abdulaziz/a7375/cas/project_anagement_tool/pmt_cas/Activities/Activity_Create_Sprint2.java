package abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Activities;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;

import com.vivekkaushik.datepicker.DatePickerTimeline;
import com.vivekkaushik.datepicker.OnDateSelectedListener;

import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.R;

public class Activity_Create_Sprint2 extends AppCompatActivity {
    Button btn_next2;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity__create__sprint2);

        btn_next2 = findViewById(R.id.btn_next2);
        btn_next2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(Activity_Create_Sprint2.this, Activity_Create_Sprint_3.class));
            }
        });

        DatePickerTimeline start_date_picker = findViewById(R.id.start_date_picker);

        // Set a Start date (Default, 1 Jan 1970)
        start_date_picker.setInitialDate(2019, 3, 21);

        // Set a date Selected Listener
        start_date_picker.setOnDateSelectedListener(new OnDateSelectedListener() {
            @Override
            public void onDateSelected(int year, int month, int day, int dayOfWeek) {
                // Do Something
            }

            @Override
            public void onDisabledDateSelected(int year, int month, int day, int dayOfWeek, boolean isDisabled) {
                // Do Something
            }
        });


        DatePickerTimeline end_date_picker = findViewById(R.id.end_date_picker);
// Set a Start date (Default, 1 Jan 1970)
        end_date_picker.setInitialDate(2019, 3, 21);
// Set a date Selected Listener
        end_date_picker.setOnDateSelectedListener(new OnDateSelectedListener() {
            @Override
            public void onDateSelected(int year, int month, int day, int dayOfWeek) {
                // Do Something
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
