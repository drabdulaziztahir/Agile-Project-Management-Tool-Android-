package abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Activities;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;

import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.R;

public class Activity_Developer_Approval extends AppCompatActivity {
    String userPrimaryKey;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity__developer__approval);
        Intent intent = getIntent();
        userPrimaryKey = intent.getStringExtra("UserPrimaryKey");


    }
}
