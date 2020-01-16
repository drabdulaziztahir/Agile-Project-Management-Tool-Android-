package abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Activities;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;

import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.R;

public class Activity_SignUp_Step2 extends AppCompatActivity {
    private String userPrimaryKey;
    private boolean isAdmin;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity__sign_up__step2);

        Button btnSetUsername = findViewById(R.id.btn_set_username);
        Intent intent = getIntent();
        userPrimaryKey = intent.getStringExtra("UserPrimaryKey");
        isAdmin = intent.getBooleanExtra("IsAdmin",false);

        btnSetUsername.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (isAdmin){
                    Intent intent = new Intent(Activity_SignUp_Step2.this, Activity_Create_Company.class);
                    intent.putExtra("UserPrimaryKey",userPrimaryKey);
                    startActivity(intent);
                    finish();
                }else{
                    Intent intent = new Intent(Activity_SignUp_Step2.this, Activity_Developer_Approval.class);
                    intent.putExtra("UserPrimaryKey",userPrimaryKey);
                    startActivity(intent);
                    finish();
                }

            }
        });


    }
}
