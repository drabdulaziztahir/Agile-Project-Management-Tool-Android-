package abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Fragment;

import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.DialogInterface;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.components.YAxis;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;

import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Activities.Activity_AllProjects;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Activities.MainActivity;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBase.MyFireBase;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBaseModels.Model_BackLog;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBaseModels.Model_Project;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBaseModels.Model_Sprint;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.R;

public class Fragment_Project extends Fragment {
    private Model_Project project;
    private TextView tvProjectTitle, tvProjectDescription, tvEstimatedTime, tvTotalBackLogs, tvDoneBackLogs, tvRemainingBackLogs, tvAllSprintHeadings, tvActiveSprintHeading;
    private TextView tvProjectCreatedTime, tvProjectStatus;
    private ImageView ivProjectImage;
    private int totalBackLogs, remainingBacklogs;
    private int doneBacklogs = 0;
    private StringBuffer allSprintsHeadings = new StringBuffer();
    private String activeSprintHeading = "";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_project, null);

        LineChart lineChart = v.findViewById(R.id.line_chart_project);
        tvProjectTitle = v.findViewById(R.id.tvProjectTitle);
        tvProjectDescription = v.findViewById(R.id.tvProjectDescription);
        tvEstimatedTime = v.findViewById(R.id.tvEstimatedTimeProjects);
        tvTotalBackLogs = v.findViewById(R.id.textView31);
        tvDoneBackLogs = v.findViewById(R.id.textView32);
        tvRemainingBackLogs = v.findViewById(R.id.textView33);
        tvAllSprintHeadings = v.findViewById(R.id.all_sprint_headings);
        tvActiveSprintHeading = v.findViewById(R.id.tvActiveSprintHeading);
        ivProjectImage = v.findViewById(R.id.ivImageProject);

        tvProjectCreatedTime = v.findViewById(R.id.textView50);
        tvProjectStatus = v.findViewById(R.id.viewOne);
        tvProjectStatus.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                AlertDialog.Builder alertDialog = new AlertDialog.Builder(getActivity())
                        .setMessage("Select current status of this project.")
                        .setTitle("Project Status")
                        .setCancelable(false)
                        .setPositiveButton("Completed", new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(final DialogInterface dialog, int which) {
                                FirebaseDatabase.getInstance().getReference("PMT_CAS").child("Projects").child(MainActivity.currentCompanyKey).child(MainActivity.projectKey).child("projectStatus").setValue("Completed").addOnCompleteListener(new OnCompleteListener<Void>() {
                                    @Override
                                    public void onComplete(@NonNull Task<Void> task) {
                                        //Toast.makeText(getActivity(), "Marked As Completed", Toast.LENGTH_SHORT).show();
                                        tvProjectStatus.setText("Completed");

                                        //send notification to project Admin

                                        dialog.dismiss();
                                    }
                                });

                            }
                        })
                        .setNegativeButton("Running", new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(final DialogInterface dialog, int which) {
                                FirebaseDatabase.getInstance().getReference("PMT_CAS").child("Projects").child(MainActivity.currentCompanyKey).child(MainActivity.projectKey).child("projectStatus").setValue("Running").addOnCompleteListener(new OnCompleteListener<Void>() {
                                    @Override
                                    public void onComplete(@NonNull Task<Void> task) {
                                        //Toast.makeText(getActivity(), "Marked As Running", Toast.LENGTH_SHORT).show();
                                        //send notification to project Admin

                                        tvProjectStatus.setText("Running");
                                        dialog.dismiss();
                                    }
                                });
                            }
                        });
                alertDialog.create().show();

            }
        });


        final ProgressDialog progressDialog = new ProgressDialog(getContext());
        progressDialog.setTitle("Getting Your Data.\n Please Wait..!!");
        progressDialog.show();
        MyFireBase.PROJECTS_REFERENCE.child(Activity_AllProjects.companyKey).child(MainActivity.projectKey).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                project = dataSnapshot.getValue(Model_Project.class);
                if (project != null) {
                    tvProjectTitle.setText(project.getProjectName());
                    tvProjectDescription.setText(project.getProjectDescription());
                    tvProjectCreatedTime.setText(project.getProjectCreationTime());
                    tvProjectStatus.setText(project.getProjectStatus());
                    //Setting project drawable.
                    switch (project.getProjectDrawableId()) {
                        case 0:  //if no new icon was selected in case no icon was uploaded
                            ivProjectImage.setImageResource(R.drawable.projects);
                            break;
                        case 1:
                            ivProjectImage.setImageResource(R.drawable.project_icon_1);

                            break;

                        case 2:
                            ivProjectImage.setImageResource(R.drawable.project_icon_2);

                            break;
                        case 3:
                            ivProjectImage.setImageResource(R.drawable.project_icon_3);

                            break;
                        case 4:
                            ivProjectImage.setImageResource(R.drawable.project_icon_4);

                            break;
                        case 5:
                            ivProjectImage.setImageResource(R.drawable.project_icon_5);

                            break;
                        case 6:
                            ivProjectImage.setImageResource(R.drawable.project_icon_6);

                            break;
                        case 7:
                            ivProjectImage.setImageResource(R.drawable.project_icon_7);

                            break;
                        case 8:
                            ivProjectImage.setImageResource(R.drawable.project_icon_8);
                    }

                    if (project.getProjectEstimatedTime().isEmpty()) {
                        tvEstimatedTime.setText("Not estimated yet.");
                    } else {
                        tvEstimatedTime.setText(project.getProjectEstimatedTime());
                    }
                }
                progressDialog.dismiss();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {

            }
        });

        //Getting backlogs detail.
        MyFireBase.BACKLOGS_REFERENCE.child(MainActivity.projectKey).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                totalBackLogs = (int) dataSnapshot.getChildrenCount();

                for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                    if (snapshot.child("BackLogProfile").getValue(Model_BackLog.class).getCurrentStatus().equals("Done")) {
                        doneBacklogs++;
                    }
                }
                tvTotalBackLogs.setText(String.valueOf(totalBackLogs));
                tvDoneBackLogs.setText(String.valueOf(doneBacklogs));
                remainingBacklogs = totalBackLogs - doneBacklogs;
                tvRemainingBackLogs.setText(String.valueOf(remainingBacklogs));
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {

            }
        });

        //Getting Sprints Details..
        MyFireBase.SPRINTS_REFERENCE.child(MainActivity.projectKey).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                    Model_Sprint sprint = snapshot.child("SprintInfo").getValue(Model_Sprint.class);
                    if (sprint.getStatus().equals("InProgress")) {
                        activeSprintHeading = sprint.getHeading();
                    }
                    allSprintsHeadings.append("\n" + sprint.getHeading());
                }
                if (allSprintsHeadings.length() >= 1) {
                    tvAllSprintHeadings.setText(allSprintsHeadings.toString());
                } else {
                    tvActiveSprintHeading.setText("0");
                }

                if (!activeSprintHeading.isEmpty()) {
                    tvActiveSprintHeading.setText(activeSprintHeading);
                } else {
                    tvActiveSprintHeading.setText("No active Sprint Found.");
                }

            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {

            }
        });

        ArrayList<Entry> entries = new ArrayList<>();
        entries.add(new Entry(0, 4));
        entries.add(new Entry(1, 1));
        entries.add(new Entry(2, 2));
        entries.add(new Entry(3, 4));

        LineDataSet dataSet = new LineDataSet(entries, "Customized values");
        dataSet.setColor(ContextCompat.getColor(v.getContext(), R.color.colorPrimary));
        dataSet.setValueTextColor(ContextCompat.getColor(v.getContext(), R.color.colorPrimaryDark));

        // Controlling X axis
        XAxis xAxis = lineChart.getXAxis();
        // Set the xAxis position to bottom. Default is top
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        //Customizing x axis value
        final String[] months = new String[]{"Jan", "Feb", "Mar", "Apr"};

        // Controlling right side of y axis
        YAxis yAxisRight = lineChart.getAxisRight();
        yAxisRight.setEnabled(false);

        // Controlling left side of y axis
        YAxis yAxisLeft = lineChart.getAxisLeft();
        yAxisLeft.setGranularity(1f);

        // Setting Data
        LineData data = new LineData(dataSet);
        lineChart.setData(data);
        lineChart.animateX(2500);
        //refresh
        lineChart.invalidate();
        return v;
    }
}
