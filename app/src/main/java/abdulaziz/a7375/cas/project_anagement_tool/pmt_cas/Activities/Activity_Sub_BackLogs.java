package abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Activities;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.app.Dialog;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Toast;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.ChildEventListener;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Adapters.Adapter_Sub_BackLogs;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBaseModels.Model_sub_back_logs;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.R;

public class Activity_Sub_BackLogs extends AppCompatActivity {
    RecyclerView rvSubBackLog;
    FloatingActionButton fabAddNewSubBackLog;
    Adapter_Sub_BackLogs adapter_sub_backLogs;
    List<Model_sub_back_logs> back_logs_list;


    public static String backLogKey;
    public static String projectKey, assigneeId;

    private boolean isFromAddnewBackLog;

    public static int adapterPositionToChangeStatus;
    FirebaseDatabase database;
    static DatabaseReference mRef;
    ProgressBar pgbSubBacklog;

    ChildEventListener childEventListener;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity__sub__back_logs);

        pgbSubBacklog = findViewById(R.id.pgbSubBacklog);
        database = FirebaseDatabase.getInstance();
        mRef = database.getReference("PMT_CAS");
        mRef.keepSynced(true);
        Intent intent = getIntent();

        isFromAddnewBackLog = intent.getBooleanExtra("fromAddNewBackLog", false);
        backLogKey = intent.getStringExtra("backLogKey");
        projectKey = intent.getStringExtra("projectKey");
        assigneeId = intent.getStringExtra("assigneeId");

        Log.d("mytag", "backLogId in actsubBl :" + backLogKey);
        Log.d("mytag", "projectId in actSUbbl :" + projectKey);

        initViews();
        back_logs_list = new ArrayList<>();

        adapter_sub_backLogs = new Adapter_Sub_BackLogs(this, back_logs_list, true);
        rvSubBackLog.setAdapter(adapter_sub_backLogs);
        rvSubBackLog.setHasFixedSize(true);
        rvSubBackLog.setLayoutManager(new LinearLayoutManager(this));
        adapter_sub_backLogs.notifyDataSetChanged();


        attachFireBaseListener();


        if (assigneeId.equals(MainActivity.currentUserId) || MainActivity.isCurrentUserAdmin || MainActivity.isCurrentUserSubAdmin) {
            //context Menue for items
            registerForContextMenu(rvSubBackLog);
            fabAddNewSubBackLog.setVisibility(View.VISIBLE);
            fabAddNewSubBackLog.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    //dialogue to add new subTask
                    final Dialog dialogAddNewSubBL = new Dialog(Activity_Sub_BackLogs.this);

                    dialogAddNewSubBL.setContentView(R.layout.dialog_add_sub_backlogs);

                    final EditText etTitle = dialogAddNewSubBL.findViewById(R.id.etTitle_dialogue_add_new_sub_Bl);
                    final EditText etDescription = dialogAddNewSubBL.findViewById(R.id.etDescription_dialogue_add_new_sub_Bl);
                    final EditText etStatus = dialogAddNewSubBL.findViewById(R.id.et_Status_dialogue_add_new_sub_Bl);
                    etStatus.setVisibility(View.GONE);

//                final String title = etTitle.getText().toString();
//                final String description = etDescription.getText().toString();


                    Button btnAdd = dialogAddNewSubBL.findViewById(R.id.btnAdd_dialogue_add_new_sub_Bl);
                    Button btnCancel = dialogAddNewSubBL.findViewById(R.id.btnCancel_dialogue_add_new_sub_Bl);

                    btnAdd.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            if (etTitle.getText().toString().equals("") || etDescription.getText().toString().equals("")) {
                                Toast.makeText(Activity_Sub_BackLogs.this, "enter in all fields", Toast.LENGTH_SHORT).show();
                            } else {
                                // push id will be generated and added to firebase sub backlogs
                                String pushId = mRef.child("BackLogs").child(projectKey).child(backLogKey).child("SubBackLogs").push().getKey();

                                final Model_sub_back_logs subBackLogs = new Model_sub_back_logs();
                                subBackLogs.setId(pushId);
                                subBackLogs.setStatus("todo");
                                subBackLogs.setTitle(etTitle.getText().toString());
                                subBackLogs.setDescription(etDescription.getText().toString());


                                Log.d("mytag", "from details backLog");

                                mRef.child("BackLogs").child(projectKey).child(backLogKey).child("SubBackLogs").child(pushId).setValue(subBackLogs).addOnCompleteListener(new OnCompleteListener<Void>() {
                                    @Override
                                    public void onComplete(@NonNull Task<Void> task) {

                                        if (task.isSuccessful()) {
                                            Toast.makeText(Activity_Sub_BackLogs.this, "sub backLog added", Toast.LENGTH_SHORT).show();
                                        } else {

                                            Toast.makeText(Activity_Sub_BackLogs.this, "sub backLog add failed", Toast.LENGTH_SHORT).show();

                                        }

                                    }
                                });
                                dialogAddNewSubBL.dismiss();
                            }
                        }
                    });

                    btnCancel.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            dialogAddNewSubBL.dismiss();
                        }
                    });
                    dialogAddNewSubBL.create();
                    dialogAddNewSubBL.show();
                }
            });
        } else {
            fabAddNewSubBackLog.setVisibility(View.GONE);
        }

    }

    //loads data from firebase
    private void attachFireBaseListener() {
        back_logs_list.clear();
        pgbSubBacklog.setVisibility(View.GONE);
        childEventListener = new ChildEventListener() {
            @Override
            public void onChildAdded(@NonNull DataSnapshot dataSnapshot, @Nullable String s) {

                back_logs_list.add(dataSnapshot.getValue(Model_sub_back_logs.class));
                adapter_sub_backLogs.notifyDataSetChanged();
                pgbSubBacklog.setVisibility(View.GONE);
            }

            @Override
            public void onChildChanged(@NonNull DataSnapshot dataSnapshot, @Nullable String s) {


            }

            @Override
            public void onChildRemoved(@NonNull DataSnapshot dataSnapshot) {

            }

            @Override
            public void onChildMoved(@NonNull DataSnapshot dataSnapshot, @Nullable String s) {

            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {

            }
        };
        mRef.child("BackLogs").child(projectKey).child(backLogKey).child("SubBackLogs").addChildEventListener(childEventListener);
    }


    @Override
    protected void onDestroy() {
        super.onDestroy();
        mRef.child("BackLogs").child(projectKey).child(backLogKey).child("SubBackLogs").removeEventListener(childEventListener);
    }

    @Override
    public boolean onContextItemSelected(@NonNull final MenuItem item) {


        switch (item.getItemId()) {

            case 0:
                //delete adapter position is item.getGroupId()
                Log.d("mytag", "listsize in actsubBl  " + back_logs_list.size());
                Log.d("mytag", " to be deleted :::" + back_logs_list.get(item.getGroupId()).getTitle());
                mRef.child("BackLogs").child(projectKey).child(backLogKey).child("SubBackLogs").child(back_logs_list.get(item.getGroupId()).getId()).setValue(null).addOnCompleteListener(new OnCompleteListener<Void>() {
                    @Override
                    public void onComplete(@NonNull Task<Void> task) {
                        if (task.isSuccessful()) {
                            back_logs_list.remove(item.getGroupId());
                            adapter_sub_backLogs.notifyDataSetChanged();
                            Toast.makeText(Activity_Sub_BackLogs.this, " deleted", Toast.LENGTH_SHORT).show();
                        } else {
                            Toast.makeText(Activity_Sub_BackLogs.this, "removing subBacklog failed", Toast.LENGTH_SHORT).show();
                        }
                    }
                });

                break;
            case 1:
                //update
                final Dialog dialogAddNewSubBL = new Dialog(Activity_Sub_BackLogs.this);
                dialogAddNewSubBL.setContentView(R.layout.dialog_add_sub_backlogs);

                final EditText etTitle = dialogAddNewSubBL.findViewById(R.id.etTitle_dialogue_add_new_sub_Bl);
                final EditText etDescription = dialogAddNewSubBL.findViewById(R.id.etDescription_dialogue_add_new_sub_Bl);
                final EditText etStatus = dialogAddNewSubBL.findViewById(R.id.et_Status_dialogue_add_new_sub_Bl);

                etTitle.setText(back_logs_list.get(item.getGroupId()).getTitle());
                etDescription.setText(back_logs_list.get(item.getGroupId()).getDescription());
                etStatus.setText(back_logs_list.get(item.getGroupId()).getStatus());
                etStatus.setVisibility(View.GONE);
                Button btnAdd = dialogAddNewSubBL.findViewById(R.id.btnAdd_dialogue_add_new_sub_Bl);
                btnAdd.setText("Update");
                Button btnCancel = dialogAddNewSubBL.findViewById(R.id.btnCancel_dialogue_add_new_sub_Bl);

                btnAdd.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {

                        if (etTitle.getText().toString() == "" | etDescription.getText().toString() == "") {
                            Toast.makeText(Activity_Sub_BackLogs.this, "enter in all fields", Toast.LENGTH_SHORT).show();

                        } else {

                            Map<String, Object> map = new HashMap();
                            map.put("title", etTitle.getText().toString());
                            map.put("description", etTitle.getText().toString());
                            map.put("status", etStatus.getText().toString());

                            final Model_sub_back_logs subBackLogs = new Model_sub_back_logs();
                            subBackLogs.setStatus(etStatus.getText().toString());
                            subBackLogs.setTitle(etTitle.getText().toString());
                            subBackLogs.setDescription(etDescription.getText().toString());
                            subBackLogs.setId(back_logs_list.get(item.getGroupId()).getId());

                            mRef.child("BackLogs").child(projectKey).child(backLogKey).child("SubBackLogs").child(back_logs_list.get(item.getGroupId()).getId()).updateChildren(map).addOnCompleteListener(new OnCompleteListener() {
                                @Override
                                public void onComplete(@NonNull Task task) {
                                    if (task.isSuccessful()) {

                                        back_logs_list.set(item.getGroupId(), subBackLogs);
                                        adapter_sub_backLogs.notifyDataSetChanged();
                                        Toast.makeText(Activity_Sub_BackLogs.this, "updation success", Toast.LENGTH_SHORT).show();
                                        dialogAddNewSubBL.dismiss();

                                    } else {

                                        Toast.makeText(Activity_Sub_BackLogs.this, "updation failed", Toast.LENGTH_SHORT).show();
                                    }
                                }
                            });

                        }


                    }
                });

                btnCancel.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        dialogAddNewSubBL.dismiss();
                    }
                });

                dialogAddNewSubBL.create();
                dialogAddNewSubBL.show();


                //     Toast.makeText(this, "1" + item.getGroupId(), Toast.LENGTH_SHORT).show();
                break;
            case 2:
                //    //cancel
                Toast.makeText(this, "2" + item.getGroupId(), Toast.LENGTH_SHORT).show();

                break;

            default:
                Toast.makeText(this, "nothing matched", Toast.LENGTH_SHORT).show();
                break;
        }


        return super.onContextItemSelected(item);


    }


    private void initViews() {

        rvSubBackLog = findViewById(R.id.rv_Act_sub_bl);
        fabAddNewSubBackLog = findViewById(R.id.fab_add_new_sub_backlog);
    }


}
