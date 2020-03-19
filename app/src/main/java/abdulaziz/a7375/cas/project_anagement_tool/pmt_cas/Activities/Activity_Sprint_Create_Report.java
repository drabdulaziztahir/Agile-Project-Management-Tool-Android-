package abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Activities;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.app.ProgressDialog;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.button.MaterialButton;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Fragment.Fragment_Sprint1;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.R;

public class Activity_Sprint_Create_Report extends AppCompatActivity {

    private String projectKey, sprintId;
    private TextView tvSprintTitle, tvSprintDescription, tvTotalTasks, tvRemainingTasks, tvDoneTasks, tvStartDate, tvEndDate, tvCompletedOnDate;
    private MaterialButton btnSave;
    private int doneTasks = 0, totalTask = 0;
    Calendar calendar;
    Date date;
    String currentDate;
    ProgressDialog progressDialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity__sprint__report);

        progressDialog = new ProgressDialog(this);
        progressDialog.setTitle("Please wait");
        progressDialog.setCanceledOnTouchOutside(false);
        progressDialog.setCancelable(false);
        progressDialog.create();


        //getting ids from intent  from fragment sprint 1
        Intent intent = getIntent();
        projectKey = intent.getStringExtra("projectKey");
        sprintId = intent.getStringExtra("sprintId");

        Log.d("kkkkkkllllllll", projectKey + " ::pkey " + "  ::::sprintd " + sprintId);


        initViews();
        calendar = Calendar.getInstance();
        date = calendar.getTime();
        calendar.setTime(date);
        currentDate = calendar.get(Calendar.DAY_OF_MONTH) + "/" + (calendar.get(Calendar.MONTH) + 1) + "/" + calendar.get(Calendar.YEAR);
        tvCompletedOnDate.setText(currentDate);

        attachListener();


        btnSave.setText("Ok");
        btnSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                if (!(tvSprintTitle.getText().toString().equals("") && totalTask != 0)) {
                    saveReport();
                    finish();
                } else {

                    Toast.makeText(Activity_Sprint_Create_Report.this, "Saving Report Failed", Toast.LENGTH_SHORT).show();
                }

            }
        });


        //   saveReport();

    }


    //saving report in dataBase
    private void saveReport() {
        Map<String, Object> map = new HashMap<>();
        map.put("sprintTitle", tvSprintTitle.getText().toString());
        map.put("sprintDescription", tvSprintDescription.getText().toString());
        map.put("totalTasks", totalTask);
        map.put("doneTasks", doneTasks);
        map.put("remainingTasks", tvRemainingTasks.getText().toString());
        map.put("startDate", tvStartDate.getText().toString());
        map.put("endDate", tvEndDate.getText().toString());
        map.put("completeDate", tvCompletedOnDate.getText().toString());
        FirebaseDatabase.getInstance().getReference("PMT_CAS").child("Sprints").child(projectKey).child(sprintId).child("SprintReport").updateChildren(map).addOnCompleteListener(new OnCompleteListener<Void>() {
            @Override
            public void onComplete(@NonNull Task<Void> task) {

                if (task.isSuccessful()) {
                    Toast.makeText(Activity_Sprint_Create_Report.this, "Report Saved", Toast.LENGTH_SHORT).show();
                    Fragment_Sprint1.activeSprintId = null;
                }
            }
        });


    }


    private void attachListener() {

        progressDialog.show();
        FirebaseDatabase.getInstance().getReference("PMT_CAS").child("Sprints").child(projectKey).child(sprintId).child("SprintInfo").addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                Log.d("mytag", dataSnapshot + "  :::data snapshot");

                if (dataSnapshot.hasChildren()) {

                    tvSprintTitle.setText(dataSnapshot.child("heading").getValue(String.class));
                    tvSprintDescription.setText(dataSnapshot.child("description").getValue(String.class));
                    totalTask = Integer.parseInt(dataSnapshot.child("noOfBacklogs").getValue().toString());
                    tvTotalTasks.setText(totalTask + "");

                    tvStartDate.setText(dataSnapshot.child("startDate").getValue(String.class));
                    tvEndDate.setText(dataSnapshot.child("endDate").getValue(String.class));

                }
                progressDialog.dismiss();

            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                progressDialog.setMessage(databaseError.getMessage());
                progressDialog.dismiss();
            }
        });

        //get backlogs that are involved in this project
        FirebaseDatabase.getInstance().getReference("PMT_CAS").child("Sprints").child(projectKey).child(sprintId).child("SprintBackLogs").addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {


                if (dataSnapshot.hasChildren()) {
                    for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                        String involvedBackLogId = snapshot.getKey();
                        getStatusOfBackLog(involvedBackLogId);
                    }
                    tvRemainingTasks.setText((totalTask - doneTasks) + "");
                    tvDoneTasks.setText(doneTasks + "");
                    progressDialog.dismiss();

                }


            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                progressDialog.setMessage(databaseError.getMessage());
                progressDialog.dismiss();
            }
        });


    }

    //getting status of involved BackLogs
    private void getStatusOfBackLog(String involvedBackLogId) {

        //getting remaining tasks---> tasks whose status is not done
        FirebaseDatabase.getInstance().getReference("PMT_CAS").child("BackLogs").child(projectKey).child(involvedBackLogId).child("BackLogProfile").addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                if (dataSnapshot.hasChildren()) {

                    if (!dataSnapshot.child("currentStatus").getValue(String.class).equals("Done")) {
                        doneTasks++;
                    }
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                progressDialog.setMessage(databaseError.getMessage());
                progressDialog.dismiss();
            }
        });


    }

    private void initViews() {
        tvSprintTitle = findViewById(R.id.tvTitleSprintReport);
        tvSprintDescription = findViewById(R.id.tvDescriptionSprintReport);
        tvTotalTasks = findViewById(R.id.tvTotalTasksSprintReport);
        tvRemainingTasks = findViewById(R.id.tvRemainingTasksSprintReport);
        tvDoneTasks = findViewById(R.id.tvDoneTasksSprintReport);
        tvStartDate = findViewById(R.id.tvStartDateSprintReport);
        tvEndDate = findViewById(R.id.tvEndDateSprintReport);
        tvCompletedOnDate = findViewById(R.id.tvCompletedOnDateSprintReport);
        btnSave = findViewById(R.id.btnSaveReport);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        saveReport();
    }
}
