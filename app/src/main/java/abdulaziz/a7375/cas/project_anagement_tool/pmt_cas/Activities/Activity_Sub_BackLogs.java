package abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Activities;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.app.Dialog;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;

import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Adapters.Adapter_Sub_BackLogs;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBaseModels.Model_sub_back_logs;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.R;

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


        //context Menue for items
        registerForContextMenu(rvSubBackLog);


        fabAddNewSubBackLog.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                //dialogue to add new subTask
                final Dialog dialogAddNewSubBL = new Dialog(Activity_Sub_BackLogs.this);
                dialogAddNewSubBL.setContentView(R.layout.dialogue_add_sub_backlogs);
                EditText etTitle = dialogAddNewSubBL.findViewById(R.id.etTitle_dialogue_add_new_sub_Bl);
                EditText etDescription = dialogAddNewSubBL.findViewById(R.id.etDescription_dialogue_add_new_sub_Bl);

                final String title = etTitle.getText().toString();
                final String description = etDescription.getText().toString();


                Button btnAdd = dialogAddNewSubBL.findViewById(R.id.btnAdd_dialogue_add_new_sub_Bl);
                Button btnCancel = dialogAddNewSubBL.findViewById(R.id.btnCancel_dialogue_add_new_sub_Bl);

                btnAdd.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        if (title == "" && description == "") {
                            Toast.makeText(Activity_Sub_BackLogs.this, "enter in all fields", Toast.LENGTH_SHORT).show();

                        } else {
                            //push id will be generated and added to firebase sub backlogs
                            back_logs_list.add(new Model_sub_back_logs(1, title, description, "start"));
                            adapter_sub_backLogs.notifyDataSetChanged();
                            Toast.makeText(Activity_Sub_BackLogs.this, "added", Toast.LENGTH_SHORT).show();

                            dialogAddNewSubBL.dismiss();
                        }


                    }
                });
                btnCancel.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        dialogAddNewSubBL.dismiss();
                    }
                });

                dialogAddNewSubBL.create();
                dialogAddNewSubBL.show();
            }

        });


    }

    @Override
    public boolean onContextItemSelected(@NonNull final MenuItem item) {


        switch (item.getItemId()) {

            case 0:
                //delete adapter position is item.getGroupId()
                back_logs_list.remove(item.getGroupId());
                adapter_sub_backLogs.notifyDataSetChanged();
                Toast.makeText(this, back_logs_list.get(item.getGroupId()).getTitle() + " deleted", Toast.LENGTH_SHORT).show();
                break;
            case 1:
                //update
                final Dialog dialogAddNewSubBL = new Dialog(Activity_Sub_BackLogs.this);
                dialogAddNewSubBL.setContentView(R.layout.dialogue_add_sub_backlogs);
                final EditText etTitle = dialogAddNewSubBL.findViewById(R.id.etTitle_dialogue_add_new_sub_Bl);
                final EditText etDescription = dialogAddNewSubBL.findViewById(R.id.etDescription_dialogue_add_new_sub_Bl);

                etTitle.setText(back_logs_list.get(item.getGroupId()).getTitle());
                etDescription.setText(back_logs_list.get(item.getGroupId()).getDescription());

                Button btnAdd = dialogAddNewSubBL.findViewById(R.id.btnAdd_dialogue_add_new_sub_Bl);
                Button btnCancel = dialogAddNewSubBL.findViewById(R.id.btnCancel_dialogue_add_new_sub_Bl);

                btnAdd.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {

                        if (etTitle.getText().toString() == "" | etDescription.getText().toString() == "") {
                            Toast.makeText(Activity_Sub_BackLogs.this, "enter in all fields", Toast.LENGTH_SHORT).show();

                        } else {

                            back_logs_list.set(item.getGroupId(), new Model_sub_back_logs(1, etTitle.getText().toString(), etDescription.getText().toString(), back_logs_list.get(item.getGroupId()).getStatus()));
                            adapter_sub_backLogs.notifyDataSetChanged();
                            dialogAddNewSubBL.dismiss();
                        }


                    }
                });

                btnCancel.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        dialogAddNewSubBL.dismiss();
                    }
                });

                dialogAddNewSubBL.create();
                dialogAddNewSubBL.show();


                Toast.makeText(this, "1" + item.getGroupId(), Toast.LENGTH_SHORT).show();
                break;
            case 2:
                //cancel
                Toast.makeText(this, "2" + item.getGroupId(), Toast.LENGTH_SHORT).show();

                break;

            default:
                Toast.makeText(this, "nothing matched", Toast.LENGTH_SHORT).show();
                break;
        }


        return super.onContextItemSelected(item);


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
