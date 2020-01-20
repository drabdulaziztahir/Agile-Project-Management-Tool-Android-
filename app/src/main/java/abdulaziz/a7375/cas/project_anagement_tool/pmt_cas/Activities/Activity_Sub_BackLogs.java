package abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Activities;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.app.Dialog;
import android.app.ProgressDialog;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.Display;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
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
    public static int adapterPositionToChangeStatus;
    FirebaseDatabase database;
    DatabaseReference mRef;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity__sub__back_logs);
        database = FirebaseDatabase.getInstance();
        mRef = database.getReference("PMT_CAS");
        mRef.keepSynced(true);
        Intent intent = getIntent();
        backLogKey = intent.getStringExtra("backLogKey");
        Log.d("mytag", "pid in actsubBl :" + backLogKey);

        initViews();
        back_logs_list = new ArrayList<>();

        adapter_sub_backLogs = new Adapter_Sub_BackLogs(this, back_logs_list);
        rvSubBackLog.setAdapter(adapter_sub_backLogs);
        rvSubBackLog.setHasFixedSize(true);
        rvSubBackLog.setLayoutManager(new LinearLayoutManager(this));
        adapter_sub_backLogs.notifyDataSetChanged();


        attachFireBaseListener();

        //context Menue for items
        registerForContextMenu(rvSubBackLog);


        fabAddNewSubBackLog.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                //dialogue to add new subTask
                final Dialog dialogAddNewSubBL = new Dialog(Activity_Sub_BackLogs.this);

                dialogAddNewSubBL.setContentView(R.layout.dialogue_add_sub_backlogs);

                final EditText etTitle = dialogAddNewSubBL.findViewById(R.id.etTitle_dialogue_add_new_sub_Bl);
                final EditText etDescription = dialogAddNewSubBL.findViewById(R.id.etDescription_dialogue_add_new_sub_Bl);

                final String title = etTitle.getText().toString();
                final String description = etDescription.getText().toString();


                Button btnAdd = dialogAddNewSubBL.findViewById(R.id.btnAdd_dialogue_add_new_sub_Bl);
                Button btnCancel = dialogAddNewSubBL.findViewById(R.id.btnCancel_dialogue_add_new_sub_Bl);

                btnAdd.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
//                        if (title.equals("") || description.equals("") ) {
//                            Toast.makeText(Activity_Sub_BackLogs.this, "enter in all fields", Toast.LENGTH_SHORT).show();
//
//                        } else {
                        //push id will be generated and added to firebase sub backlogs

                        String pushId = mRef.child("SubBackLogs").child(backLogKey).push().getKey();

                        final Model_sub_back_logs subBackLogs = new Model_sub_back_logs();
                        subBackLogs.setId(pushId);
                        subBackLogs.setStatus("todo");
                        subBackLogs.setTitle(etTitle.getText().toString());
                        subBackLogs.setDescription(etDescription.getText().toString());

                        mRef.child("SubBackLogs").child(backLogKey).child(pushId).setValue(subBackLogs).addOnCompleteListener(new OnCompleteListener<Void>() {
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

                    //}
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
    }

    //loads data from firebase
    private void attachFireBaseListener() {
        mRef.child("SubBackLogs").child(backLogKey).addChildEventListener(new ChildEventListener() {
            @Override
            public void onChildAdded(@NonNull DataSnapshot dataSnapshot, @Nullable String s) {
                back_logs_list.add(dataSnapshot.getValue(Model_sub_back_logs.class));
                adapter_sub_backLogs.notifyDataSetChanged();
                Toast.makeText(Activity_Sub_BackLogs.this, "downloaded all", Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onChildChanged(@NonNull DataSnapshot dataSnapshot, @Nullable String s) {
                Toast.makeText(Activity_Sub_BackLogs.this, "datachangeCalled", Toast.LENGTH_SHORT).show();
                Log.d("datachnagedd", "datachange for listItem:: " + adapterPositionToChangeStatus + "");

                back_logs_list.set(adapterPositionToChangeStatus, dataSnapshot.getValue(Model_sub_back_logs.class));
                adapter_sub_backLogs.notifyDataSetChanged();
                Log.d("datachangedd", dataSnapshot.getValue(Model_sub_back_logs.class).getStatus() + "");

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
        });

    }

    @Override
    public boolean onContextItemSelected(@NonNull final MenuItem item) {


        switch (item.getItemId()) {

            case 0:
                //delete adapter position is item.getGroupId()
                Log.d("mytag", "listsize in actsubBl  " + back_logs_list.size());
                Log.d("mytag", " to be deleted :::" + back_logs_list.get(item.getGroupId()).getTitle());
                mRef.child("SubBackLogs").child(backLogKey).child(back_logs_list.get(item.getGroupId()).getId()).setValue(null).addOnCompleteListener(new OnCompleteListener<Void>() {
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
                dialogAddNewSubBL.setContentView(R.layout.dialogue_add_sub_backlogs);

                final EditText etTitle = dialogAddNewSubBL.findViewById(R.id.etTitle_dialogue_add_new_sub_Bl);
                final EditText etDescription = dialogAddNewSubBL.findViewById(R.id.etDescription_dialogue_add_new_sub_Bl);
                final EditText etStatus = dialogAddNewSubBL.findViewById(R.id.et_Status_dialogue_add_new_sub_Bl);

                etTitle.setText(back_logs_list.get(item.getGroupId()).getTitle());
                etDescription.setText(back_logs_list.get(item.getGroupId()).getDescription());
                etStatus.setText(back_logs_list.get(item.getGroupId()).getStatus());

                Button btnAdd = dialogAddNewSubBL.findViewById(R.id.btnAdd_dialogue_add_new_sub_Bl);
                Button btnCancel = dialogAddNewSubBL.findViewById(R.id.btnCancel_dialogue_add_new_sub_Bl);

                btnAdd.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {

                        if (etTitle.getText().toString() == "" | etDescription.getText().toString() == "") {
                            Toast.makeText(Activity_Sub_BackLogs.this, "enter in all fields", Toast.LENGTH_SHORT).show();

                        } else {

                            final Model_sub_back_logs updatedModel = new Model_sub_back_logs();
                            updatedModel.setTitle(etTitle.getText().toString());
                            updatedModel.setDescription(etDescription.getText().toString());
                            updatedModel.setStatus(etStatus.getText().toString());


                            Map map = new HashMap();
                            map.put(back_logs_list.get(item.getGroupId()).getId(), updatedModel);
                            mRef.child("SubBackLogs").child(backLogKey).updateChildren(map).addOnCompleteListener(new OnCompleteListener() {
                                @Override
                                public void onComplete(@NonNull Task task) {
                                    if (task.isSuccessful()) {

                                        back_logs_list.set(item.getGroupId(), updatedModel);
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


                Toast.makeText(this, "1" + item.getGroupId(), Toast.LENGTH_SHORT).show();
                break;
            case 2:
                //cancel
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


    public static void updateToDoStatusFor(int adapterPosition) {


    }

    public static void updateProgessStatusFor(int adapterPosition) {
    }

    public static void updateDoneStatusFor(int adapterPosition) {
    }

}
