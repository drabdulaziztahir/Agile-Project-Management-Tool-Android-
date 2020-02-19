package abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Activities;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import android.app.DatePickerDialog;
import android.app.Dialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.provider.MediaStore;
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
import java.util.Locale;

import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBase.MyFireBase;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBaseModels.Model_Sprint;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.R;

public class Activity_Create_Sprint2 extends AppCompatActivity {
    Button btn_next2;
    boolean isStartDateSelected, isEndDateSelected;
    TextView tvStartDate, tvEndDate;
    Calendar calendar;
    Date date;
    DatePickerTimeline end_date_picker;
    DatePickerTimeline start_date_picker;
    TextView tvTextEndDate;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity__create__sprint2);

        isStartDateSelected = isEndDateSelected = false;

        tvEndDate = findViewById(R.id.textView14);
        tvStartDate = findViewById(R.id.textView13);
        tvTextEndDate = findViewById(R.id.textView12);

        tvEndDate.setVisibility(View.GONE);
        tvTextEndDate.setVisibility(View.GONE);


        calendar = Calendar.getInstance();
        date = calendar.getTime();
        calendar.setTime(date);

        Log.d("mytag", date + "::::");
        Log.d("mytag", Calendar.getInstance(Locale.getDefault()).getTime() + " ::");


        btn_next2 = findViewById(R.id.btn_next2);
        btn_next2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (Activity_Create_Sprint1.sprintToCreate.getStartDate() != null) {
                    if (Activity_Create_Sprint1.sprintToCreate.getEndDate() != null) {

                        Intent intent = new Intent(Activity_Create_Sprint2.this, Activity_Create_Sprint_3.class);
                        startActivity(intent);
                        Log.d("zzzzzzzzzzzz", "Finishing second activity");
                        finish();

                    } else {
                        Toast.makeText(Activity_Create_Sprint2.this, "Select End Date", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(Activity_Create_Sprint2.this, "Select Start Date", Toast.LENGTH_SHORT).show();
                }

            }
        });


        end_date_picker = findViewById(R.id.end_date_picker);
        end_date_picker.setVisibility(View.GONE);
        start_date_picker = findViewById(R.id.start_date_picker);
        start_date_picker.setElevation(10);

        // Set a Start date (Default, 1 Jan 1970)
        start_date_picker.setInitialDate(calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH));
        // Set a date Selected Listener
        start_date_picker.setOnDateSelectedListener(new OnDateSelectedListener() {
            @Override
            public void onDateSelected(final int year, final int month, final int day, int dayOfWeek) {

                end_date_picker.setVisibility(View.GONE);
                tvEndDate.setVisibility(View.GONE);
                tvTextEndDate.setVisibility(View.GONE);

                AlertDialog.Builder builder = new AlertDialog.Builder(Activity_Create_Sprint2.this)
                        .setTitle("Please Confirm Start Date")
                        .setCancelable(false)
                        .setPositiveButton("Confirm", new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {

                                ///end_date_picker.setInitialDate(year, month, day + 1);
                                tvStartDate.setText(day + "/" + month+1 + "/" + year);
                                Activity_Create_Sprint1.sprintToCreate.setStartDate(day + "/" + (month+1) + "/" + year);


                                ///handling end date
                                setupEndDate(day+1, month, year);

                            }
                        }).setNegativeButton("Reselect", new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                dialog.dismiss();
                            }
                        });
                builder.create();
                builder.show();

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

    private void setupEndDate(int day, int month, int year) {
        end_date_picker.setFocusable(false);
        end_date_picker.setVisibility(View.VISIBLE);
        tvEndDate.setVisibility(View.VISIBLE);
        tvEndDate.setText("Selected Date");
        tvTextEndDate.setVisibility(View.VISIBLE);
        Date[] dates = {Calendar.getInstance().getTime()};
        end_date_picker.deactivateDates(dates);
        end_date_picker.setInitialDate(year, month, day);
        end_date_picker.refreshDrawableState();


        // Set a date Selected Listener
        end_date_picker.setOnDateSelectedListener(new OnDateSelectedListener() {
            @Override
            public void onDateSelected(final int year, final int month, final int day, int dayOfWeek) {
                // Do Something

                AlertDialog.Builder builder = new AlertDialog.Builder(Activity_Create_Sprint2.this)
                        .setTitle("Please Confirm End Date")
                        .setCancelable(false)
                        .setPositiveButton("Confirm", new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                tvEndDate.setText(day + "/" + month+1 + "/" + year);
                                Activity_Create_Sprint1.sprintToCreate.setEndDate(day + "/" + (month+1) + "/" + year);

                            }
                        })
                        .setNegativeButton("Reselect", new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                dialog.dismiss();
                            }
                        });
                builder.create();
                builder.show();

            }

            @Override
            public void onDisabledDateSelected(int year, int month, int day, int dayOfWeek, boolean isDisabled) {
                // Do Something
            }
        });

    }
}
