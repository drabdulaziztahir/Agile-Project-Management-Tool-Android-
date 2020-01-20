package abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Activities;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBaseModels.Model_Developer;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.R;

public class Activity_SignUp_Step2 extends AppCompatActivity {
    private String userPrimaryKey, username;
    private boolean isAdmin;
    EditText etGetUsername;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity__sign_up__step2);

        Button btnSetUsername = findViewById(R.id.btn_set_username);
        Intent intent = getIntent();

        if (intent.getStringExtra("UserPrimaryKey") != null) {
            userPrimaryKey = intent.getStringExtra("UserPrimaryKey");
        } else {
            //Get user Primary Key from Shared Preferences...
            //Activity_SignUp.SHARED_PREFERENCE_NAME;
            SharedPreferences sharedPreferences = getApplicationContext().getSharedPreferences(getString(R.string.Shared_Preferences), Context.MODE_PRIVATE);
            userPrimaryKey = sharedPreferences.getString(getString(R.string.Shared_Preferences_Key_Get_Current_User), null);

        }

        isAdmin = intent.getBooleanExtra("IsAdmin", false);

        etGetUsername = findViewById(R.id.et_username_signup);

        btnSetUsername.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                username = etGetUsername.getText().toString();
                FirebaseDatabase database = FirebaseDatabase.getInstance();
                DatabaseReference dbref = null;
                dbref = isAdmin ? database.getReference("PMT_CAS").child("Users").child("Admins") : database.getReference("PMT_CAS").child("Users").child("Developers");

                if (userPrimaryKey != null) {
                    dbref.child(userPrimaryKey).child("name").setValue(username).addOnCompleteListener(new OnCompleteListener<Void>() {
                        @Override
                        public void onComplete(@NonNull Task<Void> task) {
                            if (task.isSuccessful()) {
                                Toast.makeText(Activity_SignUp_Step2.this, "UserName Inserted Sucessfully.", Toast.LENGTH_SHORT).show();
                                if (isAdmin) {
                                    //Goto Admin page
                                    Intent intent = new Intent(Activity_SignUp_Step2.this, Activity_Create_Company.class);
                                    intent.putExtra("UserPrimaryKey", userPrimaryKey);
                                    startActivity(intent);
                                    finish();
                                } else {
                                    //Goto Developer page
                                    Intent intent = new Intent(Activity_SignUp_Step2.this, Activity_Developer_Approval.class);
                                    intent.putExtra("UserPrimaryKey", userPrimaryKey);
                                    startActivity(intent);
                                    finish();
                                }

                            } else {
                                //IF Any Error Occurs...Task Unsccessful
                                Toast.makeText(Activity_SignUp_Step2.this, "Some Error Occured Please try again", Toast.LENGTH_SHORT).show();
                            }
                        }
                    });

                }//User Null..

            }//On Click.

        });//Button Click listener.

    }//On create.

}
