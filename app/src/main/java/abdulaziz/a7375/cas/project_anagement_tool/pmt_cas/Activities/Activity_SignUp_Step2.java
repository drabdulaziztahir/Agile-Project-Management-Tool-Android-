package abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Activities;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.iid.FirebaseInstanceId;
import com.google.firebase.iid.InstanceIdResult;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBase.MyFireBase;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBaseModels.Model_Admin;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBaseModels.Model_Developer;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBaseModels.Model_Sub_Admin;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FirebaseMessaging.PushNotification;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.R;

public class Activity_SignUp_Step2 extends AppCompatActivity {
    private String userPrimaryKey, username, devSelectedCompanyName, devSelectedCompanyId;

    private boolean isAdmin, isSubAdmin;
    EditText etGetUsername;
    SharedPreferences sharedPreferences;
    SharedPreferences.Editor editor;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity__sign_up__step2);

        Button btnSetUsername = findViewById(R.id.btn_set_username);
        Intent intent = getIntent();
        userPrimaryKey = intent.getStringExtra("UserPrimaryKey");

        isAdmin = intent.getBooleanExtra("IsAdmin", false);
        isSubAdmin = intent.getBooleanExtra("IsSubAdmin", false);

        if (!isAdmin) {
            devSelectedCompanyId = intent.getStringExtra("SelectedCompanyId");
            devSelectedCompanyName = intent.getStringExtra("SelectedCompanyName");

        }

        sharedPreferences = this.getSharedPreferences(getString(R.string.Shared_Preferences), Context.MODE_PRIVATE);

        etGetUsername = findViewById(R.id.et_username_signup);
        Log.d("mytagg", userPrimaryKey);
        btnSetUsername.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                username = etGetUsername.getText().toString();
                if (!username.isEmpty()) {
                    FirebaseDatabase database = FirebaseDatabase.getInstance();
                    DatabaseReference dbref = null;
                    dbref = isAdmin ? database.getReference("PMT_CAS").child("Users").child("Admins") : database.getReference("PMT_CAS").child("Users").child("Developers");

                    if (isAdmin) {
                        Model_Admin admin = new Model_Admin();
                        admin.setName(username);
                        admin.setUid(userPrimaryKey);

                        if (userPrimaryKey != null) {

                            ///setting token
                            generateAndUpdateTokenForUser(dbref, userPrimaryKey);

                            dbref.child(userPrimaryKey).setValue(admin).addOnCompleteListener(new OnCompleteListener<Void>() {
                                @Override
                                public void onComplete(@NonNull Task<Void> task) {
                                    if (task.isSuccessful()) {
                                        Toast.makeText(Activity_SignUp_Step2.this, "UserName Inserted Sucessfully.", Toast.LENGTH_SHORT).show();

                                        editor = sharedPreferences.edit();
                                        editor.putBoolean(getString(R.string.Shared_Preferences_Key_Initial_Setup_Complete), true);
                                        editor.putString(getString(R.string.Shared_Preferences_Key_Get_Current_User), userPrimaryKey);
                                        editor.apply();

                                        //Goto Admin page
                                        Intent intent = new Intent(Activity_SignUp_Step2.this, Activity_All_Companies.class);
                                        intent.putExtra("UserPrimaryKey", userPrimaryKey);
                                        startActivity(intent);
                                        finish();

                                    } else {
                                        //IF Any Error Occurs...Task Unsccessful
                                        Toast.makeText(Activity_SignUp_Step2.this, "Some Error Occured Please try again", Toast.LENGTH_SHORT).show();
                                    }
                                }
                            });

                        }//User Null..


                    } else if (isSubAdmin) {

                        Model_Sub_Admin subAdmin = new Model_Sub_Admin();
                        subAdmin.setUid(userPrimaryKey);
                        subAdmin.setName(username);

                        ///setting token
                        generateAndUpdateTokenForUser(MyFireBase.SUB_ADMINS_REFERENCE, userPrimaryKey);
                        MyFireBase.SUB_ADMINS_REFERENCE.child(userPrimaryKey).setValue(subAdmin).addOnSuccessListener(new OnSuccessListener<Void>() {
                            @Override
                            public void onSuccess(Void aVoid) {
                                MyFireBase.COMPANY_REFERENCE.child(devSelectedCompanyId).child("SubAdmins").child(userPrimaryKey).setValue("Request_Is_Pending").addOnSuccessListener(new OnSuccessListener<Void>() {
                                    @Override
                                    public void onSuccess(Void aVoid) {
                                        //////////////////////////////////////////sending notification to Company owner///////////////////////
                                        initializeNotificationByDeveloperToOwner(username, devSelectedCompanyId);

                                        editor = sharedPreferences.edit();
                                        Log.d("ggggggggggg", "Putting key in pref" + userPrimaryKey);
                                        editor.putBoolean(getString(R.string.Shared_Preferences_Key_Is_Current_User_Sub_Admin), true);
                                        editor.putString(getString(R.string.Shared_Preferences_Key_Get_Current_User), userPrimaryKey);
                                        editor.apply();
                                        Intent intent1 = new Intent(Activity_SignUp_Step2.this, Activity_All_Companies.class);
                                        intent1.putExtra("CurrentUserKey", userPrimaryKey);
                                        intent1.putExtra("IsCurrentUserSubAdmin", true);
                                        startActivity(intent1);
                                        finish();
                                    }
                                });
                            }
                        });

                    } else {
                        Model_Developer developer = new Model_Developer(username, "My Description", false);
                        developer.setDeveloperThumbnail("");
                        developer.setUid(userPrimaryKey);

                        if (userPrimaryKey != null) {
                            ///setting token
                            generateAndUpdateTokenForUser(dbref, userPrimaryKey);

                            dbref.child(userPrimaryKey).setValue(developer).addOnCompleteListener(new OnCompleteListener<Void>() {
                                @Override
                                public void onComplete(@NonNull Task<Void> task) {
                                    if (task.isSuccessful()) {
                                        Toast.makeText(Activity_SignUp_Step2.this, "UserName Inserted Sucessfully.", Toast.LENGTH_SHORT).show();

                                        editor = sharedPreferences.edit();
                                        editor.putBoolean(getString(R.string.Shared_Preferences_Key_Initial_Setup_Complete), true);
                                        editor.putBoolean(getString(R.string.Shared_Preferences_Key_Is_Current_User_Admin), false);
                                        editor.apply();

                                        MyFireBase.COMPANY_REFERENCE.child(devSelectedCompanyId)
                                                .child("Developers")
                                                .child(userPrimaryKey)
                                                //.child("Status")
                                                .setValue("Request_Is_Pending")
                                                .addOnCompleteListener(new OnCompleteListener<Void>() {
                                                    @Override
                                                    public void onComplete(@NonNull Task<Void> task) {
                                                        if (task.isSuccessful()) {
                                                            editor = sharedPreferences.edit();
                                                            editor.putBoolean(getString(R.string.Shared_Preferences_Key_Is_Developer_Waiting), true);
                                                            editor.putString(getString(R.string.Shared_Preferences_Key_Developer_Waiting_CompanyId), devSelectedCompanyId);
                                                            Log.d("ggggggggggg", "Putting key in pref" + userPrimaryKey);
                                                            editor.putString(getString(R.string.Shared_Preferences_Key_Get_Current_User), userPrimaryKey);
                                                            editor.commit();

                                                            //////////////////////////////////////////sending notification to Company owner///////////////////////
                                                            initializeNotificationByDeveloperToOwner(username, devSelectedCompanyId);


                                                            Intent intent1 = new Intent(Activity_SignUp_Step2.this, Activity_Developer_Approval.class);
                                                            intent1.putExtra("CompanyName", devSelectedCompanyName);
                                                            intent1.putExtra("CompanyId", devSelectedCompanyId);
                                                            intent1.putExtra("RequestedDeveloperId", userPrimaryKey);
                                                            startActivity(intent1);
                                                            //  finish();
                                                        } else {
                                                            Toast.makeText(Activity_SignUp_Step2.this, "Error." + task.getException(), Toast.LENGTH_LONG).show();
                                                        }
                                                    }
                                                });
                                    } else {
                                        //IF Any Error Occurs...Task Unsccessful
                                        Toast.makeText(Activity_SignUp_Step2.this, "Some Error Occured Please try again", Toast.LENGTH_SHORT).show();
                                    }
                                }
                            });

                        }//User Null..

                    }//user is developer.

                }//Check if username is provided.

            }//On Click.

        });//Button Click listener.

    }//On create.


    //sending notification to company owner by  developer
    private void initializeNotificationByDeveloperToOwner(final String username, final String devSelectedCompanyId) {
        //get company owner device toke first

        //company Admin is
        FirebaseDatabase.getInstance().getReference("PMT_CAS").child("Company").child(devSelectedCompanyId).child("CompanyDetails").addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {


                if (dataSnapshot.hasChildren()) {
                    String adminKey = dataSnapshot.child("adminId").getValue(String.class);
                    String companyName = dataSnapshot.child("name").getValue(String.class);
                    prepareNotificationByDeveloperToOwner(username, userPrimaryKey, devSelectedCompanyId, companyName, adminKey);

                }


            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {

            }
        });


    }

    private void prepareNotificationByDeveloperToOwner(final String username, final String userKey, final String CompanyKey, final String companyName, String adminKey) {
        //get token key of admin then send notification along
        FirebaseDatabase.getInstance().getReference("PMT_CAS").child("Users").child("Admins").child(adminKey).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {

                if (dataSnapshot.hasChildren()) {
                    String admin_device_token = dataSnapshot.child("deviceTokenId").getValue(String.class);
                    String amdin_name = dataSnapshot.child("name").getValue(String.class);

                    sendNotificationByDeveloperToOwner(username, userKey, CompanyKey, companyName, amdin_name, admin_device_token);

                }

            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {

            }
        });


    }


    ///sendig notification finally to owner and saving it notification node
    private void sendNotificationByDeveloperToOwner(String username, String userKey, final String companyKey, final String companyName, String amdin_name, String admin_device_token) {

        String msgBody;
        String titleOfNotification;
        if (isSubAdmin) {
            titleOfNotification = "SCRUM MASTER JOIN REQUEST";
            msgBody = username + " sent you request to join company as scrum master in company " + companyName;
        } else {
            titleOfNotification = "DEVELOPER JOIN REQUEST";
            msgBody = username + " sent you request to join company as developer in company " + companyName;
        }

        PushNotification.sendPushNotificationByandTo(titleOfNotification, msgBody, admin_device_token);

        //create notifications node in firebase
        DatabaseReference ref = FirebaseDatabase.getInstance().getReference("PMT_CAS").child("Notifications").child("Company").child(companyKey).child("companyNotifications");
        String notificationPushId = ref.push().getKey();

        Map<String, Object> map = new HashMap<>();
        map.put("title", titleOfNotification);
        map.put("body", msgBody);
        map.put("flag", "requested");
        map.put("notificationKey", notificationPushId);
        map.put("fromKey", userKey);

//        FirebaseDatabase.getInstance().getReference("PMT_CAS").child("Company").child(companyKey).child("Notifications").child("JoinRequests").child(userKey)

        ref.child(notificationPushId).updateChildren(map).addOnCompleteListener(new OnCompleteListener() {
            @Override
            public void onComplete(@NonNull Task task) {
                if (task.isSuccessful()) {

                    Toast.makeText(Activity_SignUp_Step2.this, "Notification Sent To Owner of " + companyName, Toast.LENGTH_SHORT).show();

                } else {

                    Toast.makeText(Activity_SignUp_Step2.this, "Unable To send Notification to Owener of " + companyName, Toast.LENGTH_SHORT).show();

                }
            }
        });


    }


    //token generation and saving in database
    private void generateAndUpdateTokenForUser(final DatabaseReference dbref, final String userPrimaryKey) {

        Log.d("mytaggg", dbref.child(userPrimaryKey) + " ::::");

        FirebaseInstanceId.getInstance().getInstanceId().addOnCompleteListener(new OnCompleteListener<InstanceIdResult>() {

            @Override
            public void onComplete(@NonNull Task<InstanceIdResult> task) {

                if (!task.isSuccessful()) {
                    Log.w("mytag", "getInstanceId failed", task.getException());
                    return;
                } else {

                    final String token = Objects.requireNonNull(task.getResult()).getToken();

                    Map<String, Object> tokenMap = new HashMap<>();
                    tokenMap.put("deviceTokenId", token);

                    dbref.child(userPrimaryKey).updateChildren(tokenMap).addOnCompleteListener(new OnCompleteListener<Void>() {
                        @Override
                        public void onComplete(@NonNull Task<Void> task) {
                            Log.d("mytag", "token updated too " + token);
                        }
                    });

                }

            }

        });


    }

}
