package abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Fragment;

import android.app.Dialog;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Activities.Activity_All_Companies;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Activities.MainActivity;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Adapters.Adapter_Comments_For_Admin;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBase.MyFireBase;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBaseModels.Admin_Profile_View;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBaseModels.Model_Admin;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBaseModels.Model_Comments;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBaseModels.Model_Developer;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBaseModels.Model_Sub_Admin;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.R;

public class Fragment_Admin_Profile extends Fragment {

    private RecyclerView rv_Profile_View;
    private Adapter_Comments_For_Admin adapter_Comments_for_admin;
    private List<Admin_Profile_View> list = new ArrayList<>();
    HashMap<String, Model_Developer> map;
    TextView tvEdit, tvName, tvEmail;
    ProgressBar progressBar;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.activity_activaty__admin__profile, null);
        rv_Profile_View = v.findViewById(R.id.rv_Profile_View);
        tvEdit = v.findViewById(R.id.tv_edit_admin_profile);
        progressBar = v.findViewById(R.id.progress_bar);
        tvName = v.findViewById(R.id.tvProfileAdminName);
        tvEmail = v.findViewById(R.id.txtEmailAdminProfile);

        map = new HashMap<>();
        rv_Profile_View.setHasFixedSize(true);
        adapter_Comments_for_admin = new Adapter_Comments_For_Admin(list, getContext());
        rv_Profile_View.setLayoutManager(new LinearLayoutManager(v.getContext(), LinearLayoutManager.VERTICAL, false));
        rv_Profile_View.setAdapter(adapter_Comments_for_admin);
        rv_Profile_View.addItemDecoration(new DividerItemDecoration(v.getContext(), DividerItemDecoration.VERTICAL));

        getProfileInfo();

        tvEdit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                final Dialog dialog = new Dialog(getContext());
                dialog.setContentView(R.layout.dialog_for_edit_admin_profile);

                final EditText etName = dialog.findViewById(R.id.etEditNameOfAdmin);
                final EditText etEmail = dialog.findViewById(R.id.etEditEmailOfAdmin);
                etName.setText(tvName.getText());
                Button btnUpdate = dialog.findViewById(R.id.btnUpdateAdminProfile);
                btnUpdate.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        if (!etName.getText().toString().isEmpty()) {

                            if (!etEmail.getText().toString().isEmpty()) {

                                if (Activity_All_Companies.isCurrentUserSubAdmin) {
                                    Map map = new HashMap();
                                    map.put("name", etName.getText().toString());
                                    map.put("email", etEmail.getText().toString());
                                    MyFireBase.SUB_ADMINS_REFERENCE.child(Activity_All_Companies.currentUserKey).updateChildren(map).addOnSuccessListener(new OnSuccessListener() {
                                        @Override
                                        public void onSuccess(Object o) {
                                            dialog.dismiss();
                                            getProfileInfo();
                                        }
                                    });
                                } else {
                                    Map map = new HashMap();
                                    map.put("name", etName.getText().toString());
                                    map.put("email", etEmail.getText().toString());
                                    MyFireBase.ADMINS_REFERENCE.child(Activity_All_Companies.currentUserKey).updateChildren(map).addOnSuccessListener(new OnSuccessListener() {
                                        @Override
                                        public void onSuccess(Object o) {
                                            dialog.dismiss();
                                            getProfileInfo();
                                        }
                                    });
                                }
                            } else {
                                etEmail.setError("Required");
                            }
                        } else {
                            etName.setError("Required");
                        }
                    }
                });
                dialog.show();
            }
        });

        return v;

    }

    public void generateData() {
        list.clear();
        Log.d("ssssssssssss", "On Resume called...Generate data..");
        MyFireBase.BACKLOGS_REFERENCE.child(MainActivity.projectKey).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                progressBar.setVisibility(View.GONE);
                //Getting backLog on which comment is placed.
                for (final DataSnapshot snapshot : dataSnapshot.getChildren()) {
                    final String backLogName = snapshot.child("BackLogProfile").child("backLogName").getValue(String.class);
                    final String backLogAssigneeId = snapshot.child("BackLogProfile").child("assignee_id").getValue(String.class);
                    final String backLogKey = snapshot.child("BackLogProfile").child("backLogId").getValue(String.class);

                    String commentRef = MyFireBase.BACKLOGS_REFERENCE.child(MainActivity.projectKey).child(backLogKey).child("Comments").getKey();
                    if (commentRef != null) {
                        //Means backlog have any comment.
                        MyFireBase.BACKLOGS_REFERENCE.child(MainActivity.projectKey).child(backLogKey).child("Comments").limitToFirst(1).addListenerForSingleValueEvent(new ValueEventListener() {
                            @Override
                            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                                for (DataSnapshot snapshot1 : dataSnapshot.getChildren()) {
                                    Model_Comments comments = snapshot1.getValue(Model_Comments.class);
                                    Admin_Profile_View view = new Admin_Profile_View(0, "", backLogName, backLogKey, comments.getComment(), comments.getPostedDate(), backLogAssigneeId);
                                    map.put(view.getBackLogAssignedToId(), new Model_Developer());
                                    list.add(view);
                                }
                                MyFireBase.DEVELOPERS_REFERENCE.addListenerForSingleValueEvent(new ValueEventListener() {
                                    @Override
                                    public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                                        for (DataSnapshot snapshot1 : dataSnapshot.getChildren()) {
                                            if (map.containsKey(snapshot1.getValue(Model_Developer.class).getUid())) {
                                                map.put(snapshot1.getValue(Model_Developer.class).getUid(), snapshot1.getValue(Model_Developer.class));
                                            }
                                        }

                                        Adapter_Comments_For_Admin.setMapDeveloper(map);
                                        adapter_Comments_for_admin.notifyDataSetChanged();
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
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {

            }
        });
    }

    private void getProfileInfo() {
        if (Activity_All_Companies.isCurrentUserSubAdmin) {
            MyFireBase.SUB_ADMINS_REFERENCE.child(Activity_All_Companies.currentUserKey).addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                    Model_Sub_Admin subAdmin = dataSnapshot.getValue(Model_Sub_Admin.class);
                    tvName.setText(subAdmin.getName());
                    if (subAdmin.getEmail() != null) {
                        tvEmail.setText(subAdmin.getEmail());
                    } else {
                        tvEmail.setText("Email not provided.");
                    }
                }

                @Override
                public void onCancelled(@NonNull DatabaseError databaseError) {

                }
            });
        } else {
            MyFireBase.ADMINS_REFERENCE.child(Activity_All_Companies.currentUserKey).addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                    Log.d("zzzzzzzzzzzzzzzz","datasnapshot.."+dataSnapshot.toString());
                    Model_Admin admin = dataSnapshot.getValue(Model_Admin.class);

                    tvName.setText(admin.getName());
                    if (admin.getEmail() != null) {
                        tvEmail.setText(admin.getEmail());
                    } else {
                        tvEmail.setText("Email not provided.");
                    }
                }

                @Override
                public void onCancelled(@NonNull DatabaseError databaseError) {

                }
            });
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        generateData();

    }
}