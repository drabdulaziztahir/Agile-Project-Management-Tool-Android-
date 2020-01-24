package abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Fragment;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.database.ChildEventListener;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.storage.FirebaseStorage;

import java.util.ArrayList;
import java.util.List;

import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Activities.Activity_Add_New_BackLog;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Activities.Activity_Show_BackLog_detail;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Activities.MainActivity;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Adapters.Adapter_All_BackLogs;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBaseModels.Model_BackLog;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.R;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.UtilityClasses.BackLogItemTouchHelper;

public class Fragment_BackLogs extends Fragment {
    public RecyclerView rv_all_backLogs;
    public Adapter_All_BackLogs mBackLogAdapter;
    public List<Model_BackLog> backLogsList = new ArrayList<>();
    DatabaseReference mRef;
    private String projectKey;

    @Nullable
    @Override
    public View onCreateView(@NonNull final LayoutInflater inflater, @Nullable final ViewGroup container, @Nullable Bundle savedInstanceState) {
        mRef = FirebaseDatabase.getInstance().getReference("PMT_CAS");

        //downloads and saves its data upto 10mb
        mRef.keepSynced(true);
        projectKey = MainActivity.projectKey;
        Log.d("mytag", "inblf projectKey= " + MainActivity.projectKey);

        final View view = inflater.inflate(R.layout.fragment_backlogs, container, false);
        rv_all_backLogs = view.findViewById(R.id.rc_all_backlogs_container);
        rv_all_backLogs.setHasFixedSize(true);
        rv_all_backLogs.setLayoutManager(new LinearLayoutManager(view.getContext(), LinearLayoutManager.VERTICAL, false));

        mBackLogAdapter = new Adapter_All_BackLogs(backLogsList, new Adapter_All_BackLogs.OnBackLogListener() {
            @Override
            public void onBackLogClick(int position) {

                Intent intent = new Intent(view.getContext(), Activity_Show_BackLog_detail.class);

                intent.putExtra("backLogKey", backLogsList.get(position).getBackLogId());
                intent.putExtra("projectKey", projectKey);
                intent.putExtra("backLogName",backLogsList.get(position).getBackLogName());
                intent.putExtra("backLogDescriptiob",backLogsList.get(position).getDescription());
                startActivity(intent);
            }

            @Override
            public void onAssigneeClick(int position) {

            }
        });
        rv_all_backLogs.setAdapter(mBackLogAdapter);
        mBackLogAdapter.notifyDataSetChanged();

        ItemTouchHelper.Callback callback = new BackLogItemTouchHelper(mBackLogAdapter, getContext());
        ItemTouchHelper itemTouchHelper = new ItemTouchHelper(callback);
        mBackLogAdapter.setTouchHelper(itemTouchHelper);
        itemTouchHelper.attachToRecyclerView(rv_all_backLogs);


        FloatingActionButton add_new_backLog = view.findViewById(R.id.fab_add_new_backlog);
        add_new_backLog.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(container.getContext(), Activity_Add_New_BackLog.class);
                intent.putExtra("projectKey", projectKey);
                container.getContext().startActivity(intent);
            }
        });


        return view;

    }


    private void attachListerner() {

        mRef.child("BackLogs").child(projectKey).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                for (DataSnapshot snapshot : dataSnapshot.getChildren()) {


                    backLogsList.add(snapshot.child("BackLogProfile").getValue(Model_BackLog.class));
                    mBackLogAdapter.notifyDataSetChanged();

                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {

            }
        });

    }

    @Override
    public void onResume() {
        super.onResume();
        backLogsList.clear();
        mBackLogAdapter.notifyDataSetChanged();
        attachListerner();
    }
}