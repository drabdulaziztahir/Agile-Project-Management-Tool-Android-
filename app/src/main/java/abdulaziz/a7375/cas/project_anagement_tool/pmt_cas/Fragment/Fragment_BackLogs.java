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

import java.util.ArrayList;
import java.util.List;

import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Activities.Activity_Add_New_BackLog;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Activities.Activity_Show_BackLog_detail;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Activities.MainActivity;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Adapters.Adapter_All_BackLogs;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBaseModels.All_Projects_Model;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBaseModels.Model_BackLog;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.R;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.UtilityClasses.BackLogItemTouchHelper;

public class Fragment_BackLogs extends Fragment {
    public RecyclerView rv_all_backLogs;
    public Adapter_All_BackLogs mBackLogAdapter;
    public List<Model_BackLog> backLogsList = new ArrayList<>();

    FirebaseDatabase database;
    DatabaseReference mRef;
    private String projectId;

    ChildEventListener childEventListener;

    @Nullable
    @Override
    public View onCreateView(@NonNull final LayoutInflater inflater, @Nullable final ViewGroup container, @Nullable Bundle savedInstanceState) {
        database = FirebaseDatabase.getInstance();
        mRef = database.getReference("PMT_CAS");
        //downloads and saves its data upto 10mb
        mRef.keepSynced(true);
        projectId = MainActivity.projectId;
        Log.d("mytag", "inblf projectId= " + MainActivity.projectId);

        final View view = inflater.inflate(R.layout.fragment_backlogs, container, false);
        rv_all_backLogs = view.findViewById(R.id.rc_all_backlogs_container);
        rv_all_backLogs.setHasFixedSize(true);
        rv_all_backLogs.setLayoutManager(new LinearLayoutManager(view.getContext(), LinearLayoutManager.VERTICAL, false));

        mBackLogAdapter = new Adapter_All_BackLogs(backLogsList, new Adapter_All_BackLogs.OnBackLogListener() {
            @Override
            public void onBackLogClick(int position) {

                Intent intent = new Intent(view.getContext(), Activity_Show_BackLog_detail.class);
                intent.putExtra("backLogKey", backLogsList.get(position).getBackLogId());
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
                intent.putExtra("projectId", projectId);
                container.getContext().startActivity(intent);
            }
        });

        attachListerner();
        return view;

    }


    private void attachListerner() {


        childEventListener = new ChildEventListener() {
            @Override
            public void onChildAdded(@NonNull DataSnapshot dataSnapshot, @Nullable String s) {
                Toast.makeText(getContext(), "onChildAdded Called", Toast.LENGTH_SHORT).show();
                Log.d("mytag", "added new Bl:: " + dataSnapshot.getValue(Model_BackLog.class).getName());
                backLogsList.add(dataSnapshot.getValue(Model_BackLog.class));
                mBackLogAdapter.notifyDataSetChanged();
            }

            @Override
            public void onChildChanged(@NonNull DataSnapshot dataSnapshot, @Nullable String s) {
                Toast.makeText(getContext(), "onChildChanged Called", Toast.LENGTH_SHORT).show();
                Log.d("mytag", "changed  Bl:: " + dataSnapshot.getValue(Model_BackLog.class).getName());

            }

            @Override
            public void onChildRemoved(@NonNull DataSnapshot dataSnapshot) {
           //     Toast.makeText(getContext(), "onChildRemoved Called", Toast.LENGTH_SHORT).show();

            }

            @Override
            public void onChildMoved(@NonNull DataSnapshot dataSnapshot, @Nullable String s) {
                Toast.makeText(getContext(), "onChildMoved Called", Toast.LENGTH_SHORT).show();

            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                Toast.makeText(getContext(), "onChildCancelled Called", Toast.LENGTH_SHORT).show();


            }
        };

        mRef.child("BackLogs").child(projectId).addChildEventListener(childEventListener);

    }


    @Override
    public void onDestroyView() {
        super.onDestroyView();
        mRef.removeEventListener(childEventListener);
    }
}