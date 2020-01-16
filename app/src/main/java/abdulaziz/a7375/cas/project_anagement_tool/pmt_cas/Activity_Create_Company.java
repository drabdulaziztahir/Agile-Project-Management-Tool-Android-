package abdulaziz.a7375.cas.project_anagement_tool.pmt_cas;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;

public class Activity_Create_Company extends AppCompatActivity {
    String userPrimaryKey;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity__create__company);
        Intent intent = getIntent();
        userPrimaryKey = intent.getStringExtra("UserPrimaryKey");

        //Create company here...
        //And this USER is the admin of this company by default.

        Button btnCreateCompany = findViewById(R.id.btn_create_company);
        btnCreateCompany.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(Activity_Create_Company.this, Activity_AllProjects.class);
                startActivity(intent);
            }
        });
    }
}
