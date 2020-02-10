package abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Fragment;

import android.app.Dialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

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

import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Activities.MainActivity;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Adapters.Adapter_For_Admin;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBase.MyFireBase;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBaseModels.Admin_Profile_View;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBaseModels.Model_Admin;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBaseModels.Model_Comments;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBaseModels.Model_Developer;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.R;

public class Fragment_Admin_Profile extends Fragment {

    private RecyclerView rv_Profile_View;
    private Adapter_For_Admin adapter_for_admin;
    private List<Admin_Profile_View> list = new ArrayList<>();
    HashMap<String, Model_Developer> map;
    TextView tvName, tvEmail, tvEdit;
    Model_Admin model_admin;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.activity_activaty__admin__profile, null);
        rv_Profile_View = v.findViewById(R.id.rv_Profile_View);
        tvEdit = v.findViewById(R.id.tv_edit_admin_profile);
        tvName = v.findViewById(R.id.txtProfileAdminName);
        tvEmail = v.findViewById(R.id.txtEmailAdminProfile);

        map = new HashMap<>();
        generateData();
        rv_Profile_View.setHasFixedSize(true);
        adapter_for_admin = new Adapter_For_Admin(list, getContext());
        rv_Profile_View.setLayoutManager(new LinearLayoutManager(v.getContext(), LinearLayoutManager.VERTICAL, false));
        rv_Profile_View.setAdapter(adapter_for_admin);
        rv_Profile_View.addItemDecoration(new DividerItemDecoration(v.getContext(), DividerItemDecoration.VERTICAL));

        SharedPreferences preferences = getContext().getSharedPreferences(getResources().getString(R.string.Shared_Preferences), Context.MODE_PRIVATE);
        final String adminId = preferences.getString(getString(R.string.Shared_Preferences_Key_Get_Current_User), null);
        if (adminId != null) {
            MyFireBase.ADMINS_REFERENCE.child(adminId).addValueEventListener(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                    model_admin = dataSnapshot.getValue(Model_Admin.class);
                    tvEdit.setClickable(true);
                    tvName.setText(model_admin.getName());
                    if (model_admin.getEmail() != null) {
                        tvEmail.setText(model_admin.getEmail());
                    } else {
                        tvEmail.setText("Email is not provided.");
                    }

                }

                @Override
                public void onCancelled(@NonNull DatabaseError databaseError) {

                }
            });
        } else {
            Toast.makeText(getContext(), "Admin Id not found.", Toast.LENGTH_SHORT).show();
        }

        tvEdit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                final Dialog dialog = new Dialog(getContext());
                dialog.setContentView(R.layout.dialog_for_edit_admin_profile);
                final EditText etAdminName = dialog.findViewById(R.id.etEditNameOfAdmin);
                final EditText etAdminEmail = dialog.findViewById(R.id.etEditEmailOfAdmin);
                Button btnUpdate = dialog.findViewById(R.id.btnUpdateAdminProfile);
                etAdminName.setText(tvName.getText().toString());
                etAdminEmail.setText(tvEmail.getText().toString());
                btnUpdate.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        if (!(etAdminEmail.getText().toString().isEmpty() || etAdminName.getText().toString().isEmpty())) {
                            Map map = new HashMap<>();
                            map.put("name", etAdminEmail.getText().toString());
                            map.put("email", etAdminEmail.getText().toString());
                            MyFireBase.ADMINS_REFERENCE.child(adminId).updateChildren(map).addOnSuccessListener(new OnSuccessListener() {
                                @Override
                                public void onSuccess(Object o) {
                                    tvName.setText(etAdminName.toString());
                                    tvEmail.setText(etAdminEmail.toString());

                                }
                            });
                        }


                    }
                });
                dialog.show();
            }
        });

        return v;

    }

    public void generateData() {
        MyFireBase.BACKLOGS_REFERENCE.child(MainActivity.projectKey).addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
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
                                list.clear();
                                for (DataSnapshot snapshot1 : dataSnapshot.getChildren()) {
                                    Model_Comments comments = snapshot1.getValue(Model_Comments.class);
                                    Admin_Profile_View view = new Admin_Profile_View(0, "", backLogName, backLogKey, comments.getComment(), comments.getPostedDate(), backLogAssigneeId);
                                    map.put(view.getBackLogAssignedToId(), new Model_Developer());
                                    list.add(view);

                                }
                                MyFireBase.DEVELOPERS_REFERENCE.addValueEventListener(new ValueEventListener() {
                                    @Override
                                    public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                                        for (DataSnapshot snapshot1 : dataSnapshot.getChildren()) {
                                            if (map.containsKey(snapshot1.getValue(Model_Developer.class).getUid())) {
                                                map.put(snapshot1.getValue(Model_Developer.class).getUid(), snapshot1.getValue(Model_Developer.class));
                                            }
                                        }
                                        Adapter_For_Admin.setMapDeveloper(map);
                                        adapter_for_admin.notifyDataSetChanged();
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
}