package abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Activities;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.app.Dialog;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.Toast;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Adapters.Adapter_Select_BackLogs_For_Sprint;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Adapters.Adapter_Show_BackLogs_For_Sprint;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBase.MyFireBase;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBaseModels.Model_BackLog;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.R;

public class Activity_Create_Sprint_3 extends AppCompatActivity {
    Button btnFinish;
    FloatingActionButton fabAddBacklogs;
    RecyclerView rc_selected_backLogs;
    Adapter_Show_BackLogs_For_Sprint mainAdapter;
    List<Model_BackLog> selectedBackLogs;
    List<Model_BackLog> list_all_backlogs;
    int counter;
    ProgressBar pgbCreateSprints;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity__create__sprint_3);

        pgbCreateSprints = findViewById(R.id.pgbCreateSprints);

        btnFinish = findViewById(R.id.btn_create_sprint);
        fabAddBacklogs = findViewById(R.id.fab_add_backlogs_to_sprint);
        selectedBackLogs = new ArrayList<>();
        list_all_backlogs = new ArrayList<>();
        list_all_backlogs = generateBackLogs();

        rc_selected_backLogs = findViewById(R.id.rc_selected_backlogs);
        rc_selected_backLogs.setHasFixedSize(true);
        rc_selected_backLogs.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false));
        if (!selectedBackLogs.isEmpty()) {
            mainAdapter = new Adapter_Show_BackLogs_For_Sprint(selectedBackLogs);
            rc_selected_backLogs.setAdapter(mainAdapter);
        }
        //rc_selected_backLogs.setAdapter();

        fabAddBacklogs.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                final Dialog dialog = new Dialog(Activity_Create_Sprint_3.this);
                dialog.setContentView(R.layout.dialog_add_backlogs_to_sprint);
                final RecyclerView rc_select_backlogs = dialog.findViewById(R.id.rv_select_backlogs);
                rc_select_backlogs.setHasFixedSize(true);
                final Adapter_Select_BackLogs_For_Sprint dialog_adapter = new Adapter_Select_BackLogs_For_Sprint(list_all_backlogs);
                rc_select_backlogs.setAdapter(dialog_adapter);
                rc_select_backlogs.setLayoutManager(new LinearLayoutManager(Activity_Create_Sprint_3.this, LinearLayoutManager.VERTICAL, false));
                //dialog.findViewById(R.id.rv_select_developers_for_sprint);
                dialog.setTitle("Select BackLogs For Sprint");

                Button btn_select = dialog.findViewById(R.id.btn_select);
                btn_select.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {

                        for (Model_BackLog backLog : dialog_adapter.getSelectedBackLogs()) {
                            if (!selectedBackLogs.contains(backLog)) {
                                selectedBackLogs.add(backLog);
                            }
                        }

                        Log.d("bbbbbbbbbbb", "Selected list" + dialog_adapter.getSelectedBackLogs());
                        //Log.d("bbbbbbbbbbb","Selected objects"+dialog_adapter.getSelectedBackLogs().get(1).getBackLogId()+dialog_adapter.getSelectedBackLogs().get(1).getBackLogName());
                        if (mainAdapter == null) {
                            mainAdapter = new Adapter_Show_BackLogs_For_Sprint(selectedBackLogs);
                            rc_selected_backLogs.setAdapter(mainAdapter);
                        } else {
                            mainAdapter.notifyDataSetChanged();
                        }
                        dialog.dismiss();
                    }
                });
                dialog.show();
            }
        });

        btnFinish.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                counter = 0;
                if (!selectedBackLogs.isEmpty()) {
                    final DatabaseReference dbref = MyFireBase.SPRINTS_REFERENCE.child(MainActivity.projectKey).push();
                    final ArrayList<String> selectedBackLogsIds = new ArrayList<>();

                    for (Model_BackLog backLog : selectedBackLogs) {
                        selectedBackLogsIds.add(backLog.getBackLogId());
                    }
                    Activity_Create_Sprint1.sprintToCreate.setNoOfBacklogs(selectedBackLogsIds.size());
                    Activity_Create_Sprint1.sprintToCreate.setStatus("ToDo");
                    Activity_Create_Sprint1.sprintToCreate.setId(dbref.getKey());
                    dbref.child("SprintInfo").setValue(Activity_Create_Sprint1.sprintToCreate).addOnCompleteListener(new OnCompleteListener<Void>() {
                        @Override
                        public void onComplete(@NonNull Task<Void> task) {
                            if (task.isSuccessful()) {
                                //Toast.makeText(Activity_Create_Sprint_3.this, "Sprint Created with key.." + dbref.getNotificationKey(), Toast.LENGTH_SHORT).show();

                                for (String str : selectedBackLogsIds) {
                                    dbref.child("SprintBackLogs").child(str).setValue(str).addOnCompleteListener(new OnCompleteListener<Void>() {
                                        @Override
                                        public void onComplete(@NonNull Task<Void> task) {
                                            if (task.isSuccessful()) {
                                                counter++;
                                                Log.d("counteraaaaaaaa", "Counter "+counter);
                                                if (counter == selectedBackLogsIds.size()){
                                                    Toast.makeText(Activity_Create_Sprint_3.this, "Sprint created & BackLog added.", Toast.LENGTH_SHORT).show();
                                                    finish();
                                                }
                                            }
                                        }
                                    });
                                }
                            }
                        }
                    });
                } else {
                    Toast.makeText(Activity_Create_Sprint_3.this, "Select your backlogs first.", Toast.LENGTH_SHORT).show();
                }
            }
        });

    }//on create..

    public List<Model_BackLog> generateBackLogs() {
        MyFireBase.BACKLOGS_REFERENCE.child(MainActivity.projectKey).addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                pgbCreateSprints.setVisibility(View.GONE);
                for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                    //reomve object after testing
                    Model_BackLog backLog = snapshot.child("BackLogProfile").getValue(Model_BackLog.class);
                    Log.d("vvvvvvvvvvv", backLog.getBackLogName() + backLog.getCurrentStatus() + backLog.getDescription());
                    list_all_backlogs.add(snapshot.child("BackLogProfile").getValue(Model_BackLog.class));
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {

            }
        });
        return list_all_backlogs;

    }
}