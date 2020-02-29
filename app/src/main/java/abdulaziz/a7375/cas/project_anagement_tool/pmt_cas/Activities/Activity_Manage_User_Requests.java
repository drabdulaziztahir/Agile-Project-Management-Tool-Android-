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

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Adapters.Adapter_Manage_Developer_Requests;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBase.MyFireBase;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBaseModels.Model_Developer;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBaseModels.Model_Sub_Admin;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBaseModels.Model_User_Request;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FirebaseMessaging.PushNotification;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.R;

public class Activity_Manage_User_Requests extends AppCompatActivity {
    List<String> developerKeys = new ArrayList<>();
    List<String> subAdminKeys = new ArrayList<>();
    List<Model_User_Request> adapterList = new ArrayList<>();
    RecyclerView rvManageDeveloper;
    Adapter_Manage_Developer_Requests adapter;
    Button btnDone;
    ProgressBar progressBar;
    String companyKey, companyName;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity__manage__developer__requests);

        Intent intent = getIntent();
        companyKey = intent.getStringExtra("CompanyKey");
        companyName = intent.getStringExtra("CompanyName");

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

                        updateNotification(companyKey, modelUserRequest.getUid(), true, modelUserRequest.isRequestedForSubAdmin());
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
                        Toast.makeText(Activity_Manage_User_Requests.this, modelUserRequest.getName() + "Rejected Company", Toast.LENGTH_SHORT).show();
                        updateNotification(companyKey, modelUserRequest.getUid(), false, modelUserRequest.isRequestedForSubAdmin());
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


    //updating it so that while admin listening notifications the value should be updated accordingly
    private void updateNotification(final String companyKey, final String uid, final boolean isAccepted, final boolean isRequestOfSubAdmin) {

        final DatabaseReference reference = FirebaseDatabase.getInstance().getReference("PMT_CAS").child("Notifications").child("Company").child(companyKey);
        reference.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                if (dataSnapshot.hasChildren()) {


                    for (DataSnapshot snapshot : dataSnapshot.getChildren()) {

                        String fromKey = snapshot.child("fromKey").getValue(String.class);
                        if (fromKey.equals(uid)) {
                            if (isAccepted) {
                                reference.child(snapshot.getKey()).child("flag").setValue("added");
                                prepareSendNotificationToDeveloper(companyKey, uid, true, isRequestOfSubAdmin);
                            } else {
                                reference.child(snapshot.getKey()).child("flag").setValue("denied");
                                prepareSendNotificationToDeveloper(companyKey, uid, false, isRequestOfSubAdmin);
                            }
                        }
                    }
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {

            }
        });


    }

    private void prepareSendNotificationToDeveloper(String companyKey, final String uid, boolean isAccepted, final boolean isRequestOfSubAdmin) {
        final String title, body;
        DatabaseReference dbRef;
        if (isRequestOfSubAdmin) { //for sub admin request

            dbRef = FirebaseDatabase.getInstance().getReference("PMT_CAS").child("Notifications").child("Users").child("SubAdmins").child(uid);
            if (isAccepted) {
                title = "REQUEST APPROVED";
                body = "Your request to join company " + companyName + " as scrum master was approved";
            } else {
                title = "REQUEST DENIED";
                body = "Your request to join company " + companyName + " as scrum master was denied";
            }
        } else {
            dbRef = FirebaseDatabase.getInstance().getReference("PMT_CAS").child("Notifications").child("Users").child("Developers").child(uid);
            ///for developer request
            if (isAccepted) {
                title = "REQUEST APPROVED";
                body = "Your request to join company " + companyName + " as developer was approved";
            } else {
                title = "REQUEST DENIED";
                body = "Your request to join company " + companyName + " as developer was denied";
            }
        }


        String notificationId = dbRef.push().getKey();

        Map map = new HashMap();
        map.put("title", title);
        map.put("body", body);
        map.put("NotificationKey", notificationId);
        map.put("flag", false);

        dbRef.child(notificationId).setValue(map).addOnCompleteListener(new OnCompleteListener<Void>() {
            @Override
            public void onComplete(@NonNull Task<Void> task) {
                if (task.isSuccessful()) {

                    sendNotificationToDeveloper(uid, title, body, isRequestOfSubAdmin);
                }
            }
        });


    }

    private void sendNotificationToDeveloper(String uid, final String title, final String body, boolean isRequestOfSubAdmin) {
        //get tokens
        DatabaseReference dbRef = FirebaseDatabase.getInstance().getReference("PMT_CAS").child("Users");
        if (isRequestOfSubAdmin) {
            dbRef = dbRef.child("SubAdmins").child(uid).child("deviceTokenId");
        } else {
            dbRef = dbRef.child("Developers").child(uid).child("deviceTokenId");
        }
        dbRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {

                if (dataSnapshot.exists()) {
                    PushNotification.sendPushNotificationByandTo(title, body, dataSnapshot.getValue(String.class));
                }

            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {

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

                            if (developerKeys.contains(snapshot.getValue(Model_Developer.class).getUid())) {
                                Log.d("xxxxxxxxxxxxxxxxxxx", "Snapshot....." + snapshot.toString());
                                Model_Developer developer = snapshot.getValue(Model_Developer.class);
                                Model_User_Request model_user_request = new Model_User_Request(developer.getName(), developer.getUid(), false);
                                Log.d("xxxxxxxxxxxxxxxxxxxx", "Adding in adapter list" + developer.getUid());
                                adapterList.add(model_user_request);
                            }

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
                            Log.d("ccccccccccc", "Fetching scrum request.." + snapshot.getKey());
                            subAdminKeys.add(snapshot.getKey());
                        }
                    }
                }

                //CHECKING SCRUM MASTER REQUESTS..
                MyFireBase.SUB_ADMINS_REFERENCE.addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                        for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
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

                Log.d("xxxxxxxxxxxxxxx", "CHecking all lists..." + "Developer keys" + developerKeys.size() + "Sub admins keys" + subAdminKeys.size() + "List size...." + adapterList.size());
                if (adapterList.size() == 0) {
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