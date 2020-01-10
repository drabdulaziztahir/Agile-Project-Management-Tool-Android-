package abdulaziz.a7375.cas.project_anagement_tool.pmt_cas;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.RecyclerView;

import android.app.Dialog;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;

import java.util.ArrayList;
import java.util.List;

public class Activity_Create_Sprint_4 extends AppCompatActivity {
    Button btn_show_dialog;
    RecyclerView rc_selected_backLogs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity__create__sprint_4);

        btn_show_dialog = findViewById(R.id.btn_dialog_select_backlog);
        btn_show_dialog.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                Dialog dialog = new Dialog(Activity_Create_Sprint_4.this);
                dialog.setContentView(R.layout.dialog_add_backlogs_to_sprint);

                RecyclerView rc_select_backlogs  = dialog.findViewById(R.id.rv_select_backlogs);
                rc_select_backlogs.setHasFixedSize(true);
                Adapter_Select_BackLogs_For_Sprint adapter = new Adapter_Select_BackLogs_For_Sprint(generateBackLogs());
                rc_select_backlogs.setAdapter(adapter);

                dialog.findViewById(R.id.rv_select_developers_for_sprint);
                dialog.setTitle("Select BackLogs For Sprint");

                Button btn_select =dialog.findViewById(R.id.btn_select);
                btn_select.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {

                    }
                });

                dialog.show();

            }
        });
    }
    public List<Model_BackLog> generateBackLogs() {
        List<Model_BackLog> list = new ArrayList<>();
        list.add(new Model_BackLog(1, "Task 1", "Task 1 description", false,false));
        list.add(new Model_BackLog(2, "Task 2", "Task 2 description", false,false));
        list.add(new Model_BackLog(3, "Task 3", "Task 3 description", false,false));
        list.add(new Model_BackLog(4, "Task 4", "Task 4 description", false,false));
        list.add(new Model_BackLog(5, "Task 5", "Task 5 description", false,false));
        list.add(new Model_BackLog(6, "Task 6", "Task 6 description", false,false));
        list.add(new Model_BackLog(7, "Task 7", "Task 7 description", false,false));
        return list;
    }
}
