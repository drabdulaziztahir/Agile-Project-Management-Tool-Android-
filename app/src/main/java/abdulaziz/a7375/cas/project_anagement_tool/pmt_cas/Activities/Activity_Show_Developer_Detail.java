package abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Activities;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import android.content.Intent;
import android.os.Bundle;

import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Fragment.Fragment_Developer_Profile;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.R;

public class Activity_Show_Developer_Detail extends AppCompatActivity {
    FragmentManager fragmentManager;
    FragmentTransaction fragmentTransaction;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity__show__developer__detail);

        Intent intent = getIntent();
        String id  = intent.getStringExtra("Uid");

        fragmentManager = getSupportFragmentManager();
        fragmentTransaction = fragmentManager.beginTransaction();

        Fragment_Developer_Profile developer = new Fragment_Developer_Profile(id);
        fragmentTransaction.add(R.id.developer_profile_container, developer);
        fragmentTransaction.commit();

    }
}
