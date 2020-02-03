package abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Adapters;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Activities.MainActivity;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBaseModels.Model_Sprint;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Fragment.Fragment_Sprint1;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.R;

public class Adapter_All_Sprints extends RecyclerView.Adapter<Adapter_All_Sprints.ViewHolder_All_Sprints> {
    private List<Model_Sprint> sprintList;

    public Adapter_All_Sprints(List<Model_Sprint> sprintList) {
        this.sprintList = sprintList;

    }

    @NonNull
    @Override
    public ViewHolder_All_Sprints onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new ViewHolder_All_Sprints(LayoutInflater.from(parent.getContext()).inflate(R.layout.row_rv_sprint_info, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder_All_Sprints holder, int position) {
        Model_Sprint sprint = sprintList.get(position);
        holder.tvSprintHeading.setText(sprint.getHeading());
        holder.tvSprintDescription.setText(sprint.getDescription());
        Log.d("ccccccccccccc",sprint.getStatus()+"");

        if (sprint.getStatus().equalsIgnoreCase("todo")){
            holder.tvStatus.setText("Not started yet");
        }
        else if (sprint.getStatus().equalsIgnoreCase("completed")){
            holder.tvStatus.setText("Completed");
        }else {
            //is currently active
            holder.tvStatus.setText("Currently Running");
            //holder.tvStatus.setBackgroundColor();
        }
    }

    @Override
    public int getItemCount() {
        return sprintList.size();
    }

    class ViewHolder_All_Sprints extends RecyclerView.ViewHolder {
        TextView tvSprintHeading, tvSprintDescription, tvStatus;
        View btnStart;

        public ViewHolder_All_Sprints(@NonNull View itemView) {
            super(itemView);
            tvSprintHeading = itemView.findViewById(R.id.row_rv_sprint_heading);
            tvSprintDescription = itemView.findViewById(R.id.row_rv_sprint_description);
            tvStatus = itemView.findViewById(R.id.row_rv_sprint_status);
            btnStart = itemView.findViewById(R.id.row_rv_sprint_btn_start);
            if (Fragment_Sprint1.isThereActiveSprint)
                btnStart.setVisibility(View.GONE);

            if (!MainActivity.isCurrentUserAdmin)
                btnStart.setVisibility(View.GONE);
        }
    }
}
