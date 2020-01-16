package abdulaziz.a7375.cas.project_anagement_tool.pmt_cas;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;

import java.util.HashMap;
import java.util.Map;

import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBase.MyFireBase;

public class Activity_Create_Company extends AppCompatActivity {
    Button btnCreateCompany;

    EditText etCompanyName;
    EditText etCompanyDescrip;

    String userPrimaryKey;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity__create__company);
        Intent intent = getIntent();
        userPrimaryKey = intent.getStringExtra("UserPrimaryKey");

        //Create company here...
        //And this USER is the admin of this company by default.


        etCompanyName = findViewById(R.id.etCompanyNameCreateComp);
        etCompanyDescrip = findViewById(R.id.etCompanyDescCreateComp);


        btnCreateCompany = findViewById(R.id.btnCreateComp);
        btnCreateCompany.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                //create company in firebase with name as primary key and description from et



                Intent intent = new Intent(Activity_Create_Company.this, Activity_AllProjects.class);
                startActivity(intent);
            }
        });
    }
}
