package abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Activities;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.view.Display;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.RequestOptions;
import com.google.android.material.button.MaterialButton;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBaseModels.Model_BackLog;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.R;
import de.hdodenhof.circleimageview.CircleImageView;

public class Activity_Show_Sprint_Report extends AppCompatActivity {


    private String projectKey, sprintId;
    private TextView tvSprintTitle, tvSprintDescription, tvTotalTasks, tvRemainingTasks, tvDoneTasks, tvStartDate, tvEndDate, tvCompletedOnDate;
    private MaterialButton btnOK;
    private RecyclerView rvTotalTasks, rvDoneTasks, rvRemainingTasks;

    private static List<Model_BackLog> listDoneTasks = new ArrayList<>(), listRemainingTasks = new ArrayList<>(), listTotalTasks = new ArrayList<>();
    private Adapterr AdapterDoneTasks, AdapterRemainingTasks, AdapterTotalTasks;
    private static List<String> listAllBacklogsInSprint = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity__show__sprint__report);

        getSupportActionBar().setTitle("Sprint Report");

        //getting ids from intent  from fragment sprint 1
        Intent intent = getIntent();
        projectKey = intent.getStringExtra("projectKey");
        sprintId = intent.getStringExtra("sprintId");
        initViews();

        attachListener();


        AdapterTotalTasks = new Adapterr(listTotalTasks);
        AdapterDoneTasks = new Adapterr(listDoneTasks);
        AdapterRemainingTasks = new Adapterr(listRemainingTasks);

//        listDoneTasks = getDoneTasks();
//        listRemainingTasks = getRemainingTasks();
//        listTotalTasks = getTotalTasks();

        rvRemainingTasks.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        rvRemainingTasks.setAdapter(AdapterRemainingTasks);
        rvRemainingTasks.setHasFixedSize(true);

        rvDoneTasks.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        rvDoneTasks.setAdapter(AdapterDoneTasks);
        rvDoneTasks.setHasFixedSize(true);

        rvTotalTasks.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        rvTotalTasks.setAdapter(AdapterTotalTasks);
        rvTotalTasks.setHasFixedSize(true);

        btnOK.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });


    }

    private void attachListener() {

        listAllBacklogsInSprint.clear();
        listTotalTasks.clear();
        listDoneTasks.clear();
        listRemainingTasks.clear();

        FirebaseDatabase.getInstance().getReference("PMT_CAS").child("Sprints").child(projectKey).child(sprintId).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {

                if (dataSnapshot.hasChild("SprintInfo")) {
                    //getting sprint info
                    DataSnapshot sprintReportsnapShot = dataSnapshot.child("SprintInfo");
                    Log.d("mytag", sprintReportsnapShot + "  :::::::::::");
                    tvSprintTitle.setText(sprintReportsnapShot.child("heading").getValue(String.class) + "");
                    tvSprintDescription.setText(sprintReportsnapShot.child("description").getValue(String.class) + "");
                    tvStartDate.setText(sprintReportsnapShot.child("startDate").getValue(String.class) + "");
                    tvEndDate.setText(sprintReportsnapShot.child("endDate").getValue(String.class) + "");
                    if (dataSnapshot.hasChild("SprintReport")) {
                        tvCompletedOnDate.setText(dataSnapshot.child("SprintReport").child("completeDate").getValue(String.class) + "");

                    }


                    //getting sprint involved Backlogs
                    if (dataSnapshot.hasChild("SprintBackLogs")) {
                        for (DataSnapshot backLogsSnapShot : dataSnapshot.child("SprintBackLogs").getChildren()) {

                            listAllBacklogsInSprint.add(backLogsSnapShot.getKey());
                        }
                        Log.d("mytag", "all backLogsList::: " + listAllBacklogsInSprint + "");
                        getTotalTasks();
                    }


                } else {
                    Toast.makeText(Activity_Show_Sprint_Report.this, "No Report Was Created", Toast.LENGTH_SHORT).show();


                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {

            }
        });


    }


    private List<Model_BackLog> getTotalTasks() {
        listTotalTasks.clear();
        Log.d("mytaggg", "listall in gettotaltasks :::" + listAllBacklogsInSprint);

        for (int i = 0; i < listAllBacklogsInSprint.size(); i++) {


            String backLogKey = listAllBacklogsInSprint.get(i);
            Log.d("mytagggg", backLogKey + "blkey ::::" + projectKey + " projectkey::::");
            FirebaseDatabase.getInstance().getReference("PMT_CAS").child("BackLogs").child(projectKey).child(backLogKey).child("BackLogProfile").addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                    Log.d("mytag", "total backlog:::" + dataSnapshot + "");
                    Model_BackLog model_backLog = new Model_BackLog();
                    model_backLog.setAssignee_id(dataSnapshot.child("assignee_id").getValue().toString());
                    model_backLog.setBackLogName(dataSnapshot.child("backLogName").getValue().toString());
                    model_backLog.setDescription(dataSnapshot.child("description").getValue().toString());
                    model_backLog.setCurrentStatus(dataSnapshot.child("currentStatus").getValue().toString());
                    listTotalTasks.add(model_backLog);
                    AdapterTotalTasks.notifyDataSetChanged();
                    if (model_backLog.getCurrentStatus().equals("InProgress") || model_backLog.getCurrentStatus().equals("Todo")) {

                        listRemainingTasks.add(model_backLog);
                        tvRemainingTasks.setText(listRemainingTasks.size() + "");
                        AdapterRemainingTasks.notifyDataSetChanged();

                    } else if (model_backLog.getCurrentStatus().equals("Done")) {
                        listDoneTasks.add(model_backLog);
                        tvDoneTasks.setText(listDoneTasks.size() + "");
                        AdapterDoneTasks.notifyDataSetChanged();


                    }


                    //   Log.d("mytjjjjjj",listTotalTasks.size()+" size:::");
                }

                @Override
                public void onCancelled(@NonNull DatabaseError databaseError) {

                }
            });

        }

        Log.d("mytag", "all backLogsList sizee::: " + listAllBacklogsInSprint.size() + "");

        tvTotalTasks.setText(listAllBacklogsInSprint.size() + "");
        return listTotalTasks;
    }

    private List<Model_BackLog> getRemainingTasks() {
        listRemainingTasks.clear();

        return listRemainingTasks;
    }

    private List<Model_BackLog> getDoneTasks() {
        listDoneTasks.clear();

        return listDoneTasks;
    }

    private void initViews() {

        tvSprintTitle = findViewById(R.id.tvTitleSprintReportn);
        tvSprintDescription = findViewById(R.id.tv_sprint_descriptionn);
        tvTotalTasks = findViewById(R.id.tvTotalTasksSprintReportn);
        tvRemainingTasks = findViewById(R.id.tvRemainingTasksSprintReportn);
        tvDoneTasks = findViewById(R.id.tvDoneTasksSprintReportn);
        tvStartDate = findViewById(R.id.tvStartDateSprintReportn);
        tvEndDate = findViewById(R.id.tvEndDateSprintReportn);
        tvCompletedOnDate = findViewById(R.id.tvCompleteDateSprintReportn);
        rvTotalTasks = findViewById(R.id.rvTotalTasksSprintReportn);
        rvDoneTasks = findViewById(R.id.rvDoneTasksSprintReportn);
        rvRemainingTasks = findViewById(R.id.rvRemainingTasksSprintReportn);
        btnOK = findViewById(R.id.btnOkSprintReportn);


    }


}


//adapter of this class
class Adapterr extends RecyclerView.Adapter<Adapterr.MyViewHolder> {

    List<Model_BackLog> list_model_backLogs;

    public Adapterr(List<Model_BackLog> model_backLogs) {
        this.list_model_backLogs = model_backLogs;
    }

    @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.rc_show_all_backlogs, parent, false);

        return new MyViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull final MyViewHolder holder, int position) {
        Model_BackLog model_backLog = list_model_backLogs.get(position);
        holder.heading.setText(model_backLog.getBackLogName());
        holder.status.setText(model_backLog.getCurrentStatus());
        //  holder.description.setText(model_backLog.getDescription());


        FirebaseDatabase.getInstance().getReference("PMT_CAS").child("Users").child("Developers").child(model_backLog.getAssignee_id()).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {

                if (!((dataSnapshot.child("developerThumbnail").getValue().toString()).equals(""))) {
                    Glide.with(holder.itemView.getContext())
                            .load(dataSnapshot.child("developerThumbnail").getValue().toString())
                            .apply(RequestOptions.placeholderOf(R.drawable.person).error(R.drawable.ic_error_outline_black_24dp))
                            .into((holder.iv));
                } else {
                    holder.iv.setImageResource(R.drawable.person);
                }

            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {

            }
        });


        Log.d("mytag", "in on bind ::" + model_backLog + "");

    }

    @Override
    public int getItemCount() {
        return list_model_backLogs.size();
    }

    class MyViewHolder extends RecyclerView.ViewHolder {

        CircleImageView iv;
        TextView heading, status, description;
        ImageView ivComments;

        public MyViewHolder(@NonNull View itemView) {
            super(itemView);
            ivComments = itemView.findViewById(R.id.iv_toogle_expanded);
            ivComments.setVisibility(View.GONE);
            iv = itemView.findViewById(R.id.iv_assignee);
            heading = itemView.findViewById(R.id.tv_backlog_name);
            status = itemView.findViewById(R.id.tv_backlog_status);
            description = itemView.findViewById(R.id.tv_backlog_description);
            description.setVisibility(View.GONE);


        }
    }


}