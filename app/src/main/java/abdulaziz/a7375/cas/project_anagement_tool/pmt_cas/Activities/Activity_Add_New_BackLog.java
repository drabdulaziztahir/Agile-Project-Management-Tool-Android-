package abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Activities;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.Paint;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.airbnb.lottie.LottieAnimationView;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.ArrayList;
import java.util.List;

import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Adapters.Adapter_Sub_BackLogs;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBaseModels.Model_BackLog;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBaseModels.Model_sub_back_logs;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Fragment.Fragment_BackLogs;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.R;

public class Activity_Add_New_BackLog extends AppCompatActivity {


    FirebaseDatabase database;
    DatabaseReference mRef;

    LottieAnimationView nothing_to_show;
    RecyclerView rv_attachment_list, rv_Sub_Bl;
    Adapter_Sub_BackLogs adapter_sub_backLogs;
    List<Model_sub_back_logs> model_sub_back_logsList;
    Button btnSubBackLogs, btnCreateNewBLFinal;
    String name, description, status;

    EditText etCommentEditAble;
    TextView tvName, tvDescription, tvStatus, tvCommentBy, tvAddNewAttchMent;
    ImageView ivAssigne;

    String projectId;
    String backLogKey;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity__add__new__back_log);
        getSupportActionBar().setTitle("Add new BackLog");


        database = FirebaseDatabase.getInstance();
        mRef = database.getReference("PMT_CAS");

        initViews();
        //dont open keyboard auto
        Intent intent = getIntent();
        projectId = intent.getStringExtra("projectId");
        Log.d("mytag", "projectId in creatBl " + projectId);

        //////////////////////////////////backlog id getting early so that we can create subbackLog along it....////////////
        backLogKey = mRef.child("BackLogs").child(projectId).push().getKey();

        getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_HIDDEN);

        tvAddNewAttchMent.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                // set lottie visibility gone and rvAttachement visible and set Attachmetns in adapter
                Toast.makeText(Activity_Add_New_BackLog.this, "add new Attachment via intent to gallery", Toast.LENGTH_SHORT).show();
            }
        });


        ivAssigne.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                //assign new developer
                Toast.makeText(Activity_Add_New_BackLog.this, "assign developer", Toast.LENGTH_SHORT).show();

            }
        });


        //if no attachment available show lottie animation  and set gone rvAttachments else show attachments

        nothing_to_show.setAnimation(R.raw.nothing_to_show);
        nothing_to_show.playAnimation();


        //goTO sub BackLogs Details
        btnSubBackLogs.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                //create BackLogObject and put it in fireBase pass it back and update it in list
                Intent intent=new Intent(Activity_Add_New_BackLog.this, Activity_Sub_BackLogs.class);
                intent.putExtra("projectId",backLogKey);
                startActivity(intent);
            }
        });

        btnCreateNewBLFinal.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                //create model and set in firebase


                final Model_BackLog model_backLog = new Model_BackLog();

                model_backLog.setBackLogId(backLogKey);
                model_backLog.setAssignee_id("assigneyId");
                model_backLog.setCurrentStatus("todo");
                model_backLog.setExpanded(false);
                model_backLog.setName("backLogName");
                model_backLog.setAssignee_thumbnail("assignThumbNail");

                mRef.child("BackLogs").child(projectId).child(backLogKey).setValue(model_backLog).addOnCompleteListener(new OnCompleteListener<Void>() {
                    @Override
                    public void onComplete(@NonNull Task<Void> task) {

                        if (task.isSuccessful()) {
                            Toast.makeText(Activity_Add_New_BackLog.this, "backLog added successfull", Toast.LENGTH_SHORT).show();
                            //   Fragment_BackLogs.backLogsList.add(model_backLog);
                            // Fragment_BackLogs.mBackLogAdapter.notifyDataSetChanged();

                               finish();

                        } else {

                            Toast.makeText(Activity_Add_New_BackLog.this, "backLogAdded failed: " + task.getException().getLocalizedMessage(), Toast.LENGTH_SHORT).show();

                        }

                    }
                });


            }
        });


        //if no subTask gone rv sub logs else show details


        model_sub_back_logsList = new ArrayList<>();
        rv_Sub_Bl.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false));
        adapter_sub_backLogs = new Adapter_Sub_BackLogs(this, generateDate());
        rv_Sub_Bl.setAdapter(adapter_sub_backLogs);
        adapter_sub_backLogs.notifyDataSetChanged();
        rv_Sub_Bl.setHasFixedSize(true);
    }

    private void initViews() {
        //Finding Objects
        btnCreateNewBLFinal = findViewById(R.id.btnCreateNewBLFinal);
        btnSubBackLogs = findViewById(R.id.btnSubAct__add_new_bl);

        tvAddNewAttchMent = findViewById(R.id.tvAddNewAttachMntBl_add_new_bl);
        tvAddNewAttchMent.setPaintFlags(tvAddNewAttchMent.getPaintFlags() | Paint.UNDERLINE_TEXT_FLAG);
        tvAddNewAttchMent.setTextColor(Color.BLUE);

        tvCommentBy = findViewById(R.id.tvCommentBy_act_add_newBl);
        etCommentEditAble = findViewById(R.id.etComment_add_new_bl);
        tvName = findViewById(R.id.backlog_name_add_new_bl);
        tvDescription = findViewById(R.id.backlog_description_add_new_bl);
        tvStatus = findViewById(R.id.tv_bl_status_add_new_bl);
        ivAssigne = findViewById(R.id.iv_act_add_new_Bl);
        nothing_to_show = findViewById(R.id.lottie_nothing_to_show_act_add_newBl);
        rv_attachment_list = findViewById(R.id.rv_attachments_list__add_new_bl);
        rv_Sub_Bl = findViewById(R.id.rv_subtasks__add_new_bl);
    }

    private List<Model_sub_back_logs> generateDate() {

        return model_sub_back_logsList;
    }
}
