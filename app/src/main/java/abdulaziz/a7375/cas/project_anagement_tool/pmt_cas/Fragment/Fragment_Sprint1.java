package abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Fragment;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Activities.MainActivity;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBase.MyFireBase;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBaseModels.Model_Sprint;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.R;

public class Fragment_Sprint1 extends Fragment {
    //Active sprint..

    TextView tvSprintHeading, tvSprintDescription , tvSprintDaysLeft;
    List<Model_Sprint> sprintList;
    Model_Sprint modelSprint;
    ArrayList<String> backLogsKeys;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_sprint_1,null);

        backLogsKeys = new ArrayList<>();
        tvSprintHeading = view.findViewById(R.id.tv_sprint_heading);
        //tvSprintHeading.setText("abc");
        MyFireBase.SPRINTS_REFERENCE.child(MainActivity.projectKey).addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                for (DataSnapshot snapshot : dataSnapshot.getChildren()){
                    modelSprint = snapshot.child("SprintInfo").getValue(Model_Sprint.class);
                    Log.d("xxxxxxxxx",modelSprint.getHeading() +modelSprint.getDescription()+ modelSprint.getNoOfBacklogs());
                    if (modelSprint.isActive()){
                        for (DataSnapshot data :snapshot.child("SprintBackLogs").getChildren()){
                            String str = data.getValue(String.class);
                            Log.d("xxxxxxxx", "String id"+str);
                            backLogsKeys.add(str);
                        }

                    }
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {

            }
        });
        return view;
    }
}
