package abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Fragment;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Activities.Activity_All_Companies;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Activities.Activity_Sprint_Create_Report;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Activities.MainActivity;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Adapters.Adapter_Show_BackLogs_Active_Sprint;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.BottomSheets.Bottom_Sheet_MoveTo;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBase.MyFireBase;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBaseModels.Model_BackLog;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBaseModels.Model_Developer;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBaseModels.Model_Sprint;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FirebaseMessaging.PushNotification;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.R;

public class Fragment_Sprint1 extends Fragment {
    //Active sprint..
    private TextView tvSprintHeading, tvSprintDescription, tvSprintDaysLeft, tvEndSprintNow;
    private Model_Sprint modelSprint;
    private ArrayList<String> backLogsKeys;
    private List<Model_BackLog> backLogsInActiveSprint;
    private RecyclerView rvBackLogs;
    Adapter_Show_BackLogs_Active_Sprint adapterBackLogs;
    public static boolean isThereActiveSprint;
    HashMap<String, Model_Developer> mapDevelopers;
    View view;
    Adapter_Show_BackLogs_Active_Sprint.IStatusChangeListener iStatusChangeListener;
    ProgressBar progressBar;


    public static String activeSprintId, activeSprintHeading;
    private static int endDate;
    Calendar calendar;
    Date date;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable final ViewGroup container, @Nullable Bundle savedInstanceState) {
        view = inflater.inflate(R.layout.fragment_sprint_1, null);


        calendar = Calendar.getInstance();
        date = calendar.getTime();
        calendar.setTime(date);


        backLogsKeys = new ArrayList<>();
        mapDevelopers = new HashMap<>();
        tvSprintHeading = view.findViewById(R.id.tv_sprint_heading);
        tvSprintDescription = view.findViewById(R.id.tv_sprint_description);
        tvSprintDaysLeft = view.findViewById(R.id.tv_sprint_days_left);
        tvEndSprintNow = view.findViewById(R.id.tvEndSprintNow);
        progressBar = view.findViewById(R.id.progress_bar);
        backLogsInActiveSprint = new ArrayList<>();
        rvBackLogs = view.findViewById(R.id.rv_show_backlogs_active_sprint);
        rvBackLogs.setHasFixedSize(true);
        rvBackLogs.setLayoutManager(new LinearLayoutManager(view.getContext()));

        iStatusChangeListener = new Adapter_Show_BackLogs_Active_Sprint.IStatusChangeListener() {
            @Override
            public void onStatusCardClick(int position, String assigneeId) {

                if (MainActivity.isCurrentUserAdmin || MainActivity.isCurrentUserSubAdmin || (MainActivity.currentUserId).equals(assigneeId)) {
                    Bottom_Sheet_MoveTo bottom_sheet_moveTo = new Bottom_Sheet_MoveTo(backLogsInActiveSprint.get(position).getBackLogId(), getContext());
                    assert getFragmentManager() != null;
                    bottom_sheet_moveTo.show(getFragmentManager(), "Bottom_Sheet_Move_To");
                } else {
                    Toast.makeText(getContext(), "You can only change status of backLog you are assigned to", Toast.LENGTH_LONG).show();
                }

            }
        };

        if (Activity_All_Companies.isCurrentUserAdmin) {
            tvEndSprintNow.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    AlertDialog.Builder builder = new AlertDialog.Builder(getContext(), 0);
                    builder.setMessage(R.string.AlertDialog_End_Sprint_Now)
                            .setPositiveButton(R.string.End, new DialogInterface.OnClickListener() {
                                public void onClick(DialogInterface dialog, int id) {
                                    HashMap map = new HashMap();
                                    map.put("active", false);
                                    map.put("status", "Completed");
                                    MyFireBase.SPRINTS_REFERENCE.child(MainActivity.projectKey).child(activeSprintId).child("SprintInfo").updateChildren(map).addOnSuccessListener(new OnSuccessListener() {
                                        @Override
                                        public void onSuccess(Object o) {
                                            Toast.makeText(getContext(), "Sprint Completed.", Toast.LENGTH_SHORT).show();
                                            Log.d("kkkklllll", activeSprintHeading + " :::active sprint heading");
                                            if (activeSprintHeading != null) {
                                                MainActivity.InitSendNotificationsToDevelopers(activeSprintHeading, false);
                                                MainActivity.InitSendNotificationsToSubAdmins(activeSprintHeading, false);
                                                MainActivity.InitSendNotificationToCompany(activeSprintHeading, false);


                                            }
                                            //generate Report here

                                            Log.d("kkkkaaaaaaa","end id:::: "+activeSprintId);
                                            Intent intent_to_report = new Intent(getContext(), Activity_Sprint_Create_Report.class);
                                            intent_to_report.putExtra("projectKey", MainActivity.projectKey);
                                            intent_to_report.putExtra("sprintId", activeSprintId);
                                            startActivity(intent_to_report);

                                            activeSprintHeading = null;
                                            activeSprintId = null;
                                            isThereActiveSprint = false;
                                            changeUi(false);
                                        }
                                    });
                                }
                            })
                            .setNegativeButton(R.string.cancel, new DialogInterface.OnClickListener() {
                                public void onClick(DialogInterface dialog, int id) {
                                }
                            });
                    builder.show();
                }
            });
        } else {
            tvEndSprintNow.setVisibility(View.GONE);
        }

        MyFireBase.SPRINTS_REFERENCE.child(MainActivity.projectKey).addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                modelSprint = null;
                progressBar.setVisibility(View.GONE);
                for (final DataSnapshot snapshot : dataSnapshot.getChildren()) {
                    modelSprint = snapshot.child("SprintInfo").getValue(Model_Sprint.class);
                    Log.d("xxxxxxxxx", modelSprint.getHeading() + modelSprint.getDescription() + modelSprint.getNoOfBacklogs());
                    //Log.d("xzxzxzxzxzxzzx", modelSprint.isActive() + "");
                    if (modelSprint.getStatus().equalsIgnoreCase("InProgress")) {
                        isThereActiveSprint = true;
                        activeSprintId = modelSprint.getId();
                        activeSprintHeading = modelSprint.getHeading();
                        Log.d("kkkkaaaaaaa", activeSprintId + " idddsprint");
                        for (DataSnapshot data : snapshot.child("SprintBackLogs").getChildren()) {
                            final String backLogkey = data.getKey();
                            Log.d("xxxxxxxx", "String id" + backLogkey);
                            backLogsKeys.add(backLogkey);
                        }

                        //Getting backlogs
                        //Setting display views.
                        tvSprintHeading.setText(modelSprint.getHeading());
                        tvSprintDescription.setText(modelSprint.getDescription());
                        tvSprintDaysLeft.setText("Ending Date: " + modelSprint.getEndDate());
                        //to auto end sprint

                        String endDateinFormate = modelSprint.getEndDate().replace("/", "");
                        endDate = Integer.parseInt(endDateinFormate);

                        Log.d("mytag", "ending date in on createView:: " + endDate);
                    }//if sprint is active sprint..
//                    else {
//                        activeSprintId = null;
//                    }
                }//Finiding active sprint.
                if (activeSprintId == null) {
                    changeUi(false);
                } else {
                    changeUi(true);
                    getBackLogs();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {

            }
        });
        return view;
    }

    private void getBackLogs() {

        MyFireBase.BACKLOGS_REFERENCE.child(MainActivity.projectKey).addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                backLogsInActiveSprint.clear();
                for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                    if (backLogsKeys.contains(snapshot.getKey())) {
                        Model_BackLog model_backLog = snapshot.child("BackLogProfile").getValue(Model_BackLog.class);
                        backLogsInActiveSprint.add(model_backLog);
                        mapDevelopers.put(model_backLog.getAssignee_id(), null);
                    }
                }

                MyFireBase.DEVELOPERS_REFERENCE.addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                        for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                            Model_Developer developer = snapshot.getValue(Model_Developer.class);
                            if (mapDevelopers.containsKey(developer.getUid())) {
                                mapDevelopers.put(developer.getUid(), developer);
                            }
                        }
                        adapterBackLogs = new Adapter_Show_BackLogs_Active_Sprint(backLogsInActiveSprint, getContext(), iStatusChangeListener);
                        Adapter_Show_BackLogs_Active_Sprint.setDeveloperImages(mapDevelopers);
                        rvBackLogs.setAdapter(adapterBackLogs);
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError databaseError) {

                    }
                });
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {

            }
        });

    }

    private void changeUi(boolean sprintIsActive) {
        LinearLayout activeSprint = view.findViewById(R.id.active_sprint_container);
        ConstraintLayout noActiveSprint = view.findViewById(R.id.no_active_sprint_container);
        if (sprintIsActive) {
            activeSprint.setVisibility(View.VISIBLE);
            noActiveSprint.setVisibility(View.GONE);
        } else {
            activeSprint.setVisibility(View.GONE);
            noActiveSprint.setVisibility(View.VISIBLE);
        }
    }


    @Override
    public void onResume() {
        super.onResume();

        Log.d("dateee", isThereActiveSprint + " is active sprint in resume");
        Log.d("dateee", activeSprintId + " act sprint id in resume");
        Log.d("dateeeee", calendar.get(Calendar.DAY_OF_MONTH) + "/" + (calendar.get(Calendar.MONTH) + 1) + "/" + calendar.get(Calendar.YEAR));
        String currentDate = calendar.get(Calendar.DAY_OF_MONTH) + "/" + (calendar.get(Calendar.MONTH) + 1) + "/" + calendar.get(Calendar.YEAR);
        int CurrentDate = Integer.parseInt(currentDate.replace("/", ""));
        Log.d("dateeeekkkkkkkkk", "end date in on resume  :" + endDate);
        Log.d("dateeeekkkkkkkkk", "end dateString in on resume  :" + CurrentDate);

        if (CurrentDate >= endDate) {
            Log.d("dateee", "in end date");
            if (activeSprintId != null) {
                Log.d("dateee", "active s id " + activeSprintId);

                HashMap<String, Object> map = new HashMap<String, Object>();
                map.put("active", false);
                map.put("status", "Completed");
                MyFireBase.SPRINTS_REFERENCE.child(MainActivity.projectKey).child(activeSprintId).child("SprintInfo").updateChildren(map).addOnSuccessListener(new OnSuccessListener() {
                    @Override
                    public void onSuccess(Object o) {
                        Toast.makeText(getContext(), "Sprint Expired", Toast.LENGTH_SHORT).show();

                        MainActivity.InitSendNotificationsToDevelopers(activeSprintHeading, false);
                        MainActivity.InitSendNotificationsToSubAdmins(activeSprintHeading, false);
                        MainActivity.InitSendNotificationToCompany(activeSprintHeading, false);


                        Intent intent_to_report = new Intent(getContext(), Activity_Sprint_Create_Report.class);
                        intent_to_report.putExtra("projectKey", MainActivity.projectKey);
                        intent_to_report.putExtra("sprintId", activeSprintId);
                        startActivity(intent_to_report);

                        activeSprintHeading = null;
                        activeSprintId = null;
                        isThereActiveSprint = false;
                        changeUi(false);
                    }
                });


            } else {
                Log.d("dateee", "active sprint id in resume :" + activeSprintId);
            }


        }

//if(endDate.equals())
//
//    }
    }


}