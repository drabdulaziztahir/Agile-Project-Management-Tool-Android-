package abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.ProgressBar;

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
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Adapters.Adapter_All_Sprints;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBase.MyFireBase;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBaseModels.Model_Sprint;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.R;

public class Fragment_Sprint2 extends Fragment {
    List<Model_Sprint> sprintList;
    RecyclerView rvSprints;
    ProgressBar progressBar;
    ImageView ivBackGround;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_sprint_2, null);
        rvSprints = view.findViewById(R.id.rv_all_sprints);
        progressBar = view.findViewById(R.id.progress_bar);
        ivBackGround = view.findViewById(R.id.imageView10);
        rvSprints.setHasFixedSize(true);
        rvSprints.setLayoutManager(new LinearLayoutManager(getContext()));
        sprintList = new ArrayList<>();

        return view;
    }


    @Override
    public void onResume() {
        super.onResume();
        attachListener();
    }


    private void attachListener() {


        MyFireBase.SPRINTS_REFERENCE.child(MainActivity.projectKey).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                sprintList.clear();
                progressBar.setVisibility(View.GONE);
                for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                    Model_Sprint sprint = snapshot.child("SprintInfo").getValue(Model_Sprint.class);

                    sprint.getId();
                    sprint.getHeading();

                    sprintList.add(sprint);
                }

                if (sprintList.isEmpty()) {
                    rvSprints.setVisibility(View.GONE);
                    ivBackGround.setVisibility(View.VISIBLE);
                } else {

                    rvSprints.setVisibility(View.VISIBLE);
                    ivBackGround.setVisibility(View.GONE);
                }
                Adapter_All_Sprints adapter = new Adapter_All_Sprints(sprintList);
                rvSprints.setAdapter(adapter);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {

            }
        });


    }

}
