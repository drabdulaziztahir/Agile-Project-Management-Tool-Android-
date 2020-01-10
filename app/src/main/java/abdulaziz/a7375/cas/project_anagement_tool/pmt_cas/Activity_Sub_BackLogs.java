package abdulaziz.a7375.cas.project_anagement_tool.pmt_cas;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.os.Bundle;
import android.view.View;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;

public class Activity_Sub_BackLogs extends AppCompatActivity {
    RecyclerView rvSubBackLog;
    FloatingActionButton fabAddNewSubBackLog;
    Adapter_Sub_BackLogs adapter_sub_backLogs;
    List<Model_sub_back_logs> back_logs_list;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity__sub__back_logs);
        initViews();
        back_logs_list = new ArrayList<>();

        adapter_sub_backLogs = new Adapter_Sub_BackLogs(this, generateData());
        rvSubBackLog.setAdapter(adapter_sub_backLogs);
        rvSubBackLog.setHasFixedSize(true);
        rvSubBackLog.setLayoutManager(new LinearLayoutManager(this));
        adapter_sub_backLogs.notifyDataSetChanged();


        fabAddNewSubBackLog.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                //dialogue to add new subTask
                AlertDialog alertDialog

            }
        });


    }

    private List<Model_sub_back_logs> generateData() {
        back_logs_list.add(new Model_sub_back_logs(1, "title", "descrition", "start"));
        back_logs_list.add(new Model_sub_back_logs(1, "title", "descrition", "progress"));
        back_logs_list.add(new Model_sub_back_logs(1, "title", "descrition", "start"));
        back_logs_list.add(new Model_sub_back_logs(1, "title", "descrition", "start"));
        back_logs_list.add(new Model_sub_back_logs(1, "title", "descrition", "progress"));
        back_logs_list.add(new Model_sub_back_logs(1, "title", "descrition", "start"));
        back_logs_list.add(new Model_sub_back_logs(1, "title", "descrition", "progress"));
        back_logs_list.add(new Model_sub_back_logs(1, "title", "descrition", "start"));
        back_logs_list.add(new Model_sub_back_logs(1, "title", "descrition", "done"));
        back_logs_list.add(new Model_sub_back_logs(1, "title", "descrition", "start"));
        back_logs_list.add(new Model_sub_back_logs(1, "title", "descrition", "start"));
        back_logs_list.add(new Model_sub_back_logs(1, "title", "descrition", "done"));


        return back_logs_list;


    }


    private void initViews() {

        rvSubBackLog = findViewById(R.id.rv_Act_sub_bl);
        fabAddNewSubBackLog = findViewById(R.id.fab_add_new_sub_backlog);


    }


}
