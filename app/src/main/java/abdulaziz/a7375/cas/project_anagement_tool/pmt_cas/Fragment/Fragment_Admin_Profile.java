package abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Fragment;

import android.app.Dialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Activities.MainActivity;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Adapters.Adapter_For_Admin;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBase.MyFireBase;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBaseModels.Admin_Profile_View;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBaseModels.Model_Comments;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBaseModels.Model_Developer;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.R;

public class Fragment_Admin_Profile extends Fragment {

    private RecyclerView rv_Profile_View;
    private Adapter_For_Admin adapter_for_admin;
    private List<Admin_Profile_View> list = new ArrayList<>();
    HashMap<String, Model_Developer> map;
    TextView tvEdit;
    ProgressBar progressBar;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.activity_activaty__admin__profile, null);
        rv_Profile_View = v.findViewById(R.id.rv_Profile_View);
        tvEdit = v.findViewById(R.id.tv_edit_admin_profile);
        progressBar = v.findViewById(R.id.progress_bar);


        map = new HashMap<>();
        generateData();
        rv_Profile_View.setHasFixedSize(true);
        adapter_for_admin = new Adapter_For_Admin(list, getContext());
        rv_Profile_View.setLayoutManager(new LinearLayoutManager(v.getContext(), LinearLayoutManager.VERTICAL, false));
        rv_Profile_View.setAdapter(adapter_for_admin);
        rv_Profile_View.addItemDecoration(new DividerItemDecoration(v.getContext(), DividerItemDecoration.VERTICAL));

        tvEdit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                final Dialog dialog = new Dialog(getContext());
                dialog.setContentView(R.layout.dialog_for_edit_admin_profile);


                dialog.show();
            }
        });

        return v;

    }

    public void generateData() {
        list.clear();
        MyFireBase.BACKLOGS_REFERENCE.child(MainActivity.projectKey).addListenerForSingleValueEvent(new ValueEventListener() {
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
                        MyFireBase.BACKLOGS_REFERENCE.child(MainActivity.projectKey).child(backLogKey).child("Comments").limitToFirst(1).addValueEventListener(new ValueEventListener() {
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
                                        progressBar.setVisibility(View.GONE);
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


    @Override
    public void onResume() {
       generateData();
        super.onResume();
    }
}