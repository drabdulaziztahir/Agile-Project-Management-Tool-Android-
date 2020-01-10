package abdulaziz.a7375.cas.project_anagement_tool.pmt_cas;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.RecyclerView;

import android.os.Bundle;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

public class Activity_Sub_BackLogs extends AppCompatActivity {
    RecyclerView rvSubBackLog;
    FloatingActionButton fabAddNewSubBackLog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity__sub__back_logs);
        initViews();


    }


    private void initViews() {

        rvSubBackLog = findViewById(R.id.rv_Act_sub_bl);
        fabAddNewSubBackLog = findViewById(R.id.fab_add_new_sub_backlog);
    }


}
