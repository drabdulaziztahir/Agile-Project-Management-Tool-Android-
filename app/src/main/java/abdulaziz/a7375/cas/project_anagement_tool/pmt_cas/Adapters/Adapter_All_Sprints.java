package abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Adapters;

import android.content.Context;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.gms.tasks.OnSuccessListener;

import java.util.HashMap;
import java.util.List;

import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Activities.Activity_All_Companies;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Activities.MainActivity;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBase.MyFireBase;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBaseModels.Model_Sprint;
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
    public void onBindViewHolder(@NonNull ViewHolder_All_Sprints holder, int position) {
        final Model_Sprint sprint = sprintList.get(position);
        holder.tvSprintHeading.setText(sprint.getHeading());
        holder.tvSprintDescription.setText(sprint.getDescription());

        Log.d("ccccccccccccc",sprint.getStatus()+"");

        if (sprint.getStatus().equalsIgnoreCase("ToDo")){
            holder.tvStatus.setText("Not started yet");
        }
        else if (sprint.getStatus().equalsIgnoreCase("completed")){
            holder.tvStatus.setText("Completed");
            holder.btnStart.setVisibility(View.GONE);
        }else {
            //is currently active
            holder.tvStatus.setText("Currently Running");
            //holder.tvStatus.setBackgroundColor();
        }
        if (isThereActiveSprint)
            holder.btnStart.setVisibility(View.GONE);

        if (!Activity_All_Companies.isCurrentUserAdmin)
            holder.btnStart.setVisibility(View.GONE);

        if (!isThereActiveSprint){
            holder.btnStart.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    String id = sprint.getId();
                    startSprint(id);

                }
            });
        }
    }

    @Override
    public int getItemCount() {
        return sprintList.size();
    }

    class ViewHolder_All_Sprints extends RecyclerView.ViewHolder {
        TextView tvSprintHeading, tvSprintDescription, tvStatus;
        View btnStart;

        ViewHolder_All_Sprints(@NonNull View itemView) {
            super(itemView);
            tvSprintHeading = itemView.findViewById(R.id.row_rv_sprint_heading);
            tvSprintDescription = itemView.findViewById(R.id.row_rv_sprint_description);
            tvStatus = itemView.findViewById(R.id.row_rv_sprint_status);
            btnStart = itemView.findViewById(R.id.row_rv_sprint_btn_start);


        }
    }
    private void startSprint(String sprintId){
        HashMap map = new HashMap();
        map.put("active", true);
        map.put("status", "InProgress");

        Log.d("sssssssssss",sprintId+MainActivity.projectKey);
        MyFireBase.SPRINTS_REFERENCE.child(MainActivity.projectKey).child(sprintId).child("SprintInfo").updateChildren(map).addOnSuccessListener(new OnSuccessListener() {
            @Override
            public void onSuccess(Object o) {
                Toast.makeText(context, "Sprint started.", Toast.LENGTH_SHORT).show();
                Fragment_Sprint1.isThereActiveSprint = true;
                isThereActiveSprint = true;
                notifyDataSetChanged();
            }
        });
    }
}