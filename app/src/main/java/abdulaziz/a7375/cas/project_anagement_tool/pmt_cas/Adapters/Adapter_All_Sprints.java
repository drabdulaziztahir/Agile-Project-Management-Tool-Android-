package abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Adapters;

import android.content.Context;
import android.content.Intent;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Activities.Activity_All_Companies;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Activities.Activity_Show_Sprint_Report;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Activities.MainActivity;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBase.MyFireBase;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBaseModels.Model_Sprint;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FirebaseMessaging.PushNotification;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Fragment.Fragment_Sprint1;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.R;

public class Adapter_All_Sprints extends RecyclerView.Adapter<Adapter_All_Sprints.ViewHolder_All_Sprints> {
    private List<Model_Sprint> sprintList;
    private boolean isThereActiveSprint = Fragment_Sprint1.isThereActiveSprint;
    Context context;

    public Adapter_All_Sprints(List<Model_Sprint> sprintList) {
        this.sprintList = sprintList;
    }

    @NonNull
    @Override
    public ViewHolder_All_Sprints onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        context = parent.getContext();
        return new ViewHolder_All_Sprints(LayoutInflater.from(parent.getContext()).inflate(R.layout.row_rv_sprint_info, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull final ViewHolder_All_Sprints holder, int position) {
        final Model_Sprint sprint = sprintList.get(position);
        holder.tvSprintHeading.setText(sprint.getHeading());
        holder.tvSprintDescription.setText(sprint.getDescription());

        Log.d("ccccccccccccc", sprint.getStatus() + "");

        if (sprint.getStatus().equalsIgnoreCase("ToDo")) {
            holder.btnStart.setVisibility(View.VISIBLE);
            holder.tvStatus.setText("Not started yet");
            holder.btnStart.setText("Start");
            holder.btnStart.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {

                    if (!isThereActiveSprint) {
                        holder.btnStart.setText("In Progress");
                        holder.tvStatus.setText("Currently Running");
                        startSprint(sprint.getId(), sprint.getHeading());
                    } else {

                        Toast.makeText(context, "Stop Previous Sprint First", Toast.LENGTH_SHORT).show();
                    }
                }
            });

        } else if (sprint.getStatus().equalsIgnoreCase("completed")) {
            holder.tvStatus.setText("Completed");
            holder.btnStart.setVisibility(View.VISIBLE);
            //see reports here
            holder.btnStart.setText("See Report");
            holder.btnStart.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent intent_to_report = new Intent(context, Activity_Show_Sprint_Report.class);
                    intent_to_report.putExtra("projectKey", MainActivity.projectKey);
                    intent_to_report.putExtra("sprintId", sprint.getId());
                    context.startActivity(intent_to_report);
                }
            });

        } else {
            //is currently active
            holder.btnStart.setVisibility(View.VISIBLE);
            holder.tvStatus.setText("Currently Running");
            holder.btnStart.setText("In Progress");
            holder.btnStart.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Toast.makeText(context, "A Sprint is Currently in Progress", Toast.LENGTH_SHORT).show();
                }
            });

        }


        if (!Activity_All_Companies.isCurrentUserAdmin)
            holder.btnStart.setVisibility(View.GONE);
    }

    @Override
    public int getItemCount() {
        return sprintList.size();
    }

    class ViewHolder_All_Sprints extends RecyclerView.ViewHolder {
        TextView tvSprintHeading, tvSprintDescription, tvStatus;
        TextView btnStart;

        ViewHolder_All_Sprints(@NonNull View itemView) {
            super(itemView);
            tvSprintHeading = itemView.findViewById(R.id.row_rv_sprint_heading);
            tvSprintDescription = itemView.findViewById(R.id.row_rv_sprint_description);
            tvStatus = itemView.findViewById(R.id.row_rv_sprint_status);
            btnStart = itemView.findViewById(R.id.row_rv_sprint_btn_start);
        }
    }

    private void startSprint(final String sprintId, final String sprintHeading) {
        HashMap map = new HashMap();
        map.put("active", true);
        map.put("status", "InProgress");

        Log.d("sssssssssss", sprintId + MainActivity.projectKey);
        MyFireBase.SPRINTS_REFERENCE.child(MainActivity.projectKey).child(sprintId).child("SprintInfo").updateChildren(map).addOnSuccessListener(new OnSuccessListener() {
            @Override
            public void onSuccess(Object o) {
                Toast.makeText(context, "Sprint started.", Toast.LENGTH_SHORT).show();

                Log.d("kkkklllll", "sprint started");


                //sending notifications to developers of project
                MainActivity.InitSendNotificationsToDevelopers(sprintHeading, true);

                Fragment_Sprint1.isThereActiveSprint = true;
                isThereActiveSprint = true;
                //  notifyDataSetChanged();
            }
        });
    }


}