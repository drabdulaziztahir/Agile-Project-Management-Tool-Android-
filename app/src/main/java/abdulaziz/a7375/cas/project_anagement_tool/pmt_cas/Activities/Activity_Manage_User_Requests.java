package abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Activities;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Adapters.Adapter_Manage_Developer_Requests;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBase.MyFireBase;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBaseModels.Model_Developer;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBaseModels.Model_Sub_Admin;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBaseModels.Model_User_Request;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.R;

public class Activity_Manage_User_Requests extends AppCompatActivity {
    List<String> developerKeys = new ArrayList<>();
    List<String> subAdminKeys = new ArrayList<>();
    List<Model_User_Request> adapterList = new ArrayList<>();
    RecyclerView rvManageDeveloper;
    Adapter_Manage_Developer_Requests adapter;
    Button btnDone;
    ProgressBar progressBar;
    String companyKey;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity__manage__developer__requests);

        Intent intent = getIntent();
        companyKey = intent.getStringExtra("CompanyKey");

        rvManageDeveloper = findViewById(R.id.rv_manage_developers);
        btnDone = findViewById(R.id.btn_done);
        progressBar = findViewById(R.id.progress_bar);

        getRequests();

        rvManageDeveloper.setHasFixedSize(true);
        rvManageDeveloper.setLayoutManager(new LinearLayoutManager(this));
        adapter = new Adapter_Manage_Developer_Requests(adapterList, companyKey, new Adapter_Manage_Developer_Requests.IUserRequestHandler() {
            @Override
            public void onAccept(final Model_User_Request modelUserRequest) {

                DatabaseReference dbref = modelUserRequest.isRequestedForSubAdmin() ? MyFireBase.COMPANY_REFERENCE.child(companyKey).child("SubAdmins").child(modelUserRequest.getUid()) : MyFireBase.COMPANY_REFERENCE.child(companyKey).child("Developers").child(modelUserRequest.getUid());
                dbref.setValue("Added").addOnSuccessListener(new OnSuccessListener<Void>() {
                    @Override
                    public void onSuccess(Void aVoid) {
                        Toast.makeText(Activity_Manage_User_Requests.this, modelUserRequest.getName() + " Added to Company", Toast.LENGTH_SHORT).show();
                        getRequests();
                    }
                });
            }

            @Override
            public void onReject(final Model_User_Request modelUserRequest) {
                DatabaseReference dbref = modelUserRequest.isRequestedForSubAdmin() ? MyFireBase.COMPANY_REFERENCE.child(companyKey).child("SubAdmins").child(modelUserRequest.getUid()) : MyFireBase.COMPANY_REFERENCE.child(companyKey).child("Developers").child(modelUserRequest.getUid());
                dbref.setValue("Rejected").addOnSuccessListener(new OnSuccessListener<Void>() {
                    @Override
                    public void onSuccess(Void aVoid) {
                        Toast.makeText(Activity_Manage_User_Requests.this, modelUserRequest.getName() + " Added to Company", Toast.LENGTH_SHORT).show();
                        getRequests();
                    }
                });
            }
        });
        rvManageDeveloper.setAdapter(adapter);

        btnDone.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

    }

    public void getRequests() {

        adapterList.clear();
        developerKeys.clear();
        subAdminKeys.clear();

        MyFireBase.COMPANY_REFERENCE.child(companyKey).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                progressBar.setVisibility(View.GONE);

                for (DataSnapshot snapshot : dataSnapshot.child("Developers").getChildren()) {
                    if (snapshot.getKey() != null) {
                        if (snapshot.getValue().equals("Request_Is_Pending")) {
                            developerKeys.add(snapshot.getKey());
                        }
                    }
                }

                MyFireBase.DEVELOPERS_REFERENCE.addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                        for (DataSnapshot snapshot : dataSnapshot.getChildren()) {

                            if (developerKeys.contains(snapshot.getValue(Model_Developer.class).getUid())){
                                Log.d("xxxxxxxxxxxxxxxxxxx","Snapshot....."+snapshot.toString());
                                Model_Developer developer = snapshot.getValue(Model_Developer.class);
                                Model_User_Request model_user_request = new Model_User_Request(developer.getName(), developer.getUid(), false);
                                Log.d("xxxxxxxxxxxxxxxxxxxx","Adding in adapter list"+developer.getUid());
                                adapterList.add(model_user_request);
                            };
                        }
                        adapter.notifyDataSetChanged();
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError databaseError) {

                    }
                });


                for (DataSnapshot snapshot : dataSnapshot.child("SubAdmins").getChildren()) {
                    if (snapshot.getKey() != null) {
                        if (snapshot.getValue(String.class).equals("Request_Is_Pending")) {
                            Log.d("ccccccccccc","Fetching scrum request.."+snapshot.getKey());
                            subAdminKeys.add(snapshot.getKey());
                        }
                    }
                }

                //CHECKING SCRUM MASTER REQUESTS..
                MyFireBase.SUB_ADMINS_REFERENCE.addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                        for (DataSnapshot snapshot : dataSnapshot.getChildren()){
                            Model_Sub_Admin subAdmin = snapshot.getValue(Model_Sub_Admin.class);
                            if (subAdminKeys.contains(subAdmin.getUid())) {
                                Model_User_Request model_user_request = new Model_User_Request(subAdmin.getName(), subAdmin.getUid(), true);
                                adapterList.add(model_user_request);
                            }
                        }
                        adapter.notifyDataSetChanged();
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError databaseError) {

                    }
                });

                Log.d("xxxxxxxxxxxxxxx","CHecking all lists..."+"Developer keys"+developerKeys.size()+"Sub admins keys"+subAdminKeys.size()+"List size...."+adapterList.size());
                if (adapterList.size()==0) {
                    //Show something...
                    Toast.makeText(Activity_Manage_User_Requests.this, "No Requests To Display.", Toast.LENGTH_LONG).show();
                } else {
                    rvManageDeveloper.setVisibility(View.VISIBLE);
                    adapter.notifyDataSetChanged();
                }

            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
            }
        });
    }
}