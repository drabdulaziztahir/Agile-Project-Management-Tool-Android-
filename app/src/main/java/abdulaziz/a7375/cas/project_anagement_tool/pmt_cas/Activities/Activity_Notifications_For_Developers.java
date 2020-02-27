package abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Activities;

import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.widget.Toast;

import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.R;

public class Activity_Notifications_For_Developers extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity__notifications__for__developers);


        Toast.makeText(this, "Notifications for Developers", Toast.LENGTH_SHORT).show();
    }
}
