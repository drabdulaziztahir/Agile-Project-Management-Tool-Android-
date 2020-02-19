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
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.iid.FirebaseInstanceId;
import com.google.firebase.iid.InstanceIdResult;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBase.MyFireBase;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBaseModels.Model_Admin;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBaseModels.Model_Developer;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBaseModels.Model_Sub_Admin;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.R;

public class Activity_SignUp_Step2 extends AppCompatActivity {
    private String userPrimaryKey, username, devSelectedCompanyName, devSelectedCompanyId;
    private String deviceTokenId;
    private boolean isAdmin, isSubAdmin;
    EditText etGetUsername;
    SharedPreferences sharedPreferences;
    SharedPreferences.Editor editor;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity__sign_up__step2);

        Button btnSetUsername = findViewById(R.id.btn_set_username);
        final Intent intent = getIntent();
        userPrimaryKey = intent.getStringExtra("UserPrimaryKey");

        isAdmin = intent.getBooleanExtra("IsAdmin", false);
        isSubAdmin = intent.getBooleanExtra("IsSubAdmin", false);

        if (!isAdmin) {
            devSelectedCompanyId = intent.getStringExtra("SelectedCompanyId");
            devSelectedCompanyName = intent.getStringExtra("SelectedCompanyName");

        }

        sharedPreferences = this.getSharedPreferences(getString(R.string.Shared_Preferences), Context.MODE_PRIVATE);

        etGetUsername = findViewById(R.id.et_username_signup);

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
                        generateAndUpdateTokenForUser(dbref, userPrimaryKey);

                        MyFireBase.SUB_ADMINS_REFERENCE.child(userPrimaryKey).setValue(subAdmin).addOnSuccessListener(new OnSuccessListener<Void>() {
                            @Override
                            public void onSuccess(Void aVoid) {
                                MyFireBase.COMPANY_REFERENCE.child(devSelectedCompanyId).child("SubAdmins").child(userPrimaryKey).setValue("Request_Is_Pending").addOnSuccessListener(new OnSuccessListener<Void>() {
                                    @Override
                                    public void onSuccess(Void aVoid) {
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
                                                            Intent intent1 = new Intent(Activity_SignUp_Step2.this, Activity_Developer_Approval.class);
                                                            intent1.putExtra("CompanyName", devSelectedCompanyName);
                                                            intent1.putExtra("CompanyId", devSelectedCompanyId);
                                                            intent1.putExtra("RequestedDeveloperId", userPrimaryKey);
                                                            startActivity(intent1);
                                                            finish();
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


    //token generation and saving in database
    private void generateAndUpdateTokenForUser(final DatabaseReference dbref, final String userPrimaryKey) {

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
                       Log.d("mytag","token updated too "+token);
                        }
                    });

                }

            }

        });


    }

}
