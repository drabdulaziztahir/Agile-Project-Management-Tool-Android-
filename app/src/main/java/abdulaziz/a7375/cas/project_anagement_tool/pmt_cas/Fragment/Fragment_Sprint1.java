package abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Fragment;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Activities.MainActivity;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Adapters.Adapter_Show_BackLogs_Active_Sprint;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBase.MyFireBase;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBaseModels.Model_BackLog;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBaseModels.Model_Sprint;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.R;

public class Fragment_Sprint1 extends Fragment {
    //Active sprint..

    private TextView tvSprintHeading, tvSprintDescription, tvSprintDaysLeft;
    private Model_Sprint modelSprint;
    private ArrayList<String> backLogsKeys;
    private List<Model_BackLog> backLogsInActiveSprint;
    private RecyclerView rvBackLogs;
    Adapter_Show_BackLogs_Active_Sprint adapterBackLogs;
    public static boolean isThereActiveSprint;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable final ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_sprint_1, null);

        backLogsKeys = new ArrayList<>();
        tvSprintHeading = view.findViewById(R.id.tv_sprint_heading);
        tvSprintDescription = view.findViewById(R.id.tv_sprint_description);
        tvSprintDaysLeft = view.findViewById(R.id.tv_sprint_days_left);
        //tvSprintHeading.setText("abc");
        backLogsInActiveSprint = new ArrayList<>();

        rvBackLogs = view.findViewById(R.id.rv_show_backlogs_active_sprint);
        rvBackLogs.setHasFixedSize(true);
        rvBackLogs.setLayoutManager(new LinearLayoutManager(view.getContext()));

        //rvBackLogs.setAdapter(adapterBacklogs);
        MyFireBase.SPRINTS_REFERENCE.child(MainActivity.projectKey).addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                for (final DataSnapshot snapshot : dataSnapshot.getChildren()) {
                    modelSprint = snapshot.child("SprintInfo").getValue(Model_Sprint.class);
                    Log.d("xxxxxxxxx", modelSprint.getHeading() + modelSprint.getDescription() + modelSprint.getNoOfBacklogs());
                    //Log.d("xzxzxzxzxzxzzx", modelSprint.isActive() + "");
                    if (modelSprint.getStatus().equalsIgnoreCase("active")) {
                        isThereActiveSprint = true;
                        for (DataSnapshot data : snapshot.child("SprintBackLogs").getChildren()) {
                            final String backLogkey = data.getKey();
                            Log.d("xxxxxxxx", "String id" + backLogkey);
                            backLogsKeys.add(backLogkey);
                        }//Getting backlogs
                        //Setting display views.
                        tvSprintHeading.setText(modelSprint.getHeading());
                        tvSprintDescription.setText(modelSprint.getDescription());
                    }//if sprint is active sprint..

                }//Finiding active sprint.
                if (!isThereActiveSprint) {
                    Toast.makeText(getContext(), "There is no active sprint", Toast.LENGTH_SHORT).show();
                } else {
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

        MyFireBase.BACKLOGS_REFERENCE.child(MainActivity.projectKey).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {

                for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                    if (backLogsKeys.contains(snapshot.getKey())) {
                        Model_BackLog model_backLog = snapshot.child("BackLogProfile").getValue(Model_BackLog.class);
                        backLogsInActiveSprint.add(model_backLog);

                    }
                }

                adapterBackLogs = new Adapter_Show_BackLogs_Active_Sprint(backLogsInActiveSprint, getContext());
                rvBackLogs.setAdapter(adapterBackLogs);
//                    for (DataSnapshot snapshot1 : dataSnapshot.getChildren()) {
//                        Model_BackLog model_backLog = snapshot1.child("BackLogProfile").getValue(Model_BackLog.class);
//                        if (!backLogsInActiveSprint.contains(model_backLog)) {
//                            backLogsInActiveSprint.add(model_backLog);
//                            Log.d("fffffffffff", backLogsInActiveSprint.get(0).getBackLogName()+backLogsInActiveSprint.get(0).getBackLogId());
//                        }
//                    }
//
                //adapterBackLogs.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {

            }
        });

    }
}
